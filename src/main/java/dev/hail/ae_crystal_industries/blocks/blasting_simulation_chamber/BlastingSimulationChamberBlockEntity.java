package dev.hail.ae_crystal_industries.blocks.blasting_simulation_chamber;

import java.util.ArrayList;
import java.util.List;

import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import appeng.api.config.Actionable;
import appeng.api.config.PowerMultiplier;
import appeng.api.inventories.ISegmentedInventory;
import appeng.api.inventories.InternalInventory;
import appeng.api.networking.IGridNode;
import appeng.api.networking.energy.IEnergyService;
import appeng.api.networking.ticking.IGridTickable;
import appeng.api.networking.ticking.TickRateModulation;
import appeng.api.networking.ticking.TickingRequest;
import appeng.api.upgrades.IUpgradeInventory;
import appeng.api.upgrades.IUpgradeableObject;
import appeng.api.upgrades.UpgradeInventories;
import appeng.api.util.AECableType;
import appeng.blockentity.grid.AENetworkedPoweredBlockEntity;
import appeng.core.definitions.AEItems;
import appeng.core.settings.TickRates;
import appeng.recipes.transform.TransformCircumstance;
import appeng.recipes.transform.TransformRecipe;
import appeng.recipes.transform.TransformRecipeInput;
import appeng.util.inv.AppEngInternalInventory;
import appeng.util.inv.CombinedInternalInventory;
import appeng.util.inv.FilteredInternalInventory;
import appeng.util.inv.filter.IAEItemFilter;
import dev.hail.ae_crystal_industries.inits.ACIBlocks;
import dev.hail.ae_crystal_industries.inits.ACIDataMaps;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.IItemHandler;

/**
 * By Deepseek V4.1 Flash 1017
 * The blasting simulation chamber performs AE2 world-interaction recipes inside a contained
 * explosion.
 * <p>
 * Explosion recipes are always available. A recipe consumes one unit from the internal gunpowder
 * cache and 100 AE, completes instantly and then enforces a short cooldown. Fuel items (by default
 * TNT and AE2's Tiny TNT) are consumed from the input slots to refill the cache; how many charges an
 * item adds is defined by the {@code ae_crystal_industries:blasting_fuel} data map, so data packs can
 * add or change fuel items. Non-explosion (fluid) recipes are enabled by inserting the matching fluid
 * bucket (currently water for AE2's built-in recipes) or a fuzzy card into the upgrade slots. Those
 * recipes neither consume gunpowder nor destroy the remaining input items.
 */
public class BlastingSimulationChamberBlockEntity extends AENetworkedPoweredBlockEntity
        implements IGridTickable, IUpgradeableObject {

    private static final Logger LOGGER = LoggerFactory.getLogger(BlastingSimulationChamberBlockEntity.class);

    // AE2's transform recipes do not declare a limit on the number of input/output item groups,
    // so the requirement's fallback of 3x3 slots applies to both sides.
    public static final int INPUT_SLOTS = 9;
    public static final int OUTPUT_SLOTS = 9;
    public static final int UPGRADE_SLOTS = 5;

    public static final int MAX_GUNPOWDER = 10;
    public static final int AE_COST = 100;
    public static final int BASE_COOLDOWN = 50;
    public static final int COOLDOWN_REDUCTION_PER_SPEED_CARD = 10;
    public static final int MIN_COOLDOWN = 10;
    public static final int MAX_SPEED_CARDS = 4;

    private static final double POWER_EPSILON = 0.01;

    public enum Status {
        IDLE,
        PROCESSED,
        OUTPUT_BLOCKED,
        NO_GUNPOWDER,
        NO_POWER
    }

    private final IUpgradeInventory upgrades;

    private final AppEngInternalInventory inputInventory = new AppEngInternalInventory(this, INPUT_SLOTS);
    private final AppEngInternalInventory outputInventory = new AppEngInternalInventory(this, OUTPUT_SLOTS);
    private final InternalInventory inventory = new CombinedInternalInventory(inputInventory, outputInventory);

    private final InternalInventory inputInventoryExtern;
    private final InternalInventory outputInventoryExtern;

    /** Synced to the client and used to drive the ACTIVE block state. */
    public boolean isOn;

    private int gunpowder;
    private int cooldown;
    private Status status = Status.IDLE;

    public BlastingSimulationChamberBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState blockState) {
        super(type, pos, blockState);

        this.getMainNode().setIdlePowerUsage(0.0F).addService(IGridTickable.class, this);
        this.setInternalMaxPower(1600);

        this.upgrades = UpgradeInventories.forMachine(ACIBlocks.BLASTING_SIMULATION_CHAMBER, UPGRADE_SLOTS,
                this::onUpgradesChanged);

        // Expose the input side for insertion and the output side for extraction. The chamber
        // itself bypasses these wrappers and works on the raw inventories.
        this.inputInventoryExtern = new FilteredInternalInventory(inputInventory, new IAEItemFilter() {
            @Override
            public boolean allowExtract(InternalInventory inv, int slot, int amount) {
                return false;
            }
        });
        this.outputInventoryExtern = new FilteredInternalInventory(outputInventory, new IAEItemFilter() {
            @Override
            public boolean allowInsert(InternalInventory inv, int slot, ItemStack stack) {
                return false;
            }
        });
    }

    /**
     * @return how many charges the given stack adds to the gunpowder cache, or {@code 0} if the item
     *         is not a fuel according to the {@code ae_crystal_industries:blasting_fuel} data map.
     */
    public static int getFuelValue(ItemStack stack) {
        if (stack.isEmpty()) {
            return 0;
        }

        Integer value = stack.getItem().builtInRegistryHolder().getData(ACIDataMaps.BLASTING_FUEL);
        return value != null ? Math.max(0, value) : 0;
    }

    public static boolean isFuel(ItemStack stack) {
        return getFuelValue(stack) > 0;
    }

    @Override
    public AECableType getCableConnectionType(Direction dir) {
        return AECableType.COVERED;
    }

    @Override
    public void saveAdditional(CompoundTag data, HolderLookup.Provider registries) {
        super.saveAdditional(data, registries);
        this.upgrades.writeToNBT(data, "upgrades", registries);
        data.putInt("gunpowder", this.gunpowder);
        data.putInt("cooldown", this.cooldown);
    }

    @Override
    public void loadTag(CompoundTag data, HolderLookup.Provider registries) {
        super.loadTag(data, registries);
        this.upgrades.readFromNBT(data, "upgrades", registries);

        this.gunpowder = Math.clamp(data.getInt("gunpowder"), 0, MAX_GUNPOWDER);
        this.cooldown = Math.clamp(data.getInt("cooldown"), 0, getCooldownTicks());
        this.isOn = this.cooldown > 0;
        this.status = this.cooldown > 0 ? Status.PROCESSED : Status.IDLE;
    }

    @Override
    protected boolean readFromStream(RegistryFriendlyByteBuf data) {
        boolean changed = super.readFromStream(data);
        boolean wasOn = this.isOn;
        this.isOn = data.readBoolean();
        return changed || wasOn != this.isOn;
    }

    @Override
    protected void writeToStream(RegistryFriendlyByteBuf data) {
        super.writeToStream(data);
        data.writeBoolean(this.isOn);
    }

    @Override
    public void addAdditionalDrops(Level level, BlockPos pos, List<ItemStack> drops) {
        super.addAdditionalDrops(level, pos, drops);
        for (ItemStack upgrade : this.upgrades) {
            drops.add(upgrade);
        }
    }

    @Override
    public void clearContent() {
        super.clearContent();
        this.upgrades.clear();
        this.gunpowder = 0;
        this.cooldown = 0;
        this.status = Status.IDLE;
        this.isOn = false;
    }

    @Override
    public InternalInventory getInternalInventory() {
        return this.inventory;
    }

    public AppEngInternalInventory getInputInventory() {
        return this.inputInventory;
    }

    public AppEngInternalInventory getOutputInventory() {
        return this.outputInventory;
    }

    @Override
    protected InternalInventory getExposedInventoryForSide(Direction side) {
        // Automation may insert ingredients/fuel from any side except the bottom, and extract
        // results from the bottom.
        return side == Direction.DOWN ? this.outputInventoryExtern : this.inputInventoryExtern;
    }

    @Nullable
    @Override
    public IItemHandler getExposedItemHandler(@Nullable Direction side) {
        // A side-less capability lookup cannot know whether the caller wants the input or the
        // output side. Default to the input side, which never exposes the output slots for
        // insertion by automation.
        if (side == null) {
            return this.inputInventoryExtern.toItemHandler();
        }
        return super.getExposedItemHandler(side);
    }

    @Override
    public void onChangeInventory(AppEngInternalInventory inv, int slot) {
        getMainNode().ifPresent((grid, node) -> grid.getTickManager().wakeDevice(node));
    }

    private void onUpgradesChanged() {
        saveChanges();
        getMainNode().ifPresent((grid, node) -> grid.getTickManager().wakeDevice(node));
    }

    @Nullable
    @Override
    public InternalInventory getSubInventory(ResourceLocation id) {
        if (id.equals(ISegmentedInventory.STORAGE)) {
            return this.inventory;
        } else if (id.equals(ISegmentedInventory.UPGRADES)) {
            return this.upgrades;
        }

        return super.getSubInventory(id);
    }

    @Override
    public IUpgradeInventory getUpgrades() {
        return this.upgrades;
    }

    public int getGunpowder() {
        return this.gunpowder;
    }

    public int getCooldown() {
        return this.cooldown;
    }

    public Status getStatus() {
        return this.status;
    }

    public int getCooldownTicks() {
        int speedCards = Math.min(MAX_SPEED_CARDS, this.upgrades.getInstalledUpgrades(AEItems.SPEED_CARD));
        return Math.max(MIN_COOLDOWN, BASE_COOLDOWN - COOLDOWN_REDUCTION_PER_SPEED_CARD * speedCards);
    }

    @Override
    public TickingRequest getTickingRequest(IGridNode node) {
        // Keep ticking slowly even while idle, so that a machine that was waiting for power or
        // output space notices when the situation changes. Inventory changes wake it immediately
        // through onChangeInventory.
        return new TickingRequest(TickRates.Inscriber, false);
    }

    @Override
    public TickRateModulation tickingRequest(IGridNode node, int ticksSinceLastCall) {
        if (this.cooldown > 0) {
            this.cooldown = Math.max(0, this.cooldown - ticksSinceLastCall);
            if (this.cooldown > 0) {
                setActive(true);
                return TickRateModulation.FASTER;
            }
        }

        Status result = tryProcessWork(node);
        if (result == Status.PROCESSED) {
            setActive(true);
            return TickRateModulation.FASTER;
        }

        setActive(false);
        return TickRateModulation.SLOWER;
    }

    private Status tryProcessWork(IGridNode node) {
        if (this.level == null) {
            this.status = Status.IDLE;
            return this.status;
        }

        BlastingRecipes recipes = BlastingRecipes.get(this.level);

        for (RecipeHolder<TransformRecipe> holder : recipes.fluidRecipes()) {
            TransformRecipe recipe = holder.value();
            if (!isFluidProcessingEnabled(recipe.getCircumstance())) {
                continue;
            }

            Status result = tryRecipe(node, recipe, recipes, false);
            if (result != null) {
                return result;
            }
        }

        for (RecipeHolder<TransformRecipe> holder : recipes.explosionRecipes()) {
            Status result = tryRecipe(node, holder.value(), recipes, true);
            if (result != null) {
                return result;
            }
        }

        this.status = Status.IDLE;
        return this.status;
    }

    /**
     * @return {@code null} if the recipe's ingredients do not fit the current input slots,
     *         otherwise the resulting machine status. A non-null status always stops the search,
     *         because a matched recipe must not be skipped just because its output is blocked.
     */
    @Nullable
    private Status tryRecipe(IGridNode node, TransformRecipe recipe, BlastingRecipes recipes, boolean explosion) {
        BlastingIngredientAllocator.Allocation allocation = BlastingIngredientAllocator.allocate(
                recipe.getIngredients(), this.inputInventory, INPUT_SLOTS);
        if (allocation == null) {
            return null;
        }

        // Check the cheap, side-effect-free requirements before assembling the result. This is
        // important for outputs with dynamic components (quantum entangled singularities), because
        // assembling them advances AE2's frequency sequence.
        if (!hasPower(node)) {
            this.status = Status.NO_POWER;
            return this.status;
        }

        int[] consumedPerSlot = allocation.consumedPerSlot();
        if (explosion && this.gunpowder <= 0 && !hasFuelAvailable(consumedPerSlot)) {
            this.status = Status.NO_GUNPOWDER;
            return this.status;
        }

        // Check the output space before assembling so that a blocked output does not repeatedly
        // advance AE2's quantum frequency sequence. Quantum entangled singularities receive a new
        // component on every assembly, so they can only be placed into empty slots.
        ItemStack preview = recipe.getResultItem(this.level.registryAccess()).copy();
        if (preview.isEmpty()) {
            return null;
        }

        boolean dynamicOutput = AEItems.QUANTUM_ENTANGLED_SINGULARITY.is(preview);
        if (dynamicOutput) {
            if (!hasEmptyOutputCapacity(preview.getCount())) {
                this.status = Status.OUTPUT_BLOCKED;
                return this.status;
            }
        } else if (!this.outputInventory.simulateAdd(preview).isEmpty()) {
            this.status = Status.OUTPUT_BLOCKED;
            return this.status;
        }

        List<ItemStack> recipeInputs = buildRecipeInputs(recipe, allocation);
        ItemStack result;
        try {
            result = recipe.assemble(new TransformRecipeInput(recipeInputs), this.level.registryAccess());
        } catch (RuntimeException e) {
            LOGGER.warn("Could not assemble a world interaction recipe", e);
            return null;
        }

        if (result.isEmpty()) {
            return null;
        }

        // Check the exact assembled stack, including components such as the frequency of quantum
        // entangled singularities. Those must not be stacked together with a different frequency.
        if (!this.outputInventory.simulateAdd(result.copy()).isEmpty()) {
            this.status = Status.OUTPUT_BLOCKED;
            return this.status;
        }

        if (explosion && this.gunpowder <= 0 && !consumeFuel(consumedPerSlot)) {
            // Fuel availability was checked above; this can only happen if the inventory changed
            // in between (it cannot in a single server tick), but never consume inputs without it.
            this.status = Status.NO_GUNPOWDER;
            return this.status;
        }

        // All checks passed: commit the operation. The operation itself is instant; the cooldown
        // is the time between two operations.
        extractPower(node);
        if (explosion) {
            this.gunpowder--;
        }

        for (int slot = 0; slot < INPUT_SLOTS; slot++) {
            int amount = consumedPerSlot[slot];
            if (amount > 0) {
                this.inputInventory.extractItem(slot, amount, false);
            }
        }

        ItemStack remainder = this.outputInventory.addItems(result.copy());
        if (!remainder.isEmpty()) {
            // The output space was simulated with this exact stack, so this should never happen.
            // Do not destroy the remaining ingredients if it does.
            LOGGER.error("Blasting simulation chamber failed to insert its output: {}", remainder);
            this.status = Status.OUTPUT_BLOCKED;
            return this.status;
        }

        if (explosion) {
            // The explosion destroys everything that cannot take part in an explosion recipe.
            // Fuel items are kept on purpose: they are the chamber's fuel reserve, not ingredients.
            destroyNonRecipeInputs(recipes);
        }

        this.cooldown = getCooldownTicks();
        this.status = Status.PROCESSED;
        saveChanges();
        return this.status;
    }

    private List<ItemStack> buildRecipeInputs(TransformRecipe recipe,
            BlastingIngredientAllocator.Allocation allocation) {
        List<Ingredient> ingredients = recipe.getIngredients();
        List<ItemStack> inputs = new ArrayList<>(ingredients.size());

        for (int ingredientIndex = 0; ingredientIndex < ingredients.size(); ingredientIndex++) {
            int slot = allocation.sourceSlotPerIngredient()[ingredientIndex];
            inputs.add(this.inputInventory.getStackInSlot(slot).copyWithCount(1));
        }

        return inputs;
    }

    private boolean hasPower(IGridNode node) {
        IEnergyService energy = node.getGrid().getEnergyService();
        if (!energy.isNetworkPowered()) {
            return false;
        }
        return energy.extractAEPower(AE_COST, Actionable.SIMULATE, PowerMultiplier.CONFIG)
                > AE_COST - POWER_EPSILON;
    }

    private void extractPower(IGridNode node) {
        node.getGrid().getEnergyService().extractAEPower(AE_COST, Actionable.MODULATE, PowerMultiplier.CONFIG);
    }

    private boolean hasEmptyOutputCapacity(int count) {
        int capacity = 0;
        for (int slot = 0; slot < OUTPUT_SLOTS; slot++) {
            if (this.outputInventory.getStackInSlot(slot).isEmpty()) {
                capacity += Math.min(64, this.outputInventory.getSlotLimit(slot));
            }
        }
        return capacity >= count;
    }

    private boolean hasFuelAvailable(int[] consumedPerSlot) {
        for (int slot = 0; slot < INPUT_SLOTS; slot++) {
            ItemStack stack = this.inputInventory.getStackInSlot(slot);
            if (stack.getCount() > consumedPerSlot[slot] && getFuelValue(stack) > 0) {
                return true;
            }
        }
        return false;
    }

    /**
     * Consumes one fuel item from the input slots (not counting items already reserved by the
     * recipe) and adds its processing count to the gunpowder cache.
     */
    private boolean consumeFuel(int[] consumedPerSlot) {
        for (int slot = 0; slot < INPUT_SLOTS; slot++) {
            ItemStack stack = this.inputInventory.getStackInSlot(slot);
            if (stack.getCount() <= consumedPerSlot[slot]) {
                continue;
            }

            int value = getFuelValue(stack);
            if (value <= 0) {
                continue;
            }

            this.inputInventory.extractItem(slot, 1, false);
            this.gunpowder = Math.min(MAX_GUNPOWDER, this.gunpowder + value);
            return this.gunpowder > 0;
        }

        return false;
    }

    private void destroyNonRecipeInputs(BlastingRecipes recipes) {
        for (int slot = 0; slot < INPUT_SLOTS; slot++) {
            ItemStack stack = this.inputInventory.getStackInSlot(slot);
            if (stack.isEmpty() || isFuel(stack) || recipes.isExplosionIngredient(stack)) {
                continue;
            }

            this.inputInventory.setItemDirect(slot, ItemStack.EMPTY);
        }
    }

    private boolean isFluidProcessingEnabled(TransformCircumstance circumstance) {
        if (!circumstance.isFluid()) {
            return false;
        }

        for (ItemStack upgrade : this.upgrades) {
            if (AEItems.FUZZY_CARD.is(upgrade)) {
                return true;
            }
            if (upgrade.getItem() instanceof BucketItem bucket && circumstance.isFluid(bucket.content)) {
                return true;
            }
        }

        return false;
    }

    private void setActive(boolean active) {
        if (this.isOn == active) {
            return;
        }

        this.isOn = active;
        if (this.level != null && !this.level.isClientSide()) {
            this.markForUpdate();
        }
    }
}

package dev.hail.ae_crystal_industries.blocks.container;

import appeng.api.config.FuzzyMode;
import appeng.api.config.IncludeExclude;
import appeng.api.config.RedstoneMode;
import appeng.api.config.Settings;
import appeng.api.networking.GridHelper;
import appeng.api.networking.IGridNodeListener;
import appeng.api.networking.security.IActionSource;
import appeng.api.orientation.BlockOrientation;
import appeng.api.stacks.AEKeyType;
import appeng.api.storage.IStorageMounts;
import appeng.api.storage.IStorageProvider;
import appeng.api.storage.MEStorage;
import appeng.api.storage.SupplierStorage;
import appeng.api.upgrades.IUpgradeInventory;
import appeng.api.upgrades.IUpgradeableObject;
import appeng.api.upgrades.UpgradeInventories;
import appeng.api.util.IConfigManager;
import appeng.api.util.IConfigurableObject;
import appeng.core.definitions.AEItems;
import appeng.helpers.IConfigInvHost;
import appeng.helpers.IPriorityHost;
import appeng.me.helpers.MachineSource;
import appeng.me.storage.MEInventoryHandler;
import appeng.menu.ISubMenu;
import appeng.menu.MenuOpener;
import appeng.menu.locator.MenuLocators;
import appeng.util.ConfigInventory;
import appeng.util.prioritylist.IPartitionList;
import dev.hail.ae_crystal_industries.inits.ACIBlocks;
import dev.hail.ae_crystal_industries.inits.ACIMenus;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

import java.util.EnumSet;
import java.util.List;
import java.util.Set;

/**
 * Network access for a formed container. Unlike the old ME access unit, this block also has a storage-bus-style item
 * filter and exposes a regular item handler for hoppers and pipes.
 */
public class ContainerInterfaceBlockEntity extends ContainerBlockEntity
        implements IStorageProvider, IPriorityHost, IUpgradeableObject, IConfigInvHost, IConfigurableObject {

    public static final int CONFIG_SLOTS = 63;
    private static final int BASE_FILTER_SLOTS = 18;
    private static final int MAX_UPGRADES = 5;
    private static final double STORAGE_BUS_IDLE_POWER = 1.0;

    private final ConfigInventory config;
    private final IUpgradeInventory upgrades;
    private final IConfigManager configManager;
    private final MEInventoryHandler filteredStorage;
    private final IActionSource actionSource;
    private final ContainerInterfaceItemHandler itemHandler;

    private int priority;
    private int filterVersion;

    public ContainerInterfaceBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState blockState) {
        super(type, pos, blockState);

        this.upgrades = UpgradeInventories.forMachine(ACIBlocks.CONTAINER_INTERFACE.get(), MAX_UPGRADES,
                this::onUpgradesChanged);
        this.config = ConfigInventory.configTypes(CONFIG_SLOTS)
                .supportedType(AEKeyType.items())
                .changeListener(this::onConfigChanged)
                .build();
        this.configManager = IConfigManager.builder(this::onConfigChanged)
                .registerSetting(Settings.REDSTONE_CONTROLLED, RedstoneMode.IGNORE)
                .registerSetting(Settings.FUZZY_MODE, FuzzyMode.IGNORE_ALL)
                .build();
        this.filteredStorage = new MEInventoryHandler(new SupplierStorage(this::getContainerStorage));
        this.actionSource = new MachineSource(this);
        this.itemHandler = new ContainerInterfaceItemHandler(this);

        configureFilter();

        getMainNode().addService(IStorageProvider.class, this);
    }

    private void configureFilter() {
        IPartitionList.Builder builder = IPartitionList.builder();
        int slotsToUse = BASE_FILTER_SLOTS + upgrades.getInstalledUpgrades(AEItems.CAPACITY_CARD) * 9;
        for (int i = 0; i < config.size() && i < slotsToUse; i++) {
            builder.add(config.getKey(i));
        }

        filteredStorage.setPartitionList(builder.build());
        filteredStorage.setWhitelist(upgrades.isInstalled(AEItems.INVERTER_CARD)
                ? IncludeExclude.BLACKLIST
                : IncludeExclude.WHITELIST);
        filteredStorage.setExtractFiltering(true, true);
        filteredStorage.setVoidOverflow(upgrades.isInstalled(AEItems.VOID_CARD));

        filterVersion++;
        itemHandler.invalidate();
    }

    private void onConfigChanged() {
        configureFilter();
        saveChanges();
        invalidateStorageCache();
    }

    private void onUpgradesChanged() {
        configureFilter();
        saveChanges();
        invalidateStorageCache();
    }

    private void invalidateStorageCache() {
        var grid = getMainNode().getGrid();
        if (grid != null) {
            grid.getStorageService().invalidateCache();
        }
    }

    private MEStorage getContainerStorage() {
        ContainerCluster cluster = getCluster();
        return cluster != null && !cluster.isDestroyed() ? cluster.getStorage() : null;
    }

    public MEInventoryHandler getFilteredStorage() {
        return filteredStorage;
    }

    public IActionSource getActionSource() {
        return actionSource;
    }

    public int getFilterVersion() {
        return filterVersion;
    }

    public ContainerInterfaceItemHandler getItemHandler(Direction side) {
        return itemHandler;
    }

    @Override
    public void mountInventories(IStorageMounts mounts) {
        // Mount the stable filtered handler immediately. Its delegate is empty until the container is formed, so
        // the network always has a provider for this interface and does not need to remount when the structure
        // forms or breaks.
        mounts.mount(filteredStorage, priority);
    }

    @Override
    public void updateStatus(ContainerCluster newCluster) {
        boolean wasFormed = isFormed();
        super.updateStatus(newCluster);

        // The node might have been created before the neighboring cable/machines completed their own grid setup.
        // Re-run the connection check on the next tick so the interface reliably joins the external network.
        if (!wasFormed && isFormed()) {
            GridHelper.onFirstTick(this, ContainerInterfaceBlockEntity::refreshGridConnection);
        }

        updateIdlePower();
        itemHandler.invalidate();
        invalidateStorageCache();
    }

    @Override
    public void onMainNodeStateChanged(IGridNodeListener.State reason) {
        itemHandler.invalidate();
        invalidateStorageCache();
    }

    private void refreshGridConnection() {
        if (level == null || isRemoved()) {
            return;
        }

        onGridConnectableSidesChanged();
    }

    private void requestStorageUpdate() {
        if (getMainNode().getGrid() != null) {
            IStorageProvider.requestUpdate(getMainNode());
        }
    }

    private void updateIdlePower() {
        ContainerCluster cluster = getCluster();
        getMainNode().setIdlePowerUsage(cluster != null && !cluster.isDestroyed()
                ? cluster.getBlockCount() * STORAGE_BUS_IDLE_POWER
                : 0);
    }

    @Override
    public Set<Direction> getGridConnectableSides(BlockOrientation orientation) {
        if (!isFormed() || level == null) {
            return EnumSet.noneOf(Direction.class);
        }

        EnumSet<Direction> sides = EnumSet.noneOf(Direction.class);
        for (Direction direction : Direction.values()) {
            BlockPos adjacent = worldPosition.relative(direction);
            if (!(level.getBlockState(adjacent).getBlock() instanceof AbstractContainerBlock<?>)) {
                sides.add(direction);
            }
        }
        return sides;
    }

    @Override
    public int getPriority() {
        return priority;
    }

    @Override
    public void setPriority(int newValue) {
        this.priority = newValue;
        saveChanges();
        requestStorageUpdate();
    }

    @Override
    public ConfigInventory getConfig() {
        return config;
    }

    @Override
    public IUpgradeInventory getUpgrades() {
        return upgrades;
    }

    @Override
    public IConfigManager getConfigManager() {
        return configManager;
    }

    @Override
    public ItemStack getMainMenuIcon() {
        return new ItemStack(ACIBlocks.CONTAINER_INTERFACE.get());
    }

    @Override
    public void returnToMainMenu(Player player, ISubMenu subMenu) {
        if (!isClientSide()) {
            MenuOpener.open(ACIMenus.CONTAINER_INTERFACE_MENU, player, MenuLocators.forBlockEntity(this));
        }
    }

    @Override
    public void saveAdditional(CompoundTag data, HolderLookup.Provider registries) {
        super.saveAdditional(data, registries);
        config.writeToChildTag(data, "config", registries);
        upgrades.writeToNBT(data, "upgrades", registries);
        configManager.writeToNBT(data, registries);
        data.putInt("priority", priority);
    }

    @Override
    public void loadTag(CompoundTag data, HolderLookup.Provider registries) {
        super.loadTag(data, registries);
        config.readFromChildTag(data, "config", registries);
        upgrades.readFromNBT(data, "upgrades", registries);
        configManager.readFromNBT(data, registries);
        priority = data.getInt("priority");
        configureFilter();
    }

    @Override
    public void addAdditionalDrops(Level level, BlockPos pos, List<ItemStack> drops) {
        super.addAdditionalDrops(level, pos, drops);
        for (ItemStack upgrade : upgrades) {
            if (!upgrade.isEmpty()) {
                drops.add(upgrade);
            }
        }
    }

    @Override
    public void clearContent() {
        super.clearContent();
        config.clear();
        upgrades.clear();
    }
}

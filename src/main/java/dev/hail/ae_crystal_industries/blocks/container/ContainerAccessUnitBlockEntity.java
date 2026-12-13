package dev.hail.ae_crystal_industries.blocks.container;

import appeng.api.config.Actionable;
import appeng.api.config.PowerMultiplier;
import appeng.api.config.Settings;
import appeng.api.config.SortDir;
import appeng.api.config.SortOrder;
import appeng.api.config.ViewItems;
import appeng.api.inventories.ISegmentedInventory;
import appeng.api.inventories.InternalInventory;
import appeng.api.networking.energy.IEnergySource;
import appeng.api.storage.ILinkStatus;
import appeng.api.storage.ITerminalHost;
import appeng.api.storage.MEStorage;
import appeng.api.storage.SupplierStorage;
import appeng.api.upgrades.IUpgradeInventory;
import appeng.api.upgrades.UpgradeInventories;
import appeng.api.util.IConfigManager;
import appeng.menu.ISubMenu;
import appeng.menu.MenuOpener;
import appeng.menu.locator.MenuLocators;
import dev.hail.ae_crystal_industries.inits.ACIBlocks;
import dev.hail.ae_crystal_industries.inits.ACIMenus;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

import java.util.List;

/**
 * By Deepseek V4.1 flash
 * Provides a storage terminal for the container without requiring power or an ME network. The inventory is empty
 * while no container is formed, and the menu shows a corresponding status message in that case.
 */
public class ContainerAccessUnitBlockEntity extends ContainerBlockEntity
        implements ITerminalHost, IEnergySource {

    private static final ILinkStatus NOT_FORMED = ILinkStatus.ofDisconnected(
            Component.translatable("gui.ae_crystal_industries.container.not_formed"));

    private final IUpgradeInventory upgrades;
    private final IConfigManager config;
    private final MEStorage inventory = new SupplierStorage(this::getContainerStorage);

    public ContainerAccessUnitBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState blockState) {
        super(type, pos, blockState);
        this.upgrades = UpgradeInventories.forMachine(ACIBlocks.CONTAINER_ACCESS.get(), 0, this::saveChanges);
        this.config = IConfigManager.builder(this::saveChanges)
                .registerSetting(Settings.SORT_BY, SortOrder.NAME)
                .registerSetting(Settings.VIEW_MODE, ViewItems.ALL)
                .registerSetting(Settings.SORT_DIRECTION, SortDir.ASCENDING)
                .build();
    }

    private MEStorage getContainerStorage() {
        ContainerCluster cluster = getCluster();
        return cluster != null && !cluster.isDestroyed() ? cluster.getStorage() : null;
    }

    @Override
    public MEStorage getInventory() {
        return inventory;
    }

    @Override
    public ILinkStatus getLinkStatus() {
        if (isFormed()) {
            return ILinkStatus.ofConnected();
        }
        return NOT_FORMED;
    }

    /**
     * The access unit works without power, so every requested amount is considered available.
     */
    @Override
    public double extractAEPower(double amount, Actionable mode, PowerMultiplier usePowerMultiplier) {
        return amount;
    }

    @Override
    public IUpgradeInventory getUpgrades() {
        return upgrades;
    }

    @Override
    public IConfigManager getConfigManager() {
        return config;
    }

    @Override
    public ItemStack getMainMenuIcon() {
        return new ItemStack(ACIBlocks.CONTAINER_ACCESS.get());
    }

    @Override
    public void returnToMainMenu(Player player, ISubMenu subMenu) {
        if (!isClientSide()) {
            MenuOpener.open(ACIMenus.CONTAINER_ACCESS_MENU, player, MenuLocators.forBlockEntity(this));
        }
    }

    @Override
    public InternalInventory getSubInventory(ResourceLocation id) {
        if (id.equals(ISegmentedInventory.UPGRADES)) {
            return upgrades;
        }
        return super.getSubInventory(id);
    }

    @Override
    public void saveAdditional(CompoundTag data, HolderLookup.Provider registries) {
        super.saveAdditional(data, registries);
        this.config.writeToNBT(data, registries);
        this.upgrades.writeToNBT(data, "upgrades", registries);
    }

    @Override
    public void loadTag(CompoundTag data, HolderLookup.Provider registries) {
        super.loadTag(data, registries);
        this.config.readFromNBT(data, registries);
        this.upgrades.readFromNBT(data, "upgrades", registries);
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
        this.upgrades.clear();
    }
}

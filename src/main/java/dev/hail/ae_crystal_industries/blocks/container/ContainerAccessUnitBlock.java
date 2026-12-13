package dev.hail.ae_crystal_industries.blocks.container;

import appeng.menu.MenuOpener;
import appeng.menu.locator.MenuLocators;
import dev.hail.ae_crystal_industries.inits.ACIMenus;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.NotNull;

/**
 * By Deepseek V4.1 flash
 * Opens the container's storage terminal without requiring power or an ME network.
 */
public class ContainerAccessUnitBlock extends AbstractContainerBlock<ContainerAccessUnitBlockEntity> {

    @Override
    protected @NotNull InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player,
            BlockHitResult hitResult) {
        if (level.getBlockEntity(pos) instanceof ContainerAccessUnitBlockEntity blockEntity) {
            if (!level.isClientSide()) {
                MenuOpener.open(ACIMenus.CONTAINER_ACCESS_MENU, player, MenuLocators.forBlockEntity(blockEntity));
            }
            return InteractionResult.sidedSuccess(level.isClientSide());
        }

        return super.useWithoutItem(state, level, pos, player, hitResult);
    }
}

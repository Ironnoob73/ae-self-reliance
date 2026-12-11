package dev.hail.ae_crystal_industries.blocks.blasting_simulation_chamber;

import appeng.api.orientation.IOrientationStrategy;
import appeng.api.orientation.OrientationStrategies;
import appeng.block.AEBaseEntityBlock;
import appeng.menu.MenuOpener;
import appeng.menu.locator.MenuLocators;
import dev.hail.ae_crystal_industries.inits.ACIMenus;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.NotNull;

public class BlastingSimulationChamberBlock extends AEBaseEntityBlock<BlastingSimulationChamberBlockEntity> {
    public static final BooleanProperty ACTIVE = BooleanProperty.create("active");

    public BlastingSimulationChamberBlock() {
        super(metalProps().strength(4.2F).explosionResistance(1225));
        this.registerDefaultState(this.defaultBlockState().setValue(ACTIVE, false));
    }

    @Override
    protected BlockState updateBlockStateFromBlockEntity(BlockState currentState, BlastingSimulationChamberBlockEntity be) {
        return currentState.setValue(ACTIVE, be.isOn);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(ACTIVE);
    }

    @Override
    // Added By Deepseek V4.1 Flash 1017:
    protected @NotNull InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player,
                                                        BlockHitResult hitResult) {
        if (level.getBlockEntity(pos) instanceof BlastingSimulationChamberBlockEntity be) {
            if (!level.isClientSide()) {
                MenuOpener.open(ACIMenus.BLASTING_SIMULATION_CHAMBER_MENU, player,
                        MenuLocators.forBlockEntity(be));
            }
            return InteractionResult.sidedSuccess(level.isClientSide());
        }

        return super.useWithoutItem(state, level, pos, player, hitResult);
    }

    @Override
    public IOrientationStrategy getOrientationStrategy() {
        return OrientationStrategies.full();
    }
}

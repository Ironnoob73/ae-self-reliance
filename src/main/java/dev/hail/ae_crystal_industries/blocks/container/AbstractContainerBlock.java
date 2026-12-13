package dev.hail.ae_crystal_industries.blocks.container;

import appeng.block.AEBaseEntityBlock;
import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;

import javax.annotation.ParametersAreNonnullByDefault;

/**
 * By Deepseek V4.1 flash
 * Base block for all blocks that can be combined into a container multiblock.
 * <p>
 * The composition logic is deliberately modelled after AE2's crafting CPU: the structure has to be a solid cuboid of
 * container blocks, and at least one storage unit has to be present.
 */
@MethodsReturnNonnullByDefault
@ParametersAreNonnullByDefault
public abstract class AbstractContainerBlock<T extends ContainerBlockEntity> extends AEBaseEntityBlock<T> {

    public static final BooleanProperty FORMED = BooleanProperty.create("formed");

    protected AbstractContainerBlock() {
        super(metalProps().strength(4.2F));
        registerDefaultState(defaultBlockState().setValue(FORMED, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(FORMED);
    }

    @Override
    public BlockState updateShape(BlockState state, Direction facing, BlockState facingState, LevelAccessor level,
            BlockPos currentPos, BlockPos facingPos) {
        if (level.getBlockEntity(currentPos) instanceof ContainerBlockEntity blockEntity) {
            blockEntity.requestModelDataUpdate();
        }
        return super.updateShape(state, facing, facingState, level, currentPos, facingPos);
    }

    @Override
    public void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, BlockPos fromPos,
            boolean isMoving) {
        T blockEntity = getBlockEntity(level, pos);
        if (blockEntity != null) {
            blockEntity.updateMultiBlock(fromPos);
        }
    }

    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
        if (newState.is(state.getBlock())) {
            return;
        }

        T blockEntity = getBlockEntity(level, pos);
        if (blockEntity != null) {
            blockEntity.breakCluster();
        }

        super.onRemove(state, level, pos, newState, isMoving);
    }
}

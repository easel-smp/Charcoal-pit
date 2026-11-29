package com.easel.charcoalpit.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.core.particles.ParticleTypes;

public class BurningCharcoalBlock extends Block {

    private static final int CHECK_INTERVAL = 100;
    private static final int MAX_PROGRESS = 12;

    public static final IntegerProperty PROGRESS =
            IntegerProperty.create("progress", 0, MAX_PROGRESS);

    public BurningCharcoalBlock(Properties properties) {
        super(properties);

        registerDefaultState(
                stateDefinition.any().setValue(PROGRESS, 0)
        );
    }

    @Override
    protected void createBlockStateDefinition(
            StateDefinition.Builder<Block, BlockState> builder) {

        builder.add(PROGRESS);
    }

    @Override
    protected void onPlace(
            BlockState state,
            Level level,
            BlockPos pos,
            BlockState oldState,
            boolean movedByPiston) {

        super.onPlace(state, level, pos, oldState, movedByPiston);

        if (!level.isClientSide() && !oldState.is(this)) {
            level.scheduleTick(
                    pos,
                    this,
                    CHECK_INTERVAL + level.getRandom().nextInt(20)
            );
        }
    }

    @Override
    protected void tick(
            BlockState state,
            ServerLevel level,
            BlockPos pos,
            RandomSource random) {

        // Postpone processing if neighbouring chunks are unloaded.
        if (!areNeighboursLoaded(level, pos)) {
            level.scheduleTick(pos, this, CHECK_INTERVAL);
            return;
        }

        // Destroy the block if exposed to air.
        if (isExposedToAir(level, pos)) {
            level.setBlockAndUpdate(
                    pos, Blocks.AIR.defaultBlockState()
            );
            return;
        }

        int progress = state.getValue(PROGRESS) + 1;

        // Convert to finished charcoal.
        if (progress >= MAX_PROGRESS) {

            level.setBlockAndUpdate(
                    pos,
                    ModBlocks.FINISHED_CHARCOAL.get().defaultBlockState()
            );

            return;
        }

        // Save the current progress.
        level.setBlock(
                pos,
                state.setValue(PROGRESS, progress),
                Block.UPDATE_CLIENTS
        );

        level.scheduleTick(pos, this, CHECK_INTERVAL);
    }

    private boolean areNeighboursLoaded(Level level, BlockPos pos) {

        for (Direction direction : Direction.Plane.HORIZONTAL) {

            if (!level.hasChunkAt(pos.relative(direction))) {
                return false;
            }
        }

        return true;
    }

    @Override
    public void animateTick(
            BlockState state,
            Level level,
            BlockPos pos,
            RandomSource random) {

        if (random.nextInt(5) != 0)
            return;

        // Only generate smoke from the top layer.
        if (level.getBlockState(pos.above()).is(this))
            return;

        level.addParticle(
                ParticleTypes.CAMPFIRE_COSY_SMOKE,
                pos.getX() + 0.5,
                pos.getY() + 1.1,
                pos.getZ() + 0.5,
                0.0,
                0.07,
                0.0
        );
    }

    private boolean isExposedToAir(Level level, BlockPos pos) {

        for (Direction direction : Direction.values()) {
            if (level.getBlockState(pos.relative(direction)).isAir()) {
                return true;
            }
        }

        return false;
    }
}
package com.easel.charcoalpit.processing;

import com.easel.charcoalpit.block.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;

import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.Set;

public final class CharcoalProcessor {

    private static final int MAX_SIZE = 5;
    private static final int MAX_BLOCKS = 125;

    private static final Direction[] DIRECTIONS =
            Direction.values();

    public static int ignite(ServerLevel level, BlockPos origin) {

        if (!level.getBlockState(origin).is(BlockTags.LOGS))
            return 0;

        Set<BlockPos> logs = new HashSet<>(256);
        ArrayDeque<BlockPos> queue = new ArrayDeque<>(125);

        origin = origin.immutable();

        logs.add(origin);
        queue.add(origin);

        int minX = origin.getX();
        int maxX = origin.getX();

        int minY = origin.getY();
        int maxY = origin.getY();

        int minZ = origin.getZ();
        int maxZ = origin.getZ();

        while (!queue.isEmpty() && logs.size() < MAX_BLOCKS) {

            BlockPos current = queue.removeFirst();

            for (Direction direction : DIRECTIONS) {

                if (logs.size() >= MAX_BLOCKS)
                    break;

                BlockPos next = current.relative(direction);

                if (logs.contains(next))
                    continue;

                int nextMinX = Math.min(minX, next.getX());
                int nextMaxX = Math.max(maxX, next.getX());

                int nextMinY = Math.min(minY, next.getY());
                int nextMaxY = Math.max(maxY, next.getY());

                int nextMinZ = Math.min(minZ, next.getZ());
                int nextMaxZ = Math.max(maxZ, next.getZ());

                // Enforce maximum dimensions.
                if (nextMaxX - nextMinX >= MAX_SIZE ||
                        nextMaxY - nextMinY >= MAX_SIZE ||
                        nextMaxZ - nextMinZ >= MAX_SIZE)
                    continue;

                // Never load chunks during detection.
                if (!level.hasChunkAt(next))
                    continue;

                if (!level.getBlockState(next).is(BlockTags.LOGS))
                    continue;

                logs.add(next);
                queue.addLast(next);

                minX = nextMinX;
                maxX = nextMaxX;

                minY = nextMinY;
                maxY = nextMaxY;

                minZ = nextMinZ;
                maxZ = nextMaxZ;
            }
        }

        // Detection is complete. Now modify the world.
        var burningState =
                ModBlocks.BURNING_CHARCOAL.get().defaultBlockState();

        for (BlockPos pos : logs) {
            level.setBlockAndUpdate(pos, burningState);
        }

        return logs.size();
    }
}
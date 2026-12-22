package dev.stairloop;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.LanternBlock;
import net.minecraft.block.StairsBlock;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;

public final class StaircaseGenerator {
    public static final int SEGMENT = 4;
    private static final int SEGMENTS_BACK = 6;
    private static final int SEGMENTS_AHEAD = 20;

    private StaircaseGenerator() {}

    public static void generate(ServerWorld world, BlockPos origin) {
        int first = -SEGMENTS_BACK * SEGMENT;
        int last = SEGMENTS_AHEAD * SEGMENT;
        for (int step = first - 1; step <= last; step++) {
            boolean endCap = step < first || step == last;
            buildSlice(world, origin, step, endCap);
        }
    }

    /** One slice: 1 block deep, one block higher than the slice before. */
    private static void buildSlice(ServerWorld world, BlockPos origin, int step, boolean endCap) {
        int phase = Math.floorMod(step, SEGMENT);
        BlockState stair = Blocks.OAK_STAIRS.getDefaultState().with(StairsBlock.FACING, Direction.SOUTH);

        for (int x = -2; x <= 2; x++) {
            for (int h = -1; h <= 5; h++) {
                BlockState state;
                if (Math.abs(x) == 2) {
                    if (phase == 0) state = Blocks.STRIPPED_SPRUCE_LOG.getDefaultState();
                    else if (h <= 1) state = Blocks.STONE_BRICKS.getDefaultState();
                    else state = Blocks.SPRUCE_PLANKS.getDefaultState();
                } else if (h == -1) {
                    state = Blocks.SPRUCE_PLANKS.getDefaultState();
                } else if (h == 5) {
                    state = Blocks.DARK_OAK_PLANKS.getDefaultState();
                } else if (endCap) {
                    state = Blocks.SPRUCE_PLANKS.getDefaultState();
                } else if (h == 0) {
                    state = stair;
                } else if (h == 4 && x == 0 && phase == 2) {
                    state = Blocks.LANTERN.getDefaultState().with(LanternBlock.HANGING, true);
                } else {
                    state = Blocks.AIR.getDefaultState();
                }
                BlockPos pos = origin.add(x, step + h, step);
                world.setBlockState(pos, state, Block.NOTIFY_LISTENERS | Block.FORCE_STATE);
            }
        }
    }
}

package com.workshopcraft.morelighting.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jspecify.annotations.Nullable;

//? if >=26.1 {
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ScheduledTickAccess;
//?} else {
/*import net.minecraft.world.level.LevelAccessor;
*///?}

import java.util.List;

// two blocks tall, the lower half drops the item and keeps the mode
public class FloorLampBlock extends LightBlock {
    //? if >=1.21 && <26.3 {
    public static final MapCodec<FloorLampBlock> CODEC = simpleCodec(FloorLampBlock::new);
    //?}
    public static final EnumProperty<DoubleBlockHalf> HALF = BlockStateProperties.DOUBLE_BLOCK_HALF;
    private static final VoxelShape LOWER = Shapes.or(Block.box(4, 0, 4, 12, 1, 12), Block.box(7, 1, 7, 9, 16, 9));
    private static final VoxelShape UPPER = Shapes.or(Block.box(7, 0, 7, 9, 7, 9), Block.box(4, 7, 4, 12, 15, 12));

    public FloorLampBlock(Properties props) {
        super(props);
        registerDefaultState(defaultBlockState().setValue(HALF, DoubleBlockHalf.LOWER));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) {
        super.createBlockStateDefinition(b);
        b.add(SHADE, HALF);
    }

    //? if >=1.21 && <26.3 {
    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() { return CODEC; }
    //?}

    @Override
    protected BlockPos root(BlockState state, BlockPos pos) {
        return state.getValue(HALF) == DoubleBlockHalf.LOWER ? pos : pos.below();
    }

    @Override
    protected List<BlockPos> parts(BlockState state, BlockPos pos) {
        BlockPos lower = root(state, pos);
        return List.of(lower, lower.above());
    }

    @Override
    public @Nullable BlockState getStateForPlacement(BlockPlaceContext ctx) {
        BlockPos pos = ctx.getClickedPos();
        Level level = ctx.getLevel();
        //? if >=26.1 {
        int top = level.getMaxY();
        //?} else {
        /*int top = level.getMaxBuildHeight() - 1;
        *///?}
        if (pos.getY() >= top || !level.getBlockState(pos.above()).canBeReplaced(ctx)) return null;
        return super.getStateForPlacement(ctx);
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity by, ItemStack stack) {
        level.setBlock(pos.above(), state.setValue(HALF, DoubleBlockHalf.UPPER), Block.UPDATE_ALL);
        super.setPlacedBy(level, pos, state, by, stack);
    }

    @Override
    public boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        if (state.getValue(HALF) == DoubleBlockHalf.LOWER) return standsOn(level, pos);
        BlockState below = level.getBlockState(pos.below());
        return below.is(this) && below.getValue(HALF) == DoubleBlockHalf.LOWER;
    }

    //? if >=26.1 {
    @Override
    public BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess ticks, BlockPos pos, Direction dir,
                                  BlockPos neighbourPos, BlockState neighbour, RandomSource random) {
    //?} else {
    /*@Override
    public BlockState updateShape(BlockState state, Direction dir, BlockState neighbour, LevelAccessor level, BlockPos pos, BlockPos neighbourPos) {
    *///?}
        DoubleBlockHalf half = state.getValue(HALF);
        if (dir == (half == DoubleBlockHalf.LOWER ? Direction.UP : Direction.DOWN)) {
            boolean partner = neighbour.is(this) && neighbour.getValue(HALF) != half;
            return partner ? state : Blocks.AIR.defaultBlockState();
        }
        if (half == DoubleBlockHalf.LOWER && dir == Direction.DOWN && !standsOn(level, pos)) return Blocks.AIR.defaultBlockState();
        return state;
    }

    // creative breaking of the top must not drop the lamp from the bottom
    @Override
    //? if >=1.21 {
    public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
    //?} else {
    /*public void playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
    *///?}
        if (!level.isClientSide() && noDrops(player) && state.getValue(HALF) == DoubleBlockHalf.UPPER) {
            BlockPos below = pos.below();
            BlockState lower = level.getBlockState(below);
            if (lower.is(this) && lower.getValue(HALF) == DoubleBlockHalf.LOWER) {
                level.setBlock(below, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL | Block.UPDATE_SUPPRESS_DROPS);
                level.levelEvent(player, 2001, below, Block.getId(lower));
            }
        }
        //? if >=1.21 {
        return super.playerWillDestroy(level, pos, state, player);
        //?} else {
        /*super.playerWillDestroy(level, pos, state, player);
        *///?}
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
        return state.getValue(HALF) == DoubleBlockHalf.LOWER ? LOWER : UPPER;
    }
}

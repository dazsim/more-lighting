package com.workshopcraft.morelighting.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class CeilingLightBlock extends LightBlock {
    //? if >=1.21 && <26.3 {
    public static final MapCodec<CeilingLightBlock> CODEC = simpleCodec(CeilingLightBlock::new);
    //?}
    private static final VoxelShape SHAPE = Block.box(2, 13, 2, 14, 16, 14);

    public CeilingLightBlock(Properties props) {
        super(props);
    }

    //? if >=1.21 && <26.3 {
    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() { return CODEC; }
    //?}

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) { return SHAPE; }

    @Override
    public boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) { return hangsFrom(level, pos); }
}

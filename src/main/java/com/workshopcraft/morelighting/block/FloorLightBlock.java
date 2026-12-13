package com.workshopcraft.morelighting.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;

// a full block, so it has no finish and only switches with an empty hand, anything held is used on it as normal
public class FloorLightBlock extends LightBlock {
    //? if >=1.21 && <26.3 {
    public static final MapCodec<FloorLightBlock> CODEC = simpleCodec(FloorLightBlock::new);
    //?}

    public FloorLightBlock(Properties props) {
        super(props);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) { b.add(LIT, SHADE); }

    //? if >=1.21 && <26.3 {
    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() { return CODEC; }
    //?}

    // white is the plain panel
    @Override
    protected Shade shadeFor(DyeColor dye) { return dye == DyeColor.WHITE ? Shade.NONE : Shade.of(dye); }

    @Override
    protected boolean toggleNeedsEmptyHand() { return true; }
}

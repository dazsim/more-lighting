package com.workshopcraft.morelighting.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.BlockHitResult;

// a full block, so it has no finish and only switches with an empty hand, anything held is used on it as normal
public class FloorLightBlock extends LightBlock {
    public static final MapCodec<FloorLightBlock> CODEC = simpleCodec(FloorLightBlock::new);

    public FloorLightBlock(Properties props) {
        super(props);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) { b.add(LIT, SHADE); }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() { return CODEC; }

    @Override
    protected SoundType getSoundType(BlockState state) { return SoundType.METAL; }

    // white is the plain panel
    @Override
    protected Shade shadeFor(DyeColor dye) { return dye == DyeColor.WHITE ? Shade.NONE : Shade.of(dye); }

    @Override
    protected InteractionResult useItemOn(ItemStack held, BlockState state, Level level, BlockPos pos, Player player,
                                          InteractionHand hand, BlockHitResult hit) {
        InteractionResult r = super.useItemOn(held, state, level, pos, player, hand, hit);
        return r == InteractionResult.TRY_WITH_EMPTY_HAND && !held.isEmpty() ? InteractionResult.PASS : r;
    }
}

package com.workshopcraft.morelighting.client;
//? if >=26.1 {

import com.workshopcraft.morelighting.block.LightBlock;
import net.minecraft.client.color.block.BlockTintSource;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;

import java.util.List;
import java.util.Set;

// colours the lamp shade from its dye, the light itself stays white
public final class ShadeTint implements BlockTintSource {
    public static final List<BlockTintSource> LAYERS = List.of(new ShadeTint());

    @Override
    public int color(BlockState state) {
        return state.hasProperty(LightBlock.SHADE) ? state.getValue(LightBlock.SHADE).color() : -1;
    }

    @Override
    public Set<Property<?>> relevantProperties() { return Set.of(LightBlock.SHADE); }
}
//?}

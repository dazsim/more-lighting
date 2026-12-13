package com.workshopcraft.morelighting.block;

import com.workshopcraft.morelighting.registry.ModContent;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
//? if >=26.1 {
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
//?} else if >=1.21 {
/*import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
*///?} else {
/*import net.minecraft.nbt.CompoundTag;
*///?}

// only holds the switch mode and the last redstone level seen, nothing here is rendered
public class LightBlockEntity extends BlockEntity {
    LightMode mode = LightMode.BOTH;
    boolean powered;

    public LightBlockEntity(BlockPos pos, BlockState state) {
        super(ModContent.LIGHT_BE, pos, state);
    }

    public LightMode mode() { return mode; }

    //? if >=26.1 {
    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        mode = LightMode.byId(input.getStringOr("Mode", "both"));
        powered = input.getBooleanOr("Powered", false);
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.putString("Mode", mode.id);
        output.putBoolean("Powered", powered);
    }
    //?} else if >=1.21 {
    /*@Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        mode = LightMode.byId(tag.getString("Mode"));
        powered = tag.getBoolean("Powered");
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putString("Mode", mode.id);
        tag.putBoolean("Powered", powered);
    }
    *///?} else {
    /*@Override
    public void load(CompoundTag tag) {
        super.load(tag);
        mode = LightMode.byId(tag.getString("Mode"));
        powered = tag.getBoolean("Powered");
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putString("Mode", mode.id);
        tag.putBoolean("Powered", powered);
    }
    *///?}
}

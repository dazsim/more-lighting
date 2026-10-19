package com.workshopcraft.morelighting.block;

import com.workshopcraft.morelighting.registry.ModContent;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

// only holds the switch mode and the last redstone level seen, nothing here is rendered
public class LightBlockEntity extends BlockEntity {
    LightMode mode = LightMode.BOTH;
    boolean powered;

    public LightBlockEntity(BlockPos pos, BlockState state) {
        super(ModContent.LIGHT_BE, pos, state);
    }

    public LightMode mode() { return mode; }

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
}

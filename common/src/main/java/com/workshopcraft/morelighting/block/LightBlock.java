package com.workshopcraft.morelighting.block;

import com.workshopcraft.morelighting.registry.ModContent;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.redstone.Orientation;
import net.minecraft.world.phys.BlockHitResult;
import org.jspecify.annotations.Nullable;

import java.util.List;
import java.util.function.UnaryOperator;

public abstract class LightBlock extends BaseEntityBlock {
    public static final EnumProperty<Finish> FINISH = EnumProperty.create("finish", Finish.class);
    public static final EnumProperty<Shade> SHADE = EnumProperty.create("shade", Shade.class);
    public static final BooleanProperty LIT = BlockStateProperties.LIT;

    protected LightBlock(Properties props) {
        super(props);
        BlockState s = stateDefinition.any().setValue(LIT, false);
        if (s.hasProperty(FINISH)) s = s.setValue(FINISH, Finish.PLAIN);
        if (s.hasProperty(SHADE)) s = s.setValue(SHADE, Shade.NONE);
        registerDefaultState(s);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) { b.add(FINISH, LIT); }

    @Override
    protected RenderShape getRenderShape(BlockState state) { return RenderShape.MODEL; }

    @Override
    protected SoundType getSoundType(BlockState state) { return SoundType.LANTERN; }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) { return new LightBlockEntity(pos, state); }

    // the block that holds the mode, the floor lamp keeps it in its lower half
    protected BlockPos root(BlockState state, BlockPos pos) { return pos; }

    protected List<BlockPos> parts(BlockState state, BlockPos pos) { return List.of(pos); }

    @Override
    public @Nullable BlockState getStateForPlacement(BlockPlaceContext ctx) {
        BlockState s = defaultBlockState().setValue(LIT, true);
        return s.canSurvive(ctx.getLevel(), ctx.getClickedPos()) ? s : null;
    }

    @Override
    protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess ticks, BlockPos pos, Direction dir,
                                     BlockPos neighbourPos, BlockState neighbour, RandomSource random) {
        return state.canSurvive(level, pos) ? state : Blocks.AIR.defaultBlockState();
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity by, ItemStack stack) {
        if (level.getBlockEntity(root(state, pos)) instanceof LightBlockEntity be) be.powered = powered(level, state, pos);
    }

    private boolean powered(Level level, BlockState state, BlockPos pos) {
        for (BlockPos p : parts(state, pos)) if (level.hasNeighborSignal(p)) return true;
        return false;
    }

    protected void setAll(Level level, BlockState state, BlockPos pos, UnaryOperator<BlockState> change) {
        for (BlockPos p : parts(state, pos)) {
            BlockState cur = level.getBlockState(p);
            if (cur.is(this)) level.setBlock(p, change.apply(cur), Block.UPDATE_ALL);
        }
    }

    private @Nullable LightBlockEntity entity(Level level, BlockState state, BlockPos pos) {
        return level.getBlockEntity(root(state, pos)) instanceof LightBlockEntity be ? be : null;
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, @Nullable Orientation orientation, boolean moved) {
        if (!level.isClientSide()) checkPower(level, state, pos);
    }

    private void checkPower(Level level, BlockState state, BlockPos pos) {
        LightBlockEntity be = entity(level, state, pos);
        if (be == null) return;
        boolean power = powered(level, state, pos);
        boolean edge = power != be.powered;
        if (edge) {
            be.powered = power;
            be.setChanged();
        }
        boolean follow = be.mode == LightMode.REDSTONE || be.mode == LightMode.BOTH && edge;
        if (follow && state.getValue(LIT) != power) setAll(level, state, pos, s -> s.setValue(LIT, power));
    }

    @Override
    protected InteractionResult useItemOn(ItemStack held, BlockState state, Level level, BlockPos pos, Player player,
                                          InteractionHand hand, BlockHitResult hit) {
        if (held.is(ModContent.SCREWDRIVERS)) {
            if (!level.isClientSide()) screwdriver(level, state, pos, player);
            return InteractionResult.SUCCESS;
        }
        Finish finish = Finish.fromItem(held);
        if (finish != null && state.hasProperty(FINISH) && state.getValue(FINISH) != finish) {
            if (!level.isClientSide()) {
                setAll(level, state, pos, s -> s.setValue(FINISH, finish));
                held.consume(1, player);
                SoundType sound = finish.isWood() ? SoundType.WOOD : SoundType.STONE;
                level.playSound(null, pos, sound.getPlaceSound(), SoundSource.BLOCKS, 0.8F, 1.2F);
            }
            return InteractionResult.SUCCESS;
        }
        DyeColor dye = held.get(DataComponents.DYE);
        if (dye != null && state.hasProperty(SHADE) && state.getValue(SHADE) != shadeFor(dye)) {
            if (!level.isClientSide()) {
                setAll(level, state, pos, s -> s.setValue(SHADE, shadeFor(dye)));
                held.consume(1, player);
                level.playSound(null, pos, SoundEvents.DYE_USE, SoundSource.BLOCKS, 1.0F, 1.0F);
            }
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.TRY_WITH_EMPTY_HAND;
    }

    protected Shade shadeFor(DyeColor dye) { return Shade.of(dye); }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (level.isClientSide()) return InteractionResult.SUCCESS;
        LightBlockEntity be = entity(level, state, pos);
        if (be != null && be.mode == LightMode.REDSTONE) {
            player.sendOverlayMessage(Component.translatable("message.morelighting.redstone_only"));
            return InteractionResult.SUCCESS;
        }
        boolean lit = !state.getValue(LIT);
        setAll(level, state, pos, s -> s.setValue(LIT, lit));
        level.playSound(null, pos, SoundEvents.LEVER_CLICK, SoundSource.BLOCKS, 0.3F, lit ? 0.65F : 0.55F);
        return InteractionResult.SUCCESS;
    }

    // sneaking with an item skips useItemOn, so both loaders call this from their use block event
    public static boolean unscrew(Level level, BlockPos pos, Player player, ItemStack held) {
        if (!player.isSecondaryUseActive() || !held.is(ModContent.SCREWDRIVERS) || !player.mayBuild()) return false;
        BlockState state = level.getBlockState(pos);
        if (!(state.getBlock() instanceof LightBlock light)) return false;
        if (!level.isClientSide()) light.takeDown(level, state, pos, player);
        return true;
    }

    private void takeDown(Level level, BlockState state, BlockPos pos, Player player) {
        level.playSound(null, pos, SoundEvents.CROSSBOW_LOADING_MIDDLE.value(), SoundSource.BLOCKS, 0.5F, 1.3F);
        level.destroyBlock(root(state, pos), !player.preventsBlockDrops(), player);
    }

    private void screwdriver(Level level, BlockState state, BlockPos pos, Player player) {
        if (player.isSecondaryUseActive()) {
            takeDown(level, state, pos, player);
            return;
        }
        LightBlockEntity be = entity(level, state, pos);
        if (be == null) return;
        be.mode = be.mode.next();
        be.powered = powered(level, state, pos);
        be.setChanged();
        if (be.mode == LightMode.REDSTONE && state.getValue(LIT) != be.powered) {
            boolean lit = be.powered;
            setAll(level, state, pos, s -> s.setValue(LIT, lit));
        }
        player.sendOverlayMessage(Component.translatable("message.morelighting.mode." + be.mode.id));
        level.playSound(null, pos, SoundEvents.TRIPWIRE_CLICK_ON, SoundSource.BLOCKS, 0.6F, 1.6F);
    }

    protected static boolean hangsFrom(LevelReader level, BlockPos pos) {
        return Block.canSupportCenter(level, pos.above(), Direction.DOWN);
    }

    protected static boolean standsOn(LevelReader level, BlockPos pos) {
        return Block.canSupportCenter(level, pos.below(), Direction.UP);
    }
}

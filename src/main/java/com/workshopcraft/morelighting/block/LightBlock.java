package com.workshopcraft.morelighting.block;

import com.workshopcraft.workshopcore.screwdriver.ScrewdriverContext;
import com.workshopcraft.workshopcore.screwdriver.ScrewdriverResult;
import com.workshopcraft.workshopcore.screwdriver.ScrewdriverTarget;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jspecify.annotations.Nullable;
//? if >=26.1 {
import net.minecraft.core.component.DataComponents;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.redstone.Orientation;
//?} else {
/*import net.minecraft.world.item.DyeItem;
import net.minecraft.world.level.LevelAccessor;
*///?}
//? if >=1.21 && <26.1 {
/*import net.minecraft.world.ItemInteractionResult;
*///?}

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.function.UnaryOperator;

public abstract class LightBlock extends BaseEntityBlock implements ScrewdriverTarget {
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
    public RenderShape getRenderShape(BlockState state) { return RenderShape.MODEL; }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) { return new LightBlockEntity(pos, state); }

    // the block that holds the mode, the floor lamp keeps it in its lower half
    protected BlockPos root(BlockState state, BlockPos pos) { return pos; }

    protected List<BlockPos> parts(BlockState state, BlockPos pos) { return List.of(pos); }

    // the floor light is a full block, so anything held is used on it as normal
    protected boolean toggleNeedsEmptyHand() { return false; }

    @Override
    public @Nullable BlockState getStateForPlacement(BlockPlaceContext ctx) {
        BlockState s = defaultBlockState().setValue(LIT, true);
        return s.canSurvive(ctx.getLevel(), ctx.getClickedPos()) ? s : null;
    }

    //? if >=26.1 {
    @Override
    public BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess ticks, BlockPos pos, Direction dir,
                                  BlockPos neighbourPos, BlockState neighbour, RandomSource random) {
    //?} else {
    /*@Override
    public BlockState updateShape(BlockState state, Direction dir, BlockState neighbour, LevelAccessor level, BlockPos pos, BlockPos neighbourPos) {
    *///?}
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
    //? if >=26.1 {
    public void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, @Nullable Orientation orientation, boolean moved) {
    //?} else {
    /*public void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, BlockPos from, boolean moved) {
    *///?}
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

    //? if >=26.1 {
    @Override
    public InteractionResult useItemOn(ItemStack held, BlockState state, Level level, BlockPos pos, Player player,
                                       InteractionHand hand, BlockHitResult hit) {
        if (applyItem(held, state, level, pos, player)) return InteractionResult.SUCCESS;
        return toggleNeedsEmptyHand() && !held.isEmpty() ? InteractionResult.PASS : InteractionResult.TRY_WITH_EMPTY_HAND;
    }

    @Override
    public InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        return toggle(state, level, pos, player);
    }
    //?} else if >=1.21 {
    /*@Override
    public ItemInteractionResult useItemOn(ItemStack held, BlockState state, Level level, BlockPos pos, Player player,
                                           InteractionHand hand, BlockHitResult hit) {
        if (applyItem(held, state, level, pos, player)) return ItemInteractionResult.SUCCESS;
        return toggleNeedsEmptyHand() && !held.isEmpty() ? ItemInteractionResult.SKIP_DEFAULT_BLOCK_INTERACTION
                : ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    @Override
    public InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        return toggle(state, level, pos, player);
    }
    *///?} else {
    /*@Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        ItemStack held = player.getItemInHand(hand);
        if (applyItem(held, state, level, pos, player)) return InteractionResult.sidedSuccess(level.isClientSide());
        if (hand != InteractionHand.MAIN_HAND || toggleNeedsEmptyHand() && !held.isEmpty()) return InteractionResult.PASS;
        return toggle(state, level, pos, player);
    }
    *///?}

    // a finish or dye used on the light, true when it was taken
    private boolean applyItem(ItemStack held, BlockState state, Level level, BlockPos pos, Player player) {
        Finish finish = Finish.fromItem(held);
        if (finish != null && state.hasProperty(FINISH) && state.getValue(FINISH) != finish) {
            if (!level.isClientSide()) {
                setAll(level, state, pos, s -> s.setValue(FINISH, finish));
                consume(held, player);
                //? if >=26.4 {
                /*SoundEvent place = (finish.isWood() ? SoundEvents.WOOD : SoundEvents.STONE).placeSound().orElseThrow().value();
                *///?} else {
                SoundEvent place = finish.isWood() ? SoundEvents.WOOD_PLACE : SoundEvents.STONE_PLACE;
                //?}
                level.playSound(null, pos, place, SoundSource.BLOCKS, 0.8F, 1.2F);
            }
            return true;
        }
        DyeColor dye = dyeOf(held);
        if (dye != null && state.hasProperty(SHADE) && state.getValue(SHADE) != shadeFor(dye)) {
            if (!level.isClientSide()) {
                setAll(level, state, pos, s -> s.setValue(SHADE, shadeFor(dye)));
                consume(held, player);
                level.playSound(null, pos, SoundEvents.DYE_USE, SoundSource.BLOCKS, 1.0F, 1.0F);
            }
            return true;
        }
        return false;
    }

    private static @Nullable DyeColor dyeOf(ItemStack held) {
        //? if >=26.1 {
        return held.get(DataComponents.DYE);
        //?} else {
        /*return held.getItem() instanceof DyeItem d ? d.getDyeColor() : null;
        *///?}
    }

    private static void consume(ItemStack held, Player player) {
        //? if >=1.21 {
        held.consume(1, player);
        //?} else {
        /*if (!player.getAbilities().instabuild) held.shrink(1);
        *///?}
    }

    protected static boolean noDrops(Player player) {
        //? if >=26.1 {
        return player.preventsBlockDrops();
        //?} else {
        /*return player.isCreative();
        *///?}
    }

    protected Shade shadeFor(DyeColor dye) { return Shade.of(dye); }

    private InteractionResult toggle(BlockState state, Level level, BlockPos pos, Player player) {
        if (level.isClientSide()) return InteractionResult.SUCCESS;
        LightBlockEntity be = entity(level, state, pos);
        if (be != null && be.mode == LightMode.REDSTONE) {
            overlay(player, Component.translatable("message.morelighting.redstone_only"));
            return InteractionResult.SUCCESS;
        }
        boolean lit = !state.getValue(LIT);
        setAll(level, state, pos, s -> s.setValue(LIT, lit));
        level.playSound(null, pos, SoundEvents.LEVER_CLICK, SoundSource.BLOCKS, 0.3F, lit ? 0.65F : 0.55F);
        return InteractionResult.SUCCESS;
    }

    private static void overlay(Player player, Component message) {
        //? if >=26.1 {
        player.sendOverlayMessage(message);
        //?} else {
        /*player.displayClientMessage(message, true);
        *///?}
    }

    @Override
    public ScrewdriverResult useScrewdriver(ScrewdriverContext ctx) {
        if (ctx.isClientSide()) return ScrewdriverResult.SUCCESS;
        if (ctx.sneaking()) {
            takeDown(ctx.level(), ctx.state(), ctx.pos(), ctx.player());
        } else {
            cycleMode(ctx);
        }
        return ScrewdriverResult.SUCCESS;
    }

    private void takeDown(Level level, BlockState state, BlockPos pos, Player player) {
        //? if >=1.21 {
        level.playSound(null, pos, SoundEvents.CROSSBOW_LOADING_MIDDLE.value(), SoundSource.BLOCKS, 0.5F, 1.3F);
        //?} else {
        /*level.playSound(null, pos, SoundEvents.CROSSBOW_LOADING_MIDDLE, SoundSource.BLOCKS, 0.5F, 1.3F);
        *///?}
        level.destroyBlock(root(state, pos), !noDrops(player), player);
    }

    private void cycleMode(ScrewdriverContext ctx) {
        Level level = ctx.level();
        BlockState state = ctx.state();
        BlockPos pos = ctx.pos();
        LightBlockEntity be = entity(level, state, pos);
        if (be == null) return;
        be.mode = be.mode.next();
        be.powered = powered(level, state, pos);
        be.setChanged();
        if (be.mode == LightMode.REDSTONE && state.getValue(LIT) != be.powered) {
            boolean lit = be.powered;
            setAll(level, state, pos, s -> s.setValue(LIT, lit));
        }
        ctx.overlay(Component.translatable("message.morelighting.mode." + be.mode.id));
        ctx.click();
    }

    protected static boolean hangsFrom(LevelReader level, BlockPos pos) {
        return Block.canSupportCenter(level, pos.above(), Direction.DOWN);
    }

    protected static boolean standsOn(LevelReader level, BlockPos pos) {
        return Block.canSupportCenter(level, pos.below(), Direction.UP);
    }

    // shapes for each horizontal facing from the north one
    protected static Map<Direction, VoxelShape> horizontal(VoxelShape north) {
        //? if >=26.1 {
        return Shapes.rotateHorizontal(north);
        //?} else {
        /*Map<Direction, VoxelShape> out = new EnumMap<>(Direction.class);
        for (Direction d : Direction.Plane.HORIZONTAL) {
            VoxelShape[] shape = {Shapes.empty()};
            north.forAllBoxes((x1, y1, z1, x2, y2, z2) -> {
                VoxelShape box = switch (d) {
                    case EAST -> Shapes.box(1 - z2, y1, x1, 1 - z1, y2, x2);
                    case SOUTH -> Shapes.box(1 - x2, y1, 1 - z2, 1 - x1, y2, 1 - z1);
                    case WEST -> Shapes.box(z1, y1, 1 - x2, z2, y2, 1 - x1);
                    default -> Shapes.box(x1, y1, z1, x2, y2, z2);
                };
                shape[0] = Shapes.or(shape[0], box);
            });
            out.put(d, shape[0]);
        }
        return out;
        *///?}
    }
}

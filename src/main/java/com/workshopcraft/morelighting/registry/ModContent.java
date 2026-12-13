package com.workshopcraft.morelighting.registry;

import com.workshopcraft.morelighting.MoreLighting;
import com.workshopcraft.morelighting.block.CeilingLightBlock;
import com.workshopcraft.morelighting.block.DownlightBlock;
import com.workshopcraft.morelighting.block.Finish;
import com.workshopcraft.morelighting.block.FloorLampBlock;
import com.workshopcraft.morelighting.block.FloorLightBlock;
import com.workshopcraft.morelighting.block.LightBlock;
import com.workshopcraft.morelighting.block.LightBlockEntity;
import com.workshopcraft.morelighting.block.PendantLightBlock;
import com.workshopcraft.morelighting.block.Shade;
import com.workshopcraft.morelighting.block.StripLightBlock;
import com.workshopcraft.morelighting.block.TableLampBlock;
import com.workshopcraft.morelighting.block.WallLightBlock;
import com.workshopcraft.morelighting.item.LightItem;
import com.workshopcraft.workshopcore.screwdriver.Screwdrivers;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;

//? if <1.21 {
/*import com.workshopcraft.morelighting.item.NbtShapedRecipe;
*///?}
//? if >=26.1 {
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
//?}

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.BiConsumer;
import java.util.function.Function;

public final class ModContent {
    private record Type(String name, Function<BlockBehaviour.Properties, LightBlock> make, int light, boolean shaded) {}

    private static final List<Type> TYPES = List.of(
            new Type("ceiling_light", CeilingLightBlock::new, 14, false),
            new Type("pendant_light", PendantLightBlock::new, 13, true),
            new Type("downlight", DownlightBlock::new, 11, false),
            new Type("strip_light", StripLightBlock::new, 8, false),
            new Type("wall_light", WallLightBlock::new, 10, false),
            new Type("table_lamp", TableLampBlock::new, 10, true),
            new Type("floor_lamp", FloorLampBlock::new, 12, true),
            new Type("floor_light", FloorLightBlock::new, 15, true));

    public static final Map<String, LightBlock> BLOCKS = new LinkedHashMap<>();
    public static final Map<String, LightItem> ITEMS = new LinkedHashMap<>();
    public static Item BULB;
    public static BlockEntityType<LightBlockEntity> LIGHT_BE;
    public static CreativeModeTab TAB;
    //? if <1.21 {
    /*public static final NbtShapedRecipe.Serializer NBT_SHAPED = new NbtShapedRecipe.Serializer();
    *///?}

    private ModContent() {}

    private static int light(BlockState s, int level) {
        if (!s.getValue(LightBlock.LIT)) return 0;
        if (s.hasProperty(FloorLampBlock.HALF) && s.getValue(FloorLampBlock.HALF) == DoubleBlockHalf.LOWER) return 0;
        return level;
    }

    public static void registerBlocks(BiConsumer<Identifier, Block> r) {
        for (Type t : TYPES) {
            Identifier id = MoreLighting.id(t.name);
            BlockBehaviour.Properties props = BlockBehaviour.Properties.of()
                    //? if >=26.1 {
                    .setId(ResourceKey.create(Registries.BLOCK, id))
                    //?}
                    .mapColor(MapColor.METAL)
                    .lightLevel(s -> light(s, t.light));
            // the floor light is a full block you walk on, the rest are small fittings
            if (t.name.equals("floor_light")) props.strength(1.5F, 6.0F).sound(SoundType.METAL);
            else props.strength(0.5F).noOcclusion().pushReaction(PushReaction.DESTROY).sound(SoundType.LANTERN);
            LightBlock block = t.make.apply(props);
            BLOCKS.put(t.name, block);
            r.accept(id, block);
        }
    }

    private static Item.Properties item(String name) {
        //? if >=26.1 {
        return new Item.Properties().setId(ResourceKey.create(Registries.ITEM, MoreLighting.id(name)));
        //?} else {
        /*return new Item.Properties();
        *///?}
    }

    private static Item.Properties blockItem(String name) {
        //? if >=26.1 {
        return item(name).useBlockDescriptionPrefix();
        //?} else {
        /*return item(name);
        *///?}
    }

    public static void registerItems(BiConsumer<Identifier, Item> r) {
        for (Type t : TYPES) {
            LightItem item = new LightItem(BLOCKS.get(t.name), t.shaded, blockItem(t.name));
            ITEMS.put(t.name, item);
            r.accept(MoreLighting.id(t.name), item);
        }
        BULB = new Item(item("bulb"));
        r.accept(MoreLighting.id("bulb"), BULB);
        Screwdrivers.alias(MoreLighting.id("screwdriver"));
    }

    public static void registerBlockEntities(BiConsumer<Identifier, BlockEntityType<?>> r) {
        //? if >=26.1 {
        LIGHT_BE = new BlockEntityType<>(LightBlockEntity::new, Set.copyOf(BLOCKS.values()));
        //?} else {
        /*LIGHT_BE = BlockEntityType.Builder.of(LightBlockEntity::new, BLOCKS.values().toArray(Block[]::new)).build(null);
        *///?}
        r.accept(MoreLighting.id("light"), LIGHT_BE);
    }

    // 1.20.1 recipe results drop item nbt, so the finished and coloured recipes use this serializer
    public static void registerRecipeSerializers(BiConsumer<Identifier, RecipeSerializer<?>> r) {
        //? if <1.21 {
        /*r.accept(MoreLighting.id("shaped_nbt"), NBT_SHAPED);
        *///?}
    }

    private static final Object[][] EXAMPLES = {
            {"pendant_light", Finish.OAK, Shade.GREEN}, {"pendant_light", Finish.BLACK_CONCRETE, Shade.WHITE},
            {"ceiling_light", Finish.SPRUCE, Shade.NONE}, {"wall_light", Finish.CHERRY, Shade.NONE},
            {"table_lamp", Finish.DARK_OAK, Shade.ORANGE}, {"table_lamp", Finish.WHITE_CONCRETE, Shade.LIGHT_BLUE},
            {"floor_lamp", Finish.BIRCH, Shade.NONE}, {"floor_lamp", Finish.GRAY_CONCRETE, Shade.RED},
            {"strip_light", Finish.WHITE_CONCRETE, Shade.NONE}, {"downlight", Finish.BLACK_CONCRETE, Shade.NONE}};

    private static final Shade[] FLOOR_COLOURS = {Shade.LIGHT_GRAY, Shade.GRAY, Shade.BLACK, Shade.BROWN, Shade.RED, Shade.ORANGE,
            Shade.YELLOW, Shade.LIME, Shade.GREEN, Shade.CYAN, Shade.LIGHT_BLUE, Shade.BLUE, Shade.PURPLE, Shade.MAGENTA, Shade.PINK};

    public static void registerCreativeTabs(BiConsumer<Identifier, CreativeModeTab> r) {
        TAB = CreativeModeTab.builder(CreativeModeTab.Row.TOP, 0)
                .title(Component.translatable("itemGroup." + MoreLighting.MOD_ID))
                .icon(() -> LightItem.finished(ITEMS.get("pendant_light"), Finish.OAK, Shade.GREEN))
                .displayItems((params, out) -> {
                    out.accept(BULB);
                    out.accept(Screwdrivers.item());
                    ITEMS.values().forEach(out::accept);
                    for (Object[] e : EXAMPLES) out.accept(LightItem.finished(ITEMS.get((String) e[0]), (Finish) e[1], (Shade) e[2]));
                    for (Shade c : FLOOR_COLOURS) out.accept(LightItem.coloured(ITEMS.get("floor_light"), c));
                })
                .build();
        r.accept(MoreLighting.id("main"), TAB);
    }

    public static Block[] shadedBlocks() {
        return BLOCKS.values().stream().filter(b -> b.defaultBlockState().hasProperty(LightBlock.SHADE)).toArray(Block[]::new);
    }

    public static <T> BiConsumer<Identifier, T> direct(Registry<? super T> registry) {
        return (id, value) -> Registry.register(registry, id, value);
    }

    public static void registerAllDirect() {
        registerBlocks(direct(BuiltInRegistries.BLOCK));
        registerItems(direct(BuiltInRegistries.ITEM));
        registerBlockEntities(direct(BuiltInRegistries.BLOCK_ENTITY_TYPE));
        registerRecipeSerializers(direct(BuiltInRegistries.RECIPE_SERIALIZER));
        registerCreativeTabs(direct(BuiltInRegistries.CREATIVE_MODE_TAB));
    }
}

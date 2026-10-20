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
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import org.jspecify.annotations.Nullable;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.BiConsumer;
import java.util.function.Function;

public final class ModContent {
    // More Storage's screwdriver goes in here too, so whichever one exists works on the lights
    public static final TagKey<Item> SCREWDRIVERS = TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath("c", "tools/screwdriver"));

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
    public static @Nullable Item SCREWDRIVER;
    public static BlockEntityType<LightBlockEntity> LIGHT_BE;
    public static CreativeModeTab TAB;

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
                    .setId(ResourceKey.create(Registries.BLOCK, id))
                    .mapColor(MapColor.METAL)
                    .lightLevel(s -> light(s, t.light));
            // the floor light is a full block you walk on, the rest are small fittings
            if (t.name.equals("floor_light")) props.strength(1.5F, 6.0F);
            else props.strength(0.5F).noOcclusion().pushReaction(PushReaction.DESTROY);
            LightBlock block = t.make.apply(props);
            BLOCKS.put(t.name, block);
            r.accept(id, block);
        }
    }

    private static Item.Properties item(String name) {
        return new Item.Properties().setId(ResourceKey.create(Registries.ITEM, MoreLighting.id(name)));
    }

    public static void registerItems(BiConsumer<Identifier, Item> r, boolean ownScrewdriver) {
        for (Type t : TYPES) {
            LightItem item = new LightItem(BLOCKS.get(t.name), t.shaded, item(t.name).useBlockDescriptionPrefix());
            ITEMS.put(t.name, item);
            r.accept(MoreLighting.id(t.name), item);
        }
        BULB = new Item(item("bulb"));
        r.accept(MoreLighting.id("bulb"), BULB);
        if (ownScrewdriver) {
            SCREWDRIVER = new Item(item("screwdriver").stacksTo(1));
            r.accept(MoreLighting.id("screwdriver"), SCREWDRIVER);
        }
    }

    public static void registerBlockEntities(BiConsumer<Identifier, BlockEntityType<?>> r) {
        LIGHT_BE = new BlockEntityType<>(LightBlockEntity::new, Set.copyOf(BLOCKS.values()));
        r.accept(MoreLighting.id("light"), LIGHT_BE);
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
                    if (SCREWDRIVER != null) out.accept(SCREWDRIVER);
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

    public static void registerAllDirect(boolean ownScrewdriver) {
        registerBlocks(direct(BuiltInRegistries.BLOCK));
        registerItems(direct(BuiltInRegistries.ITEM), ownScrewdriver);
        registerBlockEntities(direct(BuiltInRegistries.BLOCK_ENTITY_TYPE));
        registerCreativeTabs(direct(BuiltInRegistries.CREATIVE_MODE_TAB));
    }
}

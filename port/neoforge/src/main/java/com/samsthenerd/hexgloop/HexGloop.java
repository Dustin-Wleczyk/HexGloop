package com.samsthenerd.hexgloop;

import at.petrak.hexcasting.api.HexRegistries;
import at.petrak.hexcasting.api.casting.ActionRegistryEntry;
import at.petrak.hexcasting.api.casting.math.HexDir;
import at.petrak.hexcasting.api.casting.math.HexPattern;
import at.petrak.hexcasting.api.misc.MediaConstants;
import at.petrak.hexcasting.common.items.storage.ItemSpellbook;
import at.petrak.hexcasting.common.lib.HexAttributes;
import at.petrak.hexcasting.common.lib.HexCreativeTabs;
import at.petrak.hexcasting.forge.cap.HexCapabilities;
import com.samsthenerd.hexgloop.blockentities.BlockEntityPedestal;
import com.samsthenerd.hexgloop.blockentities.SlateChestEntity;
import com.samsthenerd.hexgloop.blockentities.ConjuredRedstoneEntity;
import com.samsthenerd.hexgloop.blocks.Accelerator;
import com.samsthenerd.hexgloop.blocks.SlateChest;
import com.samsthenerd.hexgloop.blocks.ConjuredRedstone;
import com.samsthenerd.hexgloop.casting.AcceleratorBoost;
import com.samsthenerd.hexgloop.casting.GloopyChestLoci;
import com.samsthenerd.hexgloop.blocks.IoticDial;
import com.samsthenerd.hexgloop.blockentities.IoticDialEntity;
import com.samsthenerd.hexgloop.casting.ReadBlockIota;
import at.petrak.hexcasting.common.casting.actions.spells.OpMakePackagedSpell;
import com.samsthenerd.hexgloop.casting.Athena;
import com.samsthenerd.hexgloop.casting.AcknowledgeTruename;
import com.samsthenerd.hexgloop.casting.RenewTruename;
import com.samsthenerd.hexgloop.casting.SentinelBedAmbit;
import com.samsthenerd.hexgloop.casting.GloopifactRead;
import com.samsthenerd.hexgloop.casting.GloopifactWrite;
import com.samsthenerd.hexgloop.casting.Gloopimind;
import com.samsthenerd.hexgloop.casting.InventortyInventoryNames;
import com.samsthenerd.hexgloop.casting.InventortyInventorySizes;
import com.samsthenerd.hexgloop.casting.InventortySlotType;
import com.samsthenerd.hexgloop.casting.InventortySlotCount;
import com.samsthenerd.hexgloop.casting.InventortyTransfer;
import com.samsthenerd.hexgloop.items.Inventorty;
import com.samsthenerd.hexgloop.items.CastingPotion;
import com.samsthenerd.hexgloop.items.CastingPotionBrewing;
import com.samsthenerd.hexgloop.items.Gloopifact;
import com.samsthenerd.hexgloop.items.HandMirror;
import com.samsthenerd.hexgloop.items.HeartPigment;
import com.samsthenerd.hexgloop.items.HexBlade;
import com.samsthenerd.hexgloop.items.HexPickaxe;
import com.samsthenerd.hexgloop.casting.ReadHotbar;
import com.samsthenerd.hexgloop.casting.ReadMapColor;
import com.samsthenerd.hexgloop.casting.PaintCanvas;
import com.samsthenerd.hexgloop.casting.SelectHotbar;
import com.samsthenerd.hexgloop.casting.SwapHands;
import com.samsthenerd.hexgloop.casting.WriteBlockIota;
import com.samsthenerd.hexgloop.misc.BlockIotas;
import com.samsthenerd.hexgloop.blocks.BlockPedestal;
import com.samsthenerd.hexgloop.blocks.BlockSlateLamp;
import com.samsthenerd.hexgloop.blocks.BlockEnlightenedCollision;
import com.samsthenerd.hexgloop.casting.AssertTrue;
import com.samsthenerd.hexgloop.casting.CheckAmbit;
import com.samsthenerd.hexgloop.casting.ConjureTastyTreat;
import com.samsthenerd.hexgloop.casting.ConjureRedstone;
import com.samsthenerd.hexgloop.casting.ReadRedstone;
import com.samsthenerd.hexgloop.casting.EntityInDimension;
import com.samsthenerd.hexgloop.casting.DispenseItem;
import com.samsthenerd.hexgloop.casting.StoneCut;
import com.samsthenerd.hexgloop.casting.NoOp;
import com.samsthenerd.hexgloop.casting.TagQueries;
import com.samsthenerd.hexgloop.casting.OrchardReflection;
import com.samsthenerd.hexgloop.casting.SetWheelLabel;
import com.samsthenerd.hexgloop.misc.wnboi.WheelLabel;
import com.samsthenerd.hexgloop.misc.wnboi.WheelSelection;
import com.samsthenerd.hexgloop.casting.mirror.MirrorBindings;
import com.samsthenerd.hexgloop.items.ItemMindJar;
import com.samsthenerd.hexgloop.items.PatternScript;
import com.samsthenerd.hexgloop.items.SlateCanvasItem;
import com.samsthenerd.hexgloop.items.SlateInscriber;
import com.samsthenerd.hexgloop.items.AkashicLibraryCard;
import com.samsthenerd.hexgloop.items.MindWrench;
import com.samsthenerd.hexgloop.recipes.CoveredSpellbookRecipe;
import com.samsthenerd.hexgloop.recipes.ItemFlayingRecipe;
import com.samsthenerd.hexgloop.recipes.SealMultiFocusRecipe;
import com.samsthenerd.hexgloop.recipes.GloopDyeRecipe;
import com.samsthenerd.hexgloop.items.GloopDye;
import com.samsthenerd.hexgloop.client.DyeableStaffPack;
import com.samsthenerd.hexgloop.casting.FocalJewelry;
import at.petrak.hexcasting.common.items.storage.ItemFocus;
import at.petrak.hexcasting.common.items.ItemStaff;
import com.samsthenerd.hexgloop.network.OpenCastingGrid;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.component.Consumables;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.StainedGlassBlock;
import net.minecraft.world.level.block.WoolCarpetBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.BannerPattern;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.EntityStruckByLightningEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.transfer.item.VanillaContainerWrapper;

import java.util.List;

@Mod(HexGloop.ID)
public final class HexGloop {
    public static final String ID = "hexgloop";
    private static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(ID);
    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(ID);
    private static final DeferredRegister<BlockEntityType<?>> ENTITIES = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, ID);
    private static final DeferredRegister<RecipeType<?>> TYPES = DeferredRegister.create(Registries.RECIPE_TYPE, ID);
    private static final DeferredRegister<RecipeSerializer<?>> SERIALIZERS = DeferredRegister.create(Registries.RECIPE_SERIALIZER, ID);
    private static final DeferredRegister<ActionRegistryEntry> ACTIONS = DeferredRegister.create(HexRegistries.ACTION, ID);

    public static final net.neoforged.neoforge.registries.DeferredBlock<com.samsthenerd.hexgloop.blocks.WaveLocus> WAVE_LOCUS =
            BLOCKS.registerBlock("wave_locus", com.samsthenerd.hexgloop.blocks.WaveLocus::new, () ->
                    BlockBehaviour.Properties.ofFullCopy(Blocks.DEEPSLATE_TILES).strength(4.0f, 4.0f)
                            .requiresCorrectToolForDrops().lightLevel(state -> state.getValue(
                                    at.petrak.hexcasting.api.block.circle.BlockCircleComponent.ENERGIZED) ? 7 : 0));
    public static final net.neoforged.neoforge.registries.DeferredItem<BlockItem> WAVE_LOCUS_ITEM =
            ITEMS.registerSimpleBlockItem(WAVE_LOCUS);
    public static final net.neoforged.neoforge.registries.DeferredBlock<com.samsthenerd.hexgloop.blocks.Syncetrix> SYNCETRIX =
            BLOCKS.registerBlock("syncetrix", com.samsthenerd.hexgloop.blocks.Syncetrix::new, () ->
                    BlockBehaviour.Properties.ofFullCopy(Blocks.DEEPSLATE_TILES).strength(4.0f, 4.0f)
                            .requiresCorrectToolForDrops().lightLevel(state -> state.getValue(
                                    at.petrak.hexcasting.api.block.circle.BlockCircleComponent.ENERGIZED) ? 10 : 0));
    public static final net.neoforged.neoforge.registries.DeferredItem<BlockItem> SYNCETRIX_ITEM =
            ITEMS.registerSimpleBlockItem(SYNCETRIX);

    public static final net.neoforged.neoforge.registries.DeferredBlock<Accelerator> ACCELERATOR =
            BLOCKS.registerBlock("accelerator", Accelerator::new, () ->
                    BlockBehaviour.Properties.of().sound(SoundType.COPPER).strength(4f, 4f)
                            .requiresCorrectToolForDrops().lightLevel(state -> state.getValue(Accelerator.ENERGIZED) ? 7 : 0));
    public static final net.neoforged.neoforge.registries.DeferredItem<BlockItem> ACCELERATOR_ITEM =
            ITEMS.registerSimpleBlockItem(ACCELERATOR);

    public static final net.neoforged.neoforge.registries.DeferredBlock<SlateChest> SLATE_CHEST =
            BLOCKS.registerBlock("slate_chest", properties -> new SlateChest(properties, false),
                    HexGloop::slateChestProperties);
    public static final net.neoforged.neoforge.registries.DeferredBlock<SlateChest> GLOOPY_SLATE_CHEST =
            BLOCKS.registerBlock("gloopy_slate_chest", properties -> new SlateChest(properties, true),
                    HexGloop::slateChestProperties);
    public static final net.neoforged.neoforge.registries.DeferredItem<BlockItem> SLATE_CHEST_ITEM =
            ITEMS.registerSimpleBlockItem(SLATE_CHEST);
    public static final net.neoforged.neoforge.registries.DeferredItem<BlockItem> GLOOPY_SLATE_CHEST_ITEM =
            ITEMS.registerSimpleBlockItem(GLOOPY_SLATE_CHEST);
    public static final net.neoforged.neoforge.registries.DeferredHolder<BlockEntityType<?>, BlockEntityType<SlateChestEntity>> SLATE_CHEST_ENTITY =
            ENTITIES.register("slate_chest_tile",
                    () -> new BlockEntityType<>(SlateChestEntity::new, SLATE_CHEST.get(), GLOOPY_SLATE_CHEST.get()));

    private static BlockBehaviour.Properties slateChestProperties() {
        return BlockBehaviour.Properties.ofFullCopy(Blocks.DEEPSLATE_TILES).strength(4f, 4f)
                .requiresCorrectToolForDrops().noOcclusion();
    }

    public static final net.neoforged.neoforge.registries.DeferredBlock<Block> SENTINEL_BED =
            BLOCKS.registerBlock("sentinel_bed", Block::new,
                    () -> BlockBehaviour.Properties.ofFullCopy(Blocks.DEEPSLATE_TILES).strength(4f, 6f));
    public static final net.neoforged.neoforge.registries.DeferredItem<net.minecraft.world.item.BlockItem> SENTINEL_BED_ITEM =
            ITEMS.registerSimpleBlockItem(SENTINEL_BED);
    public static final net.neoforged.neoforge.registries.DeferredBlock<GloopEnergizerBlock> ENERGIZER =
            BLOCKS.registerBlock("gloop_energizer", GloopEnergizerBlock::new,
                    () -> BlockBehaviour.Properties.ofFullCopy(Blocks.NETHERITE_BLOCK).strength(25, 1200));
    public static final net.neoforged.neoforge.registries.DeferredBlock<IoticDial> IOTIC_DIAL =
            BLOCKS.registerBlock("iotic_dial", IoticDial::new,
                    () -> BlockBehaviour.Properties.ofFullCopy(Blocks.AMETHYST_BLOCK).strength(4f, 4f).noOcclusion()
                        .requiresCorrectToolForDrops());
    public static final net.neoforged.neoforge.registries.DeferredItem<net.minecraft.world.item.BlockItem> IOTIC_DIAL_ITEM =
            ITEMS.registerSimpleBlockItem(IOTIC_DIAL);
    public static final net.neoforged.neoforge.registries.DeferredHolder<BlockEntityType<?>, BlockEntityType<IoticDialEntity>> IOTIC_DIAL_ENTITY =
            ENTITIES.register("iotic_dial_tile", () -> new BlockEntityType<>(IoticDialEntity::new, IOTIC_DIAL.get()));
    public static final net.neoforged.neoforge.registries.DeferredBlock<ConjuredRedstone> CONJURED_REDSTONE =
            BLOCKS.registerBlock("conjured_redstone", ConjuredRedstone::new,
                    () -> BlockBehaviour.Properties.ofFullCopy(Blocks.AMETHYST_BLOCK).strength(1.5f, 6f).noOcclusion());
    public static final net.neoforged.neoforge.registries.DeferredItem<net.minecraft.world.item.BlockItem> CONJURED_REDSTONE_ITEM =
            ITEMS.registerSimpleBlockItem(CONJURED_REDSTONE);
    public static final net.neoforged.neoforge.registries.DeferredHolder<BlockEntityType<?>, BlockEntityType<ConjuredRedstoneEntity>> CONJURED_REDSTONE_ENTITY =
            ENTITIES.register("conjured_redstone_tile",
                    () -> new BlockEntityType<>(ConjuredRedstoneEntity::new, CONJURED_REDSTONE.get()));
    public static final net.neoforged.neoforge.registries.DeferredBlock<Block> CHARGED =
            BLOCKS.registerBlock("charged_amethyst_block", Block::new,
                    () -> BlockBehaviour.Properties.ofFullCopy(Blocks.AMETHYST_BLOCK).strength(5, 6));
    public static final net.neoforged.neoforge.registries.DeferredBlock<StainedGlassBlock> HEXXED_GLASS =
            BLOCKS.registerBlock("hexxed_glass", properties -> new StainedGlassBlock(DyeColor.PINK, properties),
                    () -> BlockBehaviour.Properties.ofFullCopy(Blocks.GLASS).strength(0.3f, 0.3f).noOcclusion());
    public static final net.neoforged.neoforge.registries.DeferredBlock<BlockSlateLamp> SLATE_LAMP =
            BLOCKS.registerBlock("slate_lamp", BlockSlateLamp::new,
                    () -> BlockBehaviour.Properties.ofFullCopy(Blocks.AMETHYST_BLOCK).strength(4, 4)
                            .lightLevel(BlockSlateLamp::light));
    // The casting screen divides grid spacing by this zoom.
    private static final AttributeModifier CARPET_GRID_ZOOM = new AttributeModifier(
            id("thinking_carpet"), 1.0 / 0.9 - 1.0, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
    public static final net.neoforged.neoforge.registries.DeferredBlock<WoolCarpetBlock> THINKING_CARPET =
            BLOCKS.registerBlock("thinking_carpet", properties -> new WoolCarpetBlock(DyeColor.PINK, properties),
                    () -> BlockBehaviour.Properties.ofFullCopy(Blocks.CARPET.pink()).strength(0.1f));
    public static final net.neoforged.neoforge.registries.DeferredBlock<BlockEnlightenedCollision> ENLIGHTENMENT_GATE =
            BLOCKS.registerBlock("enlightenment_gate", properties -> new BlockEnlightenedCollision(properties, false),
                    HexGloop::enlightenmentBlock);
    public static final net.neoforged.neoforge.registries.DeferredBlock<BlockEnlightenedCollision> ENLIGHTENMENT_BRIDGE =
            BLOCKS.registerBlock("enlightenment_bridge", properties -> new BlockEnlightenedCollision(properties, true),
                    HexGloop::enlightenmentBlock);
    public static final net.neoforged.neoforge.registries.DeferredBlock<BlockPedestal> PEDESTAL =
            BLOCKS.registerBlock("pedestal", BlockPedestal::new,
                    () -> BlockBehaviour.Properties.ofFullCopy(Blocks.DEEPSLATE_TILES).strength(4, 4).noOcclusion());
    public static final net.neoforged.neoforge.registries.DeferredBlock<BlockPedestal> MIND_PEDESTAL =
            BLOCKS.registerBlock("mind_pedestal", properties -> new BlockPedestal(properties, BlockPedestal.Variant.MIND),
                    () -> BlockBehaviour.Properties.ofFullCopy(Blocks.DEEPSLATE_TILES).strength(4, 4).noOcclusion());
    public static final net.neoforged.neoforge.registries.DeferredBlock<BlockPedestal> MIRROR_PEDESTAL =
            BLOCKS.registerBlock("mirror_pedestal", properties -> new BlockPedestal(properties, BlockPedestal.Variant.MIRROR),
                    () -> BlockBehaviour.Properties.ofFullCopy(Blocks.DEEPSLATE_TILES).strength(4, 4).noOcclusion());
    public static final TagKey<Item> PEDESTAL_PATTERN_BLACKLIST =
            TagKey.create(Registries.ITEM, id("pedestal_pattern_item_blacklist"));
    public static final net.neoforged.neoforge.registries.DeferredItem<AkashicLibraryCard> LIBRARY_CARD =
            ITEMS.registerItem("library_card", AkashicLibraryCard::new, properties -> properties.stacksTo(1));
    public static final net.neoforged.neoforge.registries.DeferredItem<HeartPigment> HEART_PIGMENT =
            ITEMS.registerItem("heart_pigment", HeartPigment::new);
    public static final net.neoforged.neoforge.registries.DeferredItem<PatternScript> SCRIPT =
            ITEMS.registerItem("script", PatternScript::new, properties -> properties.stacksTo(1));
    public static final net.neoforged.neoforge.registries.DeferredItem<SlateInscriber> SLATE_INSCRIBER =
            ITEMS.registerItem("slate_loader", SlateInscriber::new, properties -> properties.stacksTo(1));
    public static final net.neoforged.neoforge.registries.DeferredItem<Item> EMPTY_JAR =
            ITEMS.registerSimpleItem("empty_jar", properties -> properties.stacksTo(16));
    public static final net.neoforged.neoforge.registries.DeferredItem<ItemMindJar> MIND_JAR =
            ITEMS.registerItem("mind_jar", ItemMindJar::new, properties -> properties.stacksTo(1));
    public static final net.neoforged.neoforge.registries.DeferredItem<Item> GLOOP = ITEMS.registerSimpleItem("gloop");
    public static final net.neoforged.neoforge.registries.DeferredItem<Item> SYNC_GLOOP = ITEMS.registerSimpleItem("synchronous_gloop");
    public static final net.neoforged.neoforge.registries.DeferredItem<Item> MEPT_LOG = ITEMS.registerSimpleItem("mept_log");
    private static final TagKey<BannerPattern> HERMES_PATTERN =
            TagKey.create(Registries.BANNER_PATTERN, id("pattern_item/hermes"));
    public static final net.neoforged.neoforge.registries.DeferredItem<Item> HEXXY_PLUSH =
            ITEMS.registerSimpleItem("hexxy_plush", properties -> properties.stacksTo(1)
                    .delayedComponent(DataComponents.PROVIDES_BANNER_PATTERNS, lookup -> lookup.getOrThrow(HERMES_PATTERN)));
    public static final net.neoforged.neoforge.registries.DeferredItem<Item> SLATE_BOWL = ITEMS.registerSimpleItem("slate_bowl");
    public static final net.neoforged.neoforge.registries.DeferredItem<Item> HEX_SNACK = ITEMS.registerSimpleItem("hex_snack",
            properties -> properties.food(new FoodProperties.Builder().nutrition(2).saturationModifier(0.5f).build(),
                    Consumables.defaultFood().consumeSeconds(0.8f).build()));
    public static final net.neoforged.neoforge.registries.DeferredItem<Item> HEXXYOS = ITEMS.registerSimpleItem("hexxyos",
            properties -> properties.food(new FoodProperties.Builder().nutrition(8).saturationModifier(0.8f).build())
                    .usingConvertsTo(SLATE_BOWL.get()));


    public static final net.neoforged.neoforge.registries.DeferredHolder<BlockEntityType<?>, BlockEntityType<GloopEnergizer>> ENERGIZER_ENTITY =
            ENTITIES.register("gloop_energizer", () -> new BlockEntityType<>(GloopEnergizer::new, ENERGIZER.get()));
    public static final net.neoforged.neoforge.registries.DeferredHolder<BlockEntityType<?>, BlockEntityType<BlockEntityPedestal>> PEDESTAL_ENTITY =
            ENTITIES.register("pedestal_tile",
                    () -> new BlockEntityType<>(BlockEntityPedestal::new, PEDESTAL.get(), MIND_PEDESTAL.get(),
                            MIRROR_PEDESTAL.get()));
    public static final net.neoforged.neoforge.registries.DeferredHolder<RecipeType<?>, RecipeType<ItemFlayingRecipe>> ITEM_FLAYING =
            TYPES.register("item_flaying", id -> RecipeType.simple(id));
    public static final net.neoforged.neoforge.registries.DeferredHolder<RecipeSerializer<?>, RecipeSerializer<ItemFlayingRecipe>> ITEM_FLAYING_SERIALIZER =
            SERIALIZERS.register("item_flaying", () -> new RecipeSerializer<>(ItemFlayingRecipe.CODEC, ItemFlayingRecipe.STREAM_CODEC));
    static final net.neoforged.neoforge.registries.DeferredHolder<RecipeType<?>, RecipeType<GloopingRecipe>> GLOOPING =
            TYPES.register(GloopRecipeRules.ID.getPath(), id -> RecipeType.simple(id));
    static final net.neoforged.neoforge.registries.DeferredHolder<RecipeSerializer<?>, RecipeSerializer<GloopingRecipe>> GLOOPING_SERIALIZER =
            SERIALIZERS.register(GloopRecipeRules.ID.getPath(), () -> new RecipeSerializer<>(GloopingRecipe.CODEC, GloopingRecipe.STREAM_CODEC));

    public static final net.neoforged.neoforge.registries.DeferredItem<com.samsthenerd.hexgloop.items.ItemMultiFocus> MULTI_FOCUS =
        ITEMS.registerItem("multi_focus", com.samsthenerd.hexgloop.items.ItemMultiFocus::new, props -> props.stacksTo(1));

    public static final net.neoforged.neoforge.registries.DeferredItem<ItemSpellbook> COVERED_SPELLBOOK =
            ITEMS.registerItem("covered_spellbook", ItemSpellbook::new, properties -> properties.stacksTo(1).fireResistant());

    public static final net.neoforged.neoforge.registries.DeferredItem<MindWrench> MIND_WRENCH =
            ITEMS.registerItem("cosmetic_energizer", MindWrench::new, properties -> properties.stacksTo(1));

    private static final List<net.neoforged.neoforge.registries.DeferredItem<ItemStaff>> DECORATIVE_STAVES = List.of(
            "bone_staff", "quartz_staff", "carrot_staff", "bee_staff", "rod_staff", "ice_staff",
            "blaze_staff", "wither_staff", "pumpkin_staff", "candy_cane_staff", "menorah_staff",
            "christmas_tree_staff", "lovely_staff", "longinus_staff", "owl_staff", "ghost_staff", "celestial_staff")
            .stream().map(id -> ITEMS.registerItem(id, ItemStaff::new, properties -> properties.stacksTo(1))).toList();

    public static final net.neoforged.neoforge.registries.DeferredItem<ItemStaff> CASTING_RING =
            ITEMS.registerItem("casting_ring", ItemStaff::new, props -> props.stacksTo(1));
    public static final net.neoforged.neoforge.registries.DeferredItem<ItemFocus> FOCAL_PENDANT =
            ITEMS.registerItem("focal_pendant", ItemFocus::new, props -> props.stacksTo(1));
    public static final net.neoforged.neoforge.registries.DeferredItem<ItemFocus> FOCAL_RING =
            ITEMS.registerItem("focal_ring", ItemFocus::new, props -> props.stacksTo(1).fireResistant());

    public static final net.neoforged.neoforge.registries.DeferredItem<GloopDye> GLOOP_DYE =
            ITEMS.registerItem("gloop_dye", GloopDye::new, properties -> properties.stacksTo(1));

    public static final net.neoforged.neoforge.registries.DeferredItem<CastingPotion> CASTING_POTION =
            ITEMS.registerItem("casting_potion", CastingPotion::new, properties -> properties.stacksTo(16));
    public static final net.neoforged.neoforge.registries.DeferredItem<HexBlade> HEX_BLADE =
            ITEMS.registerItem("hex_blade", HexBlade::new, properties -> properties.stacksTo(1));
    public static final net.neoforged.neoforge.registries.DeferredItem<HexPickaxe> HEX_PICKAXE =
            ITEMS.registerItem("hex_pickaxe", HexPickaxe::new, properties -> properties.stacksTo(1).fireResistant());
    public static final net.neoforged.neoforge.registries.DeferredItem<Gloopifact> GLOOPIFACT =
            ITEMS.registerItem("gloopifact", Gloopifact::new, properties -> properties.stacksTo(1).fireResistant());
    public static final net.neoforged.neoforge.registries.DeferredItem<HandMirror> HAND_MIRROR =
            ITEMS.registerItem("hand_mirror", HandMirror::new, properties -> properties.stacksTo(1));
    public static final net.neoforged.neoforge.registries.DeferredItem<com.samsthenerd.hexgloop.items.CastingFrog> CASTING_FROG =
            ITEMS.registerItem("casting_frog", com.samsthenerd.hexgloop.items.CastingFrog::new, properties -> properties.stacksTo(1));
    public static final net.neoforged.neoforge.registries.DeferredItem<Item> COPING_SAW =
            ITEMS.registerSimpleItem("coping_saw", properties -> properties.stacksTo(1));
    public static final net.neoforged.neoforge.registries.DeferredItem<com.samsthenerd.hexgloop.items.CasterCoin> CASTERS_COIN =
            ITEMS.registerItem("casters_coin", com.samsthenerd.hexgloop.items.CasterCoin::new);
    public static final net.neoforged.neoforge.registries.DeferredItem<com.samsthenerd.hexgloop.items.ItemEssenceStone> ESSENCE_STONE =
            ITEMS.registerItem("essence_stone", com.samsthenerd.hexgloop.items.ItemEssenceStone::new, properties -> properties.stacksTo(1));
    public static final net.neoforged.neoforge.registries.DeferredItem<Inventorty> INVENTORTY =
            ITEMS.registerItem("inventorty", Inventorty::new, properties -> properties.stacksTo(1));
    public static final net.neoforged.neoforge.registries.DeferredItem<SlateCanvasItem> SLATE_CANVAS =
            ITEMS.registerItem("slate_canvas", SlateCanvasItem::new);

    static {
        SERIALIZERS.register("crafting_gloop_dye", () -> GloopDyeRecipe.SERIALIZER);
        SERIALIZERS.register("crafting_make_dyebook", () -> CoveredSpellbookRecipe.SERIALIZER);
        SERIALIZERS.register("crafting_seal_multi_focus", () -> SealMultiFocusRecipe.SERIALIZER);
        registerFidget("copper_pen_fidget", com.samsthenerd.hexgloop.items.ItemFidget.Style.PEN);
        registerFidget("dreidel_fidget", com.samsthenerd.hexgloop.items.ItemFidget.Style.DREIDEL);
        registerFidget("rainbow_amogus_fidget", com.samsthenerd.hexgloop.items.ItemFidget.Style.RAINBOW);
        ITEMS.registerSimpleBlockItem(ENERGIZER);
        ITEMS.registerSimpleBlockItem(CHARGED);
        ITEMS.registerSimpleBlockItem(HEXXED_GLASS);
        ITEMS.registerSimpleBlockItem(SLATE_LAMP);
        ITEMS.registerSimpleBlockItem(THINKING_CARPET);
        ITEMS.registerSimpleBlockItem(ENLIGHTENMENT_GATE);
        ITEMS.registerSimpleBlockItem(ENLIGHTENMENT_BRIDGE);
        ITEMS.registerSimpleBlockItem(PEDESTAL);
        ITEMS.registerSimpleBlockItem(MIND_PEDESTAL);
        ITEMS.registerSimpleBlockItem(MIRROR_PEDESTAL);
        ACTIONS.register("clear_truename", () -> new ActionRegistryEntry(
                HexPattern.fromAngleString("wwwdwwwdwqqaqwedeewawwwawww", HexDir.SOUTH_WEST), RenewTruename.INSTANCE));
        ACTIONS.register("truename_agree_eula", () -> new ActionRegistryEntry(
                HexPattern.fromAngleString("awwqaq", HexDir.SOUTH_EAST), AcknowledgeTruename.INSTANCE));
        ACTIONS.register("read_orchard", () -> new ActionRegistryEntry(
                HexPattern.fromAngleString("dqqqqq", HexDir.SOUTH_EAST), new OrchardReflection(false)));
        ACTIONS.register("read_orchard_list", () -> new ActionRegistryEntry(
                HexPattern.fromAngleString("dqqqqqdeeeqdqeee", HexDir.SOUTH_EAST), new OrchardReflection(true)));
        ACTIONS.register("conjure_tasty_treat", () -> new ActionRegistryEntry(
                HexPattern.fromAngleString("eeewdw", HexDir.SOUTH_WEST), ConjureTastyTreat.INSTANCE));
        ACTIONS.register("craft/potion", () -> new ActionRegistryEntry(
                HexPattern.fromAngleString("wawwedewwqqq", HexDir.EAST),
                new OpMakePackagedSpell(CASTING_POTION.get(), MediaConstants.SHARD_UNIT)));
        ACTIONS.register("craft/hex_blade", () -> new ActionRegistryEntry(
                HexPattern.fromAngleString("waqqqqqwwwaqwwwwaq", HexDir.EAST),
                new OpMakePackagedSpell(HEX_BLADE.get(), 4 * MediaConstants.CRYSTAL_UNIT)));
        ACTIONS.register("craft/hex_pickaxe", () -> new ActionRegistryEntry(
                HexPattern.fromAngleString("wwaqqqqqeaqdewaqweaewqawedqqqeaeq", HexDir.EAST),
                new OpMakePackagedSpell(HEX_PICKAXE.get(), 4 * MediaConstants.CRYSTAL_UNIT)));
        ACTIONS.register("craft/gloopifact", () -> new ActionRegistryEntry(
                HexPattern.fromAngleString("wwaadaqwaweqqwaweewawqwwwwadeeeeeqww", HexDir.EAST),
                new OpMakePackagedSpell(GLOOPIFACT.get(), 16 * MediaConstants.CRYSTAL_UNIT)));
        ACTIONS.register("gloopifact_read", () -> new ActionRegistryEntry(
                HexPattern.fromAngleString("aqqqqqeqadaqw", HexDir.NORTH_EAST), new GloopifactRead(false)));
        ACTIONS.register("gloopifact_write", () -> new ActionRegistryEntry(
                HexPattern.fromAngleString("deeeeeqqadaqw", HexDir.NORTH_EAST), new GloopifactWrite(false)));
        ACTIONS.register("gloopifact_check_read", () -> new ActionRegistryEntry(
                HexPattern.fromAngleString("wwqadaqwwaqqqqq", HexDir.NORTH_EAST), new GloopifactRead(true)));
        ACTIONS.register("gloopifact_check_write", () -> new ActionRegistryEntry(
                HexPattern.fromAngleString("wwqadaqwwdeeeee", HexDir.NORTH_EAST), new GloopifactWrite(true)));
        ACTIONS.register("gloopimind_upload", () -> new ActionRegistryEntry(
                HexPattern.fromAngleString("qewdweeddw", HexDir.NORTH_EAST), new Gloopimind(true)));
        ACTIONS.register("gloopimind_download", () -> new ActionRegistryEntry(
                HexPattern.fromAngleString("qedadewdde", HexDir.NORTH_EAST), new Gloopimind(false)));
        ACTIONS.register("craft/inventorty", () -> new ActionRegistryEntry(
                HexPattern.fromAngleString("waqqqqqwqawqedeqwaq", HexDir.EAST),
                new OpMakePackagedSpell(INVENTORTY.get(), 4 * MediaConstants.CRYSTAL_UNIT)));
        ACTIONS.register("torty_count", () -> new ActionRegistryEntry(
                HexPattern.fromAngleString("awewdqdwewaaw", HexDir.EAST), new InventortySlotCount(false)));
        ACTIONS.register("torty_max_count", () -> new ActionRegistryEntry(
                HexPattern.fromAngleString("ewdqdwewaqae", HexDir.NORTH_WEST), new InventortySlotCount(true)));
        ACTIONS.register("torty_inv_sizes", () -> new ActionRegistryEntry(
                HexPattern.fromAngleString("qaeaqeaq", HexDir.EAST), InventortyInventorySizes.INSTANCE));
        ACTIONS.register("torty_transfer", () -> new ActionRegistryEntry(
                HexPattern.fromAngleString("wawqwaqewdwwdade", HexDir.SOUTH_WEST), InventortyTransfer.INSTANCE));
        ACTIONS.register("get_hotbar_slot", () -> new ActionRegistryEntry(
                HexPattern.fromAngleString("qwawqwa", HexDir.EAST), ReadHotbar.INSTANCE));
        ACTIONS.register("set_hotbar_slot", () -> new ActionRegistryEntry(
                HexPattern.fromAngleString("dwewdwe", HexDir.WEST), SelectHotbar.INSTANCE));
        ACTIONS.register("swap_hotbar_slot", () -> new ActionRegistryEntry(
                HexPattern.fromAngleString("qwawqwadawqwa", HexDir.EAST), SwapHands.INSTANCE));
        ACTIONS.register("get_block_color", () -> new ActionRegistryEntry(
                HexPattern.fromAngleString("qqqqeqwawqwa", HexDir.NORTH_WEST), ReadMapColor.INSTANCE));
        ACTIONS.register("put_canvas_color", () -> new ActionRegistryEntry(
                HexPattern.fromAngleString("edeaeeeweee", HexDir.SOUTH_EAST), PaintCanvas.INSTANCE));
        ACTIONS.register("block_read", () -> new ActionRegistryEntry(
                HexPattern.fromAngleString("aqqqqqeawqwaw", HexDir.EAST), new ReadBlockIota(false)));
        ACTIONS.register("can_block_read", () -> new ActionRegistryEntry(
                HexPattern.fromAngleString("aqqqqqeawqwawe", HexDir.EAST), new ReadBlockIota(true)));
        ACTIONS.register("block_write", () -> new ActionRegistryEntry(
                HexPattern.fromAngleString("deeeeeqdwewewewdw", HexDir.EAST), new WriteBlockIota(false)));
        ACTIONS.register("can_block_write", () -> new ActionRegistryEntry(
                HexPattern.fromAngleString("deeeeeqdwewewewdwe", HexDir.EAST), new WriteBlockIota(true)));
        ACTIONS.register("read_redstone", () -> new ActionRegistryEntry(
                HexPattern.fromAngleString("aawwawwaa", HexDir.SOUTH_WEST), new ReadRedstone(false)));
        ACTIONS.register("read_comparator", () -> new ActionRegistryEntry(
                HexPattern.fromAngleString("ddwwdwwdd", HexDir.SOUTH_EAST), new ReadRedstone(true)));
        ACTIONS.register("conjure_redstone", () -> new ActionRegistryEntry(
                HexPattern.fromAngleString("qqadd", HexDir.NORTH_EAST), ConjureRedstone.INSTANCE));
        ACTIONS.register("in_overworld", () -> new ActionRegistryEntry(
                HexPattern.fromAngleString("aqawqadaqdeeweweweew", HexDir.SOUTH_EAST), new EntityInDimension(Level.OVERWORLD)));
        ACTIONS.register("in_nether", () -> new ActionRegistryEntry(
                HexPattern.fromAngleString("eaqawqadaqdeewewewe", HexDir.EAST), new EntityInDimension(Level.NETHER)));
        ACTIONS.register("check_ambit", () -> new ActionRegistryEntry(
                HexPattern.fromAngleString("wawaw", HexDir.EAST), CheckAmbit.INSTANCE));
        ACTIONS.register("opnop_useless", () -> new ActionRegistryEntry(
                HexPattern.fromAngleString("ddeaqq", HexDir.NORTH_EAST), NoOp.INSTANCE));
        ACTIONS.register("catchy_eval", () -> new ActionRegistryEntry(
                HexPattern.fromAngleString("dweaqqw", HexDir.SOUTH_EAST), Athena.INSTANCE));
        ACTIONS.register("reveal_mishap", () -> new ActionRegistryEntry(
                HexPattern.fromAngleString("dweaqqqqa", HexDir.SOUTH_EAST), Athena.Reveal.INSTANCE));
        ACTIONS.register("assert", () -> new ActionRegistryEntry(
                HexPattern.fromAngleString("qed", HexDir.NORTH_EAST), AssertTrue.INSTANCE));
        ACTIONS.register("dispense", () -> new ActionRegistryEntry(
                HexPattern.fromAngleString("wqwaeqqqeddqeqd", HexDir.SOUTH_WEST), DispenseItem.INSTANCE));
        ACTIONS.register("stonecut", () -> new ActionRegistryEntry(
                HexPattern.fromAngleString("edwdqeeeeaaeaeaeaea", HexDir.EAST), StoneCut.INSTANCE));
        ACTIONS.register("set_label", () -> new ActionRegistryEntry(
                HexPattern.fromAngleString("wwedwewdweqawqwqwqwqwqw", HexDir.SOUTH_WEST), SetWheelLabel.INSTANCE));
        ACTIONS.register("bind_mirror", () -> new ActionRegistryEntry(
                HexPattern.fromAngleString("deeeedwwdwdw", HexDir.NORTH_EAST), MirrorBindings.action(false)));
        ACTIONS.register("temp_bind_mirror", () -> new ActionRegistryEntry(
                HexPattern.fromAngleString("aqqqqawwawaw", HexDir.NORTH_WEST), MirrorBindings.action(true)));
    }

    private static final DeferredRegister<GameEvent> GAME_EVENTS = DeferredRegister.create(Registries.GAME_EVENT, ID);
    public static final net.neoforged.neoforge.registries.DeferredHolder<GameEvent, GameEvent> CASTING_VIBRATION =
        GAME_EVENTS.register("casting_event", () -> new GameEvent(16));

    public HexGloop(IEventBus bus) {
        GAME_EVENTS.register(bus);
        if (net.neoforged.fml.ModList.get().isLoaded("modonomicon")) {
            com.samsthenerd.hexgloop.book.GreatBook.register(bus);
            com.samsthenerd.hexgloop.book.NotebookScrollCopy.register();

            bus.addListener((net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent event) ->
                event.enqueueWork(() -> {
                    GloopGuidePage.register();
                    ItemFlayingGuidePage.register();
                }));
            NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.OnDatapackSyncEvent event) ->
                event.sendRecipes(GLOOPING.get(), ITEM_FLAYING.get()));
        }
        bus.addListener(com.samsthenerd.hexgloop.network.SelectWheelSlot::register);
        bus.addListener(com.samsthenerd.hexgloop.network.ScrollPatternUpdate::register);

        bus.addListener(DyeableStaffPack::register);
        bus.addListener(OpenCastingGrid::register);
        BLOCKS.register(bus);
        ITEMS.register(bus);
        AcceleratorBoost.register(bus);
        GloopyChestLoci.register(bus);
        SlateInscriber.register(bus);
        AkashicLibraryCard.register(bus);
        com.samsthenerd.hexgloop.items.ItemEssenceStone.register(bus);
        com.samsthenerd.hexgloop.items.CasterCoin.register(bus);
        bus.addListener((net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent event) -> {
            if (event.getTabKey().equals(HexCreativeTabs.HEX_KEY)) {
                event.accept(SLATE_CANVAS.get());
                event.accept(FOCAL_PENDANT.get());
                event.accept(FOCAL_RING.get());
                event.accept(CASTING_RING.get());
                DECORATIVE_STAVES.forEach(staff -> event.accept(staff.get()));
                event.accept(MIND_WRENCH.get());
                event.accept(ESSENCE_STONE.get());
                event.accept(CASTING_FROG.get());
                event.accept(COPING_SAW.get());
                event.accept(CASTERS_COIN.get());
                event.accept(WAVE_LOCUS_ITEM.get());
                event.accept(SYNCETRIX_ITEM.get());
                event.accept(ACCELERATOR_ITEM.get());
                event.accept(HEART_PIGMENT.get());
                event.accept(LIBRARY_CARD.get());
                event.accept(HEX_PICKAXE.get());
                event.accept(SLATE_CHEST_ITEM.get());
                event.accept(GLOOPY_SLATE_CHEST_ITEM.get());
                event.accept(SCRIPT.get());
                event.accept(SLATE_INSCRIBER.get());
            }
        });
        ENTITIES.register(bus);
        TYPES.register(bus);
        SERIALIZERS.register(bus);
        if (net.neoforged.fml.ModList.get().isLoaded("moreiotas")) {
            ACTIONS.register("stringify_mishap", () -> new ActionRegistryEntry(
                    HexPattern.fromAngleString("dweaqqqqd", HexDir.SOUTH_EAST), Athena.Describe.INSTANCE));
            ACTIONS.register("torty_get_type", () -> new ActionRegistryEntry(
                    HexPattern.fromAngleString("qwaeawqaqdedw", HexDir.NORTH_EAST), InventortySlotType.INSTANCE));
            ACTIONS.register("torty_inv_names", () -> new ActionRegistryEntry(
                    HexPattern.fromAngleString("waeaeaeawa", HexDir.EAST), InventortyInventoryNames.INSTANCE));
            ACTIONS.register("get_tags", () -> new ActionRegistryEntry(
                    HexPattern.fromAngleString("wwedwe", HexDir.NORTH_EAST), new TagQueries(false)));
            ACTIONS.register("check_tag", () -> new ActionRegistryEntry(
                    HexPattern.fromAngleString("wwedwew", HexDir.NORTH_EAST), new TagQueries(true)));
        }
        FocalJewelry.register(bus);
        com.samsthenerd.hexgloop.casting.FrogCasting.register(bus);
        com.samsthenerd.hexgloop.casting.CasterCoinActions.register(bus);
        ACTIONS.register(bus);
        MirrorBindings.register(bus);
        HandMirror.register(bus);
        Athena.register(bus);
        SentinelBedAmbit.register();
        CastingPotion.register(bus);
        CastingPotionBrewing.register(bus);
        WheelLabel.register(bus);
        bus.addListener(BlockIotas::register);
        bus.addListener((RegisterCapabilitiesEvent event) -> {
            event.registerBlockEntity(Capabilities.Item.BLOCK, ENERGIZER_ENTITY.get(), (entity, side) -> entity.fuel());
            event.registerBlockEntity(Capabilities.Item.BLOCK, PEDESTAL_ENTITY.get(), (entity, side) -> entity.storage());
            event.registerBlockEntity(Capabilities.Item.BLOCK, SLATE_CHEST_ENTITY.get(),
                    (entity, side) -> VanillaContainerWrapper.of(entity));
            event.registerItem(HexCapabilities.Item.MEDIA, (stack, context) -> new GloopMedia(stack), GLOOP.get());
            event.registerItem(HexCapabilities.Item.MEDIA,
                    (stack, context) -> new GloopMedia(stack, MediaConstants.DUST_UNIT / 2, 1), HEX_SNACK.get());
        });
        NeoForge.EVENT_BUS.addListener((PlayerTickEvent.Post event) -> {
            if (!(event.getEntity() instanceof ServerPlayer player)) return;
            for (var hand : net.minecraft.world.InteractionHand.values()) {
                var held = player.getItemInHand(hand);
                if (held.getItem() instanceof ItemSpellbook && WheelSelection.slots(held) > 0) {
                    WheelSelection.ensureIdentity(held);
                }
            }
            var zoom = player.getAttribute(HexAttributes.GRID_ZOOM);
            boolean onCarpet = player.level().getBlockState(player.blockPosition()).is(THINKING_CARPET.get());
            if (onCarpet && !zoom.hasModifier(CARPET_GRID_ZOOM.id())) {
                zoom.addTransientModifier(CARPET_GRID_ZOOM);
            } else if (!onCarpet) {
                zoom.removeModifier(CARPET_GRID_ZOOM.id());
            }
        });
        NeoForge.EVENT_BUS.addListener((EntityStruckByLightningEvent event) -> {
            if (event.getEntity() instanceof ItemEntity item && (item.isInWater()
                    || item.level().getFluidState(item.blockPosition()).is(FluidTags.WATER))) event.setCanceled(true);
        });
    }

    private static void registerFidget(String id, com.samsthenerd.hexgloop.items.ItemFidget.Style style) {
        ITEMS.registerItem(id, props -> new com.samsthenerd.hexgloop.items.ItemFidget(props, style),
            props -> props.stacksTo(1));
    }

    private static BlockBehaviour.Properties enlightenmentBlock() {
        return BlockBehaviour.Properties.ofFullCopy(Blocks.AMETHYST_BLOCK).strength(0.3f, 6.0f)
                .noOcclusion().dynamicShape().isSuffocating((state, level, pos) -> false)
                .isViewBlocking((state, level, pos, nearPlane) -> false);
    }

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(ID, path);
    }
}

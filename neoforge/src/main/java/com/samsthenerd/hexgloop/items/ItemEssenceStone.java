package com.samsthenerd.hexgloop.items;

import at.petrak.hexcasting.api.addldata.ADPigment;
import at.petrak.hexcasting.api.casting.iota.EntityIota;
import at.petrak.hexcasting.api.casting.iota.Iota;
import at.petrak.hexcasting.api.item.IotaHolderItem;
import at.petrak.hexcasting.api.item.PigmentItem;
import at.petrak.hexcasting.api.pigment.ColorProvider;
import at.petrak.hexcasting.common.lib.HexDataComponents;
import com.google.gson.JsonParser;
import com.mojang.serialization.Codec;
import com.mojang.serialization.JsonOps;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.samsthenerd.hexgloop.HexGloop;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.server.ServerLifecycleHooks;
import org.jetbrains.annotations.Nullable;

import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

public final class ItemEssenceStone extends Item implements IotaHolderItem, PigmentItem {
    private static final String LEGACY_ACTIVE = "has_essence";
    private static final Palette INACTIVE = new Palette(0x564661, 0x564661);
    private static final Vec3 GRADIENT = new Vec3(0.1, 0.1, 0.1);
    private static final DeferredRegister<DataComponentType<?>> COMPONENTS =
        DeferredRegister.create(Registries.DATA_COMPONENT_TYPE, HexGloop.ID);
    private static final DeferredHolder<DataComponentType<?>, DataComponentType<Palette>> PALETTE =
        COMPONENTS.register("essence_palette", () -> DataComponentType.<Palette>builder()
            .persistent(Palette.CODEC).networkSynchronized(Palette.STREAM.cast()).build());

    private static final Map<Identifier, Palette> OLD_EGG_COLORS = loadVanillaEggColors();

    public ItemEssenceStone(Properties properties) {
        super(properties);
    }

    public static void register(IEventBus bus) {
        COMPONENTS.register(bus);
    }

    @Override
    public ColorProvider provideColor(ItemStack stack, UUID owner) {
        var palette = palette(stack);
        if (palette == null) palette = INACTIVE;
        var colors = new int[]{0xff000000 | palette.primary(), 0xff000000 | palette.secondary()};
        return new ColorProvider() {
            @Override
            protected int getRawColor(float time, Vec3 position) {
                return ADPigment.morphBetweenColors(colors, GRADIENT, time / 400, position);
            }
        };
    }

    @Override
    public boolean writeable(ItemStack stack) {
        return true;
    }

    @Override
    public boolean canWrite(ItemStack stack, @Nullable Iota iota) {
        return true;
    }

    @Override
    public void writeDatum(ItemStack stack, @Nullable Iota iota) {
        if (iota == null) {
            stack.remove(PALETTE.get());
            stack.remove(HexDataComponents.IOTA_HOLDER_IOTA.get());
            if (stack.has(DataComponents.CUSTOM_DATA)) {
                CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> tag.remove(LEGACY_ACTIVE));
            }
            return;
        }
        var rgb = iota.getType().color() & 0xffffff;
        var palette = new Palette(rgb, rgb);
        if (iota instanceof EntityIota entity) palette = entityPalette(entity, palette);
        stack.set(HexDataComponents.IOTA_HOLDER_IOTA.get(), iota);
        stack.set(PALETTE.get(), palette);
    }

    private static Palette entityPalette(EntityIota reference, Palette fallback) {
        var server = ServerLifecycleHooks.getCurrentServer();
        if (server == null) return fallback;
        for (var level : server.getAllLevels()) {
            var entity = reference.getEntity(level);
            if (entity != null) return OLD_EGG_COLORS.getOrDefault(BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType()), fallback);
        }
        return fallback;
    }

    @Override
    public @Nullable Iota readIota(ItemStack stack) {
        return null;
    }

    public static @Nullable Palette palette(ItemStack stack) {
        var nativePalette = stack.get(PALETTE.get());
        if (nativePalette != null) return nativePalette;
        var old = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
        if (old.getIntOr(LEGACY_ACTIVE, 0) != 1) return null;
        var primary = old.getInt("primary_color");
        var secondary = old.getInt("secondary_color");
        return primary.isEmpty() || secondary.isEmpty()
            ? INACTIVE : new Palette(primary.get() & 0xffffff, secondary.get() & 0xffffff);
    }

    // Minecraft 26.3 no longer supplies the original numeric spawn-egg colors.
    private static Map<Identifier, Palette> loadVanillaEggColors() {
        var file = Objects.requireNonNull(ItemEssenceStone.class.getResourceAsStream("/assets/hexgloop/essence_egg_colors.json"));
        try (var reader = new InputStreamReader(file, StandardCharsets.UTF_8)) {
            return Map.copyOf(Codec.unboundedMap(Identifier.CODEC, Palette.CODEC)
                .parse(JsonOps.INSTANCE, JsonParser.parseReader(reader)).getOrThrow());
        } catch (IOException error) {
            throw new IllegalStateException("Unable to load HexGloop's original spawn-egg colors", error);
        }
    }

    public record Palette(int primary, int secondary) {
        private static final Codec<Integer> RGB = Codec.intRange(0, 0xffffff);
        private static final Codec<Palette> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            RGB.fieldOf("primary").forGetter(Palette::primary),
            RGB.fieldOf("secondary").forGetter(Palette::secondary)
        ).apply(instance, Palette::new));
        private static final StreamCodec<FriendlyByteBuf, Palette> STREAM = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, Palette::primary, ByteBufCodecs.VAR_INT, Palette::secondary, Palette::new
        );
    }
}

package com.samsthenerd.hexgloop.misc.wnboi;

import at.petrak.hexcasting.api.casting.CastingRegistries;
import at.petrak.hexcasting.api.casting.iota.DoubleIota;
import at.petrak.hexcasting.api.casting.iota.EntityIota;
import at.petrak.hexcasting.api.casting.iota.Iota;
import at.petrak.hexcasting.api.casting.iota.IotaType;
import at.petrak.hexcasting.api.casting.iota.PatternIota;
import at.petrak.hexcasting.api.casting.math.HexPattern;
import at.petrak.hexcasting.common.items.storage.ItemSpellbook;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.samsthenerd.hexgloop.HexGloop;
import com.samsthenerd.hexgloop.misc.OptionalItemType;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.RegistryOps;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

public record WheelLabel(Component description, Optional<HexPattern> pattern,
                         Optional<ItemStack> item, Optional<Identifier> entityType, Optional<UUID> player) {
    private static final Identifier STRING_IOTA = Identifier.parse("moreiotas:string");
    private static final Codec<WheelLabel> CODEC = RecordCodecBuilder.create(instance -> instance.group(
        ComponentSerialization.CODEC.fieldOf("description").forGetter(WheelLabel::description),
        HexPattern.CODEC.optionalFieldOf("pattern").forGetter(WheelLabel::pattern),
        ItemStack.CODEC.optionalFieldOf("item").forGetter(WheelLabel::item),
        Identifier.CODEC.optionalFieldOf("entity_type").forGetter(WheelLabel::entityType),
        UUIDUtil.CODEC.optionalFieldOf("player").forGetter(WheelLabel::player)
    ).apply(instance, WheelLabel::new));
    private static final Codec<Map<String, WheelLabel>> LABELS = Codec.unboundedMap(Codec.STRING, CODEC);
    private static final DeferredRegister<DataComponentType<?>> COMPONENTS =
        DeferredRegister.create(Registries.DATA_COMPONENT_TYPE, HexGloop.ID);
    public static final java.util.function.Supplier<DataComponentType<Map<String, WheelLabel>>> COMPONENT =
        COMPONENTS.register("wheel_labels", () -> DataComponentType.<Map<String, WheelLabel>>builder()
            .persistent(LABELS).networkSynchronized(ByteBufCodecs.fromCodecWithRegistries(LABELS)).build());

    public static void register(IEventBus bus) {
        COMPONENTS.register(bus);
    }

    public static @Nullable WheelLabel at(ItemStack stack, int page) {
        return stack.getOrDefault(COMPONENT.get(), Map.<String, WheelLabel>of()).get(Integer.toString(page));
    }

    public static void write(ItemStack stack, int page, @Nullable WheelLabel label) {
        if (page < 1 || page > ItemSpellbook.MAX_PAGES) return;
        var labels = new HashMap<>(stack.getOrDefault(COMPONENT.get(), Map.of()));
        var key = Integer.toString(page);
        if (label == null) labels.remove(key);
        else labels.put(key, label);
        if (labels.isEmpty()) stack.remove(COMPONENT.get());
        else stack.set(COMPONENT.get(), Map.copyOf(labels));
    }

    public static @Nullable WheelLabel from(Iota source, ServerLevel level) {
        if (source instanceof DoubleIota number) {
            return text(Double.toString(number.getDouble()));
        }
        if (source instanceof PatternIota glyph) {
            return new WheelLabel(glyph.display(), Optional.of(glyph.getPattern()), Optional.empty(), Optional.empty(), Optional.empty());
        }
        if (source instanceof EntityIota reference) {
            var entity = reference.getEntity(level);
            if (entity == null || entity.isRemoved()) return null;
            if (entity instanceof ItemEntity dropped) {
                var stack = dropped.getItem();
                if (stack.isEmpty()) return null;
                return item(stack);
            }
            return new WheelLabel(entity.getDisplayName().copy(), Optional.empty(), Optional.empty(),
                Optional.of(BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType())),
                entity instanceof Player ? Optional.of(entity.getUUID()) : Optional.empty());
        }
        var type = CastingRegistries.active().iotas().get().getKey(source.getType());
        if (STRING_IOTA.equals(type)) {
            var encoded = IotaType.TYPED_CODEC.encodeStart(RegistryOps.create(NbtOps.INSTANCE, level.registryAccess()), source);
            return encoded.result().orElse(null) instanceof CompoundTag tag
                ? tag.getString("value").map(WheelLabel::text).orElse(null) : null;
        }
        var option = OptionalItemType.resolve(source, level);
        if (option != null && !option.getDefaultInstance().isEmpty()) return item(option.getDefaultInstance());
        return null;
    }

    private static WheelLabel text(String value) {
        return new WheelLabel(Component.literal(value), Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty());
    }

    private static WheelLabel item(ItemStack stack) {
        var icon = stack.getItem().getDefaultInstance();
        icon.copyFrom(DataComponents.ITEM_MODEL, stack);
        icon.copyFrom(DataComponents.CUSTOM_MODEL_DATA, stack);
        icon.copyFrom(DataComponents.DYED_COLOR, stack);
        icon.copyFrom(DataComponents.BLOCK_STATE, stack);
        return new WheelLabel(stack.getHoverName().copy(), Optional.empty(), Optional.of(icon), Optional.empty(), Optional.empty());
    }
}

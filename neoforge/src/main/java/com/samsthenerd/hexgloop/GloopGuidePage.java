package com.samsthenerd.hexgloop;

import com.klikli_dev.modonomicon.book.BookTextHolder;
import com.klikli_dev.modonomicon.book.conditions.BookCondition;
import com.klikli_dev.modonomicon.book.conditions.BookNoneCondition;
import com.klikli_dev.modonomicon.book.page.BookTextPage;
import com.klikli_dev.modonomicon.data.BookPageType;
import com.klikli_dev.modonomicon.registry.BookPageTypeRegistry;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.resources.Identifier;

final class GloopGuidePage extends BookTextPage {
    static final Identifier ID = HexGloop.id("gloopcipe");
    private static BookPageType<GloopGuidePage> type;
    private static final MapCodec<GloopGuidePage> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
        Codec.STRING.fieldOf("id").forGetter(GloopGuidePage::getId),
        BookTextHolder.CODEC.fieldOf("text").forGetter(GloopGuidePage::getText),
        Identifier.CODEC.fieldOf("recipe").forGetter(GloopGuidePage::recipe),
        BookCondition.CODEC.optionalFieldOf("condition", new BookNoneCondition()).forGetter(GloopGuidePage::getCondition)
    ).apply(instance, GloopGuidePage::new));

    private final Identifier recipe;

    private GloopGuidePage(String id, BookTextHolder text, Identifier recipe, BookCondition condition) {
        super(new BookTextHolder(""), text, false, false, id, condition);
        this.recipe = recipe;
    }

    static void register() {
        type = BookPageTypeRegistry.register(ID, CODEC, ByteBufCodecs.fromCodecWithRegistries(CODEC.codec()));
    }

    Identifier recipe() { return recipe; }
    @Override public BookPageType<GloopGuidePage> type() { return type; }
}

package com.samsthenerd.hexgloop;

import com.klikli_dev.modonomicon.book.BookTextHolder;
import com.klikli_dev.modonomicon.book.conditions.BookCondition;
import com.klikli_dev.modonomicon.book.conditions.BookNoneCondition;
import com.klikli_dev.modonomicon.book.page.BookTextPage;
import com.klikli_dev.modonomicon.data.BookPageType;
import com.klikli_dev.modonomicon.registry.BookPageTypeRegistry;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.resources.Identifier;

final class ItemFlayingGuidePage extends BookTextPage {
    static final Identifier ID = HexGloop.id("itemflay");
    private static BookPageType<ItemFlayingGuidePage> type;
    private final Identifier recipe;

    private ItemFlayingGuidePage(String id, BookTextHolder text, Identifier recipe, BookCondition condition) {
        super(new BookTextHolder(""), text, false, false, id, condition);
        this.recipe = recipe;
    }

    static void register() {
        var codec = RecordCodecBuilder.<ItemFlayingGuidePage>mapCodec(builder -> builder.group(
                Codec.STRING.fieldOf("id").forGetter(ItemFlayingGuidePage::getId),
                BookTextHolder.CODEC.fieldOf("text").forGetter(ItemFlayingGuidePage::getText),
                Identifier.CODEC.fieldOf("recipe").forGetter(page -> page.recipe),
                BookCondition.CODEC.optionalFieldOf("condition", new BookNoneCondition()).forGetter(ItemFlayingGuidePage::getCondition)
        ).apply(builder, ItemFlayingGuidePage::new));
        type = BookPageTypeRegistry.register(ID, codec, ByteBufCodecs.fromCodecWithRegistries(codec.codec()));
    }

    Identifier recipe() { return recipe; }
    @Override public BookPageType<ItemFlayingGuidePage> type() { return type; }
}

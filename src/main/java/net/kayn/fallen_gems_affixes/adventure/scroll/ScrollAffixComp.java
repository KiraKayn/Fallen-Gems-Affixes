package net.kayn.fallen_gems_affixes.adventure.scroll;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.shadowsoffire.apotheosis.affix.Affix;
import dev.shadowsoffire.apotheosis.affix.AffixRegistry;
import dev.shadowsoffire.apotheosis.loot.LootCategory;
import dev.shadowsoffire.apotheosis.loot.LootRarity;
import dev.shadowsoffire.apotheosis.loot.RarityRegistry;
import dev.shadowsoffire.placebo.reload.DynamicHolder;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;

import java.util.Set;

public record ScrollAffixComp(DynamicHolder<Affix> affix, DynamicHolder<LootRarity> rarity, float level) {
    public ScrollAffixComp updateCategory(Set<LootCategory> newCategories) {
        return new ScrollAffixComp(affix, rarity, level);
    }
    public static final Codec<ScrollAffixComp> CODEC = RecordCodecBuilder.create(inst ->
        inst.group(
                AffixRegistry.INSTANCE.holderCodec().fieldOf("affix_id").forGetter(a -> a.affix),
                RarityRegistry.INSTANCE.holderCodec().fieldOf("rarity_id").forGetter(a -> a.rarity),
                Codec.FLOAT.fieldOf("level").forGetter(a -> a.level)
        ).apply(inst, ScrollAffixComp::new));
    public static final StreamCodec<ByteBuf, ScrollAffixComp> STREAM_CODEC = StreamCodec.composite(
            ResourceLocation.STREAM_CODEC,
            a -> a.affix.getId(),
            ResourceLocation.STREAM_CODEC,
            b -> b.rarity.getId(),
            ByteBufCodecs.FLOAT,
            ScrollAffixComp::level,
            (a, b, c) -> new ScrollAffixComp(
                    AffixRegistry.INSTANCE.holder(a),
                    RarityRegistry.INSTANCE.holder(b),
                    c
            )
    );
}

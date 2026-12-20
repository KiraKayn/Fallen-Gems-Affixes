package net.kayn.fallen_gems_affixes.adventure.boss;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.shadowsoffire.apotheosis.loot.LootRarity;
import dev.shadowsoffire.apotheosis.loot.RarityRegistry;
import dev.shadowsoffire.apotheosis.mobs.util.BossStats;
import dev.shadowsoffire.placebo.reload.DynamicHolder;
import net.kayn.fallen_gems_affixes.Fallen;
import net.kayn.fallen_gems_affixes.adventure.entity.EntityAffixBehavior;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.rtxyd.fallen.lib.runtime.forgemod.network.BoundHolder;
import net.rtxyd.fallen.lib.runtime.forgemod.util.ICodecProvider;

import java.util.List;
import java.util.Map;

public record UniversalBossDef(TierChances tierChances,
                               GearBonus gearBonus,
                               List<ResourceLocation> blackList,
                               List<TagKey<EntityType<?>>> blackListTag,
                               DimensionRarities dimensionRarities,
                               Affixes special_affixes,
                               Affixes entity_affixes,
                               ChancedRarityBossStats stats
) implements ICodecProvider<UniversalBossDef> {
    public static final Codec<UniversalBossDef> CODEC = RecordCodecBuilder.create(inst ->
            inst.group(
                    TierChances.CODEC.fieldOf("tier_chances").forGetter(a -> a.tierChances),
                    GearBonus.CODEC.fieldOf("gear_bonus").forGetter(a -> a.gearBonus),
                    ResourceLocation.CODEC.listOf().fieldOf("blacklist").forGetter(a -> a.blackList),
                    Codec.STRING.xmap(a -> TagKey.create(Registries.ENTITY_TYPE, ResourceLocation.parse(a.substring(1))),
                            b -> "#" + b.location()).listOf().optionalFieldOf("blacklist_tag", List.of()).forGetter(a -> a.blackListTag),
                    DimensionRarities.CODEC.fieldOf("dimension_rarities").forGetter(a -> a.dimensionRarities),
                    Affixes.CODEC.fieldOf("special_affixes").forGetter(a -> a.special_affixes),
                    Affixes.CODEC.fieldOf("entity_affixes").forGetter(a -> a.entity_affixes),
                    ChancedRarityBossStats.CODEC.fieldOf("stats").forGetter(a -> a.stats)
            ).apply(inst, UniversalBossDef::new)
    );
    @Override
    public Codec<? extends UniversalBossDef> getCodec() {
        return CODEC;
    }
    public record TierChances(Map<DynamicHolder<LootRarity>, Float> map) {
        public static final Codec<TierChances> CODEC = Codec.unboundedMap(RarityRegistry.INSTANCE.holderCodec(), Codec.FLOAT).xmap(
                TierChances::new,
                TierChances::map
        );
    }
    public record GearBonus(Map<DynamicHolder<LootRarity>, Float> map) {
        public static final Codec<GearBonus> CODEC = Codec.unboundedMap(RarityRegistry.INSTANCE.holderCodec(), Codec.FLOAT).xmap(
                GearBonus::new,
                GearBonus::map
        );
    }
    public record DimensionRarities(Map<ResourceLocation, List<DynamicHolder<LootRarity>>> map) {
        public static final Codec<DimensionRarities> CODEC = Codec.unboundedMap(ResourceLocation.CODEC, RarityRegistry.INSTANCE.holderCodec().listOf()).xmap(
                DimensionRarities::new,
                DimensionRarities::map
        );
    }
    public record Affixes(Map<DynamicHolder<LootRarity>, List<AffixData>> map) {
        public static final Codec<Affixes> CODEC = Codec.unboundedMap(RarityRegistry.INSTANCE.holderCodec(), AffixData.CODEC.listOf()).xmap(
                Affixes::new,
                Affixes::map
        );
    }
    public record AffixData(BoundHolder<EntityAffixBehavior> affix, float level, float chance) {
        public static final Codec<AffixData> CODEC = RecordCodecBuilder.create(inst ->
                inst.group(
                        Fallen.FGARegistries.ENTITY_AFFIX_REGISTRY.getHolderCodec().fieldOf("affix").forGetter(a -> a.affix),
                        Codec.FLOAT.fieldOf("level").forGetter(a -> a.level),
                        Codec.FLOAT.fieldOf("chance").forGetter(a -> a.chance)
                ).apply(inst, AffixData::new)
        );
    }
    public record ChancedRarityBossStats(Map<DynamicHolder<LootRarity>, ChancedBossStats> map) {
        public static final Codec<ChancedRarityBossStats> CODEC = Codec.unboundedMap(RarityRegistry.INSTANCE.holderCodec(), ChancedBossStats.CODEC).xmap(
                ChancedRarityBossStats::new,
                ChancedRarityBossStats::map
        );
    }
    public record ChancedBossStats(BossStats stats, float chance) {
        public static final Codec<ChancedBossStats> CODEC = RecordCodecBuilder.create(inst ->
                inst.group(
                        BossStats.CODEC.fieldOf("value").forGetter(a -> a.stats),
                        Codec.FLOAT.fieldOf("chance").forGetter(a -> a.chance)
                ).apply(inst, ChancedBossStats::new)
        );
    }
}

package net.kayn.fallen_gems_affixes.adventure.boss;

import dev.shadowsoffire.apotheosis.loot.LootRarity;
import dev.shadowsoffire.apotheosis.loot.RarityRegistry;
import dev.shadowsoffire.apotheosis.mobs.types.Invader;
import dev.shadowsoffire.apotheosis.mobs.util.BossStats;
import dev.shadowsoffire.placebo.reload.DynamicHolder;
import net.kayn.fallen_gems_affixes.adventure.entity.EntityAffixEntry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityType;

import javax.annotation.Nullable;
import java.util.*;

public record UniversalBossConfig(
        Map<DynamicHolder<LootRarity>, Float> tierChances,
        Map<DynamicHolder<LootRarity>, BossStats> stats,
        List<ResourceLocation> blacklist,
        List<TagKey<EntityType<?>>> blacklistTags,
        Map<ResourceLocation, List<DynamicHolder<LootRarity>>> dimensionRarities,
        Map<DynamicHolder<LootRarity>, List<EntityAffixEntry>> affixes,
        Map<DynamicHolder<LootRarity>, Float> statChances,
        Map<DynamicHolder<LootRarity>, List<EntityAffixEntry>> mobAffixes,
        Map<DynamicHolder<LootRarity>, Float> gearBonus
) {
    static UniversalBossConfig config = null;

    public static final String BOSS_KEY = "fga.universal_boss";
    public static final String BOSS_RARITY_KEY = "fga.universal_boss.rarity";
    public static final String BOSS_MODIFIER_PREFIX = Invader.INVADER_ATTR_PREFIX + "fga._random_modifier";

    public static UniversalBossConfig getConfig() {
        return config;
    }

    @Nullable
    public List<DynamicHolder<LootRarity>> getRaritiesForDimension(ResourceLocation dimensionId) {
        if (dimensionRarities.isEmpty()) return null;
        return dimensionRarities.getOrDefault(dimensionId, List.of());
    }

    @Nullable
    public DynamicHolder<LootRarity> rollRarity(RandomSource rand) {
        return rollRarity(rand, null, Collections.emptyMap());
    }

    @Nullable
    public DynamicHolder<LootRarity> rollRarity(RandomSource rand, @Nullable Set<DynamicHolder<LootRarity>> allowed) {
        return rollRarity(rand, allowed, Collections.emptyMap());
    }

    @Nullable
    public DynamicHolder<LootRarity> rollRarity(RandomSource rand, @Nullable Set<DynamicHolder<LootRarity>> allowed, Map<DynamicHolder<LootRarity>, Float> bonuses) {
        Map<DynamicHolder<LootRarity>, Float> pool = new LinkedHashMap<>();
        for (Map.Entry<DynamicHolder<LootRarity>, Float> entry : tierChances.entrySet()) {
            if (allowed != null && !allowed.contains(entry.getKey())) continue;
            float adjusted = entry.getValue() + bonuses.getOrDefault(entry.getKey(), 0f);
            if (adjusted > 0f) pool.put(entry.getKey(), adjusted);
        }
        float totalWeight = pool.values().stream().reduce(0f, Float::sum);
        if (totalWeight <= 0f) return null;
        if (rand.nextFloat() >= totalWeight) return null;
        float roll = rand.nextFloat() * totalWeight;
        float cumulative = 0f;
        for (Map.Entry<DynamicHolder<LootRarity>, Float> entry : pool.entrySet()) {
            cumulative += entry.getValue();
            if (roll < cumulative) return entry.getKey();
        }
        return null;
    }

    public boolean isBlacklisted(EntityType<?> type, @Nullable ResourceLocation id) {
        if (id != null && blacklist.contains(id)) return true;
        for (TagKey<EntityType<?>> tag : blacklistTags) {
            if (type.builtInRegistryHolder().is(tag)) return true;
        }
        return false;
    }

    public List<EntityAffixEntry> getAffixesForRarity(DynamicHolder<LootRarity> rarity) {
        return affixes.getOrDefault(rarity, Collections.emptyList());
    }

    public List<EntityAffixEntry> getMobAffixesForRarity(DynamicHolder<LootRarity> rarity) {
        return mobAffixes.getOrDefault(rarity, Collections.emptyList());
    }

    public float getStatChance(DynamicHolder<LootRarity> rarity) {
        return statChances.getOrDefault(rarity, 1.0f);
    }

    public String getRarityKey(DynamicHolder<LootRarity> rarity) {
        return rarity.getId().toString();
    }
}
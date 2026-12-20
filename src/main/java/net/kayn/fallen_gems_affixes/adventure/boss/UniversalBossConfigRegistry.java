package net.kayn.fallen_gems_affixes.adventure.boss;

import com.google.common.base.Predicates;
import dev.shadowsoffire.apotheosis.loot.LootRarity;
import dev.shadowsoffire.apotheosis.mobs.util.BossStats;
import dev.shadowsoffire.placebo.reload.DynamicHolder;
import net.kayn.fallen_gems_affixes.FallenGemsAffixes;
import net.kayn.fallen_gems_affixes.adventure.entity.EntityAffixEntry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.rtxyd.fallen.lib.runtime.forgemod.network.BoundHolder;
import net.rtxyd.fallen.lib.runtime.forgemod.network.DefaultPacketBoundRegistry;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class UniversalBossConfigRegistry extends DefaultPacketBoundRegistry<UniversalBossDef> {
    public UniversalBossConfigRegistry() {
        super(FallenGemsAffixes.LOGGER, "universal_boss", "type", Predicates.alwaysTrue(), true, false);
    }

    @Override
    protected void registerBuiltinCodecs() {
        registerCodec(FallenGemsAffixes.id("universal_boss_config"), UniversalBossDef.CODEC);
    }

    @Override
    public void onReload(ReloadType type) {
        super.onReload(type);
        if (this.registry.size() == 1) {
            for (Map.Entry<ResourceLocation, BoundHolder<UniversalBossDef>> entry : this.holders.entrySet()) {
                BoundHolder<UniversalBossDef> boundHolder = entry.getValue();
                if (boundHolder.isValid()) {
                    UniversalBossDef def = boundHolder.get();
                    Map<DynamicHolder<LootRarity>, BossStats> stats = new HashMap<>();
                    Map<DynamicHolder<LootRarity>, List<EntityAffixEntry>> affixes = new HashMap<>();
                    Map<DynamicHolder<LootRarity>, Float> statChances = new HashMap<>();
                    Map<DynamicHolder<LootRarity>, List<EntityAffixEntry>> mobAffixes = new HashMap<>();
                    for (Map.Entry<DynamicHolder<LootRarity>, UniversalBossDef.ChancedBossStats> e : def.stats().map().entrySet()) {
                        statChances.put(e.getKey(), e.getValue().chance());
                        stats.put(e.getKey(), e.getValue().stats());
                    }
                    for (Map.Entry<DynamicHolder<LootRarity>, List<UniversalBossDef.AffixData>> e : def.special_affixes().map().entrySet()) {
                        affixes.put(e.getKey(), e.getValue().stream().map(EntityAffixEntry::from).toList());
                    }
                    for (Map.Entry<DynamicHolder<LootRarity>, List<UniversalBossDef.AffixData>> e : def.entity_affixes().map().entrySet()) {
                        mobAffixes.put(e.getKey(), e.getValue().stream().map(EntityAffixEntry::from).toList());
                    }
                    UniversalBossConfig.config = new UniversalBossConfig(
                            def.tierChances().map(),
                            stats,
                            def.blackList(),
                            def.blackListTag(),
                            def.dimensionRarities().map(),
                            affixes,
                            statChances,
                            mobAffixes,
                            def.gearBonus().map()
                    );
                    return;
                }
            }
        }
    }
}

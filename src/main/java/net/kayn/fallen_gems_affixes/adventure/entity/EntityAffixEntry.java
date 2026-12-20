package net.kayn.fallen_gems_affixes.adventure.entity;

import net.kayn.fallen_gems_affixes.adventure.boss.UniversalBossDef;
import net.rtxyd.fallen.lib.runtime.forgemod.network.BoundHolder;

/**
 * Represents a single affix entry stored in the universal_boss JSON.
 * Level is clamped to [0, 1].
 */
public record EntityAffixEntry(BoundHolder<EntityAffixBehavior> affix, float level, float chance) {
    public EntityAffixEntry {
        level = Math.clamp(level, 0f, 1f);
        chance = Math.clamp(chance, 0f, 1f);
    }

    public static EntityAffixEntry from(UniversalBossDef.AffixData data) {
        return new EntityAffixEntry(data.affix(), data.level(), data.chance());
    }
}
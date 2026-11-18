package net.kayn.fallen_gems_affixes.adventure.entity;

import dev.shadowsoffire.apotheosis.loot.LootRarity;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;

import javax.annotation.Nullable;

/**
 * Optional interface for {@link dev.shadowsoffire.apotheosis.affix.Affix} subclasses
 * that need per-tick logic or add one-time attribute modifiers when applied as entity affixes (e.g. speed/armor buffs
 * based on entity state).
 * <p>Standard Affix methods ({@code onHurtE}, {@code doPostAttackE}, {@code doPostHurtE},
 * {@code getDamageBonusE}) are called automatically by {@link EntityAffixEventHandler}
 * for all entity affixes — this interface is needed for tick-level effects or one-time attribute modifiers.</p>
 */
public interface EntityAffixBehavior {

    /**
     * Called every {@link #getTickInterval()} ticks for each entity that has this
     * affix applied as an entity affix.
     *
     * @param entity the entity bearing the affix
     * @param rarity the resolved rarity of this instance
     * @param level  the level of this instance, in [0, 1]
     */
    default void tickEntityAffix(LivingEntity entity, LootRarity rarity, float level) {};

    // this is an experimental method in order to port universal boss
    default void addAttributeModifiersE(EntityAffixInstance ins) {
    }

    /**
     * Tick interval between calls. Defaults to every 5 ticks (4×/second).
     */
    default int getTickInterval() {
        return 5;
    }

    default void onTickE(LivingEntity entity, float level) {
    }

    default float onHurtE(LivingEntity entity, DamageSource src, float amount, float level) {
        return amount;
    }

    default void doPostAttackE(LivingEntity entity, Entity target, float level) {
    }

    default void doPostHurtE(LivingEntity entity, @Nullable Entity attacker, float level) {
    }

    default float getDamageBonusE(LivingEntity entity, EntityType<?> targetType, float level) {
        return 0;
    }

    default int getDamageProtectionE(LootRarity rarity, float level, DamageSource source) {
        return 0;
    }

    default void onDeathE(LivingEntity entity, DamageSource src, float level) {
    }
}
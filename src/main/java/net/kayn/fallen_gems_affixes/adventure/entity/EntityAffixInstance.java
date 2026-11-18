package net.kayn.fallen_gems_affixes.adventure.entity;

import dev.shadowsoffire.apotheosis.loot.LootRarity;
import dev.shadowsoffire.placebo.reload.DynamicHolder;
import net.kayn.fallen_gems_affixes.adventure.entity.affix.EntityAffix;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.rtxyd.fallen.lib.runtime.forgemod.network.BoundHolder;

import javax.annotation.Nullable;

/**
 * Runtime wrapper for an entity-level affix instance.
 * Uses {@link ItemStack#EMPTY} as the proxy stack since entity affixes
 * have no associated item.
 */

public record EntityAffixInstance(
        LivingEntity entity,
        EntityAffixBehavior affix,
        DynamicHolder<LootRarity> rarity,
        float level
) {

    private LootRarity rty() { return rarity.get(); }

    public float getDamageBonus(EntityType<?> targetType) {
        return affix.getDamageBonusE(entity, targetType, level);
    }

    public void doPostAttack(Entity target) {
        affix.doPostAttackE(entity, target, level);
    }

    public void doPostHurt(@Nullable Entity attacker) {
        affix.doPostHurtE(entity, attacker, level);
    }

    public float onHurt(DamageSource src, float amount) {
        return affix.onHurtE(entity, src, amount, level);
    }

    public int getDamageProtection(DamageSource source) {
        return affix.getDamageProtectionE(rty(), level, source);
    }

    public void onTick(LivingEntity entity) {
        affix.onTickE(entity, level);
    }

    public int getTickInterval() {
        return affix.getTickInterval();
    }

    public void onDeath(LivingEntity entity, DamageSource source, float level) {
        affix.onDeathE(entity, source, level);
    }

    public void addAttributeModifiers() {
        affix.addAttributeModifiersE(this);
    }
}
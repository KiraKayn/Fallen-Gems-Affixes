package net.kayn.fallen_gems_affixes.adventure.entity;

import dev.shadowsoffire.apotheosis.loot.LootRarity;
import dev.shadowsoffire.placebo.reload.DynamicHolder;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.rtxyd.fallen.lib.runtime.forgemod.network.BoundHolder;

/**
 * Runtime wrapper for an entity-level affix instance.
 * Uses {@link ItemStack#EMPTY} as the proxy stack since entity affixes
 * have no associated item.
 */

public record EntityAffixInstance(
        LivingEntity entity,
        BoundHolder<EntityAffixBehavior> affix,
        DynamicHolder<LootRarity> rarity,
        float level
) {
    public EntityAffixBehavior afx() {
        return affix.get();
    }
    public LootRarity rty() { return rarity.get(); }

    public void doPostHurt(DamageSource src) {
        afx().doPostHurtE(this, src);
    }

    public float onHurt(DamageSource src, float amount) {
        return afx().onHurtE(this, src, amount);
    }

    public void onTick() {
        afx().onTickE(this);
    }

    public int getTickInterval() {
        return afx().getTickInterval();
    }

    public void onDeath(DamageSource source) {
        afx().onDeathE(this, source);
    }

    public boolean onApothCritStart(LivingEntity target, LivingEntity attacker, DamageSource source, boolean hasVanillaCrit) {
        return afx().onApothCritStartE(target, attacker, source, hasVanillaCrit);
    }

    public float onHit(LivingEntity defender, float damage) {
        return afx().onHitE(this, defender, damage);
    }

    public void addAttributeModifiers() {

    }

    public boolean isValid() {
       return affix.isValid() && rarity.isBound();
    }
}
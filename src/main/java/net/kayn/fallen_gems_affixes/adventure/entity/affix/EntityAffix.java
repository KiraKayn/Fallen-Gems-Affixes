package net.kayn.fallen_gems_affixes.adventure.entity.affix;

import com.mojang.serialization.Codec;
import dev.shadowsoffire.apotheosis.loot.LootRarity;
import net.kayn.fallen_gems_affixes.adventure.entity.EntityAffixBehavior;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.rtxyd.fallen.lib.runtime.forgemod.util.ICodecProvider;

import javax.annotation.Nullable;

public abstract class EntityAffix implements ICodecProvider<EntityAffix>, EntityAffixBehavior {
    /** The class-level type ID used for codec dispatch (e.g. "fallen_gems_affixes:enrage"). */
    public abstract ResourceLocation getType();
    public abstract Codec<? extends EntityAffix> getCodec();

    /** Called every {@link #getTickInterval()} server ticks. */
    @Override
    public void onTickE(LivingEntity entity, float level) {}

    /** Return modified damage amount. Return ≤ 0 to cancel the event. */
    @Override
    public float onHurtE(LivingEntity entity, DamageSource src, float amount, float level) { return amount; }

    /** Called after the entity successfully attacks a target. */
    @Override
    public void doPostAttackE(LivingEntity entity, Entity target, float level) {}

    /** Called after the entity takes damage. */
    @Override
    public void doPostHurtE(LivingEntity entity, @Nullable Entity attacker, float level) {}

    /** Bonus flat damage added per attack. */
    @Override
    public float getDamageBonusE(LivingEntity entity, EntityType<?> targetType, float level) { return 0f; }

    /**
     * Called when the entity takes damage.
     */
    @Override
    public int getDamageProtectionE(LootRarity rarity, float level, DamageSource source) {
        return 0;
    }

    /** Called on entity death. */
    @Override
    public void onDeathE(LivingEntity entity, DamageSource src, float level) {}

    @Override
    public int getTickInterval() { return 20; }
}
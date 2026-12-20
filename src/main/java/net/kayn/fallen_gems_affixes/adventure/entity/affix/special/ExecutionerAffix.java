package net.kayn.fallen_gems_affixes.adventure.entity.affix.special;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.kayn.fallen_gems_affixes.adventure.entity.EntityAffixInstance;
import net.kayn.fallen_gems_affixes.adventure.entity.affix.EntityAffix;
import net.kayn.fallen_gems_affixes.adventure.entity.affix.ScaledValue;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.rtxyd.fallen.lib.runtime.forgemod.util.DamageUtil;

public class ExecutionerAffix extends EntityAffix {

    public static final ResourceLocation TYPE = ResourceLocation.fromNamespaceAndPath("fallen_gems_affixes", "executioner");

    public static final Codec<ExecutionerAffix> CODEC = RecordCodecBuilder.create(inst -> inst.group(
            Codec.FLOAT.optionalFieldOf("threshold", 0.30f).forGetter(a -> a.threshold),
            ScaledValue.CODEC.fieldOf("bonus_damage").forGetter(a -> a.bonusDamage)
    ).apply(inst, ExecutionerAffix::new));

    private final float threshold;
    private final ScaledValue bonusDamage;

    public ExecutionerAffix(float threshold, ScaledValue bonusDamage) {
        this.threshold   = threshold;
        this.bonusDamage = bonusDamage;
    }

    @Override
    public float onHitE(EntityAffixInstance inst, Entity target, float damage) {
        if (!(target instanceof LivingEntity living)) return damage;
        LivingEntity entity = inst.entity();
        if ((living.getHealth() / living.getMaxHealth()) > threshold) return damage;
        DamageSource src = entity.damageSources().mobAttack(entity);
        DamageUtil.hurtNoRecurse(src, living, bonusDamage.get(inst.level()));
        return damage;
    }

    @Override public ResourceLocation getType()              { return TYPE; }
    @Override public Codec<? extends EntityAffix> getCodec() { return CODEC; }
}
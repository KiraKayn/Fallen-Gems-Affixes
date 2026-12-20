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
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.phys.AABB;
import net.rtxyd.fallen.lib.runtime.forgemod.util.DamageUtil;
import net.rtxyd.fallen.lib.util.MutableBoolean;

public class ApexAffix extends EntityAffix {

    public static final ResourceLocation TYPE = ResourceLocation.fromNamespaceAndPath("fallen_gems_affixes", "apex");

    public static final Codec<ApexAffix> CODEC = RecordCodecBuilder.create(inst -> inst.group(
            ScaledValue.CODEC.fieldOf("bonus_damage").forGetter(a -> a.bonusDamage),
            Codec.FLOAT.optionalFieldOf("check_radius", 16.0f).forGetter(a -> a.checkRadius)
    ).apply(inst, ApexAffix::new));

    private final ScaledValue bonusDamage;
    private final float checkRadius;

    public ApexAffix(ScaledValue bonusDamage, float checkRadius) {
        this.bonusDamage = bonusDamage;
        this.checkRadius = checkRadius;
    }

    @Override
    public float onHitE(EntityAffixInstance inst, Entity target, float damage) {
        if (!(target instanceof LivingEntity living)) return damage;
        LivingEntity entity = inst.entity();
        AABB box = entity.getBoundingBox().inflate(checkRadius);
        boolean alone = entity.level().getEntitiesOfClass(Monster.class, box, e -> e != entity).isEmpty();
        if (!alone) return damage;
        DamageSource src = entity.damageSources().mobAttack(entity);
        DamageUtil.hurtNoRecurse(src, living, bonusDamage.get(inst.level()));
        return damage;
    }

    @Override public ResourceLocation getType()              { return TYPE; }
    @Override public Codec<? extends EntityAffix> getCodec() { return CODEC; }
}
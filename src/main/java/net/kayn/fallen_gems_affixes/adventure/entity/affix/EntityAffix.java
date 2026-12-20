package net.kayn.fallen_gems_affixes.adventure.entity.affix;

import com.mojang.serialization.Codec;
import net.kayn.fallen_gems_affixes.adventure.entity.EntityAffixBehavior;
import net.kayn.fallen_gems_affixes.adventure.entity.EntityAffixInstance;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

public abstract class EntityAffix implements EntityAffixBehavior {
    /** The class-level type ID used for codec dispatch (e.g. "fallen_gems_affixes:enrage"). */
    public abstract ResourceLocation getType();
    public abstract Codec<? extends EntityAffix> getCodec();

    /** Called every {@link #getTickInterval()} server ticks. */
    @Override
    public void onTickE(EntityAffixInstance inst) {}

    /** Return modified damage amount. Return ≤ 0 to cancel the event. */
    @Override
    public float onHurtE(EntityAffixInstance inst, DamageSource src, float amount) { return amount; }

    /**
     * Called after the entity successfully attacks a target.
     *
     * @return
     */
    @Override
    public float onHitE(EntityAffixInstance inst, Entity target, float damage) {return damage;}

    /** Called after the entity takes damage. */
    @Override
    public void doPostHurtE(EntityAffixInstance inst, DamageSource src) {}

    /** Called on entity death. */
    @Override
    public void onDeathE(EntityAffixInstance inst, DamageSource src) {}

    @Override
    public int getTickInterval() { return 20; }
}
package net.kayn.fallen_gems_affixes.adventure.set.bonus;

import net.minecraft.client.renderer.EffectInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.phys.HitResult;
import net.neoforged.neoforge.event.entity.living.LivingKnockBackEvent;
import net.rtxyd.fallen.lib.runtime.forgemod.addon.apotheosis.WrappedCritContext;
import net.rtxyd.fallen.lib.util.call.*;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

public class ResourceCallbacks {

    /**
     * A cancellation request for the current callback execution phase.
     *
     * <p>The cancellation state is checked after all callbacks in the
     * current phase have completed.
     */
    public static class CancelFlag {
        private boolean flag = false;
        public CancelFlag() {}
        public void set(boolean flag) {
            this.flag = flag;
        }
        public boolean isCanceled() {
            return flag;
        }
    }

    /**
     * Special context for shield block event, since it has too many modifiable fields.
     */
    public static class ShieldBlockEventContext {
        private float shieldDamage;
        private boolean isBlocked;
        private final float originalBlockedDamage;
        private final boolean isOriginalBlocked;
        public ShieldBlockEventContext(float shieldDamage, boolean isBlocked, float originalBlockedDamage, boolean isOriginalBlocked) {
            this.shieldDamage = shieldDamage;
            this.isBlocked = isBlocked;
            this.originalBlockedDamage = originalBlockedDamage;
            this.isOriginalBlocked = isOriginalBlocked;
        }
        public float getShieldDamage() {
            return shieldDamage;
        }
        public void setShieldDamage(float shieldDamage) {
            this.shieldDamage = shieldDamage;
        }
        public boolean isBlocked() {
            return isBlocked;
        }
        public void setBlocked(boolean blocked) {
            isBlocked = blocked;
        }
        public boolean isOriginalBlocked() {
            return isOriginalBlocked;
        }
        public float getOriginalBlockedDamage() {
            return originalBlockedDamage;
        }
    }
    public static class KnockBackEventContext {
        private final LivingKnockBackEvent event;
        public KnockBackEventContext(LivingKnockBackEvent event) {
            this.event = event;
        }
        public double getOriginalRatioZ() {
            return event.getOriginalRatioZ();
        }
        public double getOriginalRatioX() {
            return event.getOriginalRatioX();
        }
        public float getOriginalStrength() {
            return event.getOriginalStrength();
        }
        public double getRatioX() {
            return event.getRatioX();
        }
        public double getRatioZ() {
            return event.getRatioZ();
        }
        public void setRatioX(double ratioX) {
            event.setRatioX(ratioX);
        }
        public void setRatioZ(double ratioZ) {
            event.setRatioX(ratioZ);
        }
        public void setStrength(float strength) {
            event.setStrength(strength);
        }
    }

    private static final int DEFAULT_CAPACITY = 5;
    private final ResourceInstance inst;
    private List<Consumer<ResourceInstance>> resetCallback;
    private List<Consumer<ResourceInstance>> tickCallback;
    private List<TriFunction<ResourceInstance, Float, BonusResource.From, Float>> recoverValueCallback;
    private List<TriFunction<ResourceInstance, Float, BonusResource.From, Float>> consumeValueCallback;
    private List<PentaFunction<ResourceInstance, DamageSource, LivingEntity, Float, CancelFlag, Float>> onHitCallback;
    private List<QuadFunction<ResourceInstance, DamageSource, Float, CancelFlag, Float>> onHurtCallback;
    private List<PentaFunction<ResourceInstance, DamageSource, LivingEntity, Float, WrappedCritContext, Float>> apothCritFinishedCallback;
    private List<QuadConsumer<ResourceInstance, Entity, DamageSource, CancelFlag>> onKillCallback;
    private List<TriConsumer<ResourceInstance, DamageSource, CancelFlag>> onDeathCallback;
    private List<PentaFunction<ResourceInstance, DamageSource, Float, ShieldBlockEventContext, CancelFlag, Float>> onShieldBlockCallback;
    private List<QuadConsumer<ResourceInstance, Projectile, HitResult, ResourceCallbacks.CancelFlag>> onProjectileHit;
    private List<TriConsumer<ResourceInstance, MobEffectInstance, CancelFlag>> onEffectApplicableCallback;
    private List<TriConsumer<ResourceInstance, KnockBackEventContext, CancelFlag>> onKnockBackCallback;

    public ResourceCallbacks(ResourceInstance inst) {
        this.inst = inst;
    }


    public void onKill(LivingEntity dead, DamageSource source, CancelFlag cancelFlag) {
        if (onKillCallback == null) return;
        for (var call : onKillCallback) {
            if (cancelFlag.flag) return;
            call.accept(inst, dead, source, cancelFlag);
        }
    }

    public void onDeath(DamageSource source, CancelFlag cancelFlag) {
        if (onDeathCallback == null) return;
        for (var call : onDeathCallback) {
            if (cancelFlag.flag) return;
            call.accept(inst, source, cancelFlag);
        }
    }

    public float onHurt(DamageSource source, float damage, CancelFlag cancelFlag) {
        if (onHurtCallback == null) return damage;
        for (var call : onHurtCallback) {
            if (cancelFlag.flag) return damage;
            damage = call.apply(inst, source, damage, cancelFlag);
        }
        return damage;
    }
    public float onHit(DamageSource source, LivingEntity target, float damage, CancelFlag cancelFlag) {
        if (onHitCallback == null) return damage;
        for (var call : onHitCallback) {
            if (cancelFlag.flag) return damage;
            damage = call.apply(inst, source, target, damage, cancelFlag);
        }
        return damage;
    }

    public float onRecover(float value, BonusResource.From from) {
        if (recoverValueCallback == null) return value;
        for (var call : recoverValueCallback) {
            value = call.apply(inst, value, from);
        }
        return value;
    }

    public float onConsume(float value, BonusResource.From from) {
        if (consumeValueCallback == null) return value;
        for (var call : consumeValueCallback) {
            value = call.apply(inst, value, from);
        }
        return value;
    }

    public void onReset() {
        if (resetCallback == null) return;
        for (Consumer<ResourceInstance> consumer : resetCallback) {
            consumer.accept(inst);
        }
    }

    public void onTick() {
        if (tickCallback == null) return;
        for (Consumer<ResourceInstance> consumer : tickCallback) {
            consumer.accept(inst);
        }
    }

    public void onProjectileImpact(Projectile projectile, HitResult result, CancelFlag flag) {
        if (onProjectileHit == null) return;
        for (QuadConsumer<ResourceInstance, Projectile, HitResult, CancelFlag> consumer : onProjectileHit) {
            consumer.accept(inst, projectile, result, flag);
        }
    }

    public float onApothCritFinished(DamageSource source, LivingEntity target, float damage, WrappedCritContext context) {
        if (apothCritFinishedCallback == null) return damage;
        for (PentaFunction<ResourceInstance, DamageSource, LivingEntity, Float, WrappedCritContext, Float> function : apothCritFinishedCallback) {
            damage = function.apply(inst, source, target, damage, context);
        }
        return damage;
    }

    public float onShieldBlock(DamageSource source, float damage, ShieldBlockEventContext ctx, CancelFlag flag) {
        if (onShieldBlockCallback == null) return damage;
        for (PentaFunction<ResourceInstance, DamageSource, Float, ShieldBlockEventContext, CancelFlag, Float> function : onShieldBlockCallback) {
            damage = function.apply(inst, source, damage,ctx, flag);
        }
        return damage;
    }

    public void onKnockBack(ResourceInstance resourceInstance, KnockBackEventContext ctx, CancelFlag flag) {
        if (onKnockBackCallback == null) return;
        for (TriConsumer<ResourceInstance, KnockBackEventContext, CancelFlag> consumer : onKnockBackCallback) {
            consumer.accept(resourceInstance, ctx, flag);
        }
    }

    /**
     * In resetCallback, you cannot assume {@literal BoundHolder<BonusResource> } item is valid,
     * It's probably invalid, but to assure the cleanup is done, we need to invoke it when holder is invalid.
     * @param o
     */
    public void addResetCallback(Consumer<ResourceInstance> o) {
        if (resetCallback == null) {
            resetCallback = new ArrayList<>(DEFAULT_CAPACITY);
        }
        resetCallback.add(o);
    }

    public void addTickCallback(Consumer<ResourceInstance> consumer) {
        if (tickCallback == null) {
            tickCallback = new ArrayList<>(DEFAULT_CAPACITY + 3);
        }
        tickCallback.add(consumer);
    }

    public void addRecoverValueCallback(TriFunction<ResourceInstance, Float, BonusResource.From, Float> function) {
        if (recoverValueCallback == null) {
            recoverValueCallback = new ArrayList<>(DEFAULT_CAPACITY);
        }
        recoverValueCallback.add(function);
    }

    public void addConsumeValueCallback(TriFunction<ResourceInstance, Float, BonusResource.From, Float> function) {
        if (consumeValueCallback == null) {
            consumeValueCallback = new ArrayList<>(DEFAULT_CAPACITY);
        }
        consumeValueCallback.add(function);
    }

    public void addOnHitCallback(PentaFunction<ResourceInstance, DamageSource, LivingEntity, Float, CancelFlag, Float> onHit) {
        if (onHitCallback == null) {
            onHitCallback = new ArrayList<>(DEFAULT_CAPACITY);
        }
        onHitCallback.add(onHit);
    }

    public void addOnHurtCallback(QuadFunction<ResourceInstance, DamageSource, Float, CancelFlag, Float> onHurt) {
        if (onHurtCallback == null) {
            onHurtCallback = new ArrayList<>(DEFAULT_CAPACITY);
        }
        onHurtCallback.add(onHurt);
    }

    /**
     * @param onKill return true means cancel death
     */

    public void addKillCallback(QuadConsumer<ResourceInstance, Entity, DamageSource, CancelFlag> onKill) {
        if (onKillCallback == null) {
            onKillCallback = new ArrayList<>(DEFAULT_CAPACITY);
        }
        onKillCallback.add(onKill);
    }

    public void addDeathCallback(TriConsumer<ResourceInstance, DamageSource, CancelFlag> onDeath) {
        if (onDeathCallback == null) {
            onDeathCallback = new ArrayList<>(DEFAULT_CAPACITY);
        }
        onDeathCallback.add(onDeath);
    }

    public void addEffectApplicableCallback(TriConsumer<ResourceInstance, MobEffectInstance, CancelFlag> onEffectApplicable) {
        if (onEffectApplicableCallback == null) {
            onEffectApplicableCallback = new ArrayList<>(DEFAULT_CAPACITY);
        }
        onEffectApplicableCallback.add(onEffectApplicable);
    }

    public void addOnShieldBlockCallback(PentaFunction<ResourceInstance, DamageSource, Float, ShieldBlockEventContext, CancelFlag, Float> onBlock) {
        if (onShieldBlockCallback == null) {
            onShieldBlockCallback = new ArrayList<>(DEFAULT_CAPACITY);
        }
        onShieldBlockCallback.add(onBlock);
    }

    public void addApothCritFinishedCallback(PentaFunction<ResourceInstance, DamageSource, LivingEntity, Float, WrappedCritContext, Float> onApothCritFinished) {
        if (apothCritFinishedCallback == null) {
            apothCritFinishedCallback = new ArrayList<>(DEFAULT_CAPACITY);
        }
        apothCritFinishedCallback.add(onApothCritFinished);
    }

    public void addOnProjectileImpact(QuadConsumer<ResourceInstance, Projectile, HitResult, ResourceCallbacks.CancelFlag> consumer) {
        if (onProjectileHit == null) {
            onProjectileHit = new ArrayList<>(DEFAULT_CAPACITY);
        }
        onProjectileHit.add(consumer);
    }

    public void addOnKnockBackCallback(TriConsumer<ResourceInstance, KnockBackEventContext, CancelFlag> consumer) {
        if (onKnockBackCallback == null) {
            onKnockBackCallback = new ArrayList<>(DEFAULT_CAPACITY);
        }
        onKnockBackCallback.add(consumer);
    }
}

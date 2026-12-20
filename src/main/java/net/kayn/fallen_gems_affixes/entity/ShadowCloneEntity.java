package net.kayn.fallen_gems_affixes.entity;

import net.kayn.fallen_gems_affixes.adventure.set.bonus.BonusResource;
import net.kayn.fallen_gems_affixes.adventure.set.bonus.resource.actor.CombatResourceEntity;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;

public class ShadowCloneEntity extends CombatResourceEntity {

    public static final int DEFAULT_LIFETIME = 30 * 20;
    public static final double DEFAULT_SIGHT_DIST = 8.0d;

    private double distToOwnerEye = Double.MAX_VALUE;

    private int ticksAlive = 0;
    private boolean deathEventFired = false;

    private double offsetX = 0;
    private double offsetY = 0;
    private double offsetZ = 0;
    private boolean isWatchedByOwner;

    public ShadowCloneEntity(EntityType<? extends ShadowCloneEntity> type, Level level) {
        super(type, level);
        this.setNoGravity(true);
        this.noPhysics = true;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return PathfinderMob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 1.0)
                .add(Attributes.MOVEMENT_SPEED, 0.0)
                .add(Attributes.ATTACK_DAMAGE, 1.0)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0);
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
    }

    @Override
    public void tick() {
        this.setNoGravity(true);
        this.noPhysics = true;
        this.setDeltaMovement(Vec3.ZERO);

        super.tick();

        if (this.isRemoved()) return;

        LivingEntity owner = getOwner();

        if (!this.level().isClientSide) {
            ticksAlive++;
            if (ticksAlive >= DEFAULT_LIFETIME) {
                onConsumed(BonusResource.From.PLAY);
                this.discard();
                return;
            }
            if (owner == null || owner.isDeadOrDying()) {
                this.discard();
                return;
            }
            this.isWatchedByOwner = traceSight(owner);
        }

        if (owner != null) {
            this.setPos(
                    owner.getX() + offsetX,
                    owner.getY() + offsetY,
                    owner.getZ() + offsetZ
            );
            this.setDeltaMovement(Vec3.ZERO);
            this.setYRot(owner.getYRot());
            this.yHeadRot = owner.yHeadRot;
            this.setXRot(owner.getXRot());
        }
    }

    private boolean traceSight(LivingEntity entity) {
        boolean flag = false;
        Vec3 eyePos = entity.getEyePosition();
        Vec3 lookVec = entity.getLookAngle();
        Vec3 endPos = eyePos.add(lookVec.scale(DEFAULT_SIGHT_DIST));
        var hit = this.getBoundingBox().clip(eyePos, endPos);
        if (hit.isPresent()) {
            this.distToOwnerEye = hit.get().distanceToSqr(eyePos);
            flag = true;
        }
        return flag;
    }

    @Nullable
    public LivingEntity getOwner() {
        if (getOwnerUUID() == null) return null;
        Entity entity = this.level().getEntity(getOwnerId());
        if (entity == null || !entity.getUUID().equals(getOwnerUUID())) return null;
        return (LivingEntity) entity;
    }

    public void setOffset(double x, double y, double z) {
        this.offsetX = x;
        this.offsetY = y;
        this.offsetZ = z;
    }

    @Override
    public boolean isPushable() { return false; }

    @Override
    protected void doPush(net.minecraft.world.entity.Entity entity) {}

    @Override
    protected void pushEntities() {}

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (this.level().isClientSide) return false;
        if (this.isRemoved()) return false;
        if (source.getEntity() instanceof ShadowCloneEntity) return false;

        if (source.getEntity() instanceof Player attacker
                && getOwnerUUID().equals(attacker.getUUID())) return false;

        if (isDieOnHit()) {
            onConsumed();
            this.discard();
            return true;
        }
        return super.hurt(source, amount);
    }

    @Override
    public void die(DamageSource cause) {
        onConsumed(BonusResource.From.PLAY);
        super.die(cause);
    }

    @Override
    public void onConsumed(BonusResource.From from) {
        if (!this.level().isClientSide && !deathEventFired) {
            deathEventFired = true;
            getResourceInst().consume(this, from);
        }
    }

    public void strikeTarget(net.minecraft.world.entity.LivingEntity target, float multiplier) {
        LivingEntity owner = getOwner();
        if (owner == null || target.isDeadOrDying() || this.isRemoved()) return;
        float damage = (float) (owner.getAttributeValue(Attributes.ATTACK_DAMAGE) * multiplier);
        int time = target.invulnerableTime;
        target.invulnerableTime = 0;
        target.hurt(this.level().damageSources().mobAttack(this), damage);
        target.invulnerableTime = time;
    }

    @Override
    public boolean shouldBeSaved() { return false; }

    @Override @Nullable
    protected SoundEvent getHurtSound(DamageSource src) { return null; }

    @Override @Nullable
    protected SoundEvent getDeathSound() { return null; }

    @Override @Nullable
    public SoundEvent getAmbientSound() { return null; }

    public boolean isWatchedByOwner() {
        return isWatchedByOwner;
    }

    public double getDistToOwnerEye() {
        return distToOwnerEye;
    }
}
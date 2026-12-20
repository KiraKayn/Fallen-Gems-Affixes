package net.kayn.fallen_gems_affixes.adventure.set.bonus.resource.def;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.kayn.fallen_gems_affixes.Fallen;
import net.kayn.fallen_gems_affixes.FallenGemsAffixes;
import net.kayn.fallen_gems_affixes.adventure.set.bonus.BonusResource;
import net.kayn.fallen_gems_affixes.adventure.set.bonus.ResourceInstance;
import net.kayn.fallen_gems_affixes.adventure.set.bonus.resource.actor.IResourceEntity;
import net.kayn.fallen_gems_affixes.entity.ShadowCloneEntity;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.rtxyd.fallen.lib.runtime.forgemod.addon.Cooldowns;

import java.util.List;

public class ShadowClone extends BonusResource {
    private final double spawnRadius;
    private final double searchRadius;
    private final int spawnCd;
    private final int interactCd;
    private final int attackCd;
    public static final ResourceLocation SPAWN_CD = FallenGemsAffixes.id("shadow_clone_spawn_cd");
    public static final ResourceLocation INTERACT_CD = FallenGemsAffixes.id("shadow_clone_interact_cd");
    public static final ResourceLocation ATTACK_CD = FallenGemsAffixes.id("shadow_clone_attack_cd");

    public static final Codec<ShadowClone> CODEC = RecordCodecBuilder.create(inst -> inst.group(
            ResourceBase.CODEC.fieldOf("base").forGetter(a -> a.base),
            Codec.DOUBLE.fieldOf("spawn_radius").forGetter(a -> a.spawnRadius),
            Codec.DOUBLE.fieldOf("search_radius").forGetter(a -> a.searchRadius),
            Codec.INT.fieldOf("spawn_cd").forGetter(a -> a.spawnCd),
            Codec.INT.fieldOf("interact_cd").forGetter(a -> a.interactCd),
            Codec.INT.fieldOf("attack_cd").forGetter(a -> a.attackCd)
    ).apply(inst, ShadowClone::new));

    protected ShadowClone(ResourceBase base, double spawnRadius, double searchRadius, int spawnCd, int interactCd, int attackCd) {
        super(base);
        this.spawnRadius = spawnRadius;
        this.searchRadius = searchRadius;
        this.spawnCd = spawnCd;
        this.interactCd = interactCd;
        this.attackCd = attackCd;
    }

    @Override
    public void onAttack(LivingEntity target, ResourceInstance resInst, float damage, boolean isSpecial) {
        List<ShadowCloneEntity> clones = resInst.getValidEntities(resInst.getOwner().level(), ShadowCloneEntity.class);
        resInst.sycEntities();
        for (ShadowCloneEntity clone : clones) {
            clone.strikeTarget(target, damage);
        }
    }

    @Override
    public void onAoe(ResourceInstance resInst, AABB center, Level level, float damage, double radius, boolean isSpecial) {
        LivingEntity owner = resInst.getOwner();
        List<LivingEntity> targets = owner.level().getEntitiesOfClass(LivingEntity.class, center.inflate(radius),
                e -> e != owner && !(e instanceof ShadowCloneEntity) && !e.isDeadOrDying());
        for (LivingEntity target : targets) {
            int time = target.invulnerableTime;
            target.invulnerableTime = 0;
            target.hurt(owner.level().damageSources().magic(), damage);
            target.invulnerableTime = time;
        }
    }

    @Override
    public boolean onRecover(ResourceInstance inst, From from, float value) {
        if (value <= 0) return false;
        LivingEntity owner = inst.getOwner();
        double angleStep = 2.0 * Math.PI / value;

        for (int i = 0; i < value; i++) {
            double angle = angleStep * i;
            double offsetX = spawnRadius * Math.cos(angle);
            double offsetZ = spawnRadius * Math.sin(angle);
            ShadowCloneEntity clone = new ShadowCloneEntity(Fallen.TricksterEntities.SHADOW_CLONE.get(), owner.level());
            clone.init(inst);
            clone.setOffset(offsetX, 0.0, offsetZ);

            clone.setPos(owner.getX() + offsetX, owner.getY(), owner.getZ() + offsetZ);
            clone.setYRot(owner.getYRot());
            owner.level().addFreshEntity(clone);
        }
        return true;
    }

    @Override
    public boolean onConsume(ResourceInstance inst, From from, float value) {
        return super.onConsume(inst, from, value);
    }

    @Override
    public boolean onConsume(ResourceInstance inst, From from, IResourceEntity resEntity) {
        return super.onConsume(inst, from, resEntity);
    }

    @Override
    public boolean isOnCooldown(ResourceInstance resourceInstance, Ability ability) {
        return switch (ability) {
            case SPAWN -> Cooldowns.isOnCooldown(SPAWN_CD, resourceInstance.getOwner());
            case ATTACK -> Cooldowns.isOnCooldown(ATTACK_CD, resourceInstance.getOwner());
            case INTERACT -> Cooldowns.isOnCooldown(INTERACT_CD, resourceInstance.getOwner());
            default -> false;
        };
    }

    @Override
    public void startCooldown(ResourceInstance resourceInstance, Ability ability) {
        switch (ability) {
            case SPAWN -> {
                Cooldowns.startCooldown(SPAWN_CD, resourceInstance.getOwner(), spawnCd);
            }
            case ATTACK -> {
                Cooldowns.startCooldown(ATTACK_CD, resourceInstance.getOwner(), attackCd);
            }
            case INTERACT -> {
                Cooldowns.startCooldown(INTERACT_CD, resourceInstance.getOwner(), interactCd);
            }
        }
    }

    @Override
    public boolean canInteractNow(ResourceInstance instance, IResourceEntity entity) {
        return entity.isWatchedByOwner();
    }

    public List<ShadowCloneEntity> getActualClones(LivingEntity entity) {
        AABB area = entity.getBoundingBox().inflate(searchRadius);
        return entity.level().getEntitiesOfClass(ShadowCloneEntity.class, area, clone -> {
            LivingEntity owner = clone.getOwner();
            return owner != null && owner.getUUID().equals(entity.getUUID());
        });
    }

    @Override
    public Codec<? extends BonusResource> getCodec() {
        return CODEC;
    }
}

package net.kayn.fallen_gems_affixes.adventure.set.bonus.resource.def;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.kayn.fallen_gems_affixes.adventure.set.bonus.BonusResource;
import net.kayn.fallen_gems_affixes.adventure.set.bonus.ResourceInstance;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.rtxyd.fallen.lib.runtime.forgemod.util.VisualUtil;

import java.util.List;

public class BastionOrb extends BonusResource {
    public static final Codec<BastionOrb> CODEC = RecordCodecBuilder.create(inst -> inst.group(
            ResourceBase.CODEC.fieldOf("base").forGetter(a -> a.base)
    ).apply(inst, BastionOrb::new));

    protected BastionOrb(ResourceBase base) {
        super(base);
    }

    @Override
    public void onRenderClientVisual(ResourceInstance resourceInstance) {
        super.onRenderClientVisual(resourceInstance);
        int orbs = (int) resourceInstance.current();
        if (orbs <= 0) return;
        Player player = (Player) resourceInstance.getOwner();
        Level level = player.level();
        double[] dx = {0, 1.2, 0, -1.2};
        double[] dz = {-1.2, 0, 1.2, 0};

        for (int i = 0; i < orbs; i++) {
            double x = player.getX() + dx[i % dx.length];
            double y = player.getY() + 1.1;
            double z = player.getZ() + dz[i % dz.length];
            VisualUtil.addParticles(level, ParticleTypes.END_ROD,
                    x, y, z, 2, 0.04, 0.04, 0.04, 0.005);
        }

        if (resourceInstance.isMax()) {
            VisualUtil.addParticles(level, ParticleTypes.TOTEM_OF_UNDYING,
                    player.getX(), player.getY() + 1, player.getZ(),
                    4, 0.3, 0.6, 0.3, 0.15);
        }
    }

    @Override
    public void onAttack(LivingEntity target, ResourceInstance resInst, float damage, boolean isSpecial) {
        LivingEntity entity = resInst.getOwner();
        AABB cleaveArea = target.getBoundingBox().inflate(3.0);
        float cleaveDamage = damage * 0.35f;
        DamageSource source;
        if (entity instanceof Player player) {
            source = player.damageSources().playerAttack(player);
        } else {
            source = entity.damageSources().mobAttack(entity);
        }
        entity.level().getEntitiesOfClass(LivingEntity.class, cleaveArea,
                e -> e != entity && e != target && !(e instanceof Player) && !e.isDeadOrDying()).forEach(e -> {
                    int time = e.invulnerableTime;
                    e.invulnerableTime = 0;
                    e.hurt(source, cleaveDamage);
                    e.invulnerableTime = time;
                });

        if (entity.level() instanceof ServerLevel sl) {
            sl.sendParticles(ParticleTypes.SWEEP_ATTACK, target.getX(), target.getY() + 1, target.getZ(),
                    6, 1.5, 0.1, 1.5, 0);
        }
    }

    @Override
    public void onAoe(ResourceInstance resInst, AABB center, Level level, float damage, double radius, boolean isSpecial) {
        LivingEntity entity = resInst.getOwner();
        if (!isSpecial) {
            release(entity, entity.getX(), entity.getY() + 0.5, entity.getZ(), damage, radius, level);
            return;
        }
        releaseMega(entity, damage, radius, level);
    }

    public void release(LivingEntity entity, double cx, double cy, double cz, float damage, double radius, Level level) {
        AABB area = new AABB(cx - radius, cy - radius, cz - radius,
                cx + radius, cy + radius, cz + radius);
        List<LivingEntity> targets = level.getEntitiesOfClass(LivingEntity.class, area,
                e -> e != entity && !e.isDeadOrDying()
                        && !(e instanceof Player)
                        && e.distanceToSqr(cx, cy, cz) <= radius * radius);
        DamageSource source;
        if (entity instanceof Player player) {
            source = level.damageSources().playerAttack(player);
        } else {
            source = level.damageSources().mobAttack(entity);
        }

        for (LivingEntity target : targets) {
            target.hurt(source, damage);
            double ddx = target.getX() - cx;
            double ddz = target.getZ() - cz;
            double dist = Math.sqrt(ddx * ddx + ddz * ddz);
            if (dist > 0.01) target.knockback(1.5, -ddx / dist, -ddz / dist);
        }

        if (level instanceof ServerLevel sl) {
            int count = Math.max(10, (int)(radius * 5));
            sl.sendParticles(ParticleTypes.EXPLOSION, cx, cy + 0.5, cz, count / 3, radius * 0.5, 0.3, radius * 0.5, 0.03);
            sl.sendParticles(ParticleTypes.SWEEP_ATTACK, cx, cy + 0.5, cz, count, radius * 0.7, 0.1, radius * 0.7, 0);
            sl.sendParticles(ParticleTypes.CRIT, cx, cy + 0.5, cz, count, radius * 0.4, 0.3, radius * 0.4, 0.1);
        }
    }

    public void releaseMega(LivingEntity entity, float damage, double radius, Level level) {
        release(entity, entity.getX(), entity.getY() + 0.5, entity.getZ(), damage, radius, level);
        if (level instanceof ServerLevel sl) {
            sl.sendParticles(ParticleTypes.EXPLOSION_EMITTER,
                    entity.getX(), entity.getY() + 1, entity.getZ(), 3, 0, 0, 0, 0);
            sl.sendParticles(ParticleTypes.TOTEM_OF_UNDYING,
                    entity.getX(), entity.getY() + 1, entity.getZ(),
                    40, radius * 0.4, 1.0, radius * 0.4, 0.4);
        }
    }

    @Override
    public Codec<? extends BonusResource> getCodec() {
        return CODEC;
    }
}

package net.kayn.fallen_gems_affixes.adventure.set.bonus.piece.deadeye_piece;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.kayn.fallen_gems_affixes.Fallen;
import net.kayn.fallen_gems_affixes.adventure.set.bonus.ResourceInstance;
import net.kayn.fallen_gems_affixes.adventure.set.bonus.SetBonusHelper;
import net.kayn.fallen_gems_affixes.adventure.set.bonus.extra_data.DeadeyeData;
import net.kayn.fallen_gems_affixes.adventure.set.bonus.piece.BonusPiece;
import net.kayn.fallen_gems_affixes.entity.SpiritEchoEntity;
import net.kayn.fallen_gems_affixes.util.MiscUtil;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.phys.EntityHitResult;

import java.util.List;

public class DeadeyeTier4 extends BonusPiece {
    private final int echoDurationTicks;
    private final float echoDamagePercent;
    private final float echoAoeRadius;
    private final int echoResourceGrant;

    public static Codec<DeadeyeTier4> CODEC = RecordCodecBuilder.create(inst -> inst.group(
            Codec.INT.fieldOf("echo_duration_ticks").forGetter(a -> a.echoDurationTicks),
            Codec.FLOAT.fieldOf("echo_damage_percent").forGetter(a -> a.echoDamagePercent),
            Codec.FLOAT.fieldOf("echo_aoe_radius").forGetter(a -> a.echoAoeRadius),
            Codec.INT.fieldOf("echo_resource_grant").forGetter(a -> a.echoResourceGrant)
    ).apply(inst, DeadeyeTier4::new));

    protected DeadeyeTier4(int echoDurationTicks, float echoDamagePercent, float echoAoeRadius, int echoResourceGrant) {
        super();
        this.echoDurationTicks = echoDurationTicks;
        this.echoDamagePercent = echoDamagePercent;
        this.echoAoeRadius = echoAoeRadius;
        this.echoResourceGrant = echoResourceGrant;
    }

    @Override
    public Codec<? extends BonusPiece> getCodec() {
        return CODEC;
    }

    @Override
    public void apply(ResourceInstance resInst) {
        resInst.addKillCallback((r, entity, source, flag) -> {
            if (source.getDirectEntity() instanceof AbstractArrow) {
                LivingEntity owner = r.getOwner();
                SpiritEchoEntity echo = new SpiritEchoEntity(Fallen.DeadeyeEntities.SPIRIT_ECHO.get(), entity.level());
                echo.setOwnerUUID(owner.getUUID());
                echo.setLifetime(echoDurationTicks);
                echo.setPos(entity.getX(), entity.getY() + 2.0, entity.getZ());
                entity.level().addFreshEntity(echo);
            }
        });
        resInst.addOnProjectileImpact((res, projectile, result, flag) -> {
            if (!(projectile instanceof AbstractArrow arrow)) return;
            if (result instanceof EntityHitResult entityHit) {
                if ((entityHit.getEntity() instanceof SpiritEchoEntity echo)) {
                    flag.set(true);
                    res.aoe(echo.getBoundingBox(), echo.level(), (float) (arrow.getBaseDamage() * echoDamagePercent), echoAoeRadius, false);
                    res.getOwner().level().playSound(null, echo.getX(), echo.getY(), echo.getZ(),
                            SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.PLAYERS, 1.0F, 1.0F);
                    res.recover(echoResourceGrant);
                    DeadeyeData data = SetBonusHelper.getDeadeyeData(res.getOwner(), true);
                    data.updateLastAction(res.getOwner().level().getGameTime());

                    List<LivingEntity> targets = echo.level().getEntitiesOfClass(LivingEntity.class, echo.getBoundingBox().inflate(echoAoeRadius),
                            e -> e != res.getOwner() && e.isAlive());

                    LivingEntity closest = findClosest(echo, targets);
                    if (closest != null)
                        res.mark(res.getOwner(), closest, -1);

                    if (echo.level() instanceof ServerLevel serverLevel) {
                        serverLevel.sendParticles(ParticleTypes.SOUL, echo.getX(), echo.getY() + 1, echo.getZ(), 20, 0.5, 0.5, 0.5, 0.05);
                    }

                    echo.discard();
                }
                return;
            }
        });
    }

    private static LivingEntity findClosest(SpiritEchoEntity echo, List<LivingEntity> candidates) {
        LivingEntity closest = null;
        double closestDist = Double.MAX_VALUE;
        for (LivingEntity e : candidates) {
            double d = e.distanceToSqr(echo);
            if (d < closestDist) {
                closestDist = d;
                closest = e;
            }
        }
        return closest;
    }

    @Override
    public Component getBonusDescription() {
        Component durVal = Component.literal(MiscUtil.fmt(echoDurationTicks / 20f) + "s").withStyle(ChatFormatting.DARK_RED);
        MutableComponent desc = Component.translatable("set_bonus.fallen_gems_affixes.deadeye.5", durVal);

        if (MiscUtil.isShiftDown()) {
            Component dmgVal   = Component.literal(MiscUtil.fmt(echoDamagePercent * 100f) + "%").withStyle(ChatFormatting.DARK_RED);
            Component grantVal = Component.literal(String.valueOf(echoResourceGrant)).withStyle(ChatFormatting.DARK_RED);
            desc.append(Component.translatable("set_bonus.fallen_gems_affixes.deadeye.5.shift", dmgVal, grantVal)
                    .withStyle(ChatFormatting.GRAY));
        }
        return desc;
    }
}

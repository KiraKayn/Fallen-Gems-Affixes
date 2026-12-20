package net.kayn.fallen_gems_affixes.adventure.set.bonus.resource.def;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.kayn.fallen_gems_affixes.adventure.set.bonus.BonusResource;
import net.kayn.fallen_gems_affixes.adventure.set.bonus.ResourceInstance;
import net.kayn.fallen_gems_affixes.adventure.set.bonus.SetBonusHelper;
import net.kayn.fallen_gems_affixes.entity.SpiritEchoEntity;
import net.kayn.fallen_gems_affixes.util.MiscUtil;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.List;

public class Focus extends BonusResource {
    private final int markDurationTicks;
    private final int focusDecayDelayTicks;
    public static final Codec<Focus> CODEC = RecordCodecBuilder.create(inst ->
        inst.group(
                ResourceBase.CODEC.fieldOf("base").forGetter(a -> a.base),
                Codec.INT.fieldOf("mark_duration").forGetter(a -> a.markDurationTicks),
                Codec.INT.fieldOf("focus_decay_delay_ticks").forGetter(a -> a.markDurationTicks)
        ).apply(inst, Focus::new)
    );

    protected Focus(ResourceBase base, int markDurationTicks, int focusDecayDelayTicks) {
        super(base);
        this.markDurationTicks = markDurationTicks;
        this.focusDecayDelayTicks = focusDecayDelayTicks;
    }

    @Override
    public void onAoe(ResourceInstance resInst, AABB center, Level level, float damage, double radius, boolean isSpecial) {
        doAoeBurst(center, level, resInst.getOwner(), damage, radius);
    }

    @Override
    public void onMark(ResourceInstance resourceInstance, LivingEntity entity, Entity target, int duration) {
        if (duration <= 0) {
            SetBonusHelper.applyMark(entity, target, markDurationTicks);
        } else {
            SetBonusHelper.applyMark(entity, target, duration);
        }
    }

    private static void doAoeBurst(AABB area, Level level, LivingEntity entity, float damage, double radius) {
        List<LivingEntity> targets = level.getEntitiesOfClass(LivingEntity.class, area.inflate(radius),
                e -> e != entity && e.isAlive() && !(e instanceof SpiritEchoEntity));
        for (LivingEntity t : targets) {
            t.hurt(entity.level().damageSources().indirectMagic(entity, entity), damage);
        }
        Vec3 center = area.getCenter();
        if (level instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(ParticleTypes.SONIC_BOOM, center.x, center.y + 1, center.z, 1, 0, 0, 0, 0);
        }
    }

    @Override
    public Codec<? extends BonusResource> getCodec() {
        return CODEC;
    }

    public Component getDescription() {
        return Component.literal(MiscUtil.fmt(markDurationTicks / 20f) + "s").withStyle(ChatFormatting.DARK_RED);
    }
}

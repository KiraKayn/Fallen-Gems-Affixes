package net.kayn.fallen_gems_affixes.adventure.entity.affix.special;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.kayn.fallen_gems_affixes.FallenGemsAffixes;
import net.kayn.fallen_gems_affixes.adventure.entity.EntityAffixInstance;
import net.kayn.fallen_gems_affixes.adventure.entity.affix.EntityAffix;
import net.kayn.fallen_gems_affixes.adventure.entity.affix.ScaledValue;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

import java.util.*;

public class PackLeaderAffix extends EntityAffix {

    public static final ResourceLocation TYPE =
            ResourceLocation.fromNamespaceAndPath(FallenGemsAffixes.MOD_ID, "pack_leader");

    private static final ResourceLocation ATK_ID = ResourceLocation.fromNamespaceAndPath(FallenGemsAffixes.MOD_ID, "pack_leader_attack");
    private static final ResourceLocation SPD_ID = ResourceLocation.fromNamespaceAndPath(FallenGemsAffixes.MOD_ID, "pack_leader_speed");

    private static final Map<UUID, Set<UUID>> BUFFED_MOBS = new HashMap<>();

    public static final Codec<PackLeaderAffix> CODEC = RecordCodecBuilder.create(inst -> inst.group(
            Codec.FLOAT.optionalFieldOf("radius", 16.0f).forGetter(a -> a.radius),
            ScaledValue.CODEC.fieldOf("attack_boost").forGetter(a -> a.attackBoost),
            ScaledValue.CODEC.fieldOf("speed_boost").forGetter(a -> a.speedBoost),
            Codec.INT.optionalFieldOf("interval", 40).forGetter(a -> a.interval)
    ).apply(inst, PackLeaderAffix::new));

    private final float radius;
    private final ScaledValue attackBoost;
    private final ScaledValue speedBoost;
    private final int interval;

    public PackLeaderAffix(float radius, ScaledValue attackBoost,
                           ScaledValue speedBoost, int interval) {
        this.radius      = radius;
        this.attackBoost = attackBoost;
        this.speedBoost  = speedBoost;
        this.interval    = interval;
    }

    @Override
    public void onTickE(EntityAffixInstance inst) {
        LivingEntity entity = inst.entity();
        if (!(entity.level() instanceof ServerLevel serverLevel)) return;

        UUID leaderId = entity.getUUID();
        Set<UUID> prevBuffed = BUFFED_MOBS.getOrDefault(leaderId, Collections.emptySet());

        List<Mob> inRange = serverLevel.getEntitiesOfClass(
                Mob.class,
                entity.getBoundingBox().inflate(radius),
                m -> m != entity && m.getType() == entity.getType() && m.isAlive());

        Set<UUID> nowBuffed = new HashSet<>();
        for (Mob mob : inRange) {
            applyOrRefresh(mob, Attributes.ATTACK_DAMAGE, ATK_ID, attackBoost.get(inst.level()));
            applyOrRefresh(mob, Attributes.MOVEMENT_SPEED, SPD_ID, speedBoost.get(inst.level()));
            nowBuffed.add(mob.getUUID());
        }

        for (UUID mobId : prevBuffed) {
            if (nowBuffed.contains(mobId)) continue;
            Entity mob = serverLevel.getEntity(mobId);
            if (mob instanceof Mob m) {
                removeModifier(m, Attributes.ATTACK_DAMAGE, ATK_ID);
                removeModifier(m, Attributes.MOVEMENT_SPEED, SPD_ID);
            }
        }

        if (nowBuffed.isEmpty()) {
            BUFFED_MOBS.remove(leaderId);
        } else {
            BUFFED_MOBS.put(leaderId, nowBuffed);
        }
    }

    @Override
    public void onDeathE(EntityAffixInstance inst, DamageSource src) {
        LivingEntity leader = inst.entity();
        Set<UUID> buffed = BUFFED_MOBS.remove(leader.getUUID());
        if (buffed == null || buffed.isEmpty()) return;
        if (!(leader.level() instanceof ServerLevel serverLevel)) return;

        for (UUID mobId : buffed) {
            Entity mob = serverLevel.getEntity(mobId);
            if (mob instanceof Mob m) {
                removeModifier(m, Attributes.ATTACK_DAMAGE, ATK_ID);
                removeModifier(m, Attributes.MOVEMENT_SPEED, SPD_ID);
            }
        }
    }

    private static void applyOrRefresh(Mob mob, Holder<Attribute> attr, ResourceLocation id, double value) {
        AttributeInstance inst = mob.getAttribute(attr);
        if (inst == null) return;
        if (inst.getModifier(id) == null)
            inst.addTransientModifier(
                    new AttributeModifier(id, value,
                            AttributeModifier.Operation.ADD_MULTIPLIED_BASE));
    }

    private static void removeModifier(Mob mob, Holder<Attribute> attr, ResourceLocation id) {
        AttributeInstance inst = mob.getAttribute(attr);
        if (inst != null) inst.removeModifier(id);
    }

    @Override public int getTickInterval()                    { return interval; }
    @Override public ResourceLocation getType()               { return TYPE; }
    @Override public Codec<? extends EntityAffix> getCodec()  { return CODEC; }
}
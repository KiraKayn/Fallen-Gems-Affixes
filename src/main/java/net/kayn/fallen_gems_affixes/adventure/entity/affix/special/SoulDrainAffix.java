package net.kayn.fallen_gems_affixes.adventure.entity.affix.special;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.kayn.fallen_gems_affixes.FallenGemsAffixes;
import net.kayn.fallen_gems_affixes.adventure.entity.EntityAffixInstance;
import net.kayn.fallen_gems_affixes.adventure.entity.affix.EntityAffix;
import net.kayn.fallen_gems_affixes.adventure.entity.affix.ScaledValue;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;

public class SoulDrainAffix extends EntityAffix {

    public static final ResourceLocation TYPE = ResourceLocation.fromNamespaceAndPath(FallenGemsAffixes.MOD_ID, "soul_drain");

    private static final ResourceLocation DRAIN_ID = ResourceLocation.fromNamespaceAndPath(FallenGemsAffixes.MOD_ID, "soul_drain_hp");

    public static final Codec<SoulDrainAffix> CODEC = RecordCodecBuilder.create(inst -> inst.group(
            ScaledValue.CODEC.fieldOf("steal_amount").forGetter(a -> a.stealAmount),
            Codec.INT.optionalFieldOf("duration_ticks", 200).forGetter(a -> a.duration),
            ScaledValue.CODEC.fieldOf("chance").forGetter(a -> a.chance)
    ).apply(inst, SoulDrainAffix::new));

    private final ScaledValue stealAmount;
    private final int duration;
    private final ScaledValue chance;

    public SoulDrainAffix(ScaledValue stealAmount, int duration, ScaledValue chance) {
        this.stealAmount = stealAmount;
        this.duration    = duration;
        this.chance      = chance;
    }

    @Override
    public float onHitE(EntityAffixInstance inst, Entity target, float damage) {
        if (!(target instanceof Player player)) return damage;
        LivingEntity entity = inst.entity();
        if (entity.getRandom().nextFloat() >= chance.get(inst.level())) return damage;

        AttributeInstance hp = player.getAttribute(Attributes.MAX_HEALTH);
        if (hp == null) return damage;

        double drain = stealAmount.get(inst.level());

        // Remove any existing drain first so multiple hits don't stack infinitely
        hp.removeModifier(DRAIN_ID);
        hp.addTransientModifier(new AttributeModifier(DRAIN_ID, -drain, AttributeModifier.Operation.ADD_VALUE));

        // Cap health if now exceeds new max
        if (player.getHealth() > player.getMaxHealth())
            player.setHealth(player.getMaxHealth());

        // Schedule removal after duration
        net.kayn.fallen_gems_affixes.util.DelayedTaskScheduler.schedule(entity.level(), duration, () -> {
            if (!player.isRemoved()) {
                AttributeInstance inst1 = player.getAttribute(Attributes.MAX_HEALTH);
                if (inst1 != null) inst1.removeModifier(DRAIN_ID);
            }
        });
        return damage;
    }

    @Override public ResourceLocation getType()              { return TYPE; }
    @Override public Codec<? extends EntityAffix> getCodec() { return CODEC; }
}

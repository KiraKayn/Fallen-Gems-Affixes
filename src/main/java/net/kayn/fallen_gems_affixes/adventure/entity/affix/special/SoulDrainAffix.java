package net.kayn.fallen_gems_affixes.adventure.entity.affix.special;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.kayn.fallen_gems_affixes.FallenGemsAffixes;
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
    public void doPostAttackE(LivingEntity entity, Entity target, float level) {
        if (!(target instanceof Player player)) return;
        if (entity.getRandom().nextFloat() >= chance.get(level)) return;

        AttributeInstance hp = player.getAttribute(Attributes.MAX_HEALTH);
        if (hp == null) return;

        double drain = stealAmount.get(level);

        // Remove any existing drain first so multiple hits don't stack infinitely
        hp.removeModifier(DRAIN_ID);
        hp.addTransientModifier(new AttributeModifier(DRAIN_ID, -drain, AttributeModifier.Operation.ADD_VALUE));

        // Cap health if now exceeds new max
        if (player.getHealth() > player.getMaxHealth())
            player.setHealth(player.getMaxHealth());

        // Schedule removal after duration
        net.kayn.fallen_gems_affixes.util.DelayedTaskScheduler.schedule(entity.level(), duration, () -> {
            if (!player.isRemoved()) {
                AttributeInstance inst = player.getAttribute(Attributes.MAX_HEALTH);
                if (inst != null) inst.removeModifier(DRAIN_ID);
            }
        });
    }

    @Override public ResourceLocation getType()              { return TYPE; }
    @Override public Codec<? extends EntityAffix> getCodec() { return CODEC; }
}

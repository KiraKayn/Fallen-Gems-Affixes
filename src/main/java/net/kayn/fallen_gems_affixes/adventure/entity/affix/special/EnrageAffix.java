package net.kayn.fallen_gems_affixes.adventure.entity.affix.special;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.kayn.fallen_gems_affixes.adventure.entity.EntityAffixInstance;
import net.kayn.fallen_gems_affixes.adventure.entity.affix.EntityAffix;
import net.kayn.fallen_gems_affixes.adventure.entity.affix.ScaledValue;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

public class EnrageAffix extends EntityAffix {

    public static final ResourceLocation TYPE = ResourceLocation.fromNamespaceAndPath("fallen_gems_affixes", "enrage");
    private static final ResourceLocation ATK_ID = ResourceLocation.parse("fga:enrage_attack");
    private static final ResourceLocation SPD_ID = ResourceLocation.parse("fga:enrage_speed");

    public static final Codec<EnrageAffix> CODEC = RecordCodecBuilder.create(inst -> inst.group(
            Codec.FLOAT.fieldOf("threshold").forGetter(a -> a.threshold),
            ScaledValue.CODEC.fieldOf("attack_boost").forGetter(a -> a.attackBoost),
            ScaledValue.CODEC.fieldOf("speed_boost").forGetter(a -> a.speedBoost)
    ).apply(inst, EnrageAffix::new));

    private final float threshold;
    private final ScaledValue attackBoost;
    private final ScaledValue speedBoost;

    public EnrageAffix(float threshold, ScaledValue attackBoost, ScaledValue speedBoost) {
        this.threshold   = threshold;
        this.attackBoost = attackBoost;
        this.speedBoost  = speedBoost;
    }

    @Override
    public void onTickE(EntityAffixInstance inst) {
        LivingEntity entity = inst.entity();
        boolean enraged = (entity.getHealth() / entity.getMaxHealth()) <= threshold;

        AttributeInstance atk = entity.getAttribute(Attributes.ATTACK_DAMAGE);
        AttributeInstance spd = entity.getAttribute(Attributes.MOVEMENT_SPEED);

        if (enraged) {
            if (atk != null && atk.getModifier(ATK_ID) == null)
                atk.addTransientModifier(new AttributeModifier(ATK_ID, attackBoost.get(inst.level()), AttributeModifier.Operation.ADD_MULTIPLIED_BASE));
            if (spd != null && spd.getModifier(SPD_ID) == null)
                spd.addTransientModifier(new AttributeModifier(SPD_ID, speedBoost.get(inst.level()), AttributeModifier.Operation.ADD_MULTIPLIED_BASE));
        } else {
            if (atk != null) atk.removeModifier(ATK_ID);
            if (spd != null) spd.removeModifier(SPD_ID);
        }
    }

    @Override public int getTickInterval()                             { return 10; }
    @Override public ResourceLocation getType()                        { return TYPE; }
    @Override public Codec<? extends EntityAffix> getCodec()           { return CODEC; }
}
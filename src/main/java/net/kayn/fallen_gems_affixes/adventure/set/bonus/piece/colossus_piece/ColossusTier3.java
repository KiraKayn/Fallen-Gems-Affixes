package net.kayn.fallen_gems_affixes.adventure.set.bonus.piece.colossus_piece;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.shadowsoffire.apothic_attributes.api.ALObjects;
import net.kayn.fallen_gems_affixes.FallenGemsAffixes;
import net.kayn.fallen_gems_affixes.adventure.set.bonus.BonusResource;
import net.kayn.fallen_gems_affixes.adventure.set.bonus.ResourceInstance;
import net.kayn.fallen_gems_affixes.adventure.set.bonus.piece.BonusPiece;
import net.kayn.fallen_gems_affixes.util.MiscUtil;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.rtxyd.fallen.lib.runtime.forgemod.addon.Cooldowns;
import net.rtxyd.fallen.lib.util.MutableInteger;
import net.rtxyd.fallen.lib.util.ins_attr.InsAttributeModifier;

public class ColossusTier3 extends BonusPiece {
    private final float resonanceHealFraction;
    private final float resonanceAttackSpeedBoost;
    private final int resonanceAttackSpeedDurationTicks;
    private final int resonanceCooldownReductionTicks;
    private final int resonanceApothCooldownReductionPercentage;

    private static final ResourceLocation ATSPD_ID = FallenGemsAffixes.id("colossus_resonance");
    private static final ResourceLocation COOLDOWN_MODIFIER_ID = FallenGemsAffixes.id("colossus_resonance");

    public static Codec<ColossusTier3> CODEC = RecordCodecBuilder.create(inst -> inst.group(
            Codec.FLOAT.fieldOf("resonance_heal_fraction").forGetter(a -> a.resonanceHealFraction),
            Codec.FLOAT.fieldOf("resonance_attackspeed_boost").forGetter(a -> a.resonanceAttackSpeedBoost),
            Codec.INT.fieldOf("resonance_attackspeed_durationticks").forGetter(a -> a.resonanceAttackSpeedDurationTicks),
            Codec.INT.fieldOf("resonance_cooldown_reduction_ticks").forGetter(a -> a.resonanceCooldownReductionTicks),
            Codec.INT.fieldOf("resonance_apoth_cooldown_reduction_fraction").forGetter(a -> a.resonanceApothCooldownReductionPercentage)
    ).apply(inst, ColossusTier3::new));

    protected ColossusTier3(float resonanceHealFraction, float resonanceAttackSpeedBoost, int resonanceAttackSpeedDurationTicks, int resonanceCooldownReductionTicks, int resonanceApothCooldownReductionPercentage) {
        super();
        this.resonanceHealFraction = resonanceHealFraction;
        this.resonanceAttackSpeedBoost = resonanceAttackSpeedBoost;
        this.resonanceAttackSpeedDurationTicks = resonanceAttackSpeedDurationTicks;
        this.resonanceCooldownReductionTicks = resonanceCooldownReductionTicks;
        this.resonanceApothCooldownReductionPercentage = resonanceApothCooldownReductionPercentage;
    }

    @Override
    public Codec<? extends BonusPiece> getCodec() {
        return CODEC;
    }

    @Override
    public void apply(ResourceInstance resInst) {
        MutableInteger modifierExpireTick = new MutableInteger(0);
        resInst.addRecoverValueCallback((resourceInstance, amount, from) -> {
            this.onRecoverOrConsume(resourceInstance, amount, from, modifierExpireTick);
            return amount;
        });
        resInst.addConsumeValueCallback((resourceInstance, amount, from) -> {
            this.onRecoverOrConsume(resourceInstance, amount, from, modifierExpireTick);
            return amount;
        });
        resInst.addResourceTickCallback(r -> {
            if (modifierExpireTick.addAndGet(-1) <= 0) {
                AttributeInstance atSpd = r.getOwner().getAttribute(Attributes.ATTACK_SPEED);
                if (atSpd != null) {
                    atSpd.removeModifier(ATSPD_ID);
                }
            }
        });
        resInst.addResetCallback(this::cleanup);
    }

    private void cleanup(ResourceInstance resource) {
        AttributeInstance cooldownReduction1 = resource.getOwner().getAttribute(ALObjects.Attributes.COOLDOWN_REDUCTION);
        if (cooldownReduction1 != null) {
            cooldownReduction1.removeModifier(COOLDOWN_MODIFIER_ID);
        }
        AttributeInstance atSpd = resource.getOwner().getAttribute(Attributes.ATTACK_SPEED);
        if (atSpd != null) {
            atSpd.removeModifier(ATSPD_ID);
        }
    }

    private float onRecoverOrConsume(ResourceInstance resource, float value, BonusResource.From from, MutableInteger expireTicker) {
        LivingEntity entity = resource.getOwner();
        entity.heal(resonanceHealFraction * (float) entity.getAttributeValue(Attributes.MAX_HEALTH) * value);

        if (entity.level() instanceof ServerLevel sl) {
            sl.sendParticles(ParticleTypes.HEART,
                    entity.getX(), entity.getY() + 1.5, entity.getZ(), 3, 0.3, 0.3, 0.3, 0.05);
        }

        AttributeInstance atSpd = entity.getAttribute(Attributes.ATTACK_SPEED);
        if (atSpd != null) {
            atSpd.removeModifier(ATSPD_ID);
            atSpd.addTransientModifier(new AttributeModifier(ATSPD_ID,
                    resonanceAttackSpeedBoost, AttributeModifier.Operation.ADD_MULTIPLIED_BASE));
            expireTicker.set(resonanceAttackSpeedDurationTicks);
        }

        AttributeInstance cooldownReduction = entity.getAttribute(ALObjects.Attributes.COOLDOWN_REDUCTION);
        if (cooldownReduction != null) {
            cooldownReduction.removeModifier(COOLDOWN_MODIFIER_ID);
            cooldownReduction.addTransientModifier(new AttributeModifier(COOLDOWN_MODIFIER_ID,
                    resonanceApothCooldownReductionPercentage, AttributeModifier.Operation.ADD_VALUE));
        }

        Cooldowns.commitPostModifierMatches(new Cooldowns.IDMatcher(COOLDOWN_MODIFIER_ID, new Cooldowns.MatchRule(Cooldowns.MatchPart.PATH, Cooldowns.MatchType.STARTS_WITH, "colossus")),
                entity, new InsAttributeModifier(InsAttributeModifier.Type.ADD_FINAL, COOLDOWN_MODIFIER_ID.toString(), -resonanceCooldownReductionTicks));
        return value;
    }

    @Override
    public Component getBonusDescription() {
        MutableComponent desc = Component.translatable("set_bonus.fallen_gems_affixes.colossus.4");

        if (MiscUtil.isShiftDown()) {
            Component heal = Component.literal(MiscUtil.fmt(resonanceHealFraction * 100f) + "%").withStyle(ChatFormatting.DARK_RED);
            Component speed = Component.literal(MiscUtil.fmt(resonanceAttackSpeedBoost * 100f) + "%").withStyle(ChatFormatting.DARK_RED);
            Component duration = Component.literal(MiscUtil.fmt(resonanceAttackSpeedDurationTicks / 20f) + "s").withStyle(ChatFormatting.DARK_RED);
            Component cd = Component.literal(MiscUtil.fmt(resonanceCooldownReductionTicks / 20f) + "s").withStyle(ChatFormatting.DARK_RED);
            desc.append(Component.translatable("set_bonus.fallen_gems_affixes.colossus.4.shift", heal, speed, duration, cd)
                    .withStyle(ChatFormatting.GRAY));
        }

        return desc;
    }
}

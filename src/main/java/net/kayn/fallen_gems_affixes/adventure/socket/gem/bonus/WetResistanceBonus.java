package net.kayn.fallen_gems_affixes.adventure.socket.gem.bonus;

import com.ibm.icu.text.DecimalFormat;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.shadowsoffire.apotheosis.socket.gem.GemClass;
import dev.shadowsoffire.apotheosis.socket.gem.GemInstance;
import dev.shadowsoffire.apotheosis.socket.gem.GemView;
import dev.shadowsoffire.apotheosis.socket.gem.Purity;
import dev.shadowsoffire.apotheosis.socket.gem.bonus.GemBonus;
import dev.shadowsoffire.placebo.util.StepFunction;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.common.util.AttributeTooltipContext;
import org.jetbrains.annotations.NotNull;

import java.util.Map;

public class WetResistanceBonus extends GemBonus implements IDamageOrResistanceBonus {

    public static final Codec<WetResistanceBonus> CODEC = RecordCodecBuilder.create(inst -> inst.group(
            gemClass(),
            Purity.mapCodec(StepFunction.CODEC).fieldOf("values").forGetter(b -> b.values)
    ).apply(inst, WetResistanceBonus::new));

    public final Map<Purity, StepFunction> values;

    public WetResistanceBonus(GemClass gemClass, Map<Purity, StepFunction> values) {
        super(gemClass);
        this.values = values;
    }

    @Override
    public float onHurt(GemInstance inst, DamageSource src, LivingEntity user, float amount) {
        return IDamageOrResistanceBonus.super.onHurt(inst, src, user, amount);
    }

    @Override
    public Component getSocketBonusTooltip(GemView gem, AttributeTooltipContext context) {
        DecimalFormat df = new DecimalFormat("#.##");
        double pct = values.get(gem.purity()).get(0) * 100;
        return Component.translatable("bonus.fallen_gems_affixes.wet_resistance.desc", df.format(pct))
                .withStyle(ChatFormatting.YELLOW);
    }

    @Override
    public boolean supports(Purity purity) {
        return values.containsKey(purity);
    }

    @Override
    public Codec<? extends GemBonus> getCodec() {
        return CODEC;
    }

    @Override
    public @NotNull BonusType getBonusType() {
        return BonusType.RESISTANCE;
    }

    @Override
    public @NotNull BonusName getBonusName() {
        return BonusName.WET;
    }

    @Override
    public float getValue(BonusType type, Purity purity, float level) {
        return this.values.get(purity).get(level);
    }

    @Override
    public boolean checkCondition(LivingEntity attacker, LivingEntity target, DamageSource damageSource, BonusType type) {
        return target.isInWaterOrRain();
    }
}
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
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.common.util.AttributeTooltipContext;
import org.jetbrains.annotations.NotNull;

import java.util.Map;

public class HydraBonus extends GemBonus implements IDamageOrResistanceBonus {

    public static final Codec<HydraBonus> CODEC = RecordCodecBuilder.create(inst -> inst.group(
            gemClass(),
            Purity.mapCodec(HydraData.CODEC).fieldOf("values").forGetter(b -> b.values)
    ).apply(inst, HydraBonus::new));

    // Damage reduction when NOT on fire
    // Extra damage taken when on fire
    public final Map<Purity, HydraData> values;


    public HydraBonus(GemClass gemClass, Map<Purity, HydraData> values) {
        super(gemClass);
        this.values = values;
    }

    @Override
    public Component getSocketBonusTooltip(GemView gem, AttributeTooltipContext rarity) {
        Purity purity = gem.purity();
        HydraData data = this.values.get(purity);
        DecimalFormat df = new DecimalFormat("#.##");
        double reductionPct = data.reduction * 100;
        double penaltyPct = data.firePenalty * 100;
        return Component.translatable("bonus.fallen_gems_affixes.hydra.desc",
                df.format(reductionPct),
                df.format(penaltyPct)
        ).withStyle(ChatFormatting.YELLOW);
    }

    @Override
    public float onHurt(GemInstance inst, DamageSource src, LivingEntity user, float amount) {
        return IDamageOrResistanceBonus.super.onHurt(inst, src, user, amount);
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
        return BonusType.BOTH;
    }

    @Override
    public @NotNull BonusName getBonusName() {
        return BonusName.HYDRA;
    }

    @Override
    public float getValue(BonusType type, Purity purity, float level) {
        if (type == BonusType.DAMAGE) {
            return this.values.get(purity).reduction;
        } else if (type == BonusType.RESISTANCE) {
            return this.values.get(purity).firePenalty;
        }
        return 0f;
    }

    @Override
    public boolean checkCondition(LivingEntity attacker, LivingEntity target, DamageSource damageSource, BonusType type) {
        boolean fireFlag = damageSource.is(DamageTypeTags.IS_FIRE);
        if (type == BonusType.DAMAGE) {
            return fireFlag;
        } else if (type == BonusType.RESISTANCE) {
            return !fireFlag && !target.hasEffect(MobEffects.FIRE_RESISTANCE);
        }
        return false;
    }

    public static record HydraData(float firePenalty, float reduction) {
        public static final Codec<HydraData> CODEC = RecordCodecBuilder.create(inst -> inst.group(
                Codec.FLOAT.fieldOf("fire_penalty").forGetter(b -> b.firePenalty),
                Codec.FLOAT.fieldOf("reduction").forGetter(b -> b.reduction)
        ).apply(inst, HydraData::new));
    }
}
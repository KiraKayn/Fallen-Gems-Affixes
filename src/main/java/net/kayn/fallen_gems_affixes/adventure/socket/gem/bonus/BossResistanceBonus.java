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
import net.kayn.fallen_gems_affixes.Fallen;
import net.kayn.fallen_gems_affixes.util.BossUtil;
import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.common.util.AttributeTooltipContext;
import org.jetbrains.annotations.NotNull;

import java.util.Map;

public class BossResistanceBonus extends GemBonus implements IDamageOrResistanceBonus {

    public static final Codec<BossResistanceBonus> CODEC = RecordCodecBuilder.create(inst ->
            inst.group(
                    gemClass(),
                    ResourceLocation.CODEC.fieldOf("entity_tag").forGetter(b -> b.entityTag.location()),
                    Purity.mapCodec(Codec.FLOAT).fieldOf("values").forGetter(b -> b.values)
                    ).apply(inst, (gemClass, tagId, values) ->
                    new BossResistanceBonus(gemClass, TagKey.create(BuiltInRegistries.ENTITY_TYPE.key(), tagId), values)));

    public final TagKey<EntityType<?>> entityTag;
    public final Map<Purity, Float> values;

    public BossResistanceBonus(GemClass gemClass, TagKey<EntityType<?>> tag, Map<Purity, Float> values) {
        super(gemClass);
        this.entityTag = tag;
        this.values = values;
    }

    @Override
    public Component getSocketBonusTooltip(GemView gem, AttributeTooltipContext context) {
        double percent = values.get(gem.purity()) * 100;

        DecimalFormat df = new DecimalFormat("#.##");
        return Component.translatable("bonus.fallen_gems_affixes.boss_resistance.desc", df.format(percent)).withStyle(ChatFormatting.YELLOW);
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

    public @NotNull BonusName getBonusName() {
        return BonusName.BOSS;
    }

    @Override
    public float onHurt(GemInstance inst, DamageSource src, LivingEntity user, float amount) {
        return IDamageOrResistanceBonus.super.onHurt(inst, src, user, amount);
    }

    @Override
    public float getValue(BonusType type, Purity purity, float level) {
        return this.values.get(purity);
    }

    @Override
    public boolean checkCondition(LivingEntity attacker, LivingEntity target, DamageSource damageSource, BonusType damage) {
        return BossUtil.isBoss(attacker, Fallen.Tags.BOSS_TAG);
    }
}
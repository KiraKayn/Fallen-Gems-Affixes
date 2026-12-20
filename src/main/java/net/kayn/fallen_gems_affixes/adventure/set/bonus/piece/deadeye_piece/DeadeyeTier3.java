package net.kayn.fallen_gems_affixes.adventure.set.bonus.piece.deadeye_piece;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.kayn.fallen_gems_affixes.FallenGemsAffixes;
import net.kayn.fallen_gems_affixes.adventure.set.bonus.ResourceInstance;
import net.kayn.fallen_gems_affixes.adventure.set.bonus.SetBonusHelper;
import net.kayn.fallen_gems_affixes.adventure.set.bonus.piece.BonusPiece;
import net.kayn.fallen_gems_affixes.util.MiscUtil;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.rtxyd.fallen.lib.runtime.forgemod.addon.Cooldowns;
import net.rtxyd.fallen.lib.util.ins_attr.InsAttributeModifier;

public class DeadeyeTier3 extends BonusPiece{
    private final int maxResourceBonus;
    private final int apothReductionFraction;
    private final int cooldownReductionTicks;
    private final float markDamageBonus;
    public static final ResourceLocation COOLDOWN_REDUCE = FallenGemsAffixes.id("deadeye_cooldown_tier3");


    public static Codec<DeadeyeTier3> CODEC = RecordCodecBuilder.create(inst -> inst.group(
            Codec.INT.fieldOf("max_focus_bonus").forGetter(a -> a.maxResourceBonus),
            Codec.INT.fieldOf("apoth_reduction_fraction").forGetter(a -> a.apothReductionFraction),
            Codec.INT.fieldOf("common_reduction_ticks").forGetter(a -> a.cooldownReductionTicks),
            Codec.FLOAT.fieldOf("mark_damage_bonus").forGetter(a -> a.markDamageBonus)
    ).apply(inst, DeadeyeTier3::new));



    protected DeadeyeTier3(int maxResourceBonus, int apothReductionFraction, int cooldownReductionTicks, float markDamageBonus) {
        super();
        this.maxResourceBonus = maxResourceBonus;
        this.apothReductionFraction = apothReductionFraction;
        this.cooldownReductionTicks = cooldownReductionTicks;
        this.markDamageBonus = markDamageBonus;
    }

    @Override
    public Codec<? extends BonusPiece> getCodec() {
        return CODEC;
    }

    @Override
    public void apply(ResourceInstance resInst) {
        resInst.addExtraMax(maxResourceBonus);
        Cooldowns.IDMatcher matcher = new Cooldowns.IDMatcher(COOLDOWN_REDUCE,
                new Cooldowns.MatchRule(Cooldowns.MatchPart.PATH, Cooldowns.MatchType.STARTS_WITH, "fga_set"));
        resInst.addConsumeValueCallback((r, consume, from) -> {
            Cooldowns.commitPostModifierMatches(matcher,
                    resInst.getOwner(), new InsAttributeModifier(InsAttributeModifier.Type.ADD_FINAL, COOLDOWN_REDUCE.toString(), -cooldownReductionTicks));
            return consume;
        });
        resInst.addOnHitCallback((r, source, target, damage, flag) -> {
            if (source.getDirectEntity() instanceof AbstractArrow) {
                if (SetBonusHelper.isMarkedBy(r.getOwner(), target)) {
                    damage *= 1.0f + markDamageBonus;
                }
            }
            return damage;
        });
    }

    @Override
    public Component getBonusDescription() {
        Component maxVal = Component.literal(String.valueOf(maxResourceBonus)).withStyle(ChatFormatting.DARK_RED);
        Component cdVal  = Component.literal(MiscUtil.fmt(cooldownReductionTicks / 20f) + "s").withStyle(ChatFormatting.DARK_RED);
        // + max resource, consuming resource reduces cooldowns
        MutableComponent desc = Component.translatable("set_bonus.fallen_gems_affixes.deadeye.4", maxVal, cdVal);

        if (MiscUtil.isShiftDown()) {
            Component markVal = Component.literal(MiscUtil.fmt(markDamageBonus * 100f) + "%").withStyle(ChatFormatting.DARK_RED);
            // [] enemies [] from your []
            desc.append(Component.translatable("set_bonus.fallen_gems_affixes.deadeye.4.shift", markVal)
                    .withStyle(ChatFormatting.GRAY));
        }

        return desc;
    }
}

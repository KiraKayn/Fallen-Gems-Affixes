package net.kayn.fallen_gems_affixes.adventure.set.bonus.piece.deadeye_piece;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.kayn.fallen_gems_affixes.Fallen;
import net.kayn.fallen_gems_affixes.adventure.set.bonus.BonusResource;
import net.kayn.fallen_gems_affixes.adventure.set.bonus.ResourceInstance;
import net.kayn.fallen_gems_affixes.adventure.set.bonus.piece.BonusPiece;
import net.kayn.fallen_gems_affixes.util.MiscUtil;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;

public class DeadeyeTier2 extends BonusPiece {
    private final float noConsumeChance;
    private final int executeBonusFocus;

    public static Codec<DeadeyeTier2> CODEC = RecordCodecBuilder.create(inst -> inst.group(
            Codec.FLOAT.fieldOf("noconsume_chance").forGetter(a -> a.noConsumeChance),
            Codec.INT.fieldOf("execute_bonus_focus").forGetter(a -> a.executeBonusFocus)
    ).apply(inst, DeadeyeTier2::new));

    protected DeadeyeTier2(float noConsumeChance, int executeBonusFocus) {
        super();
        this.noConsumeChance = noConsumeChance;
        this.executeBonusFocus = executeBonusFocus;
    }

    @Override
    public Codec<? extends BonusPiece> getCodec() {
        return CODEC;
    }

    @Override
    public void apply(ResourceInstance resInst) {
        resInst.addConsumeValueCallback((r, v, from) -> {
            if (from == BonusResource.From.NONE) return v;
            if (r.isMax() && r.getOwner().getRandom().nextFloat() < noConsumeChance) {
                return 0f;
            }
            return v;
        });
        resInst.addKillCallback((r, entity, source, flag) -> {
            if (source.is(Fallen.Tags.EXECUTE_DAMAGE)) {
                r.recover(executeBonusFocus, BonusResource.From.PLAY);
            }
        });
    }

    @Override
    public Component getBonusDescription() {
        Component chanceVal = Component.literal(MiscUtil.fmt(noConsumeChance * 100f) + "%").withStyle(ChatFormatting.DARK_RED);
        Component focusVal  = Component.literal(String.valueOf(executeBonusFocus)).withStyle(ChatFormatting.DARK_RED);
        return Component.translatable("set_bonus.fallen_gems_affixes.deadeye.3", chanceVal, focusVal);
    }
}

package net.kayn.fallen_gems_affixes.adventure.set.bonus.piece.colossus_piece;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.kayn.fallen_gems_affixes.FallenGemsAffixes;
import net.kayn.fallen_gems_affixes.adventure.set.bonus.ResourceInstance;
import net.kayn.fallen_gems_affixes.adventure.set.bonus.piece.BonusPiece;
import net.kayn.fallen_gems_affixes.util.MiscUtil;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.rtxyd.fallen.lib.util.MutableBoolean;

public class ColossusTier1 extends BonusPiece {
    private final float adaptiveVitalityFraction;
    private static final ResourceLocation ADAPTIVE_HEALTH_ID = FallenGemsAffixes.id("colossus_tier1_adaptive");
    public static Codec<ColossusTier1> CODEC = RecordCodecBuilder.create(inst -> inst.group(
            Codec.FLOAT.fieldOf("adaptive_vitality_fraction").forGetter(a -> a.adaptiveVitalityFraction)
    ).apply(inst, ColossusTier1::new));

    protected ColossusTier1(float adaptiveVitalityFraction) {
        super();
        this.adaptiveVitalityFraction = adaptiveVitalityFraction;
    }

    @Override
    public Codec<? extends BonusPiece> getCodec() {
        return CODEC;
    }

    @Override
    public void apply(ResourceInstance resInst) {
        MutableBoolean noRecurse = new MutableBoolean(false);
        resInst.addOnHitCallback((r, ds, target, damage, cancelFlag) -> {
            if (noRecurse.get()) return damage;
            noRecurse.set(true);
            try {
                r.attack(target, damage);
            } finally {
                noRecurse.set(false);
            }
            return damage;
        });
        resInst.addResourceTickCallback(inst -> {
            LivingEntity entity = inst.getOwner();
            if (entity.tickCount % 20 != 0) return;
            AttributeInstance maxHP = entity.getAttribute(Attributes.MAX_HEALTH);
            if (maxHP == null) return;

            maxHP.removeModifier(ADAPTIVE_HEALTH_ID);

            int orbs = (int) inst.current();
            if (orbs == 0) return;

            float baseMax = (float) entity.getAttributeValue(Attributes.MAX_HEALTH);
            float currentHP = entity.getHealth();
            float missingHP = Math.max(0, baseMax - currentHP);

            float bonus = adaptiveVitalityFraction * orbs * missingHP;
            if (bonus > 0.1f) {
                maxHP.addTransientModifier(new AttributeModifier(ADAPTIVE_HEALTH_ID,
                        bonus, AttributeModifier.Operation.ADD_VALUE));
            }
        });

        resInst.addResetCallback(inst -> {
            AttributeInstance maxHP = inst.getOwner().getAttribute(Attributes.MAX_HEALTH);
            if (maxHP != null) maxHP.removeModifier(ADAPTIVE_HEALTH_ID);
        });
    }

    @Override
    public Component getBonusDescription() {
        Component val = Component.literal(MiscUtil.fmt(adaptiveVitalityFraction * 100f) + "%")
                .withStyle(ChatFormatting.DARK_RED);
        return Component.translatable("set_bonus.fallen_gems_affixes.colossus.2", val);
    }
}

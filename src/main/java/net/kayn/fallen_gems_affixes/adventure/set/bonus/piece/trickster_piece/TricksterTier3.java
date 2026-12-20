package net.kayn.fallen_gems_affixes.adventure.set.bonus.piece.trickster_piece;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.shadowsoffire.apothic_attributes.api.ALObjects;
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
import net.rtxyd.fallen.lib.runtime.forgemod.addon.Cooldowns;
import net.rtxyd.fallen.lib.util.ins_attr.InsAttributeModifier;

public class TricksterTier3 extends BonusPiece {
    public static final ResourceLocation COOLDOWN_MODIFIER_ID =  FallenGemsAffixes.id("trickster_tier3_cooldown");
    private final int fallenCooldownReduction;
    private final float apothCooldownReduction;
    public static Codec<TricksterTier3> CODEC = RecordCodecBuilder.create(inst -> inst.group(
            Codec.FLOAT.fieldOf("apoth_cooldown_reduction").forGetter(a -> a.apothCooldownReduction),
            Codec.INT.fieldOf("fallen_cooldown_reduction").forGetter(a -> a.fallenCooldownReduction)
    ).apply(inst, TricksterTier3::new));


    protected TricksterTier3(float apothCooldownReduction, int fallenCooldownReduction) {
        super();
        this.fallenCooldownReduction = fallenCooldownReduction;
        this.apothCooldownReduction = apothCooldownReduction;
    }

    public void apply(ResourceInstance resins) {
        LivingEntity owner = resins.getOwner();
        AttributeInstance cooldownReduction = resins.getOwner().getAttribute(ALObjects.Attributes.COOLDOWN_REDUCTION);
        if (cooldownReduction != null) {
            cooldownReduction.removeModifier(COOLDOWN_MODIFIER_ID);
            cooldownReduction.addTransientModifier(new AttributeModifier(COOLDOWN_MODIFIER_ID,
                    0.5, AttributeModifier.Operation.ADD_VALUE));
        }

        Cooldowns.commitPostModifierMatches(new Cooldowns.IDMatcher(COOLDOWN_MODIFIER_ID, new Cooldowns.MatchRule(Cooldowns.MatchPart.PATH, Cooldowns.MatchType.STARTS_WITH, "fallen")),
                owner, new InsAttributeModifier(InsAttributeModifier.Type.ADD_FINAL, COOLDOWN_MODIFIER_ID.toString(), -fallenCooldownReduction));

        resins.addResetCallback(r -> {
            AttributeInstance cooldownReduction1 = r.getOwner().getAttribute(ALObjects.Attributes.COOLDOWN_REDUCTION);
            if (cooldownReduction1 != null) {
                cooldownReduction1.removeModifier(COOLDOWN_MODIFIER_ID);
            }
        });
    }

    @Override
    public Component getBonusDescription() {
        Component val = Component.literal(MiscUtil.fmt(fallenCooldownReduction / 20f) + "s")
                .withStyle(ChatFormatting.DARK_RED);
        return Component.translatable("set_bonus.fallen_gems_affixes.trickster.4", val);
    }

    @Override
    public Codec<? extends BonusPiece> getCodec() {
        return CODEC;
    }
}

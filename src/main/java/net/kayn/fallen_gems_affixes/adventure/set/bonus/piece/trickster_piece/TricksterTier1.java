package net.kayn.fallen_gems_affixes.adventure.set.bonus.piece.trickster_piece;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.kayn.fallen_gems_affixes.FallenGemsAffixes;
import net.kayn.fallen_gems_affixes.adventure.set.bonus.ResourceInstance;
import net.kayn.fallen_gems_affixes.adventure.set.bonus.piece.BonusPiece;
import net.kayn.fallen_gems_affixes.util.MiscUtil;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

public class TricksterTier1 extends BonusPiece {
    // "two_piece_clone_health_fraction"
    public final float healthFraction;
    public static final ResourceLocation MODIFIER = FallenGemsAffixes.id("trickster_tier1");
    public static Codec<TricksterTier1> CODEC = RecordCodecBuilder.create(inst -> inst.group(
            Codec.FLOAT.fieldOf("health_fraction").forGetter(a -> a.healthFraction)
    ).apply(inst, TricksterTier1::new));

    protected TricksterTier1(float healthFraction) {
        super();
        this.healthFraction = healthFraction;
    }

    @Override
    public void apply(ResourceInstance resInst) {
        resInst.addRecoverEntityCallback(entity -> {
            entity.setDieOnHit(false);
            float healthFraction = 0.25f;
            float cloneHealth = (float) (resInst.getOwner().getAttributeValue(Attributes.MAX_HEALTH) * healthFraction);
            AttributeInstance healthInstance = entity.getAttribute(Attributes.MAX_HEALTH);
            healthInstance.removeModifier(MODIFIER);
            healthInstance.addTransientModifier(
                    new AttributeModifier(MODIFIER, cloneHealth, AttributeModifier.Operation.ADD_VALUE));
            entity.setHealth((float) (cloneHealth + healthInstance.getBaseValue()));
        });
    }

    @Override
    public Component getBonusDescription() {
        Component val = Component.literal(MiscUtil.fmt(healthFraction * 100f) + "%")
                .withStyle(ChatFormatting.DARK_RED);
        return Component.translatable("set_bonus.fallen_gems_affixes.trickster.2", val);
    }

    @Override
    public Codec<? extends BonusPiece> getCodec() {
        return CODEC;
    }
}

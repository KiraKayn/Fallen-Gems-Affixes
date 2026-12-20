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
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

public class TricksterTier2 extends BonusPiece {

    public static final ResourceLocation SPEED_MODIFIER_ID = FallenGemsAffixes.id("trickster_tier2_speed");
    public static final ResourceLocation DODGE_MODIFIER_ID =  FallenGemsAffixes.id("trickster_tier2_dodge");
    public final float speedPerResource;
    public final float dodgePerResource;
    public static Codec<TricksterTier2> CODEC = RecordCodecBuilder.create(inst -> inst.group(
            Codec.FLOAT.fieldOf("speed_per_resource").forGetter(a -> a.speedPerResource),
            Codec.FLOAT.fieldOf("dodge_per_resource").forGetter(a -> a.dodgePerResource)
    ).apply(inst, TricksterTier2::new));

    protected TricksterTier2(float speedPerResource, float dodgePerResource) {
        super();
        this.speedPerResource = speedPerResource;
        this.dodgePerResource = dodgePerResource;
    }

    @Override
    public void apply(ResourceInstance resInst) {
        resInst.addResourceTickCallback(r -> {
            if (!r.isStateChanged()) return;
            AttributeInstance speedAttr = r.getOwner().getAttribute(Attributes.MOVEMENT_SPEED);

            if (speedAttr != null) {
                double speedBonus = r.current() * speedPerResource;
                speedAttr.removeModifier(SPEED_MODIFIER_ID);
                speedAttr.addTransientModifier(new AttributeModifier(SPEED_MODIFIER_ID,
                        speedBonus, AttributeModifier.Operation.ADD_MULTIPLIED_BASE));
            }

            AttributeInstance dodgeAttr = r.getOwner().getAttribute(ALObjects.Attributes.DODGE_CHANCE);
            if (dodgeAttr != null) {
                double dodgeBonus = r.current() * dodgePerResource;
                dodgeAttr.removeModifier(DODGE_MODIFIER_ID);
                dodgeAttr.addTransientModifier(new AttributeModifier(DODGE_MODIFIER_ID,
                        dodgeBonus, AttributeModifier.Operation.ADD_VALUE));
            }
        });
        resInst.addResetCallback(inst -> {
            AttributeInstance speedAttr2 = inst.getOwner().getAttribute(Attributes.MOVEMENT_SPEED);
            if (speedAttr2 != null) {
                speedAttr2.removeModifier(SPEED_MODIFIER_ID);
            }

            AttributeInstance dodgeAttr2 = inst.getOwner().getAttribute(ALObjects.Attributes.DODGE_CHANCE);
            if (dodgeAttr2 != null) {
                dodgeAttr2.removeModifier(DODGE_MODIFIER_ID);
            }
        });
    }

    @Override
    public Component getBonusDescription() {
        Component speedVal = Component.literal(MiscUtil.fmt(speedPerResource * 100f) + "%").withStyle(ChatFormatting.DARK_RED);
        Component dodgeVal = Component.literal(MiscUtil.fmt(dodgePerResource * 100f) + "%").withStyle(ChatFormatting.DARK_RED);
        return Component.translatable("set_bonus.fallen_gems_affixes.trickster.3", speedVal, dodgeVal);
    }

    @Override
    public Codec<? extends BonusPiece> getCodec() {
        return CODEC;
    }
}

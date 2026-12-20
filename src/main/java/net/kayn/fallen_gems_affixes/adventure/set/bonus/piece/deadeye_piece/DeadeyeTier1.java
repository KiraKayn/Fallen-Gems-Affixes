package net.kayn.fallen_gems_affixes.adventure.set.bonus.piece.deadeye_piece;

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

public class DeadeyeTier1 extends BonusPiece {
    private final float arrowDamagePerResource;
    private final float arrowVelocityPerResource;

    private static final ResourceLocation ARROW_DAMAGE_MODIFIER_ID = FallenGemsAffixes.id("deadeye_arrow_tier1_damage");
    private static final ResourceLocation ARROW_VELOCITY_MODIFIER_ID = FallenGemsAffixes.id("deadeye_arrow_tier1_velocity");

    public static Codec<DeadeyeTier1> CODEC = RecordCodecBuilder.create(inst -> inst.group(
            Codec.FLOAT.fieldOf("arrow_damage_per_resource").forGetter(a -> a.arrowDamagePerResource),
            Codec.FLOAT.fieldOf("arrow_velocity_per_resource").forGetter(a -> a.arrowVelocityPerResource)
    ).apply(inst, DeadeyeTier1::new));

    protected DeadeyeTier1(float arrowDamagePerResource, float arrowVelocityPerResource) {
        super();
        this.arrowDamagePerResource = arrowDamagePerResource;
        this.arrowVelocityPerResource = arrowVelocityPerResource;
    }

    @Override
    public Codec<? extends BonusPiece> getCodec() {
        return CODEC;
    }

    @Override
    public void apply(ResourceInstance resInst) {
        resInst.addResourceTickCallback(this::updateEffects);
    }

    private void updateEffects(ResourceInstance instance) {
        if (!instance.isStateChanged()) return;
        LivingEntity entity = instance.getOwner();
        AttributeInstance dmgAttr = entity.getAttribute(ALObjects.Attributes.ARROW_DAMAGE);
        if (dmgAttr != null) dmgAttr.removeModifier(ARROW_DAMAGE_MODIFIER_ID);
        AttributeInstance velAttr = entity.getAttribute(ALObjects.Attributes.ARROW_VELOCITY);
        if (velAttr != null) velAttr.removeModifier(ARROW_VELOCITY_MODIFIER_ID);

        if (instance.current() <= 0) return;

        float dmgBonus = instance.current() * arrowDamagePerResource;
        if (dmgAttr != null && dmgBonus > 0) {
            dmgAttr.addTransientModifier(new AttributeModifier(ARROW_DAMAGE_MODIFIER_ID,
                    dmgBonus, AttributeModifier.Operation.ADD_MULTIPLIED_BASE));
        }

        double velBonus = instance.current() * arrowVelocityPerResource;
        if (velAttr != null && velBonus > 0) {
            velAttr.addTransientModifier(new AttributeModifier(ARROW_VELOCITY_MODIFIER_ID,
                    velBonus, AttributeModifier.Operation.ADD_MULTIPLIED_BASE));
        }
    }

    @Override
    public Component getBonusDescription() {
        Component dmgVal = Component.literal(MiscUtil.fmt(arrowDamagePerResource * 100f) + "%").withStyle(ChatFormatting.DARK_RED);
        Component velVal = Component.literal(MiscUtil.fmt(arrowVelocityPerResource * 100f) + "%").withStyle(ChatFormatting.DARK_RED);
        return Component.translatable("set_bonus.fallen_gems_affixes.deadeye.2", dmgVal, velVal);
    }
}

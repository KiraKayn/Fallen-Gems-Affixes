package net.kayn.fallen_gems_affixes.augment;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.shadowsoffire.apothic_attributes.api.ALObjects;
import net.kayn.fallen_gems_affixes.Fallen;
import net.kayn.fallen_gems_affixes.FallenGemsAffixes;
import net.kayn.fallen_gems_affixes.attachment.augment.AugmentInstance;
import net.kayn.fallen_gems_affixes.attachment.augment.AugmentMeta;
import net.kayn.fallen_gems_affixes.client.tooltip.AugmentTooltipContext;
import net.kayn.fallen_gems_affixes.item.AugmentItem;
import net.kayn.fallen_gems_affixes.types.augment.IAugment;
import net.kayn.fallen_gems_affixes.types.augment.IAugmentCompData;
import net.kayn.fallen_gems_affixes.types.augment.IAugmentInnerData;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.neoforged.neoforge.event.ItemAttributeModifierEvent;
import net.rtxyd.fallen.lib.runtime.forgemod.addon.apotheosis.WrappedCritContext;
import net.rtxyd.fallen.lib.runtime.forgemod.network.BoundHolder;
import org.jetbrains.annotations.NotNull;

import java.util.List;

/**
 * Augment of Duality.
 *
 * <p>Passive (via {@link net.kayn.fallen_gems_affixes.augment.other.DualityCritModifierHandler} and
 * {@link net.neoforged.neoforge.event.ItemAttributeModifierEvent}):
 * <ul>
 *   <li>Multiplies the wearer's CRIT_CHANCE by {@code critChanceMultiplier}.</li>
 *   <li>Reduces the wearer's CRIT_DAMAGE by {@code critDamageReduction} (fraction).</li>
 * </ul>
 *
 * <p>On critical hit (intercepted via
 * {@link net.kayn.fallen_gems_affixes.mixin.CritMixin}):
 * <ul>
 *   <li>{@code physicalRatio} of the total hit damage remains as physical damage.</li>
 *   <li>{@code magicRatio} of the total hit damage is dealt as a separate magic hit.</li>
 *   <li>{@code magicRatio + physicalRatio} must equal {@code 1.0}; otherwise the augment
 *       is skipped during JSON loading and an error is logged.</li>
 */
public class DualityAugment implements IAugment {

    private static final ResourceLocation DUALITY_ID = FallenGemsAffixes.id("duality");
    private static final Codec<AugmentMeta> META_CODEC = AugmentMeta.codecCreate(DualityData.CODEC);

    @Override public ResourceLocation getId()   { return DUALITY_ID; }
    @Override public boolean isUnique()          { return true; }

    @Override
    public Codec<AugmentMeta> getMetaDataCodec() {
        return META_CODEC;
    }

    @Override
    public Codec<? extends IAugmentInnerData> getDataLoadCodec() {
        return DualityData.CODEC;
    }

    @Override
    public IAugmentInnerData fallbackInnerData() {
        return new DualityData(2.0f, -0.5f, 0.5f, 0.5f);
    }

    @Override
    public String toString() {
        return IAugment.string(this);
    }

    @Override
    public MutableComponent organizeTooltipText(AugmentTooltipContext ctx) {
        DualityData data = (DualityData) ctx.instance().meta().get().getInnerData();
        return Component.translatable(
                "fallen_gems_affixes.augment.duality.socket_desc",
                String.format("%.0f%%", data.critChanceMultiplier * 100f),
                String.format("%.0f%%", data.critDamageReduction * 100f),
                String.format("%.0f%%", data.physicalRatio * 100f),
                String.format("%.0f%%", data.magicRatio * 100f)).withStyle(ChatFormatting.YELLOW);
    }

    @Override
    public void appendItemTooltip(ItemStack stack,
                                  Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("fallen_gems_affixes.augment.duality.type")
                .withStyle(ChatFormatting.GOLD));

        BoundHolder<AugmentMeta> meta = AugmentItem.getMetaHolder(stack);
        DualityData data;
        if (meta.isValid()) {
            data = (DualityData) meta.get().getInnerData();
        } else {
            data = (DualityData) fallbackInnerData();
        }
        float critChanceMult  =  data.critChanceMultiplier;
        float critDmgReduce   =  data.critDamageReduction;
        float physRatio       =  data.physicalRatio;
        float magicRatio      =  data.magicRatio;

        tooltip.add(Component.literal("• ")
                .withStyle(ChatFormatting.YELLOW)
                .append(Component.translatable(
                                "fallen_gems_affixes.augment.duality.desc.crit_chance",
                                String.format("%.1f", critChanceMult))
                        .withStyle(ChatFormatting.YELLOW)));
        tooltip.add(Component.literal("• ")
                .withStyle(ChatFormatting.RED)
                .append(Component.translatable(
                                "fallen_gems_affixes.augment.duality.desc.crit_damage",
                                String.format("%.0f%%", critDmgReduce * 100f))
                        .withStyle(ChatFormatting.RED)));
        tooltip.add(Component.literal("• ")
                .withStyle(ChatFormatting.YELLOW)
                .append(Component.translatable(
                                "fallen_gems_affixes.augment.duality.desc.split",
                                String.format("%.0f%%", physRatio * 100f),
                                String.format("%.0f%%", magicRatio * 100f))
                        .withStyle(ChatFormatting.YELLOW)));
    }

    @Override
    public IAugmentCompData defaultCompData() {
        return IAugmentCompData.EMPTY;
    }

    @Override
    public float onCritFinish(LivingEntity attacker, LivingEntity target, IAugmentInnerData innerData, AugmentInstance inst, float originalDamage, WrappedCritContext context) {
        DualityData data = (DualityData) innerData;
        DamageSource damageSource = new DamageSource(
                target.level().registryAccess()
                        .registryOrThrow(net.minecraft.core.registries.Registries.DAMAGE_TYPE)
                        .getHolderOrThrow(DamageTypes.MAGIC),
                attacker
        );
        context.disableCritFor(damageSource);
        int time = target.invulnerableTime;
        target.invulnerableTime = 0;
        target.hurt(damageSource, originalDamage * data.magicRatio);
        target.invulnerableTime = time;
        return originalDamage * data.physicalRatio;
    }

    private static final ResourceLocation DUALITY_CRIT_BONUS_ID = ResourceLocation.fromNamespaceAndPath(FallenGemsAffixes.MOD_ID, "duality_crit_bonus");
    private static final ResourceLocation DUALITY_CRIT_REDUCTION_ID = ResourceLocation.fromNamespaceAndPath(FallenGemsAffixes.MOD_ID, "duality_crit_reduction");

    @Override
    public void onItemAttributeModifier(ItemStack stack, ItemAttributeModifierEvent e, IAugmentInnerData innerData, AugmentInstance instance) {
        DualityData data = (DualityData) innerData;
        e.addModifier(ALObjects.Attributes.CRIT_DAMAGE, new AttributeModifier(DUALITY_CRIT_REDUCTION_ID, data.critDamageReduction, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.HAND);
        e.addModifier(ALObjects.Attributes.CRIT_CHANCE, new AttributeModifier(DUALITY_CRIT_BONUS_ID, data.critChanceMultiplier, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL), EquipmentSlotGroup.HAND);
    }

    public record DualityData(float critChanceMultiplier, float critDamageReduction, float physicalRatio, float magicRatio) implements IAugmentInnerData {
        public static final Codec<DualityData> CODEC = RecordCodecBuilder.create(inst ->
                inst.group(
                        Codec.FLOAT.fieldOf("crit_chance_multiplier").forGetter(d -> d.critChanceMultiplier),
                        Codec.FLOAT.fieldOf("crit_damage_reduction").forGetter(d -> d.critDamageReduction),
                        Codec.FLOAT.fieldOf("physical_ratio").forGetter(d -> d.physicalRatio),
                        Codec.FLOAT.fieldOf("magic_ratio").forGetter(d -> d.magicRatio)
                ).apply(inst, DualityData::new)
        );

        @Override
        public @NotNull IAugment getType() {
            return Fallen.Augments.DUALITY;
        }

        @Override
        public Codec<DualityData> getCodec() {
            return CODEC;
        }
    }
}
package net.kayn.fallen_gems_affixes.augment;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.kayn.fallen_gems_affixes.Fallen;
import net.kayn.fallen_gems_affixes.FallenGemsAffixes;
import net.kayn.fallen_gems_affixes.attachment.augment.AugmentInstance;
import net.kayn.fallen_gems_affixes.attachment.augment.AugmentMeta;
import net.kayn.fallen_gems_affixes.client.tooltip.AugmentTooltipContext;
import net.kayn.fallen_gems_affixes.item.AugmentItem;
import net.kayn.fallen_gems_affixes.types.augment.IAugment;
import net.kayn.fallen_gems_affixes.types.augment.IAugmentInnerData;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.rtxyd.fallen.lib.runtime.forgemod.network.BoundHolder;
import net.rtxyd.fallen.lib.util.ins_attr.InsAttributeModifier;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public class GemPowerAugment implements IAugment {
    private static final ResourceLocation GEM_POWER_ID = FallenGemsAffixes.id("gem_power");
    private static final Codec<AugmentMeta> META_CODEC = AugmentMeta.codecCreate(GemPowerData.CODEC);
    @Override
    public ResourceLocation getId() {
        return GEM_POWER_ID;
    }

    @Override
    public String toString() {
        return IAugment.string(this);
    }

    @Override
    public Codec<AugmentMeta> getMetaDataCodec() {
        return META_CODEC;
    }

    @Override
    public Codec<? extends IAugmentInnerData> getDataLoadCodec() {
        return GemPowerData.CODEC;
    }

    @Override
    public IAugmentInnerData fallbackInnerData() {
        return new GemPowerData(1.0f);
    }

    @Override
    public boolean isUnique() {
        return true;
    }

    @Override
    public MutableComponent organizeTooltipText(AugmentTooltipContext ctx) {
        GemPowerData data = (GemPowerData) ctx.getInnerData();
        return Component.translatable(Fallen.Augments.GEM_POWER.getDescString(), data.power + 1).withStyle(ChatFormatting.YELLOW);
    }

    @Override
    public void appendItemTooltip(ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("fallen_gems_affixes.augment.gem_power.type")
                .withStyle(ChatFormatting.GOLD));

        BoundHolder<AugmentMeta> meta = AugmentItem.getMetaHolder(stack);
        if (!meta.isValid()) {
            return;
        }

        float power = ((GemPowerData) fallbackInnerData()).power;

        tooltip.add(Component.literal("• ")
                .withStyle(ChatFormatting.YELLOW)
                .append(Component.translatable("fallen_gems_affixes.augment.gem_power.desc", power + 1)
                        .withStyle(ChatFormatting.YELLOW)));
    }

    @Override
    public InsAttributeModifier onGemPowerModifier(ItemStack stack, Object unknownData, IAugmentInnerData innerData, AugmentInstance inst) {
        if (innerData instanceof GemPowerData(float power)) {
            return new InsAttributeModifier(InsAttributeModifier.Type.ADD_MULTIPLIED_BASE, getId().toString(), power);
        }
        return InsAttributeModifier.EMPTY;
    }

    public record GemPowerData(float power) implements IAugmentInnerData {
        public static final Codec<GemPowerData> CODEC = RecordCodecBuilder.create(inst ->
                inst.group(
                        Codec.FLOAT.fieldOf("power").forGetter(d -> d.power)
                ).apply(inst, GemPowerData::new)
        );

        @Override
        public @NotNull IAugment getType() {
            return Fallen.Augments.GEM_POWER;
        }

        @Override
        public Codec<GemPowerData> getCodec() {
            return CODEC;
        }
    }
}
package net.kayn.fallen_gems_affixes.augment;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.kayn.fallen_gems_affixes.Fallen;
import net.kayn.fallen_gems_affixes.FallenGemsAffixes;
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
import org.jetbrains.annotations.NotNull;

import java.util.List;

public class SupremacyAugment implements IAugment {
    private static final ResourceLocation SUPREMACY_ID = FallenGemsAffixes.id("supremacy");
    private static final Codec<AugmentMeta> META_CODEC = AugmentMeta.codecCreate(SupremacyData.CODEC);

    @Override
    public ResourceLocation getId() {
        return SUPREMACY_ID;
    }

    @Override
    public Codec<AugmentMeta> getMetaDataCodec() {
        return META_CODEC;
    }

    @Override
    public Codec<? extends IAugmentInnerData> getDataLoadCodec() {
        return SupremacyData.CODEC;
    }

    @Override
    public IAugmentInnerData fallbackInnerData() {
        return new SupremacyData(1.5f);
    }

    @Override
    public boolean isUnique() {
        return true;
    }

    @Override
    public MutableComponent organizeTooltipText(AugmentTooltipContext ctx) {
        SupremacyData data = (SupremacyData) ctx.getInnerData();
        return Component.translatable(
                "fallen_gems_affixes.augment.supremacy.desc",
                data.power).withStyle(ChatFormatting.YELLOW);
    }

    @Override
    public void appendItemTooltip(ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        BoundHolder<AugmentMeta> data = AugmentItem.getMetaHolder(stack);

        tooltip.add(Component.translatable("fallen_gems_affixes.augment.supremacy.type")
                .withStyle(ChatFormatting.GOLD));
        tooltip.add(Component.literal("• ")
                .withStyle(ChatFormatting.YELLOW)
                .append(Component.translatable("fallen_gems_affixes.augment.supremacy.desc", ((SupremacyData)data.get().getInnerData()).power)
                        .withStyle(ChatFormatting.YELLOW)));
    }

    public record SupremacyData(float power) implements IAugmentInnerData {
        public static final Codec<SupremacyData> CODEC = RecordCodecBuilder.create(inst ->
                inst.group(
                        Codec.FLOAT.fieldOf("power").forGetter(d -> d.power)
                ).apply(inst, SupremacyData::new)
        );

        public static final String MODIFIER_NAME = "fallen_gems_affixes:supremacy_affix_power";

        @Override
        public @NotNull IAugment getType() {
            return Fallen.Augments.SUPREMACY;
        }

        @Override
        public Codec<SupremacyData> getCodec() {
            return CODEC;
        }
    }
}
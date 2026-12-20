package net.kayn.fallen_gems_affixes.augment;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.shadowsoffire.apotheosis.affix.AffixHelper;
import dev.shadowsoffire.apotheosis.socket.SocketHelper;
import io.netty.buffer.ByteBuf;
import net.kayn.fallen_gems_affixes.Fallen;
import net.kayn.fallen_gems_affixes.FallenGemsAffixes;
import net.kayn.fallen_gems_affixes.attachment.augment.AugmentMeta;
import net.kayn.fallen_gems_affixes.client.tooltip.AugmentTooltipContext;
import net.kayn.fallen_gems_affixes.item.AugmentItem;
import net.kayn.fallen_gems_affixes.types.augment.IAugment;
import net.kayn.fallen_gems_affixes.types.augment.IAugmentCompData;
import net.kayn.fallen_gems_affixes.types.augment.IAugmentInnerData;
import net.kayn.fallen_gems_affixes.util.MiscUtil;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.rtxyd.fallen.lib.runtime.forgemod.network.BoundHolder;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public class ConvergenceAugment implements IAugment {

    private static final ResourceLocation CONVERGENCE_ID = FallenGemsAffixes.id("convergence");
    private static final Codec<AugmentMeta> META_CODEC = AugmentMeta.codecCreate(ConvergenceData.CODEC);

    @Override
    public ResourceLocation getId() {
        return CONVERGENCE_ID;
    }
    @Override
    public boolean isUnique() {
        return true;
    }

    @Override
    public Codec<AugmentMeta> getMetaDataCodec() {
        return META_CODEC;
    }

    @Override
    public Codec<? extends IAugmentInnerData> getDataLoadCodec() {
        return ConvergenceData.CODEC;
    }

    @Override
    public IAugmentInnerData fallbackInnerData() {
        return new ConvergenceData(0.1f, 0.1f);
    }

    @Override
    public Codec<? extends IAugmentCompData> getCompCodec() {
        return IAugment.super.getCompCodec();
    }

    @Override
    public StreamCodec<ByteBuf, ? extends IAugmentCompData> getCompStreamCodec() {
        return IAugment.super.getCompStreamCodec();
    }

    @Override
    public String toString() {
        return IAugment.string(this);
    }

    @Override
    public MutableComponent organizeTooltipText(AugmentTooltipContext ctx) {
        AugmentMeta meta = ctx.instance().meta().get();
        ConvergenceData data = (ConvergenceData) meta.getInnerData();

        return Component.translatable("fallen_gems_affixes.augment.convergence.socket_desc",
                MiscUtil.formatPercentage(
                        data.eachAffixPower * AffixHelper.getAffixes(ctx.stack()).size()),
                MiscUtil.formatPercentage(
                        data.eachGemPower * SocketHelper.getGems(ctx.stack()).size()));
    }

    @Override
    public void appendItemTooltip(ItemStack stack,
                                  Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("fallen_gems_affixes.augment.convergence.type")
                .withStyle(ChatFormatting.GOLD));

        BoundHolder<AugmentMeta> meta = AugmentItem.getMetaHolder(stack);
        float eachAffixPower;
        float eachGemPower;
        ConvergenceData data;
        if (!meta.isValid()) {
            data = (ConvergenceData) Fallen.Augments.CONVERGENCE.fallbackInnerData();
        } else {
            data = (ConvergenceData) meta.get().getInnerData();
        }
        eachAffixPower = data.eachAffixPower;
        eachGemPower = data.eachGemPower;

        tooltip.add(Component.literal("• ")
                .withStyle(ChatFormatting.YELLOW)
                .append(Component.translatable(
                                "fallen_gems_affixes.augment.convergence.desc",
                                MiscUtil.formatPercentage(eachGemPower), MiscUtil.formatPercentage(eachAffixPower))
                        .withStyle(ChatFormatting.YELLOW)));
    }

    public record ConvergenceData(float eachAffixPower, float eachGemPower) implements IAugmentInnerData {

        public static final Codec<ConvergenceData> CODEC = RecordCodecBuilder.create(inst ->
                inst.group(
                        Codec.FLOAT.fieldOf("each_affix_power").forGetter(d -> d.eachAffixPower),
                        Codec.FLOAT.fieldOf("each_gem_power").forGetter(d -> d.eachGemPower)
                ).apply(inst, ConvergenceData::new)
        );

        public static final String MODIFIER_NAME = "fallen_gems_affixes:convergence_affix_power";

        @Override
        public @NotNull IAugment getType() {
            return Fallen.Augments.CONVERGENCE;
        }

        @Override
        public Codec<? extends IAugmentInnerData> getCodec() {
            return CODEC;
        }
    }
    public record ConvergenceComp(int affixCount, int gemCount) implements IAugmentCompData {

    }
}

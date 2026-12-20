package net.kayn.fallen_gems_affixes.augment;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.kayn.fallen_gems_affixes.Fallen;
import net.kayn.fallen_gems_affixes.FallenGemsAffixes;
import net.kayn.fallen_gems_affixes.attachment.augment.AugmentHelper;
import net.kayn.fallen_gems_affixes.attachment.augment.AugmentInstance;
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
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.rtxyd.fallen.lib.runtime.forgemod.network.BoundHolder;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public class MaliceAugment implements IAugment {

    public static final ResourceLocation MALICE_ID = FallenGemsAffixes.id("malice");
    private static final Codec<AugmentMeta> META_CODEC = AugmentMeta.codecCreate(MaliceData.CODEC);

    @Override public ResourceLocation getId()   { return MALICE_ID; }
    @Override public boolean isUnique()          { return true; }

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
        return MaliceData.CODEC;
    }

    @Override
    public Codec<? extends IAugmentCompData> getCompCodec() {
        return MaliceComp.CODEC;
    }

    @Override
    public StreamCodec<ByteBuf, ? extends IAugmentCompData> getCompStreamCodec() {
        return MaliceComp.STREAM_CODEC;
    }

    @Override
    public IAugmentInnerData fallbackInnerData() {
        return new MaliceData(1.0f, -0.5f);
    }

    @Override
    public void onCombinerResultTake(ItemStack stack, Slot slot, Player player, AugmentMeta meta) {
        BoundHolder<AugmentMeta> metaHolder = Fallen.FGARegistries.AUGMENT_REGISTRY.holder(meta);
        AugmentHelper.applyAugment(stack, new AugmentInstance(metaHolder, new MaliceComp(
                player.level().getRandom().nextDouble() < 0.5,
                true
        )));
    }

    @Override
    public MutableComponent organizeTooltipText(AugmentTooltipContext ctx) {
        MaliceData data = (MaliceData) ctx.getInnerData();
        MaliceComp comp = (MaliceComp) ctx.getCompData();
        if (comp.revealed) {
            float affix;
            float gem;
            if (comp.affixDominant) {
                affix = data.powerBoost;
                gem = data.powerNerf;
            } else {
                affix = data.powerNerf;
                gem = data.powerBoost;
            }
            return Component.translatable(
                    "fallen_gems_affixes.augment.malice.socket_desc",
                    MiscUtil.formatPercentage(affix),
                    MiscUtil.formatPercentage(gem)
            ).withStyle(ChatFormatting.YELLOW);
        }
        return Component.translatable("fallen_gems_affixes.augment.malice.socket_desc.hidden")
                .withStyle(ChatFormatting.GOLD);
    }

    @Override
    public void appendItemTooltip(ItemStack stack,
                                  Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        BoundHolder<AugmentMeta> meta = AugmentItem.getMetaHolder(stack);
        if (!meta.isValid()) return;
        MaliceData data = (MaliceData) meta.get().getInnerData();
        tooltip.add(Component.translatable("fallen_gems_affixes.augment.malice.type")
                .withStyle(ChatFormatting.GOLD));
        tooltip.add(Component.literal("• ")
                .withStyle(ChatFormatting.YELLOW)
                .append(Component.translatable("fallen_gems_affixes.augment.malice.desc.chance")
                        .withStyle(ChatFormatting.YELLOW)));
        tooltip.add(Component.literal("  → ")
                .withStyle(ChatFormatting.YELLOW)
                .append(Component.translatable("fallen_gems_affixes.augment.malice.desc.option_affix",
                                MiscUtil.formatPercentage(data.powerBoost),
                                MiscUtil.formatPercentage(data.powerNerf))
                        .withStyle(ChatFormatting.YELLOW)));
        tooltip.add(Component.literal("  → ")
                .withStyle(ChatFormatting.YELLOW)
                .append(Component.translatable("fallen_gems_affixes.augment.malice.desc.option_gem",
                                MiscUtil.formatPercentage(data.powerNerf),
                                MiscUtil.formatPercentage(data.powerBoost))
                        .withStyle(ChatFormatting.YELLOW)));
    }

    public record MaliceData(float powerBoost, float powerNerf) implements IAugmentInnerData {
        public static final Codec<MaliceData> CODEC = RecordCodecBuilder.create(inst ->
                inst.group(
                        Codec.FLOAT.fieldOf("power_boost").forGetter(d -> d.powerBoost),
                        Codec.FLOAT.fieldOf("power_nerf").forGetter(d -> d.powerNerf)
                ).apply(inst, MaliceData::new)
        );

        public static final String MODIFIER_NAME = "fallen_gems_affixes:malic_affix_power";

        @Override
        public @NotNull IAugment getType() {
            return Fallen.Augments.MALICE;
        }

        @Override
        public Codec<? extends IAugmentInnerData> getCodec() {
            return CODEC;
        }
    }
    public record MaliceComp(boolean affixDominant, boolean revealed) implements IAugmentCompData {

        public static final StreamCodec<ByteBuf, ? extends IAugmentCompData> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.BOOL,
                a -> a.affixDominant,
                ByteBufCodecs.BOOL,
                b -> b.revealed,
                MaliceComp::new
        );
        public static final Codec<? extends IAugmentCompData> CODEC = Codec.BOOL.listOf().xmap(
                a -> new MaliceComp(a.get(0), a.get(1)),
                b -> List.of(b.affixDominant, b.revealed)
        );
    }
}
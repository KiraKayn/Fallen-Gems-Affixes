package net.kayn.fallen_gems_affixes.types.augment;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.DynamicOps;
import dev.shadowsoffire.apotheosis.affix.Affix;
import dev.shadowsoffire.apotheosis.socket.gem.bonus.GemBonus;
import dev.shadowsoffire.placebo.reload.DynamicHolder;
import io.netty.buffer.ByteBuf;
import net.kayn.fallen_gems_affixes.Fallen;
import net.kayn.fallen_gems_affixes.FallenGemsAffixes;
import net.kayn.fallen_gems_affixes.attachment.augment.AugmentInstance;
import net.kayn.fallen_gems_affixes.attachment.augment.AugmentMeta;
import net.kayn.fallen_gems_affixes.client.tooltip.AugmentTooltipContext;
import net.kayn.fallen_gems_affixes.item.AugmentItem;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.crafting.SmithingRecipeInput;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.event.ItemAttributeModifierEvent;
import net.rtxyd.fallen.lib.runtime.forgemod.addon.apotheosis.WrappedCritContext;
import net.rtxyd.fallen.lib.runtime.forgemod.network.BoundHolder;
import net.rtxyd.fallen.lib.util.ins_attr.InsAttributeModifier;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

public interface IAugment {

    public static final IAugment NONE = new None();

    ResourceLocation AUGMENT_ICON = FallenGemsAffixes.id("textures/gui/augment_socket.png");

    Component TEXT = Component.translatable("fallen_gems_affixes.augment_slot");

    public static final Codec<Supplier<IAugment>> SUPPLIER_CODEC = new Codec<Supplier<IAugment>>() {
        @Override
        public <T> DataResult<Pair<Supplier<IAugment>, T>> decode(DynamicOps<T> ops, T input) {
            DataResult<Pair<ResourceLocation, T>> idResult = ResourceLocation.CODEC.decode(ops, input);
            if (idResult.error().isPresent()) return DataResult.error(() -> "Failed paring augment id.");
            Supplier<IAugment> augment = () -> Fallen.FGARegistries.AUGMENT_REGISTRY.getAug(idResult.result().get().getFirst());
            return DataResult.success(new Pair<>(augment, ops.empty()));
        }

        @Override
        public <T> DataResult<T> encode(Supplier<IAugment> input, DynamicOps<T> ops, T prefix) {
            return ResourceLocation.CODEC.encode(input.get().getId(), ops, prefix);
        }
    };

    public static final Codec<IAugment> CODEC = new Codec<IAugment>() {
        @Override
        public <T> DataResult<Pair<IAugment, T>> decode(DynamicOps<T> ops, T input) {
            return ResourceLocation.CODEC.parse(ops, input).map(a -> {
                IAugment augment = Fallen.FGARegistries.AUGMENT_REGISTRY.getAug(a);
                return new Pair<>(augment, ops.empty());
            });
        }

        @Override
        public <T> DataResult<T> encode(IAugment input, DynamicOps<T> ops, T prefix) {
            return ResourceLocation.CODEC.encode(input.getId(), ops, prefix);
        }
    };

    public static final StreamCodec<ByteBuf, IAugment> STREAM_CODEC = new StreamCodec<ByteBuf, IAugment>() {
        @Override
        public IAugment decode(ByteBuf byteBuf) {
            ResourceLocation id = ResourceLocation.parse(ByteBufCodecs.STRING_UTF8.decode(byteBuf));
            IAugment aug = Fallen.FGARegistries.AUGMENT_REGISTRY.getAug(id);
            return aug == null ? IAugment.NONE : aug;
        }

        @Override
        public void encode(ByteBuf buf, IAugment iAugment) {
            ByteBufCodecs.STRING_UTF8.encode(buf, iAugment.getId().toString());
        }
    };


    // Every augment must have a unique ID.
    // Used for serialization
    ResourceLocation getId();

    boolean isUnique();

    default void renderImage(@NotNull Font font, int x, int y, GuiGraphics gui, AugmentTooltipContext ctx) {
        gui.blit(IAugment.AUGMENT_ICON, x, y, 0, 0, 0, 9, 9, 9, 9);
        ItemStack displayStack = AugmentItem.createAugment(ctx.instance().meta().get());
        PoseStack pose = gui.pose();
        pose.pushPose();
        pose.translate(x, y, 0);
        pose.scale(0.5F, 0.5F, 1);
        gui.renderFakeItem(displayStack, 0, 0);
        pose.popPose();
    }

    Codec<AugmentMeta> getMetaDataCodec();

    Codec<? extends IAugmentInnerData> getDataLoadCodec();

    /**
     * Default inner data
     */
    IAugmentInnerData fallbackInnerData();

    /**
     * Organize socketed tooltip
     */
    default MutableComponent organizeTooltipText(AugmentTooltipContext ctx) {
        return Component.translatable(this.getId().toString());
    }

    /**
     * Append tooltip to {@link AugmentItem}
     */
    default void appendItemTooltip(ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
    }

    default String getDescString() {
        return this.getId().getNamespace() + ".augment." + this.getId().getPath() + ".desc";
    }

    default IAugmentCompData defaultCompData() {
        return IAugmentCompData.EMPTY;
    }

    default Codec<? extends IAugmentCompData> getCompCodec() {
        return IAugmentCompData.EMPTY_CODEC;
    }

    default StreamCodec<ByteBuf, ? extends IAugmentCompData> getCompStreamCodec() {
        return IAugmentCompData.EMPTY_STREAM_CODEC;
    }

    default boolean onApply(ItemStack item, Map<BoundHolder<AugmentMeta>, AugmentInstance> mutableAugMap, AugmentInstance inst) {
        return true;
    }

    default boolean onAssemble(ItemStack result, ItemStack augmentItem, AugmentMeta meta, SmithingRecipeInput cont, Level level) {
        return true;
    }

    default void onCombinerResultTake(ItemStack stack, Slot slot, Player player, AugmentMeta meta) {}

    static String string(IAugment augment) {
        return "Augment{id=" + augment.getId() + "}";
    }

    default float onCritIterate(LivingEntity attacker, LivingEntity target, IAugmentInnerData innerData, AugmentInstance inst, float decay, WrappedCritContext context) {
        return decay;
    }

    default float onCritFinish(LivingEntity attacker, LivingEntity target, IAugmentInnerData innerData, AugmentInstance inst, float originalDamage, WrappedCritContext context) {
        return originalDamage;
    }

    default InsAttributeModifier onAffixPowerModifier(DynamicHolder<Affix> affix, IAugmentInnerData innerData, AugmentInstance inst) {
        return InsAttributeModifier.EMPTY;
    }

    default void onPlayerKill(DamageSource source, Player player, LivingEntity dying, ItemStack stack, IAugmentInnerData innerData, AugmentInstance inst) {
    }

    default void onItemAttributeModifier(ItemStack stack, ItemAttributeModifierEvent e, IAugmentInnerData innerData, AugmentInstance instance) {
    }

    default InsAttributeModifier onGemPowerModifier(ItemStack stack, Object unknownData, IAugmentInnerData innerData, AugmentInstance inst) {
        return InsAttributeModifier.EMPTY;
    }

    public static class None implements IAugment {
        public static final ResourceLocation ID = ResourceLocation.fromNamespaceAndPath(FallenGemsAffixes.MOD_ID, "none");
        @Override
        public ResourceLocation getId() {
            return ID;
        }

        @Override
        public boolean isUnique() {
            return true;
        }

        @Override
        public void renderImage(@NotNull Font font, int x, int y, GuiGraphics gui, AugmentTooltipContext ctx) {}

        @Override
        public Codec<AugmentMeta> getMetaDataCodec() {
            return Codec.unit(AugmentMeta.EMPTY);
        }

        @Override
        public Codec<IAugmentInnerData> getDataLoadCodec() {
            return Codec.unit(IAugmentInnerData.EMPTY);
        }

        @Override
        public IAugmentInnerData fallbackInnerData() {
            return IAugmentInnerData.EMPTY;
        }

        @Override
        public IAugmentCompData defaultCompData() {
            return IAugmentCompData.EMPTY;
        }

        @Override
        public Codec<? extends IAugmentCompData> getCompCodec() {
            return Codec.unit(IAugmentCompData.EMPTY);
        }

        @Override
        public StreamCodec<ByteBuf, ? extends IAugmentCompData> getCompStreamCodec() {
            return StreamCodec.unit(IAugmentCompData.EMPTY);
        }
    }
}
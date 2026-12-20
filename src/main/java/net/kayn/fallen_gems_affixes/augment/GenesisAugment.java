package net.kayn.fallen_gems_affixes.augment;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.kayn.fallen_gems_affixes.Fallen;
import net.kayn.fallen_gems_affixes.FallenGemsAffixes;
import net.kayn.fallen_gems_affixes.attachment.augment.*;
import net.kayn.fallen_gems_affixes.client.tooltip.AugmentTooltipContext;
import net.kayn.fallen_gems_affixes.event.GemBonusModifier;
import net.kayn.fallen_gems_affixes.item.AugmentItem;
import net.kayn.fallen_gems_affixes.types.augment.IAugment;
import net.kayn.fallen_gems_affixes.types.augment.IAugmentCompData;
import net.kayn.fallen_gems_affixes.types.augment.IAugmentInnerData;
import net.kayn.fallen_gems_affixes.util.MiscUtil;
import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.rtxyd.fallen.lib.runtime.forgemod.network.BoundHolder;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Augment of Genesis.
 *
 * <p>On application: snapshots the raw affix levels from {@code affix_data.affixes} NBT,
 * then multiplies every non-durable affix by {@code defaultPower}
 * (e.g. 0.5 makes a 0.9 affix become 0.45).
 *
 * <p>On each unique boss kill: {@code affixPower} and {@code gemPower} grow by their
 * respective boost values. Affixes are re-applied as {@code originalLevel * affixPower}.
 * Gem power is read passively by {@link GemBonusModifier}.
 *
 * <p>Affix NBT is manipulated directly to avoid key-format mismatches that occur when
 * going through {@link AffixHelper#getAffixes} during recipe assembly.
 */
public class GenesisAugment implements IAugment {

    private static final ResourceLocation GENESIS_ID = FallenGemsAffixes.id("genesis");
    private static final Codec<AugmentMeta> META_CODEC = AugmentMeta.codecCreate(GenesisData.CODEC);


    @Override public ResourceLocation getId()   { return GENESIS_ID; }
    @Override public boolean isUnique()          { return true; }

    @Override
    public Codec<AugmentMeta> getMetaDataCodec() {
        return META_CODEC;
    }

    @Override
    public Codec<? extends IAugmentInnerData> getDataLoadCodec() {
        return GenesisData.CODEC;
    }

    @Override
    public Codec<? extends IAugmentCompData> getCompCodec() {
        return GenesisComp.CODEC;
    }

    @Override
    public StreamCodec<ByteBuf, ? extends IAugmentCompData> getCompStreamCodec() {
        return GenesisComp.COMP_STREAM_CODEC;
    }

    @Override
    public IAugmentInnerData fallbackInnerData() {
        return new GenesisData(-0.5f, 0.1f, 0.1f);
    }

    @Override
    public String toString() {
        return IAugment.string(this);
    }

    @Override
    public MutableComponent organizeTooltipText(AugmentTooltipContext ctx) {
        GenesisComp comp = (GenesisComp) ctx.instance().compData();
        GenesisData data = (GenesisData) ctx.instance().meta().get().getInnerData();
        int count = comp.bosses.size();
        return Component.translatable(
                "fallen_gems_affixes.augment.genesis.socket_desc",
                count,
                MiscUtil.formatPercentage(data.defaultPower + count * data.affixPowerBoost),
                MiscUtil.formatPercentage(data.defaultPower + count * data.gemPowerBoost)).withStyle(ChatFormatting.YELLOW);
    }

    @Override
    public void appendItemTooltip(ItemStack stack,
                                  Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("fallen_gems_affixes.augment.genesis.type")
                .withStyle(ChatFormatting.GOLD));

        BoundHolder<AugmentMeta> meta = AugmentItem.getMetaHolder(stack);
        float defaultPower;
        float affixBoost;
        float gemBoost;
        GenesisData data;
        if (meta.isValid()) {
            data = (GenesisData) Fallen.Augments.GENESIS.fallbackInnerData();
        } else {
            data = (GenesisData) fallbackInnerData();
        }
        defaultPower = data.defaultPower;
        affixBoost = data.affixPowerBoost;
        gemBoost = data.gemPowerBoost;

        tooltip.add(Component.literal("• ")
                .withStyle(ChatFormatting.YELLOW)
                .append(Component.translatable(
                                "fallen_gems_affixes.augment.genesis.desc.default",
                                MiscUtil.formatPercentage(defaultPower))
                        .withStyle(ChatFormatting.YELLOW)));
        tooltip.add(Component.literal("• ")
                .withStyle(ChatFormatting.YELLOW)
                .append(Component.translatable(
                                "fallen_gems_affixes.augment.genesis.desc.affix_boost",
                                MiscUtil.formatPercentage(affixBoost))
                        .withStyle(ChatFormatting.YELLOW)));
        tooltip.add(Component.literal("• ")
                .withStyle(ChatFormatting.YELLOW)
                .append(Component.translatable(
                                "fallen_gems_affixes.augment.genesis.desc.gem_boost",
                                MiscUtil.formatPercentage(gemBoost))
                        .withStyle(ChatFormatting.YELLOW)));
        tooltip.add(Component.literal("• ")
                .withStyle(ChatFormatting.YELLOW)
                .append(Component.translatable(
                                "fallen_gems_affixes.augment.genesis.desc.augmentation_block")
                        .withStyle(ChatFormatting.YELLOW)));
    }

    @Override
    public IAugmentCompData defaultCompData() {
        return new GenesisComp(Set.of());
    }

    /**
     * Called from {@link AugmentRecipe} after genesis
     * NBT has been committed to {@code result}.
     *
     * <p>Reads affix levels directly from {@code affix_data.affixes} NBT (bypassing
     * AffixHelper which is unreliable during recipe assembly), stores them as the permanent
     * baseline, then immediately applies {@code defaultPower} as the starting multiplier.
     */
    @Override
    public boolean onApply(ItemStack stack, Map<BoundHolder<AugmentMeta>, AugmentInstance> mutableAugMap, AugmentInstance inst) {
        return IAugment.super.onApply(stack, mutableAugMap, inst);
    }

    private static final TagKey<EntityType<?>> BOSS_TAG = TagKey.create(
            Registries.ENTITY_TYPE,
            ResourceLocation.fromNamespaceAndPath("fallen_gems_affixes", "boss_slayer"));

    @Override
    public void onPlayerKill(DamageSource source, Player player, LivingEntity dying, ItemStack stack, IAugmentInnerData innerData, AugmentInstance inst) {
        String deduped = resolveDeduplicationKey(dying);
        tryApplyGenesis(stack, deduped, inst);
    }

    private static void tryApplyGenesis(ItemStack stack, String dedupKey, AugmentInstance inst) {
        GenesisAugment.GenesisComp comp = (GenesisAugment.GenesisComp) inst.compData();
        if (comp.bosses().contains(dedupKey)) return;
        List<String> newBosses = new ArrayList<>(comp.bosses());
        newBosses.add(dedupKey);
        AugmentHelper.applyAugment(stack, new AugmentInstance(inst.meta(), new GenesisAugment.GenesisComp(Set.copyOf(newBosses))));
    }

    private static String resolveDeduplicationKey(LivingEntity entity) {
        CompoundTag data = entity.getPersistentData();

        boolean isApoth     = data.contains("apoth.boss") || data.contains("apoth.miniboss");
        boolean isUniversal = data.contains("fga.universal_boss");

        if (isApoth && !isUniversal) {
            return extractRarity(data, "apoth.rarity");
        }

        if (entity.getType().is(Fallen.Tags.BOSS_TAG)) {
            ResourceLocation entityType = EntityType.getKey(entity.getType());
            return entityType.toString();
        }

        return null;
    }

    private static String extractRarity(CompoundTag data, String nbtKey) {
        if (!data.contains(nbtKey)) return null;
        String raw = data.getString(nbtKey).trim();
        if (raw.isEmpty()) return null;
        return raw;
    }

    public record GenesisData(float defaultPower, float affixPowerBoost, float gemPowerBoost) implements IAugmentInnerData {
        public static final Codec<GenesisData> CODEC = RecordCodecBuilder.create(inst ->
                inst.group(
                        Codec.FLOAT.fieldOf("default_power").forGetter(d -> d.defaultPower),
                        Codec.FLOAT.fieldOf("affix_power_boost").forGetter(d -> d.affixPowerBoost),
                        Codec.FLOAT.fieldOf("gem_power_boost").forGetter(d -> d.gemPowerBoost)
                ).apply(inst, GenesisData::new)
        );

        public static final String MODIFIER_NAME = "fallen_gems_affixes:genesis_affix_power";

        @Override
        public @NotNull IAugment getType() {
            return Fallen.Augments.GENESIS;
        }

        @Override
        public Codec<GenesisData> getCodec() {
            return CODEC;
        }
    }
    public record GenesisComp(Set<String> bosses) implements IAugmentCompData {
        public static final Codec<GenesisComp> CODEC = Codec.STRING.listOf().xmap(
                a -> new GenesisComp(Set.copyOf(a)),
                b -> b.bosses.stream().toList()
        );
        public static final StreamCodec<ByteBuf, GenesisComp> COMP_STREAM_CODEC = ByteBufCodecs.STRING_UTF8.apply(ByteBufCodecs.list()).map(
                a -> new GenesisComp(Set.copyOf(a)),
                b -> b.bosses.stream().toList()
        );
    }
}
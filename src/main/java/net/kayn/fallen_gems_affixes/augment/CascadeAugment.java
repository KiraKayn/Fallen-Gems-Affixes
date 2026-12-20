package net.kayn.fallen_gems_affixes.augment;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.shadowsoffire.apothic_attributes.api.ALObjects;
import io.netty.buffer.ByteBuf;
import net.kayn.fallen_gems_affixes.Fallen;
import net.kayn.fallen_gems_affixes.FallenGemsAffixes;
import net.kayn.fallen_gems_affixes.attachment.augment.AugmentInstance;
import net.kayn.fallen_gems_affixes.attachment.augment.AugmentMeta;
import net.kayn.fallen_gems_affixes.client.tooltip.AugmentTooltipContext;
import net.kayn.fallen_gems_affixes.types.augment.IAugment;
import net.kayn.fallen_gems_affixes.types.augment.IAugmentCompData;
import net.kayn.fallen_gems_affixes.types.augment.IAugmentInnerData;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.rtxyd.fallen.lib.runtime.forgemod.addon.apotheosis.WrappedCritContext;
import net.rtxyd.fallen.lib.runtime.forgemod.util.GameLifecycleHelper;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public class CascadeAugment implements IAugment {

    private static final ResourceLocation CASCADE_ID = FallenGemsAffixes.id("cascade");

    private static final String KEY_CHANCE       = "chance";
    private static final String KEY_DAMAGE_BONUS = "damage_bonus";
    private static final Codec<AugmentMeta> META_CODEC = AugmentMeta.codecCreate(CascadeData.CODEC);

    @Override public ResourceLocation getId()   { return CASCADE_ID; }

    @Override public boolean isUnique()          { return true; }

    @Override
    public Codec<AugmentMeta> getMetaDataCodec() {
        return META_CODEC;
    }

    @Override
    public Codec<CascadeData> getDataLoadCodec() {
        return CascadeData.CODEC;
    }

    @Override
    public IAugmentInnerData fallbackInnerData() {
        return new CascadeData(0.4f, 0.5f);
    }

    @Override
    public IAugmentCompData defaultCompData() {
        return IAugment.super.defaultCompData();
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
        // Safe client-only call via DistExecutor — never touches Minecraft class on server
        Player player = GameLifecycleHelper.getClientPlayer();
        CascadeData data;
        if (player != null) {
            data = (CascadeData) ctx.instance().meta().get().getInnerData();
            EffectiveData effective = computeEffective(player, data, ctx.stack());
            if (effective != null) {
                boolean scaled = effective.chance > 0.0f || effective.damage > 0.0f;
                MutableComponent comp = Component.translatable(
                        "fallen_gems_affixes.augment.cascade.desc",
                        (int)(effective.chance * 100),
                        (int)(effective.damage * 100)).withStyle(ChatFormatting.YELLOW);

                if (scaled) {
                    comp = comp.append(Component.literal(
                            " (" + (int)(data.chance * 100) + "% / " + (int)(data.damageBonus * 100) + "% base)"
                    ).withStyle(ChatFormatting.DARK_GRAY));
                }
                return comp;
            }
        }
        data = (CascadeData) fallbackInnerData();
        return Component.translatable(
                "fallen_gems_affixes.augment.cascade.desc_not_hold",
                (int)(data.chance * 100), (int)(data.damageBonus * 100)
        ).withStyle(ChatFormatting.YELLOW);
    }

    @Override
    public void appendItemTooltip(ItemStack stack,
                                  Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        CascadeData data = (CascadeData) fallbackInnerData();

        tooltip.add(Component.translatable("fallen_gems_affixes.augment.cascade.type")
                .withStyle(ChatFormatting.GOLD));
        tooltip.add(Component.literal("• ")
                .withStyle(ChatFormatting.YELLOW)
                .append(Component.translatable(
                        "fallen_gems_affixes.augment.cascade.desc",
                        (int)(data.chance * 100),
                        (int)(data.damageBonus * 100)
                ).withStyle(ChatFormatting.YELLOW)));
        tooltip.add(Component.literal("• ")
                .withStyle(ChatFormatting.YELLOW)
                .append(Component.translatable("fallen_gems_affixes.augment.cascade.scaling_hint")
                        .withStyle(ChatFormatting.YELLOW)));
    }

    public record EffectiveData(float chance, float damage) {}

    public EffectiveData computeEffective(LivingEntity entity, CascadeData data, ItemStack stack) {
        if (!stack.isEmpty() && entity.getMainHandItem() != stack) return new EffectiveData(data.chance, data.damageBonus);
        double critChance = entity.getAttributeValue(ALObjects.Attributes.CRIT_CHANCE);
        double critDamage = entity.getAttributeValue(ALObjects.Attributes.CRIT_DAMAGE);
        float excessChance = (float) critChance - 1.0f;
        float excessDamage = (float) critDamage - 2.0f;

        float chance = data.chance;
        float damageBonus = data.damageBonus;

        // Chance should not exceed 100%
        if (excessChance > 0) {
            chance = Math.min(chance + excessChance, 1.0f);
        }
        // Max extra damage 100%
        if (excessDamage > 0) {
            damageBonus += Math.min(excessDamage, 1.0f);
        }
        return new EffectiveData(chance, damageBonus);
    }

    @Override
    public float onCritIterate(LivingEntity attacker, LivingEntity target, IAugmentInnerData innerData, AugmentInstance inst, float decay, WrappedCritContext context) {
        CascadeData data = (CascadeData) innerData;
        EffectiveData effective = computeEffective(attacker, data, attacker.getMainHandItem());
        if (attacker.getRandom().nextFloat() < effective.chance) {
            return decay + effective.damage;
        }
        return decay;
    }

    public record CascadeData(float chance, float damageBonus) implements IAugmentInnerData {
        public static final Codec<CascadeData> CODEC = RecordCodecBuilder.create(inst ->
            inst.group(
                    Codec.FLOAT.fieldOf(KEY_CHANCE).forGetter(d -> d.chance),
                    Codec.FLOAT.fieldOf(KEY_DAMAGE_BONUS).forGetter(d -> d.damageBonus)
            ).apply(inst, CascadeData::new)
        );

        @Override
        public @NotNull IAugment getType() {
            return Fallen.Augments.CASCADE;
        }

        @Override
        public Codec<? extends IAugmentInnerData> getCodec() {
            return CODEC;
        }
    }
}
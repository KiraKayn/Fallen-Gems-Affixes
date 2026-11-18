package net.kayn.fallen_gems_affixes.adventure.affix.special;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.shadowsoffire.apotheosis.affix.Affix;
import dev.shadowsoffire.apotheosis.affix.AffixDefinition;
import dev.shadowsoffire.apotheosis.affix.AffixInstance;
import dev.shadowsoffire.apotheosis.loot.LootCategory;
import dev.shadowsoffire.apotheosis.loot.LootRarity;
import dev.shadowsoffire.placebo.util.StepFunction;
import net.kayn.fallen_gems_affixes.adventure.entity.EntityAffixBehavior;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.util.AttributeTooltipContext;

import java.util.Map;
import java.util.Set;

public class AfflictedAffix extends Affix implements EntityAffixBehavior {

    public static final ResourceLocation SPEED_MODIFIER_ID =
            ResourceLocation.fromNamespaceAndPath("fallen_gems_affixes", "afflicted_speed");

    public static final Codec<AfflictedAffix> CODEC = RecordCodecBuilder.create(inst -> inst
            .group(
                    affixDef(),
                    LootRarity.mapCodec(Data.CODEC).fieldOf("values").forGetter(a -> a.values),
                    LootCategory.SET_CODEC.fieldOf("categories").forGetter(a -> a.categories))
            .apply(inst, AfflictedAffix::new));

    protected final Map<LootRarity, Data> values;
    protected final Set<LootCategory> categories;

    public AfflictedAffix(AffixDefinition def, Map<LootRarity, Data> values, Set<LootCategory> categories) {
        super(def);
        this.values = values;
        this.categories = categories;
    }

    public float getDamageBonus(LivingEntity entity, LootRarity rarity, float level) {
        int count = countNegativeEffects(entity);
        return count == 0 ? 0f : values.get(rarity).damagePerEffect.get(level) * count;
    }

    public float getSpeedBonus(LivingEntity entity, LootRarity rarity, float level) {
        int count = countNegativeEffects(entity);
        return count == 0 ? 0f : values.get(rarity).speedPerEffect.get(level) * count;
    }

    public static int countNegativeEffects(LivingEntity entity) {
        return (int) entity.getActiveEffects().stream()
                .filter(e -> e.getEffect().value().getCategory() == MobEffectCategory.HARMFUL)
                .count();
    }

     @Override
     public void tickEntityAffix(LivingEntity entity, LootRarity rarity, float level) {
         AttributeInstance speedAttr = entity.getAttribute(Attributes.MOVEMENT_SPEED);
         if (speedAttr == null) return;
         speedAttr.removeModifier(SPEED_MODIFIER_ID);
         float bonus = getSpeedBonus(entity, rarity, level);
         if (bonus > 0f) {
             speedAttr.addTransientModifier(new AttributeModifier(
                     SPEED_MODIFIER_ID, bonus,
                     AttributeModifier.Operation.ADD_MULTIPLIED_BASE));
         }
     }

    @Override
    public boolean canApplyTo(ItemStack stack, LootCategory cat, LootRarity rarity) {
        if (cat.isNone()) return false;
        return (categories.isEmpty() || categories.contains(cat)) && values.containsKey(rarity);
    }

    @Override
    public MutableComponent getDescription(AffixInstance inst, AttributeTooltipContext ctx) {
        LootRarity rarity = inst.getRarity();
        float level = inst.level();
        Data data = values.get(rarity);
        float dmg   = data.damagePerEffect.get(level);
        float speed = data.speedPerEffect.get(level);
        return Component.translatable(
                "affix.fallen_gems_affixes.afflicted.desc",
                Affix.fmt(dmg * 100f),
                Affix.fmt(speed * 100f)
        ).withStyle(ChatFormatting.YELLOW);
    }

    @Override
    public Codec<? extends Affix> getCodec() {
        return CODEC;
    }

    public record Data(StepFunction damagePerEffect, StepFunction speedPerEffect) {
        public static Codec<Data> CODEC = RecordCodecBuilder.create(inst ->
                inst.group(
                        StepFunction.CODEC.fieldOf("damage_per_effect").forGetter(a -> a.damagePerEffect),
                        StepFunction.CODEC.fieldOf("speed_per_effect").forGetter(a -> a.speedPerEffect)
                ).apply(inst, Data::new));
    }
}
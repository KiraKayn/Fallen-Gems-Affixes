package net.kayn.fallen_gems_affixes.adventure.affix.special;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.shadowsoffire.apotheosis.affix.Affix;
import dev.shadowsoffire.apotheosis.affix.AffixDefinition;
import dev.shadowsoffire.apotheosis.affix.AffixHelper;
import dev.shadowsoffire.apotheosis.affix.AffixInstance;
import dev.shadowsoffire.apotheosis.loot.LootCategory;
import dev.shadowsoffire.apotheosis.loot.LootRarity;
import dev.shadowsoffire.placebo.util.StepFunction;
import net.kayn.fallen_gems_affixes.Fallen;
import net.kayn.fallen_gems_affixes.FallenGemsAffixes;
import net.kayn.fallen_gems_affixes.adventure.entity.EntityAffixBehavior;
import net.kayn.fallen_gems_affixes.adventure.entity.EntityAffixHelper;
import net.kayn.fallen_gems_affixes.adventure.entity.EntityAffixInstance;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.util.AttributeTooltipContext;
import net.rtxyd.fallen.lib.runtime.forgemod.network.BoundHolder;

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
    public static final ResourceLocation TYPE = FallenGemsAffixes.id("afflicted");

    protected final Map<LootRarity, Data> values;
    protected final Set<LootCategory> categories;

    public AfflictedAffix(AffixDefinition def, Map<LootRarity, Data> values, Set<LootCategory> categories) {
        super(def);
        this.values = values;
        this.categories = categories;
    }

    public static void updateState(Player entity) {
        updateStateInner(entity);
    }

    public static void onEffectRemoved(LivingEntity entity, Holder<MobEffect> effect) {
        if (entity.level().isClientSide()) return;
        if (effect.value().getCategory() != MobEffectCategory.HARMFUL) return;
        updateStateInner(entity);
    }

    public static void onEffectAdded(LivingEntity entity, MobEffectInstance effectInstance) {
        if (entity.level().isClientSide()) return;
        if (effectInstance.getEffect().value().getCategory() != MobEffectCategory.HARMFUL) return;
        updateStateInner(entity);
    }

    public static void onEquipmentChanged(LivingEntity entity, ItemStack from) {
        boolean flag = false;
        for (var inst : AffixHelper.getAffixes(from).values()) {
            if (!inst.isValid()) continue;
            if (!(inst.affix().get() instanceof AfflictedAffix)) continue;
            flag = true;
        }
        if (flag) {
            updateStateInner(entity);
        }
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

//    @Override
//    public float onHitE(EntityAffixInstance inst, Entity target, float damage) {
//        return damage * (1 + getDamageBonus(inst.entity(), inst.rarity().get(), inst.level()));
//    }
//
//    @Override
//    public void onTickE(EntityAffixInstance inst) {
//        AttributeInstance speedAttr = inst.entity().getAttribute(Attributes.MOVEMENT_SPEED);
//        if (speedAttr == null) return;
//        speedAttr.removeModifier(SPEED_MODIFIER_ID);
//        if (inst.rarity().isBound()) {
//            float bonus = getSpeedBonus(inst.entity(), inst.rarity().get(), inst.level());
//            if (bonus > 0f) {
//                speedAttr.addTransientModifier(new AttributeModifier(
//                        SPEED_MODIFIER_ID, bonus,
//                        AttributeModifier.Operation.ADD_MULTIPLIED_BASE));
//            }
//        }
//    }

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

    private static void updateStateInner(LivingEntity entity) {
        var speedAttr = entity.getAttribute(Attributes.MOVEMENT_SPEED);
        if (speedAttr == null) return;
        speedAttr.removeModifier(AfflictedAffix.SPEED_MODIFIER_ID);
        float totalSpeedBonus = getTotalSpeedBonus(entity);
        if (totalSpeedBonus > 0f) {
            speedAttr.addTransientModifier(new AttributeModifier(
                    AfflictedAffix.SPEED_MODIFIER_ID,
                    totalSpeedBonus,
                    AttributeModifier.Operation.ADD_MULTIPLIED_BASE));
        }
        float bonus = getTotalDamageBonus(entity);
        setAttach(entity, new AfflictedAttach(totalSpeedBonus, bonus));
    }

    private static float getTotalDamageBonus(LivingEntity entity) {
        float total = 0f;
        for (ItemStack stack : entity.getAllSlots()) {
            for (var inst : AffixHelper.getAffixes(stack).values()) {
                if (!inst.isValid()) continue;
                if (!(inst.affix().get() instanceof AfflictedAffix affix)) continue;
                total += affix.getDamageBonus(entity, inst.rarity().get(), inst.level());
            }
        }
        for (Map.Entry<BoundHolder<EntityAffixBehavior>, EntityAffixInstance> e : EntityAffixHelper.getAffixes(entity).entrySet()) {
            if (e.getKey().get() instanceof AfflictedAffix afflictedAffix) {
                EntityAffixInstance inst = e.getValue();
                total += afflictedAffix.getDamageBonus(entity, inst.rty(), inst.level());
            }
        }
        // TODO: re-enable entity affix loop
        return total;
    }

    private static float getTotalSpeedBonus(LivingEntity entity) {
        float total = 0f;
        for (ItemStack stack : entity.getAllSlots()) {
            for (var inst : AffixHelper.getAffixes(stack).values()) {
                if (!inst.isValid()) continue;
                if (!(inst.affix().get() instanceof AfflictedAffix affix)) continue;
                total += affix.getSpeedBonus(entity, inst.rarity().get(), inst.level());
            }
        }
        // TODO: re-enable entity affix loop
        return total;
    }

    @Override
    public Codec getCodec() {
        return CODEC;
    }

    public record Data(StepFunction damagePerEffect, StepFunction speedPerEffect) {
        public static Codec<Data> CODEC = RecordCodecBuilder.create(inst ->
                inst.group(
                        StepFunction.CODEC.fieldOf("damage_per_effect").forGetter(a -> a.damagePerEffect),
                        StepFunction.CODEC.fieldOf("speed_per_effect").forGetter(a -> a.speedPerEffect)
                ).apply(inst, Data::new));
    }
    public static class AfflictedAttach {
        private float damageBonus;
        private float speedBonus;

        public AfflictedAttach(float totalSpeedBonus, float bonus) {
            this.speedBonus = totalSpeedBonus;
            this.damageBonus = bonus;
        }

        public float getDamageBonus() {
            return damageBonus;
        }

        public float getSpeedBonus() {
            return speedBonus;
        }
    }

    public static AfflictedAttach getAttach(LivingEntity entity) {
        if (!entity.hasData(Fallen.AttachmentTypes.AFFLICTED_ATTACH)) return null;
        return entity.getData(Fallen.AttachmentTypes.AFFLICTED_ATTACH);
    }
    public static void setAttach(LivingEntity entity, AfflictedAttach value) {
        entity.setData(Fallen.AttachmentTypes.AFFLICTED_ATTACH, value);
    }
}
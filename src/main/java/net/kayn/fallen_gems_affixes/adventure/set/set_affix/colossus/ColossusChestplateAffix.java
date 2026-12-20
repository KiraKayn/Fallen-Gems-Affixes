package net.kayn.fallen_gems_affixes.adventure.set.set_affix.colossus;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.shadowsoffire.apotheosis.Apoth;
import dev.shadowsoffire.apotheosis.loot.LootCategory;
import dev.shadowsoffire.apotheosis.loot.LootRarity;
import net.kayn.fallen_gems_affixes.FallenGemsAffixes;
import net.kayn.fallen_gems_affixes.adventure.set.bonus.ResourceInstance;
import net.kayn.fallen_gems_affixes.adventure.set.bonus.SetBonusInstance;
import net.kayn.fallen_gems_affixes.adventure.set.set_affix.SetAffix;
import net.kayn.fallen_gems_affixes.adventure.set.set_affix.SetAffixBase;
import net.kayn.fallen_gems_affixes.adventure.set.set_affix.SetAffixInstance;
import net.kayn.fallen_gems_affixes.util.MiscUtil;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;

public class ColossusChestplateAffix extends SetAffix {
    public static final Codec<ColossusChestplateAffix> CODEC = RecordCodecBuilder.create(inst -> inst.group(
            SetAffixBase.CODEC.fieldOf("base").forGetter(a -> a.base),
            Codec.INT.fieldOf("orbs_per_hit").forGetter(a -> a.orbsPerHit),
            Codec.FLOAT.fieldOf("heavy_hit_threshold").forGetter(a -> a.heavyHitThreshold),
            Codec.INT.fieldOf("heavy_hit_bonus_orbs").forGetter(a -> a.heavyHitBonusOrbs),
            Codec.FLOAT.fieldOf("max_health_per_orb_fraction").forGetter(a -> a.maxHealthPerOrbFraction),
            Codec.FLOAT.fieldOf("adaptive_vitality_fraction").forGetter(a -> a.adaptiveVitalityFraction)
    ).apply(inst, ColossusChestplateAffix::new));

    private final int orbsPerHit;
    private final float heavyHitThreshold;
    private final int heavyHitBonusOrbs;
    private final float maxHealthPerOrbFraction;
    private final float adaptiveVitalityFraction;

    public ColossusChestplateAffix(SetAffixBase base, int orbsPerHit, float heavyHitThreshold,
                                   int heavyHitBonusOrbs, float maxHealthPerOrbFraction,
                                   float adaptiveVitalityFraction) {
        super(base);
        this.orbsPerHit = orbsPerHit;
        this.heavyHitThreshold = heavyHitThreshold;
        this.heavyHitBonusOrbs = heavyHitBonusOrbs;
        this.maxHealthPerOrbFraction = maxHealthPerOrbFraction;
        this.adaptiveVitalityFraction = adaptiveVitalityFraction;
    }

    @Override
    public ResourceLocation getTypeId() { return FallenGemsAffixes.id("colossus_chestplate"); }

    private static final ResourceLocation HEALTH_ID = FallenGemsAffixes.id("colossus_bastion");

    @Override
    public void doPostApplyResourceCallback(SetAffixInstance setAffixInstance, SetBonusInstance bonusInstance, ResourceInstance resInst) {
        resInst.addResourceTickCallback(r -> {
            if (!r.isStateChanged()) return;
            LivingEntity entity = r.getOwner();
            AttributeInstance maxHP = entity.getAttribute(Attributes.MAX_HEALTH);
            if (maxHP == null) return;

            maxHP.removeModifier(HEALTH_ID);

            int orbs = (int) r.current();
            if (orbs == 0) return;

            float baseMax = (float) entity.getAttributeValue(Attributes.MAX_HEALTH);
            float bonus = maxHealthPerOrbFraction * orbs * baseMax;

            if (bonus > 0) {
                maxHP.addTransientModifier(new AttributeModifier(HEALTH_ID, bonus, AttributeModifier.Operation.ADD_VALUE));
            }
        });
        resInst.addOnHurtCallback((r, source, damage, flag) -> {
            LivingEntity entity = r.getOwner();
            float maxHP = (float) entity.getAttributeValue(Attributes.MAX_HEALTH);
            int orbsToGrant = orbsPerHit;
            if (damage >= maxHP * heavyHitThreshold) {
                orbsToGrant += heavyHitBonusOrbs;
            }
            r.recover(orbsToGrant);
            return damage;
        });
        resInst.addResetCallback(r -> {
            LivingEntity entity = r.getOwner();
            AttributeInstance maxHP = entity.getAttribute(Attributes.MAX_HEALTH);
            if (maxHP == null) return;
            maxHP.removeModifier(HEALTH_ID);
        });
    }

    @Override
    public MutableComponent getDescription(SetAffixInstance instance) {
        Component orbs = Component.literal(String.valueOf(orbsPerHit)).withStyle(ChatFormatting.DARK_RED);
        Component perOrb = Component.literal(MiscUtil.fmt(maxHealthPerOrbFraction * 100f) + "%").withStyle(ChatFormatting.DARK_RED);

        MutableComponent desc = Component.translatable("set_affix.fallen_gems_affixes.colossus_chestplate.desc",
                orbs, perOrb).withStyle(ChatFormatting.YELLOW);

        if (isShiftDown()) {
            Component thresh = Component.literal(MiscUtil.fmt(heavyHitThreshold * 100f) + "%").withStyle(ChatFormatting.DARK_RED);
            Component bonus = Component.literal("+" + heavyHitBonusOrbs).withStyle(ChatFormatting.DARK_RED);
            desc.append(Component.translatable("set_affix.fallen_gems_affixes.colossus_chestplate.desc.shift", thresh, bonus)
                    .withStyle(ChatFormatting.GRAY));
        }

        return desc;
    }

    @Override
    public boolean canApplyTo(ItemStack stack, LootCategory cat, LootRarity rarity) {
        return !cat.isNone() && cat == Apoth.LootCategories.CHESTPLATE;
    }

    @Override
    public Codec<? extends SetAffix> getCodec() { return CODEC; }
}
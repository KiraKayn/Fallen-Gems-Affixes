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
import net.minecraft.world.item.ItemStack;
import org.apache.commons.lang3.mutable.MutableFloat;

public class ColossusLeggingsAffix extends SetAffix {
    public static final Codec<ColossusLeggingsAffix> CODEC = RecordCodecBuilder.create(inst -> inst.group(
            SetAffixBase.CODEC.fieldOf("base").forGetter(a -> a.base),
            Codec.FLOAT.fieldOf("base_shockwave_damage").forGetter(a -> a.baseShockwaveDamage),
            Codec.FLOAT.fieldOf("damage_scale_fraction").forGetter(a -> a.damageScaleFraction),
            Codec.FLOAT.fieldOf("shockwave_radius").forGetter(a -> a.shockwaveRadius),
            Codec.FLOAT.fieldOf("max_orb_radius_multiplier").forGetter(a -> a.maxOrbRadiusMultiplier),
            Codec.FLOAT.fieldOf("max_orb_damage_multiplier").forGetter(a -> a.maxOrbDamageMultiplier)
    ).apply(inst, ColossusLeggingsAffix::new));

    private final float baseShockwaveDamage;
    private final float damageScaleFraction;
    private final float shockwaveRadius;
    private final float maxOrbRadiusMultiplier;
    private final float maxOrbDamageMultiplier;

    public ColossusLeggingsAffix(SetAffixBase base, float baseShockwaveDamage, float damageScaleFraction,
                                 float shockwaveRadius, float maxOrbRadiusMultiplier, float maxOrbDamageMultiplier) {
        super(base);
        this.baseShockwaveDamage = baseShockwaveDamage;
        this.damageScaleFraction = damageScaleFraction;
        this.shockwaveRadius = shockwaveRadius;
        this.maxOrbRadiusMultiplier = maxOrbRadiusMultiplier;
        this.maxOrbDamageMultiplier = maxOrbDamageMultiplier;
    }

    @Override
    public void doPostApplyResourceCallback(SetAffixInstance setAffixInstance, SetBonusInstance bonusInstance, ResourceInstance resInst) {
        MutableFloat storedDamage = new MutableFloat(0f);
        resInst.addOnHurtCallback((r, ds, damage, flag) -> {
            storedDamage.add(damage);
            return damage;
        });
        resInst.addConsumeValueCallback((r, i, from) -> {
            float accum = storedDamage.getValue();
            float damage = baseShockwaveDamage + accum * damageScaleFraction;
            double radius = shockwaveRadius;

            boolean isMaxOrbs = r.isMax();
            if (isMaxOrbs) {
                damage *= maxOrbDamageMultiplier;
                radius *= maxOrbRadiusMultiplier;
            }
            r.aoe(r.getOwner().getBoundingBox(), r.getOwner().level(), damage, radius, isMaxOrbs);
            if (r.current() - i <= 0 || r.getOwner().isDeadOrDying()) {
                storedDamage.setValue(0f);
            }
            return r.current();
        });
    }

    @Override
    public ResourceLocation getTypeId() { return FallenGemsAffixes.id("colossus_leggings"); }

    @Override
    public MutableComponent getDescription(SetAffixInstance instance) {
        MutableComponent desc = Component.translatable("set_affix.fallen_gems_affixes.colossus_leggings.desc")
                .withStyle(ChatFormatting.YELLOW);

        if (isShiftDown()) {
            Component base = Component.literal(MiscUtil.fmt(baseShockwaveDamage)).withStyle(ChatFormatting.DARK_RED);
            Component scale = Component.literal(MiscUtil.fmt(damageScaleFraction * 100f) + "%").withStyle(ChatFormatting.DARK_RED);
            Component dmgMult = Component.literal(MiscUtil.fmt(maxOrbDamageMultiplier) + "x").withStyle(ChatFormatting.DARK_RED);
            Component radiusMult = Component.literal(MiscUtil.fmt(maxOrbRadiusMultiplier) + "x").withStyle(ChatFormatting.DARK_RED);
            desc.append(Component.translatable("set_affix.fallen_gems_affixes.colossus_leggings.desc.shift",
                    base, scale, dmgMult, radiusMult).withStyle(ChatFormatting.GRAY));
        }

        return desc;
    }

    @Override
    public boolean canApplyTo(ItemStack stack, LootCategory cat, LootRarity rarity) {
        return !cat.isNone() && cat == Apoth.LootCategories.LEGGINGS;
    }
    @Override
    public Codec<? extends SetAffix> getCodec() { return CODEC; }
}
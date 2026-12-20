package net.kayn.fallen_gems_affixes.adventure.set.set_affix.trickster;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.shadowsoffire.apotheosis.Apoth;
import dev.shadowsoffire.apotheosis.loot.LootCategory;
import dev.shadowsoffire.apotheosis.loot.LootRarity;
import net.kayn.fallen_gems_affixes.FallenGemsAffixes;
import net.kayn.fallen_gems_affixes.adventure.set.bonus.BonusResource;
import net.kayn.fallen_gems_affixes.adventure.set.bonus.ResourceInstance;
import net.kayn.fallen_gems_affixes.adventure.set.bonus.SetBonusInstance;
import net.kayn.fallen_gems_affixes.adventure.set.set_affix.SetAffix;
import net.kayn.fallen_gems_affixes.adventure.set.set_affix.SetAffixBase;
import net.kayn.fallen_gems_affixes.adventure.set.set_affix.SetAffixInstance;
import net.kayn.fallen_gems_affixes.loot.CelestialLootCategory;
import net.kayn.fallen_gems_affixes.util.MiscUtil;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;

public class TricksterWeaponAffix extends SetAffix {
    public static final Codec<TricksterWeaponAffix> CODEC = RecordCodecBuilder.create(inst -> inst.group(
            SetAffixBase.CODEC.fieldOf("base").forGetter(a -> a.base),
            Codec.FLOAT.fieldOf("damage_multiplier").forGetter(a -> a.damageMultiplier)
    ).apply(inst, TricksterWeaponAffix::new));

    private final float damageMultiplier;

    public TricksterWeaponAffix(SetAffixBase base, float damageMultiplier) {
        super(base);
        this.damageMultiplier = damageMultiplier;
    }

    @Override
    public ResourceLocation getTypeId() { return FallenGemsAffixes.id("trickster_weapon"); }

    @Override
    public MutableComponent getDescription(SetAffixInstance instance) {
        Component dmgVal = Component.literal(MiscUtil.fmt(damageMultiplier * 100f) + "%").withStyle(ChatFormatting.DARK_RED);

        MutableComponent desc = Component.translatable("set_affix.fallen_gems_affixes.trickster_weapon.desc", dmgVal)
                .withStyle(ChatFormatting.YELLOW);
        int ticks = -100;
        if (this.base.resource().isValid()) ticks = this.base.resource().get().getCooldownTicks(BonusResource.Ability.ATTACK);
        if (isShiftDown()) {
            Component cooldownVal = Component.literal(MiscUtil.fmt(ticks / 20f) + "s").withStyle(ChatFormatting.DARK_RED);
            desc.append(Component.translatable("set_affix.fallen_gems_affixes.trickster_weapon.desc.shift", cooldownVal)
                    .withStyle(ChatFormatting.GRAY));
        }

        return desc;
    }

    @Override
    public void doPostApplyResourceCallback(SetAffixInstance setAffixInstance, SetBonusInstance bonusInstance, ResourceInstance resInst) {
        resInst.addOnHitCallback((r, source, entity, damage, flag) -> {
            if (r.isOnCooldown(BonusResource.Ability.ATTACK)) return damage;
            r.attack(entity, (float) (r.getOwner().getAttributeValue(Attributes.ATTACK_DAMAGE) * damageMultiplier));
            r.startCooldown(BonusResource.Ability.ATTACK);
            return damage;
        });
    }

    @Override
    public boolean canApplyTo(ItemStack stack, LootCategory cat, LootRarity rarity) {
        if (cat.isNone()) return false;
        if (cat == Apoth.LootCategories.MELEE_WEAPON) return true;
        if (FallenGemsAffixes.celestisynthLoaded) {
            return cat == CelestialLootCategory.CELESTIAL_MELEE;
        }
        return false;
    }

    @Override
    public Codec<? extends SetAffix> getCodec() { return CODEC; }
}
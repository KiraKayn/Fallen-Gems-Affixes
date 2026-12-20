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
import net.kayn.fallen_gems_affixes.util.MiscUtil;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.rtxyd.fallen.lib.runtime.forgemod.network.BoundHolder;

public class TricksterChestplateAffix extends SetAffix {
    public static final Codec<TricksterChestplateAffix> CODEC = RecordCodecBuilder.create(inst -> inst.group(
            SetAffixBase.CODEC.fieldOf("base").forGetter(a -> a.base),
            Codec.FLOAT.fieldOf("damage_reduction").forGetter(a -> a.damageReduction)
    ).apply(inst, TricksterChestplateAffix::new));

    private final float damageReduction;

    public TricksterChestplateAffix(SetAffixBase base, float damageReduction) {
        super(base);
        this.damageReduction = damageReduction;
    }

    @Override
    public ResourceLocation getTypeId() { return FallenGemsAffixes.id("trickster_chestplate"); }

    @Override
    public MutableComponent getDescription(SetAffixInstance instance) {
        BoundHolder<BonusResource> resource = this.base.resource();
        int ticks = -100;
        int maxClones = -100;
        if (resource.isValid()) {
            ticks = resource.get().getCooldownTicks(BonusResource.Ability.SPAWN);
            maxClones = (int) resource.get().getMax();
        }
        Component clonesVal = Component.literal(String.valueOf(maxClones)).withStyle(ChatFormatting.DARK_RED);
        Component reductionVal = Component.literal(MiscUtil.fmt(damageReduction * 100f) + "%").withStyle(ChatFormatting.DARK_RED);

        MutableComponent desc = Component.translatable("set_affix.fallen_gems_affixes.trickster_chestplate.desc",
                clonesVal, reductionVal).withStyle(ChatFormatting.YELLOW);

        if (isShiftDown()) {



            Component cooldownVal = Component.literal(MiscUtil.fmt(ticks / 20f) + "s").withStyle(ChatFormatting.DARK_RED);
            desc.append(Component.translatable("set_affix.fallen_gems_affixes.trickster_chestplate.desc.shift", cooldownVal)
                    .withStyle(ChatFormatting.GRAY));
        }

        return desc;
    }

    @Override
    public void doPostApplyResourceCallback(SetAffixInstance setAffixInstance, SetBonusInstance bonusInstance, ResourceInstance resInst) {
        resInst.addOnHurtCallback((r, source, amount, flag) -> {
            amount *= 1.0f - damageReduction;
            if (!r.isOnCooldown(BonusResource.Ability.SPAWN)) {
                int maxClones = (int) r.getMax();
                int toSpawn = (int) Math.max(0, maxClones - r.current());
                if (toSpawn > 0) {
                    r.recover(toSpawn, BonusResource.From.PLAY);
                    r.startCooldown(BonusResource.Ability.SPAWN);
                }
            }
            return amount;
        });
    }

    @Override
    public boolean canApplyTo(ItemStack stack, LootCategory cat, LootRarity rarity) {
        return !cat.isNone() && cat == Apoth.LootCategories.CHESTPLATE;
    }

    @Override
    public Codec<? extends SetAffix> getCodec() { return CODEC; }
}
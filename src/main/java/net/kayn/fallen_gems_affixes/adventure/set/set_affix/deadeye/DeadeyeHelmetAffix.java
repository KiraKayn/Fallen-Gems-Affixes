package net.kayn.fallen_gems_affixes.adventure.set.set_affix.deadeye;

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
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.rtxyd.fallen.lib.util.MutableBoolean;

public class DeadeyeHelmetAffix extends SetAffix {
    public static final Codec<DeadeyeHelmetAffix> CODEC = RecordCodecBuilder.create(inst -> inst.group(
            SetAffixBase.CODEC.fieldOf("base").forGetter(a -> a.base),
            Codec.INT.fieldOf("focus_per_crit").forGetter(a -> a.focusPerCrit),
            Codec.FLOAT.fieldOf("crit_burst_damage_percent").forGetter(a -> a.critBurstDamagePercent),
            Codec.FLOAT.fieldOf("crit_burst_radius").forGetter(a -> a.critBurstRadius)
    ).apply(inst, DeadeyeHelmetAffix::new));

    private final int focusPerCrit;
    private final float critBurstDamagePercent;
    private final float critBurstRadius;

    public DeadeyeHelmetAffix(SetAffixBase base, int focusPerCrit, float critBurstDamagePercent, float critBurstRadius) {
        super(base);
        this.focusPerCrit = focusPerCrit;
        this.critBurstDamagePercent = critBurstDamagePercent;
        this.critBurstRadius = critBurstRadius;
    }

    @Override
    public void doPostApplyResourceCallback(SetAffixInstance setAffixInstance, SetBonusInstance bonusInstance, ResourceInstance resInst) {
        MutableBoolean isInBurst = new MutableBoolean(false);
        resInst.addApothCritFinishedCallback((r, source, target, damage, context) -> {
            if (isInBurst.get()) return damage;
            if (source.getDirectEntity() instanceof AbstractArrow arrow) {
                if (arrow.isCritArrow() || context.getIteration() > 0) {
                    isInBurst.set(true);
                    r.aoe(target.getBoundingBox(), target.level(), damage * critBurstDamagePercent, critBurstRadius, false);
                    isInBurst.set(false);
                }
            }
            return damage;
        });
    }

    @Override
    public ResourceLocation getTypeId() { return FallenGemsAffixes.id("deadeye_helmet"); }

    @Override
    public MutableComponent getDescription(SetAffixInstance instance) {
        Component focusVal = Component.literal(String.valueOf(focusPerCrit)).withStyle(ChatFormatting.DARK_RED);
        Component burstVal = Component.literal(MiscUtil.fmt(critBurstDamagePercent * 100f) + "%").withStyle(ChatFormatting.DARK_RED);

        MutableComponent desc = Component.translatable("set_affix.fallen_gems_affixes.deadeye_helmet.desc", focusVal, burstVal)
                .withStyle(ChatFormatting.YELLOW);

        if (isShiftDown()) {
            Component radiusVal = Component.literal(MiscUtil.fmt(critBurstRadius)).withStyle(ChatFormatting.DARK_RED);
            desc.append(Component.translatable("set_affix.fallen_gems_affixes.deadeye_helmet.desc.shift", radiusVal)
                    .withStyle(ChatFormatting.GRAY));
        }

        return desc;
    }

    @Override
    public boolean canApplyTo(ItemStack stack, LootCategory cat, LootRarity rarity) {
        return !cat.isNone() && cat == Apoth.LootCategories.HELMET;
    }

    @Override
    public Codec<? extends SetAffix> getCodec() { return CODEC; }
}
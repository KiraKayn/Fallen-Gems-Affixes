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
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.ItemStack;

public class DeadeyeBootsAffix extends SetAffix {
    public static final Codec<DeadeyeBootsAffix> CODEC = RecordCodecBuilder.create(inst -> inst.group(
            SetAffixBase.CODEC.fieldOf("base").forGetter(a -> a.base),
            Codec.INT.fieldOf("root_focus_cost").forGetter(a -> a.rootFocusCost),
            Codec.INT.fieldOf("root_duration_ticks").forGetter(a -> a.rootDurationTicks)
    ).apply(inst, DeadeyeBootsAffix::new));

    private final int rootFocusCost;
    private final int rootDurationTicks;

    public DeadeyeBootsAffix(SetAffixBase base, int rootFocusCost, int rootDurationTicks) {
        super(base);
        this.rootFocusCost = rootFocusCost;
        this.rootDurationTicks = rootDurationTicks;
    }

    @Override
    public void doPostApplyResourceCallback(SetAffixInstance setAffixInstance, SetBonusInstance bonusInstance, ResourceInstance resInst) {
        resInst.addOnKnockBackCallback((r, ctx, flag) -> {
            if (r.isMax()) {
                flag.set(true);
            }
        });
        resInst.addOnHitCallback((r, source, target, damage, flag) -> {
            if (r.isMax()) {
                target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, rootDurationTicks, 9, false, false));
                r.consume(rootFocusCost);
            }
            return damage;
        });
    }

    @Override
    public ResourceLocation getTypeId() { return FallenGemsAffixes.id("deadeye_boots"); }

    @Override
    public MutableComponent getDescription(SetAffixInstance instance) {
        MutableComponent desc = Component.translatable("set_affix.fallen_gems_affixes.deadeye_boots.desc")
                .withStyle(ChatFormatting.YELLOW);

        if (isShiftDown()) {
            Component costVal = Component.literal(String.valueOf(rootFocusCost)).withStyle(ChatFormatting.DARK_RED);
            Component durVal  = Component.literal(MiscUtil.fmt(rootDurationTicks / 20f) + "s").withStyle(ChatFormatting.DARK_RED);
            desc.append(Component.translatable("set_affix.fallen_gems_affixes.deadeye_boots.desc.shift", costVal, durVal)
                    .withStyle(ChatFormatting.GRAY));
        }

        return desc;
    }

    @Override
    public boolean canApplyTo(ItemStack stack, LootCategory cat, LootRarity rarity) {
        return !cat.isNone() && cat == Apoth.LootCategories.BOOTS;
    }

    @Override
    public Codec<? extends SetAffix> getCodec() { return CODEC; }
}
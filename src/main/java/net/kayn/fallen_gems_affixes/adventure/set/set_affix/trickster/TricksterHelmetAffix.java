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
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;

public class TricksterHelmetAffix extends SetAffix {
    public static final Codec<TricksterHelmetAffix> CODEC = RecordCodecBuilder.create(inst -> inst.group(
            SetAffixBase.CODEC.fieldOf("base").forGetter(a -> a.base),
            Codec.FLOAT.fieldOf("spawn_chance").forGetter(a -> a.spawnChance),
            Codec.FLOAT.fieldOf("strike_damage_fraction").forGetter(a -> a.entityDamageFraction)
    ).apply(inst, TricksterHelmetAffix::new));

    private final float spawnChance;
    private final float entityDamageFraction;

    public TricksterHelmetAffix(SetAffixBase base, float spawnChance, float entityDamageFraction) {
        super(base);
        this.spawnChance = spawnChance;
        this.entityDamageFraction = entityDamageFraction;
    }

    @Override
    public ResourceLocation getTypeId() { return FallenGemsAffixes.id("trickster_helmet"); }

    @Override
    public MutableComponent getDescription(SetAffixInstance instance) {
        MutableComponent desc = Component.translatable("set_affix.fallen_gems_affixes.trickster_helmet.desc")
                .withStyle(ChatFormatting.YELLOW);

        if (isShiftDown()) {
            Component spawnValue = Component.literal(MiscUtil.fmt(spawnChance * 100f) + "%").withStyle(ChatFormatting.DARK_RED);
            desc.append(Component.translatable("set_affix.fallen_gems_affixes.trickster_helmet.desc.shift", spawnValue)
                    .withStyle(ChatFormatting.GRAY));
        }

        return desc;
    }

    @Override
    public boolean canApplyTo(ItemStack stack, LootCategory cat, LootRarity rarity) {
        return !cat.isNone() && cat == Apoth.LootCategories.HELMET;
    }

    @Override
    public void doPostApplyResourceCallback(SetAffixInstance setAffixInstance, SetBonusInstance bonusInstance, ResourceInstance resInst) {
        resInst.addApothCritFinishedCallback((r, source, entity, damage, context) ->  {
            Entity attacker = source.getEntity();
            if (r.current() > 0) {
                r.attack(entity, damage);
            } else {
                if (attacker.getRandom().nextFloat() < spawnChance) {
                    r.recover(1, BonusResource.From.PLAY);
                }
            }
            return damage;
        });
    }

    @Override
    public Codec<? extends SetAffix> getCodec() { return CODEC; }
}
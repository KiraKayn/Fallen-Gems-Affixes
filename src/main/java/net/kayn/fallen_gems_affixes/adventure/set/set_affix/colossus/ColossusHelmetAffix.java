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
import net.rtxyd.fallen.lib.util.MutableBoolean;

public class ColossusHelmetAffix extends SetAffix {
    public static final Codec<ColossusHelmetAffix> CODEC = RecordCodecBuilder.create(inst -> inst.group(
            SetAffixBase.CODEC.fieldOf("base").forGetter(a -> a.base),
            Codec.FLOAT.fieldOf("shockwave_base_damage").forGetter(a -> a.shockwaveBaseDamage),
            Codec.FLOAT.fieldOf("shockwave_damage_per_orb").forGetter(a -> a.shockwaveDamagePerOrb),
            Codec.FLOAT.fieldOf("shockwave_radius").forGetter(a -> a.shockwaveRadius)
    ).apply(inst, ColossusHelmetAffix::new));

    private final float shockwaveBaseDamage;
    private final float shockwaveDamagePerOrb;
    private final float shockwaveRadius;

    public ColossusHelmetAffix(SetAffixBase base, float shockwaveBaseDamage,
                               float shockwaveDamagePerOrb, float shockwaveRadius) {
        super(base);
        this.shockwaveBaseDamage = shockwaveBaseDamage;
        this.shockwaveDamagePerOrb = shockwaveDamagePerOrb;
        this.shockwaveRadius = shockwaveRadius;
    }

    @Override
    public ResourceLocation getTypeId() { return FallenGemsAffixes.id("colossus_helmet"); }

    @Override
    public MutableComponent getDescription(SetAffixInstance instance) {
        MutableComponent desc = Component.translatable("set_affix.fallen_gems_affixes.colossus_helmet.desc")
                .withStyle(ChatFormatting.YELLOW);

        if (isShiftDown()) {
            Component base = Component.literal(MiscUtil.fmt(shockwaveBaseDamage)).withStyle(ChatFormatting.DARK_RED);
            Component perOrb = Component.literal(MiscUtil.fmt(shockwaveDamagePerOrb)).withStyle(ChatFormatting.DARK_RED);
            Component radius = Component.literal(MiscUtil.fmt(shockwaveRadius)).withStyle(ChatFormatting.DARK_RED);
            desc.append(Component.translatable("set_affix.fallen_gems_affixes.colossus_helmet.desc.shift", base, perOrb, radius)
                    .withStyle(ChatFormatting.GRAY));
        }

        return desc;
    }

    @Override
    public void doPostApplyResourceCallback(SetAffixInstance setAffixInstance, SetBonusInstance bonusInstance, ResourceInstance resInst) {
        MutableBoolean isInShockWave = new MutableBoolean(false);
        resInst.addApothCritFinishedCallback((r, ds, l, d, w) -> {
            if (isInShockWave.get()) return d;
            int resource = (int) r.current();
            if (resource <= 0) return d;
            float damage = shockwaveBaseDamage + shockwaveDamagePerOrb * resource;
            isInShockWave.set(true);
            try {
                r.consume(1);
                r.aoe(l.getBoundingBox(), l.level(), damage, shockwaveRadius, false);
            } finally {
                isInShockWave.set(false);
            }
            return d;
        });
    }

    @Override
    public boolean canApplyTo(ItemStack stack, LootCategory cat, LootRarity rarity) {
        return !cat.isNone() && cat == Apoth.LootCategories.HELMET;
    }

    @Override
    public Codec<? extends SetAffix> getCodec() { return CODEC; }
}
package net.kayn.fallen_gems_affixes.adventure.set.set_affix.trickster;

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
import net.kayn.fallen_gems_affixes.entity.ShadowCloneEntity;
import net.kayn.fallen_gems_affixes.util.MiscUtil;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.rtxyd.fallen.lib.util.MutableBoolean;

import java.util.List;

public class TricksterLeggingsAffix extends SetAffix {
    public static final Codec<TricksterLeggingsAffix> CODEC = RecordCodecBuilder.create(inst -> inst.group(
            SetAffixBase.CODEC.fieldOf("base").forGetter(a -> a.base),
            Codec.FLOAT.fieldOf("explosion_multiplier").forGetter(a -> a.explosionMultiplier),
            Codec.FLOAT.fieldOf("radius").forGetter(a -> a.radius)
    ).apply(inst, TricksterLeggingsAffix::new));

    private final float explosionMultiplier;
    private final float radius;

    public TricksterLeggingsAffix(SetAffixBase base, float explosionMultiplier, float radius) {
        super(base);
        this.explosionMultiplier = explosionMultiplier;
        this.radius = radius;
    }

    @Override
    public ResourceLocation getTypeId() { return FallenGemsAffixes.id("trickster_leggings"); }

    @Override
    public MutableComponent getDescription(SetAffixInstance instance) {
        Component dmgVal = Component.literal(MiscUtil.fmt(explosionMultiplier * 100f) + "%").withStyle(ChatFormatting.DARK_RED);

        MutableComponent desc = Component.translatable("set_affix.fallen_gems_affixes.trickster_leggings.desc", dmgVal)
                .withStyle(ChatFormatting.YELLOW);

        if (isShiftDown()) {
            Component radiusVal = Component.literal(MiscUtil.fmt(radius)).withStyle(ChatFormatting.DARK_RED);
            desc.append(Component.translatable("set_affix.fallen_gems_affixes.trickster_leggings.desc.shift", radiusVal)
                    .withStyle(ChatFormatting.GRAY));
        }

        return desc;
    }

    @Override
    public void doPostApplyResourceCallback(SetAffixInstance setAffixInstance, SetBonusInstance bonusInstance, ResourceInstance resInst) {
        resInst.addConsumeEntityCallback(re -> {
            LivingEntity owner = re.getResourceInst().getOwner();
            float damage = (float) (owner.getAttributeValue(Attributes.ATTACK_DAMAGE) * explosionMultiplier);
            re.getResourceInst().aoe(re.getBoundingBox(), re.level(), damage, radius, false);
        });
    }

    @Override
    public boolean canApplyTo(ItemStack stack, LootCategory cat, LootRarity rarity) {
        return !cat.isNone() && cat == Apoth.LootCategories.LEGGINGS;
    }

    @Override
    public Codec<? extends SetAffix> getCodec() { return CODEC; }
}
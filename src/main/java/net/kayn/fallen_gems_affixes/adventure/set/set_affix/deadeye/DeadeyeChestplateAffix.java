package net.kayn.fallen_gems_affixes.adventure.set.set_affix.deadeye;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.shadowsoffire.apotheosis.Apoth;
import dev.shadowsoffire.apotheosis.loot.LootCategory;
import dev.shadowsoffire.apotheosis.loot.LootRarity;
import dev.shadowsoffire.apothic_attributes.api.ALObjects;
import net.kayn.fallen_gems_affixes.Fallen;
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
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.rtxyd.fallen.lib.runtime.forgemod.network.BoundHolder;

public class DeadeyeChestplateAffix extends SetAffix {
    public static final Codec<DeadeyeChestplateAffix> CODEC = RecordCodecBuilder.create(inst -> inst.group(
            SetAffixBase.CODEC.fieldOf("base").forGetter(a -> a.base),Codec.INT.fieldOf("focus_per_hit").forGetter(a -> a.focusPerHit),
            Codec.FLOAT.fieldOf("big_hit_health_threshold").forGetter(a -> a.bigHitHealthThreshold),
            Codec.INT.fieldOf("big_hit_bonus_focus").forGetter(a -> a.bigHitBonusFocus),
            Codec.FLOAT.fieldOf("arrow_damage_per_focus").forGetter(a -> a.arrowDamagePerFocus),
            Codec.INT.fieldOf("focus_decay_delay_ticks").forGetter(a -> a.focusDecayDelayTicks)
    ).apply(inst, DeadeyeChestplateAffix::new));

    private final int focusPerHit;
    private final float bigHitHealthThreshold;
    private final int bigHitBonusFocus;
    private final float arrowDamagePerFocus;
    private final int focusDecayDelayTicks;

    public DeadeyeChestplateAffix(SetAffixBase base, int focusPerHit, float bigHitHealthThreshold, int bigHitBonusFocus,
                                  float arrowDamagePerFocus, int focusDecayDelayTicks) {
        super(base);
        this.focusPerHit = focusPerHit;
        this.bigHitHealthThreshold = bigHitHealthThreshold;
        this.bigHitBonusFocus = bigHitBonusFocus;
        this.arrowDamagePerFocus = arrowDamagePerFocus;
        this.focusDecayDelayTicks = focusDecayDelayTicks;
    }

    private static final ResourceLocation ARROW_DAMAGE_MODIFIER_ID = FallenGemsAffixes.id("deadeye_arrow_damage");

    @Override
    public void doPostApplyResourceCallback(SetAffixInstance setAffixInstance, SetBonusInstance bonusInstance, ResourceInstance resInst) {
        resInst.addResourceTickCallback(r -> {
            if (r.current() > 0) {
                if (r.getOwner().level().getGameTime() - r.getOwner().getData(Fallen.AttachmentTypes.DEADEYE_DATA).getLastAction() >= focusDecayDelayTicks) {
                    r.consume(1, BonusResource.From.DECAY);
                }
            }
        });
        resInst.addOnHitCallback((r, source, target, damage, flag) -> {
            if (source.getDirectEntity() instanceof AbstractArrow) {
                int gain = focusPerHit;
                if (damage >= target.getMaxHealth() * bigHitHealthThreshold) gain += bigHitBonusFocus;
                r.recover(gain);
            }
            return damage;
        });
        resInst.addResourceTickCallback(this::updateEffects);
        resInst.addResetCallback(this::removeEffects);
    }

    private void updateEffects(ResourceInstance instance) {
        if (!instance.isStateChanged()) return;
        LivingEntity entity = instance.getOwner();
        AttributeInstance dmgAttr = entity.getAttribute(ALObjects.Attributes.ARROW_DAMAGE);
        if (dmgAttr != null) {
            dmgAttr.removeModifier(ARROW_DAMAGE_MODIFIER_ID);
            double dmgBonus = instance.current() * arrowDamagePerFocus;
            dmgAttr.addTransientModifier(new AttributeModifier(ARROW_DAMAGE_MODIFIER_ID,
                    dmgBonus, AttributeModifier.Operation.ADD_MULTIPLIED_BASE));
        }
    }

    private void removeEffects(ResourceInstance instance) {
        LivingEntity entity = instance.getOwner();
        AttributeInstance dmgAttr = entity.getAttribute(ALObjects.Attributes.ARROW_DAMAGE);
        if (dmgAttr != null) {
            dmgAttr.removeModifier(ARROW_DAMAGE_MODIFIER_ID);
        }
    }

    @Override
    public ResourceLocation getTypeId() { return FallenGemsAffixes.id("deadeye_chestplate"); }

    @Override
    public MutableComponent getDescription(SetAffixInstance instance) {
        BoundHolder<BonusResource> resource = this.getBase().resource();

        Component focusVal = Component.literal(String.valueOf(focusPerHit)).withStyle(ChatFormatting.DARK_RED);
        Component dmgVal   = Component.literal(MiscUtil.fmt(arrowDamagePerFocus * 100f) + "%").withStyle(ChatFormatting.DARK_RED);

        MutableComponent desc = Component.translatable("set_affix.fallen_gems_affixes.deadeye_chestplate.desc",
                focusVal, dmgVal, resource.isValid() ? resource.get().getMax() : 0).withStyle(ChatFormatting.YELLOW);

        if (isShiftDown()) {
            Component thresholdVal = Component.literal(MiscUtil.fmt(bigHitHealthThreshold * 100f) + "%").withStyle(ChatFormatting.DARK_RED);
            Component bonusVal     = Component.literal(String.valueOf(bigHitBonusFocus)).withStyle(ChatFormatting.DARK_RED);
            Component decayVal     = Component.literal(MiscUtil.fmt(focusDecayDelayTicks / 20f) + "s").withStyle(ChatFormatting.DARK_RED);
            desc.append(Component.translatable("set_affix.fallen_gems_affixes.deadeye_chestplate.desc.shift",
                    thresholdVal, bonusVal, decayVal).withStyle(ChatFormatting.GRAY));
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
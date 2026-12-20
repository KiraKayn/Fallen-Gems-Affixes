package net.kayn.fallen_gems_affixes.adventure.set.set_affix.deadeye;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.shadowsoffire.apotheosis.Apoth;
import dev.shadowsoffire.apotheosis.loot.LootCategory;
import dev.shadowsoffire.apotheosis.loot.LootRarity;
import dev.shadowsoffire.apothic_attributes.api.ALObjects;
import net.kayn.fallen_gems_affixes.FallenGemsAffixes;
import net.kayn.fallen_gems_affixes.adventure.set.bonus.ResourceInstance;
import net.kayn.fallen_gems_affixes.adventure.set.bonus.SetBonusHelper;
import net.kayn.fallen_gems_affixes.adventure.set.bonus.SetBonusInstance;
import net.kayn.fallen_gems_affixes.adventure.set.bonus.extra_data.DeadeyeData;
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
import net.minecraft.world.phys.HitResult;
import net.rtxyd.fallen.lib.util.MutableInteger;
import net.rtxyd.fallen.lib.util.MutableLong;

public class DeadeyeLeggingsAffix extends SetAffix {
    public static final Codec<DeadeyeLeggingsAffix> CODEC = RecordCodecBuilder.create(inst -> inst.group(
            SetAffixBase.CODEC.fieldOf("base").forGetter(a -> a.base),
            Codec.FLOAT.fieldOf("crit_damage_per_stack").forGetter(a -> a.critDamagePerStack),
            Codec.INT.fieldOf("max_stacks").forGetter(a -> a.maxStacks),
            Codec.INT.fieldOf("stack_reset_delay_ticks").forGetter(a -> a.stackResetDelayTicks),
            Codec.FLOAT.fieldOf("consume_bonus_per_stack").forGetter(a -> a.consumeBonusPerStack)
    ).apply(inst, DeadeyeLeggingsAffix::new));

    private final float critDamagePerStack;
    private final int maxStacks;
    private final int stackResetDelayTicks;
    private final float consumeBonusPerStack;

    public DeadeyeLeggingsAffix(SetAffixBase base, float critDamagePerStack, int maxStacks, int stackResetDelayTicks,
                                float consumeBonusPerStack) {
        super(base);
        this.critDamagePerStack = critDamagePerStack;
        this.maxStacks = maxStacks;
        this.stackResetDelayTicks = stackResetDelayTicks;
        this.consumeBonusPerStack = consumeBonusPerStack;
    }


    private static final ResourceLocation CRIT_DAMAGE_MODIFIER_ID = FallenGemsAffixes.id("deadeye_crit_stacks");

    @Override
    public void doPostApplyResourceCallback(SetAffixInstance setAffixInstance, SetBonusInstance bonusInstance, ResourceInstance resInst) {
        MutableInteger stacks = new MutableInteger(0);
        MutableLong stackLastHit = new MutableLong(-1);
        resInst.addConsumeValueCallback((res, value, from) -> {
            if (value > 0) {
                DeadeyeData data = SetBonusHelper.getDeadeyeData(res.getOwner(), true);
                data.setDamageBoost(1.0F + stacks.get() * consumeBonusPerStack);
                data.setStacks(0);
            }
            return value;
        });
        resInst.addOnHitCallback((res, source, target, damage, flag) -> {
            if (source.getDirectEntity() instanceof AbstractArrow) {
                DeadeyeData data = SetBonusHelper.getDeadeyeData(res.getOwner(), true);
                data.setStacks(Math.min(maxStacks, data.getStacks() + 1));
                long now = target.level().getGameTime();
                data.setStackHit(now);
                if (stacks.get() > 0 && now - stackLastHit.get() >= stackResetDelayTicks) {
                    stacks.set(0);
                }
            }
            return damage;
        });
        resInst.addResourceTickCallback(r -> {
            LivingEntity entity = r.getOwner();
            AttributeInstance attr = entity.getAttribute(ALObjects.Attributes.CRIT_DAMAGE);
            if (attr == null) return;
            DeadeyeData data = SetBonusHelper.getDeadeyeData(entity, true);
            attr.removeModifier(CRIT_DAMAGE_MODIFIER_ID);
            if (data.getStacks() > 0) {
                attr.addTransientModifier(new AttributeModifier(CRIT_DAMAGE_MODIFIER_ID,
                        data.getStacks() * critDamagePerStack, AttributeModifier.Operation.ADD_MULTIPLIED_BASE));
            }
        });
        resInst.addOnProjectileImpact((r, projectile, result, flag) -> {
            if (result.getType() != HitResult.Type.BLOCK) return;
            stacks.set(0);
        });
    }

    @Override
    public ResourceLocation getTypeId() { return FallenGemsAffixes.id("deadeye_leggings"); }

    @Override
    public MutableComponent getDescription(SetAffixInstance instance) {
        Component critVal = Component.literal(MiscUtil.fmt(critDamagePerStack * 100f) + "%").withStyle(ChatFormatting.DARK_RED);

        MutableComponent desc = Component.translatable("set_affix.fallen_gems_affixes.deadeye_leggings.desc", critVal)
                .withStyle(ChatFormatting.YELLOW);

        if (isShiftDown()) {
            Component stacksVal = Component.literal(String.valueOf(maxStacks)).withStyle(ChatFormatting.DARK_RED);
            Component resetVal  = Component.literal(MiscUtil.fmt(stackResetDelayTicks / 20f) + "s").withStyle(ChatFormatting.DARK_RED);
            desc.append(Component.translatable("set_affix.fallen_gems_affixes.deadeye_leggings.desc.shift",
                    stacksVal, resetVal).withStyle(ChatFormatting.GRAY));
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
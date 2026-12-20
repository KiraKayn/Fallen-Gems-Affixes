package net.kayn.fallen_gems_affixes.compat.iss;

import dev.shadowsoffire.apotheosis.affix.AffixHelper;
import io.redspace.ironsspellbooks.api.events.ChangeManaEvent;
import io.redspace.ironsspellbooks.api.events.SpellDamageEvent;
import io.redspace.ironsspellbooks.api.events.SpellHealEvent;
import io.redspace.ironsspellbooks.api.events.SpellOnCastEvent;
import io.redspace.ironsspellbooks.api.magic.MagicData;
import io.redspace.ironsspellbooks.api.registry.SpellRegistry;
import io.redspace.ironsspellbooks.api.spells.AbstractSpell;
import io.redspace.ironsspellbooks.api.spells.CastSource;
import io.redspace.ironsspellbooks.api.spells.SpellData;
import io.redspace.ironsspellbooks.damage.SpellDamageSource;
import net.kayn.fallen_gems_affixes.adventure.affix.*;
import net.kayn.fallen_gems_affixes.event.handlers.SpellEchoHandler;
import net.kayn.fallen_gems_affixes.util.SpellCastUtil;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;

import static net.kayn.fallen_gems_affixes.util.SpellCastUtil.isCurrentlyTriggering;

public class SpellEvents {

    @SubscribeEvent
    public void onSpellCast(SpellOnCastEvent event) {
        LivingEntity caster = event.getEntity();
        if (caster.level().isClientSide()) return;
        if (isCurrentlyTriggering(caster)) return;
        if (event.getCastSource() == CastSource.COMMAND) return;

        AbstractSpell castedSpell = SpellRegistry.getSpell(ResourceLocation.parse(event.getSpellId()));

        for (ItemStack stack : caster.getAllSlots()) {
            AffixHelper.streamAffixes(stack).forEach(inst -> {
                if (inst.affix().get() instanceof CooldownResetAffix affix) {
                    affix.onSpellCast(caster, event.getSpellId(), inst.getRarity(), inst.level());
                } else if (inst.affix().get() instanceof ChainCastAffix affix) {
                    boolean isTargetMode = affix.target.filter(t -> t == SpellCastAffix.TargetType.TARGET).isPresent();
                    if (!isTargetMode) {
                        affix.onSpellCast(caster, event.getSpellId(), caster, inst.getRarity());
                    }
                }
            });
        }

        if (castedSpell != null) {
            SpellEchoHandler.handle(caster, castedSpell, event.getSpellLevel(), caster);
        }
    }

    @SubscribeEvent
    public void onSpellDamage(SpellDamageEvent event) {
        LivingEntity target = event.getEntity();
        if (target.level().isClientSide) return;

        SpellDamageSource source = event.getSpellDamageSource();
        Entity entity = source.getEntity();
        if (!(entity instanceof LivingEntity caster)) return;

        if (!SpellCastUtil.isCurrentlyTriggering(caster)) {
            SpellCastUtil.setLastTarget(caster, target.getUUID());
        }

        for (ItemStack stack : caster.getAllSlots()) {
            SpellCastUtil.applyAllEffects(stack, caster, target);
        }
        SpellCastUtil.triggerCurio.accept(caster, target);

        if (SpellCastUtil.isCurrentlyTriggering(caster)) return;

        final String castSpellId = source.spell().getSpellId();

        for (ItemStack stack : caster.getAllSlots()) {
            if (stack.isEmpty()) continue;

            AffixHelper.streamAffixes(stack).forEach(inst -> {
                if (!inst.isValid()) return;
                var affix = inst.affix().get();
                var rarity = inst.getRarity();
                float affixLevel = inst.level();

                if (affix instanceof SpellEffectAffix effectAffix) {
                    if (effectAffix.target == SpellEffectAffix.Target.SPELL_DAMAGE_TARGET) {
                        effectAffix.applyEffect(target, rarity, affixLevel);
                    } else if (effectAffix.target == SpellEffectAffix.Target.SPELL_DAMAGE_SELF) {
                        effectAffix.applyEffect(caster, rarity, affixLevel);
                    }
                } else if (affix instanceof SpellCastAffix castAffix && castAffix.trigger == SpellCastAffix.TriggerType.SPELL_DAMAGE) {
                    LivingEntity actualTarget = SpellCastUtil.getSpellTarget(castAffix.target, caster, target);
                    castAffix.triggerSpell(caster, actualTarget, rarity, (int) affixLevel);
                } else if (affix instanceof ChainCastAffix chainCastAffix) {
                    boolean isTargetMode = chainCastAffix.target.filter(t -> t == SpellCastAffix.TargetType.TARGET).isPresent();
                    if (isTargetMode) chainCastAffix.onSpellCast(caster, castSpellId, target, rarity);
                } else if (affix instanceof SpellFocusAffix focusAffix) {
                    float mult = focusAffix.onSpellDamage(caster, target, castSpellId, rarity, affixLevel);
                    event.setAmount(event.getAmount() * mult);
                } else if (affix instanceof ManaDamageAffix manaAffix && caster instanceof Player player) {
                    float mult = manaAffix.getDamageMultiplier(player, rarity, affixLevel);
                    event.setAmount(event.getAmount() * mult);
                }
            });

            SpellCastUtil.checkGemBonus(stack, (gem, bonus) -> {
                if (bonus.target == SpellEffectAffix.Target.SPELL_DAMAGE_TARGET) {
                    bonus.applyEffect(gem, target);
                } else if (bonus.target == SpellEffectAffix.Target.SPELL_DAMAGE_SELF) {
                    bonus.applyEffect(gem, caster);
                }
            });
        }
    }

    @SubscribeEvent
    public void onSpellHeal(SpellHealEvent event) {
        if (event.getEntity().level().isClientSide()) return;

        LivingEntity caster = event.getEntity();
        LivingEntity healTarget = event.getTargetEntity();

        for (ItemStack stack : caster.getAllSlots()) {
            SpellCastUtil.applyAllEffects(stack, caster, healTarget);
        }
        SpellCastUtil.triggerCurio.accept(caster, healTarget);

        if (SpellCastUtil.isCurrentlyTriggering(caster)) return;

        for (ItemStack stack : caster.getAllSlots()) {
            AffixHelper.streamAffixes(stack).forEach(inst -> {
                if (inst.affix().get() instanceof SpellEffectAffix affix) {
                    if (affix.target == SpellEffectAffix.Target.SPELL_HEAL_TARGET) {
                        affix.applyEffect(healTarget, inst.getRarity(), inst.level());
                    } else if (affix.target == SpellEffectAffix.Target.SPELL_HEAL_SELF) {
                        affix.applyEffect(caster, inst.getRarity(), inst.level());
                    }
                } else if (inst.affix().get() instanceof SpellCastAffix affix
                        && affix.trigger == SpellCastAffix.TriggerType.SPELL_HEAL) {
                    LivingEntity actualTarget = SpellCastUtil.getSpellTarget(affix.target, caster, healTarget);
                    affix.triggerSpell(caster, actualTarget, inst.getRarity(), (int) inst.level());
                }
            });

            SpellCastUtil.checkGemBonus(stack, (gem, bonus) -> {
                if (bonus.target == SpellEffectAffix.Target.SPELL_HEAL_TARGET) bonus.applyEffect(gem, healTarget);
                else if (bonus.target == SpellEffectAffix.Target.SPELL_HEAL_SELF) bonus.applyEffect(gem, caster);
            });
        }
    }

    @SubscribeEvent(priority = EventPriority.NORMAL)
    public void onChangeMana_Cost(ChangeManaEvent event) {
        if (event.getEntity().level().isClientSide()) return;
        if (event.getNewMana() >= event.getOldMana()) return;

        Player player = event.getEntity();
        MagicData magicData = event.getMagicData();
        SpellData castingSpell = magicData.getCastingSpell();
        if (castingSpell == null || castingSpell.getSpell() == null) return;

        ItemStack mainHand = player.getMainHandItem();
        if (mainHand.isEmpty()) return;

        float totalReduction = 0f;
        for (var inst : AffixHelper.getAffixes(mainHand).values()) {
            if (!inst.isValid()) continue;
            if (!(inst.affix().get() instanceof ManaCostAffix affix)) continue;
            totalReduction += affix.getReductionPercent(inst.getRarity(), inst.level());
        }
        if (totalReduction <= 0f) return;

        totalReduction = Math.min(totalReduction, 0.9f);
        float manaCost = event.getOldMana() - event.getNewMana();
        float reducedCost = manaCost * (1f - totalReduction);
        event.setNewMana(event.getOldMana() - reducedCost);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void onChangeMana_Return(ChangeManaEvent event) {
        if (event.getEntity().level().isClientSide()) return;
        if (event.getNewMana() >= event.getOldMana()) return;

        Player player = event.getEntity();
        MagicData magicData = event.getMagicData();
        SpellData castingSpell = magicData.getCastingSpell();
        if (castingSpell == null || castingSpell.getSpell() == null) return;

        ItemStack mainHand = player.getMainHandItem();
        if (mainHand.isEmpty()) return;
        float actualCost = event.getOldMana() - event.getNewMana();
        if (actualCost <= 0f) return;

        float totalReturn = 0f;
        for (var inst : AffixHelper.getAffixes(mainHand).values()) {
            if (!inst.isValid()) continue;
            if (!(inst.affix().get() instanceof ManaReturnAffix affix)) continue;
            float chance = affix.getChance(inst.getRarity(), inst.level());
            if (player.getRandom().nextFloat() < chance) {
                totalReturn += actualCost * affix.getReturnPercent(inst.getRarity(), inst.level());
            }
        }
        if (totalReturn <= 0f) return;

        event.setNewMana(Math.min(event.getNewMana() + totalReturn, event.getOldMana()));
    }

}

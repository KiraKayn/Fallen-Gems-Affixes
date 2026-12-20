package net.kayn.fallen_gems_affixes.event;

import dev.shadowsoffire.apotheosis.event.CanSocketGemEvent;
import dev.shadowsoffire.apotheosis.event.GetItemSocketsEvent;
import dev.shadowsoffire.apotheosis.event.ItemSocketingEvent;
import net.kayn.fallen_gems_affixes.Fallen;
import net.kayn.fallen_gems_affixes.adventure.affix.special.AfflictedAffix;
import net.kayn.fallen_gems_affixes.adventure.entity.EntityAffixHelper;
import net.kayn.fallen_gems_affixes.adventure.entity.EntityAffixInstance;
import net.kayn.fallen_gems_affixes.adventure.entity.affix.special.ColossusAffix;
import net.kayn.fallen_gems_affixes.adventure.set.bonus.*;
import net.kayn.fallen_gems_affixes.adventure.set.set_affix.SetAffix;
import net.kayn.fallen_gems_affixes.adventure.socket.type.CatalystSocketHelper;
import net.kayn.fallen_gems_affixes.attachment.augment.AugmentHelper;
import net.kayn.fallen_gems_affixes.attachment.augment.AugmentInstance;
import net.kayn.fallen_gems_affixes.attachment.augment.AugmentMeta;
import net.kayn.fallen_gems_affixes.attachment.augment.LiveAugments;
import net.kayn.fallen_gems_affixes.attachment.permanent_effect_v2.PermanentEffectCapability;
import net.kayn.fallen_gems_affixes.config.ModConfig;
import net.kayn.fallen_gems_affixes.event.handlers.*;
import net.kayn.fallen_gems_affixes.util.DelayedTaskScheduler;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.HitResult;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.AnvilUpdateEvent;
import net.neoforged.neoforge.event.ItemAttributeModifierEvent;
import net.neoforged.neoforge.event.entity.ProjectileImpactEvent;
import net.neoforged.neoforge.event.entity.living.*;
import net.neoforged.neoforge.event.entity.player.ArrowLooseEvent;
import net.neoforged.neoforge.event.entity.player.CriticalHitEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import net.rtxyd.fallen.lib.runtime.forgemod.addon.apotheosis.event.ApothCritFinishedEvent;
import net.rtxyd.fallen.lib.runtime.forgemod.addon.apotheosis.event.ApothCritIterateEvent;
import net.rtxyd.fallen.lib.runtime.forgemod.addon.apotheosis.event.ApothCritStartEvent;
import net.rtxyd.fallen.lib.runtime.forgemod.addon.minecraft.CombinerResultOnTakeEvent;
import net.rtxyd.fallen.lib.runtime.forgemod.addon.minecraft.mob_effect.EffectsTickEvent;
import net.rtxyd.fallen.lib.runtime.forgemod.network.BoundHolder;
import top.theillusivec4.curios.api.event.CurioChangeEvent;

import java.util.*;

public class ModEvents {

    @SubscribeEvent
    public void onServerStopping(ServerStoppingEvent event) {
        DelayedTaskScheduler.clear();
    }

    @SubscribeEvent
    public void computeEntityAffixesTick(EntityTickEvent.Post event) {
        Entity e = event.getEntity();
        if (e.level().isClientSide()) return;
        if (!(e instanceof LivingEntity entity)) return;
        if (EntityAffixHelper.hasAffixes(entity)) {
            for (EntityAffixInstance r : EntityAffixHelper.getAffixes(entity).values()) {
                int interval = r.getTickInterval();
                if (interval <= 0 || entity.tickCount % interval != 0) continue;
                r.onTick();
            }
        }
        // this must be invoked each tick.
        EntitySetBonusFullData fullData = SetBonusHelper.getEntitySetBonuses(entity);
        if (fullData.isEmpty()) return;
        fullData.resources().forEach(a -> a.getValue().tick());
    }



    // -----
    // Player events
    // ----
    @SubscribeEvent
    public void onPlayerLogin(PlayerEvent.PlayerLoggedInEvent event) {
        AfflictedAffix.updateState(event.getEntity());
        PermanentEffectEventsHandler.clearAndSync(event.getEntity());
    }


    // ----
    // Permanent effect
    // ----
    @SubscribeEvent
    public void onPlayerClone(PlayerEvent.Clone event) {
        if (!event.isWasDeath()) {
            PermanentEffectCapability.clearEffects(event.getEntity());
        }
    }

    @SubscribeEvent
    public void onEquipmentChange(LivingEquipmentChangeEvent event) {
        // refresh afflicted
        AfflictedAffix.onEquipmentChanged(event.getEntity(), event.getFrom());
        SetBonusEventsHandler.updateOnEquipmentChange(event.getEntity(), event.getFrom(), event.getTo());
        PermanentEffectEventsHandler.onEntityEquipmentChange(event.getEntity(), event.getFrom(), event.getTo(), event.getSlot());
    }

    @SubscribeEvent
    public void onCurioEquipmentChange(CurioChangeEvent event) {
        PermanentEffectEventsHandler.onEntityCurioChange(event.getEntity(), event.getFrom(), event.getTo(), event.getIdentifier());
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST, receiveCanceled = true)
    public void onEffectRemoveHighest(MobEffectEvent.Remove event) {
        if (!PermanentEffectEventsHandler.shouldEffectRemove(event.getEntity(), event.getEffect())) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public void onEffectsTick(EffectsTickEvent.Pre event) {
        PermanentEffectEventsHandler.tickPermanentEffects(event.getEntity());
    }


    // -----
    // Mob Effects events
    // ----
    @SubscribeEvent
    public void onEffectApplicable(MobEffectEvent.Applicable event) {
        if (SetBonusHelper.isUnstoppable(event.getEntity()) && event.getEffectInstance().getEffect().value().getCategory() == MobEffectCategory.HARMFUL) {
            event.setResult(MobEffectEvent.Applicable.Result.DO_NOT_APPLY);
        }
    }

    @SubscribeEvent
    public void onEffectAdded(MobEffectEvent.Added event) {
        // trigger afflicted alone, since we don't have better way to integrate it
        AfflictedAffix.onEffectAdded(event.getEntity(), event.getEffectInstance());
    }

    @SubscribeEvent
    public void onEffectRemoved(MobEffectEvent.Remove event) {
        // trigger afflicted alone, since we don't have better way to integrate it
        AfflictedAffix.onEffectRemoved(event.getEntity(), event.getEffect());
    }


    // -----
    // Arrow, bow events
    // ------
    @SubscribeEvent
    public void onArrowLoose(ArrowLooseEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer serverPlayer)) return;
        BowEventsHandler.tryTriggerMultiShot(serverPlayer, event.getBow(), event.getCharge());
    }

    @SubscribeEvent
    public void onProjectileImpact(ProjectileImpactEvent event) {
        Projectile projectile = event.getProjectile();
        if (!(projectile.getOwner() instanceof LivingEntity entity)) return;
        if (entity.level().isClientSide) return;
        EntitySetBonusFullData fullData = SetBonusHelper.getEntitySetBonuses(entity);
        if (fullData.isEmpty()) return;
        HitResult res = event.getRayTraceResult();
        ResourceCallbacks.CancelFlag flag = new ResourceCallbacks.CancelFlag();
        fullData.resources().forEach(e ->
                e.getValue().onProjectileImpact(projectile, res, flag));
        if (flag.isCanceled()) {
            event.setCanceled(true);
        }
    }


    // -----
    // Living events
    // ----
    /**
     * Dispatch death event to all logics which should trigger on death method,
     * {@link dev.shadowsoffire.apotheosis.affix.Affix}, {@link dev.shadowsoffire.apotheosis.socket.gem.bonus.GemBonus},
     * {@link net.kayn.fallen_gems_affixes.adventure.entity.EntityAffixBehavior}, {@link net.kayn.fallen_gems_affixes.types.augment.IAugment},
     * {@link SetAffix}
     * are concerned for now.
     */
    @SubscribeEvent
    public void dispatchDeathEvent(LivingDeathEvent event) {
        if (!(event.getEntity().level() instanceof ServerLevel level)) return;
        LivingEntity dead = event.getEntity();
        DamageSource source = event.getSource();
        for (ItemStack s : dead.getAllSlots()) {
            DeathEventHandler.triggerAffixes(s, dead, source);
            DeathEventHandler.triggerGems(s, dead, source);
        }
        DeathEventHandler.triggerEntityAffixes(dead, source);
        if (event.getSource().getEntity() instanceof ServerPlayer player) {
            List<ItemStack> items = new ArrayList<>();
            items.addAll(player.getInventory().items);
            items.addAll(player.getInventory().armor);
            items.addAll(player.getInventory().offhand);
            for (ItemStack stack : items) {
                if (!stack.isEmpty()) {
                    LiveAugments augments = AugmentHelper.getAugments(stack);
                    if (!augments.isEmpty()) {
                        for (AugmentInstance inst : augments.instances()) {
                            inst.meta().get().onPlayerKill(event.getSource(), player, dead, stack, inst);
                        }
                    }
                }
            }
        }
        if (dead instanceof Monster mob) {
            DeathEventHandler.tryTriggerUniversalBossDeath(mob);
        }
        if (source.getDirectEntity() instanceof AbstractArrow arrow) {
            BowEventsHandler.tryTriggerChainShot(level, arrow, dead);
        }
        // on kill
        if (source.getEntity() instanceof LivingEntity livingEntity) {
            ResourceCallbacks.CancelFlag flag = new ResourceCallbacks.CancelFlag();
            EntitySetBonusFullData fullDataSec = SetBonusHelper.getEntitySetBonuses(livingEntity);
            if (!fullDataSec.isEmpty()) {
                for (Map.Entry<BoundHolder<BonusResource>, ResourceInstance> entry : fullDataSec.resources()) {
                    entry.getValue().onKill(dead, source, flag);
                }
                if (flag.isCanceled()) {
                    event.setCanceled(true);
                }
            }
        }
        // on death
        EntitySetBonusFullData fullData = SetBonusHelper.getEntitySetBonuses(dead);
        if (!fullData.isEmpty()) {
            ResourceCallbacks.CancelFlag flag = new ResourceCallbacks.CancelFlag();
            for (Map.Entry<BoundHolder<BonusResource>, ResourceInstance> entry : fullData.resources()) {
                entry.getValue().onDeath(source, flag);
            }
            if (flag.isCanceled()) {
                event.setCanceled(true);
            }
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public void dispatchDamageEvent(LivingIncomingDamageEvent event) {
        if (event.getEntity().level().isClientSide) return;
        LivingEntity defender = event.getEntity();
        DamageSource source = event.getSource();
        float amount = EntityAffixesEventsHandler.computeEntityAffixesDamage(defender, source, event.getAmount());
        // on-hit
        ResourceCallbacks.CancelFlag flag = new ResourceCallbacks.CancelFlag();
        if (source.getEntity() instanceof LivingEntity attacker) {
            EntitySetBonusFullData fullDataSec = SetBonusHelper.getEntitySetBonuses(attacker);
            if (!fullDataSec.isEmpty()) {
                for (Map.Entry<BoundHolder<BonusResource>, ResourceInstance> entry : fullDataSec.resources()) {
                    amount = entry.getValue().onHit(source, defender, amount, flag);
                }
            }
            if (SetBonusHelper.isExecuteDamage(source)) {
                defender.setHealth(0.0f);
                defender.die(source);
                event.setCanceled(true);
                return;
            }
            if (flag.isCanceled()) {
                event.setCanceled(true);
                return;
            }
        }
        // on-hurt
        EntitySetBonusFullData fullData = SetBonusHelper.getEntitySetBonuses(defender);
        if (!fullData.isEmpty()) {
            for (Map.Entry<BoundHolder<BonusResource>, ResourceInstance> entry : fullData.resources()) {
                amount = entry.getValue().onHurt(source, amount, flag);
            }
        }
        if (flag.isCanceled()) {
            event.setCanceled(true);
            return;
        }
        event.setAmount(amount);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void triggerExtraDamage(LivingIncomingDamageEvent event) {
        if (event.getEntity().level().isClientSide) return;
        LivingEntity defender = event.getEntity();
        DamageSource source = event.getSource();
        if (!defender.isDeadOrDying()) {
            event.setAmount(MaxHealthDamageHandler.computeDamage(source, defender, event.getAmount()));
        }
        float damage = event.getAmount();
        // trigger afflicted alone, since we don't have better way to integrate it
        if (source.getEntity() instanceof LivingEntity attacker) {
            AfflictedAffix.AfflictedAttach data = AfflictedAffix.getAttach(attacker);
            if (data != null && data.getDamageBonus() > 0.01f) {
                damage *= 1.0f + data.getDamageBonus();
            }
        }
        if (source.getDirectEntity() instanceof AbstractArrow arrow) {
            damage = BowEventsHandler.tryGetChainShotDamage(defender, arrow, damage);
            event.setAmount(damage);
        }
    }

    @SubscribeEvent
    public void onKnockback(LivingKnockBackEvent event) {
        EntitySetBonusFullData fullData = SetBonusHelper.getEntitySetBonuses(event.getEntity());
        if (!fullData.isEmpty()) {
            ResourceCallbacks.CancelFlag flag = new ResourceCallbacks.CancelFlag();
            ResourceCallbacks.KnockBackEventContext ctx =
                    new ResourceCallbacks.KnockBackEventContext(event);
            for (Map.Entry<BoundHolder<BonusResource>, ResourceInstance> entry : fullData.resources()) {
                entry.getValue().onKnockBack(ctx, flag);
            }
            if (flag.isCanceled()) {
                event.setCanceled(true);
            }
        }
    }

    @SubscribeEvent
    public void onShieldBlock(LivingShieldBlockEvent event) {
        LivingEntity owner = event.getEntity();
        EntitySetBonusFullData fullData = SetBonusHelper.getEntitySetBonuses(owner);
        if (fullData.isEmpty()) return;
        var flag = new ResourceCallbacks.CancelFlag();
        var ctx = new ResourceCallbacks.ShieldBlockEventContext(event.shieldDamage(), event.getBlocked(), event.getOriginalBlockedDamage(), event.getOriginalBlock());
        DamageSource source = event.getDamageSource();
        float damage = event.getBlockedDamage();
        for (Map.Entry<BoundHolder<BonusResource>, ResourceInstance> e : fullData.resources()) {
            damage = e.getValue().onShieldBlock(source, damage, ctx, flag);
        }
        if (flag.isCanceled()) {
            event.setCanceled(true);
            return;
        }
        event.setShieldDamage(ctx.getShieldDamage());
        event.setBlocked(ctx.isBlocked());
        event.setBlockedDamage(damage);
    }


    // -----
    // Apoth events
    // ----
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public void apothCritStart(ApothCritStartEvent event) {
        for (EntityAffixInstance affix : EntityAffixHelper.getAffixes(event.getTarget()).values()) {
            if (!affix.onApothCritStart(event.getTarget(), event.getAttacker(), event.getSource(), event.getContext().hasVanillaCrit())) {
                event.setCanceled(true);
                return;
            }
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public void apothCritIterate(ApothCritIterateEvent event) {
        ItemStack stack = event.getAttacker().getMainHandItem();
        LiveAugments augments = AugmentHelper.getAugments(stack);
        for (Map.Entry<BoundHolder<AugmentMeta>, AugmentInstance> entry : augments.entries()) {
            BoundHolder<AugmentMeta> metaHolder = entry.getKey();
            if (metaHolder.isValid()) {
                float critMult = metaHolder.get().onCritIterate(event.getAttacker(), event.getTarget(), entry.getValue(), event.getMultiplier(), event.getContext());
                event.setMultiplier(critMult);
            }
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public void apothCritFinished(ApothCritFinishedEvent event) {
        if (event.getFinalIteration() > 0 || event.hasVanillaCrit()) {
            LivingEntity attacker = event.getSource().getEntity() instanceof LivingEntity le ? le : null;
            if (attacker == null) return;
            float damage = event.getDamage();
            ItemStack stack = attacker.getMainHandItem();
            LiveAugments augments = AugmentHelper.getAugments(stack);
            for (Map.Entry<BoundHolder<AugmentMeta>, AugmentInstance> entry : augments.entries()) {
                BoundHolder<AugmentMeta> metaHolder = entry.getKey();
                if (metaHolder.isValid()) {
                    damage = metaHolder.get().onCritFinish(attacker, event.getTarget(), entry.getValue(), event.getDamage(), event.getContext());
                }
            }
            EntitySetBonusFullData fullData = SetBonusHelper.getEntitySetBonuses(attacker);
            if (fullData.isEmpty()) return;
            for (Map.Entry<BoundHolder<BonusResource>, ResourceInstance> entry : fullData.resources()) {
                damage = entry.getValue().onApothCritFinished(event.getSource(), event.getTarget(), event.getDamage(), event.getContext());
            }
            event.setDamage(damage);
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public void blockVanillaCrit(CriticalHitEvent e) {
        ColossusAffix.blockVanillaCrit(e);
    }

    @SubscribeEvent(priority = EventPriority.LOW)
    public void dispatchModifierEvent(ItemAttributeModifierEvent e) {
        ItemStack stack = e.getItemStack();
        LiveAugments augments = AugmentHelper.getAugments(stack);
        if (augments.isEmpty()) return;
        for (AugmentInstance instance : augments.instances()) {
            instance.meta().get().onItemAttributeModifier(stack, e, instance);
        }
    }


    // -------
    // sockets count
    // ------
    @SubscribeEvent
    public void addSocketsAffix(GetItemSocketsEvent event) {
        ItemStack stack = event.getStack();
        if (stack.isEmpty()) return;
        // This is a hot spot event, don't add heavy logic here.
        // But, if we don't check the LootCategory here,
        // there will be minor extra codes to run, comparing to adding forItem here, it's acceptable
        event.setSockets(event.getSockets() + AdditionalSocketsHandler.getAdditionalSocketsByAffix(stack) + ModConfig.EXTRA_SOCKETS.get());
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void catalystSocket(GetItemSocketsEvent event) {
        if (CatalystSocketHelper.hasCatalystSocket(event.getStack())) {
            event.setSockets(1);
        }
    }

    // -------
    // crafting
    // ------
    @SubscribeEvent
    public void blockSocketing(CanSocketGemEvent event) {
        boolean flag = TieredSocketEventsHandler.test(event.getInputStack(), event.getInputGem());
        event.setCanceled(flag);
    }

    @SubscribeEvent
    public void tieredSocketing(ItemSocketingEvent event) {
        ItemStack output = TieredSocketEventsHandler.modifySocketingOutput(event.getInputGem(), event.getOutput(), event.getInputGem());
        event.setOutput(output);
    }

    @SubscribeEvent
    public void onCombinerResultTake(CombinerResultOnTakeEvent event) {
        ItemStack stack = event.getStack();
        LiveAugments augments = AugmentHelper.getAugments(stack);
        augments.forEach(en -> {
            BoundHolder<AugmentMeta> meta = en.getKey();
            meta.get().onCombinerResultTake(event.getStack(), event.getSlot(), event.getPlayer());
        });
    }

    @SubscribeEvent
    public void onAnvilUpdate(AnvilUpdateEvent event) {
        ItemStack left = event.getLeft();
        ItemStack right = event.getRight();

        if (right.is(Fallen.ModItems.AFFIX_SCROLL.get())) {
            ItemStack output = AffixScrollAnvilHandler.tryApply(left, right);
            event.setOutput(output);
            event.setCost(ModConfig.AFFIX_SCROLL_XP_COST.get());
            event.setMaterialCost(1);
        }
    }
}

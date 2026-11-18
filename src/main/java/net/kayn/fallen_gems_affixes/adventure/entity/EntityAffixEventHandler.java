package net.kayn.fallen_gems_affixes.adventure.entity;

import net.kayn.fallen_gems_affixes.adventure.entity.affix.EntityAffix;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import net.rtxyd.fallen.lib.runtime.forgemod.network.BoundHolder;

import java.util.List;

/**
 * Central event handler for entity-level affixes.
 *
 * <p><b>Standard Affix methods fired here (no per-class changes needed):</b>
 * <ul>
 *   <li>{@code onHurtE}        — damage modification for the defender</li>
 *   <li>{@code getDamageBonusE}— extra damage added by the attacker</li>
 *   <li>{@code doPostAttackE}  — post-attack effects for the attacker</li>
 *   <li>{@code doPostHurtE}    — post-hurt effects for the defender</li>
 * </ul>
 *
 * <p><b>Tick-based logic:</b> Affixes implementing {@link EntityAffixBehavior}
 * have {@link EntityAffixBehavior#tickEntityAffix} called every
 * {@link EntityAffixBehavior#tickInterval()} ticks.
 */
public final class EntityAffixEventHandler {

    private EntityAffixEventHandler() {}

    private static final ThreadLocal<Boolean> PROCESSING = ThreadLocal.withInitial(() -> false);

    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void onLivingHurt(LivingIncomingDamageEvent event) {
        if (PROCESSING.get()) return;
        if (event.getEntity().level().isClientSide()) return;

        PROCESSING.set(true);
        try {
            LivingEntity defender = event.getEntity();
            DamageSource source   = event.getSource();
            Entity attackerEntity = source.getEntity();

            List<EntityAffixInstance> defAffixes = EntityAffixHelper.getAffixes(defender);
            if (!defAffixes.isEmpty()) {
                float amount = event.getAmount();
                for (EntityAffixInstance r : defAffixes) {
                    amount = r.onHurt(source, amount);
                    if (amount <= 0f) {
                        event.setCanceled(true);
                        return;
                    }
                }
                event.setAmount(amount);
            }

            if (attackerEntity instanceof LivingEntity attacker) {
                List<EntityAffixInstance> atkAffixes = EntityAffixHelper.getAffixes(attacker);
                if (!atkAffixes.isEmpty()) {
                    EntityType<?> defType = defender.getType();
                    float bonus = 0f;
                    for (EntityAffixInstance r : atkAffixes) {
                        bonus += r.getDamageBonus(defType);
                        r.doPostAttack(defender);
                    }
                    if (bonus > 0f) event.setAmount(event.getAmount() + bonus);
                }
            }

            for (EntityAffixInstance r : defAffixes) {
                r.doPostHurt(attackerEntity);
            }
        } finally {
            PROCESSING.set(false);
        }
    }

    @SubscribeEvent
    public static void onLivingTick(EntityTickEvent event) {
        Entity e = event.getEntity();
        if (e.level().isClientSide()) return;
        if (!(e instanceof LivingEntity entity)) return;
        if (!EntityAffixHelper.hasAffixes(entity)) return;

        for (EntityAffixInstance r : EntityAffixHelper.getAffixes(entity)) {
            int interval = r.getTickInterval();
            if (interval <= 0 || entity.tickCount % interval != 0) continue;
            r.onTick(entity);
        }
    }

    @SubscribeEvent
    public static void onLivingDeath(LivingDeathEvent event) {
        if (event.getEntity().level().isClientSide()) return;
        LivingEntity entity = event.getEntity();
        for (EntityAffixInstance r : EntityAffixHelper.getAffixes(entity)) {
            r.onDeath(entity, event.getSource(), r.level());
        }
    }

    //combat

//    @SubscribeEvent(priority = EventPriority.HIGH)
//    public static void onLivingHurt(LivingIncomingDamageEvent event) {
//        if (event.getEntity().level().isClientSide()) return;
//
//        LivingEntity defender       = event.getEntity();
//        DamageSource source         = event.getSource();
//        Entity       attackerEntity = source.getEntity();
//
//        //defender
//        List<EntityAffixInstance> defAffixes = EntityAffixHelper.getAffixes(defender);
//        if (!defAffixes.isEmpty()) {
//            float amount = event.getAmount();
//            for (EntityAffixInstance inst : defAffixes) {
//                amount = inst.onHurt(source, amount);
//                if (amount <= 0f) {
//                    event.setCanceled(true);
//                    return;
//                }
//            }
//            event.setAmount(amount);
//        }
//
//        //attacker
//        if (attackerEntity instanceof LivingEntity attacker) {
//            List<EntityAffixInstance> atkAffixes = EntityAffixHelper.getAffixes(attacker);
//            if (!atkAffixes.isEmpty()) {
//                EntityType<?> defMobType  = defender.getType();
//                float   bonusDamage = 0f;
//                for (EntityAffixInstance inst : atkAffixes) {
//                    bonusDamage += inst.getDamageBonus(defMobType);
//                    inst.doPostAttack(defender);
//                }
//                if (bonusDamage > 0f) {
//                    event.setAmount(event.getAmount() + bonusDamage);
//                }
//            }
//        }
//
//        //defender
//        for (EntityAffixInstance inst : defAffixes) {
//            inst.doPostHurt(attackerEntity);
//        }
//    }

    //tick

//    @SubscribeEvent
//    public static void onLivingTick(EntityTickEvent event) {
//        Entity e = event.getEntity();
//        if (e.level().isClientSide()) return;
//        if (!(e instanceof LivingEntity entity)) return;
//        if (!EntityAffixHelper.hasAffixes(entity)) return;
//
//        List<EntityAffixInstance> affixes = EntityAffixHelper.getAffixes(entity);
//        for (EntityAffixInstance inst : affixes) {
//
//            int interval = inst.getTickInterval();
//            if (interval <= 0 || entity.tickCount % interval != 0) continue;
//
//            inst.onTick(entity);
//        }
//    }
}
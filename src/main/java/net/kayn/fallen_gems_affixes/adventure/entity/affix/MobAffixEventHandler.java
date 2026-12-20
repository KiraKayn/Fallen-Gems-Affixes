//package net.kayn.fallen_gems_affixes.adventure.entity.affix;
//
//import net.kayn.fallen_gems_affixes.adventure.entity.EntityAffixHelper;
//import net.kayn.fallen_gems_affixes.adventure.entity.EntityAffixInstance;
//import net.minecraft.world.damagesource.DamageSource;
//import net.minecraft.world.entity.Entity;
//import net.minecraft.world.entity.EntityType;
//import net.minecraft.world.entity.LivingEntity;
//import net.neoforged.bus.api.EventPriority;
//import net.neoforged.bus.api.SubscribeEvent;
//import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
//import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
//import net.neoforged.neoforge.event.tick.EntityTickEvent;
//import net.rtxyd.fallen.lib.runtime.forgemod.network.BoundHolder;
//
//import java.util.List;
//
//public final class MobAffixEventHandler {
//
//    private static final ThreadLocal<Boolean> PROCESSING = ThreadLocal.withInitial(() -> false);
//
//    private MobAffixEventHandler() {}
//
//    @SubscribeEvent(priority = EventPriority.HIGH)
//    public static void onLivingHurt(LivingIncomingDamageEvent event) {
//        if (PROCESSING.get()) return;
//        if (event.getEntity().level().isClientSide()) return;
//
//        PROCESSING.set(true);
//        try {
//            LivingEntity defender = event.getEntity();
//            DamageSource source   = event.getSource();
//            Entity attackerEntity = source.getEntity();
//
//            List<EntityAffixInstance> defAffixes = EntityAffixHelper.getAffixes(defender);
//            if (!defAffixes.isEmpty()) {
//                float amount = event.getAmount();
//                for (EntityAffixInstance r : defAffixes) {
//                    if (!r.isValid()) continue;
//                    amount = r.onHurt(source, amount);
//                    if (amount <= 0f) {
//                        event.setCanceled(true);
//                        return;
//                    }
//                }
//                event.setAmount(amount);
//            }
//
//            if (attackerEntity instanceof LivingEntity attacker) {
//                List<EntityAffixInstance> atkAffixes = EntityAffixHelper.getAffixes(attacker);
//                if (!atkAffixes.isEmpty()) {
//                    EntityType<?> defType = defender.getType();
//                    float bonus = 0f;
//                    for (EntityAffixInstance r : atkAffixes) {
//                        if (!r.isValid()) continue;
//                        bonus += r.getDamageBonus(defType);
//                        r.doPostAttack(defender);
//                    }
//                    if (bonus > 0f) event.setAmount(event.getAmount() + bonus);
//                }
//            }
//
//            for (EntityAffixInstance r : defAffixes) {
//                BoundHolder<? extends EntityAffix> afx = r.affix();
//                if (!afx.isValid()) continue;
//                afx.get().doPostHurtE(defender, attackerEntity, r.level());
//            }
//        } finally {
//            PROCESSING.set(false);
//        }
//    }
//
//    @SubscribeEvent
//    public static void onLivingTick(EntityTickEvent event) {
//        Entity e = event.getEntity();
//        if (e.level().isClientSide()) return;
//        if (!(e instanceof LivingEntity entity)) return;
//        if (!EntityAffixHelper.hasAffixes(entity)) return;
//
//        for (EntityAffixInstance r : EntityAffixHelper.getAffixes(entity)) {
//            if (!r.isValid()) continue;
//            int interval = r.getTickInterval();
//            if (interval <= 0 || entity.tickCount % interval != 0) continue;
//            r.onTick(entity);
//        }
//    }
//
//    @SubscribeEvent
//    public static void onLivingDeath(LivingDeathEvent event) {
//        if (event.getEntity().level().isClientSide()) return;
//        LivingEntity entity = event.getEntity();
//        for (EntityAffixInstance r : EntityAffixHelper.getAffixes(entity)) {
//            BoundHolder<? extends EntityAffix> afx = r.affix();
//            if (!afx.isValid()) continue;
//            afx.get().onDeathE(entity, event.getSource(), r.level());
//        }
//    }
//}
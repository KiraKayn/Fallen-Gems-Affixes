package net.kayn.fallen_gems_affixes.event.handlers;

import net.kayn.fallen_gems_affixes.adventure.entity.EntityAffixBehavior;
import net.kayn.fallen_gems_affixes.adventure.entity.EntityAffixHelper;
import net.kayn.fallen_gems_affixes.adventure.entity.EntityAffixInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.rtxyd.fallen.lib.runtime.forgemod.network.BoundHolder;

import java.util.Map;

public class EntityAffixesEventsHandler {
    private static final ThreadLocal<Boolean> PROCESSING = ThreadLocal.withInitial(() -> false);

    public static float computeEntityAffixesDamage(LivingEntity defender, DamageSource source, float amount) {
        if (PROCESSING.get()) return amount;
        if (defender.level().isClientSide()) return amount;

        PROCESSING.set(true);
        try {
            Entity attackerEntity = source.getEntity();
            if (attackerEntity instanceof LivingEntity attacker) {
                Map<BoundHolder<EntityAffixBehavior>, EntityAffixInstance> atkAffixes = EntityAffixHelper.getAffixes(attacker);
                if (!atkAffixes.isEmpty()) {
                    for (EntityAffixInstance r : atkAffixes.values()) {
                        amount += r.onHit(defender, amount);
                    }
                }
            }
            Map<BoundHolder<EntityAffixBehavior>, EntityAffixInstance> defAffixes = EntityAffixHelper.getAffixes(defender);
            if (!defAffixes.isEmpty()) {
                for (EntityAffixInstance r : defAffixes.values()) {
                    amount = r.onHurt(source, amount);
                    if (amount <= 0f) {
                        return 0;
                    }
                }
            }

            for (EntityAffixInstance r : defAffixes.values()) {
                r.doPostHurt(source);
            }
        } finally {
            PROCESSING.set(false);
        }
        return amount;
    }
}

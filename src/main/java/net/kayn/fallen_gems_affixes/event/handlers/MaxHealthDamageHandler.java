package net.kayn.fallen_gems_affixes.event.handlers;

import net.kayn.fallen_gems_affixes.Fallen;
import net.kayn.fallen_gems_affixes.util.AttributesUtil;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;

public class MaxHealthDamageHandler {

    private static boolean noRecurse = false;

    public static float withMaxHealthDamage(LivingEntity attacker, LivingEntity victim, DamageSource source, float original) {
        if (AttributesUtil.isPhysicalDamage(source)
                && attacker.getAttributes().hasAttribute(Fallen.AAAttributes.MAX_HEALTH_DAMAGE)) {

            double attrValue = attacker.getAttributeValue(Fallen.AAAttributes.MAX_HEALTH_DAMAGE);
            if (attrValue > 0) {
                float extraDamage = (float) (attrValue * victim.getMaxHealth());
                return  original + extraDamage;
            }
        }
        return original;
    }

    public static float computeDamage(DamageSource source, LivingEntity target, float amount) {

        if (noRecurse) return amount;

        noRecurse = true;

        if (source.getDirectEntity() instanceof LivingEntity attacker) {
            amount = MaxHealthDamageHandler.withMaxHealthDamage(attacker, target, source, amount);
        }
        noRecurse = false;
        return amount;
    }
}

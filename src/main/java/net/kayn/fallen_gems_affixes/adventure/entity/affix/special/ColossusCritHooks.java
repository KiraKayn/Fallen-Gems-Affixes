package net.kayn.fallen_gems_affixes.adventure.entity.affix.special;

import dev.shadowsoffire.apothic_attributes.api.ALObjects;
import net.kayn.fallen_gems_affixes.FallenGemsAffixes;
import net.kayn.fallen_gems_affixes.adventure.entity.EntityAffixHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.CriticalHitEvent;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@EventBusSubscriber(modid = FallenGemsAffixes.MOD_ID)
public final class ColossusCritHooks {

    private static final ResourceLocation NO_CRIT_ID = ResourceLocation.fromNamespaceAndPath(FallenGemsAffixes.MOD_ID, "colossus_no_crit");

    private static final AttributeModifier NO_CRIT_MOD = new AttributeModifier(NO_CRIT_ID, -1000.0D, Operation.ADD_VALUE);

    private static final Map<UUID, Integer> SUPPRESSED = new HashMap<>();

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void blockVanillaCrit(CriticalHitEvent e) {
        if (!(e.getTarget() instanceof LivingEntity target)) return;
        if (!hasColossus(target)) return;

        e.setCriticalHit(false);
        e.setDamageMultiplier(1.0F);
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void suppressApothCrit(LivingIncomingDamageEvent e) {
        LivingEntity target = e.getEntity();
        if (!hasColossus(target)) return;
        if (!(e.getSource().getEntity() instanceof LivingEntity attacker)) return;

        AttributeInstance critChance = attacker.getAttribute(ALObjects.Attributes.CRIT_CHANCE);
        if (critChance == null) return;

        UUID id = attacker.getUUID();
        int depth = SUPPRESSED.getOrDefault(id, 0);
        SUPPRESSED.put(id, depth + 1);

        if (depth == 0 && critChance.getModifier(NO_CRIT_ID) == null) {
            critChance.addTransientModifier(NO_CRIT_MOD);
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST, receiveCanceled = true)
    public static void restoreApothCrit(LivingIncomingDamageEvent e) {
        if (!(e.getSource().getEntity() instanceof LivingEntity attacker)) return;

        UUID id = attacker.getUUID();
        Integer depth = SUPPRESSED.get(id);
        if (depth == null) return;

        depth--;
        if (depth <= 0) {
            SUPPRESSED.remove(id);
            AttributeInstance critChance = attacker.getAttribute(ALObjects.Attributes.CRIT_CHANCE);
            if (critChance != null) critChance.removeModifier(NO_CRIT_ID);
        } else {
            SUPPRESSED.put(id, depth);
        }
    }

    private static boolean hasColossus(LivingEntity entity) {
        return EntityAffixHelper.getAffixes(entity).stream()
                .anyMatch(r -> r.affix() instanceof ColossusAffix);
    }

    private ColossusCritHooks() {}
}
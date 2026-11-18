package net.kayn.fallen_gems_affixes.adventure.entity.affix.special;

import net.kayn.fallen_gems_affixes.FallenGemsAffixes;
import net.kayn.fallen_gems_affixes.adventure.entity.EntityAffixHelper;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;

@EventBusSubscriber(modid = FallenGemsAffixes.MOD_ID)
public final class PackLeaderHooks {

    @SubscribeEvent
    public static void onLeaderDeath(LivingDeathEvent event) {
        LivingEntity entity = event.getEntity();
        if (entity.level().isClientSide()) return;
        if (!EntityAffixHelper.hasAffixes(entity)) return;

        boolean isPackLeader = EntityAffixHelper.getAffixes(entity).stream()
                .anyMatch(r -> r.affix() instanceof PackLeaderAffix);

        if (isPackLeader) {
            PackLeaderAffix.onLeaderDeath(entity);
        }
    }

    private PackLeaderHooks() {}
}
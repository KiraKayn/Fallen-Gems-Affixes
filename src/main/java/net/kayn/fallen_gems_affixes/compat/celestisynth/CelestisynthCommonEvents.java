package net.kayn.fallen_gems_affixes.compat.celestisynth;

import net.kayn.fallen_gems_affixes.compat.celestisynth.handlers.RainfallChainArrowHelper;
import net.kayn.fallen_gems_affixes.event.def.SpawnChainArrowEvent;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.neoforged.bus.api.SubscribeEvent;

public class CelestisynthCommonEvents {
    /**
     * Spawns a RainfallArrow if the bow is a Celestisynth Rainfall Serenity (and Celestisynth is loaded),
     * otherwise a vanilla Arrow.
     */
    @SubscribeEvent
    public void replaceChainArrow(SpawnChainArrowEvent event) {
        AbstractArrow arrow = RainfallChainArrowHelper.createRainfallArrow(event.getLevel(), event.getBow(), event.getEntity());
        if (arrow != null) event.replaceArrow(arrow);
    }
}

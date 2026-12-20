package net.kayn.fallen_gems_affixes.compat.celestisynth.handlers;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import org.thecelestialworkshop.celestisynth.common.entity.projectile.RainfallArrow;
import org.thecelestialworkshop.celestisynth.common.item.weapons.RainfallSerenityItem;

public class RainfallChainArrowHelper {


    public static AbstractArrow createRainfallArrow(ServerLevel level, ItemStack bow, LivingEntity entity) {
        if (!(bow.getItem() instanceof RainfallSerenityItem)) return null;
        RainfallArrow arrow = new RainfallArrow(level, entity);
        arrow.setOwner(entity);
        arrow.pickup = AbstractArrow.Pickup.CREATIVE_ONLY;
        arrow.setOrigin(entity.getEyePosition());
        arrow.setImbueQuasar(true);
        arrow.setStrong(true);
        return arrow;
    }
}

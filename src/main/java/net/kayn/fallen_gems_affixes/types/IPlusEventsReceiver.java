package net.kayn.fallen_gems_affixes.types;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;

public interface IPlusEventsReceiver<G> {
    default void onLivingDeath(G inst, LivingEntity entity, DamageSource source) {}
    default void onEffectRemoved() {}
    default void onPlayerLoggedIn() {}
    default void onPlayerLoggedOut() {}
    default void onFinalDamage() {}
    boolean supports(Class<?> clazz);
}

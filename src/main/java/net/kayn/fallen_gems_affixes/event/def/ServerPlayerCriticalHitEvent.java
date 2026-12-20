package net.kayn.fallen_gems_affixes.event.def;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.bus.api.Event;

/**
 * Only trigger on server-side
 */
public class ServerPlayerCriticalHitEvent extends Event {
    private final ServerPlayer player;
    private final LivingEntity target;
    private final float damage;

    public ServerPlayerCriticalHitEvent(ServerPlayer player, LivingEntity target, float damage) {
        this.player = player;
        this.target = target;
        this.damage = damage;
    }

    public ServerPlayer getPlayer() { return player; }
    public LivingEntity getTarget() { return target; }
    public float getDamage() { return damage; }
}
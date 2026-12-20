package net.kayn.fallen_gems_affixes.event.def;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.Event;
import net.neoforged.bus.api.ICancellableEvent;
import org.jetbrains.annotations.Nullable;

public class SpawnChainArrowEvent extends Event implements ICancellableEvent {
    @Nullable private AbstractArrow arrow = null;
    private final LivingEntity entity;
    private final ItemStack bow;
    private final ServerLevel level;

    public SpawnChainArrowEvent(LivingEntity entity, ItemStack bow, ServerLevel level) {
        this.entity = entity;
        this.bow = bow;
        this.level = level;
    }

    public LivingEntity getEntity() {
        return entity;
    }

    public ItemStack getBow() {
        return bow;
    }

    public @Nullable AbstractArrow getArrow() {
        return arrow;
    }
    public void replaceArrow(AbstractArrow arrow) {
        this.arrow = arrow;
    }

    public ServerLevel getLevel() {
        return level;
    }
}

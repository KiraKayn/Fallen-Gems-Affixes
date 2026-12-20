package net.kayn.fallen_gems_affixes.event.def;

import net.kayn.fallen_gems_affixes.entity.ShadowCloneEntity;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.bus.api.Event;
import org.jetbrains.annotations.Nullable;

public class ShadowCloneDeathEvent extends Event {
    private final ShadowCloneEntity clone;

    public ShadowCloneDeathEvent(ShadowCloneEntity clone) {
        this.clone = clone;
    }

    public ShadowCloneEntity getClone() { return clone; }

    @Nullable
    public LivingEntity getOwner() { return clone.getOwner(); }
}
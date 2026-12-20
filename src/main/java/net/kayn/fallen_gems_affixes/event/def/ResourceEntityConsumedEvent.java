package net.kayn.fallen_gems_affixes.event.def;

import net.kayn.fallen_gems_affixes.adventure.set.bonus.resource.actor.IResourceEntity;
import net.neoforged.bus.api.Event;

public class ResourceEntityConsumedEvent extends Event {
    private final IResourceEntity entity;

    public ResourceEntityConsumedEvent(IResourceEntity entity) {
        this.entity = entity;
    }

    public IResourceEntity getEntity() {
        return entity;
    }
}

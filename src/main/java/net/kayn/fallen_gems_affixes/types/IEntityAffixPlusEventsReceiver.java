package net.kayn.fallen_gems_affixes.types;

import net.kayn.fallen_gems_affixes.adventure.entity.EntityAffixInstance;

public interface IEntityAffixPlusEventsReceiver extends IPlusEventsReceiver<EntityAffixInstance> {
    @Override
    default boolean supports(Class<?> clazz) {
        return clazz == EntityAffixInstance.class;
    }
}

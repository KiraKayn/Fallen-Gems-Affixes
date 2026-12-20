package net.kayn.fallen_gems_affixes.types;

import dev.shadowsoffire.apotheosis.affix.AffixInstance;

public interface IAffixPlusEventReceiver extends IPlusEventsReceiver<AffixInstance> {
    @Override
    default boolean supports(Class<?> clazz) {
        return clazz == AffixInstance.class;
    }
}

package net.kayn.fallen_gems_affixes.types;

import dev.shadowsoffire.apotheosis.socket.gem.GemInstance;

public interface IGemPlusEventsReceiver extends IPlusEventsReceiver<GemInstance> {
    @Override
    default boolean supports(Class<?> clazz) {
        return clazz == GemInstance.class;
    }
}

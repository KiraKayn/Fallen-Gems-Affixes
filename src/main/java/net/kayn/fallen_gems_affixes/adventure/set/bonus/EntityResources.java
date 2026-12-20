package net.kayn.fallen_gems_affixes.adventure.set.bonus;

import net.rtxyd.fallen.lib.runtime.forgemod.network.BoundHolder;
import org.jetbrains.annotations.NotNull;

import java.util.Collections;
import java.util.Iterator;
import java.util.Map;

public class EntityResources implements Iterable<Map.Entry<BoundHolder<BonusResource>, ResourceInstance>> {
    public static final EntityResources EMPTY = new EntityResources(Map.of());
    private final Map<BoundHolder<BonusResource>, ResourceInstance> map;

    EntityResources(Map<BoundHolder<BonusResource>, ResourceInstance> map) {
        this.map = map;
    }
    public ResourceInstance getOrEmpty(BoundHolder<BonusResource> key) {
        ResourceInstance inst = map.get(key);
        return inst == null ? ResourceInstance.EMPTY : inst;
    }

    public boolean isEmpty() {
        return map.isEmpty();
    }

    @Override
    public @NotNull Iterator<Map.Entry<BoundHolder<BonusResource>, ResourceInstance>> iterator() {
        return Collections.unmodifiableMap(map).entrySet().iterator();
    }
}

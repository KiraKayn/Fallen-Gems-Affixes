package net.kayn.fallen_gems_affixes.adventure.set.bonus;

import net.kayn.fallen_gems_affixes.adventure.set.bonus.def.SetBonus;
import net.rtxyd.fallen.lib.runtime.forgemod.network.BoundHolder;
import org.jetbrains.annotations.NotNull;

import java.util.Collections;
import java.util.Iterator;
import java.util.Map;

public class EntitySetBonuses implements Iterable<Map.Entry<BoundHolder<SetBonus>, SetBonusInstance>> {
    public static final EntitySetBonuses EMPTY = new EntitySetBonuses(Map.of());
    private final Map<BoundHolder<SetBonus>, SetBonusInstance> map;

    EntitySetBonuses(Map<BoundHolder<SetBonus>, SetBonusInstance> map) {
        this.map = map;
    }
    public SetBonusInstance get(BoundHolder<SetBonus> key) {
        return map.get(key);
    }

    @Override
    public @NotNull Iterator<Map.Entry<BoundHolder<SetBonus>, SetBonusInstance>> iterator() {
        return Collections.unmodifiableMap(map).entrySet().iterator();
    }
}

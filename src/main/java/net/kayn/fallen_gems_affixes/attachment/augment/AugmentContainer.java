package net.kayn.fallen_gems_affixes.attachment.augment;

import net.kayn.fallen_gems_affixes.types.augment.IAugmentContainer;
import net.rtxyd.fallen.lib.runtime.forgemod.network.BoundHolder;

import java.util.*;

public class AugmentContainer implements IAugmentContainer {
    private final Map<BoundHolder<AugmentMeta>, List<AugmentInstance>> augments = new HashMap<>();

    @Override
    public void addAugment(AugmentInstance instance) {
        List<AugmentInstance> list = augments.get(instance.meta());
        if (list != null) {
            list.add(instance);
        }
        else {
            list = new ArrayList<>();
            list.add(instance);
            augments.put(instance.meta(), list);
        }
    }

    @Override
    public boolean removeAugment(BoundHolder<AugmentMeta> augment) {
        return augments.remove(augment) != null;
    }

    @Override
    public boolean removeAugment(AugmentInstance instance) {
        BoundHolder<AugmentMeta> augment = instance.meta();
        List<AugmentInstance> list = augments.get(augment);
        if (list != null) {
            boolean result = list.remove(instance);
            if (list.isEmpty()) {
                removeAugment(augment);
            }
            return result;
        }
        return false;
    }

    @Override
    public boolean hasAugment(BoundHolder<AugmentMeta> augment) {
        return augments.containsKey(augment);
    }

    @Override
    public Map<BoundHolder<AugmentMeta>, List<AugmentInstance>> getAugments() {
        return Collections.unmodifiableMap(augments);
    }
}
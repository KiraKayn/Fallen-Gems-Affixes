package net.kayn.fallen_gems_affixes.types.augment;

import net.kayn.fallen_gems_affixes.attachment.augment.AugmentInstance;
import net.kayn.fallen_gems_affixes.attachment.augment.AugmentMeta;
import net.rtxyd.fallen.lib.runtime.forgemod.network.BoundHolder;

import java.util.List;
import java.util.Map;

public interface IAugmentContainer {
    void addAugment(AugmentInstance instance);

    boolean removeAugment(BoundHolder<AugmentMeta> augment);

    boolean removeAugment(AugmentInstance instance);

    boolean hasAugment(BoundHolder<AugmentMeta> augment);

    Map<BoundHolder<AugmentMeta>, List<AugmentInstance>> getAugments();
}

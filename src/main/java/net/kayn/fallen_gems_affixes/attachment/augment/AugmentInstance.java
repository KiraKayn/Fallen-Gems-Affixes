package net.kayn.fallen_gems_affixes.attachment.augment;

import net.kayn.fallen_gems_affixes.types.augment.IAugmentCompData;
import net.rtxyd.fallen.lib.runtime.forgemod.network.BoundHolder;

public record AugmentInstance(BoundHolder<AugmentMeta> meta, IAugmentCompData compData) {
}
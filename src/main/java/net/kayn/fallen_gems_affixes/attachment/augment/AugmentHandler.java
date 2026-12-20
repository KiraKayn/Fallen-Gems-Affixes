package net.kayn.fallen_gems_affixes.attachment.augment;

import net.kayn.fallen_gems_affixes.types.augment.IAugmentContainer;
import net.kayn.fallen_gems_affixes.types.augment.IAugmentHandler;
import net.rtxyd.fallen.lib.runtime.forgemod.network.BoundHolder;

public record AugmentHandler(IAugmentContainer container) implements IAugmentHandler {

    // Constructor needs a container to manage augments

    @Override
    public void addAugment(AugmentInstance instance) {
        container.addAugment(instance);
    }

    @Override
    public boolean removeAugment(AugmentInstance instance) {
        return container.removeAugment(instance);
    }

    @Override
    public boolean removeAugment(BoundHolder<AugmentMeta> augment) {
        return container.removeAugment(augment);
    }

    @Override
    public boolean hasAugment(BoundHolder<AugmentMeta> augment) {
        return container.hasAugment(augment);
    }
}
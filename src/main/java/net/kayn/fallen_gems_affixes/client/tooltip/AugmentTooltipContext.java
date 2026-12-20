package net.kayn.fallen_gems_affixes.client.tooltip;

import net.kayn.fallen_gems_affixes.attachment.augment.AugmentInstance;
import net.kayn.fallen_gems_affixes.types.augment.IAugmentCompData;
import net.kayn.fallen_gems_affixes.types.augment.IAugmentInnerData;
import net.minecraft.world.item.ItemStack;

public record AugmentTooltipContext(AugmentInstance instance, ItemStack stack) {
    public IAugmentInnerData getInnerData() {
        return instance.meta().get().getInnerData();
    }
    public IAugmentCompData getCompData() {
        return instance.compData();
    }
}

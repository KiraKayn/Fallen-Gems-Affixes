package net.kayn.fallen_gems_affixes.client.tooltip;

import net.kayn.fallen_gems_affixes.attachment.augment.LiveAugments;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.ItemStack;


//Holds data for an Empty Augment slot tooltip.
 //Right now just a marker class, can hold fields later (e.g. number of slots).

public record AugmentTooltipComponent(LiveAugments augments, ItemStack stack, int empty) implements TooltipComponent {
}

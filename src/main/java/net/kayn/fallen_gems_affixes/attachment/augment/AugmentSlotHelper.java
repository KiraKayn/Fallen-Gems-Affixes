package net.kayn.fallen_gems_affixes.attachment.augment;

import net.kayn.fallen_gems_affixes.Fallen;
import net.kayn.fallen_gems_affixes.config.ModConfig;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;

public class AugmentSlotHelper {

    public static int getAugmentSlots(ItemStack stack) {
        return stack.getOrDefault(Fallen.DataComponents.AUGMENT_SLOTS, 0);
    }

    public static void setAugmentSlotsDirect(ItemStack stack, int amount) {
        stack.set(Fallen.DataComponents.AUGMENT_SLOTS, amount);
    }

    public static void setAugmentSlots(ItemStack stack, int amount) {
        int amount1 = Math.min(amount, ModConfig.MAX_AUGMENT_SLOTS.get());
        setAugmentSlotsDirect(stack, amount1);
    }

    public static void addAugmentSlots(ItemStack stack, int amount) {
        int current = getAugmentSlots(stack);
        setAugmentSlots(stack, current + amount);
    }

    public static boolean hasAvailableSlots(ItemStack stack) {
        int current = getAugmentCount(stack);
        int max = getAugmentSlots(stack);
        return current < max;
    }

    @SuppressWarnings("ConstantConditions")
    public static int getAugmentCount(ItemStack stack) {
        return stack.getOrDefault(Fallen.DataComponents.AUGMENTS, LiveAugments.EMPTY).size();
    }

    public static boolean canAddMoreSlots(ItemStack stack) {
        return getAugmentSlots(stack) < ModConfig.MAX_AUGMENT_SLOTS.get();
    }

    public static int getEmptySlots(ItemStack stack) {
        int max = ModConfig.MAX_AUGMENT_SLOTS.get();
        return Mth.clamp(getAugmentSlots(stack) - getAugmentCount(stack), 0, max);
    }
}
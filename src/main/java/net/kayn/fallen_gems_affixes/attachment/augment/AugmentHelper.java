package net.kayn.fallen_gems_affixes.attachment.augment;

import dev.shadowsoffire.apotheosis.loot.LootCategory;
import net.kayn.fallen_gems_affixes.Fallen;
import net.kayn.fallen_gems_affixes.types.augment.IAugment;
import net.kayn.fallen_gems_affixes.types.augment.IAugmentInnerData;
import net.minecraft.world.item.ItemStack;
import net.rtxyd.fallen.lib.runtime.forgemod.network.BoundHolder;
import net.rtxyd.fallen.lib.runtime.forgemod.util.Fingerprints;
import net.rtxyd.fallen.lib.runtime.forgemod.util.ItemStackCakyHandler;

import java.util.HashMap;
import java.util.Map;

import static net.kayn.fallen_gems_affixes.Fallen.CakyKeys.AUGMENT_CACHED_OBJECT;

@SuppressWarnings({"ConstantConditions", "rawtypes"})
public class AugmentHelper {

    public static LiveAugments getAugments(ItemStack stack) {
        return ItemStackCakyHandler.resolve(stack, AUGMENT_CACHED_OBJECT, AugmentHelper::getAugmentsA, Fingerprints.components(Fallen.DataComponents.AUGMENTS));
    }

    public static void applyAugment(ItemStack stack, AugmentInstance inst) {
        Map<BoundHolder<AugmentMeta>, AugmentInstance> augments = getAugments(stack).toMap();
        if (inst.meta().isValid() && inst.meta().get().onApply(stack, augments, inst)) {
            augments.put(inst.meta(), inst);
            setAugments(stack, augments);
        }
    }

    public static boolean canApplyTo(LootCategory category, BoundHolder<AugmentMeta> meta) {
        if (!meta.isValid()) return false;
        return meta.get().canApplyTo(category);
    }

    public static void setAugments(ItemStack stack, Map<BoundHolder<AugmentMeta>, AugmentInstance> instances) {
        stack.set(Fallen.DataComponents.AUGMENTS, LiveAugments.of(instances));
    }

    public static boolean hasAugment(ItemStack stack, IAugment augment) {
        return getAugments(stack).augments().stream().anyMatch(a -> a.isValid() && a.get().aug() == augment);
    }

    public static boolean hasAugments(ItemStack stack) {
        return !stack.getOrDefault(Fallen.DataComponents.AUGMENTS, LiveAugments.EMPTY).isEmpty();
    }

    private static LiveAugments getAugmentsA(ItemStack stack) {
        if (stack.isEmpty()) return LiveAugments.EMPTY;
        LiveAugments augments = stack.getOrDefault(Fallen.DataComponents.AUGMENTS, LiveAugments.EMPTY);
        if (augments.isEmpty()) return LiveAugments.EMPTY;
        Map<BoundHolder<AugmentMeta>, AugmentInstance> map = new HashMap<>();
        augments.entries().stream()
                .filter(e -> e.getKey().isValid())
                .forEach(e -> map.put(e.getKey(), e.getValue()));
        return LiveAugments.of(map);
    }
}

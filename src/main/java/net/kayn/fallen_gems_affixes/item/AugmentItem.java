package net.kayn.fallen_gems_affixes.item;

import dev.shadowsoffire.apotheosis.Apoth;
import dev.shadowsoffire.apotheosis.loot.LootCategory;
import net.kayn.fallen_gems_affixes.Fallen;
import net.kayn.fallen_gems_affixes.FallenGemsAffixes;
import net.kayn.fallen_gems_affixes.attachment.augment.AugmentMeta;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.rtxyd.fallen.lib.runtime.forgemod.network.BoundHolder;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Set;

import static net.kayn.fallen_gems_affixes.Fallen.FGARegistries.AUGMENT_REGISTRY;

public class AugmentItem extends Item {

    public static final ResourceLocation EMPTY = FallenGemsAffixes.id("empty");

    public AugmentItem(Properties properties) {
        super(properties);
    }

    public static boolean is(ItemStack stack) {
        return stack.is(Fallen.ModItems.AUGMENT_ITEM.get());
    }

    public static ItemStack createAugment(AugmentMeta meta) {
        ItemStack stack = new ItemStack(Fallen.ModItems.AUGMENT_ITEM.get());
        BoundHolder<AugmentMeta> meta1 = AUGMENT_REGISTRY.holder(meta);
        stack.set(Fallen.DataComponents.AUGMENT_META_ID, meta1.getId());
        return stack;
    }

    @SuppressWarnings("ConstantConditions")
    public static ResourceLocation getMetaId(ItemStack stack) {
        return stack.getOrDefault(Fallen.DataComponents.AUGMENT_META_ID, EMPTY);
    }

    public static BoundHolder<AugmentMeta> getMetaHolder(ItemStack stack) {
        return AUGMENT_REGISTRY.holder(getMetaId(stack));
    }

    public static boolean canApplyTo(ItemStack augmentStack, LootCategory category) {
        BoundHolder<AugmentMeta> data = getMetaHolder(augmentStack);
        if (!data.isValid()) return false;
        return data.get().canApplyTo(category);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag tooltipFlag) {
        super.appendHoverText(stack, context, tooltip, tooltipFlag);

        BoundHolder<AugmentMeta> meta = getMetaHolder(stack);
        if (meta.isValid()) {
            Set<LootCategory> categories = meta.get().getCategories();

            // When categories is empty it means "applies to all items".
            // Show every known LootCategory
            List<LootCategory> displayCategories;
            if (categories.isEmpty()) {
                displayCategories = new ArrayList<>(Apoth.BuiltInRegs.LOOT_CATEGORY.stream().toList());
                displayCategories.sort(Comparator.comparing(LootCategory::getKey));
            } else {
                displayCategories = new ArrayList<>(categories);
            }

            tooltip.add(Component.literal(""));
            tooltip.add(Component.translatable("tooltip.fallen_gems_affixes.augment.categories")
                    .withStyle(ChatFormatting.GREEN));

            for (int i = 0; i < displayCategories.size(); i += 3) {
                int endIndex = Math.min(i + 3, displayCategories.size());
                List<String> lineCategories = new ArrayList<>();

                for (int j = i; j < endIndex; j++) {
                    lineCategories.add(Component.translatable(
                            displayCategories.get(j).getDescIdPlural()).getString());
                }

                tooltip.add(Component.literal("  • " + String.join(", ", lineCategories))
                        .withStyle(ChatFormatting.GREEN));
            }

            tooltip.add(Component.literal(""));
            meta.get().aug().appendItemTooltip(stack, context, tooltip, tooltipFlag);

            tooltip.add(Component.literal(""));
            tooltip.add(Component.literal("Fabled").withStyle(ChatFormatting.DARK_RED));
        }
    }

    @Override
    public Component getName(ItemStack stack) {
        ResourceLocation augmentId = getMetaId(stack);
        return Component
                .translatable("item.fallen_gems_affixes.augment." + augmentId.getPath())
                .withStyle(ChatFormatting.DARK_RED);
    }
}
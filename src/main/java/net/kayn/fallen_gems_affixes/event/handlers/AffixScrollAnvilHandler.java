package net.kayn.fallen_gems_affixes.event.handlers;

import dev.shadowsoffire.apotheosis.Apoth;
import dev.shadowsoffire.apotheosis.affix.Affix;
import dev.shadowsoffire.apotheosis.affix.AffixHelper;
import dev.shadowsoffire.apotheosis.affix.ItemAffixes;
import dev.shadowsoffire.apotheosis.loot.LootCategory;
import dev.shadowsoffire.apotheosis.loot.LootRarity;
import dev.shadowsoffire.placebo.reload.DynamicHolder;
import net.kayn.fallen_gems_affixes.Fallen;
import net.kayn.fallen_gems_affixes.adventure.scroll.ScrollAffixComp;
import net.kayn.fallen_gems_affixes.config.ModConfig;
import net.kayn.fallen_gems_affixes.item.AffixScrollItem;
import net.kayn.fallen_gems_affixes.recipe.ErasureRecipe;
import net.minecraft.core.Holder;
import net.minecraft.world.item.ItemStack;

public class AffixScrollAnvilHandler {

    public static ItemStack tryApply(ItemStack left, ItemStack right) {
        if (!AffixScrollItem.hasAffix(right)) return ItemStack.EMPTY;
        if (left.isEmpty()) return ItemStack.EMPTY;

        var itemRarityHolder = AffixHelper.getRarity(left);
        if (!itemRarityHolder.isBound()) return ItemStack.EMPTY;
        LootRarity itemRarity = itemRarityHolder.get();

        LootCategory category = LootCategory.forItem(left);
        if (category.isNone()) return ItemStack.EMPTY;

        int slotsUsed = ErasureRecipe.getScrollAffixCount(left);
        if (slotsUsed >= ModConfig.MAX_SCROLL_SLOTS.get()) {
            return ItemStack.EMPTY;
        }
        ScrollAffixComp comp = right.get(Fallen.DataComponents.SCROLL_AFFIX_COMP);
        if (comp == null) return ItemStack.EMPTY;
        DynamicHolder<Affix> affix = comp.affix();
        DynamicHolder<LootRarity> rarity = comp.rarity();
        float level = comp.level();

        if (!affix.isBound() || !rarity.isBound()) return ItemStack.EMPTY;

        LootCategory validCategory = null;
        for (Holder<LootCategory> catHolder : Apoth.BuiltInRegs.LOOT_CATEGORY.asHolderIdMap()) {
            LootCategory cat = catHolder.value();
            if (cat.isNone()) continue;
            try {
                if (affix.get().canApplyTo(left, cat, rarity.get())) {
                    validCategory = cat;
                    break;
                }
            } catch (Exception ignored) {}
        }

        if (validCategory == null) return ItemStack.EMPTY;
        if (!itemRarity.equals(rarity)) return ItemStack.EMPTY;

        var affixesBuilder = left.getOrDefault(Apoth.Components.AFFIXES, ItemAffixes.EMPTY).toBuilder();
        if (affixesBuilder.keySet().contains(affix)) {
            return ItemStack.EMPTY;
        }
        ItemStack output = left.copy();

        affixesBuilder.put(affix, level);

        AffixHelper.setAffixes(output, affixesBuilder.build());
        return output;
    }
}

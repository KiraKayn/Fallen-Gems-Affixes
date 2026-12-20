package net.kayn.fallen_gems_affixes.recipe;

import dev.shadowsoffire.apotheosis.Apoth;
import dev.shadowsoffire.apotheosis.affix.AffixHelper;
import dev.shadowsoffire.apotheosis.affix.ItemAffixes;
import dev.shadowsoffire.apotheosis.loot.LootCategory;
import dev.shadowsoffire.apotheosis.socket.SocketHelper;
import dev.shadowsoffire.apotheosis.socket.gem.GemInstance;
import net.kayn.fallen_gems_affixes.Fallen;
import net.kayn.fallen_gems_affixes.adventure.scroll.ItemScrollAffixes;
import net.kayn.fallen_gems_affixes.attachment.augment.AugmentHelper;
import net.kayn.fallen_gems_affixes.attachment.augment.AugmentInstance;
import net.kayn.fallen_gems_affixes.attachment.augment.AugmentMeta;
import net.kayn.fallen_gems_affixes.attachment.augment.LiveAugments;
import net.kayn.fallen_gems_affixes.event.handlers.AdditionalSocketsHandler;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.rtxyd.fallen.lib.runtime.forgemod.network.BoundHolder;

import java.util.Map;

public class TransmutationRecipe extends SmithingTransformRecipe {

    public TransmutationRecipe() {
        super(Ingredient.of(Fallen.ModItems.SIGIL_OF_TRANSMUTATION.get()), Ingredient.EMPTY, Ingredient.EMPTY, ItemStack.EMPTY);
    }


    @Override
    public boolean isAdditionIngredient(ItemStack pStack) {
        return !pStack.isEmpty();
    }



    @Override
    public boolean matches(SmithingRecipeInput input, Level level) {
        ItemStack sigil = input.getItem(0);
        ItemStack base = input.getItem(1);
        ItemStack source = input.getItem(2);

        if (!sigil.is(Fallen.ModItems.SIGIL_OF_TRANSMUTATION.get())) return false;

        if (base.isEmpty() || source.isEmpty()) return false;

        LootCategory baseCat = LootCategory.forItem(base);
        LootCategory srcCat = LootCategory.forItem(source);
        if (baseCat.isNone() || srcCat.isNone() || baseCat != srcCat) return false;

        if (AdditionalSocketsHandler.isAffixCombined(base) || AdditionalSocketsHandler.isAffixCombined(source))   return false;

        if (AffixHelper.hasAffixes(base)) return false;
        if (SocketHelper.getGems(base).gems().stream().anyMatch(GemInstance::isValid)) return false;
        if (!AugmentHelper.getAugments(base).isEmpty()) return false;

        boolean hasAffixes = AffixHelper.hasAffixes(source);
        if (hasAffixes) return true;
        boolean hasGems = !SocketHelper.getGems(source).isEmpty();
        if (hasGems) return true;
        return AugmentHelper.hasAugments(source);
    }

    @Override
    public ItemStack assemble(SmithingRecipeInput input, HolderLookup.Provider access) {
        ItemStack base = input.getItem(1);
        ItemStack source = input.getItem(2);

        ItemStack result = base.copy();
        result.setCount(1);

        ItemAffixes.Builder srcAffix = base.getOrDefault(Apoth.Components.AFFIXES, ItemAffixes.EMPTY).toBuilder();
        if (!srcAffix.isEmpty()) result.set(Apoth.Components.AFFIXES, srcAffix.build());

        Map<BoundHolder<AugmentMeta>, AugmentInstance> augments = base.getOrDefault(Fallen.DataComponents.AUGMENTS, LiveAugments.EMPTY).toMap();
        if (!augments.isEmpty()) result.set(Fallen.DataComponents.AUGMENTS, LiveAugments.of(augments));

        ItemScrollAffixes.Builder scrollAffixes = base.getOrDefault(Fallen.DataComponents.SCROLL_AFFIXES, ItemScrollAffixes.EMPTY).toBuilder();
        if (!scrollAffixes.isEmpty()) result.set(Fallen.DataComponents.SCROLL_AFFIXES, scrollAffixes.build());

        return result;
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return width * height >= 3;
    }

    @Override
    public ItemStack getResultItem(HolderLookup.Provider access) {
        return ItemStack.EMPTY;
    }

    @Override
    public ItemStack getToastSymbol() {
        return new ItemStack(Blocks.SMITHING_TABLE);
    }

    @Override
    public RecipeType<?> getType() {
        return RecipeType.SMITHING;
    }

    @Override
    public boolean isSpecial() {
        return true;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return Fallen.RecipeSerializers.TRANSMUTATION.get();
    }
}
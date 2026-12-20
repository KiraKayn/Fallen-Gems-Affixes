package net.kayn.fallen_gems_affixes.recipe;

import dev.shadowsoffire.apotheosis.Apoth;
import net.kayn.fallen_gems_affixes.Fallen;
import net.kayn.fallen_gems_affixes.adventure.socket.type.TieredSocketHelper;
import net.kayn.fallen_gems_affixes.attachment.augment.AugmentSlotHelper;
import net.kayn.fallen_gems_affixes.event.handlers.AdditionalSocketsHandler;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;

public class SocketConversionRecipe extends SmithingTransformRecipe {

    public SocketConversionRecipe() {
        super(Ingredient.EMPTY, Ingredient.EMPTY, Ingredient.of(Fallen.ModItems.SIGIL_OF_ASCENSION.get()), ItemStack.EMPTY);
    }

    private int getBaseSocketCount(ItemStack stack) {
        return stack.getOrDefault(Apoth.Components.SOCKETS, 0);
    }

    @Override
    public boolean matches(SmithingRecipeInput input, Level level) {
        ItemStack base  = input.getItem(1);
        ItemStack sigil = input.getItem(2);

        if (!sigil.is(Fallen.ModItems.SIGIL_OF_ASCENSION.get())) return false;

        if (!TieredSocketHelper.hasEmptyRegularSocket(base)) return false;

        if (AdditionalSocketsHandler.isAffixCombined(base))   return false;

        return AugmentSlotHelper.canAddMoreSlots(base);
    }

    @Override
    public ItemStack assemble(SmithingRecipeInput input, HolderLookup.Provider access) {
        ItemStack base   = input.getItem(1);
        ItemStack result = base.copy();
        result.setCount(1);

        int currentBaseGemSockets = getBaseSocketCount(result);

        int removedSocketIndex = TieredSocketHelper.getFirstEmptyRegularSocket(result);
        if (removedSocketIndex < 0) return result;

        result.set(Apoth.Components.SOCKETS, currentBaseGemSockets - 1);

        TieredSocketHelper.removeSocketTierAt(result, removedSocketIndex);

        AugmentSlotHelper.addAugmentSlots(result, 1);

        return result;
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return width * height >= 2;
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
        return Fallen.RecipeSerializers.SOCKET_CONVERSION.get();
    }
}

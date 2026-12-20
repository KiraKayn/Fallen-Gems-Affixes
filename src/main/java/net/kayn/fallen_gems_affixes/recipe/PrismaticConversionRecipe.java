package net.kayn.fallen_gems_affixes.recipe;

import dev.shadowsoffire.apotheosis.socket.SocketHelper;
import net.kayn.fallen_gems_affixes.Fallen;
import net.kayn.fallen_gems_affixes.adventure.socket.type.CatalystSocketHelper;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;

public class PrismaticConversionRecipe extends SmithingTransformRecipe {

    public PrismaticConversionRecipe() {
        super(Ingredient.EMPTY, Ingredient.EMPTY, Ingredient.of(Fallen.ModItems.SIGIL_OF_PRISMATIC_CONVERSION.get()), ItemStack.EMPTY);
    }

    @Override
    public boolean matches(SmithingRecipeInput input, Level level) {
        ItemStack base  = input.getItem(1);
        ItemStack sigil = input.getItem(2);

        if (!sigil.is(Fallen.ModItems.SIGIL_OF_PRISMATIC_CONVERSION.get())) return false;
        if (base.isEmpty()) return false;
        if (CatalystSocketHelper.hasCatalystSocket(base)) return false;
        if (SocketHelper.getSockets(base) <= 0) return false;

        for (var gem : SocketHelper.getGems(base).gems()) {
            if (gem.isValid()) return false;
        }

        return true;
    }

    @Override
    public ItemStack assemble(SmithingRecipeInput input, HolderLookup.Provider access) {
        ItemStack base   = input.getItem(1);
        ItemStack result = base.copy();
        result.setCount(1);

        int totalSockets = SocketHelper.getSockets(result);

        CatalystSocketHelper.apply(result, totalSockets);
        return result;
    }

    @Override public boolean canCraftInDimensions(int w, int h) { return w * h >= 2; }
    @Override public ItemStack getResultItem(HolderLookup.Provider a) { return ItemStack.EMPTY; }
    @Override public ItemStack getToastSymbol() { return new ItemStack(Blocks.SMITHING_TABLE); }
    @Override public RecipeType<?> getType() { return RecipeType.SMITHING; }
    @Override public boolean isSpecial() { return true; }
    @Override public RecipeSerializer<?> getSerializer() { return Fallen.RecipeSerializers.PRISMATIC_CONVERSION.get(); }
}
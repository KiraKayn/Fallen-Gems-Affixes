package net.kayn.fallen_gems_affixes.recipe;

import net.kayn.fallen_gems_affixes.Fallen;
import net.kayn.fallen_gems_affixes.adventure.socket.type.ItemSocketTiers;
import net.kayn.fallen_gems_affixes.adventure.socket.type.TieredSocketHelper;
import net.minecraft.core.HolderLookup;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;

public class ElevationRecipe extends SmithingTransformRecipe {

    private static final ResourceLocation ID = ResourceLocation.parse("fallen_gems_affixes:elevation");

    public ElevationRecipe() {
        super(Ingredient.EMPTY, Ingredient.EMPTY,
                Ingredient.of(Fallen.ModItems.SIGIL_OF_ELEVATION.get()),
                ItemStack.EMPTY);
    }

    @Override
    public boolean matches(SmithingRecipeInput input, Level level) {
        ItemStack base  = input.getItem(1);
        ItemStack sigil = input.getItem(2);

        if (!sigil.is(Fallen.ModItems.SIGIL_OF_ELEVATION.get())) return false;
        if (base.isEmpty()) return false;

        int maxOrdinal = Fallen.FGARegistries.SOCKET_TIER_MANAGER.getMaxOrdinal();
        if (maxOrdinal < 0) return false;

        ItemSocketTiers tiers = TieredSocketHelper.getSocketTiers(base);
        for (int i = 0; i < tiers.size(); i++) {
            if (tiers.get(i) >= 0 && tiers.get(i) < maxOrdinal) return true;
        }

        return false;
    }

    @Override
    public ItemStack assemble(SmithingRecipeInput input, HolderLookup.Provider access) {
        ItemStack base   = input.getItem(1);
        ItemStack result = base.copy();
        result.setCount(1);

        int maxOrdinal = Fallen.FGARegistries.SOCKET_TIER_MANAGER.getMaxOrdinal();
        int[] tiers = TieredSocketHelper.getSocketTiers(result).copy();

        for (int i = 0; i < tiers.length; i++) {
            int tier = tiers[i];
            if (tier >= 0 && tier < maxOrdinal) {
                tiers[i] = tier + 1;
            }
        }

        TieredSocketHelper.setSocketTiers(result, ItemSocketTiers.of(tiers));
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
        return Fallen.RecipeSerializers.SOCKET_ELEVATION.get();
    }
}
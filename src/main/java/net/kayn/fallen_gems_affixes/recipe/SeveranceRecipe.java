package net.kayn.fallen_gems_affixes.recipe;

import net.kayn.fallen_gems_affixes.Fallen;
import net.kayn.fallen_gems_affixes.attachment.augment.AugmentSlotHelper;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;

public class SeveranceRecipe extends SmithingTransformRecipe {

    public SeveranceRecipe() {
        super(Ingredient.EMPTY, Ingredient.EMPTY, Ingredient.of(Fallen.ModItems.SIGIL_OF_SEVERANCE.get()), ItemStack.EMPTY);
    }

    @Override
    public boolean matches(SmithingRecipeInput input, Level level) {
        ItemStack base = input.getItem(1);
        ItemStack sigil = input.getItem(2);

        if (base.isEmpty()) return false;
        if (!sigil.is(Fallen.ModItems.SIGIL_OF_SEVERANCE.get())) return false;

        return AugmentSlotHelper.getAugmentCount(base) > 0;
    }

    @Override
    public ItemStack assemble(SmithingRecipeInput input, HolderLookup.Provider regs) {
        ItemStack out = input.getItem(1).copy();
        if (out.isEmpty()) return ItemStack.EMPTY;

        int slots = AugmentSlotHelper.getAugmentSlots(out);
        out.remove(Fallen.DataComponents.AUGMENTS);
        AugmentSlotHelper.setAugmentSlots(out, slots);

        return out;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return Fallen.RecipeSerializers.SEVERANCE.get();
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
}
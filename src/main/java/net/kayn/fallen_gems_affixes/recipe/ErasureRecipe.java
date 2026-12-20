package net.kayn.fallen_gems_affixes.recipe;

import dev.shadowsoffire.apotheosis.Apoth;
import dev.shadowsoffire.apotheosis.affix.AffixHelper;
import dev.shadowsoffire.apotheosis.affix.ItemAffixes;
import net.kayn.fallen_gems_affixes.Fallen;
import net.kayn.fallen_gems_affixes.adventure.scroll.ItemScrollAffixes;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;

public class ErasureRecipe extends SmithingTransformRecipe {

    public static final String TAG_SCROLL_AFFIXES = "fga:scroll_affixes";
    public static final String TAG_SCROLL_SLOTS_USED = "fga:scroll_slots_used";

    public ErasureRecipe() {
        super(Ingredient.EMPTY, Ingredient.EMPTY, Ingredient.of(Fallen.ModItems.SIGIL_OF_ERASURE.get()), ItemStack.EMPTY);
    }

    @Override
    public boolean matches(SmithingRecipeInput input, Level level) {
        ItemStack base = input.getItem(1);
        ItemStack sigil = input.getItem(2);
        if (base.isEmpty()) return false;
        if (!sigil.is(Fallen.ModItems.SIGIL_OF_ERASURE.get())) return false;
        return getScrollAffixCount(base) > 0;
    }

    @Override
    public ItemStack assemble(SmithingRecipeInput input, HolderLookup.Provider regs) {
        ItemStack out = input.getItem(1).copy();
        if (out.isEmpty()) return ItemStack.EMPTY;
        removeScrollAffixes(out);
        return out;
    }

    public static int getScrollAffixCount(ItemStack stack) {
        return stack.getOrDefault(Fallen.DataComponents.SCROLL_AFFIXES, ItemScrollAffixes.EMPTY).size();
    }

    public static void removeScrollAffixes(ItemStack stack) {
            ItemScrollAffixes scrollAffixes = stack.getOrDefault(Fallen.DataComponents.SCROLL_AFFIXES, ItemScrollAffixes.EMPTY);
            if (scrollAffixes.isEmpty()) return;
            var currentAffixes = stack.getOrDefault(Apoth.Components.AFFIXES, ItemAffixes.EMPTY);

            if (!currentAffixes.isEmpty()) {
                ItemAffixes.Builder affixBuilder = currentAffixes.toBuilder();
                for (var entry : currentAffixes.entrySet()) {
                    var key = entry.getKey();
                    if (scrollAffixes.contains(key)) {
                        affixBuilder.remove(entry.getKey());
                    }
                }
                AffixHelper.setAffixes(stack, affixBuilder.build());
            }
    }
//
//    public static void markScrollAffix(ItemStack stack, ResourceLocation affixId) {
//        CompoundTag tag = stack.getOrCreateTag();
//        ListTag list = tag.contains(TAG_SCROLL_AFFIXES) ? tag.getList(TAG_SCROLL_AFFIXES, 8) : new ListTag();
//        net.minecraft.nbt.StringTag entry = net.minecraft.nbt.StringTag.valueOf(affixId.toString());
//        list.add(entry);
//        tag.put(TAG_SCROLL_AFFIXES, list);
//        tag.putInt(TAG_SCROLL_SLOTS_USED, list.size());
//    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return Fallen.RecipeSerializers.ERASURE.get();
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
package net.kayn.fallen_gems_affixes.attachment.augment;

import dev.shadowsoffire.apotheosis.loot.LootCategory;
import net.kayn.fallen_gems_affixes.Fallen;
import net.kayn.fallen_gems_affixes.event.def.AssembleAugmentRecipeEvent;
import net.kayn.fallen_gems_affixes.item.AugmentItem;
import net.kayn.fallen_gems_affixes.types.augment.IAugmentRecipe;
import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.HolderLookup;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.common.NeoForge;
import net.rtxyd.fallen.lib.runtime.forgemod.network.BoundHolder;
import net.rtxyd.fallen.lib.runtime.forgemod.util.GameLifecycleHelper;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public class AugmentRecipe extends SmithingTransformRecipe implements IAugmentRecipe {
    private static final ResourceLocation ID = ResourceLocation.parse("fallen_gems_affixes:add_augment");

    public AugmentRecipe() {
        super(Ingredient.EMPTY, Ingredient.EMPTY, Ingredient.of(Fallen.ModItems.AUGMENT_ITEM.get()), ItemStack.EMPTY);
    }

    @Override
    public boolean matches(SmithingRecipeInput input, Level level) {
        ItemStack base = input.getItem(1);

        if (base.getOrDefault(Fallen.DataComponents.AFFIX_COMBINED, false)) {
            return false;
        }

        ItemStack addition = input.getItem(2);
        LootCategory cat = LootCategory.forItem(base);

        boolean isAugmentItem = this.isAdditionIngredient(addition);
        if (!isAugmentItem) return false;

        if (!AugmentItem.canApplyTo(addition, cat)) {return false;}

        if (!AugmentSlotHelper.hasAvailableSlots(base)) {return false;}

        GameLifecycleHelper.submitContextCall(Fallen.ContextKeys.AUG_RECIPE_LEVEL, () -> level);
        return true;
    }

    @Override
    public ItemStack assemble(SmithingRecipeInput input, HolderLookup.Provider registries) {
        ItemStack result = input.getItem(1).copy();
        result.setCount(1);
        ItemStack augmentItem = input.getItem(2).copy(); // 使用 input 代替 cont
        augmentItem.setCount(1);

        return addAugmentData(result, augmentItem, input, registries);
    }

    private ItemStack addAugmentData(ItemStack result, ItemStack augmentItem, SmithingRecipeInput input, HolderLookup.Provider access) {
        BoundHolder<AugmentMeta> metaHolder = AugmentItem.getMetaHolder(augmentItem);
        if (!metaHolder.isValid()) return result;
        AugmentMeta meta = metaHolder.get();
        Level level = GameLifecycleHelper.callIfSameTick(Fallen.ContextKeys.AUG_RECIPE_LEVEL, e -> {});
        if (level == null) return result;
        if (!NeoForge.EVENT_BUS.post(new AssembleAugmentRecipeEvent(input, level)).isCanceled()) {
            if (meta.onAssemble(result, augmentItem, input, level)) {
                AugmentHelper.applyAugment(result, meta.createInstance());
            }
        }
        return result;
    }

    @Override
    public boolean canCraftInDimensions(int pWidth, int pHeight) {
        return pWidth * pHeight >= 2;
    }

    @Override
    public boolean isBaseIngredient(ItemStack pStack) {
        return true;
    }

    @Override
    public ItemStack getResultItem(HolderLookup.Provider registries) {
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
        return Fallen.RecipeSerializers.ADD_AUGMENT.get();
    }
}
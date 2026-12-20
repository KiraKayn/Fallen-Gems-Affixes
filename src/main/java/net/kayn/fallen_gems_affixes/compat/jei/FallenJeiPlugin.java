package net.kayn.fallen_gems_affixes.compat.jei;

import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.ingredients.subtypes.ISubtypeInterpreter;
import mezz.jei.api.ingredients.subtypes.UidContext;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import mezz.jei.api.registration.ISubtypeRegistration;
import net.kayn.fallen_gems_affixes.Fallen;
import net.kayn.fallen_gems_affixes.FallenGemsAffixes;
import net.kayn.fallen_gems_affixes.item.AugmentItem;
import net.kayn.fallen_gems_affixes.recipe.TransmutationRecipe;
import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SmithingRecipe;
import net.minecraft.world.level.block.Blocks;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;

import static net.kayn.fallen_gems_affixes.item.AugmentItem.EMPTY;

@JeiPlugin
public class FallenJeiPlugin implements IModPlugin {

    @Override
    public ResourceLocation getPluginUid() {
        return ResourceLocation.fromNamespaceAndPath(FallenGemsAffixes.MOD_ID, "jei_plugin");
    }

    @Override
    public void registerCategories(IRecipeCategoryRegistration reg) {
        reg.addRecipeCategories(new FallenSmithingCategory(reg.getJeiHelpers().getGuiHelper()));
    }

    @Override
    public void registerRecipes(IRecipeRegistration reg) {
        FallenSmithingCategory.registerExtension(TransmutationRecipe.class, new TransmutationExtension());

        List<SmithingRecipe> recipes = Minecraft.getInstance().level.getRecipeManager()
                .getAllRecipesFor(RecipeType.SMITHING)
                .stream()
                .filter(e -> e.value() instanceof TransmutationRecipe)
                .map(SmithingRecipe.class::cast)
                .toList();

        reg.addRecipes(FallenSmithingCategory.RECIPE_TYPE, recipes);
    }

    @Override
    public void onRuntimeAvailable(mezz.jei.api.runtime.IJeiRuntime jeiRuntime) {
        List<RecipeHolder<SmithingRecipe>> recipesToHide = Minecraft.getInstance().level.getRecipeManager()
                .getAllRecipesFor(RecipeType.SMITHING)
                .stream()
                .filter(a -> a.value() instanceof TransmutationRecipe)
                .toList();

        jeiRuntime.getRecipeManager().hideRecipes(mezz.jei.api.constants.RecipeTypes.SMITHING, recipesToHide);
    }

    @Override
    public void registerItemSubtypes(ISubtypeRegistration registration) {
        registration.registerSubtypeInterpreter(
                Fallen.ModItems.AUGMENT_ITEM.get(),
                new AugmentSubtypes()
        );
        registration.registerSubtypeInterpreter(
                Fallen.ModItems.AFFIX_SCROLL.get(),
                new AffixScrollSubtypes()
        );
    }

    @Override
    public void registerRecipeCatalysts(IRecipeCatalystRegistration reg) {
        reg.addRecipeCatalyst(new ItemStack(Blocks.SMITHING_TABLE), FallenSmithingCategory.RECIPE_TYPE);
    }

    static class AugmentSubtypes implements ISubtypeInterpreter<ItemStack> {

        @Override
        public @Nullable Object getSubtypeData(ItemStack ingredient, UidContext context) {
            ResourceLocation augmentId = AugmentItem.getMetaId(ingredient);
            if (augmentId.equals(EMPTY)) {
                return BuiltInRegistries.ITEM.getKey(ingredient.getItem()).toString();
            }
            return augmentId.toString();
        }

        @Override
        public String getLegacyStringSubtypeInfo(ItemStack ingredient, UidContext context) {
            return "";
        }
    }

    static class AffixScrollSubtypes implements ISubtypeInterpreter<ItemStack> {

        @Override
        public @Nullable Object getSubtypeData(ItemStack ingredient, UidContext context) {
            ResourceLocation augmentId = AugmentItem.getMetaId(ingredient);
            if (augmentId.equals(EMPTY)) {
                return BuiltInRegistries.ITEM.getKey(ingredient.getItem()).toString();
            }
            return augmentId.toString();
        }

        @Override
        public @NotNull String getLegacyStringSubtypeInfo(ItemStack ingredient, UidContext context) {
            return "";
        }
    }
}

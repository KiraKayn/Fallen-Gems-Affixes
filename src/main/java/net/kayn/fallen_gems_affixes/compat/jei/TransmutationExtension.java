package net.kayn.fallen_gems_affixes.compat.jei;

import dev.shadowsoffire.apotheosis.Apoth;
import dev.shadowsoffire.apotheosis.affix.*;
import dev.shadowsoffire.apotheosis.loot.LootCategory;
import dev.shadowsoffire.apotheosis.loot.LootRarity;
import dev.shadowsoffire.apotheosis.loot.RarityRegistry;
import dev.shadowsoffire.apotheosis.socket.SocketHelper;
import dev.shadowsoffire.placebo.reload.DynamicHolder;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import net.kayn.fallen_gems_affixes.Fallen;
import net.kayn.fallen_gems_affixes.recipe.TransmutationRecipe;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.Objects;

public class TransmutationExtension implements FallenSmithingCategory.Extension<TransmutationRecipe> {

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, TransmutationRecipe recipe, IFocusGroup focuses) {
        builder.addSlot(RecipeIngredientRole.INPUT, 8, 8)
                .addItemStack(new ItemStack(Fallen.ModItems.SIGIL_OF_TRANSMUTATION.get()));

        builder.addSlot(RecipeIngredientRole.INPUT, 26, 8)
                .addItemStack(new ItemStack(Items.DIAMOND_SWORD));

        ItemStack source = createAffixedExample();
        builder.addSlot(RecipeIngredientRole.INPUT, 44, 8)
                .addItemStack(source);

        ItemStack result = new ItemStack(Items.DIAMOND_SWORD);
        copyAffixData(source, result);
        builder.addSlot(RecipeIngredientRole.OUTPUT, 98, 8)
                .addItemStack(result);
    }

    private ItemStack createAffixedExample() {
        ItemStack stack = new ItemStack(Items.IRON_SWORD);

        LootRarity rarity = RarityRegistry.INSTANCE.getValues().stream()
                .filter(r -> "epic".equals(Objects.requireNonNull(RarityRegistry.INSTANCE.getKey(r)).getPath()))
                .findFirst()
                .orElse(RarityRegistry.getSortedRarities().getFirst());

        AffixHelper.setRarity(stack, rarity);
        SocketHelper.setSockets(stack, 3);

        ItemAffixes.Builder affixes = stack.getOrDefault(Apoth.Components.AFFIXES, ItemAffixes.EMPTY).toBuilder();
        var registry = AffixRegistry.INSTANCE;

        registry.getValues().stream()
                .filter(affix -> affix.canApplyTo(stack, Apoth.LootCategories.MELEE_WEAPON, rarity))
                .limit(3)
                .forEach(affix -> {
                    DynamicHolder<Affix> holder = registry.holder(affix);
                    affixes.put(holder, 1.0f);
                });

        if (!affixes.isEmpty()) {
            AffixHelper.setAffixes(stack, affixes.build());
        }

        return stack;
    }

    private void copyAffixData(ItemStack source, ItemStack target) {
        ItemAffixes.Builder affixes = source.getOrDefault(Apoth.Components.AFFIXES, ItemAffixes.EMPTY).toBuilder();
        if (!affixes.isEmpty()) {
            AffixHelper.setAffixes(target, affixes.build());
        }

        DynamicHolder<LootRarity> rarityHolder = AffixHelper.getRarity(source);
        if (rarityHolder.isBound()) {
            AffixHelper.setRarity(target, rarityHolder.get());
        }

        int sockets = SocketHelper.getSockets(source);
        if (sockets > 0) {
            SocketHelper.setSockets(target, sockets);
        }
    }
}

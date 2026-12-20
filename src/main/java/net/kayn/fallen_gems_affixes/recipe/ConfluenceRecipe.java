package net.kayn.fallen_gems_affixes.recipe;

import dev.shadowsoffire.apotheosis.affix.AffixHelper;
import dev.shadowsoffire.apotheosis.loot.LootCategory;
import dev.shadowsoffire.apotheosis.loot.LootRarity;
import dev.shadowsoffire.apotheosis.socket.SocketHelper;
import dev.shadowsoffire.placebo.reload.DynamicHolder;
import net.kayn.fallen_gems_affixes.Fallen;
import net.kayn.fallen_gems_affixes.attachment.augment.AugmentHelper;
import net.kayn.fallen_gems_affixes.event.handlers.AdditionalSocketsHandler;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;

public class ConfluenceRecipe extends SmithingTransformRecipe {

    public ConfluenceRecipe() {
        super(Ingredient.of(Fallen.ModItems.SIGIL_OF_CONFLUENCE.get()),
                Ingredient.EMPTY,
                Ingredient.EMPTY,
                ItemStack.EMPTY);
    }

    @Override
    public boolean isAdditionIngredient(ItemStack pStack) {
        return !pStack.isEmpty();
    }

    @Override
    public boolean matches(SmithingRecipeInput input, Level level) {
        ItemStack sigil  = input.getItem(0);
        ItemStack base   = input.getItem(1);
        ItemStack source = input.getItem(2);

        if (!sigil.is(Fallen.ModItems.SIGIL_OF_CONFLUENCE.get())) return false;
        if (base.isEmpty() || source.isEmpty()) return false;

        LootCategory baseCat = LootCategory.forItem(base);
        LootCategory srcCat  = LootCategory.forItem(source);
        if (baseCat.isNone() || srcCat.isNone() || baseCat != srcCat) return false;

        DynamicHolder<LootRarity> baseRarity = AffixHelper.getRarity(base);
        DynamicHolder<LootRarity> srcRarity  = AffixHelper.getRarity(source);
        if (!baseRarity.isBound() || !srcRarity.isBound()) return false;
        if (!baseRarity.getId().equals(srcRarity.getId())) return false;

        if (!AugmentHelper.getAugments(base).isEmpty())   return false;
        if (!AugmentHelper.getAugments(source).isEmpty()) return false;

        if (AdditionalSocketsHandler.isAffixCombined(base) || AdditionalSocketsHandler.isAffixCombined(source))   return false;

        boolean baseHasAffixes = AffixHelper.hasAffixes(base);
        if (baseHasAffixes) return true;
        boolean srcHasAffixes  = AffixHelper.hasAffixes(source);
        if (srcHasAffixes) return true;
        return  !SocketHelper.getGems(source).isEmpty();
    }

    @Override
    public ItemStack assemble(SmithingRecipeInput input, HolderLookup.Provider registries) {
        ItemStack base   = input.getItem(1);
        ItemStack source = input.getItem(2);

        ItemStack result = base.copy();
        result.setCount(1);

//        mergeAffixScrolls(baseAffixData, srcAffixData, result);
//
//        CompoundTag mergedAffixData = baseAffixData.copy();
//
//        mergedAffixData.put(AffixHelper.AFFIXES, mergeAffixes(srcAffixData, mergedAffixData));
//
//        if (baseAffixData.contains(AffixHelper.RARITY)) {
//            mergedAffixData.putString(AffixHelper.RARITY, baseAffixData.getString(AffixHelper.RARITY));
//        }
//
//        mergedAffixData.put(SocketHelper.GEMS, mergeGems(srcAffixData, mergedAffixData, base, SocketHelper.getSockets(base)));
//
//        resultTag.put(AffixHelper.AFFIX_DATA, mergedAffixData);
//
//        resultTag.putBoolean(Fallen.AugmentMisc.AFFIX_COMBINED, true);
//
//        resultTag.remove(Fallen.AugmentMisc.AUGMENT_DATA);

        return result;
    }

    public void mergeAffixScrolls(ItemStack src, ItemStack result) {
//        ItemAffixes baseAffixes = result.getOrDefault(Apoth.Components.AFFIXES, ItemAffixes.EMPTY);
//        ItemAffixes srcAffixes  = src.getOrDefault(Apoth.Components.AFFIXES, ItemAffixes.EMPTY);
//
//        ItemAffixes.Builder builder = baseAffixes.toBuilder();
//        srcAffixes.entrySet().forEach((entry) -> builder.put(entry.getKey(), entry.getFloatValue()));
//
//        ItemScrollAffixes.Builder builder_s = result.getOrDefault(Fallen.DataComponents.SCROLL_AFFIXES, ItemScrollAffixes.EMPTY).toBuilder();
//        ItemScrollAffixes srcScrollAffixes  = src.getOrDefault(Fallen.DataComponents.SCROLL_AFFIXES, ItemScrollAffixes.EMPTY);
//
//        srcScrollAffixes.
//        ListTag baseScrollAffixes = baseAffixes.getList(ErasureRecipe.TAG_SCROLL_AFFIXES, CompoundTag.TAG_STRING);
//        Set<String> affixesSet = baseScrollAffixes.stream().map(Tag::getAsString).collect(Collectors.toSet());
//        int baseScrollSlotsUsed = baseAffixes.getInt(ErasureRecipe.TAG_SCROLL_SLOTS_USED);
//        ListTag srcScrollAffixes = srcAffixes.getList(ErasureRecipe.TAG_SCROLL_AFFIXES, CompoundTag.TAG_STRING);
//        int maxSlots = ModConfig.MAX_SCROLL_SLOTS.get();
//
//        for (int i = 0; i < srcScrollAffixes.size(); i++) {
//            String affix = srcScrollAffixes.getString(i);
//            if (affixesSet.add(affix)) {
//                baseScrollSlotsUsed++;
//                if (baseScrollSlotsUsed >= maxSlots) {
//                    stack.putInt(ErasureRecipe.TAG_SCROLL_SLOTS_USED, baseScrollSlotsUsed);
//                    break;
//                }
//            }
//        }
//        ListTag newList = new ListTag();
//        for (String s : affixesSet) {
//            newList.add(StringTag.valueOf(s));
//        }
//        stack.put(ErasureRecipe.TAG_SCROLL_AFFIXES, newList);
    }

    public Tag mergeGems(CompoundTag srcAffixData, CompoundTag mergedAffixData, ItemStack base, int sockets) {
//        if (srcAffixData == null || sockets <= 0) return new ListTag();
//
//        ListTag mergedGems = mergedAffixData.getList(SocketHelper.GEMS, 10).copy();
//        ListTag srcGems = srcAffixData.getList(SocketHelper.GEMS, 10).copy();
//
//        int[] tiers = TieredSocketHelper.getSocketTiers(base);
//        boolean[] occupied = new boolean[mergedGems.size()];
//        for (int i = 0; i < mergedGems.size(); i++) {
//            occupied[i] = !mergedGems.getCompound(i).getCompound("tag").isEmpty();
//        }
//
//        TieredSocketMode mode = ModConfig.TIERED_SOCKET_MODE.get();
//
//        for (Tag tag : srcGems) {
//            CompoundTag gemEntry = (CompoundTag) tag;
//            CompoundTag gemTag = gemEntry.getCompound("tag");
//            if (gemTag.isEmpty()) continue;
//
//            ResourceLocation gemId = ResourceLocation.tryParse(gemTag.getString("gem"));
//            if (gemId == null) continue;
//
//            Gem gem = GemRegistry.INSTANCE.getValue(gemId);
//            if (gem == null || !gem.isUnique()) continue;
//
//            int gemOrdinal = resolveGemRarityOrdinal(gemEntry);
//            int socketIndex = TieredSocketHelper.getFirstCompatibleEmptySocket(tiers, occupied, gemOrdinal, mode);
//            if (socketIndex < 0) continue;
//
//            mergedGems.set(socketIndex, tag);
//            occupied[socketIndex] = true;
//        }
//
//        return mergedGems;
        return null;
    }

    private int resolveGemRarityOrdinal(CompoundTag gemEntry) {
//        ItemStack gemStack = GemItem.createStack();
//        DynamicHolder<LootRarity> holder = AffixHelper.getRarity(gemStack);
//        return holder.isBound() ? holder.get().ordinal() : -1;
        return 0;
    }

    public Tag mergeAffixes(CompoundTag srcAffixData, CompoundTag mergedAffixData) {
//        if (srcAffixData != null && srcAffixData.contains(AffixHelper.AFFIXES, Tag.TAG_COMPOUND)) {
//            CompoundTag srcAffixes = srcAffixData.getCompound(AffixHelper.AFFIXES);
//            CompoundTag mergedAffixes = mergedAffixData.getCompound(AffixHelper.AFFIXES).copy();
//
//            for (String key : srcAffixes.getAllKeys()) {
//                if (!mergedAffixes.contains(key)) {
//                    mergedAffixes.putFloat(key, srcAffixes.getFloat(key));
//                } else {
//                    float value = mergedAffixes.getFloat(key);
//                    if (key.equals(SocketBonusAffix.ID.toString())) {
//                        mergedAffixes.putFloat(key, Mth.clamp(value + srcAffixes.getFloat(key) + 1, 0, 1.5f));
//                    } else {
//                        mergedAffixes.putFloat(key, Mth.clamp(value + srcAffixes.getFloat(key), 0, 1f));
//                    }
//                }
//            }
//            return mergedAffixes;
//        }
//
//
//        return new CompoundTag();
        return null;
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return width * height >= 3;
    }

    @Override
    public ItemStack getResultItem(HolderLookup.Provider provider) {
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
        return Fallen.RecipeSerializers.CONFLUENCE.get();
    }
}
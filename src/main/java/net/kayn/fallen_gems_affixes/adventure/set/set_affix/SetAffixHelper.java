package net.kayn.fallen_gems_affixes.adventure.set.set_affix;

import dev.shadowsoffire.apotheosis.affix.AffixHelper;
import dev.shadowsoffire.apotheosis.loot.LootCategory;
import dev.shadowsoffire.apotheosis.loot.LootRarity;
import dev.shadowsoffire.apotheosis.loot.RarityRegistry;
import dev.shadowsoffire.placebo.reload.DynamicHolder;
import dev.shadowsoffire.placebo.util.CachedObject;
import dev.shadowsoffire.placebo.util.CachedObject.CachedObjectSource;
import net.kayn.fallen_gems_affixes.Fallen;
import net.kayn.fallen_gems_affixes.FallenGemsAffixes;
import net.kayn.fallen_gems_affixes.adventure.set.bonus.def.SetBonus;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.rtxyd.fallen.lib.runtime.forgemod.network.BoundHolder;

import javax.annotation.Nullable;
import java.util.Collections;
import java.util.List;

public final class SetAffixHelper {
    public static final ResourceLocation SET_AFFIX_CACHED_OBJECT = FallenGemsAffixes.id("set_affixes");

    public static void applySetAffix(ItemStack stack, SetAffixInstance instance) {
        stack.set(Fallen.DataComponents.SET_AFFIXES, ItemSetAffixEntry.of(instance));
    }

    public static List<SetAffixInstance> getSetAffix(ItemStack stack) {
        if (Fallen.FGARegistries.SET_AFFIX_REGISTRY.getValues().isEmpty() || stack.isEmpty()) return Collections.emptyList();
        return CachedObjectSource.getOrCreate(stack, SET_AFFIX_CACHED_OBJECT, SetAffixHelper::getSetAffixImpl, CachedObject.hashComponents(Fallen.DataComponents.SET_AFFIXES));
    }

    @Nullable
    public static SetAffix extractSetAffix(ItemStack stack) {
        if (Fallen.FGARegistries.SET_AFFIX_REGISTRY.getValues().isEmpty() || stack.isEmpty()) return null;
        List<SetAffixInstance> setAffix = CachedObjectSource.getOrCreate(stack, SET_AFFIX_CACHED_OBJECT, SetAffixHelper::getSetAffixImpl, CachedObject.hashComponents(Fallen.DataComponents.SET_AFFIXES));
        if (setAffix.isEmpty()) return null;
        return setAffix.getFirst().afx();
    }

    private static List<SetAffixInstance> getSetAffixImpl(ItemStack stack) {
        ItemSetAffixEntry setAffix = stack.getOrDefault(Fallen.DataComponents.SET_AFFIXES, ItemSetAffixEntry.EMPTY);
        if (!setAffix.isValid()) return Collections.emptyList();
        BoundHolder<SetAffix> affix = setAffix.affix();
        DynamicHolder<LootRarity> rarity = AffixHelper.getRarity(stack);
        if (!rarity.isBound()) rarity = RarityRegistry.INSTANCE.holder(RarityRegistry.getSortedRarities().getFirst());

        LootCategory cat = LootCategory.forItem(stack);
        if (!affix.isValid() || !affix.get().canApplyTo(stack, cat, rarity.get())) return Collections.emptyList();
        SetAffixRegistry.SetAffixToken token = Fallen.FGARegistries.SET_AFFIX_REGISTRY.getTokenByAffix(affix);
        return List.of(new SetAffixInstance(token, stack, rarity, affix.get().getBonus(), 0.5f));
    }

    @Nullable
    public static BoundHolder<SetBonus> getSetBonus(ItemStack stack) {
        SetAffix affix = extractSetAffix(stack);
        if (affix == null) return null;
        return affix.getBonus();
    }

    public static boolean hasSetAffix(ItemStack stack) {
        return extractSetAffix(stack) != null;
    }

    private SetAffixHelper() {}
}
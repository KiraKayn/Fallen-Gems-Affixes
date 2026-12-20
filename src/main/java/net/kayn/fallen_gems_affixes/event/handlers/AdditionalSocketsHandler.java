package net.kayn.fallen_gems_affixes.event.handlers;

import dev.shadowsoffire.apotheosis.Apoth;
import dev.shadowsoffire.apotheosis.affix.Affix;
import dev.shadowsoffire.apotheosis.affix.AffixHelper;
import dev.shadowsoffire.apotheosis.affix.ItemAffixes;
import dev.shadowsoffire.apotheosis.loot.LootRarity;
import dev.shadowsoffire.apotheosis.loot.RarityRegistry;
import dev.shadowsoffire.placebo.reload.DynamicHolder;
import net.kayn.fallen_gems_affixes.Fallen;
import net.kayn.fallen_gems_affixes.adventure.affix.SocketBonusAffix;
import net.kayn.fallen_gems_affixes.event.SpecialAffixEvents;
import net.minecraft.world.item.ItemStack;
import net.rtxyd.fallen.lib.runtime.forgemod.util.Fingerprints;
import net.rtxyd.fallen.lib.runtime.forgemod.util.ItemStackCakyHandler;

public class AdditionalSocketsHandler {

    public static int getAdditionalSocketsByAffix(ItemStack stack) {
        return ItemStackCakyHandler.resolve(stack,
                Fallen.CakyKeys.ADDITIONAL_SOCKET_AFFIX,
                AdditionalSocketsHandler::getAdditionalSocketsA, a -> SpecialAffixEvents.getExtraSocketState(a).get());
    }

    public static boolean isAffixCombined(ItemStack stack) {
        return stack.getOrDefault(Fallen.DataComponents.AFFIX_COMBINED, false);
    }

    private static int getAdditionalSocketsA(ItemStack stack) {
        if (stack.isEmpty()) return 0;
        ItemAffixes affixes = stack.getOrDefault(Apoth.Components.AFFIXES, ItemAffixes.EMPTY);
        if (!affixes.isEmpty()) {
            DynamicHolder<LootRarity> rarity = AffixHelper.getRarity(stack);
            if (rarity.is(Fallen.Common.FABLED_ID)) {
                rarity = RarityRegistry.getMaterialRarity(Apoth.Items.GODFORGED_PEARL.value());
            }
            if (!rarity.isBound()) {
                rarity = RarityRegistry.INSTANCE.holder(RarityRegistry.getSortedRarities().getFirst());
            }
            for(DynamicHolder<Affix> affix : affixes.keySet()) {
                if (affix.isBound() && affix.get() instanceof SocketBonusAffix socketBonusAffix) {
                    float lvl = affixes.getLevel(affix);
                    return socketBonusAffix.getBonusSockets(rarity.get(), lvl);
                }
            }
        }
        return 0;
    }
}
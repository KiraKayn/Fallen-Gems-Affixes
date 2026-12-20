package net.kayn.fallen_gems_affixes.event;

import dev.shadowsoffire.apotheosis.Apoth;
import dev.shadowsoffire.apotheosis.affix.*;
import dev.shadowsoffire.apotheosis.loot.LootCategory;
import dev.shadowsoffire.apotheosis.loot.LootRarity;
import dev.shadowsoffire.apotheosis.loot.RarityRegistry;
import dev.shadowsoffire.apotheosis.socket.SocketHelper;
import dev.shadowsoffire.placebo.reload.DynamicHolder;
import dev.shadowsoffire.placebo.util.CachedObject;
import net.kayn.fallen_gems_affixes.Fallen;
import net.kayn.fallen_gems_affixes.adventure.set.set_affix.SetAffixHelper;
import net.kayn.fallen_gems_affixes.attachment.augment.AugmentHelper;
import net.kayn.fallen_gems_affixes.attachment.augment.LiveAugments;
import net.kayn.fallen_gems_affixes.attachment.augment.ToModifyAffixes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.rtxyd.fallen.lib.runtime.forgemod.addon.apotheosis.event.AffixApplyEvent;
import net.rtxyd.fallen.lib.runtime.forgemod.addon.apotheosis.event.AffixCacheRefreshEvent;
import net.rtxyd.fallen.lib.runtime.forgemod.addon.apotheosis.event.AffixGetFinishEvent;
import net.rtxyd.fallen.lib.runtime.forgemod.addon.apotheosis.event.AffixSetEvent;
import net.rtxyd.fallen.lib.runtime.forgemod.util.ItemStackCakyHandler;
import net.rtxyd.fallen.lib.util.MutableInteger;

import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;

import static net.kayn.fallen_gems_affixes.Fallen.Misc.FABLED_ID;

@EventBusSubscriber
public class SpecialAffixEvents {

    @SubscribeEvent
    private static void onAffixApply(AffixApplyEvent event) {
        AffixInstance inst = event.getAffix();
        ItemStack stack = event.getItem();
        ToModifyAffixes tma = SpecialAffixEvents.getToModifyAffixes(stack);
        Optional<Float> diffOpt = tma.diffLevel(inst.affix());
        AffixInstance old = tma.getInput().get(inst.affix());
        diffOpt.ifPresent(aFloat -> event.setAffix(inst.withNewLevel(aFloat + old.level())));
    }

    @SubscribeEvent
    private static void onAffixSet(AffixSetEvent event) {
        ToModifyAffixes tma = SpecialAffixEvents.getToModifyAffixes(event.getItem());
        ItemAffixes.Builder builder = event.getBuilder();
        for (AffixInstance value : tma.getInput().values()) {
            Optional<Float> diffOpt = tma.diffLevel(value.affix());
            if (diffOpt.isEmpty()) continue;
            float level = builder.getLevel(value.affix());
            if (level == value.level()) {
                builder.upgrade(value.affix(), level + diffOpt.get());
            }
        }
    }

    // it triggers *in* affix cache logic chain, to block or manually refresh the cache
    // better don't change original cache.
    @SubscribeEvent
    private static void inAffixCacheRefresh(AffixCacheRefreshEvent event) {
        ItemStack stack = event.getItem();
        if (stack.isEmpty()) return;
        getExtraSocketState(stack).addAndGet(1);

        DynamicHolder<LootRarity> rarityHolder = AffixHelper.getRarity(stack);
        if (!rarityHolder.isBound()) return;

        if (!Fallen.Common.FABLED_ID.equals(rarityHolder.getId())) return;
        if (!SetAffixHelper.hasSetAffix(stack)) return;

        ItemAffixes affixes = stack.getOrDefault(Apoth.Components.AFFIXES, ItemAffixes.EMPTY);

        if (affixes.isEmpty()) {
            event.setCacheAffixes(Collections.emptyMap());
            return;
        }

        LootCategory cat = LootCategory.forItem(stack);
        Map<DynamicHolder<Affix>, AffixInstance> result = new HashMap<>();

        for (DynamicHolder<Affix> affixHolder : affixes.keySet()) {
            if (!affixHolder.isBound()) continue;

            float lvl = affixes.getLevel(affixHolder);
            DynamicHolder<LootRarity> effectiveRarity = findBestCompatibleRarity(affixHolder.get(), stack, cat);
            if (effectiveRarity == null) continue;
            result.put(affixHolder, new AffixInstance(affixHolder, lvl, effectiveRarity, stack));
        }

        event.setCacheAffixes(Collections.unmodifiableMap(result));
        getToModifyAffixesRefresh(event.getItem(), event.getAffixes());
    }

    // it triggers at getAffixes return, can modify the affix instances or check them.
    @SubscribeEvent(priority = EventPriority.LOWEST)
    private static void onAffixGetFinish(AffixGetFinishEvent event) {
        ItemStack stack = event.getItem();
        ToModifyAffixes toModifyAffixes = getToModifyAffixes(stack);
        if (toModifyAffixes == ToModifyAffixes.EMPTY) return;
        var augs = AugmentHelper.getAugments(stack);
        if (toModifyAffixes.getFactor() != augs || toModifyAffixes.getInput() != event.getAffixesView()) {
            toModifyAffixes = getToModifyAffixesManualRefresh(stack, event.getAffixesView(), augs);
        }
        event.setTransientAffixes(toModifyAffixes.getOutput());
    }

    public static MutableInteger getExtraSocketState(ItemStack stack) {
        return ItemStackCakyHandler.resolve(stack, Fallen.CakyKeys.EXTRA_SOCKETS_VERSION, a -> new MutableInteger(0), a -> 0);
    }

    private static DynamicHolder<LootRarity> findBestCompatibleRarity(Affix affix, ItemStack stack, LootCategory cat) {
        List<LootRarity> ordered = RarityRegistry.getSortedRarities();
        for (int i = ordered.size() - 1; i >= 0; i--) {
            LootRarity rarity = ordered.get(i);
            ResourceLocation key = RarityRegistry.INSTANCE.getKey(rarity);
            if (FABLED_ID.equals(key)) continue;
            if (affix.canApplyTo(stack, cat, rarity)) return RarityRegistry.INSTANCE.holder(rarity);
        }
        return null;
    }

    public static Map<DynamicHolder<Affix>, AffixInstance> getAffixesFromComponent(ItemStack stack) {
        if (AffixRegistry.INSTANCE.getValues().isEmpty()) {
            return Collections.emptyMap(); // Don't enter getAffixesImpl if the affixes haven't loaded yet.
        }
        return CachedObject.CachedObjectSource.getOrCreate(stack, AffixHelper.AFFIX_CACHED_OBJECT, AffixHelper::getAffixesImpl, CachedObject.hashComponents(Apoth.Components.AFFIXES, Apoth.Components.RARITY));
    }

    public static ToModifyAffixes getToModifyAffixes(ItemStack stack) {
        return ItemStackCakyHandler.resolve(stack, Fallen.CakyKeys.TO_MODIFY_AFFIXES_OBJECT,
                s -> getToModifyAffixesA(stack, getAffixesFromComponent(stack)),
                i -> getTmaFingerprintRefresher(i).get());
    }

    private static AtomicInteger getTmaFingerprintRefresher(ItemStack stack) {
        return ItemStackCakyHandler.resolve(stack, Fallen.CakyKeys.TO_MODIFY_AFFIXES_VERSION, s -> new AtomicInteger(), i -> 0);
    }

    private static ToModifyAffixes getToModifyAffixes(ItemStack stack, Map<DynamicHolder<Affix>, AffixInstance> affixes) {
        return ItemStackCakyHandler.resolve(stack, Fallen.CakyKeys.TO_MODIFY_AFFIXES_OBJECT, s -> getToModifyAffixesA(s, affixes), i -> getTmaFingerprintRefresher(i).get());
    }

    private static ToModifyAffixes getToModifyAffixesRefresh(ItemStack stack, Map<DynamicHolder<Affix>, AffixInstance> affixes) {
        return ItemStackCakyHandler.resolve(stack, Fallen.CakyKeys.TO_MODIFY_AFFIXES_OBJECT, s -> getToModifyAffixesA(s, affixes), i -> getTmaFingerprintRefresher(i).incrementAndGet());
    }

    private static ToModifyAffixes getToModifyAffixesA(ItemStack stack, Map<DynamicHolder<Affix>, AffixInstance> affixes) {
        if (stack.isEmpty()) return ToModifyAffixes.EMPTY;
        LiveAugments augments = AugmentHelper.getAugments(stack);
        if (affixes.isEmpty() || augments.isEmpty()) return ToModifyAffixes.EMPTY;
        return new ToModifyAffixes(affixes, augments);
    }

    private static ToModifyAffixes getToModifyAffixesManualRefresh(ItemStack stack, Map<DynamicHolder<Affix>, AffixInstance> affixes, LiveAugments augments) {
        return ItemStackCakyHandler.resolve(stack, Fallen.CakyKeys.TO_MODIFY_AFFIXES_OBJECT, s -> new ToModifyAffixes(affixes, augments), i -> getTmaFingerprintRefresher(i).incrementAndGet());
    }
}

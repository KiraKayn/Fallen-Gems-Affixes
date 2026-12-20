package net.kayn.fallen_gems_affixes.item;

import dev.shadowsoffire.apotheosis.Apoth;
import dev.shadowsoffire.apotheosis.affix.Affix;
import dev.shadowsoffire.apotheosis.affix.AffixInstance;
import dev.shadowsoffire.apotheosis.affix.AffixRegistry;
import dev.shadowsoffire.apotheosis.loot.LootCategory;
import dev.shadowsoffire.apotheosis.loot.LootRarity;
import dev.shadowsoffire.placebo.reload.DynamicHolder;
import net.kayn.fallen_gems_affixes.Fallen;
import net.kayn.fallen_gems_affixes.adventure.scroll.ScrollAffixComp;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.neoforged.neoforge.common.util.AttributeTooltipContext;
import net.rtxyd.fallen.lib.runtime.forgemod.util.GameLifecycleHelper;
import net.rtxyd.fallen.lib.runtime.forgemod.util.ItemStackCakyHandler;
import org.jetbrains.annotations.Nullable;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public class AffixScrollItem extends Item {
    public AffixScrollItem(Properties properties) {
        super(properties);
    }

    public static ItemStack createScroll(DynamicHolder<Affix> affix, DynamicHolder<LootRarity> rarity, float level) {
        ItemStack stack = new ItemStack(Fallen.ModItems.AFFIX_SCROLL.get());
        stack.set(Fallen.DataComponents.SCROLL_AFFIX_COMP, new ScrollAffixComp(affix, rarity, level));
        return stack;
    }

    private static Set<LootCategory> getMaybeCategories(ItemStack stack) {
        return ItemStackCakyHandler.resolve(stack, Fallen.CakyKeys.AFFIX_SCROLL_CACHE, AffixScrollItem::computeMaybeCategories, a -> 0);
    }

    private static Set<LootCategory> computeMaybeCategories(ItemStack stack) {
        ScrollAffixComp comp = stack.get(Fallen.DataComponents.SCROLL_AFFIX_COMP);
        if (comp == null) return Collections.emptySet();
        DynamicHolder<Affix> affix = comp.affix();
        DynamicHolder<LootRarity> rarity = comp.rarity();
        Set<LootCategory> validCats = new LinkedHashSet<>();
        for (Holder<LootCategory> cat : Apoth.BuiltInRegs.LOOT_CATEGORY.asHolderIdMap()) {
            if (!cat.isBound() && cat.value().isNone()) continue;
            if (affix.get().canApplyTo(ItemStack.EMPTY, cat.value(), rarity.get())) {
                validCats.add(cat.value());
            }
        }
        return validCats;
    }

    @Nullable
    public static DynamicHolder<Affix> getAffix(ItemStack stack) {
        ScrollAffixComp comp = stack.get(Fallen.DataComponents.SCROLL_AFFIX_COMP);
        if (comp == null) return null;
        return comp.affix();
    }

    public static boolean hasAffix(ItemStack stack) {
        return stack.has(Fallen.DataComponents.SCROLL_AFFIX_COMP);
    }

    @Nullable
    public static DynamicHolder<LootRarity> getAffixRarity(ItemStack stack) {
        ScrollAffixComp comp = stack.get(Fallen.DataComponents.SCROLL_AFFIX_COMP);
        if (comp == null) return null;
        return comp.rarity();
    }

    @Nullable
    private static LootCategory getAffixCategory(Affix affix, LootRarity rarity, ItemStack stack, float level) {
        for (Holder<LootCategory> cat : Apoth.BuiltInRegs.LOOT_CATEGORY.asHolderIdMap()) {
            if (!cat.isBound()) continue;
            LootCategory ca = cat.value();
            if (affix.canApplyTo(stack, ca, rarity)) {
                return ca;
            }
        }
        return null;
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return stack.has(Fallen.DataComponents.SCROLL_AFFIX_COMP);
    }

    @Override
    public Component getName(ItemStack stack) {
        DynamicHolder<LootRarity> rarity = getAffixRarity(stack);
        if (rarity != null && rarity.isBound()) {
            Component rarityName = Component.translatable("rarity." + rarity.getId());
            Component baseName = Component.translatable("item.fallen_gems_affixes.affix_scroll");
            return Component.empty()
                    .append(rarityName)
                    .append(Component.literal(" "))
                    .append(baseName)
                    .withStyle(Style.EMPTY.withColor(rarity.get().color()));
        }
        return super.getName(stack);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag tooltipFlag) {
        super.appendHoverText(stack, context, tooltip, tooltipFlag);
        ScrollAffixComp comp = stack.get(Fallen.DataComponents.SCROLL_AFFIX_COMP);
        if (comp == null) return;
        DynamicHolder<Affix> affix = comp.affix();
        DynamicHolder<LootRarity> rarity = comp.rarity();
        float affixLevel = comp.level();
        if (affix.isBound() && rarity.isBound()) {
            if (rarity.is(Fallen.Misc.FABLED_ID)) return;
            AttributeTooltipContext ctx = AttributeTooltipContext.of(GameLifecycleHelper.getClientPlayer(), context, tooltipFlag);
            AffixInstance inst = new AffixInstance(affix, affixLevel, rarity, stack);
            MutableComponent desc = MutableComponent.create(affix.get().getAugmentingText(inst, ctx).getContents());
            desc.getSiblings().clear();

            tooltip.add(desc.withStyle(ChatFormatting.GRAY));
            tooltip.add(Component.translatable("rarity." + rarity.getId()).withStyle(Style.EMPTY.withColor(rarity.get().color())));
            tooltip.add(Component.translatable("item.fallen_gems_affixes.affix_scroll.tooltip").withStyle(ChatFormatting.GRAY));
            Set<LootCategory> validCats = getMaybeCategories(stack);

            if (!validCats.isEmpty() && validCats.size() < Apoth.BuiltInRegs.LOOT_CATEGORY.size() - 1) {
                List<String> catNames = validCats.stream()
                        .map(cat -> Component.translatable(cat.getDescId()).getString())
                        .toList();
                tooltip.add(Component.literal("Maybe Categories...?").withStyle(Style.EMPTY));
                tooltip.add(Component.literal(String.join(", ", catNames))
                        .withStyle(Style.EMPTY.withColor(rarity.get().color())));
            }
        }
        else {
            tooltip.add(Component.translatable("item.fallen_gems_affixes.affix_scroll.empty").withStyle(ChatFormatting.DARK_GRAY));
            tooltip.add(Component.translatable("item.fallen_gems_affixes.affix_scroll.tooltip").withStyle(ChatFormatting.GRAY));
        }
    }
}
package net.kayn.fallen_gems_affixes.adventure.affix;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.shadowsoffire.apotheosis.affix.Affix;
import dev.shadowsoffire.apotheosis.affix.AffixDefinition;
import dev.shadowsoffire.apotheosis.affix.AffixInstance;
import dev.shadowsoffire.apotheosis.loot.LootCategory;
import dev.shadowsoffire.apotheosis.loot.LootRarity;
import dev.shadowsoffire.placebo.util.StepFunction;
import net.kayn.fallen_gems_affixes.adventure.affix.special.AfflictedAffix;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.util.AttributeTooltipContext;

import java.util.Map;
import java.util.Set;

public class ManaReturnAffix extends Affix {

    public static final Codec<ManaReturnAffix> CODEC = RecordCodecBuilder.create(inst ->
            inst.group(
                    affixDef(),
                    LootRarity.mapCodec(Data.CODEC).fieldOf("values").forGetter(a -> a.values),
                    LootCategory.SET_CODEC.fieldOf("categories").forGetter(a -> a.categories)
            ).apply(inst, ManaReturnAffix::new));

    protected final Map<LootRarity, Data> values;
    protected final Set<LootCategory> categories;

    public ManaReturnAffix(AffixDefinition def, Map<LootRarity, Data> values, Set<LootCategory> categories) {
        super(def);
        this.values = values;
        this.categories = categories;
    }

    @Override
    public Codec<? extends Affix> getCodec() { return CODEC; }

    @Override
    public boolean canApplyTo(ItemStack stack, LootCategory cat, LootRarity rarity) {
        if (!this.values.containsKey(rarity)) return false;
        return this.categories.isEmpty() || this.categories.contains(cat);
    }

    @Override
    public MutableComponent getDescription(AffixInstance inst, AttributeTooltipContext ctx) {
        float pctChance = this.getChance(inst.getRarity(), inst.level());
        float pctReturn = this.getReturnPercent(inst.getRarity(), inst.level());
        return Component.translatable(
                "affix.fallen_gems_affixes.mana_return.desc",
                fmt(pctChance * 100),
                fmt(pctReturn * 100));
    }

    @Override
    public Component getAugmentingText(AffixInstance inst, AttributeTooltipContext ctx) {
        MutableComponent comp = this.getDescription(inst, ctx);
        float minChance  = this.getChance(inst.getRarity(), 0);
        float maxChance  = this.getChance(inst.getRarity(), 1);
        float minReturn  = this.getReturnPercent(inst.getRarity(), 0);
        float maxReturn  = this.getReturnPercent(inst.getRarity(), 1);
        return comp.append(valueBounds(
                Component.literal(fmt(minChance * 100) + "% / " + fmt(minReturn * 100) + "%"),
                Component.literal(fmt(maxChance * 100) + "% / " + fmt(maxReturn * 100) + "%")));
    }

    public float getChance(LootRarity rarity, float level) {
        Data data = values.get(rarity);
        return data != null ? data.chance.get(level) : 0f;
    }

    public float getReturnPercent(LootRarity rarity, float level) {
        Data data = values.get(rarity);
        return data != null ? data.returnPercent.get(level) : 0f;
    }

    public record Data(StepFunction chance, StepFunction returnPercent) {
        public static Codec<Data> CODEC = RecordCodecBuilder.create(inst ->
                inst.group(
                        StepFunction.CODEC.fieldOf("chance").forGetter(a -> a.chance),
                        StepFunction.CODEC.fieldOf("return_percent").forGetter(a -> a.returnPercent)
                ).apply(inst, Data::new));
    }
}
package net.kayn.fallen_gems_affixes.adventure.affix;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.shadowsoffire.apotheosis.affix.Affix;
import dev.shadowsoffire.apotheosis.affix.AffixDefinition;
import dev.shadowsoffire.apotheosis.affix.AffixInstance;
import dev.shadowsoffire.apotheosis.loot.LootCategory;
import dev.shadowsoffire.apotheosis.loot.LootRarity;
import dev.shadowsoffire.placebo.util.StepFunction;
import net.kayn.fallen_gems_affixes.adventure.affix.special.AdaptiveAffix;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.util.AttributeTooltipContext;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public class SpellFocusAffix extends Affix {

    public static final Codec<SpellFocusAffix> CODEC = RecordCodecBuilder.create(inst -> inst
            .group(
                    affixDef(),
                    LootRarity.mapCodec(Data.CODEC).fieldOf("values").forGetter(a -> a.values),
                    LootCategory.SET_CODEC.fieldOf("categories").forGetter(a -> a.categories))
            .apply(inst, SpellFocusAffix::new));

    protected final Map<LootRarity, Data> values;
    protected final Set<LootCategory> categories;

    private record FocusState(String spellId, UUID targetId, int stacks) {
        FocusState withStacks(int newStacks) {
            return new FocusState(spellId, targetId, newStacks);
        }
    }

    private static final Map<UUID, FocusState> FOCUS_STATES = new HashMap<>();

    public SpellFocusAffix(AffixDefinition def,
                           Map<LootRarity, Data> values,
                           Set<LootCategory> categories) {
        super(def);
        this.values    = values;
        this.categories     = categories;
    }

    public float onSpellDamage(LivingEntity caster, LivingEntity target,
                               String spellId, LootRarity rarity, float level) {
        UUID casterId = caster.getUUID();
        UUID targetId = target.getUUID();

        FocusState state = FOCUS_STATES.get(casterId);

        int newStacks;
        if (state != null && state.spellId().equals(spellId) && state.targetId().equals(targetId)) {
            int max = (int) getMaxStacks(rarity, level);
            newStacks = Math.min(state.stacks() + 1, max);
        } else {
            newStacks = 1;
        }

        FOCUS_STATES.put(casterId, new FocusState(spellId, targetId, newStacks));

        if (newStacks < 2) return 1.0f;
        Data fn = values.get(rarity);
        return fn != null ? 1.0f + fn.bonusPerStack.get(level) * (newStacks - 1) : 1f;
    }

    public static void clearState(UUID casterUUID) {
        FOCUS_STATES.remove(casterUUID);
    }

    private float getMaxStacks(LootRarity rarity, float level) {
        Data fn = values.get(rarity);
        return fn != null ? fn.maxStack.get(level) : 5f;
    }

    @Override
    public boolean canApplyTo(ItemStack stack, LootCategory cat, LootRarity rarity) {
        if (cat.isNone()) return false;
        return (categories.isEmpty() || categories.contains(cat)) && values.containsKey(rarity);
    }

    @Override
    public MutableComponent getDescription(AffixInstance inst, AttributeTooltipContext ctx) {
        float bonusPerStack = values.get(inst.getRarity()).bonusPerStack.get(inst.level());
        int max             = (int) getMaxStacks(inst.getRarity(), inst.level());
        return Component.translatable(
                "affix.fallen_gems_affixes.spell_focus.desc",
                Affix.fmt(bonusPerStack * 100f),
                max
        ).withStyle(ChatFormatting.YELLOW);
    }

    @Override
    public Codec<? extends Affix> getCodec() {
        return CODEC;
    }

    public record Data(StepFunction bonusPerStack, StepFunction maxStack) {
        public static final Codec<Data> CODEC = RecordCodecBuilder.create(inst ->
                inst.group(
                        StepFunction.CODEC.fieldOf("bonus_per_stack").forGetter(a -> a.bonusPerStack),
                        StepFunction.CODEC.fieldOf("max_stack").forGetter(a -> a.maxStack)
                ).apply(inst, Data::new));
    }
}
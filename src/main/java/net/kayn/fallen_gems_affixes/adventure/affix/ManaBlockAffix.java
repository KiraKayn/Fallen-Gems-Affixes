package net.kayn.fallen_gems_affixes.adventure.affix;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.shadowsoffire.apotheosis.affix.Affix;
import dev.shadowsoffire.apotheosis.affix.AffixDefinition;
import dev.shadowsoffire.apotheosis.affix.AffixInstance;
import dev.shadowsoffire.apotheosis.loot.LootCategory;
import dev.shadowsoffire.apotheosis.loot.LootRarity;
import dev.shadowsoffire.placebo.util.StepFunction;
import io.redspace.ironsspellbooks.api.magic.MagicData;
import io.redspace.ironsspellbooks.api.registry.AttributeRegistry;
import net.kayn.fallen_gems_affixes.adventure.affix.special.AfflictedAffix;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.util.AttributeTooltipContext;

import java.util.Map;
import java.util.Set;

public class ManaBlockAffix extends Affix {

    public static final Codec<ManaBlockAffix> CODEC = RecordCodecBuilder.create(inst -> inst
            .group(
                    affixDef(),
                    LootRarity.mapCodec(Data.CODEC).fieldOf("values").forGetter(a -> a.values),
                    Codec.FLOAT.fieldOf("least_mana").forGetter(a -> a.leastMana),
                    LootCategory.SET_CODEC.fieldOf("categories").forGetter(a -> a.categories))
            .apply(inst, ManaBlockAffix::new));

    protected final Map<LootRarity, Data> values;
    protected final float leastMana;
    protected final Set<LootCategory> categories;

    public ManaBlockAffix(AffixDefinition def,
                          Map<LootRarity, Data> values,
                          float leastMana,
                          Set<LootCategory> categories) {
        super(def);
        this.values    = values;
        this.leastMana = leastMana;
        this.categories = categories;
    }

    @Override
    public float onHurt(AffixInstance inst, DamageSource src, LivingEntity ent, float amount) {
        if (!(ent instanceof Player player)) return amount;

        MagicData magicData = MagicData.getPlayerMagicData(player);
        float mana = magicData.getMana();

        if (mana <= leastMana) return amount;

        float maxMana = (float) player.getAttributeValue(AttributeRegistry.MAX_MANA);
        if (maxMana <= 0f) return amount;

        LootRarity rarity = inst.getRarity();
        float level = inst.level();
        Data data = values.get(rarity);
        float reductionFactor = data.reductionFactor.get(level);
        float reduction = amount * reductionFactor;
        float drainFactor = data.drainFactor.get(level);
        float baseDrain = maxMana * drainFactor;

        if (baseDrain + reduction > mana) {
            reduction = mana - leastMana;
        }

        float actualDrain = baseDrain + reduction;
        float newMana = Math.max(mana - actualDrain, leastMana);
        magicData.setMana(newMana);

        return amount - reduction;
    }

    @Override
    public boolean canApplyTo(ItemStack stack, LootCategory cat, LootRarity rarity) {
        if (cat.isNone()) return false;
        return (categories.isEmpty() || categories.contains(cat)) && values.containsKey(rarity);
    }

    @Override
    public MutableComponent getDescription(AffixInstance inst, AttributeTooltipContext ctx) {
        LootRarity rarity = inst.getRarity();
        float level = inst.level();
        Data data = values.get(rarity);
        float reductionFactor = data.reductionFactor.get(level);
        float drainFactor = data.drainFactor.get(level);
        return Component.translatable(
                "affix.fallen_gems_affixes.mana_block.desc",
                Affix.fmt(leastMana),
                Affix.fmt(reductionFactor * 100f),
                Affix.fmt(drainFactor * 100f)
        ).withStyle(ChatFormatting.YELLOW);
    }

    @Override
    public Codec<? extends Affix> getCodec() {
        return CODEC;
    }

    public record Data(StepFunction reductionFactor, StepFunction drainFactor) {
        public static Codec<Data> CODEC = RecordCodecBuilder.create(inst ->
                inst.group(
                        StepFunction.CODEC.fieldOf("reduction_factor").forGetter(a -> a.reductionFactor),
                        StepFunction.CODEC.fieldOf("drain_factor").forGetter(a -> a.drainFactor)
                ).apply(inst, Data::new));
    }
}
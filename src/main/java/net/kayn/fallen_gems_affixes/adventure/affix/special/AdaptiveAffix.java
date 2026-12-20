package net.kayn.fallen_gems_affixes.adventure.affix.special;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.shadowsoffire.apotheosis.affix.Affix;
import dev.shadowsoffire.apotheosis.affix.AffixDefinition;
import dev.shadowsoffire.apotheosis.affix.AffixInstance;
import dev.shadowsoffire.apotheosis.loot.LootCategory;
import dev.shadowsoffire.apotheosis.loot.LootRarity;
import net.kayn.fallen_gems_affixes.Fallen;
import net.kayn.fallen_gems_affixes.FallenGemsAffixes;
import net.kayn.fallen_gems_affixes.adventure.entity.EntityAffixBehavior;
import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.util.AttributeTooltipContext;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

public class AdaptiveAffix extends Affix implements EntityAffixBehavior {

    public static final Codec<AdaptiveAffix> CODEC = RecordCodecBuilder.create(inst -> inst
            .group(
                    affixDef(),
                    LootRarity.mapCodec(Data.CODEC).fieldOf("values").forGetter(a -> a.values),
                    LootCategory.SET_CODEC.fieldOf("categories").forGetter(a -> a.categories))
            .apply(inst, AdaptiveAffix::new));
    public static final ResourceLocation TYPE = FallenGemsAffixes.id("adaptive");

    protected final Map<LootRarity, Data> values;
    protected final Set<LootCategory> categories;

    public AdaptiveAffix(AffixDefinition def, Map<LootRarity, Data> values, Set<LootCategory> categories) {
        super(def);
        this.values = values;
        this.categories = categories;
    }

    @Override
    public float onHurt(AffixInstance inst, DamageSource src, LivingEntity ent, float amount) {
        ResourceLocation damageTypeId = ent.level().registryAccess()
                .registryOrThrow(Registries.DAMAGE_TYPE)
                .getKey(src.type());
        if (damageTypeId == null) return amount;

        LootRarity rarity = inst.getRarity();
        long gameTime = ent.level().getGameTime();
        Data data = values.get(rarity);
        float perHit  = data.reductionPerHit;
        float max     = data.maxReduction;
        int duration  = data.durationTicks;

        AdaptiveMapAttach map = getAttach(ent, true);
        AdaptiveMapValue adaptiveMapValue = map.map.computeIfAbsent(damageTypeId, e -> new AdaptiveMapValue());

        float currentReduction;
        if (gameTime > adaptiveMapValue.endTime) {
            currentReduction = perHit;
        } else {
            currentReduction = Math.min(adaptiveMapValue.currentReduction + perHit, max);
        }
        adaptiveMapValue.currentReduction = currentReduction;
        adaptiveMapValue.endTime = gameTime + duration;
        return amount * (1f - currentReduction);
    }

    @Override
    public boolean canApplyTo(ItemStack stack, LootCategory cat, LootRarity rarity) {
        if (cat.isNone()) return false;
        return (categories.isEmpty() || categories.contains(cat)) && values.containsKey(rarity);
    }

    @Override
    public MutableComponent getDescription(AffixInstance inst, AttributeTooltipContext ctx) {
        LootRarity rarity = inst.getRarity();
        Data data = values.getOrDefault(rarity, Data.DEFAULT);
        float perHit  = data.reductionPerHit;
        float max     = data.maxReduction;
        int duration  = data.durationTicks;
        return Component.translatable(
                "affix.fallen_gems_affixes.adaptive.desc",
                Affix.fmt(perHit * 100f),
                Affix.fmt(max * 100f),
                Affix.fmt(duration)
        ).withStyle(ChatFormatting.YELLOW);
    }

    @Override
    public Codec getCodec() {
        return CODEC;
    }

    public record Data(float reductionPerHit, float maxReduction, int durationTicks) {
        public static final Data DEFAULT = new Data(0.03f, 0.25f, 100);
        public static Codec<Data> CODEC = RecordCodecBuilder.create(inst ->
                inst.group(
                        Codec.FLOAT.fieldOf("reduction_per_hit").forGetter(a -> a.reductionPerHit),
                        Codec.FLOAT.fieldOf("max_reduction").forGetter(a -> a.maxReduction),
                        Codec.INT.fieldOf("duration_ticks").forGetter(a -> a.durationTicks)
                ).apply(inst, Data::new));
    }

    public static class AdaptiveMapValue {
        private float currentReduction;
        private long endTime = -1L;
    }
    public static class AdaptiveMapAttach {
        private Map<ResourceLocation, AdaptiveMapValue> map = new HashMap<>();
    }

    public static @Nullable AdaptiveAffix.AdaptiveMapAttach getAttach(LivingEntity entity) {
        return getAttach(entity, false);
    }

    public static AdaptiveMapAttach getAttach(LivingEntity entity, boolean create) {
        if (!create && !entity.hasData(Fallen.AttachmentTypes.ADAPTIVE_ATTACH)) return null;
        return entity.getData(Fallen.AttachmentTypes.ADAPTIVE_ATTACH);
    }

    public static void removeAttach(LivingEntity entity) {
        entity.removeData(Fallen.AttachmentTypes.ADAPTIVE_ATTACH);
    }
}
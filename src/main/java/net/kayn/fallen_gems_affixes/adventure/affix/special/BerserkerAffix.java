package net.kayn.fallen_gems_affixes.adventure.affix.special;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.shadowsoffire.apotheosis.affix.Affix;
import dev.shadowsoffire.apotheosis.affix.AffixDefinition;
import dev.shadowsoffire.apotheosis.affix.AffixHelper;
import dev.shadowsoffire.apotheosis.affix.AffixInstance;
import dev.shadowsoffire.apotheosis.loot.LootCategory;
import dev.shadowsoffire.apotheosis.loot.LootRarity;
import dev.shadowsoffire.placebo.util.StepFunction;
import net.kayn.fallen_gems_affixes.Fallen;
import net.kayn.fallen_gems_affixes.FallenGemsAffixes;
import net.kayn.fallen_gems_affixes.adventure.entity.EntityAffixBehavior;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.common.util.AttributeTooltipContext;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import org.jetbrains.annotations.Nullable;

import java.util.Map;
import java.util.Set;
import java.util.UUID;

public class BerserkerAffix extends Affix implements EntityAffixBehavior {

    public static final Codec<BerserkerAffix> CODEC = RecordCodecBuilder.create(inst -> inst
            .group(
                    affixDef(),
                    LootRarity.mapCodec(StepFunction.CODEC).fieldOf("values").forGetter(a -> a.values),
                    LootCategory.SET_CODEC.fieldOf("categories").forGetter(a -> a.categories))
            .apply(inst, BerserkerAffix::new));
    public static final ResourceLocation TYPE = FallenGemsAffixes.id("berserker");

    protected final Map<LootRarity, StepFunction> values;
    protected final Set<LootCategory> categories;

    public BerserkerAffix(AffixDefinition def,
                          Map<LootRarity, StepFunction> values,
                          Set<LootCategory> categories) {
        super(def);
        this.values = values;
        this.categories  = categories;
    }

    @Override
    public void doPostAttack(AffixInstance inst, LivingEntity user, @Nullable Entity target) {
        if (!(target instanceof LivingEntity living)) return;
        UUID targetId   = living.getUUID();

        BerserkerAttach state = getAttach(user, true);
        if (state.targetId.equals(targetId)) {
            state.stacks += 1;
        } else {
            state.stacks = 1;
        }
        state.targetId = targetId;
    }

    public static float getDamageBonus(LivingEntity attacker) {
        @Nullable BerserkerAffix.BerserkerAttach state = getAttach(attacker);
        if (state == null || state.stacks < 2) return 0f;

        float bonusPerStack = 0f;
        for (ItemStack stack : attacker.getAllSlots()) {
            for (AffixInstance inst : AffixHelper.getAffixes(stack).values()) {
                if (!inst.isValid()) continue;
                if (!(inst.affix().get() instanceof BerserkerAffix affix)) continue;
                bonusPerStack += affix.values.get(inst.getRarity()).get(inst.level());
            }
        }
        return bonusPerStack * (state.stacks - 1);
    }

    @SubscribeEvent
    public static void onLivingHurt(LivingIncomingDamageEvent event) {
        if (event.getEntity().level().isClientSide()) return;
        Entity attacker = event.getSource().getEntity();

        if (event.getEntity() instanceof LivingEntity defender) {
            boolean hasAffix = false;
            for (ItemStack stack : defender.getAllSlots()) {
                if (AffixHelper.getAffixes(stack).values().stream()
                        .anyMatch(inst -> inst.isValid() && inst.affix().get() instanceof BerserkerAffix)) {
                    hasAffix = true;
                    break;
                }
            }
            if (hasAffix) {
                removeAttach(defender);
            }
        }

        if (attacker instanceof LivingEntity living) {
            @Nullable BerserkerAffix.BerserkerAttach state = getAttach(living);
            if (state == null) return;

            float totalBonus = getDamageBonus(living);
            if (totalBonus > 0f) {
                event.setAmount(event.getAmount() * (1f + totalBonus));
            }
        }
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
        return Component.translatable(
                "affix.fallen_gems_affixes.berserker.desc",
                Affix.fmt(values.get(rarity).get(level) * 100f)
        ).withStyle(ChatFormatting.YELLOW);
    }

    @Override
    public Codec getCodec() {
        return CODEC;
    }

    public static class BerserkerAttach {
        private UUID targetId;
        private int stacks = 0;
    }

    public static @Nullable BerserkerAttach getAttach(LivingEntity entity) {
        return getAttach(entity, false);
    }

    public static BerserkerAttach getAttach(LivingEntity entity, boolean create) {
        if (!create && !entity.hasData(Fallen.AttachmentTypes.BERSERKER_ATTACH)) return null;
        return entity.getData(Fallen.AttachmentTypes.BERSERKER_ATTACH);
    }

    public static void removeAttach(LivingEntity entity) {
        entity.removeData(Fallen.AttachmentTypes.BERSERKER_ATTACH);
    }
}
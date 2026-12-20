package net.kayn.fallen_gems_affixes.adventure.affix;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.shadowsoffire.apotheosis.affix.Affix;
import dev.shadowsoffire.apotheosis.affix.AffixDefinition;
import dev.shadowsoffire.apotheosis.affix.AffixInstance;
import dev.shadowsoffire.apotheosis.loot.LootCategory;
import dev.shadowsoffire.apotheosis.loot.LootRarity;
import dev.shadowsoffire.placebo.codec.PlaceboCodecs;
import io.redspace.ironsspellbooks.api.magic.MagicData;
import io.redspace.ironsspellbooks.api.registry.SpellRegistry;
import io.redspace.ironsspellbooks.api.spells.AbstractSpell;
import net.kayn.fallen_gems_affixes.FallenGemsAffixes;
import net.kayn.fallen_gems_affixes.compat.iss.SpellEvents;
import net.kayn.fallen_gems_affixes.util.DelayedTaskScheduler;
import net.kayn.fallen_gems_affixes.util.MiscUtil;
import net.kayn.fallen_gems_affixes.util.SpellCastUtil;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringUtil;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.neoforged.neoforge.common.util.AttributeTooltipContext;

import javax.annotation.Nullable;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class SpellCastAffix extends Affix {

    public static final Codec<SpellCastAffix> CODEC = RecordCodecBuilder.create(inst -> inst.group(
            affixDef(),
            SpellRegistry.REGISTRY.byNameCodec().fieldOf("spell").forGetter(affix -> affix.spell),
            TriggerType.CODEC.fieldOf("trigger").forGetter(affix -> affix.trigger),
            LootRarity.mapCodec(TriggerData.CODEC).fieldOf("values").forGetter(affix -> affix.values),
            Codec.INT.optionalFieldOf("cooldown", 0).forGetter(affix -> affix.cooldown),
            LootCategory.SET_CODEC.fieldOf("categories").forGetter(affix -> affix.categories),
            TargetType.CODEC.optionalFieldOf("target").forGetter(affix -> affix.target)
    ).apply(inst, SpellCastAffix::new));

    protected final AbstractSpell spell;
    public final TriggerType trigger;
    protected final Map<LootRarity, TriggerData> values;
    protected final int cooldown;
    protected final Set<LootCategory> categories;
    public final Optional<TargetType> target;

    public SpellCastAffix(AffixDefinition def, AbstractSpell spell, TriggerType trigger,
                          Map<LootRarity, TriggerData> values, int cooldown,
                          Set<LootCategory> categories, Optional<TargetType> target) {
        super(def);
        this.spell = spell;
        this.trigger = trigger;
        this.values = values;
        this.cooldown = cooldown;
        this.categories = categories;
        this.target = target;
    }

    private int getCooldown(LootRarity rarity) {
        TriggerData data = this.values.get(rarity);
        if (data != null && data.cooldown() >= 0) return data.cooldown();
        return this.cooldown;
    }

    public void triggerSpell(LivingEntity caster, LivingEntity target, LootRarity rarity, int spellLevelOverride) {
        if (SpellCastUtil.isCurrentlyTriggering(caster)) return;

        TriggerData data = this.values.get(rarity);
        if (data == null || caster.level().isClientSide()) return;

        int spellLevel = spellLevelOverride > 0 ? spellLevelOverride : data.level().getRandomLevel(caster.getRandom());
        String spellId = this.spell.getSpellId();

        MagicData magicData = MagicData.getPlayerMagicData(caster);
        boolean hasActiveRecast = magicData.getPlayerRecasts().hasRecastForSpell(spellId);

        int cooldownTicks = Math.max(2, this.getCooldown(rarity));
        if (!hasActiveRecast && MiscUtil.isOnCooldown(this.id(), caster)) return;
        if (!hasActiveRecast) MiscUtil.startCooldown(this.id(), caster, cooldownTicks);

        DelayedTaskScheduler.schedule(caster.level(), 1, () -> {
            if (caster.isRemoved() || target == null || target.isRemoved()) return;

            SpellCastUtil.setTriggering(caster, true);
            try {
                if (caster.level() instanceof net.minecraft.server.level.ServerLevel sl) {
                    UUID lastTargetId = SpellCastUtil.getLastTarget(caster);
                    if (lastTargetId != null) {
                        Entity lastTarget = sl.getEntity(lastTargetId);
                        if (lastTarget instanceof LivingEntity le && !le.isRemoved()) le.invulnerableTime = 0;
                    }
                }
                target.invulnerableTime = 0;
                SpellCastUtil.castSpell(caster, this.spell, spellLevel, target);
            } catch (Exception e) {
                StackTraceElement top = e.getStackTrace()[0];
                if (top.getMethodName().startsWith("irons_Restrictions")) {
                    FallenGemsAffixes.LOGGER.warn("Spell cast failed due to: irons_Restrictions");
                } else {
                    FallenGemsAffixes.LOGGER.warn("Spell {} cast failed due to: {}", this.spell, e);
                }
            } finally {
                Objects.requireNonNull(caster.level().getServer()).execute(() -> SpellCastUtil.setTriggering(caster, false));
            }
        });
    }

    private LivingEntity determineTarget(LivingEntity caster, LivingEntity defaultTarget) {
        return this.target.map(targetType -> targetType == TargetType.SELF ? caster : defaultTarget)
                .orElse(defaultTarget);
    }

    @Override
    public Codec<? extends Affix> getCodec() { return CODEC; }

    @Override
    public boolean canApplyTo(ItemStack stack, LootCategory cat, LootRarity rarity) {
        return (this.categories.isEmpty() || this.categories.contains(cat)) && this.values.containsKey(rarity);
    }

    @Override
    public MutableComponent getDescription(AffixInstance inst, AttributeTooltipContext ctx) {
        return buildDescription(inst.getRarity(), inst.level());
    }

    @Override
    public Component getAugmentingText(AffixInstance inst, AttributeTooltipContext ctx) {
        return buildDescription(inst.getRarity(), inst.level());
    }

    private MutableComponent buildDescription(LootRarity rarity, float affixLevel) {
        TriggerData data = this.values.get(rarity);
        if (data == null) return Component.empty();

        int spellLevel = data.level().min() + Math.round(affixLevel * (data.level().max() - data.level().min()));
        Component coloredSpellName = this.spell.getDisplayName(null).copy()
                .append(" ").append(Component.translatable("enchantment.level." + spellLevel))
                .withStyle(this.spell.getSchoolType().getDisplayName().getStyle());

        boolean isSelfCast = this.target.map(t -> t == TargetType.SELF).orElse(false);
        MutableComponent comp = this.trigger.toComponent(coloredSpellName, isSelfCast);

        int cooldownTicks = this.getCooldown(rarity);
        if (cooldownTicks != 0) {
            Component cd = Component.translatable("affix.apotheosis.cooldown",
                    StringUtil.formatTickDuration(cooldownTicks, 20f));
            comp = comp.append(" ").append(cd);
        }
        return comp;
    }

    @Override
    public void doPostAttack(AffixInstance inst, LivingEntity user, @Nullable Entity target) {
        if (this.trigger == TriggerType.MELEE_HIT && target instanceof LivingEntity livingTarget) {
            LivingEntity actualTarget = determineTarget(user, livingTarget);
            triggerSpell(user, actualTarget, inst.getRarity(), 0);
        }
    }

    @Override
    public void doPostHurt(AffixInstance inst, LivingEntity user, DamageSource source) {
        if (this.trigger == TriggerType.HURT) {
            Entity attacker = source.getEntity();
            LivingEntity defaultTarget = this.target
                    .map(t -> t == TargetType.TARGET && attacker instanceof LivingEntity le ? le : user)
                    .orElse(user);
            LivingEntity actualTarget = determineTarget(user, defaultTarget);
            triggerSpell(user, actualTarget, inst.getRarity(), 0);
        }
    }

    @Override
    public void onProjectileImpact(float level, LootRarity rarity, Projectile proj,
                                   HitResult res, HitResult.Type type) {
        if (this.trigger == TriggerType.PROJECTILE_HIT && type == HitResult.Type.ENTITY &&
                res instanceof EntityHitResult entityHit &&
                entityHit.getEntity() instanceof LivingEntity hitEntity &&
                proj.getOwner() instanceof LivingEntity owner) {
            LivingEntity actualTarget = determineTarget(owner, hitEntity);
            triggerSpell(owner, actualTarget, rarity, 0);
        }
    }

    public enum TriggerType {
        SPELL_DAMAGE("spell_damage"),
        SPELL_HEAL("spell_heal"),
        MELEE_HIT("melee_hit"),
        PROJECTILE_HIT("projectile_hit"),
        HURT("hurt");

        public static final Codec<TriggerType> CODEC = PlaceboCodecs.enumCodec(TriggerType.class);
        private final String id;
        TriggerType(String id) { this.id = id; }

        public MutableComponent toComponent(Component spellName, boolean isSelfCast) {
            String key = "affix.fallen_gems_affixes.trigger." + this.id + (isSelfCast ? ".self" : "");
            return Component.translatable(key, spellName);
        }
    }

    public enum TargetType {
        SELF, TARGET;
        public static final Codec<TargetType> CODEC = PlaceboCodecs.enumCodec(TargetType.class);
    }

    public record LevelRange(int min, int max) {
        public static final Codec<LevelRange> CODEC = RecordCodecBuilder.create(inst ->
                inst.group(
                        Codec.INT.fieldOf("min").forGetter(LevelRange::min),
                        Codec.INT.fieldOf("max").forGetter(LevelRange::max)
                ).apply(inst, LevelRange::new));

        public int getRandomLevel(RandomSource random) {
            return min + random.nextInt(max - min + 1);
        }
    }

    public record TriggerData(LevelRange level, int cooldown) {
        public static final Codec<TriggerData> CODEC = RecordCodecBuilder.create(inst -> inst.group(
                LevelRange.CODEC.fieldOf("level").forGetter(TriggerData::level),
                Codec.INT.optionalFieldOf("cooldown", -1).forGetter(TriggerData::cooldown)
        ).apply(inst, TriggerData::new));
    }
}
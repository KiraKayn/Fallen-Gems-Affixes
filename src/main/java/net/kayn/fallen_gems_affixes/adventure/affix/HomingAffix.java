package net.kayn.fallen_gems_affixes.adventure.affix;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.shadowsoffire.apotheosis.affix.Affix;
import dev.shadowsoffire.apotheosis.affix.AffixDefinition;
import dev.shadowsoffire.apotheosis.affix.AffixInstance;
import dev.shadowsoffire.apotheosis.loot.LootCategory;
import dev.shadowsoffire.apotheosis.loot.LootRarity;
import dev.shadowsoffire.placebo.util.StepFunction;
import net.kayn.fallen_gems_affixes.util.DelayedTaskScheduler;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.util.AttributeTooltipContext;

import java.util.Comparator;
import java.util.Map;
import java.util.Set;

public class HomingAffix extends Affix {

    public static final float SEARCH_RANGE = 20f;
    public static final String KEY_TURN_RATE = "fga:homing_turn_rate";
    public static final String KEY_DISABLE = "fag:homing_disable";

    public static final Codec<HomingAffix> CODEC = RecordCodecBuilder.create(inst ->
            inst.group(
                    affixDef(),
                    LootRarity.mapCodec(StepFunction.CODEC).fieldOf("values").forGetter(a -> a.values),
                    LootCategory.SET_CODEC.fieldOf("categories").forGetter(a -> a.categories)
            ).apply(inst, HomingAffix::new));

    protected final Map<LootRarity, StepFunction> values;
    protected final Set<LootCategory> categories;

    public HomingAffix(AffixDefinition def, Map<LootRarity, StepFunction> values, Set<LootCategory> categories) {
        super(def);
        this.values = values;
        this.categories  = categories;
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
        float turnRate = getTurnRate(inst.getRarity(), inst.level());
        return Component.translatable(
                "affix.fallen_gems_affixes.homing.desc",
                fmt(turnRate * 100));
    }

    @Override
    public Component getAugmentingText(AffixInstance inst, AttributeTooltipContext ctx) {
        MutableComponent comp = this.getDescription(inst, ctx);
        float min = getTurnRate(inst.getRarity(), 0);
        float max = getTurnRate(inst.getRarity(), 1);
        return comp.append(valueBounds(
                Component.literal(fmt(min * 100) + "%"),
                Component.literal(fmt(max * 100) + "%")));
    }

    public float getTurnRate(LootRarity rarity, float level) {
        StepFunction f = this.values.get(rarity);
        return f != null ? f.get(level) : 0f;
    }

    @Override
    public void onProjectileFired(AffixInstance inst, LivingEntity user, Projectile projectile) {
        if (!(projectile instanceof AbstractArrow arrow)) return;
        arrow.getPersistentData().putBoolean(KEY_DISABLE, false);
        float turnRate = getTurnRate(inst.getRarity(), inst.level());
        if (turnRate > 0f) {
            arrow.getPersistentData().putFloat(KEY_TURN_RATE, turnRate);
        }
        if (user.level() instanceof ServerLevel serverLevel) {
            repeatTickUntilDisable(serverLevel, arrow, 1);
        }
    }

    private static void repeatTickUntilDisable(ServerLevel level, AbstractArrow arrow, int tickCount) {
        DelayedTaskScheduler.schedule(level, 1, () -> {
            if (arrow.isAlive() && !arrow.getPersistentData().getBoolean(KEY_DISABLE)) {
                if (tickCount < 200 && tickHoming(arrow, level)) {
                    repeatTickUntilDisable(level, arrow, tickCount + 1);
                }
            }
        });
    }

    @Override
    public void onProjectileImpact(float level, LootRarity rarity, Projectile proj,
                                   HitResult res, HitResult.Type type) {
        proj.getPersistentData().putBoolean(KEY_DISABLE, true);
    }

    private static boolean tickHoming(AbstractArrow arrow, ServerLevel level) {
        float turnRate = arrow.getPersistentData().getFloat(KEY_TURN_RATE);
        if (turnRate <= 0f) return false;

        AABB box = arrow.getBoundingBox().inflate(SEARCH_RANGE);
        LivingEntity target = level.getEntitiesOfClass(LivingEntity.class, box,
                        e -> e.isAlive()
                                && !(e instanceof Player)
                                && e != arrow.getOwner())
                .stream()
                .min(Comparator.comparingDouble(e -> e.distanceToSqr(arrow)))
                .orElse(null);

        if (target == null) return true;

        Vec3 vel = arrow.getDeltaMovement();
        Vec3 horizontalVel = new Vec3(vel.x, 0, vel.z);
        double horizontalSpeed = horizontalVel.length();
        if (horizontalSpeed < 1e-6) return false;

        Vec3 toTarget = new Vec3(
                target.getX() - arrow.getX(),
                0,
                target.getZ() - arrow.getZ()
        ).normalize();

        Vec3 newHorizontal = horizontalVel.normalize()
                .lerp(toTarget, turnRate)
                .normalize()
                .scale(horizontalSpeed);

        Vec3 newVel = new Vec3(newHorizontal.x, vel.y, newHorizontal.z);

        arrow.setDeltaMovement(newVel);
        arrow.setYRot((float) (Math.toDegrees(Math.atan2(-newVel.x, newVel.z))));
        arrow.setXRot((float) (Math.toDegrees(Math.atan2(-newVel.y,
                Math.sqrt(newVel.x * newVel.x + newVel.z * newVel.z)))));
        return true;
    }
}
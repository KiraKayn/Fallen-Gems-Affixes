package net.kayn.fallen_gems_affixes.event.handlers;

import dev.shadowsoffire.apotheosis.affix.AffixHelper;
import net.kayn.fallen_gems_affixes.adventure.affix.ChainShotAffix;
import net.kayn.fallen_gems_affixes.adventure.affix.MultiShotAffix;
import net.kayn.fallen_gems_affixes.event.def.SpawnChainArrowEvent;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.common.NeoForge;

import java.util.Comparator;
import java.util.List;

public class BowEventsHandler {
    private static boolean firingExtraArrows = false;

    // multi shot
    public static void tryTriggerMultiShot(ServerPlayer player, ItemStack bow, int charge) {
        if (firingExtraArrows) return;
        ServerLevel serverLevel = player.serverLevel();
        float power   = BowItem.getPowerForTime(charge);
        if (power < 0.1f) return;

        int totalExtraShots = 0;
        boolean bypass      = false;

        for (var inst : AffixHelper.getAffixes(bow).values()) {
            if (!inst.isValid()) continue;
            if (inst.affix().get() instanceof MultiShotAffix affix) {
                totalExtraShots += affix.getExtraShots(inst.getRarity(), inst.level());
                if (affix.isBypassIframes(inst.getRarity())) bypass = true;
            }
        }
        if (totalExtraShots <= 0) return;

        final boolean bypassIframes = bypass;

        firingExtraArrows = true;
        try {
            for (int i = 1; i <= totalExtraShots; i++) {
                int   side      = (i % 2 == 1) ? 1 : -1;
                int   step      = (i + 1) / 2;
                float yawOffset = side * step * MultiShotAffix.SPREAD_DEGREES;

                AbstractArrow extraArrow = spawnExtraArrow(serverLevel, player, bow);
                if (extraArrow == null) continue;

                extraArrow.setPos(player.getX(), player.getEyeY() - 0.1, player.getZ());
                extraArrow.shootFromRotation(
                        player,
                        player.getXRot(),
                        player.getYRot() + yawOffset,
                        0.0f,
                        power * 3.0f,
                        1.0f);
                if (power == 1.0f) extraArrow.setCritArrow(true);
                extraArrow.pickup = AbstractArrow.Pickup.CREATIVE_ONLY;

                if (bypassIframes) {
                    extraArrow.getPersistentData().putBoolean(MultiShotAffix.KEY_BYPASS_IFRAMES, true);
                }

                serverLevel.addFreshEntity(extraArrow);
            }
        } finally {
            firingExtraArrows = false;
        }

        serverLevel.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.ARROW_SHOOT, SoundSource.PLAYERS,
                1.0f, 1.0f / (serverLevel.getRandom().nextFloat() * 0.4f + 1.2f) + power * 0.5f);
    }

    public static void tryTriggerChainShot(ServerLevel serverLevel, AbstractArrow killingArrow, LivingEntity deadEntity) {
        if (killingArrow.getPersistentData().getBoolean(ChainShotAffix.KEY_CHAIN_ARROW)) return;
        if (!(killingArrow.getOwner() instanceof LivingEntity living)) return;
        if (!killingArrow.getPersistentData().contains(ChainShotAffix.KEY_CACHED_RANGE)) return;

        float maxRange = killingArrow.getPersistentData().getFloat(ChainShotAffix.KEY_CACHED_RANGE);
        if (maxRange <= 0f) return;

        final float searchRange = maxRange;
        AABB searchBox = deadEntity.getBoundingBox().inflate(searchRange);
        List<LivingEntity> candidates = serverLevel.getEntitiesOfClass(
                LivingEntity.class,
                searchBox,
                e -> e != deadEntity
                        && e != living
                        && e.isAlive()
                        && !(e instanceof Player));

        if (candidates.isEmpty()) return;

        LivingEntity chainTarget = candidates.stream()
                .min(Comparator.comparingDouble(e -> e.distanceToSqr(deadEntity))).get();
        if (chainTarget == null) return;

        ItemStack sourceWeapon = AffixHelper.getSourceWeapon(killingArrow);
        AbstractArrow chainArrow = BowEventsHandler.spawnExtraArrow(serverLevel, living,
                sourceWeapon.isEmpty() ? living.getMainHandItem() : sourceWeapon);
        if (chainArrow == null) return;

        if (killingArrow instanceof Arrow killingTyped && chainArrow instanceof Arrow chainTyped) {
            CompoundTag killingNbt = killingTyped.saveWithoutId(new CompoundTag());
            CompoundTag chainNbt   = chainTyped.saveWithoutId(new CompoundTag());
            for (String key : List.of("Potion", "CustomPotionEffects", "CustomPotionColor")) {
                if (killingNbt.contains(key)) chainNbt.put(key, killingNbt.get(key).copy());
            }
            chainTyped.load(chainNbt);
        }

        chainArrow.setPos(living.getX(), living.getEyeY() - 0.1, living.getZ());

        double dx = chainTarget.getX() - living.getX();
        double dy = chainTarget.getY() + chainTarget.getBbHeight() * 0.5 - chainArrow.getY();
        double dz = chainTarget.getZ() - living.getZ();
        chainArrow.shoot(dx, dy, dz, 3.0f, 0f);

        chainArrow.setBaseDamage(1.0);

        if (!sourceWeapon.isEmpty()) {
            AffixHelper.copyToProjectile(sourceWeapon, chainArrow);
        }

        chainArrow.getPersistentData().putBoolean(ChainShotAffix.KEY_CHAIN_ARROW, true);
        chainArrow.pickup = AbstractArrow.Pickup.CREATIVE_ONLY;

        serverLevel.addFreshEntity(chainArrow);

        serverLevel.playSound(null, living.getX(), living.getY(), living.getZ(),
                SoundEvents.ARROW_SHOOT, SoundSource.PLAYERS, 0.6f, 1.4f);
    }

    // chain shot
    public static float tryGetChainShotDamage(LivingEntity target, AbstractArrow arrow, float damage) {
        if (arrow.getPersistentData().getBoolean(MultiShotAffix.KEY_BYPASS_IFRAMES)) {
            target.hurtTime         = 0;
            target.invulnerableTime = 0;
        }

        if (arrow.getOwner() instanceof LivingEntity living) {
            if (!arrow.getPersistentData().getBoolean(ChainShotAffix.KEY_CHAIN_ARROW)) {
                living.getPersistentData().putFloat(
                        ChainShotAffix.KEY_LAST_ARROW_DAMAGE, damage);
            } else {
                float stored = living.getPersistentData()
                        .getFloat(ChainShotAffix.KEY_LAST_ARROW_DAMAGE);
                if (stored > 0f) return stored;
            }
        }
        return damage;
    }
    public static AbstractArrow spawnExtraArrow(ServerLevel level, LivingEntity living, ItemStack bow) {
        SpawnChainArrowEvent event = new SpawnChainArrowEvent(living, bow, level);
        NeoForge.EVENT_BUS.post(event);
        if (event.getArrow() != null) return event.getArrow();

        Arrow arrow = new Arrow(EntityType.ARROW, level);
        arrow.setOwner(living);
        return arrow;
    }
}
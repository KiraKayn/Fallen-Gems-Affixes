package net.kayn.fallen_gems_affixes.event.handlers;

import dev.shadowsoffire.apotheosis.affix.AffixHelper;
import dev.shadowsoffire.apotheosis.socket.SocketHelper;
import net.kayn.fallen_gems_affixes.Fallen;
import net.kayn.fallen_gems_affixes.adventure.affix.ChainShotAffix;
import net.kayn.fallen_gems_affixes.adventure.entity.EntityAffixHelper;
import net.kayn.fallen_gems_affixes.attachment.augment.AugmentMeta;
import net.kayn.fallen_gems_affixes.config.ModConfig;
import net.kayn.fallen_gems_affixes.item.AugmentItem;
import net.kayn.fallen_gems_affixes.types.IAffixPlusEventReceiver;
import net.kayn.fallen_gems_affixes.types.IGemPlusEventsReceiver;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class DeathEventHandler {
    public static void triggerAffixes(ItemStack stack, LivingEntity entity, DamageSource source) {
        AffixHelper.getAffixes(stack).values()
                .forEach(a -> {
                    if (a.affix().get() instanceof IAffixPlusEventReceiver r) {
                        r.onLivingDeath(a, entity, source);
                    }
                });
    }
    public static void triggerGems(ItemStack stack, LivingEntity entity, DamageSource source) {
        SocketHelper.getGems(stack).streamValidGems()
                .forEach(a -> {
                    if (a.getBonus().get() instanceof IGemPlusEventsReceiver r) {
                        r.onLivingDeath(a, entity, source);
                    }
                });
    }
    public static void triggerEntityAffixes(LivingEntity entity, DamageSource source) {
        EntityAffixHelper.getAffixes(entity).values().forEach(
                a -> {
                    a.onDeath(source);
                }
        );
    }

    public static void tryTriggerUniversalBossDeath(Monster mob) {
        CompoundTag data = mob.getPersistentData();
        if (!data.getBoolean(Fallen.Misc.UNIVERSAL_BOSS_TAG)) return;
        String stored = data.getString(Fallen.Misc.FALLEN_RARITY_TAG);
        String path = stored.contains(":") ? stored.substring(stored.indexOf(':') + 1) : stored;
        if (!path.equals("fabled")) return;

        double chance = ModConfig.FABLED_AUGMENT_DROP_CHANCE.get();
        if (chance <= 0.0 || mob.getRandom().nextDouble() >= chance) return;

        List<AugmentMeta> augments = new ArrayList<>(Fallen.FGARegistries.AUGMENT_REGISTRY.getValues());
        if (augments.isEmpty()) return;

        AugmentMeta chosen = augments.get(mob.getRandom().nextInt(augments.size()));
        ItemStack drop = AugmentItem.createAugment(chosen);
        if (drop.isEmpty()) return;

        ItemEntity item = new ItemEntity(mob.level(), mob.getX(), mob.getY() + 0.5, mob.getZ(), drop);
        item.setPickUpDelay(10);
        mob.level().addFreshEntity(item);
    }
}

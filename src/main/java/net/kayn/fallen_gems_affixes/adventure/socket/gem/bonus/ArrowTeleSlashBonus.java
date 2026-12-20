package net.kayn.fallen_gems_affixes.adventure.socket.gem.bonus;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.shadowsoffire.apotheosis.socket.gem.GemClass;
import dev.shadowsoffire.apotheosis.socket.gem.GemInstance;
import dev.shadowsoffire.apotheosis.socket.gem.GemView;
import dev.shadowsoffire.apotheosis.socket.gem.Purity;
import dev.shadowsoffire.apotheosis.socket.gem.bonus.GemBonus;
import dev.shadowsoffire.placebo.util.StepFunction;
import io.redspace.ironsspellbooks.network.particles.TeleportParticlesPacket;
import net.kayn.fallen_gems_affixes.types.common.LivingEntitySetter;
import net.kayn.fallen_gems_affixes.util.DelayedTaskScheduler;
import net.kayn.fallen_gems_affixes.util.MiscUtil;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.*;
import net.neoforged.neoforge.common.util.AttributeTooltipContext;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class ArrowTeleSlashBonus extends GemBonus {

    public static final Codec<ArrowTeleSlashBonus> CODEC = RecordCodecBuilder.create(inst -> inst.group(
            gemClass(),
            Purity.mapCodec(TeleSlashData.CODEC).fieldOf("values").forGetter(b -> b.values)
    ).apply(inst, ArrowTeleSlashBonus::new));

    public final Map<Purity, TeleSlashData> values;

    public ArrowTeleSlashBonus(GemClass gemClass, Map<Purity, TeleSlashData> values) {
        super(gemClass);
        this.values = values;
    }

    @Override
    public Component getSocketBonusTooltip(GemView gem, AttributeTooltipContext context) {
        TeleSlashData data = this.values.get(gem.purity());
        return Component.translatable("bonus.fallen_gems_affixes.arrow_teleport.desc",
                Component.literal(String.format(Locale.ROOT, "%.1f", data.radius)).withStyle(ChatFormatting.YELLOW),
                Component.literal(formatSeconds(data.cooldown) + "s").withStyle(ChatFormatting.YELLOW)
        ).withStyle(ChatFormatting.YELLOW);
    }

    private static String formatSeconds(float v) {
        return v == (int) v ? String.valueOf((int) v) : String.format(Locale.ROOT, "%.1f", v);
    }

    @Override
    public void onProjectileImpact(GemInstance inst, Projectile proj, HitResult res) {
        if (!(proj instanceof AbstractArrow arrow)) return;
        if (arrow.getPersistentData().getBoolean("apoth.generated")) return;
        if (arrow.getTags().contains(ATS_COUNTED)) return;
        arrow.addTag(ATS_COUNTED);
        if (!(arrow.getOwner() instanceof ServerPlayer player)) return;

        ItemStack main = player.getMainHandItem();
        ItemStack off = player.getOffhandItem();
        Inventory inv = player.getInventory();

        if (main.isEmpty()) return;

        ArrowTeleSlashBonus finalBonus = (ArrowTeleSlashBonus) inst.getBonus().get();
        Purity purity1 = inst.purity();
        if (MiscUtil.isOnCooldown(finalBonus.getTypeKey(), player)) {
            return;
        }

        Vec3 destination = resolveDestination(res, arrow);
        if (destination == null) return;

        ServerLevel level = (ServerLevel) player.level();
        Vec3 from = player.position();
        Vec3 dir = destination.subtract(from);
        double length = dir.length();
        Vec3 stepDir = dir.normalize();
        double step = 1.0;
        int steps = (int) (length / step);
        if (steps > 50) return;

        List<LivingEntity> targets = new ArrayList<>();
        boolean hasTarget = false;
        TeleSlashData data = this.values.get(purity1);
        outer: for (int i = 0; i <= steps; i++) {

            Vec3 point = from.add(stepDir.scale(i * step));
            List<LivingEntity> entities = level.getEntitiesOfClass(
                    LivingEntity.class,
                    new AABB(point, point).inflate(data.radius),
                    e -> e != player && e.isAlive() && !e.isAlliedTo(player) && !(e instanceof Player)
            );
            if (!hasTarget && !entities.isEmpty()) {
                hasTarget = true;
            }
            for (LivingEntity e : entities) {
                if (!e.getTags().contains(ATS_COUNTED)) {
                    e.addTag(ATS_COUNTED);
                    targets.add(e);
                    if (targets.size() > 20) break outer;
                }
            }
        }

        if (!hasTarget) return;
        level.playSound(null, destination.x, destination.y, destination.z,
                SoundEvents.ENDERMAN_TELEPORT, player.getSoundSource(), 1.0f, 1.0f);
        level.playSound(null, destination.x, destination.y, destination.z,
                SoundEvents.PLAYER_ATTACK_SWEEP, player.getSoundSource(),
                1.0f, 0.85f + level.random.nextFloat() * 0.3f);
        level.sendParticles(ParticleTypes.REVERSE_PORTAL,
                destination.x, destination.y + 1.0, destination.z,
                20, 0.5, 0.8, 0.5, 0.05);

        for (LivingEntity entity : targets) {
            entity.removeTag("fga.ats_counted");
        }

        Vec3 arrowDir = arrow.getDeltaMovement();
        if (arrowDir.lengthSqr() > 1e-4) {
            player.lookAt(EntityAnchorArgument.Anchor.EYES,
                    destination.add(arrowDir.normalize()));
            player.setYHeadRot(player.getYRot());
        }

        player.teleportTo(destination.x, destination.y, destination.z);
        double d0 = -Mth.sin(player.getYRot() * ((float)Math.PI / 180F));
        double d1 = Mth.cos(player.getYRot() * ((float)Math.PI / 180F));
        level.sendParticles(ParticleTypes.SWEEP_ATTACK, player.getX() + d0, player.getY(0.5D), player.getZ() + d1, 4, d0, 0.0D, d1, 0.0D);

        PacketDistributor.sendToPlayersTrackingEntityAndSelf(player,
                new TeleportParticlesPacket(from, destination));

        inv.offhand.set(0, main);
        inv.setItem(inv.selected, off);

        DelayedTaskScheduler.schedule(level, 1, () -> {
            ItemStack main1 = player.getMainHandItem();
            ItemStack off1 = player.getOffhandItem();
            try {
                if (targets.isEmpty()) return;

                for (LivingEntity target : targets) {
                    if (!target.isAlive()) continue;
                    level.sendParticles(ParticleTypes.SWEEP_ATTACK,
                            target.getX(), target.getY() + target.getBbHeight() * 0.5, target.getZ(),
                            4, 0.3, 0.2, 0.3, 0.05);
                    level.sendParticles(ParticleTypes.DAMAGE_INDICATOR,
                            target.getX(), target.getY() + target.getBbHeight() * 0.75, target.getZ(),
                            3, 0.2, 0.2, 0.2, 0.1);
                    target.invulnerableTime = 0;
                    ((LivingEntitySetter) player).FGA$setAttackStrengthTicker(1000);
                    player.attack(target);
                }

                MiscUtil.startCooldown(finalBonus.getTypeKey(), player, data.cooldown * 20);
            } finally {
                inv.offhand.set(0, main1);
                inv.setItem(inv.selected, off1);
            }
        });
    }

    public static final String ATS_COUNTED = "fga.ats_counted";

    private static Vec3 resolveDestination(HitResult result, AbstractArrow arrow) {
        if (result instanceof EntityHitResult entityHit) {
            Vec3 dir = arrow.getDeltaMovement().normalize();
            return entityHit.getEntity().position().subtract(dir.scale(1.2));
        } else if (result instanceof BlockHitResult blockHit) {
            Vec3 hitPos = blockHit.getLocation();
            Vec3 normal = Vec3.atLowerCornerOf(blockHit.getDirection().getNormal());
            return hitPos.add(normal.scale(0.6));
        }
        return null;
    }

    @Override
    public boolean supports(Purity rarity) {
        return values.containsKey(rarity);
    }

    @Override
    public Codec<? extends GemBonus> getCodec() { return CODEC; }

    public static record TeleSlashData(int cooldown, float radius) {
        public static final Codec<TeleSlashData> CODEC = RecordCodecBuilder.create(inst -> inst.group(
                Codec.INT.fieldOf("cooldown").forGetter(b -> b.cooldown),
                Codec.FLOAT.fieldOf("radius").forGetter(b -> b.radius)
        ).apply(inst, TeleSlashData::new));
    }
}
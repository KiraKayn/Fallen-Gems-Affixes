package net.kayn.fallen_gems_affixes.adventure.socket.gem.bonus;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.shadowsoffire.apotheosis.socket.gem.GemClass;
import dev.shadowsoffire.apotheosis.socket.gem.GemInstance;
import dev.shadowsoffire.apotheosis.socket.gem.GemView;
import dev.shadowsoffire.apotheosis.socket.gem.Purity;
import dev.shadowsoffire.apotheosis.socket.gem.bonus.GemBonus;
import io.redspace.ironsspellbooks.api.registry.SchoolRegistry;
import io.redspace.ironsspellbooks.particle.BlastwaveParticleOptions;
import io.redspace.ironsspellbooks.registries.SoundRegistry;
import io.redspace.ironsspellbooks.util.ParticleHelper;
import net.kayn.fallen_gems_affixes.Fallen;
import net.kayn.fallen_gems_affixes.types.IGemPlusEventsReceiver;
import net.kayn.fallen_gems_affixes.util.MiscUtil;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.util.AttributeTooltipContext;

import java.util.*;

public class BloodNovaBonus extends GemBonus implements IGemPlusEventsReceiver {

    public static final Codec<BloodNovaBonus> CODEC = RecordCodecBuilder.create(inst -> inst.group(
            gemClass(),
            Purity.mapCodec(BloodNovaData.CODEC).fieldOf("values").forGetter(b -> b.values)
    ).apply(inst, BloodNovaBonus::new));

    private static final ResourceLocation BLEED_EFFECT =
            ResourceLocation.fromNamespaceAndPath("attributeslib", "bleeding");

    public final Map<Purity, BloodNovaData> values;

    public BloodNovaBonus(GemClass gemClass,
                          Map<Purity, BloodNovaData> values) {
        super(gemClass);
        this.values = values;
    }

    @Override
    public Component getSocketBonusTooltip(GemView gem, AttributeTooltipContext context) {
        Purity purity = gem.purity();
        BloodNovaData data = this.values.get(purity);
        float damagePct = data.damagePercent * 100;
        float healPct   = data.healPercent * 100;
        float radius    = data.radius;
        float bleedSec  = data.bleedDuration / 20f;
        float cooldown  = data.cooldown;

        return Component.translatable("bonus.fallen_gems_affixes.blood_nova.desc",
                Component.literal(String.format(Locale.ROOT, "%.0f%%", damagePct)).withStyle(ChatFormatting.YELLOW),
                Component.literal(String.format(Locale.ROOT, "%.1f", radius)).withStyle(ChatFormatting.YELLOW),
                Component.literal(String.format(Locale.ROOT, "%.1f", bleedSec)).withStyle(ChatFormatting.YELLOW),
                Component.literal(String.format(Locale.ROOT, "%.0f%%", healPct)).withStyle(ChatFormatting.YELLOW),
                Component.literal(formatSeconds(cooldown) + "s").withStyle(ChatFormatting.YELLOW)
        ).withStyle(ChatFormatting.YELLOW);
    }

    @Override
    public void onProjectileImpact(GemInstance inst, Projectile proj, HitResult res) {
        if (!(proj instanceof AbstractArrow arrow)) return;
        if (arrow.getPersistentData().getBoolean("apoth.generated")) return;
        if (arrow.getTags().contains("fga.bn_triggered")) return;
        arrow.addTag("fga.bn_triggered");

        if (!(res instanceof EntityHitResult entityHit)) return;
        Entity hitEntity = entityHit.getEntity();
        if (!(hitEntity instanceof LivingEntity target)) return;

        if (!(arrow.getOwner() instanceof ServerPlayer player)) return;

        ItemStack main = player.getMainHandItem();
        if (main.isEmpty()) return;

        BloodNovaBonus bonus = (BloodNovaBonus) inst.getBonus().get();
        Purity purity = inst.purity();
        if (MiscUtil.isOnCooldown(bonus.getTypeKey(), player)) return;
        BloodNovaData data = this.values.get(purity);
        MiscUtil.startCooldown(bonus.getTypeKey(), player, data.cooldown * 20);

        Vec3 center = target.position();
        ServerLevel level = (ServerLevel) player.level();
        float radius = data.radius;
        float healPercent = data.healPercent;
        int bleedTicks = data.bleedDuration;
        MobEffect bleed = BuiltInRegistries.MOB_EFFECT.get(BLEED_EFFECT);

        double arrowBaseDamage = arrow.getBaseDamage();
        float damage = (float) (arrowBaseDamage * data.damagePercent);

        List<LivingEntity> targets = level.getEntitiesOfClass(LivingEntity.class,
                new AABB(center, center).inflate(radius),
                e -> e != player && e.isAlive() && !e.isAlliedTo(player) && !(e instanceof Player));

        if (targets.isEmpty()) return;

        level.sendParticles(ParticleHelper.BLOOD, center.x, center.y + 0.25, center.z,
                100, 0.03, 0.4, 0.03, 0.4);
        level.sendParticles(ParticleHelper.BLOOD, center.x, center.y + 0.25, center.z,
                100, 0.03, 0.4, 0.03, 0.4);
        level.sendParticles(new BlastwaveParticleOptions(
                        SchoolRegistry.BLOOD.get().getTargetingColor(), radius),
                center.x, center.y + 0.25, center.z,
                1, 0, 0, 0, 0);
        level.playSound(null, center.x, center.y, center.z,
                SoundRegistry.BLOOD_EXPLOSION.get(), SoundSource.PLAYERS,
                3, player.getRandom().nextFloat() * 0.4f + 0.8f);

        for (LivingEntity victim : targets) {
            victim.invulnerableTime = 0;
            victim.hurt(player.level().damageSources().magic(), damage);
            if (victim.isAlive() && bleed != null) {
                victim.addEffect(new MobEffectInstance(BuiltInRegistries.MOB_EFFECT.wrapAsHolder(bleed), bleedTicks, 0, false, true));
            }
            float healAmount = victim.getMaxHealth() * healPercent;
            getAttach(victim).setPlayer(player).setHealAmount(healAmount);
        }
    }

    @Override
    public void onLivingDeath(GemInstance inst, LivingEntity entity, DamageSource source) {
        BloodNovaAttach data = getAttach(entity);
        if (data.player == null) return;
        Entity playerEntity = ((ServerLevel) entity.level()).getEntity(data.player);
        if (playerEntity instanceof Player player) {
            player.heal(data.healAmount);
            ((ServerLevel) player.level()).sendParticles(ParticleTypes.HEART,
                    player.getX(), player.getY() + player.getBbHeight(), player.getZ(),
                    3, 0.3, 0.3, 0.3, 0.1);
        }
    }

    private static String formatSeconds(float v) {
        return v == (int) v ? String.valueOf((int) v) : String.format(Locale.ROOT, "%.1f", v);
    }

    @Override
    public boolean supports(Purity purity) {
        return values.containsKey(purity);
    }

    @Override
    public Codec<? extends GemBonus> getCodec() {
        return CODEC;
    }

    public static record BloodNovaData(int cooldown, float radius, float damagePercent, float healPercent, int bleedDuration) {
        public static final Codec<BloodNovaData> CODEC = RecordCodecBuilder.create(inst -> inst.group(
                Codec.INT.fieldOf("cooldown").forGetter(b -> b.cooldown),
                Codec.FLOAT.fieldOf("radius").forGetter(b -> b.radius),
                Codec.FLOAT.fieldOf("damage_percent").forGetter(b -> b.damagePercent),
                Codec.FLOAT.fieldOf("heal_percent").forGetter(b -> b.healPercent),
                Codec.INT.fieldOf("bleed_duration").forGetter(b -> b.bleedDuration)
        ).apply(inst, BloodNovaData::new));
    }
    public static class BloodNovaAttach {
        private UUID player;
        private float healAmount;

        public UUID getPlayer() {
            return player;
        }

        public float getHealAmount() {
            return healAmount;
        }

        public BloodNovaAttach setHealAmount(float healAmount) {
            this.healAmount = healAmount;
            return this;
        }

        public BloodNovaAttach setPlayer(ServerPlayer player) {
            this.player = player.getUUID();
            return this;
        }
    }

    public static BloodNovaAttach getAttach(LivingEntity entity) {
        if (!entity.hasData(Fallen.AttachmentTypes.BLOOD_NOVA_ATTACH)) return new BloodNovaAttach();
        return entity.getData(Fallen.AttachmentTypes.BLOOD_NOVA_ATTACH);
    }
    public static void removeAttach(LivingEntity entity) {
        entity.removeData(Fallen.AttachmentTypes.BLOOD_NOVA_ATTACH);
    }
}
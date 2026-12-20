package net.kayn.fallen_gems_affixes.adventure.socket.gem.bonus;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.shadowsoffire.apotheosis.socket.gem.GemClass;
import dev.shadowsoffire.apotheosis.socket.gem.GemInstance;
import dev.shadowsoffire.apotheosis.socket.gem.GemView;
import dev.shadowsoffire.apotheosis.socket.gem.Purity;
import dev.shadowsoffire.apotheosis.socket.gem.bonus.GemBonus;
import io.redspace.ironsspellbooks.api.registry.SpellRegistry;
import io.redspace.ironsspellbooks.api.spells.AbstractSpell;
import net.kayn.fallen_gems_affixes.Fallen;
import net.kayn.fallen_gems_affixes.util.MiscUtil;
import net.kayn.fallen_gems_affixes.util.SpellCastUtil;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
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

import java.util.List;
import java.util.Locale;
import java.util.Map;

import static net.kayn.fallen_gems_affixes.util.SpellCastUtil.isCurrentlyTriggering;
import static net.kayn.fallen_gems_affixes.util.SpellCastUtil.setTriggering;

public class HolyMarkBonus extends GemBonus {

    public static final ResourceLocation SUNBEAM_ID =
            ResourceLocation.fromNamespaceAndPath("irons_spellbooks", "sunbeam");

    public static final Codec<HolyMarkBonus> CODEC = RecordCodecBuilder.create(inst -> inst.group(
            gemClass(),
            Purity.mapCodec(HolyMarkData.CODEC).fieldOf("values").forGetter(b -> b.values)
    ).apply(inst, HolyMarkBonus::new));

    public static final String HM_COUNTED = "fga.hm_counted";
    public static final int MAX_TARGETS = 8;

    public final Map<Purity, HolyMarkData> values;

    public HolyMarkBonus(GemClass gemClass,
                         Map<Purity, HolyMarkData> values) {
        super(gemClass);
        this.values = values;
    }

    @Override
    public Component getSocketBonusTooltip(GemView gem, AttributeTooltipContext context) {
        Purity purity = gem.purity();
        HolyMarkData data = this.values.get(purity);
        Component effectName = getSunbeamName();
        Component effectWithLevel = effectName == null
                ? Component.literal("Sunbeam")
                : ((MutableComponent) effectName)
                .append(Component.literal(" "))
                .append(Component.translatable("enchantment.level." + data.spellLevel));

        Component radiusText = Component.literal(String.format(Locale.ROOT, "%.1f", data.radius))
                .withStyle(ChatFormatting.YELLOW);
        Component cooldownText = Component.literal(formatSeconds(data.cooldown) + "s")
                .withStyle(ChatFormatting.YELLOW);

        return Component.translatable("bonus.fallen_gems_affixes.holy_mark.desc",
                effectWithLevel,
                radiusText,
                cooldownText
        ).withStyle(ChatFormatting.YELLOW);
    }

    private static Component getSunbeamName() {
        AbstractSpell spell = SpellRegistry.REGISTRY.get(SUNBEAM_ID);
        if (spell != null) {
            return Component.literal("Sunbeam")
                    .withStyle(spell.getSchoolType().getDisplayName().getStyle());
        }
        return null;
    }

    private static String formatSeconds(float v) {
        return v == (int) v ? String.valueOf((int) v) : String.format(Locale.ROOT, "%.1f", v);
    }

    @Override
    public void onProjectileImpact(GemInstance inst, Projectile proj, HitResult res) {
        if (!(proj instanceof AbstractArrow arrow)) return;
        if (arrow.getPersistentData().getBoolean("apoth.generated")) return;
        if (arrow.getTags().contains(HM_COUNTED)) return;
        arrow.addTag(HM_COUNTED);

        if (!(res instanceof EntityHitResult entityHit)) return;
        Entity hitEntity = entityHit.getEntity();
        if (!(hitEntity instanceof LivingEntity target)) return;

        if (!(arrow.getOwner() instanceof ServerPlayer player)) return;
        if (isCurrentlyTriggering(player)) return;

        ItemStack main = player.getMainHandItem();
        if (main.isEmpty()) return;

        HolyMarkBonus bonus = (HolyMarkBonus) inst.getBonus().get();
        Purity rarity = inst.purity();

        ServerLevel level = (ServerLevel) player.level();
        long now = level.getGameTime();

        if (MiscUtil.isOnCooldown(bonus.getTypeKey(), player)) return;

        long expiry = getAttach(target).expire;
        boolean markActive = now < expiry;
        HolyMarkData data = this.values.get(inst.purity());
        if (markActive) {
            removeAttach(target);
            MiscUtil.startCooldown(bonus.getTypeKey(), player, data.cooldown * 20);

            AbstractSpell sunbeam = SpellRegistry.REGISTRY.get(SUNBEAM_ID);
            if (sunbeam == null) return;

            int spellLevel = data.spellLevel;
            float radius = data.radius;
            Vec3 center = target.position();

            List<LivingEntity> enemies = level.getEntitiesOfClass(LivingEntity.class,
                    new AABB(center, center).inflate(radius),
                    e -> e != player && e.isAlive() && !e.isAlliedTo(player) && !(e instanceof Player));

            if (!enemies.isEmpty()) {
                List<LivingEntity> targets = enemies.subList(0, Math.min(enemies.size(), MAX_TARGETS));

                level.sendParticles(ParticleTypes.END_ROD, center.x, center.y + 1.0, center.z,
                        20, 0.5, 0.5, 0.5, 0.12);
                level.playSound(null, center.x, center.y, center.z,
                        SoundEvents.LIGHTNING_BOLT_THUNDER, player.getSoundSource(), 0.5f, 1.5f);

                setTriggering(player, true);
                try {
                    for (LivingEntity foe : targets) {
                        SpellCastUtil.castSpell(player, sunbeam, spellLevel, foe);
                    }
                } finally {
                    var server = player.level().getServer();
                    if (server != null) {
                        server.execute(() -> setTriggering(player, false));
                    } else {
                        setTriggering(player, false);
                    }
                }
            }
        } else {
            long newExpiry = now + data.markDuration;
            getAttach(target).setExpire(newExpiry);

            Vec3 pos = target.position();
            level.sendParticles(ParticleTypes.END_ROD, pos.x, pos.y + 0.5, pos.z,
                    12, 0.2, 0.4, 0.2, 0.05);
            level.playSound(null, pos.x, pos.y, pos.z,
                    SoundEvents.EXPERIENCE_ORB_PICKUP, player.getSoundSource(), 1.0f, 2.0f);
        }
    }

    @Override
    public boolean supports(Purity purity) {
        return values.containsKey(purity);
    }

    public static record HolyMarkData(int cooldown, float radius, int spellLevel, int markDuration) {
        public static final Codec<HolyMarkData> CODEC = RecordCodecBuilder.create(inst -> inst.group(
                Codec.INT.fieldOf("cooldown").forGetter(b -> b.cooldown),
                Codec.FLOAT.fieldOf("radius").forGetter(b -> b.radius),
                Codec.INT.fieldOf("spell_level").forGetter(b -> b.spellLevel),
                Codec.INT.fieldOf("mark_duration").forGetter(b -> b.markDuration)
        ).apply(inst, HolyMarkData::new));
    }

    @Override
    public Codec<? extends GemBonus> getCodec() { return CODEC; }

    public static class HolyMarkAttach {
        private long expire = -1;

        public long getExpire() {
            return expire;
        }

        public void setExpire(long expire) {
            this.expire = expire;
        }
    }

    public static HolyMarkAttach getAttach(LivingEntity entity) {
        return entity.getData(Fallen.AttachmentTypes.HOLY_MARK_ATTACH);
    }

    public static void removeAttach(LivingEntity entity) {
        entity.removeData(Fallen.AttachmentTypes.HOLY_MARK_ATTACH);
    }
}
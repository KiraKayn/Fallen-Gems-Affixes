package net.kayn.fallen_gems_affixes.adventure.socket.gem.bonus;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.shadowsoffire.apotheosis.socket.gem.GemClass;
import dev.shadowsoffire.apotheosis.socket.gem.GemInstance;
import dev.shadowsoffire.apotheosis.socket.gem.GemView;
import dev.shadowsoffire.apotheosis.socket.gem.Purity;
import dev.shadowsoffire.apotheosis.socket.gem.bonus.GemBonus;
import dev.shadowsoffire.placebo.util.StepFunction;
import io.redspace.ironsspellbooks.api.registry.SpellRegistry;
import io.redspace.ironsspellbooks.api.spells.AbstractSpell;
import io.redspace.ironsspellbooks.network.particles.TeleportParticlesPacket;
import net.kayn.fallen_gems_affixes.Fallen;
import net.kayn.fallen_gems_affixes.types.IGemPlusEventsReceiver;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.util.AttributeTooltipContext;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

import java.util.*;

public class VoidHunterBonus extends GemBonus implements IGemPlusEventsReceiver {

    private static final ResourceLocation ECHOING_STRIKES_ID = ResourceLocation.fromNamespaceAndPath("irons_spellbooks", "echoing_strikes");

    public static final Codec<VoidHunterBonus> CODEC = RecordCodecBuilder.create(inst -> inst.group(
            gemClass(),
            Purity.mapCodec(VoidHunterData.CODEC).fieldOf("values").forGetter(b -> b.values)
    ).apply(inst, VoidHunterBonus::new));

    public final Map<Purity, VoidHunterData> values;

    private static final double SEARCH_RADIUS = 24.0;

    public VoidHunterBonus(GemClass gemClass, Map<Purity, VoidHunterData> values) {
        super(gemClass);
        this.values = values;
    }

    @Override
    public void onLivingDeath(GemInstance inst, LivingEntity dead, DamageSource source) {
        if (!(source.getEntity() instanceof ServerPlayer player)) return;

        ItemStack weapon = player.getMainHandItem();
        if (weapon.isEmpty()) return;

        Purity purity = inst.purity();

        long now = System.currentTimeMillis();
        VoidHunterData data = this.values.get(purity);
        long cdMillis = data.cooldown * 1000L;
        VoidHunterAttach attach = getAttach(player, true);
        if (now - attach.lastTrigger < cdMillis) return;

        ServerLevel level = (ServerLevel) player.level();
        AABB box = new AABB(
                player.getX() - SEARCH_RADIUS, player.getY() - SEARCH_RADIUS, player.getZ() - SEARCH_RADIUS,
                player.getX() + SEARCH_RADIUS, player.getY() + SEARCH_RADIUS, player.getZ() + SEARCH_RADIUS
        );

        List<LivingEntity> candidates = level.getEntitiesOfClass(LivingEntity.class, box, e ->
                e != player &&
                        e != dead &&
                        e.isAlive() &&
                        !e.isAlliedTo(player) &&
                        !(e instanceof Player)
        );

        if (candidates.isEmpty()) return;

        LivingEntity target = candidates.stream()
                .min(Comparator.comparingDouble(e -> e.distanceToSqr(player)))
                .orElse(null);

        if (target == null) return;

        attach.lastTrigger = now;

        double dx = player.getX() - target.getX();
        double dz = player.getZ() - target.getZ();
        double angle = Math.atan2(dz, dx);

        double tpX = target.getX() + Math.cos(angle) * 1.5;
        double tpY = target.getY();
        double tpZ = target.getZ() + Math.sin(angle) * 1.5;

        Vec3 from = player.position();
        Vec3 to = new Vec3(tpX, tpY, tpZ);

        PacketDistributor.sendToPlayersTrackingEntityAndSelf(player,
                new TeleportParticlesPacket(from, to));

        player.teleportTo(tpX, tpY, tpZ);
        player.lookAt(EntityAnchorArgument.Anchor.EYES, target.getEyePosition());
        player.setYHeadRot(player.getYRot());

        level.playSound(
                null,
                tpX, tpY, tpZ,
                SoundEvents.ENDERMAN_TELEPORT,
                player.getSoundSource(),
                1.0f,
                1.0f
        );

        player.attack(target);

        MobEffect effectType = BuiltInRegistries.MOB_EFFECT.get(ECHOING_STRIKES_ID);
        if (effectType != null) {
            Holder<MobEffect> effectHolder = BuiltInRegistries.MOB_EFFECT.wrapAsHolder(effectType);
            int durationTicks = data.duration * 20;
            target.removeEffect(effectHolder);

            int amplifier = data.amplifier;
            player.addEffect(new MobEffectInstance(effectHolder, durationTicks, amplifier, false, true));
        }
    }

    @Override
    public Component getSocketBonusTooltip(GemView gem, AttributeTooltipContext context) {
        Purity purity = gem.purity();
        VoidHunterData data = this.values.get(purity);
        float cd = data.cooldown;
        float dur = data.duration;
        int amp = data.amplifier;

        Component effectName = getEchoingStrikesName();
        Component effectWithLevel = effectName == null
                ? Component.literal("Echoing Strikes")
                : ((net.minecraft.network.chat.MutableComponent) effectName)
                .append(Component.literal(" "))
                .append(Component.translatable("enchantment.level." + (amp + 1)));

        Component durationText = Component.literal(formatSeconds(dur) + "s").withStyle(ChatFormatting.YELLOW);
        Component cooldownText = Component.literal(formatSeconds(cd) + "s").withStyle(ChatFormatting.YELLOW);

        return Component.translatable("bonus.fallen_gems_affixes.void_hunter.desc",
                effectWithLevel,
                durationText,
                cooldownText
        ).withStyle(ChatFormatting.YELLOW);
    }

    private static String formatSeconds(float value) {
        return value == (int) value ? String.valueOf((int) value) : String.format(Locale.ROOT, "%.1f", value);
    }

    private static Component getEchoingStrikesName() {
        AbstractSpell spell = SpellRegistry.REGISTRY.get(ECHOING_STRIKES_ID);
        if (spell != null) {
            return Component.literal("Echoing Strikes")
                    .withStyle(spell.getSchoolType().getDisplayName().getStyle());
        }
        return null;
    }

    @Override
    public boolean supports(Purity purity) {
        return values.containsKey(purity);
    }

    @Override
    public Codec<? extends GemBonus> getCodec() {
        return CODEC;
    }

    public static record VoidHunterData(int cooldown, int duration, int amplifier) {
        public static final Codec<VoidHunterData> CODEC = RecordCodecBuilder.create(inst -> inst.group(
                Codec.INT.fieldOf("cooldown").forGetter(b -> b.cooldown),
                Codec.INT.fieldOf("duration").forGetter(b -> b.duration),
                Codec.INT.fieldOf("amplifier").forGetter(b -> b.amplifier)
        ).apply(inst, VoidHunterData::new));
    }
    public static class VoidHunterAttach {
        private long lastTrigger = -100;
    }

    public static @Nullable VoidHunterAttach getAttach(LivingEntity entity) {
        return getAttach(entity, false);
    }

    public static VoidHunterAttach getAttach(LivingEntity entity, boolean create) {
        if (!create && !entity.hasData(Fallen.AttachmentTypes.VOID_HUNTER_ATTACH)) return null;
        return entity.getData(Fallen.AttachmentTypes.VOID_HUNTER_ATTACH);
    }

    public static void removeAttach(LivingEntity entity) {
        entity.removeData(Fallen.AttachmentTypes.VOID_HUNTER_ATTACH);
    }
}
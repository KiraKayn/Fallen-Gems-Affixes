package net.kayn.fallen_gems_affixes.adventure.socket.gem.bonus;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.shadowsoffire.apotheosis.socket.gem.GemClass;
import dev.shadowsoffire.apotheosis.socket.gem.GemInstance;
import dev.shadowsoffire.apotheosis.socket.gem.GemView;
import dev.shadowsoffire.apotheosis.socket.gem.Purity;
import dev.shadowsoffire.apotheosis.socket.gem.bonus.GemBonus;
import net.kayn.fallen_gems_affixes.Fallen;
import net.kayn.fallen_gems_affixes.adventure.affix.special.BerserkerAffix;
import net.kayn.fallen_gems_affixes.util.DelayedTaskScheduler;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundLevelEventPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.util.AttributeTooltipContext;
import org.jetbrains.annotations.Nullable;

import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class EchoingStrikeBonus extends GemBonus {

    public static final Codec<EchoingStrikeBonus> CODEC = RecordCodecBuilder.create(inst -> inst.group(
            gemClass(),
            Purity.mapCodec(EchoingStrikeData.CODEC).fieldOf("values").forGetter(b -> b.values)
    ).apply(inst, EchoingStrikeBonus::new));

    private final Map<Purity, EchoingStrikeData> values;

    public EchoingStrikeBonus(GemClass gemClass, Map<Purity, EchoingStrikeData> values) {
        super(gemClass);
        this.values = values;
    }

    @Override
    public float onHurt(GemInstance inst, DamageSource src, LivingEntity user, float amount) {
        if (!(src.getEntity() instanceof Player player)) return amount;
        if (player.level().isClientSide()) return amount;
        EchoingStrikeAttach attach = getAttach(player, true);
        if (attach.isLock) return amount;
        EchoingStrikeData data = this.values.get(inst.purity());
        LivingEntity target = user;
        ItemStack weapon = player.getMainHandItem();
        if (weapon.isEmpty()) return amount;
        long now = player.level().getGameTime();

        int delayTicks = data.delayTicks;

        if (now - attach.lastEchoTick < delayTicks) return amount;

        float damageMultiplier = data.damagePercent;
        float baseDamage = (float) player.getAttributeValue(Attributes.ATTACK_DAMAGE);
        float echoDamage = baseDamage * damageMultiplier;
        attach.lastEchoTick = now;

        DelayedTaskScheduler.schedule(player.level(), delayTicks, () -> {
            if (!target.isAlive() || !player.isAlive()) return;

            attach.isLock = true;
            try {
                target.invulnerableTime = 0;

                player.swing(InteractionHand.MAIN_HAND, true);

                if (player instanceof ServerPlayer sp) {
                    sp.connection.send(new ClientboundLevelEventPacket(2001, target.blockPosition(), 0, false));
                }

                target.hurt(player.damageSources().playerAttack(player), echoDamage);
                attach.lastEchoTick = player.level().getGameTime();
            } finally {
                attach.isLock = false;
            }
        });
        return amount;
    }

    @Override
    public Component getSocketBonusTooltip(GemView gem, AttributeTooltipContext context) {
        EchoingStrikeData data = this.values.get(gem.purity());
        int percent = Math.round(data.damagePercent * 100f);
        int ticks = data.delayTicks;
        float seconds = ticks / 20f;

        String formatted = String.format(Locale.ROOT, "%.2f", seconds)
                .replaceAll("0+$", "")
                .replaceAll("\\.$", "") + "s";

        Component percentComp = Component.literal(percent + "%").withStyle(ChatFormatting.YELLOW);
        Component timeComp = Component.literal(formatted).withStyle(ChatFormatting.YELLOW);

        return Component.translatable("bonus.fallen_gems_affixes.echoing_strike.desc", percentComp, timeComp)
                .withStyle(ChatFormatting.YELLOW);
    }

    @Override
    public boolean supports(Purity purity) {
        return values.containsKey(purity);
    }

    @Override
    public Codec<? extends GemBonus> getCodec() {
        return CODEC;
    }

    public static record EchoingStrikeData(float damagePercent, int delayTicks) {
        public static final Codec<EchoingStrikeData> CODEC = RecordCodecBuilder.create(inst -> inst.group(
                Codec.FLOAT.fieldOf("damage").forGetter(b -> b.damagePercent),
                Codec.INT.fieldOf("delay_ticks").forGetter(b -> b.delayTicks)
        ).apply(inst, EchoingStrikeData::new));
    }
    public static class EchoingStrikeAttach {
        long lastEchoTick = -100;
        boolean isLock;
    }
    public static @Nullable EchoingStrikeAttach getAttach(LivingEntity entity) {
        return getAttach(entity, false);
    }

    public static EchoingStrikeAttach getAttach(LivingEntity entity, boolean create) {
        if (!create && !entity.hasData(Fallen.AttachmentTypes.ECHOING_STRIKE_ATTACH)) return null;
        return entity.getData(Fallen.AttachmentTypes.ECHOING_STRIKE_ATTACH);
    }

    public static void removeAttach(LivingEntity entity) {
        entity.removeData(Fallen.AttachmentTypes.ECHOING_STRIKE_ATTACH);
    }
}
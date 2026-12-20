package net.kayn.fallen_gems_affixes.adventure.socket.gem.bonus;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.shadowsoffire.apotheosis.socket.gem.GemClass;
import dev.shadowsoffire.apotheosis.socket.gem.GemInstance;
import dev.shadowsoffire.apotheosis.socket.gem.GemView;
import dev.shadowsoffire.apotheosis.socket.gem.Purity;
import dev.shadowsoffire.apotheosis.socket.gem.bonus.GemBonus;
import dev.shadowsoffire.placebo.util.StepFunction;
import io.redspace.ironsspellbooks.api.magic.MagicData;
import io.redspace.ironsspellbooks.api.registry.SpellRegistry;
import io.redspace.ironsspellbooks.api.spells.AbstractSpell;
import io.redspace.ironsspellbooks.api.spells.CastSource;
import io.redspace.ironsspellbooks.capabilities.magic.TargetEntityCastData;
import net.kayn.fallen_gems_affixes.types.IGemPlusEventsReceiver;
import net.kayn.fallen_gems_affixes.util.MiscUtil;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.common.util.AttributeTooltipContext;

import java.util.List;
import java.util.Locale;
import java.util.Map;

import static net.kayn.fallen_gems_affixes.util.SpellCastUtil.isCurrentlyTriggering;
import static net.kayn.fallen_gems_affixes.util.SpellCastUtil.setTriggering;

public class BloodEruptionBonus extends GemBonus implements IGemPlusEventsReceiver {

    public static final Codec<BloodEruptionBonus> CODEC = RecordCodecBuilder.create(inst -> inst.group(
            gemClass(),
            Purity.mapCodec(BloodEruptionData.CODEC).fieldOf("values").forGetter(b -> b.values)
    ).apply(inst, BloodEruptionBonus::new));

    public final Map<Purity, BloodEruptionData> values;

    private static final ResourceLocation[] SPELL_POOL = {
            ResourceLocation.fromNamespaceAndPath("irons_spellbooks", "acupuncture"),
            ResourceLocation.fromNamespaceAndPath("irons_spellbooks", "blood_needles"),
            ResourceLocation.fromNamespaceAndPath("irons_spellbooks", "devour")
    };

    public BloodEruptionBonus(GemClass gemClass,
                              Map<Purity, BloodEruptionData> values) {
        super(gemClass);
        this.values = values;
    }

    @Override
    public void onLivingDeath(GemInstance inst, LivingEntity dead, DamageSource source) {
        if (!(source.getEntity() instanceof ServerPlayer player)) return;
        if (isCurrentlyTriggering(player)) return;

        ItemStack weapon = player.getMainHandItem();
        if (weapon.isEmpty()) return;

        if (MiscUtil.isOnCooldown(this.getTypeKey(), player)) return;
        BloodEruptionData data = this.values.get(inst.purity());
        MiscUtil.startCooldown(this.getTypeKey(), player, data.cooldown * 20);

        ServerLevel level = (ServerLevel) player.level();
        float radius = data.radius;
        int spellLevel = data.spellLevel;

        level.sendParticles(ParticleTypes.FALLING_SPORE_BLOSSOM,
                dead.getX(), dead.getY() + 0.5, dead.getZ(), 30, 0.5, 0.4, 0.5, 0.04);
        level.playSound(null, dead.getX(), dead.getY(), dead.getZ(),
                SoundEvents.GENERIC_HURT, player.getSoundSource(), 1.2f, 0.5f);

        List<LivingEntity> nearby = level.getEntitiesOfClass(LivingEntity.class,
                new AABB(dead.position(), dead.position()).inflate(radius),
                e -> e != player && e != dead && e.isAlive()
                        && !e.isAlliedTo(player) && !(e instanceof Player));

        if (nearby.isEmpty()) return;

        MagicData magicData = MagicData.getPlayerMagicData(player);

        setTriggering(player, true);
        try {
            for (LivingEntity target : nearby) {
                player.lookAt(EntityAnchorArgument.Anchor.EYES, target.getEyePosition());
                player.setYHeadRot(player.getYRot());

                ResourceLocation chosenId = SPELL_POOL[level.random.nextInt(SPELL_POOL.length)];
                AbstractSpell spell = SpellRegistry.REGISTRY.get(chosenId);
                if (spell != null) {
                    magicData.setAdditionalCastData(new TargetEntityCastData(target));
                    spell.castSpell(level, spellLevel, player, CastSource.MOB, false);
                    magicData.setAdditionalCastData(null);
                }
            }
        } finally {
            magicData.setAdditionalCastData(null);
            var server = player.level().getServer();
            if (server != null) {
                server.execute(() -> setTriggering(player, false));
            } else {
                setTriggering(player, false);
            }
        }
    }

    @Override
    public Component getSocketBonusTooltip(GemView gem, AttributeTooltipContext context) {
        BloodEruptionData data = this.values.get(gem.purity());
        return Component.translatable("bonus.fallen_gems_affixes.blood_eruption.desc",
                Component.literal(String.format(Locale.ROOT, "%.1f", data.radius)).withStyle(ChatFormatting.YELLOW),
                Component.literal(formatSeconds(data.cooldown) + "s").withStyle(ChatFormatting.YELLOW)
        ).withStyle(ChatFormatting.YELLOW);
    }

    private static String formatSeconds(float v) {
        return v == (int) v ? String.valueOf((int) v) : String.format(Locale.ROOT, "%.1f", v);
    }

    @Override
    public boolean supports(Purity purity) {
        return values.containsKey(purity);
    }

    @Override
    public Codec<? extends GemBonus> getCodec() { return CODEC; }

    public static record BloodEruptionData(int cooldown, float radius, int spellLevel) {
        public static final Codec<BloodEruptionData> CODEC = RecordCodecBuilder.create(inst -> inst.group(
                Codec.INT.fieldOf("cooldown").forGetter(b -> b.cooldown),
                Codec.FLOAT.fieldOf("radius").forGetter(b -> b.radius),
                Codec.INT.fieldOf("spell_level").forGetter(b -> b.spellLevel)
        ).apply(inst, BloodEruptionData::new));
    }
}
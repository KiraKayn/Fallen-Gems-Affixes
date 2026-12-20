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
import net.kayn.fallen_gems_affixes.types.IGemPlusEventsReceiver;
import net.kayn.fallen_gems_affixes.util.MiscUtil;
import net.kayn.fallen_gems_affixes.util.SpellCastUtil;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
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

public class HolyWrathBonus extends GemBonus implements IGemPlusEventsReceiver {

    private static final ResourceLocation SUNBEAM_ID =
            ResourceLocation.fromNamespaceAndPath("irons_spellbooks", "sunbeam");

    public static final Codec<HolyWrathBonus> CODEC = RecordCodecBuilder.create(inst -> inst.group(
            gemClass(),
            Purity.mapCodec(HolyWrathData.CODEC).fieldOf("values").forGetter(b -> b.values)
    ).apply(inst, HolyWrathBonus::new));

    public final Map<Purity, HolyWrathData> values;

    private static final int MAX_TARGETS = 8;

    public HolyWrathBonus(GemClass gemClass, Map<Purity, HolyWrathData> values) {
        super(gemClass);
        this.values = values;
    }

    @Override
    public void onLivingDeath(GemInstance inst, LivingEntity dead, DamageSource source) {
        if (dead.level().isClientSide()) return;
        if (!(source.getEntity() instanceof ServerPlayer player)) return;
        if (isCurrentlyTriggering(player)) return;

        ItemStack weapon = player.getMainHandItem();
        if (weapon.isEmpty()) return;
        Purity purity = inst.purity();

        if (MiscUtil.isOnCooldown(this.getTypeKey(), player)) return;

        AbstractSpell sunbeam = SpellRegistry.REGISTRY.get(SUNBEAM_ID);
        if (sunbeam == null) return;

        ServerLevel level = (ServerLevel) player.level();
        HolyWrathData data = this.values.get(purity);
        float radius = data.radius;
        int spellLevel = data.spellLevel;
        int glowTicks = data.glowDuration;

        List<LivingEntity> nearby = level.getEntitiesOfClass(LivingEntity.class,
                new AABB(dead.position(), dead.position()).inflate(radius),
                e -> e != player && e != dead && e.isAlive()
                        && !e.isAlliedTo(player) && !(e instanceof Player));

        if (nearby.isEmpty()) return;

        MiscUtil.startCooldown(this.getTypeKey(), player, (int) (data.cooldown * 20));

        level.sendParticles(ParticleTypes.END_ROD,
                dead.getX(), dead.getY() + 1.0, dead.getZ(), 25, 0.6, 0.6, 0.6, 0.12);

        List<LivingEntity> targets = nearby.subList(0, Math.min(nearby.size(), MAX_TARGETS));

        setTriggering(player, true);
        try {
            for (LivingEntity target : targets) {
                SpellCastUtil.castSpell(player, sunbeam, spellLevel, target);

                target.addEffect(new MobEffectInstance(MobEffects.GLOWING, glowTicks, 0, false, true));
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

    @Override
    public Component getSocketBonusTooltip(GemView gem, AttributeTooltipContext context) {
        Purity purity = gem.purity();
        HolyWrathData data = this.values.get(purity);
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

        return Component.translatable("bonus.fallen_gems_affixes.holy_wrath.desc",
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
    public boolean supports(Purity purity) {
        return values.containsKey(purity);
    }

    public static record HolyWrathData(int cooldown, float radius, int spellLevel, int glowDuration) {
        public static final Codec<HolyWrathData> CODEC = RecordCodecBuilder.create(inst -> inst.group(
                Codec.INT.fieldOf("cooldown").forGetter(b -> b.cooldown),
                Codec.FLOAT.fieldOf("radius").forGetter(b -> b.radius),
                Codec.INT.fieldOf("spell_level").forGetter(b -> b.spellLevel),
                Codec.INT.fieldOf("glow_duration").forGetter(b -> b.glowDuration)
        ).apply(inst, HolyWrathData::new));
    }

    @Override
    public Codec<? extends GemBonus> getCodec() { return CODEC; }
}
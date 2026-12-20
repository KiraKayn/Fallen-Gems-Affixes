package net.kayn.fallen_gems_affixes.adventure.set.set_affix.colossus;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.shadowsoffire.apotheosis.Apoth;
import dev.shadowsoffire.apotheosis.loot.LootCategory;
import dev.shadowsoffire.apotheosis.loot.LootRarity;
import net.kayn.fallen_gems_affixes.Fallen;
import net.kayn.fallen_gems_affixes.FallenGemsAffixes;
import net.kayn.fallen_gems_affixes.adventure.set.bonus.ResourceInstance;
import net.kayn.fallen_gems_affixes.adventure.set.bonus.SetBonusHelper;
import net.kayn.fallen_gems_affixes.adventure.set.bonus.SetBonusInstance;
import net.kayn.fallen_gems_affixes.adventure.set.set_affix.SetAffix;
import net.kayn.fallen_gems_affixes.adventure.set.set_affix.SetAffixBase;
import net.kayn.fallen_gems_affixes.adventure.set.set_affix.SetAffixInstance;
import net.kayn.fallen_gems_affixes.util.MiscUtil;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;

public class ColossusShieldAffix extends SetAffix {
    public static final Codec<ColossusShieldAffix> CODEC = RecordCodecBuilder.create(inst -> inst.group(
            SetAffixBase.CODEC.fieldOf("base").forGetter(a -> a.base),
            Codec.FLOAT.fieldOf("reflect_fraction").forGetter(a -> a.reflectFraction),
            Codec.INT.fieldOf("stun_duration_ticks").forGetter(a -> a.stunDurationTicks),
            Codec.FLOAT.fieldOf("stun_radius").forGetter(a -> a.stunRadius)
    ).apply(inst, ColossusShieldAffix::new));

    private final float reflectFraction;
    private final int stunDurationTicks;
    private final float stunRadius;

    public ColossusShieldAffix(SetAffixBase base, float reflectFraction, int stunDurationTicks,
                               float stunRadius) {
        super(base);
        this.reflectFraction = reflectFraction;
        this.stunDurationTicks = stunDurationTicks;
        this.stunRadius = stunRadius;
    }

    @Override
    public void doPostApplyResourceCallback(SetAffixInstance setAffixInstance, SetBonusInstance bonusInstance, ResourceInstance resInst) {
        resInst.addOnShieldBlockCallback((r, source, blockedDamage, ctx, flag) -> {
            if (!ctx.isOriginalBlocked()) return blockedDamage;
            LivingEntity entity = r.getOwner();
            r.recover(1);
            if (SetBonusHelper.isUnstoppable(entity)) {
                if (source.getEntity() instanceof LivingEntity attacker) {
                    float reflected = blockedDamage * reflectFraction;
                    attacker.hurt(entity.level().damageSources().thorns(entity), reflected);

                    AABB area = attacker.getBoundingBox().inflate(stunRadius);
                    entity.level().getEntitiesOfClass(LivingEntity.class, area,
                            e -> e != entity && !e.isDeadOrDying()).forEach(e ->
                            e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, stunDurationTicks, 10)));

                    if (entity.level() instanceof ServerLevel sl) {
                        sl.sendParticles(ParticleTypes.EXPLOSION, attacker.getX(), attacker.getY() + 1, attacker.getZ(),
                                8, stunRadius * 0.5, 0.5, stunRadius * 0.5, 0.05);
                        sl.sendParticles(ParticleTypes.CRIT, attacker.getX(), attacker.getY() + 1, attacker.getZ(),
                                15, stunRadius * 0.4, 0.3, stunRadius * 0.4, 0.1);
                    }
                }
            }
            return blockedDamage;
        });
    }

    @Override
    public ResourceLocation getTypeId() { return FallenGemsAffixes.id("colossus_shield"); }

    @Override
    public MutableComponent getDescription(SetAffixInstance instance) {
        MutableComponent desc = Component.translatable("set_affix.fallen_gems_affixes.colossus_shield.desc")
                .withStyle(ChatFormatting.YELLOW);

        if (isShiftDown()) {
            Component reflect = Component.literal(MiscUtil.fmt(reflectFraction * 100f) + "%").withStyle(ChatFormatting.DARK_RED);
            Component radius = Component.literal(MiscUtil.fmt(stunRadius)).withStyle(ChatFormatting.DARK_RED);
            Component stunSec = Component.literal(MiscUtil.fmt(stunDurationTicks / 20f) + "s").withStyle(ChatFormatting.DARK_RED);
            desc.append(Component.translatable("set_affix.fallen_gems_affixes.colossus_shield.desc.shift", reflect, radius, stunSec)
                    .withStyle(ChatFormatting.GRAY));
        }

        return desc;
    }

    @Override
    public boolean canApplyTo(ItemStack stack, LootCategory cat, LootRarity rarity) {
        return !cat.isNone() && cat == Apoth.LootCategories.SHIELD;
    }
    @Override
    public Codec<? extends SetAffix> getCodec() { return CODEC; }
}
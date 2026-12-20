package net.kayn.fallen_gems_affixes.adventure.set.set_affix.colossus;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.shadowsoffire.apotheosis.Apoth;
import dev.shadowsoffire.apotheosis.loot.LootCategory;
import dev.shadowsoffire.apotheosis.loot.LootRarity;
import net.kayn.fallen_gems_affixes.FallenGemsAffixes;
import net.kayn.fallen_gems_affixes.adventure.set.bonus.ResourceInstance;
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
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.rtxyd.fallen.lib.util.MutableBoolean;
import net.rtxyd.fallen.lib.util.MutableInteger;

public class ColossusBootsAffix extends SetAffix {
    public static final Codec<ColossusBootsAffix> CODEC = RecordCodecBuilder.create(inst -> inst.group(
            SetAffixBase.CODEC.fieldOf("base").forGetter(a -> a.base),
            Codec.FLOAT.fieldOf("speed_per_orb").forGetter(a -> a.speedPerResource),
            Codec.INT.fieldOf("root_duration_ticks").forGetter(a -> a.rootDurationTicks),
            Codec.INT.fieldOf("standing_still_threshold_ticks").forGetter(a -> a.standingStillThresholdTicks)
    ).apply(inst, ColossusBootsAffix::new));

    private final float speedPerResource;
    private final int rootDurationTicks;
    private final int standingStillThresholdTicks;

    public ColossusBootsAffix(SetAffixBase base, float speedPerResource,
                              int rootDurationTicks, int standingStillThresholdTicks) {
        super(base);
        this.speedPerResource = speedPerResource;
        this.rootDurationTicks = rootDurationTicks;
        this.standingStillThresholdTicks = standingStillThresholdTicks;
    }

    @Override
    public ResourceLocation getTypeId() { return FallenGemsAffixes.id("colossus_boots"); }

    @Override
    public void doPostApplyResourceCallback(SetAffixInstance setAffixInstance, SetBonusInstance bonusInstance, ResourceInstance resInst) {
        MutableInteger standTicker = new MutableInteger(0);
        MutableBoolean recoverAdded = new MutableBoolean(false);
        resInst.addResourceTickCallback(r -> {
            if (r.isStateChanged()) {
                updateBootsEffects(r);
            }
            LivingEntity entity = r.getOwner();
            if (r.isMax()) {
                entity.removeEffect(MobEffects.MOVEMENT_SLOWDOWN);
            }
            Vec3 dm = entity.getDeltaMovement();
            boolean standing = Math.abs(dm.x) < 0.01 && Math.abs(dm.z) < 0.01 && entity.onGround();
            if (standing) {
                int ticks = standTicker.addAndGet(1);
                if (!recoverAdded.get() && ticks >= standingStillThresholdTicks) {
                    recoverAdded.set(true);
                    if (entity.level() instanceof ServerLevel sl) {
                        sl.sendParticles(ParticleTypes.WAX_ON, entity.getX(), entity.getY() + 1, entity.getZ(),
                                12, 0.3, 0.5, 0.3, 0.04);
                    }
                }
            } else {
                recoverAdded.set(false);
                standTicker.set(0);
            }
        });
        resInst.addRecoverValueCallback((r, i, f) -> {
            if (recoverAdded.get()) {
                return i + 1;
            }
            return i;
        });
        resInst.addResetCallback(this::removeSpeedModifier);
        resInst.addOnHitCallback((r, s, target, d, flag) -> {
            target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, rootDurationTicks, 10));
            return d;
        });
    }

    private static final ResourceLocation SPEED_ID = FallenGemsAffixes.id("colossus_momentum");

    private void removeSpeedModifier(ResourceInstance instance) {
        AttributeInstance attr = instance.getOwner().getAttribute(Attributes.MOVEMENT_SPEED);
        if (attr != null) attr.removeModifier(SPEED_ID);
    }

    private void updateBootsEffects(ResourceInstance r) {
        int res = (int) r.current();
        LivingEntity entity = r.getOwner();
        AttributeInstance speedAttr = entity.getAttribute(Attributes.MOVEMENT_SPEED);
        if (speedAttr == null) return;
        speedAttr.removeModifier(SPEED_ID);
        if (res > 0) {
            double bonus = res * speedPerResource;
            speedAttr.addTransientModifier(new AttributeModifier(SPEED_ID,
                    bonus, AttributeModifier.Operation.ADD_MULTIPLIED_BASE));
        }
    }

    @Override
    public MutableComponent getDescription(SetAffixInstance instance) {
        Component speed = Component.literal(MiscUtil.fmt(speedPerResource * 100f) + "%").withStyle(ChatFormatting.DARK_RED);

        MutableComponent desc = Component.translatable("set_affix.fallen_gems_affixes.colossus_boots.desc", speed)
                .withStyle(ChatFormatting.YELLOW);

        if (isShiftDown()) {
            Component rootSec = Component.literal(MiscUtil.fmt(rootDurationTicks / 20f) + "s").withStyle(ChatFormatting.DARK_RED);
            Component standSec = Component.literal(MiscUtil.fmt(standingStillThresholdTicks / 20f) + "s").withStyle(ChatFormatting.DARK_RED);
            desc.append(Component.translatable("set_affix.fallen_gems_affixes.colossus_boots.desc.shift", rootSec, standSec)
                    .withStyle(ChatFormatting.GRAY));
        }

        return desc;
    }

    @Override
    public boolean canApplyTo(ItemStack stack, LootCategory cat, LootRarity rarity) {
        return !cat.isNone() && cat == Apoth.LootCategories.BOOTS;
    }

    @Override
    public Codec<? extends SetAffix> getCodec() { return CODEC; }
}
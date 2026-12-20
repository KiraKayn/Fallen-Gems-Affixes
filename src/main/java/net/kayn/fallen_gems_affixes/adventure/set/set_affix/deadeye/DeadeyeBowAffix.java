package net.kayn.fallen_gems_affixes.adventure.set.set_affix.deadeye;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.shadowsoffire.apotheosis.Apoth;
import dev.shadowsoffire.apotheosis.loot.LootCategory;
import dev.shadowsoffire.apotheosis.loot.LootRarity;
import net.kayn.fallen_gems_affixes.Fallen;
import net.kayn.fallen_gems_affixes.FallenGemsAffixes;
import net.kayn.fallen_gems_affixes.adventure.set.bonus.BonusResource;
import net.kayn.fallen_gems_affixes.adventure.set.bonus.ResourceInstance;
import net.kayn.fallen_gems_affixes.adventure.set.bonus.SetBonusHelper;
import net.kayn.fallen_gems_affixes.adventure.set.bonus.SetBonusInstance;
import net.kayn.fallen_gems_affixes.adventure.set.bonus.extra_data.DeadeyeData;
import net.kayn.fallen_gems_affixes.adventure.set.set_affix.SetAffix;
import net.kayn.fallen_gems_affixes.adventure.set.set_affix.SetAffixBase;
import net.kayn.fallen_gems_affixes.adventure.set.set_affix.SetAffixInstance;
import net.kayn.fallen_gems_affixes.entity.SpiritEchoEntity;
import net.kayn.fallen_gems_affixes.util.MiscUtil;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;

import java.util.List;

public class DeadeyeBowAffix extends SetAffix {
    public static final Codec<DeadeyeBowAffix> CODEC = RecordCodecBuilder.create(inst -> inst.group(
            SetAffixBase.CODEC.fieldOf("base").forGetter(a -> a.base),
            Codec.FLOAT.fieldOf("execute_base_threshold").forGetter(a -> a.executeBaseThreshold),
            Codec.FLOAT.fieldOf("execute_scaling_per_focus").forGetter(a -> a.executeScalingPerFocus),
            Codec.FLOAT.fieldOf("execute_mark_radius").forGetter(a -> a.executeMarkRadius),
            Codec.INT.fieldOf("execute_mark_refund").forGetter(a -> a.executeMarkRefund)
    ).apply(inst, DeadeyeBowAffix::new));

    private final float executeBaseThreshold;
    private final float executeScalingPerFocus;
    private final float executeMarkRadius;

    private final int executeMarkRefund;

    public DeadeyeBowAffix(SetAffixBase base, float executeBaseThreshold, float executeScalingPerFocus,
                           float executeMarkRadius, int executeMarkRefund) {
        super(base);
        this.executeBaseThreshold = executeBaseThreshold;
        this.executeScalingPerFocus = executeScalingPerFocus;
        this.executeMarkRadius = executeMarkRadius;
        this.executeMarkRefund = executeMarkRefund;
    }

    @Override
    public void doPostApplyResourceCallback(SetAffixInstance setAffixInstance, SetBonusInstance bonusInstance, ResourceInstance resInst) {
        resInst.addKillCallback((r, entity, source, flag) -> {
            if (SetBonusHelper.isExecuteDamage(source) && source.is(DamageTypes.ARROW)) {
                AABB area = entity.getBoundingBox().inflate(executeMarkRadius);
                List<LivingEntity> nearby = entity.level().getEntitiesOfClass(LivingEntity.class, area,
                        e -> e != r.getOwner() && e != entity && e.isAlive() && !(e instanceof SpiritEchoEntity));
                DeadeyeData data = SetBonusHelper.getDeadeyeData(r.getOwner(), true);
                data.updateLastAction(entity.level().getGameTime());
                for (LivingEntity e : nearby) {
                    r.mark(r.getOwner(), e, -1);
                }

                if (entity.level() instanceof ServerLevel serverLevel) {
                    serverLevel.sendParticles(ParticleTypes.CRIT, entity.getX(), entity.getY() + 1, entity.getZ(), 15, 0.5, 0.5, 0.5, 0.1);
                }
            }
        });
        resInst.addOnHitCallback((r, source, target, damage, flag) -> {
            if (source.getDirectEntity() instanceof AbstractArrow) {
                DeadeyeData data = SetBonusHelper.getDeadeyeData(r.getOwner(), true);
                data.updateLastAction(target.level().getGameTime());
                if (target.hasData(Fallen.AttachmentTypes.MARKED_DATA)) {
                    DeadeyeData.MarkData markData = target.getData(Fallen.AttachmentTypes.MARKED_DATA);
                    if (target.level().getGameTime()
                            >= markData.endTime()) {
                        target.removeData(Fallen.AttachmentTypes.MARKED_DATA);
                    } else {
                        r.recover(executeMarkRefund, BonusResource.From.PLAY);
                    }
                }

                float thresholdFraction = executeBaseThreshold + r.current() * executeScalingPerFocus;
                if (target.getHealth() - damage <= target.getMaxHealth() * thresholdFraction) {
                    SetBonusHelper.setExecuteDamage(source);
                    flag.set(true);
                    return damage;
                }
            }
            return damage;
        });
    }

    @Override
    public ResourceLocation getTypeId() { return FallenGemsAffixes.id("deadeye_weapon"); }

    @Override
    public MutableComponent getDescription(SetAffixInstance instance) {
        Component baseVal = Component.literal(MiscUtil.fmt(executeBaseThreshold * 100f) + "%").withStyle(ChatFormatting.DARK_RED);

        MutableComponent desc = Component.translatable("set_affix.fallen_gems_affixes.deadeye_bow.desc", baseVal)
                .withStyle(ChatFormatting.YELLOW);

        if (isShiftDown()) {
            Component scaleVal  = Component.literal(MiscUtil.fmt(executeScalingPerFocus * 100f) + "%").withStyle(ChatFormatting.DARK_RED);
            Component radiusVal = Component.literal(MiscUtil.fmt(executeMarkRadius)).withStyle(ChatFormatting.DARK_RED);

            Component refundVal = Component.literal(String.valueOf(executeMarkRefund)).withStyle(ChatFormatting.DARK_RED);
            desc.append(Component.translatable("set_affix.fallen_gems_affixes.deadeye_bow.desc.shift",
                    scaleVal, radiusVal, 0, refundVal).withStyle(ChatFormatting.GRAY));
        }

        return desc;
    }

    @Override
    public boolean canApplyTo(ItemStack stack, LootCategory cat, LootRarity rarity) {
        return !cat.isNone() && cat == Apoth.LootCategories.BOW;
    }

    @Override
    public Codec<? extends SetAffix> getCodec() { return CODEC; }
}
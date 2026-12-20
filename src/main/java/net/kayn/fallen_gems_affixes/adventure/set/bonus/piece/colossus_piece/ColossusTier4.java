package net.kayn.fallen_gems_affixes.adventure.set.bonus.piece.colossus_piece;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.kayn.fallen_gems_affixes.adventure.set.bonus.ResourceInstance;
import net.kayn.fallen_gems_affixes.adventure.set.bonus.SetBonusHelper;
import net.kayn.fallen_gems_affixes.adventure.set.bonus.piece.BonusPiece;
import net.kayn.fallen_gems_affixes.util.MiscUtil;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.rtxyd.fallen.lib.util.MutableBoolean;

public class ColossusTier4 extends BonusPiece {
    private final float resourceGenChance;
    public static Codec<ColossusTier4> CODEC = RecordCodecBuilder.create(inst -> inst.group(
            Codec.FLOAT.fieldOf("resource_gem_chance").forGetter(a -> a.resourceGenChance)
    ).apply(inst, ColossusTier4::new)
    );

    protected ColossusTier4(float resourceGenChance) {
        super();
        this.resourceGenChance = resourceGenChance;
    }

    @Override
    public Codec<? extends BonusPiece> getCodec() {
        return CODEC;
    }

    @Override
    public void apply(ResourceInstance resInst) {
        resInst.addResourceTickCallback(r -> {
            if (!r.isStateChanged()) return;
            SetBonusHelper.setUnstoppable(r.getOwner(), r.isMax());
        });
        resInst.addOnKnockBackCallback((r, context, flag) -> {
            if (r.isMax()) {
                flag.set(true);
            }
        });
        resInst.addRecoverValueCallback((r, i,f) -> {
            LivingEntity entity = r.getOwner();
            if (entity.getRandom().nextFloat() < resourceGenChance) {
                return i + 1;
            }
            return i;
        });
        resInst.addResetCallback(inst -> {
            SetBonusHelper.setUnstoppable(inst.getOwner(), false);
        });
        MutableBoolean isInShockWave = new MutableBoolean(false);
        resInst.addOnHitCallback((r, ds, target, damage, flag) -> this.onHit(r, damage, isInShockWave));
    }

    private float onHit(ResourceInstance r, float damage, MutableBoolean isInShockWave) {
        if (isInShockWave.get()) return damage;
        if (r.current() < r.getMax()) return damage;

        isInShockWave.set(true);
        try {
            float swDamage = damage * 0.25f;
            r.aoe(r.getOwner().getBoundingBox(), r.getOwner().level(), swDamage, 2.5, false);
        } finally {
            isInShockWave.set(false);
        }
        return damage;
    }

    @Override
    public Component getBonusDescription() {
        MutableComponent desc = Component.translatable("set_bonus.fallen_gems_affixes.colossus.5");
        if (MiscUtil.isShiftDown()) {
            Component bonus = Component.literal(MiscUtil.fmt(resourceGenChance * 100f) + "%").withStyle(ChatFormatting.DARK_RED);
            desc.append(Component.translatable("set_bonus.fallen_gems_affixes.colossus.5.shift", bonus)
                    .withStyle(ChatFormatting.GRAY));
        }
        return desc;
    }
}

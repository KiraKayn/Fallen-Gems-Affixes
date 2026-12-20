package net.kayn.fallen_gems_affixes.adventure.set.bonus.piece.colossus_piece;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.kayn.fallen_gems_affixes.Fallen;
import net.kayn.fallen_gems_affixes.FallenGemsAffixes;
import net.kayn.fallen_gems_affixes.adventure.set.bonus.BonusResource;
import net.kayn.fallen_gems_affixes.adventure.set.bonus.ResourceInstance;
import net.kayn.fallen_gems_affixes.adventure.set.bonus.SetBonusHelper;
import net.kayn.fallen_gems_affixes.adventure.set.bonus.piece.BonusPiece;
import net.kayn.fallen_gems_affixes.util.MiscUtil;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.rtxyd.fallen.lib.runtime.forgemod.addon.Cooldowns;

public class ColossusTier2 extends BonusPiece {
    private final int lastStandCooldownTicks;
    private final int lastStandInvulnTicks;
    private final float lastStandShockwaveDamage;
    private final float lastStandShockwaveRadius;

    public static final ResourceLocation LAST_STAND = FallenGemsAffixes.id("colossus_last_stand");

    public static Codec<ColossusTier2> CODEC = RecordCodecBuilder.create(inst -> inst.group(
            Codec.INT.fieldOf("laststand_cooldown_ticks").forGetter(a -> a.lastStandCooldownTicks),
            Codec.INT.fieldOf("laststand_invuln_ticks").forGetter(a -> a.lastStandInvulnTicks),
            Codec.FLOAT.fieldOf("laststand_shockwave_damage").forGetter(a -> a.lastStandShockwaveDamage),
            Codec.FLOAT.fieldOf("laststand_shockwave_radius").forGetter(a -> a.lastStandShockwaveRadius)
    ).apply(inst, ColossusTier2::new));

    protected ColossusTier2(int lastStandCooldownTicks, int lastStandInvulnTicks, float lastStandShockwaveDamage, float lastStandShockwaveRadius) {
        super();
        this.lastStandCooldownTicks = lastStandCooldownTicks;
        this.lastStandInvulnTicks = lastStandInvulnTicks;
        this.lastStandShockwaveDamage = lastStandShockwaveDamage;
        this.lastStandShockwaveRadius = lastStandShockwaveRadius;
    }

    @Override
    public Codec<? extends BonusPiece> getCodec() {
        return CODEC;
    }

    @Override
    public void apply(ResourceInstance resInst) {
        resInst.addDeathCallback((r, ds, flag) -> {
            LivingEntity dead = r.getOwner();
            if (!r.isMax()) return;
            if (Cooldowns.isOnCooldown(LAST_STAND, dead)) return;
            flag.set(true);
            dead.invulnerableTime = lastStandInvulnTicks;
            dead.setHealth(1.0f);
            r.consume(r.current(), BonusResource.From.PLAY);
            r.aoe(dead.getBoundingBox(), dead.level(), lastStandShockwaveDamage, lastStandShockwaveRadius, true);
            Cooldowns.startCooldown(LAST_STAND, dead, lastStandCooldownTicks);
        });
    }

    @Override
    public Component getBonusDescription() {
        Component cooldown = Component.literal(MiscUtil.fmt(lastStandCooldownTicks / 20f) + "s")
                .withStyle(ChatFormatting.DARK_RED);
        Component invuln   = Component.literal(MiscUtil.fmt(lastStandInvulnTicks / 20f) + "s")
                .withStyle(ChatFormatting.DARK_RED);
        return Component.translatable("set_bonus.fallen_gems_affixes.colossus.3", invuln, cooldown);
    }
}

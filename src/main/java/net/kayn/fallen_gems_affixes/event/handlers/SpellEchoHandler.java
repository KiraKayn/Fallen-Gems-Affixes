package net.kayn.fallen_gems_affixes.event.handlers;

import dev.shadowsoffire.apotheosis.socket.SocketHelper;
import dev.shadowsoffire.apotheosis.socket.gem.GemInstance;
import dev.shadowsoffire.apotheosis.socket.gem.Purity;
import io.redspace.ironsspellbooks.api.magic.MagicData;
import io.redspace.ironsspellbooks.api.spells.AbstractSpell;
import io.redspace.ironsspellbooks.api.spells.CastType;
import io.redspace.ironsspellbooks.api.spells.ICastData;
import io.redspace.ironsspellbooks.api.spells.SchoolType;
import net.kayn.fallen_gems_affixes.FallenGemsAffixes;
import net.kayn.fallen_gems_affixes.adventure.socket.gem.bonus.SpellEchoBonus;
import net.kayn.fallen_gems_affixes.util.DelayedTaskScheduler;
import net.kayn.fallen_gems_affixes.util.SpellCastUtil;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

import java.util.Optional;
import java.util.UUID;

import static net.kayn.fallen_gems_affixes.util.SpellCastUtil.isCurrentlyTriggering;
import static net.kayn.fallen_gems_affixes.util.SpellCastUtil.setTriggering;

public class SpellEchoHandler {

    public static void handle(LivingEntity caster, AbstractSpell spell, int spellLevel, LivingEntity target) {
        if (caster.level().isClientSide()) return;
        if (isCurrentlyTriggering(caster)) return;

        if (spell.getCastType() == CastType.CONTINUOUS) return;

        SchoolType spellSchool = spell.getSchoolType();
        if (spellSchool == null) return;

        MagicData originalMagic = MagicData.getPlayerMagicData(caster);
        ICastData originalCastData = originalMagic.getAdditionalCastData();

        SpellEchoBonus bonus = null;
        Purity purity = null;

        outer:
        for (ItemStack stack : caster.getAllSlots()) {
            if (stack.isEmpty()) continue;
            for (GemInstance inst : SocketHelper.getGems(stack).gems()) {
                if (!inst.isValid()) continue;
                Optional<?> opt = inst.gem().get().getBonus(inst.category(), inst.purity());
                if (opt.isPresent() && opt.get() instanceof SpellEchoBonus found) {
                    SchoolType echoSchool = found.getSchool();
                    if (echoSchool != null && echoSchool.equals(spellSchool)) {
                        bonus = found;
                        purity = inst.purity();
                        break outer;
                    }
                }
            }
        }

        if (bonus == null || purity == null) return;

        long now = caster.level().getGameTime();
        long lastEcho = SpellCastUtil.getLastEchoTick(caster);
        SpellEchoBonus.SpellEchoData data = bonus.getData(purity);
        int delay = data.delayTicks();

        if (now - lastEcho < delay) return;
        SpellCastUtil.setLastEchoTick(caster, now);

        DelayedTaskScheduler.schedule(caster.level(), delay,
                () -> waitThenEcho(caster, spell, spellLevel, target, originalCastData));
    }

    private static void waitThenEcho(LivingEntity caster, AbstractSpell spell, int level,
                                     LivingEntity target, ICastData originalCastData) {
        if (caster.isRemoved() || caster.isDeadOrDying()) return;

        MagicData data = MagicData.getPlayerMagicData(caster);
        if (data.isCasting()) {
            DelayedTaskScheduler.schedule(caster.level(), 1,
                    () -> waitThenEcho(caster, spell, level, target, data.getAdditionalCastData()));
            return;
        }
        SpellCastUtil.setLastEchoTick(caster, caster.level().getGameTime());

        setTriggering(caster, true);
        try {
            if (originalCastData != null) {
                data.setAdditionalCastData(originalCastData);
            }
// Reset i-frames on the entity the original spell actually hit
            if (caster.level() instanceof ServerLevel sl) {
                UUID lastTargetId = SpellCastUtil.getLastTarget(caster);
                if (lastTargetId != null) {
                    Entity lastTarget = sl.getEntity(lastTargetId);
                    if (lastTarget instanceof LivingEntity le && !le.isRemoved()) {
                        le.invulnerableTime = 0;
                    }
                }
            }
            SpellCastUtil.castSpell(caster, spell, level, target);
        } catch (Exception e) {
            FallenGemsAffixes.LOGGER.warn("Echo failed for spell {}", spell.getSpellId(), e);
        } finally {
            var server = caster.level().getServer();
            if (server != null) {
                server.execute(() -> setTriggering(caster, false));
            } else {
                setTriggering(caster, false);
            }
        }
    }
}

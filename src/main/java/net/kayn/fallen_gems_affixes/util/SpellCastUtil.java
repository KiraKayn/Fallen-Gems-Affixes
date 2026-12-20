package net.kayn.fallen_gems_affixes.util;

import dev.shadowsoffire.apotheosis.affix.AffixHelper;
import dev.shadowsoffire.apotheosis.loot.LootCategory;
import dev.shadowsoffire.apotheosis.socket.SocketHelper;
import dev.shadowsoffire.apotheosis.socket.gem.Gem;
import dev.shadowsoffire.apotheosis.socket.gem.GemInstance;
import io.redspace.ironsspellbooks.api.entity.IMagicEntity;
import io.redspace.ironsspellbooks.api.magic.MagicData;
import io.redspace.ironsspellbooks.api.spells.AbstractSpell;
import io.redspace.ironsspellbooks.api.spells.CastSource;
import io.redspace.ironsspellbooks.api.spells.CastType;
import io.redspace.ironsspellbooks.capabilities.magic.TargetEntityCastData;
import io.redspace.ironsspellbooks.network.casting.OnCastStartedPacket;
import io.redspace.ironsspellbooks.network.casting.OnClientCastPacket;
import io.redspace.ironsspellbooks.network.casting.SyncTargetingDataPacket;
import io.redspace.ironsspellbooks.network.casting.UpdateCastingStatePacket;
import net.kayn.fallen_gems_affixes.Fallen;
import net.kayn.fallen_gems_affixes.FallenGemsAffixes;
import net.kayn.fallen_gems_affixes.adventure.affix.SpellCastAffix;
import net.kayn.fallen_gems_affixes.adventure.affix.SpellEffectAffix;
import net.kayn.fallen_gems_affixes.adventure.socket.gem.bonus.SpellEffectBonus;
import net.kayn.fallen_gems_affixes.compat.iss.SpellCastData;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.entity.PartEntity;
import net.neoforged.neoforge.network.PacketDistributor;
import net.rtxyd.fallen.lib.runtime.forgemod.addon.apotheosis.EquipmentSlotUtil;
import org.apache.logging.log4j.util.TriConsumer;
import org.jetbrains.annotations.Nullable;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.type.capability.ICuriosItemHandler;
import top.theillusivec4.curios.api.type.inventory.ICurioStacksHandler;

import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.function.BiConsumer;
import java.util.function.Predicate;

public class SpellCastUtil {

    public static final BiConsumer<LivingEntity, LivingEntity> triggerCurio;
    public static final TriConsumer<ItemStack, LivingEntity, LivingEntity> triggerAffixes;

    static {
        if (!ModList.get().isLoaded("irons_apothic")) {
            triggerAffixes = (stack, caster, target) -> {
                AffixHelper.streamAffixes(stack).forEach(inst -> {
                    if (inst.affix().get() instanceof SpellEffectAffix affix) {
                        switch (affix.target) {
                            case SPELL_DAMAGE_SELF, SPELL_HEAL_SELF ->
                                    affix.applyEffect(caster, inst.getRarity(), inst.level());
                            case SPELL_DAMAGE_TARGET, SPELL_HEAL_TARGET ->
                                    affix.applyEffect(target, inst.getRarity(), inst.level());
                        }
                    }
                });
            };
        } else {
            triggerAffixes = (stack, caster, target) -> {
            };
        }

        if (ModList.get().isLoaded("curios")) {
            triggerCurio = (caster, target) -> {
                ICuriosItemHandler handler = CuriosApi.getCuriosInventory(caster).orElse(null);
                if (handler == null) return;
                for (Map.Entry<String, ICurioStacksHandler> entry : handler.getCurios().entrySet()) {
                    ICurioStacksHandler slotHandler = entry.getValue();
                    try {
                        for (int i = 0; i < slotHandler.getSlots(); i++) {
                            ItemStack equippedStack = slotHandler.getStacks().getStackInSlot(i);
                            if (!EquipmentSlotUtil.simpleMatchesCurioSlot(caster, equippedStack, entry.getKey()))
                                continue;
                            SpellCastUtil.applyAllEffects(equippedStack, caster, target);
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            };
        } else {
            triggerCurio = (a, b) -> {
            };
        }
    }

    public static void castSpell(LivingEntity caster, AbstractSpell spell, int spellLevel, LivingEntity target) {
        if (caster.level().isClientSide()) return;

        MagicData magicData = MagicData.getPlayerMagicData(caster);
        if (magicData.isCasting()) {
            FallenGemsAffixes.LOGGER.debug("SpellCastAffix: Entity is still casting {}, resetting state for new cast",
                    magicData.getCastingSpellId());
            AbstractSpell oldSpell = magicData.getCastingSpell().getSpell();
            oldSpell.onServerCastComplete(caster.level(), magicData.getCastingSpellLevel(), caster, magicData, true);
            magicData.resetCastingState();
            magicData = MagicData.getPlayerMagicData(caster);
        }
        updateTargetData(caster, target, magicData, spell, x -> true);

        FallenGemsAffixes.LOGGER.debug("SpellCastAffix: Merging target data, target: {}", target.getName().getString());

        if (caster instanceof ServerPlayer serverPlayer) {
            FallenGemsAffixes.LOGGER.debug("Casting SPELL FOR SERVERPLAYA");
            castSpellForPlayer(spell, spellLevel, serverPlayer, magicData);
        } else if (caster instanceof IMagicEntity magicEntity) {
            magicEntity.initiateCastSpell(spell, spellLevel);
        } else {
            if (spell.checkPreCastConditions(caster.level(), spellLevel, caster, magicData)) {
                spell.onCast(caster.level(), spellLevel, caster, CastSource.COMMAND, magicData);
                spell.onServerCastComplete(caster.level(), spellLevel, caster, magicData, false);
            }
        }
    }

    private static void castSpellForPlayer(AbstractSpell spell, int spellLevel, ServerPlayer serverPlayer, MagicData magicData) {
        if (magicData.isCasting()) {
            FallenGemsAffixes.LOGGER.warn("Attempted to trigger affix-cast while player was already casting");
            return;
        }
        if (serverPlayer.isUsingItem()) serverPlayer.stopUsingItem();

        int effectiveCastTime = 0;
        if (spell.getCastType() == CastType.CONTINUOUS) {
            effectiveCastTime = spell.getEffectiveCastTime(spellLevel, serverPlayer);
        }
        magicData.initiateCast(spell, spellLevel, effectiveCastTime, CastSource.COMMAND, "command");
        magicData.setPlayerCastingItem(ItemStack.EMPTY);

        spell.onServerPreCast(serverPlayer.level(), spellLevel, serverPlayer, magicData);

        PacketDistributor.sendToPlayer(serverPlayer, new UpdateCastingStatePacket(
                spell.getSpellId(), spellLevel, effectiveCastTime, CastSource.COMMAND, "command"));
        PacketDistributor.sendToPlayer(serverPlayer, new OnCastStartedPacket(
                serverPlayer.getUUID(), spell.getSpellId(), spellLevel));

        if (magicData.getAdditionalCastData() instanceof TargetEntityCastData targetingData) {
            var target = targetingData.getTarget((ServerLevel) serverPlayer.level());
            if (target != null) {
                FallenGemsAffixes.LOGGER.debug("Casting Spell {} with target {}",
                        magicData.getCastingSpellId(), target.getName().getString());
            } else {
                FallenGemsAffixes.LOGGER.warn("Casting Spell {} but target was null", magicData.getCastingSpellId());
            }
        } else {
            var data = magicData.getAdditionalCastData();
            FallenGemsAffixes.LOGGER.warn(
                    "Tried to merge Targeting Data but was overridden. Current cast data for spell {}: {}",
                    magicData.getCastingSpellId(), (data != null ? data.getClass().getName() : "null"));
        }

        if (effectiveCastTime == 0) {
            spell.onCast(serverPlayer.level(), spellLevel, serverPlayer, CastSource.COMMAND, magicData);
            PacketDistributor.sendToPlayer(serverPlayer, new OnClientCastPacket(
                    spell.getSpellId(), spellLevel, CastSource.COMMAND, magicData.getAdditionalCastData()));
            spell.onServerCastComplete(serverPlayer.level(), spellLevel, serverPlayer, magicData, false);
        }
    }

    public static void updateTargetData(LivingEntity caster, Entity entityHit, MagicData playerMagicData,
                                        AbstractSpell spell, Predicate<LivingEntity> filter) {
        if (playerMagicData.getAdditionalCastData() != null) return;

        String id = spell.getSpellId();
        if (id.equals("irons_spellbooks:teleport") || id.equals("irons_spellbooks:blood_step")) return;

        LivingEntity livingTarget = null;
        if (entityHit instanceof LivingEntity livingEntity && filter.test(livingEntity)) {
            livingTarget = livingEntity;
        } else if (entityHit instanceof PartEntity<?> partEntity &&
                partEntity.getParent() instanceof LivingEntity livingParent &&
                filter.test(livingParent)) {
            livingTarget = livingParent;
        }

        if (livingTarget != null) {
            playerMagicData.setAdditionalCastData(new TargetEntityCastData(livingTarget));
            if (caster instanceof ServerPlayer serverPlayer && spell.getCastType() != CastType.INSTANT) {
                PacketDistributor.sendToPlayer(serverPlayer, new SyncTargetingDataPacket(livingTarget, spell));
            }
        } else if (caster instanceof ServerPlayer serverPlayer) {
            serverPlayer.displayClientMessage(
                    Component.translatable("ui.irons_spellbooks.cast_error_target").withStyle(ChatFormatting.RED),
                    true);
        }
    }

    public static LivingEntity getSpellTarget(Optional<SpellCastAffix.TargetType> targetType,
                                              LivingEntity caster, LivingEntity contextTarget) {
        return targetType.filter(type -> type == SpellCastAffix.TargetType.SELF)
                .map(type -> caster).orElse(contextTarget);
    }

    public static void applyAllEffects(ItemStack stack, LivingEntity caster, LivingEntity target) {
        triggerAffixes.accept(stack, caster, target);
        checkGemBonus(stack, (gem, bonus) -> {
            switch (bonus.target) {
                case SPELL_DAMAGE_SELF, SPELL_HEAL_SELF -> bonus.applyEffect(gem, caster);
                case SPELL_DAMAGE_TARGET, SPELL_HEAL_TARGET -> bonus.applyEffect(gem, target);
            }
        });
    }

    public static void checkGemBonus(ItemStack itemStack, BiConsumer<GemInstance, SpellEffectBonus> processor) {
        if (itemStack.isEmpty()) return;
        LootCategory cat = LootCategory.forItem(itemStack);
        for (GemInstance g : SocketHelper.getGems(itemStack)) {
            if (!g.isValid()) continue;
            Gem gem = g.gem().get();
            gem.getBonus(cat, g.purity())
                    .filter(b -> b instanceof SpellEffectBonus)
                    .map(b -> (SpellEffectBonus) b)
                    .ifPresent(bonus -> processor.accept(g, bonus));
        }
    }

    public static @Nullable UUID getLastTarget(LivingEntity caster) {
        SpellCastData data = getAttach(caster);
        if (data == null) return null;
        return data.getLastTarget();
    }

    public static boolean isCurrentlyTriggering(LivingEntity caster) {
        SpellCastData data = getAttach(caster);
        if (data == null) return false;
        return data.getActiveTrigger() > caster.level().getGameTime();
    }

    public static void setTriggering(LivingEntity caster, boolean value) {
        if (value) {
            getAttach(caster, true).setActiveTrigger(caster.level().getGameTime() + 3L);
        }
        else getAttach(caster, true).setActiveTrigger(0L);
    }

    public static void setLastTarget(LivingEntity caster, UUID uuid) {
        getAttach(caster, true).setLastTarget(uuid);
    }

    public static long getLastEchoTick(LivingEntity caster) {
        SpellCastData data = getAttach(caster);
        if (data == null) return -1000L;
        return data.getLastEchoTick();
    }

    public static void setLastEchoTick(LivingEntity caster, long time) {
        getAttach(caster, true).setLastEchoTick(time);
    }

    public static @Nullable SpellCastData getAttach(LivingEntity caster) {
        return getAttach(caster, false);
    }

    public static SpellCastData getAttach(LivingEntity caster, boolean create) {
        if (!create && !caster.hasData(Fallen.AttachmentTypes.SPELL_CAST_DATA)) return null;
        return caster.getData(Fallen.AttachmentTypes.SPELL_CAST_DATA);
    }
}
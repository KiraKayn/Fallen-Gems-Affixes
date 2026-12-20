package net.kayn.fallen_gems_affixes.event.handlers;

import dev.shadowsoffire.apotheosis.loot.LootCategory;
import dev.shadowsoffire.apotheosis.socket.SocketHelper;
import dev.shadowsoffire.apotheosis.socket.gem.Gem;
import dev.shadowsoffire.apotheosis.socket.gem.GemInstance;
import dev.shadowsoffire.apotheosis.socket.gem.Purity;
import net.kayn.fallen_gems_affixes.Fallen;
import net.kayn.fallen_gems_affixes.adventure.socket.gem.bonus.PermanentEffectBonus;
import net.kayn.fallen_gems_affixes.attachment.permanent_effect_v2.PermanentEffectCapability;
import net.kayn.fallen_gems_affixes.network.ClientlikeClearPermanentEffectPacket;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;
import net.rtxyd.fallen.lib.runtime.forgemod.addon.apotheosis.EquipmentSlotUtil;

import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;

public class PermanentEffectEventsHandler {

    private static void onCurioEquip(LivingEntity entity, ItemStack itemStack, String slot, boolean remove) {
        if (EquipmentSlotUtil.curioSlotMatches(itemStack, entity, slot)) {
            checkGemBonus(itemStack, (bonus, rarity) -> {
                onEquipDefault(entity, bonus.getEffect(), bonus.getAmplifier(rarity), remove);
            });
        }
    }

    public static void checkGemBonus(ItemStack itemStack, BiConsumer<PermanentEffectBonus, Purity> processor) {
        if (itemStack.isEmpty()) return;
        LootCategory cat = LootCategory.forItem(itemStack);
        for (GemInstance g : SocketHelper.getGems(itemStack)) {
            if (!g.isValid()) continue;
            Purity purity = g.purity();
            Gem gem = g.gem().get();
            gem.getBonus(cat, purity)
                    .filter(b -> b instanceof PermanentEffectBonus)
                    .map(b -> (PermanentEffectBonus) b)
                    .ifPresent(bonus -> processor.accept(bonus, purity));
        }
    }

    private static void onEquip(LivingEntity entity, ItemStack itemStack, EquipmentSlot slot, boolean remove) {
        if (EquipmentSlotUtil.vanillaSlotMatches(itemStack, slot)) {
            checkGemBonus(itemStack, (bonus, rarity) -> {
                onEquipDefault(entity, bonus.getEffect(), bonus.getAmplifier(rarity), remove);
            });
        }
    }

    private static void onEquipDefault(LivingEntity entity, Holder<MobEffect> effect, int amplifier, boolean remove) {
        var cap = entity.getCapability(Fallen.Capabilities.PE_CAP);
        if (cap != null) {
            if (remove) {
                cap.removeEffect(effect, amplifier);
            }
            else {
                cap.addEffect(effect, amplifier);
            }
        }
    }

    public static void onEntityEquipmentChange(LivingEntity entity, ItemStack from, ItemStack to, EquipmentSlot slot) {
        onEquip(entity, from, slot, true);
        onEquip(entity, to, slot, false);
    }

    public static void onEntityCurioChange(LivingEntity entity, ItemStack from, ItemStack to, String slot) {
        onCurioEquip(entity, from, slot, true);
        onCurioEquip(entity, to, slot, false);
    }

    public static boolean shouldEffectRemove(LivingEntity entity, Holder<MobEffect> effect) {
        var a = entity.getCapability(Fallen.Capabilities.PE_CAP);
        if (a == null) return true;
        return !a.containsEffect(effect);
    }

    public static void tickPermanentEffects(LivingEntity entity) {
        if (entity.level() instanceof ServerLevel) {
            PermanentEffectCapability cap = entity.getCapability(Fallen.Capabilities.PE_CAP);
            if (cap != null) {
                cap.getContainer().forEachEffect((effect, levels) -> {
                    if (!entity.hasEffect(effect)) {
                        cap.addEffectSilent(effect, levels.getLast());
                    }
                });
            }
        }
    }

    public static void clearAndSync(Player entity) {
        if (entity instanceof ServerPlayer player) {
            PermanentEffectCapability cap = player.getCapability(Fallen.Capabilities.PE_CAP);
            if (cap != null) {
                for (Iterator<Map.Entry<Holder<MobEffect>, List<Integer>>> it = cap.getContainer().getIterator(); it.hasNext(); ) {
                    Map.Entry<Holder<MobEffect>, List<Integer>> entry = it.next();
                    if (player.hasEffect(entry.getKey())) {
                        cap.getEffectHandler().removeEffectNoSync(entry.getKey());
                        it.remove();
                    }
                }
                PacketDistributor.sendToPlayersTrackingEntityAndSelf(player, new ClientlikeClearPermanentEffectPacket(player.getId()));
            }
        }
    }
}

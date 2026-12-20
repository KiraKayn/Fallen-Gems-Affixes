package net.kayn.fallen_gems_affixes.event.handlers;

import net.kayn.fallen_gems_affixes.Fallen;
import net.kayn.fallen_gems_affixes.adventure.set.bonus.BonusResource;
import net.kayn.fallen_gems_affixes.adventure.set.bonus.EntitySetData;
import net.kayn.fallen_gems_affixes.adventure.set.bonus.ResourceInstance;
import net.kayn.fallen_gems_affixes.adventure.set.bonus.SetBonusHelper;
import net.kayn.fallen_gems_affixes.adventure.set.set_affix.SetAffixHelper;
import net.kayn.fallen_gems_affixes.adventure.set.set_affix.SetAffixInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.rtxyd.fallen.lib.runtime.forgemod.network.BoundHolder;
import net.rtxyd.fallen.lib.util.LongBitty;

import java.util.List;
import java.util.Map;

public class SetBonusEventsHandler {

    public static void updateOnEquipmentChange(LivingEntity entity, ItemStack from, ItemStack to) {
        List<SetAffixInstance> fromAffix = SetAffixHelper.getSetAffix(from);
        List<SetAffixInstance> toAffix = SetAffixHelper.getSetAffix(to);
        EntitySetData setData = SetBonusHelper.getEntitySetData(entity);
        if (!fromAffix.isEmpty()) {
            SetAffixInstance inst = fromAffix.getFirst();
            setData.removeSetAffix(inst.token());
        }
        if (!toAffix.isEmpty()) {
            SetAffixInstance inst = toAffix.getFirst();
            setData.applySetAffix(inst);
        }
        SetBonusHelper.updateSetHash(entity, setData);
    }
}
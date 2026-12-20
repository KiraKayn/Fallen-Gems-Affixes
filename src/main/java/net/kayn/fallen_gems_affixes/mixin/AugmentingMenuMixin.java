package net.kayn.fallen_gems_affixes.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.datafixers.util.Pair;
import dev.shadowsoffire.apotheosis.affix.Affix;
import dev.shadowsoffire.apotheosis.affix.ItemAffixes;
import dev.shadowsoffire.apotheosis.affix.augmenting.AugmentingMenu;
import dev.shadowsoffire.placebo.reload.DynamicHolder;
import net.kayn.fallen_gems_affixes.Fallen;
import net.kayn.fallen_gems_affixes.attachment.augment.AugmentHelper;
import net.minecraft.world.item.ItemStack;
import net.rtxyd.fallen.lib.runtime.forgemod.util.GameLifecycleHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

import java.util.function.Predicate;

@Mixin(AugmentingMenu.class)
public class AugmentingMenuMixin {

    @ModifyArg(
            method = "<init>",
            at = @At(
                    value = "INVOKE",
                    target = "Ldev/shadowsoffire/apotheosis/affix/augmenting/AugmentingMenu$1;<init>(Ldev/shadowsoffire/apotheosis/affix/augmenting/AugmentingMenu;Ldev/shadowsoffire/placebo/cap/InternalItemHandler;IIILjava/util/function/Predicate;)V",
                    ordinal = 0
            ),
            index = 5)
    public Predicate<ItemStack> addAugmentingTableGenesisCheck(Predicate<ItemStack> predicate) {
        return (stack) -> predicate.test(stack) && !AugmentHelper.hasAugment(stack, Fallen.Augments.GENESIS);
    }

//    @Inject(
//            method = "clickMenuButton",
//            at = @At("HEAD"),
//            cancellable = true,
//            remap = false
//    )
//    private void blockScrollAffixReroll(Player player, int id, CallbackInfoReturnable<Boolean> cir) {
//        if ((id & 0b1) != AugmentingMenu.REROLL) return;
//
//        int selected = id >> 1;
//        ItemStack mainItem = ((AugmentingMenu) (Object) this).getMainItem();
//        if (mainItem.isEmpty() || !mainItem.hasTag()) return;
//        if (!mainItem.getTag().contains(ErasureRecipe.TAG_SCROLL_AFFIXES)) return;
//
//        List<AffixInstance> affixes = AugmentingMenu.computeItemAffixes(mainItem);
//        if (selected >= affixes.size()) return;
//
//        AffixInstance inst = affixes.get(selected);
//        ListTag scrollList = mainItem.getTag().getList(ErasureRecipe.TAG_SCROLL_AFFIXES, Tag.TAG_STRING);
//        for (int i = 0; i < scrollList.size(); i++) {
//            if (scrollList.getString(i).equals(inst.affix().getId().toString())) {
//                cir.setReturnValue(false);
//                cir.cancel();
//                return;
//            }
//        }
//    }

    @WrapOperation(
            method = "clickMenuButton",
            at = @At(value = "INVOKE", target = "Ldev/shadowsoffire/apotheosis/affix/ItemAffixes$Builder;upgrade(Ldev/shadowsoffire/placebo/reload/DynamicHolder;F)Ldev/shadowsoffire/apotheosis/affix/ItemAffixes$Builder;"),
            remap = false
    )
    private ItemAffixes.Builder affixRerollRecord(ItemAffixes.Builder instance, DynamicHolder<Affix> affix, float level, Operation<ItemAffixes.Builder> original) {
        GameLifecycleHelper.submitContextCall(Fallen.ContextKeys.REROLLED_AFFIX, () -> Pair.of(affix, level));
        return original.call(instance, affix, level);
    }

    @WrapOperation(
            method = "clickMenuButton",
            at = @At(value = "INVOKE", target = "Ldev/shadowsoffire/apotheosis/affix/ItemAffixes$Builder;remove(Ldev/shadowsoffire/placebo/reload/DynamicHolder;)Ldev/shadowsoffire/apotheosis/affix/ItemAffixes$Builder;"),
            remap = false
    )
    private ItemAffixes.Builder affixRerollRecord2(ItemAffixes.Builder instance, DynamicHolder<Affix> affix, Operation<ItemAffixes.Builder> original) {
        var result = original.call(instance, affix);
        GameLifecycleHelper.submitContextCall(Fallen.ContextKeys.REROLLED_REMOVE, () -> affix);
        return result;
    }
}
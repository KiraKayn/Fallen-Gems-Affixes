package net.kayn.fallen_gems_affixes.mixin;

import dev.shadowsoffire.apotheosis.socket.SocketHelper;
import dev.shadowsoffire.apotheosis.socket.SocketedGems;
import net.kayn.fallen_gems_affixes.Fallen;
import net.kayn.fallen_gems_affixes.event.GemBonusModifier;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;


@Mixin(value = SocketHelper.class, remap = false)
public class SocketHelperMixin {
    @Inject(method = {"getGems"}, at = {@At("HEAD")})
    private static void suspendItemStack(ItemStack stack, CallbackInfoReturnable<SocketedGems> cir) {
        if (!GemBonusModifier.clientMarker.get()) {
            GemBonusModifier.suspendItemStack(stack);
        }
    }

    @Inject(method = {"getGemsImpl"}, at = {@At("HEAD")})
    private static void refreshItemHash(ItemStack stack, CallbackInfoReturnable<SocketedGems> cir) {
        if (stack.has(Fallen.DataComponents.AUGMENTS)) {
            GemBonusModifier.recordStateChange(stack);
        }
    }
}
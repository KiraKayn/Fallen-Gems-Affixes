package net.kayn.fallen_gems_affixes.mixin;

import dev.shadowsoffire.apotheosis.socket.AddSocketsRecipe;
import net.kayn.fallen_gems_affixes.adventure.socket.type.TieredSocketHelper;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.SmithingRecipeInput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = AddSocketsRecipe.class, remap = false)
public class TieredAddSocketsRecipeMixin {

    @Inject(method = "assemble(Lnet/minecraft/world/item/crafting/SmithingRecipeInput;Lnet/minecraft/core/HolderLookup$Provider;)Lnet/minecraft/world/item/ItemStack;", at = @At("RETURN"))
    private void markNewSocketAsRegular(SmithingRecipeInput inv, HolderLookup.Provider regs, CallbackInfoReturnable<ItemStack> cir) {
        ItemStack result = cir.getReturnValue();
        if (!result.isEmpty()) {
            TieredSocketHelper.addRegularSocket(result);
        }
    }
}
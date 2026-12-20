package net.kayn.fallen_gems_affixes.event.def;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.SmithingRecipeInput;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.Event;
import net.neoforged.bus.api.ICancellableEvent;


public class AssembleAugmentRecipeEvent extends Event implements ICancellableEvent {
    private final SmithingRecipeInput cont;
    private final Level level;
    public AssembleAugmentRecipeEvent(SmithingRecipeInput cont, Level level) {
        this.cont = cont;
        this.level = level;
    }

    public Level getLevel() {
        return level;
    }

    public SmithingRecipeInput getContainer() {
        return cont;
    }

    public ItemStack getAugmentItem() {
        return cont.getItem(2);
    }

    public ItemStack getItem() {
        return cont.getItem(1);
    }

    public ItemStack getResult() {
        return cont.getItem(3);
    }
}

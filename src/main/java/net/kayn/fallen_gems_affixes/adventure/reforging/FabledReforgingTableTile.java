package net.kayn.fallen_gems_affixes.adventure.reforging;

import dev.shadowsoffire.apotheosis.Apoth;
import dev.shadowsoffire.placebo.block_entity.TickingBlockEntity;
import dev.shadowsoffire.placebo.cap.InternalItemHandler;
import net.kayn.fallen_gems_affixes.Fallen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.IItemHandler;

import java.util.Optional;
import java.util.function.Supplier;

public class FabledReforgingTableTile extends BlockEntity implements TickingBlockEntity {
    public int time = 0;
    public boolean step1 = true;

    public InternalItemHandler inv = new InternalItemHandler(2) {
        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            if (slot == 0) return FabledReforgingTableTile.this.isValidRarityMat(stack);
            return stack.is(Apoth.Items.SIGIL_OF_REBIRTH);
        }

        @Override
        protected void onContentsChanged(int slot) {
            FabledReforgingTableTile.this.setChanged();
        }
    };

    Supplier<IItemHandler> invCap = () -> this.inv;

    public FabledReforgingTableTile(BlockPos pWorldPosition, BlockState pBlockState) {
        super(Fallen.FabledReforging.TILE_TYPE.get(), pWorldPosition, pBlockState);
    }

    public boolean isValidRarityMat(ItemStack stack) {
        return stack.getItem() == BuiltInRegistries.ITEM.get(Fallen.Misc.FABLED_MATERIAL);
    }

    public Optional<RecipeHolder<FabledReforgingRecipe>> getRecipe() {
        if (this.level == null) return Optional.empty();
        return this.level.getRecipeManager()
                .getAllRecipesFor(Fallen.FabledReforging.FABLED_REFORGING_TYPE.get())
                .stream()
                .findFirst();
    }

    @Override
    public void clientTick(Level pLevel, BlockPos pPos, BlockState pState) {
        Player player = pLevel.getNearestPlayer(pPos.getX() + 0.5D, pPos.getY() + 0.5D, pPos.getZ() + 0.5D, 4, false);
        if (player != null) {
            this.time++;
        } else {
            if (this.time == 0 && this.step1) return;
            else this.time++;
        }

        if (this.step1 && this.time == 59) {
            this.step1 = false;
            this.time = 0;
        } else if (this.time == 4 && !this.step1) {
            RandomSource rand = pLevel.random;
            for (int i = 0; i < 6; i++) {
                pLevel.addParticle(ParticleTypes.CRIT,
                        pPos.getX() + 0.5 - 0.1 * rand.nextDouble(),
                        pPos.getY() + 13 / 16D,
                        pPos.getZ() + 0.5 + 0.1 * rand.nextDouble(),
                        0, 0, 0);
            }
            pLevel.playLocalSound(pPos.getX(), pPos.getY(), pPos.getZ(),
                    SoundEvents.ANVIL_PLACE, SoundSource.BLOCKS,
                    0.03F, 1.7F + rand.nextFloat() * 0.2F, true);
            this.step1 = true;
            this.time = 0;
        }
    }
}
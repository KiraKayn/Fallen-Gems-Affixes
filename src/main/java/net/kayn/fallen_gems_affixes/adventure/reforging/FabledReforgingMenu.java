package net.kayn.fallen_gems_affixes.adventure.reforging;

import dev.shadowsoffire.apotheosis.Apoth;
import dev.shadowsoffire.apotheosis.affix.AffixHelper;
import dev.shadowsoffire.apotheosis.loot.LootCategory;
import dev.shadowsoffire.apotheosis.loot.LootRarity;
import dev.shadowsoffire.apotheosis.loot.RarityRegistry;
import dev.shadowsoffire.placebo.cap.InternalItemHandler;
import dev.shadowsoffire.placebo.menu.BlockEntityMenu;
import dev.shadowsoffire.placebo.reload.DynamicHolder;
import net.kayn.fallen_gems_affixes.Fallen;
import net.kayn.fallen_gems_affixes.adventure.set.set_affix.SetAffix;
import net.kayn.fallen_gems_affixes.adventure.set.set_affix.SetAffixHelper;
import net.kayn.fallen_gems_affixes.adventure.set.set_affix.SetAffixInstance;
import net.kayn.fallen_gems_affixes.adventure.set.set_affix.SetAffixRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.SlotItemHandler;
import net.rtxyd.fallen.lib.runtime.forgemod.network.BoundHolder;
import org.jetbrains.annotations.NotNull;

import java.util.*;
import java.util.stream.Collectors;

public class FabledReforgingMenu extends BlockEntityMenu<FabledReforgingTableTile> {

    public static final String REFORGE_SEED = "fga_fabled_reforge_seed";

    protected final Player player;
    protected InternalItemHandler itemInv = new InternalItemHandler(1);
    protected InternalItemHandler choicesInv = new InternalItemHandler(3);
    protected final int[] costs = new int[3];
    protected int seed = -1;

    private final List<SetAffix> currentChoices = new ArrayList<>();

    public FabledReforgingMenu(int id, Inventory inv, BlockPos pos) {
        super(Fallen.FabledReforging.MENU_TYPE.get(), id, inv, pos);
        this.player = inv.player;

        this.addSlot(new UpdatingSlot(this.itemInv, 0, 81, 62, stack -> !LootCategory.forItem(stack).isNone()) {
            @Override public int getMaxStackSize() { return 1; }
            @Override public int getMaxStackSize(ItemStack s) { return 1; }
        });
        this.addSlot(new UpdatingSlot(this.tile.inv, 0, 39, 40, this.tile::isValidRarityMat));
        this.addSlot(new UpdatingSlot(this.tile.inv, 1, 123, 86, stack -> stack.getItem() == Apoth.Items.SIGIL_OF_REBIRTH));
        this.addSlot(new FabledResultSlot(this.choicesInv, 0, 27, 135));
        this.addSlot(new FabledResultSlot(this.choicesInv, 1, 81, 135));
        this.addSlot(new FabledResultSlot(this.choicesInv, 2, 135, 135));
        this.addPlayerSlots(inv, 8, 184);

        this.mover.registerRule((stack, slot) -> slot >= this.playerInvStart && !LootCategory.forItem(stack).isNone(), 0, 1);
        this.mover.registerRule((stack, slot) -> slot >= this.playerInvStart && this.tile.isValidRarityMat(stack), 1, 2);
        this.mover.registerRule((stack, slot) -> slot >= this.playerInvStart && stack.getItem() == Apoth.Items.SIGIL_OF_REBIRTH, 2, 3);
        this.mover.registerRule((stack, slot) -> slot < this.playerInvStart, this.playerInvStart, this.hotbarStart + 9);
        this.registerInvShuffleRules();

        this.updateSeed();
        this.addDataSlot(DataSlot.shared(this.costs, 0));
        this.addDataSlot(DataSlot.shared(this.costs, 1));
        this.addDataSlot(DataSlot.shared(this.costs, 2));
    }

    @Override
    public void removed(Player pPlayer) {
        super.removed(pPlayer);
        this.clearContainer(pPlayer, this.itemInv);
    }

    protected void updateSeed() {
        int seed = this.player.getPersistentData().getInt(REFORGE_SEED);
        if (seed == 0) {
            seed = this.player.getRandom().nextInt();
            this.player.getPersistentData().putInt(REFORGE_SEED, seed);
        }
        this.seed = seed;
    }

    public int getMatCount() { return this.getSlot(1).getItem().getCount(); }
    public int getSigilCount() { return this.getSlot(2).getItem().getCount(); }

    public int getSigilCost(int slot) { return this.costs[0]; }
    public int getMatCost(int slot) { return this.costs[1]; }
    public int getLevelCost(int slot) { return this.costs[2]; }

    public DynamicHolder<LootRarity> getFabledRarity() {
        DynamicHolder<LootRarity> rarity = RarityRegistry.INSTANCE.holder(Fallen.Common.FABLED_ID);
        if (!rarity.isBound()) return RarityRegistry.INSTANCE.emptyHolder();
        return rarity;
    }

    private List<SetAffix> computeChoices(ItemStack input) {
        LootCategory cat = LootCategory.forItem(input);
        DynamicHolder<LootRarity> fabledRarity = getFabledRarity();
        if (fabledRarity == null) return List.of();

        List<SetAffix> applicable = Fallen.FGARegistries.SET_AFFIX_REGISTRY.getValues().stream()
                .filter(sa -> sa.canApplyTo(input, cat, fabledRarity.get()))
                .collect(Collectors.toList());

        if (applicable.isEmpty()) return List.of();
        Random rand = new Random((long) this.seed ^ BuiltInRegistries.ITEM.getKey(input.getItem()).hashCode());
        Collections.shuffle(applicable, rand);
        return applicable.subList(0, Math.min(3, applicable.size()));
    }

    private ItemStack buildChoiceStack(ItemStack input, SetAffix setAffix) {
        ItemStack output = input.copy();
        DynamicHolder<LootRarity> fabled = getFabledRarity();

        if (fabled.isBound()) {
            AffixHelper.setRarity(output, fabled.get());
        } else {
            return ItemStack.EMPTY;
        }
        BoundHolder<SetAffix> holder = Fallen.FGARegistries.SET_AFFIX_REGISTRY.holder(setAffix);
        SetAffixRegistry.SetAffixToken token = Fallen.FGARegistries.SET_AFFIX_REGISTRY.getTokenByAffix(holder);
        SetAffixHelper.applySetAffix(output, new SetAffixInstance(
                token,
                output,
                fabled,
                setAffix.getBonus(),
                0.5f));
        return output;
    }

    @Override
    public void slotsChanged(Container pContainer) {
        Optional<RecipeHolder<FabledReforgingRecipe>> recipeOpt = this.tile.getRecipe();
        if (recipeOpt.isPresent()) {
            FabledReforgingRecipe recipe = recipeOpt.get().value();
            this.costs[0] = recipe.sigilCost();
            this.costs[1] = recipe.matCost();
            this.costs[2] = recipe.levelCost();
        } else {
            this.costs[0] = 1;
            this.costs[1] = 1;
            this.costs[2] = 5;
        }

        ItemStack input = this.getSlot(0).getItem();
        boolean hasMat = !this.getSlot(1).getItem().isEmpty();

        this.currentChoices.clear();

        if (!input.isEmpty() && hasMat) {
            this.currentChoices.addAll(computeChoices(input));
        }

        for (int slot = 0; slot < 3; slot++) {
            if (slot < this.currentChoices.size()) {
                this.choicesInv.setStackInSlot(slot, buildChoiceStack(input, this.currentChoices.get(slot)));
            } else {
                this.choicesInv.setStackInSlot(slot, ItemStack.EMPTY);
            }
        }

        super.slotsChanged(pContainer);
        this.tile.setChanged();
    }

    public class FabledResultSlot extends SlotItemHandler {
        public FabledResultSlot(IItemHandler itemHandler, int index, int xPosition, int yPosition) {
            super(itemHandler, index, xPosition, yPosition);
        }

        @Override
        public boolean mayPlace(@NotNull ItemStack stack) { return false; }

        @Override
        public boolean mayPickup(Player playerIn) {
            ItemStack input = FabledReforgingMenu.this.getSlot(0).getItem();
            if (input.isEmpty()) return false;
            if (FabledReforgingMenu.this.getSlot(1).getItem().isEmpty()) return false;
            if (playerIn.isCreative()) return super.mayPickup(playerIn);

            int idx = this.getSlotIndex();
            int sigils = FabledReforgingMenu.this.getSigilCount();
            int sigilCost = FabledReforgingMenu.this.getSigilCost(idx);
            int mats = FabledReforgingMenu.this.getMatCount();
            int matCost = FabledReforgingMenu.this.getMatCost(idx);
            int levels = FabledReforgingMenu.this.player.experienceLevel;
            int levelCost = FabledReforgingMenu.this.getLevelCost(idx);

            return sigils >= sigilCost && mats >= matCost && levels >= levelCost && super.mayPickup(playerIn);
        }

        @Override
        public void onTake(Player player, ItemStack stack) {
            if (!player.level().isClientSide) {
                FabledReforgingMenu.this.getSlot(0).set(ItemStack.EMPTY);
                if (!player.isCreative()) {
                    int idx = this.getSlotIndex();
                    int sigilCost = FabledReforgingMenu.this.getSigilCost(idx);
                    int matCost = FabledReforgingMenu.this.getMatCost(idx);
                    int levelCost = FabledReforgingMenu.this.getLevelCost(idx);

                    FabledReforgingMenu.this.getSlot(1).getItem().shrink(matCost);
                    FabledReforgingMenu.this.getSlot(2).getItem().shrink(sigilCost);

                    player.giveExperienceLevels(-levelCost);
                }
                player.getPersistentData().putInt(REFORGE_SEED, player.getRandom().nextInt());
                FabledReforgingMenu.this.updateSeed();
            }
            player.playSound(SoundEvents.EVOKER_CAST_SPELL, 0.99F, player.level().random.nextFloat() * 0.25F + 1.0F);
            player.playSound(SoundEvents.AMETHYST_CLUSTER_STEP, 0.34F, player.level().random.nextFloat() * 0.2F + 0.8F);
            player.playSound(SoundEvents.SMITHING_TABLE_USE, 0.45F, player.level().random.nextFloat() * 0.5F + 0.75F);
        }
    }
}
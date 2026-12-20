package net.kayn.fallen_gems_affixes.adventure.reforging;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.shadowsoffire.apotheosis.affix.reforging.ReforgingRecipe;
import net.kayn.fallen_gems_affixes.Fallen;
import net.minecraft.core.HolderLookup;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeInput;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;

public record FabledReforgingRecipe(int matCost, int sigilCost, int levelCost) implements Recipe<RecipeInput> {
    public static final MapCodec<FabledReforgingRecipe> CODEC = RecordCodecBuilder.mapCodec(inst -> inst.group(
                    Codec.intRange(1, 99).fieldOf("material_cost").forGetter(FabledReforgingRecipe::matCost),
                    Codec.intRange(0, 99).fieldOf("sigil_cost").forGetter(FabledReforgingRecipe::sigilCost),
                    Codec.intRange(0, 65536).fieldOf("level_cost").forGetter(FabledReforgingRecipe::levelCost))
            .apply(inst, FabledReforgingRecipe::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, FabledReforgingRecipe> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, FabledReforgingRecipe::matCost,
            ByteBufCodecs.VAR_INT, FabledReforgingRecipe::sigilCost,
            ByteBufCodecs.VAR_INT, FabledReforgingRecipe::levelCost,
            FabledReforgingRecipe::new);

    public static class Serializer implements RecipeSerializer<FabledReforgingRecipe> {

        public static final FabledReforgingRecipe.Serializer INSTANCE = new FabledReforgingRecipe.Serializer();

        @Override
        public MapCodec<FabledReforgingRecipe> codec() {
            return CODEC;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, FabledReforgingRecipe> streamCodec() {
            return STREAM_CODEC;
        }

    }

    @Override
    @Deprecated
    public boolean matches(RecipeInput input, Level level) {
        return false;
    }

    @Override
    @Deprecated
    public ItemStack assemble(RecipeInput input, HolderLookup.Provider registries) {
        return ItemStack.EMPTY;
    }

    @Override
    @Deprecated
    public boolean canCraftInDimensions(int width, int height) {
        return false;
    }

    @Override
    @Deprecated
    public ItemStack getResultItem(HolderLookup.Provider registries) {
        return ItemStack.EMPTY;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return ReforgingRecipe.Serializer.INSTANCE;
    }

    @Override
    public RecipeType<?> getType() {
        return Fallen.FabledReforging.FABLED_REFORGING_TYPE.get();
    }
}
package net.kayn.fallen_gems_affixes.item;

import com.mojang.serialization.*;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.kayn.fallen_gems_affixes.Fallen;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.crafting.ICustomIngredient;
import net.neoforged.neoforge.common.crafting.IngredientType;

import java.util.stream.Stream;

public class AffixScrollIngredient implements ICustomIngredient {
    public static final IngredientType<AffixScrollIngredient> TYPE = new IngredientType<>(
            new MapCodec<AffixScrollIngredient>() {
                @Override
                public <T> Stream<T> keys(DynamicOps<T> ops) {
                    return Stream.empty();
                }

                @Override
                public <T> DataResult<AffixScrollIngredient> decode(DynamicOps<T> ops, MapLike<T> input) {
                    return DataResult.success(new AffixScrollIngredient());
                }

                @Override
                public <T> RecordBuilder<T> encode(AffixScrollIngredient input, DynamicOps<T> ops, RecordBuilder<T> prefix) {
                    return prefix;
                }
            }, new StreamCodec<RegistryFriendlyByteBuf, AffixScrollIngredient>() {
        @Override
        public AffixScrollIngredient decode(RegistryFriendlyByteBuf buffer) {
            return new AffixScrollIngredient();
        }

        @Override
        public void encode(RegistryFriendlyByteBuf buffer, AffixScrollIngredient value) {}
    }
    );

    @Override
    public boolean test(ItemStack itemStack) {
        return itemStack.is(Fallen.ModItems.AFFIX_SCROLL);
    }

    @Override
    public Stream<ItemStack> getItems() {
        return Stream.of(new ItemStack(Fallen.ModItems.AFFIX_SCROLL.get(), 1));
    }

    @Override
    public boolean isSimple() {
        return false;
    }

    @Override
    public IngredientType<?> getType() {
        return TYPE;
    }
}

package net.kayn.fallen_gems_affixes.util;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import net.kayn.fallen_gems_affixes.FallenGemsAffixes;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.rtxyd.fallen.lib.runtime.forgemod.addon.Cooldowns;

import java.util.HexFormat;
import java.util.function.Supplier;

public class MiscUtil {
    public static final Codec<Integer> COLOR_CODEC = Codec.STRING.xmap(s -> Integer.parseInt(s.startsWith("#") ? s.substring(1) : s, 16), i -> HexFormat.of().withUpperCase().toHexDigits(i & 0xFFFFFF, 6));

    public static ResourceLocation createCooldown(String path) {
        return FallenGemsAffixes.id("fga." + path);
    }

    public static boolean isShiftDown() {
        return net.minecraft.client.gui.screens.Screen.hasShiftDown();
    }

    public static boolean isOnCooldown(ResourceLocation id, LivingEntity entity) {
        return Cooldowns.isOnCooldown(id, entity);
    }

    public static void startCooldown(ResourceLocation id, LivingEntity entity, int cooldown) {
        Cooldowns.startCooldown(id, entity, cooldown);
    }

    public static String formatFlat(float value) {
        return String.format("%s%s", value < 0 ? "" : "+", value);
    }

    public static String formatPercentage(float value) {
        return String.format("%s%s%%", value < 0 ? "" : "+", fmt(value * 100));
    }

    public static <T extends Recipe<?>> Supplier<RecipeSerializer<T>> simpleRecipeSerializer(Supplier<T> supplier) {
        return () -> new RecipeSerializer() {
            @Override
            public MapCodec<T> codec() {
                return MapCodec.unit(supplier);
            }

            @Override
            public StreamCodec<RegistryFriendlyByteBuf, T> streamCodec() {
                return new StreamCodec<RegistryFriendlyByteBuf, T>() {
                    @Override
                    public T decode(RegistryFriendlyByteBuf registryFriendlyByteBuf) {
                        return supplier.get();
                    }

                    @Override
                    public void encode(RegistryFriendlyByteBuf o, T t) {

                    }
                };
            }
        };
    }

    public static String fmt(float f) {
        if (f == (long) f) return String.format("%d", (long) f);
        else return ItemAttributeModifiers.ATTRIBUTE_MODIFIER_FORMAT.format(f);
    }
}

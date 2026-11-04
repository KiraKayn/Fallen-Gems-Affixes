package net.kayn.fallen_gems_affixes.util;

import com.mojang.serialization.Codec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;

import java.util.HexFormat;

public class MiscUtil {
    public static final Codec<Integer> COLOR_CODEC = Codec.STRING.xmap(s -> Integer.parseInt(s.startsWith("#") ? s.substring(1) : s, 16), i -> HexFormat.of().withUpperCase().toHexDigits(i & 0xFFFFFF, 6));

    public static boolean isOnCooldown(ResourceLocation id, float cooldown, LivingEntity entity) {
        long lastApplied = entity.getPersistentData().getLong("fga._cooldown." + id.toString());
        return lastApplied != 0 && lastApplied + cooldown >= entity.level().getGameTime();
    }

    public static void startCooldown(ResourceLocation id, LivingEntity entity) {
        entity.getPersistentData().putLong("fga._cooldown." + id.toString(), entity.level().getGameTime());
    }

    public static String formatFlat(float value) {
        return String.format("%s%s", value < 0 ? "" : "+", value);
    }
}

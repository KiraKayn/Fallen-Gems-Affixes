package net.kayn.fallen_gems_affixes.util;

import net.kayn.fallen_gems_affixes.Fallen;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;

public class BossUtil {

    public static boolean isBoos(LivingEntity entity) {
        return entity.getType().is(Fallen.Tags.FORGE_BOSSES)
                || entity.getType().is(Fallen.Tags.BOSS_TAG)
                || isApotheosisBoss(entity);
    }

    public static boolean isBoss(LivingEntity entity, TagKey<EntityType<?>> extraBossTag) {
        return entity.getType().is(Fallen.Tags.FORGE_BOSSES)
                || entity.getType().is(extraBossTag)
                || isApotheosisBoss(entity);
    }

    public static boolean isExtraBossTag(LivingEntity entity, TagKey<EntityType<?>> extraBossTag) {
        return entity.getType().is(extraBossTag);
    }

    public static boolean isApotheosisBoss(LivingEntity entity) {
        CompoundTag tag = entity.getPersistentData();
        return tag.getBoolean("apoth.boss");
    }
}

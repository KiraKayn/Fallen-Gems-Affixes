package net.kayn.fallen_gems_affixes.adventure.set.bonus;

import org.jetbrains.annotations.NotNull;

import java.util.Collection;
import java.util.Collections;

public interface IQueryContext {
    public static final IQueryContext DEFAULT = new IQueryContext() {
        @Override
        public @NotNull BonusResource.Ability getAbility() {
            return BonusResource.Ability.NONE;
        }
        @Override
        public Object execute() {
            return null;
        }
    };
    @NotNull BonusResource.Ability getAbility();
    default boolean isAttached() {
        return false;
    }
    Object execute();
    default <T> Collection<T> getCollectionOf(Class<T> tClass) {
        return Collections.emptyList();
    }
}

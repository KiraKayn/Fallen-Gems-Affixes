package net.kayn.fallen_gems_affixes.adventure.set.bonus;

public record EntitySetBonusFullData(EntitySetBonuses bonuses,
                                     EntityResources resources,
                                     EntitySetData setData) {
    public static final EntitySetBonusFullData EMPTY = new EntitySetBonusFullData(EntitySetBonuses.EMPTY, EntityResources.EMPTY, EntitySetData.EMPTY);
    public boolean isEmpty() {
        return setData.isEmpty();
    }
}

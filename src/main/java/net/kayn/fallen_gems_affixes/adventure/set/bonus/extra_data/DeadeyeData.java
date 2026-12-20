package net.kayn.fallen_gems_affixes.adventure.set.bonus.extra_data;

import java.util.UUID;

public class DeadeyeData {
    private long lastAction = 0L;
    private long stackHit = 0L;
    private float damageBoost = 0.0f;
    private int stacks = 0;
    private boolean isMaxFocus;

    public long getLastAction() {
        return lastAction;
    }
    public void updateLastAction(long time) {
        this.lastAction = time;
    }

    public float getDamageBoost() {
        return damageBoost;
    }

    public void setDamageBoost(float boost) {
        this.damageBoost = boost;
    }

    public int getStacks() {
        return stacks;
    }

    public void setStacks(int value) {
        stacks = value;
    }

    public long getStackHit() {
        return stackHit;
    }

    public void setStackHit(long value) {
        stackHit = value;
    }

    public boolean maxFocus() {
        return false;
    }

    public record MarkData(UUID markedBy, long endTime) {
        public static final MarkData EMPTY = new MarkData(null, -1);
    }
}

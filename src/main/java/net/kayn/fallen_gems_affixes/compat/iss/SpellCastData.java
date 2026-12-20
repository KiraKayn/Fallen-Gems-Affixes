package net.kayn.fallen_gems_affixes.compat.iss;

import java.util.UUID;

public class SpellCastData {
    private UUID lastTarget;
    private long activeTrigger = 0L;
    private long lastEchoTick = -1000L;
    private String focusSpellId;
    private int consecutiveStacks;

    public UUID getLastTarget() {
        return lastTarget;
    }

    public SpellCastData setLastTarget(UUID uuid) {
        this.lastTarget = uuid;
        return this;
    }

    public long getActiveTrigger() {
        return activeTrigger;
    }

    public void setActiveTrigger(long activeTrigger) {
        this.activeTrigger = activeTrigger;
    }

    public long getLastEchoTick() {
        return lastEchoTick;
    }

    public void setLastEchoTick(long lastEchoTick) {
        this.lastEchoTick = lastEchoTick;
    }

    public String getFocusSpellId() {
        return focusSpellId;
    }

    public SpellCastData setFocusSpellId(String focusSpellId) {
        this.focusSpellId = focusSpellId;
        return this;
    }

    public int getStacks() {
        return consecutiveStacks;
    }

    public SpellCastData setStacks(int stacks) {
        this.consecutiveStacks = stacks;
        return this;
    }
}

package net.kayn.fallen_gems_affixes.attachment.permanent_effect_v2;

import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffect;

import java.util.*;
import java.util.function.BiConsumer;

public class PermanentEffectContainer {
    Map<Holder<MobEffect>, List<Integer>> dataMap = new HashMap<>();

    public Set<Holder<MobEffect>> getEffects() {
        return this.dataMap.keySet();
    }

    public void addEffect(Holder<MobEffect> effect, int amplifier) {
        this.dataMap.compute(effect, (a, b) -> {
            if (b == null) {
                b = new ArrayList<>();
                b.add(amplifier);
            } else {
                b.add(amplifier);
                b.sort(Comparator.naturalOrder());
            }
            return b;
        });
    }

    public int tryRemoveEffect(Holder<MobEffect> effect, int amplifier) {
        List<Integer> levels = this.dataMap.get(effect);
        if (levels != null) {
            if (levels.size() == 1) {
                this.removeEffect(effect);
            } else {
                levels.remove(Integer.valueOf(amplifier));
            }
            return amplifier;
        }
        return -1;
    }

    public void removeEffect(Holder<MobEffect> effect) {
        this.dataMap.remove(effect);
    }

    public void clearEffects() {
        this.dataMap.clear();
    }

    public Iterator<Map.Entry<Holder<MobEffect>, List<Integer>>> getIterator() {
        return this.dataMap.entrySet().iterator();
    }

    public void forEachEffect(BiConsumer<Holder<MobEffect>, List<Integer>> consumer) {
        this.dataMap.forEach(consumer);
    }

    public boolean containsEffect(Holder<MobEffect> effect) {
        return this.dataMap.containsKey(effect);
    }
}

package net.kayn.fallen_gems_affixes.attachment.augment;

import dev.shadowsoffire.apotheosis.affix.Affix;
import dev.shadowsoffire.apotheosis.affix.AffixInstance;
import dev.shadowsoffire.placebo.reload.DynamicHolder;
import net.kayn.fallen_gems_affixes.Fallen;
import net.minecraft.util.Mth;
import net.rtxyd.fallen.lib.runtime.forgemod.network.BoundHolder;
import net.rtxyd.fallen.lib.util.ins_attr.AFactorInsAttributeSystem;
import net.rtxyd.fallen.lib.util.ins_attr.AInsAttribute;
import net.rtxyd.fallen.lib.util.ins_attr.InsAttributeModifier;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public class ToModifyAffixes extends AFactorInsAttributeSystem<DynamicHolder<Affix>, AffixInstance, ToModifyAffixes.AffixPowerAttribute, LiveAugments> {

    public static final ToModifyAffixes EMPTY = new ToModifyAffixes(Collections.emptyMap(), LiveAugments.EMPTY);
    private Map<DynamicHolder<Affix>, AffixInstance> output;

    public ToModifyAffixes(Map<DynamicHolder<Affix>, AffixInstance> affixes, LiveAugments augments) {
        super(affixes, augments);
    }

    @Override
    public AffixPowerAttribute parse(DynamicHolder<Affix> key, AffixInstance ins) {
            AffixPowerAttribute attr = new AffixPowerAttribute(ins, new HashMap<>(), ins.level());
            for (AugmentInstance instance : this.getFactor().instances()) {
                BoundHolder<AugmentMeta> meta = instance.meta();
                InsAttributeModifier modifier = meta.get().onAffixPowerModifier(key, instance);
                if (modifier != null && !modifier.isEmpty()) {
                    attr.addModifier(modifier);
                }
            }
            return attr;
    }

    @Override
    public AffixInstance createInsWith(AffixInstance old, float value) {
        return new AffixInstance(old.affix(), Mth.clamp(value, 0, Fallen.Common.MAX_AFFIX_LEVEL), old.rarity(), old.stack());
    }

    public Map<DynamicHolder<Affix>, AffixInstance> getOutput() {
        if (this.output == null) {
            this.output = this.output();
        }
        return output;
    }

    public Optional<Float> diffLevel(DynamicHolder<Affix> key) {
        AffixInstance instOriginal = getInput().get(key);
        AffixInstance instOutput = getOutput().get(key);
        if (instOriginal != null && instOutput != null) {
            return Optional.of(instOutput.level() - instOriginal.level());
        }
        return Optional.empty();
    }

    public static class AffixPowerAttribute extends AInsAttribute<AffixInstance> {
        public AffixPowerAttribute(AffixInstance affixInstance, Map<String,InsAttributeModifier> modifiers, float initBase) {
            super(affixInstance, modifiers, initBase);
        }
    }
}
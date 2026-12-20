package net.kayn.fallen_gems_affixes;

import net.rtxyd.fallen.lib.runtime.forgemod.SimpleMixinConnector;
import org.spongepowered.asm.mixin.Mixins;
import org.spongepowered.asm.mixin.connect.IMixinConnector;

public class FGAMixinConnector implements IMixinConnector {

    @Override
    public void connect() {

        Mixins.addConfiguration("fallen_gems_affixes.mixins.json");

        boolean isISSExist = SimpleMixinConnector.isModLoaded("irons_spellbooks");
        if (isISSExist) {
            Mixins.addConfiguration("fallen_gems_affixes.iss.mixins.json");
        }

        boolean isCelestisynthExist = SimpleMixinConnector.isModLoaded("celestisynth");
        if (isCelestisynthExist) {
            Mixins.addConfiguration("fallen_gems_affixes.celestisynth.mixins.json");
        }
    }
}
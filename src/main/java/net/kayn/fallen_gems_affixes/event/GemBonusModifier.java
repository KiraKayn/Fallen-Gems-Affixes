package net.kayn.fallen_gems_affixes.event;

import dev.shadowsoffire.apotheosis.socket.gem.Purity;
import dev.shadowsoffire.apotheosis.socket.gem.bonus.GemBonus;
import dev.shadowsoffire.placebo.util.StepFunction;
//import net.kayn.fallen_gems_affixes.adventure.socket.CatalystSocketHelper;
//import net.kayn.fallen_gems_affixes.attachment.augment.AugmentHelper;
//import net.kayn.fallen_gems_affixes.attachment.augment.AugmentInstance;
import net.kayn.fallen_gems_affixes.Fallen;
import net.kayn.fallen_gems_affixes.adventure.socket.type.CatalystSocketHelper;
import net.kayn.fallen_gems_affixes.attachment.augment.AugmentHelper;
import net.kayn.fallen_gems_affixes.attachment.augment.AugmentInstance;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;
import net.rtxyd.fallen.lib.api.annotation.FallenInserter;
import net.rtxyd.fallen.lib.api.annotation.Options;
import net.rtxyd.fallen.lib.runtime.forgemod.util.ItemStackCakyHandler;
import net.rtxyd.fallen.lib.type.util.patch.IInserterContext;
import net.rtxyd.fallen.lib.util.MutableInteger;
import net.rtxyd.fallen.lib.util.ObjectModifierFactory;
import net.rtxyd.fallen.lib.util.ins_attr.AttrCalc;
import net.rtxyd.fallen.lib.util.ins_attr.InsAttributeModifier;
import net.rtxyd.fallen.lib.util.patch.InserterType;
import net.rtxyd.fallen.lib.util.patch.PatchOption;

import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.Objects;

/**
 * This class should manage the logic on both client and server, must be thread-safe.
 *
 * <p>Genesis priority: if the item carries a Genesis augment, its {@code gemPower} value
 * is used exclusively. No hasGems guard — Genesis always controls gem scaling once applied.
 * Only if Genesis is absent does it fall through to the GemPower augment.
 */
public class GemBonusModifier {
    private static ObjectModifierFactory FACTORY;
    public static final ThreadLocal<ItemStack> currentSuspendedItemStack = ThreadLocal.withInitial(() -> ItemStack.EMPTY);
    public static final ThreadLocal<Boolean> clientMarker = ThreadLocal.withInitial(() -> false);

    @FallenInserter(value = InserterType.STANDARD, options = @Options(PatchOption.REPLACE_RETURN))
    public static Object modifier(IInserterContext<Object, Object> ctx, Object... args) {
        if (args.length > 0 && args[0] instanceof Purity purity) {
            Object ret = ctx.ret();
            if (ret != null) {
                return modifyLPre(ctx.receiver(), purity, ctx.ret());
            }
        }
        return ctx.ret();
    }

    public static void bootstrap() {
        if (FACTORY == null) {
            FACTORY = new ObjectModifierFactory(s -> {
                String name = s.toLowerCase();
                if (name.startsWith("cool") || name.endsWith("cool")) return true;
                return name.startsWith("cost") || name.endsWith("cost");
            }, 1);
        }
        NeoForge.EVENT_BUS.addListener(EventPriority.HIGHEST, GemBonusModifier::onTooltipEvent);
    }

    // since gem stats are mostly computed on serverside.
    // if there are some gem stats computed on clientside (visual things),
    // we need to improve this implementation at that time.
    public static void onTooltipEvent(ItemTooltipEvent event) {
        if (event.getEntity() != null) {
            clientMarker.set(event.getEntity().level().isClientSide);
        }
        suspendItemStack(event.getItemStack());
    }

    public static void suspendItemStack(ItemStack stack) {
        currentSuspendedItemStack.set(stack);
    }

    public static boolean clazzCheck(Class<?> clazz) {
        return GemBonus.class.isAssignableFrom(clazz.getNestHost()) && !FACTORY.isInBlackList(clazz);
    }

    public static Object modifyL(Object obj, float multiplied) {
        return FACTORY.copyAndModifyNumbers(obj, multiplied);
    }

    /**
     * Stores original gem data and maps them to an array by purity ordinal,
     * Gem data state changes are caught by {@literal  Fallen.DataComponents.GEM_DATA_STATE}
     * @param receiverVal Most time it's a map
     * @param purity Purity of Apoth
     * @param retVal The original gem data obj
     * @return Modified gem data
     */
    public static Object modifyLPre(Object receiverVal, Purity purity, Object retVal) {
        ItemStack stack = currentSuspendedItemStack.get();
        if (stack.isEmpty() ||
                !stack.has(Fallen.DataComponents.GEM_DATA_STATE)) return retVal;

        Map<Object, Object[]> objMap = getGemModifierCachedMap(stack);
        Object[] objects = objMap.computeIfAbsent(receiverVal, k -> new Object[Purity.values().length]);
        Object data = objects[purity.ordinal()];
        if (data == null) {
            data = objects[purity.ordinal()] = checkAndOutput(retVal, receiverVal, stack);
        }
        return data;
    }

    private static Object checkAndOutput(Object retVal, Object rec, ItemStack stack) {
        float multiplied;
        if (retVal instanceof StepFunction sf) {
            multiplied = getGemPower(stack, retVal);
            if (rec instanceof Map m) {
                switch (checkReverse(m)) {
                    case 1 -> {
                        return StepFunction.fromBounds(sf.min() / multiplied, sf.steps(), sf.step());
                    }
                    case -1 -> {
                        return sf;
                    }
                }
            }
            return StepFunction.fromBounds(sf.min() * multiplied, sf.steps(), sf.step() * multiplied);
        } else if (retVal instanceof Number) {
            multiplied = getGemPower(stack, retVal);
            return ObjectModifierFactory.modifyNumber((Number) retVal, multiplied);
        } else if (clazzCheck(retVal.getClass())) {
            multiplied = getGemPower(stack, retVal);
            return modifyL(retVal, multiplied);
        }
        return retVal;
    }

    public static Map<Object, Object[]> getGemModifierCachedMap(ItemStack stack) {
        return ItemStackCakyHandler.resolve(stack, Fallen.CakyKeys.GEM_BONUS_MODIFIER_OBJECT, GemBonusModifier::getGemModifierCachedMapA, a -> {
            Integer number = stack.get(Fallen.DataComponents.GEM_DATA_STATE);
            if (number == null) return 0;
            return number;
        });
    }

    private static Map<Object, Object[]> getGemModifierCachedMapA(ItemStack stack) {
        return new IdentityHashMap<>();
    }

    private static int checkReverse(Map<Purity, StepFunction> m) {
        Float last = null;
        Purity lastP = null;
        for (Map.Entry<Purity, StepFunction> e : m.entrySet()) {
            if (last == null) {
                last = e.getValue().min();
                lastP = e.getKey();
            } else {
                boolean check = e.getKey().ordinal() > lastP.ordinal();
                float current = e.getValue().min();
                if (current == last) return -1;
                if (current > last) {
                    if (check) {
                        return 0;
                    } else {
                        return 1;
                    }
                } else {
                    if (!check) {
                        return 0;
                    } else {
                        return 1;
                    }
                }
            }
        }
        return 0;
    }
    /**
     * Returns the gem-power multiplier for {@code stack}.
     *
     * <p>Priority:
     * <ol>
     *   <li><b>Genesis</b> — if present, its {@code gemPower} is returned unconditionally.</li>
     *   <li><b>GemPower augment</b> — classic single-value power.</li>
     *   <li><b>Default</b> — 1.0 (no change).</li>
     * </ol>
     */
    private static float getGemPower(ItemStack stack, Object data) {
        AttrCalc<Float> calculator = new AttrCalc<>(1F, 1F);
        for (AugmentInstance instance : AugmentHelper.getAugments(stack).instances()) {
            InsAttributeModifier modifier = instance.meta().get().onGemPowerModifier(stack, data, instance);
            if (modifier == null) continue;
            calculator.calc(modifier);
        }
//        if (Fallen.Common.GEM_POWER_CAPPED) {
//            return Math.min(currentGemPower * CatalystSocketHelper.getGemPowerMultiplier(stack), Fallen.Common.GEM_POWER_CAP);
//        }

        return calculator.computeFinal().output((aFloat, aFloat2) -> aFloat2) * CatalystSocketHelper.getGemPowerMultiplier(stack, 0);
    }

    public static void recordStateChange(ItemStack stack) {
        Integer integer = stack.getOrDefault(Fallen.DataComponents.GEM_DATA_STATE, 0);
        stack.set(Fallen.DataComponents.GEM_DATA_STATE, integer + 1);
    }
}
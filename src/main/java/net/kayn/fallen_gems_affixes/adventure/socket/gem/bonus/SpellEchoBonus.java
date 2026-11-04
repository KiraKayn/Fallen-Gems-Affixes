package net.kayn.fallen_gems_affixes.adventure.socket.gem.bonus;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.shadowsoffire.apotheosis.socket.gem.GemClass;
import dev.shadowsoffire.apotheosis.socket.gem.GemView;
import dev.shadowsoffire.apotheosis.socket.gem.Purity;
import dev.shadowsoffire.apotheosis.socket.gem.bonus.GemBonus;
import dev.shadowsoffire.placebo.util.StepFunction;
import io.redspace.ironsspellbooks.api.registry.SchoolRegistry;
import io.redspace.ironsspellbooks.api.spells.SchoolType;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.common.util.AttributeTooltipContext;

import java.util.Locale;
import java.util.Map;

public class SpellEchoBonus extends GemBonus {

    public static final Codec<SpellEchoBonus> CODEC = RecordCodecBuilder.create(inst -> inst.group(gemClass(), ResourceLocation.CODEC.fieldOf("school").forGetter(b -> b.schoolId), Purity.mapCodec(Codec.INT).fieldOf("delay_ticks").forGetter(b -> b.delayTicks)).apply(inst, SpellEchoBonus::new));

    private final ResourceLocation schoolId;
    private final Map<Purity, Integer> delayTicks;

    public SpellEchoBonus(GemClass gemClass, ResourceLocation schoolId, Map<Purity, Integer> delayTicks) {
        super(gemClass);
        this.schoolId = schoolId;
        this.delayTicks = delayTicks;
    }

    public ResourceLocation getSchoolId() {
        return schoolId;
    }

    public SchoolType getSchool() {
        return SchoolRegistry.REGISTRY.get(schoolId);
    }

    public int getDelayTicks(Purity purity) {
        return delayTicks.get(purity);
    }

    @Override
    public Component getSocketBonusTooltip(GemView inst, AttributeTooltipContext ctx) {
        SchoolType school = getSchool();
        int ticks = getDelayTicks(inst.purity());
        float seconds = ticks / 20f;

        String timeStr = seconds == (int) seconds ? String.valueOf((int) seconds) + "s" : String.format(Locale.ROOT, "%.1fs", seconds);
        Component schoolName = school != null ? school.getDisplayName().copy().withStyle(school.getDisplayName().getStyle()) : Component.literal(schoolId.getPath()).withStyle(ChatFormatting.YELLOW);
        Component timeComp = Component.literal(" " + timeStr).withStyle(ChatFormatting.YELLOW);
        return Component.translatable("bonus.fallen_gems_affixes.spell_echo.desc", schoolName, timeComp).withStyle(ChatFormatting.YELLOW);
    }

    @Override
    public boolean supports(Purity rarity) {
        return delayTicks.containsKey(rarity);
    }

    @Override
    public Codec<? extends GemBonus> getCodec() {
        return CODEC;
    }
}
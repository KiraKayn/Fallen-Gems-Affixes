package net.kayn.fallen_gems_affixes.client.tooltip;

import com.mojang.blaze3d.systems.RenderSystem;
import net.kayn.fallen_gems_affixes.attachment.augment.AugmentInstance;
import net.kayn.fallen_gems_affixes.attachment.augment.AugmentMeta;
import net.kayn.fallen_gems_affixes.attachment.augment.LiveAugments;
import net.kayn.fallen_gems_affixes.types.augment.IAugment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.network.chat.Component;
import net.rtxyd.fallen.lib.runtime.forgemod.network.BoundHolder;
import org.jetbrains.annotations.NotNull;
import org.joml.Matrix4f;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public class AugmentClientTooltipComponent implements ClientTooltipComponent {
    private final AugmentTooltipComponent tooltip;
    private final List<Component> actualComponents;
    private final List<AugmentTooltipContext> ctxes;

    private final int spacing = Minecraft.getInstance().font.lineHeight + 2;

    public AugmentClientTooltipComponent(AugmentTooltipComponent tooltip) {
        this.tooltip = tooltip;
        this.actualComponents = new ArrayList<>();
        this.ctxes = new ArrayList<>();
        LiveAugments augments = tooltip.augments();
        for (Map.Entry<BoundHolder<AugmentMeta>, AugmentInstance> en : augments) {
            BoundHolder<AugmentMeta> meta = en.getKey();
            if (meta.isValid()) {
                AugmentTooltipContext ctx = new AugmentTooltipContext(en.getValue(), tooltip.stack());
                ctxes.add(ctx);
                actualComponents.add(meta.get().aug().organizeTooltipText(ctx));
            } else {
                actualComponents.add(IAugment.TEXT);
            }
        }
    }

    @Override
    public int getHeight() {
        return spacing;
    }

    @Override
    public int getWidth(Font font) {
        int width = 0;
        for (Component actualComponent : actualComponents) {
            width = Math.max(width, font.width(Objects.requireNonNullElse(actualComponent, IAugment.TEXT)) + 12);
        }
        return width;
    }

    @Override
    public void renderImage(@NotNull Font font, int x, int y, GuiGraphics gui) {
        RenderSystem.enableBlend();
        for (int i = 0; i < this.ctxes.size(); i++) {
            AugmentTooltipContext ctx = ctxes.get(i);
            ctx.instance().meta().get().aug().renderImage(font, x, y, gui, ctx);
            y += spacing;
        }
    }

    @Override
    public void renderText(Font font, int x, int y, Matrix4f matrix, MultiBufferSource.BufferSource bufferSource) {
        for (int i = 0; i < this.actualComponents.size(); i++) {
            font.drawInBatch(actualComponents.get(i), x + 12, y + 1, 0xAABBCC, true, matrix, bufferSource, Font.DisplayMode.NORMAL, 0, 15728880);
            y += spacing;
        }
    }
}
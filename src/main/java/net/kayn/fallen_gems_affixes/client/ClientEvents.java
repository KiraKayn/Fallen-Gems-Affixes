package net.kayn.fallen_gems_affixes.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.*;
import com.mojang.datafixers.util.Either;
import net.kayn.fallen_gems_affixes.Fallen;
import net.kayn.fallen_gems_affixes.adventure.set.bonus.BonusResource;
import net.kayn.fallen_gems_affixes.adventure.set.bonus.ResourceInstance;
import net.kayn.fallen_gems_affixes.adventure.set.bonus.SetBonusHelper;
import net.kayn.fallen_gems_affixes.adventure.set.bonus.def.SetBonus;
import net.kayn.fallen_gems_affixes.adventure.set.set_affix.SetAffixHelper;
import net.kayn.fallen_gems_affixes.adventure.set.set_affix.SetAffixInstance;
import net.kayn.fallen_gems_affixes.attachment.augment.AugmentSlotHelper;
import net.kayn.fallen_gems_affixes.attachment.augment.LiveAugments;
import net.kayn.fallen_gems_affixes.client.render.ProspectorRenderHelper;
import net.kayn.fallen_gems_affixes.client.tooltip.AugmentTooltipComponent;
import net.kayn.fallen_gems_affixes.client.tooltip.SetAffixTooltipHelper;
import net.kayn.fallen_gems_affixes.event.handlers.AdditionalSocketsHandler;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.contents.PlainTextContents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.AddAttributeTooltipsEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.client.event.RenderTooltipEvent;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import net.rtxyd.fallen.lib.runtime.forgemod.network.BoundHolder;
import net.rtxyd.fallen.lib.util.LongBitty;
import org.joml.Matrix4f;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@EventBusSubscriber(Dist.CLIENT)
public class ClientEvents {
    @SubscribeEvent(priority = EventPriority.LOW)
    public static void addAugmentMarker(AddAttributeTooltipsEvent e) {
        ItemStack stack = e.getStack();
        int augmentSlots = AugmentSlotHelper.getAugmentSlots(stack);
        if (augmentSlots > 0) e.addTooltipLines(Component.literal("FALLEN_AUGMENT_MARKER"));
    }

    @SubscribeEvent(priority = EventPriority.LOW)
    @SuppressWarnings("ConstantConditions")
    public static void gatherAugmentTooltip(RenderTooltipEvent.GatherComponents event) {
        ItemStack stack = event.getItemStack();
        if (stack.isEmpty()) return;

        int augmentSlots = AugmentSlotHelper.getAugmentSlots(stack);
        if (augmentSlots <= 0) return;
        // apoth tooltip handle
        List<Either<FormattedText, TooltipComponent>> list = event.getTooltipElements();
        int remove = -1;
        for (int i = 0; i < list.size(); i++) {
            Optional<FormattedText> o = list.get(i).left();
            if (o.isPresent() && o.get() instanceof Component comp && comp.getContents() instanceof PlainTextContents.LiteralContents(String text)) {
                if ("FALLEN_AUGMENT_MARKER".equals(text)) {
                    remove = i;
                    list.remove(i);
                    break;
                }
            }
        }
        if (remove == -1) return;

        LiveAugments augments = stack.getOrDefault(Fallen.DataComponents.AUGMENTS, LiveAugments.EMPTY);
        if (augments.isEmpty()) return;

        int filled = augments.size();
        int empty = Math.max(0, augmentSlots - filled);

        event.getTooltipElements().add(remove, Either.right(new AugmentTooltipComponent(augments, stack, empty)));
    }

    @SubscribeEvent
    public static void tickPermanentEffects(LevelTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (!mc.isPaused()) {
            LocalPlayer player = mc.player;
            if (player != null) {
                var cap = player.getCapability(Fallen.Capabilities.PE_CAP);
                if (cap != null) {
                    cap.getContainer().forEachEffect((e, l) -> {
                        if (!player.hasEffect(e)) {
                            cap.addEffectSilent(e, l.getLast());
                        }
                    });
                }
            }
        }
    }

    @SubscribeEvent
    public static void onEntityTick(EntityTickEvent.Post event) {
        if (!(event.getEntity().level() instanceof ClientLevel)) return;
        if (!(event.getEntity() instanceof LivingEntity entity)) return;
        if (entity.tickCount % 5 == 0) {
            Map<BoundHolder<BonusResource>, ResourceInstance> resources = SetBonusHelper.getResources(entity);
            resources.values().forEach(ResourceInstance::renderClientVisual);
        }
    }

    @SubscribeEvent(priority = EventPriority.LOW)
    public static void affixCombinedTooltip(ItemTooltipEvent event) {
        ItemStack stack = event.getItemStack();
        if (!stack.isEmpty() && AdditionalSocketsHandler.isAffixCombined(event.getItemStack())) {
            event.getToolTip().add(Component.translatable("item.fallen_gems_affixes.confluence.affix_combined"));
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void setAffixTooltip(ItemTooltipEvent event) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null) return;

        ItemStack stack = event.getItemStack();
        if (!SetAffixHelper.hasSetAffix(stack)) return;

        List<SetAffixInstance> inst1 = SetAffixHelper.getSetAffix(stack);
        if (inst1.isEmpty()) return;
        SetAffixInstance inst = inst1.getFirst();
        List<Component> tooltip = event.getToolTip();

        MutableComponent setAffixLine = Component.translatable("text.apotheosis.dot_prefix", inst.getDescription())
                .withStyle(ChatFormatting.YELLOW);

        tooltip.removeIf(line -> line.getString().equals(setAffixLine.getString()));
        int insertPos = Math.min(1, tooltip.size());
        tooltip.add(insertPos, setAffixLine);

        BoundHolder<SetBonus> setBonus = inst.afx().getBonus();
        String setKey = setBonus.getId().toString().replace(":", ".");
        if (!setBonus.isValid()) return;

        final int maxPieces = setBonus.get().getBase().byThreshold().getLast().count();
        LongBitty bitty = Fallen.FGARegistries.SET_BONUS_REGISTRY.getBittyBySetBonus(setBonus);
        if (bitty.isEmpty()) return;
        final int finalPieceCount = SetBonusHelper.peekEntitySetHash(player).intersection(bitty).bitCount();

        tooltip.add(Component.empty());

        MutableComponent setHeader = Component.translatable("set." + setKey)
                .withStyle(ChatFormatting.DARK_RED, ChatFormatting.BOLD)
                .append(Component.literal(" (" + finalPieceCount + "/" + maxPieces + ")")
                        .withStyle(ChatFormatting.GRAY));
        tooltip.add(setHeader);

        for (SetBonus.PieceAndTier threshold : setBonus.get().getBase().byThreshold()) {
            boolean unlocked = finalPieceCount >= threshold.count();
            Component bonusDesc = SetAffixTooltipHelper.resolveSetBonusDescription(threshold.piece(), threshold.count(), setKey);

            Component formattedDesc = unlocked
                    ? Component.empty().append(bonusDesc).withStyle(ChatFormatting.GRAY)
                    : SetAffixTooltipHelper.forceStyle(bonusDesc, ChatFormatting.DARK_GRAY);

            MutableComponent icon = Component.literal(unlocked ? " ✔ " : " ✘ ")
                    .withStyle(unlocked ? ChatFormatting.GREEN : ChatFormatting.DARK_GRAY);
            MutableComponent tierNum = Component.literal("(" + threshold.count() + ") ")
                    .withStyle(ChatFormatting.DARK_GRAY);
            MutableComponent tierLine = icon.append(tierNum).append(formattedDesc);
            tooltip.add(tierLine);
        }
    }

    @SubscribeEvent
    public static void onLevelTick(LevelTickEvent.Post event) {
        ProspectorRenderHelper.HELPER.tick();
    }

    @SubscribeEvent
    public static void renderProspector(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_TRANSLUCENT_BLOCKS) return;
        if (ProspectorRenderHelper.HELPER.isNoOre()) return;

        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;
        if (mc.player.isCrouching()) return;

        Vec3 cam = event.getCamera().getPosition();
        PoseStack pose = event.getPoseStack();

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableDepthTest();
        RenderSystem.setShader(GameRenderer::getPositionColorShader);
        RenderSystem.lineWidth(2.0f);

        Tesselator tesselator = Tesselator.getInstance();
        BufferBuilder buf = tesselator.begin(VertexFormat.Mode.DEBUG_LINES, DefaultVertexFormat.POSITION_COLOR);

        float r = 1.0f, g = 0.85f, b = 0.0f, a = 0.6f;

        Matrix4f mat = pose.last().pose();

        ProspectorRenderHelper.HELPER.render(buf, mat, cam, r, g, b, a);

        MeshData mesh = buf.build();
        if (mesh != null) {
            BufferUploader.drawWithShader(mesh);
        }

        RenderSystem.enableDepthTest();
        RenderSystem.disableBlend();
    }

}

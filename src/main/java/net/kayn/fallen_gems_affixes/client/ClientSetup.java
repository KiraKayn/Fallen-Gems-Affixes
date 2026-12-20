package net.kayn.fallen_gems_affixes.client;

import net.kayn.fallen_gems_affixes.Fallen;
import net.kayn.fallen_gems_affixes.FallenGemsAffixes;
import net.kayn.fallen_gems_affixes.adventure.reforging.FabledReforgingScreen;
import net.kayn.fallen_gems_affixes.attachment.augment.AugmentModel;
import net.kayn.fallen_gems_affixes.client.render.FabledReforgingTableTileRenderer;
import net.kayn.fallen_gems_affixes.client.render.ShadowCloneRenderer;
import net.kayn.fallen_gems_affixes.client.tooltip.AugmentClientTooltipComponent;
import net.kayn.fallen_gems_affixes.client.tooltip.AugmentTooltipComponent;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.ModelEvent;
import net.neoforged.neoforge.client.event.RegisterClientTooltipComponentFactoriesEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;

import java.util.Set;

import static net.kayn.fallen_gems_affixes.client.render.ShadowCloneRenderer.SHADOW_CLONE_LAYER;

@EventBusSubscriber(Dist.CLIENT)
public class ClientSetup {

    @SubscribeEvent
    public static void onClientSetup(RegisterMenuScreensEvent event) {
        event.register(Fallen.FabledReforging.MENU_TYPE.get(), FabledReforgingScreen::new);
    }

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(Fallen.FabledReforging.TILE_TYPE.get(), ctx -> new FabledReforgingTableTileRenderer());
        event.registerEntityRenderer(Fallen.TricksterEntities.SHADOW_CLONE.get(), ShadowCloneRenderer::new);
        event.registerEntityRenderer(Fallen.DeadeyeEntities.SPIRIT_ECHO.get(), ThrownItemRenderer::new);
    }

    @SubscribeEvent
    public static void registerLayers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(SHADOW_CLONE_LAYER, () -> LayerDefinition.create(HumanoidModel.createMesh(CubeDeformation.NONE, 0.0F), 64, 64));
    }

    @SubscribeEvent
    public static void registerTooltipFactories(RegisterClientTooltipComponentFactoriesEvent event) {
        event.register(AugmentTooltipComponent.class, AugmentClientTooltipComponent::new);
    }

    @SubscribeEvent
    public static void addAugmentModels(ModelEvent.RegisterAdditional e) {
        Set<ResourceLocation> locs = Minecraft.getInstance().getResourceManager()
                .listResources("models", loc ->
                        FallenGemsAffixes.MOD_ID.equals(loc.getNamespace())
                                && loc.getPath().contains("/augments/")
                                && loc.getPath().endsWith(".json"))
                .keySet();
        for (ResourceLocation s : locs) {
            String path = s.getPath().substring("models/".length(), s.getPath().length() - ".json".length());
            FallenGemsAffixes.LOGGER.debug("Register augment model: {}", path);
            e.register(ModelResourceLocation.standalone(FallenGemsAffixes.id(path)));
        }
    }

    @SubscribeEvent
    public static void replaceAugmentModels(ModelEvent.ModifyBakingResult event) {
        ModelResourceLocation key = ModelResourceLocation.inventory(FallenGemsAffixes.id("augment"));
        BakedModel oldModel = event.getModels().get(key);
        if (oldModel != null) {
            event.getModels().put(key, new AugmentModel(oldModel));
        }
        FallenGemsAffixes.LOGGER.debug("Wrapped augment model with AugmentModel");
    }
}
package net.kayn.fallen_gems_affixes;

import dev.shadowsoffire.placebo.util.PlaceboUtil;
import net.kayn.fallen_gems_affixes.adventure.affix.AdaptiveSpellPowerAffix;
import net.kayn.fallen_gems_affixes.attachment.permanent_effect_v2.PermanentEffectCapability;
import net.kayn.fallen_gems_affixes.command.Command;
import net.kayn.fallen_gems_affixes.command.PermanentEffectCommands;
import net.kayn.fallen_gems_affixes.color.FabledColor;
import net.kayn.fallen_gems_affixes.compat.celestisynth.CelestisynthCommonEvents;
import net.kayn.fallen_gems_affixes.compat.celestisynth.CelestisynthISSCompatEvents;
import net.kayn.fallen_gems_affixes.compat.curios.CuriosSoulboundCompat;
import net.kayn.fallen_gems_affixes.compat.iss.SpellEvents;
import net.kayn.fallen_gems_affixes.config.ModConfig;
import net.kayn.fallen_gems_affixes.event.GemBonusModifier;
import net.kayn.fallen_gems_affixes.event.InitNewCodecs;
import net.kayn.fallen_gems_affixes.event.ModEvents;
import net.kayn.fallen_gems_affixes.loot.CelestialLootCategory;
import net.kayn.fallen_gems_affixes.network.ClientboundSyncResourcePacket;
import net.kayn.fallen_gems_affixes.network.ClientlikeClearPermanentEffectPacket;
import net.kayn.fallen_gems_affixes.network.ClientlikeUpdatePermanentEffectPacket;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.fml.event.lifecycle.FMLLoadCompleteEvent;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.jetbrains.annotations.NotNull;

@Mod(FallenGemsAffixes.MOD_ID)
public class FallenGemsAffixes {
    public static final String MOD_ID = "fallen_gems_affixes";
    public static final Logger LOGGER = LogManager.getLogger();
    public static boolean curiosLoaded = false;
    public static boolean celestisynthLoaded = false;
    public static boolean issLoaded = false;

    public FallenGemsAffixes(IEventBus modEventBus, ModContainer modContainer) {
        LOGGER.info("Loading Fallen Gems & Affixes");

        modContainer.registerConfig(net.neoforged.fml.config.ModConfig.Type.COMMON, ModConfig.SPEC);

        modEventBus.addListener(this::commonSetup);
        modEventBus.addListener(this::registerCapabilities);
        NeoForge.EVENT_BUS.addListener(this::registerCommands);
        NeoForge.EVENT_BUS.register(new ModEvents());
//        NeoForge.EVENT_BUS.addListener(this::registerReloadListener);
        modEventBus.addListener(this::registerPackets);
        modEventBus.addListener(this::postRegister);
        modEventBus.addListener(InitNewCodecs::init);

        Fallen.StaffLootCategory.bootstrap();
        Fallen.bootstrap(modEventBus);
        GemBonusModifier.bootstrap();

        curiosLoaded = ModList.get().isLoaded("curios");
        issLoaded = ModList.get().isLoaded("irons_spellbooks");
        if (ModList.get().isLoaded("irons_spellbooks")) {
            if (!ModList.get().isLoaded("irons_apothic")) {
                modEventBus.addListener(AdaptiveSpellPowerAffix::loadingIronsItemsFromConfig);
            }
            NeoForge.EVENT_BUS.register(new SpellEvents());
        }
        celestisynthLoaded = ModList.get().isLoaded("celestisynth");
        if (celestisynthLoaded) {
            CelestialLootCategory.bootstrap();
            NeoForge.EVENT_BUS.register(new CelestisynthCommonEvents());
            if (issLoaded) {
                NeoForge.EVENT_BUS.register(new CelestisynthISSCompatEvents());
            }
        }
    }

    public static ResourceLocation id(@NotNull String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }

    private void commonSetup(final FMLCommonSetupEvent event) {
        Fallen.Common.bootstrap(event);
        event.enqueueWork(() -> {
            PlaceboUtil.registerCustomColor(FabledColor.FABLED);
            if (curiosLoaded) {
                CuriosSoulboundCompat.init();
            }
        });
    }

    private void registerPackets(RegisterPayloadHandlersEvent event) {
        event.registrar(ClientlikeUpdatePermanentEffectPacket.version)
                .playToClient(ClientlikeUpdatePermanentEffectPacket.TYPE, ClientlikeUpdatePermanentEffectPacket.STREAM_CODEC, ClientlikeUpdatePermanentEffectPacket::handleClient);

        event.registrar(ClientlikeClearPermanentEffectPacket.version)
                .playToClient(ClientlikeClearPermanentEffectPacket.TYPE, ClientlikeClearPermanentEffectPacket.STREAM_CODEC, ClientlikeClearPermanentEffectPacket::handleClient);

        event.registrar(ClientboundSyncResourcePacket.version)
                .playToClient(ClientboundSyncResourcePacket.TYPE, ClientboundSyncResourcePacket.STREAM_CODEC, ClientboundSyncResourcePacket::handleClient);
    }

    private void registerCommands(RegisterCommandsEvent event) {
        Command.register(event.getDispatcher(), event.getBuildContext());
        PermanentEffectCommands.register(event.getDispatcher(), event.getBuildContext());
    }

    private void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerEntity(Fallen.Capabilities.PE_CAP, EntityType.PLAYER, (p, v) -> new PermanentEffectCapability(p));
        for (EntityType<?> entityType : BuiltInRegistries.ENTITY_TYPE) {
            event.registerEntity(Fallen.Capabilities.PE_CAP, entityType, (entity, ctx) -> {
                if (entity instanceof LivingEntity entity1) {
                    return new PermanentEffectCapability(entity1);
                }
                return null;
            });
        }
    }

    private void postRegister(FMLLoadCompleteEvent event) {
    }
}
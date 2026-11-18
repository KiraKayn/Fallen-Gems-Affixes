package net.kayn.fallen_gems_affixes;

import dev.shadowsoffire.apothic_attributes.api.ALObjects;
import dev.shadowsoffire.apothic_attributes.compat.CurioEquipmentSlot;
import net.kayn.fallen_gems_affixes.adventure.affix.AdaptiveSpellPowerAffix;
import net.kayn.fallen_gems_affixes.adventure.boss.UniversalBossLoader;
import net.kayn.fallen_gems_affixes.attachment.permanent_effect_v2.PermanentEffectCapability;
import net.kayn.fallen_gems_affixes.attachment.permanent_effect_v2.PermanentEffectCommands;
import net.kayn.fallen_gems_affixes.attributes.AAAttributes;
import net.kayn.fallen_gems_affixes.attributes.MaxHealthDamageHandler;
import net.kayn.fallen_gems_affixes.compat.celestisynth.*;
import net.kayn.fallen_gems_affixes.config.ModConfig;
import net.kayn.fallen_gems_affixes.event.InitNewCodecs;
import net.kayn.fallen_gems_affixes.event.SpellEventHandler;
import net.kayn.fallen_gems_affixes.init.loot.ModLootModifier;
import net.kayn.fallen_gems_affixes.loot.CelestialLootCategory;
import net.kayn.fallen_gems_affixes.loot.StaffLootCategory;
import net.kayn.fallen_gems_affixes.network.ClientlikeClearPermanentEffectPacket;
import net.kayn.fallen_gems_affixes.network.ClientlikeUpdatePermanentEffectPacket;
import net.kayn.fallen_gems_affixes.util.EquipmentSlotWrapper;
import net.kayn.fallen_gems_affixes.util.EquipmentSlotWrappers;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.fml.event.lifecycle.FMLLoadCompleteEvent;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.AddReloadListenerEvent;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.jetbrains.annotations.NotNull;

import java.util.function.Function;
import java.util.stream.Collectors;

@Mod(FallenGemsAffixes.MOD_ID)
public class FallenGemsAffixes {
    public static final String MOD_ID = "fallen_gems_affixes";
    public static final Logger LOGGER = LogManager.getLogger();
    public static boolean curiosLoaded = false;

    public FallenGemsAffixes(IEventBus modEventBus, ModContainer modContainer) {
        LOGGER.info("Loading Fallen Gems & Affixes");

        modContainer.registerConfig(net.neoforged.fml.config.ModConfig.Type.COMMON, ModConfig.SPEC);

        modEventBus.addListener(this::commonSetup);
        modEventBus.addListener(this::registerCapabilities);
        NeoForge.EVENT_BUS.addListener(this::registerCommands);
        NeoForge.EVENT_BUS.addListener(this::registerReloadListener);
        modEventBus.addListener(this::registerPackets);
        modEventBus.addListener(this::postRegister);
        modEventBus.addListener(InitNewCodecs::init);

        ModLootModifier.LOOT_MODIFIERS.register(modEventBus);
        AAAttributes.ATTRIBUTES.register(modEventBus);

        StaffLootCategory.bootstrap(modEventBus);
        Fallen.bootstrap(modEventBus);

//        AALootCategories.init();
        new MaxHealthDamageHandler();

        curiosLoaded = ModList.get().isLoaded("curios");
        if (ModList.get().isLoaded("irons_spellbooks")) {
            if (!ModList.get().isLoaded("irons_apothic")) {
                modEventBus.addListener(AdaptiveSpellPowerAffix::loadingIronsItemsFromConfig);
            }
            NeoForge.EVENT_BUS.addListener(SpellEventHandler::onSpellHeal);
            NeoForge.EVENT_BUS.addListener(SpellEventHandler::onSpellDamage);
        }
        if (ModList.get().isLoaded("celestisynth")) {
            CelestialLootCategory.CELESTIAL_MELEE.toString();
            CelestialLootCategory.CELESTIAL_RANGED.toString();
            NeoForge.EVENT_BUS.register(SolarisSpellPowerPatch.class);
            NeoForge.EVENT_BUS.register(CrescentiaSpellPowerPatch.class);
            NeoForge.EVENT_BUS.register(BreezebreakerSpellPowerPatch.class);
            NeoForge.EVENT_BUS.register(KeresSpellPowerPatch.class);
            NeoForge.EVENT_BUS.register(AquafloraSpellPowerPatch.class);
            NeoForge.EVENT_BUS.register(PoltergeistSpellPowerPatch.class);
            NeoForge.EVENT_BUS.register(RainfallSpellPowerPatch.class);
            NeoForge.EVENT_BUS.register(FrostboundSpellPowerPatch.class);
            NeoForge.EVENT_BUS.register(CelestisynthAttributeHandler.class);
        }
    }

    private void commonSetup(final FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
        });
    }

    private void registerPackets(RegisterPayloadHandlersEvent event) {
        event.registrar(ClientlikeUpdatePermanentEffectPacket.version)
                .playToClient(ClientlikeUpdatePermanentEffectPacket.TYPE, ClientlikeUpdatePermanentEffectPacket.STREAM_CODEC, ClientlikeUpdatePermanentEffectPacket::handleClient);

        event.registrar(ClientlikeClearPermanentEffectPacket.version)
                .playToClient(ClientlikeClearPermanentEffectPacket.TYPE, ClientlikeClearPermanentEffectPacket.STREAM_CODEC, ClientlikeClearPermanentEffectPacket::handleClient);
    }

    private void registerReloadListener(AddReloadListenerEvent event) {
        event.addListener(UniversalBossLoader.INSTANCE);
    }

    private void registerCommands(RegisterCommandsEvent event) {
        PermanentEffectCommands.register(event.getDispatcher(), event.getBuildContext());
    }

    private void registerCapabilities(RegisterCapabilitiesEvent event) {
        for (EntityType<?> entityType : BuiltInRegistries.ENTITY_TYPE) {
            event.registerEntity(Fallen.Capabilities.PE_CAP, entityType, (entity, ctx) -> {
                if (entity instanceof Player player) {
                    return new PermanentEffectCapability(player);
                }
                return null;
            });
        }
    }

    private void postRegister(FMLLoadCompleteEvent event) {
        if (ModList.get().isLoaded("curios")) {
            EquipmentSlotWrappers.curioWrappers.putAll(
                    ALObjects.BuiltInRegs.ENTITY_EQUIPMENT_SLOT.holders()
                            .filter(a -> a.getDelegate().isBound() && a.getDelegate().value() instanceof CurioEquipmentSlot)
                            .map(a -> new EquipmentSlotWrapper(null, ((CurioEquipmentSlot) a.getDelegate().value()).curioType()).updateDatabases(a.getDelegate()))
                            .collect(Collectors.toMap(EquipmentSlotWrapper::toString, Function.identity()))
            );
        }
    }


    public static ResourceLocation id(@NotNull String path) {
        return ResourceLocation.fromNamespaceAndPath(FallenGemsAffixes.MOD_ID, path);
    }
}
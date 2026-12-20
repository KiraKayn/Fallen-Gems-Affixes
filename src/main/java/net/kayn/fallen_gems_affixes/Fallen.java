package net.kayn.fallen_gems_affixes;

import com.google.common.collect.ImmutableSet;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import dev.shadowsoffire.apotheosis.affix.Affix;
import dev.shadowsoffire.apotheosis.affix.AffixInstance;
import dev.shadowsoffire.apotheosis.affix.salvaging.SalvageItem;
import dev.shadowsoffire.apotheosis.loot.LootCategory;
import dev.shadowsoffire.apotheosis.loot.RarityRegistry;
import dev.shadowsoffire.apothic_attributes.api.ALObjects;
import dev.shadowsoffire.placebo.block_entity.TickingBlockEntityType;
import dev.shadowsoffire.placebo.menu.MenuUtil;
import dev.shadowsoffire.placebo.registry.DeferredHelper;
import dev.shadowsoffire.placebo.reload.DynamicHolder;
import io.redspace.ironsspellbooks.item.CastingItem;
import io.redspace.ironsspellbooks.item.SpellBook;
import net.kayn.fallen_gems_affixes.adventure.affix.special.AdaptiveAffix;
import net.kayn.fallen_gems_affixes.adventure.affix.special.AfflictedAffix;
import net.kayn.fallen_gems_affixes.adventure.affix.special.BerserkerAffix;
import net.kayn.fallen_gems_affixes.adventure.boss.UniversalBossConfigRegistry;
import net.kayn.fallen_gems_affixes.adventure.entity.EntityAffixes;
import net.kayn.fallen_gems_affixes.adventure.entity.affix.EntityAffixRegistry;
import net.kayn.fallen_gems_affixes.adventure.reforging.FabledReforgingMenu;
import net.kayn.fallen_gems_affixes.adventure.reforging.FabledReforgingRecipe;
import net.kayn.fallen_gems_affixes.adventure.reforging.FabledReforgingTableBlock;
import net.kayn.fallen_gems_affixes.adventure.reforging.FabledReforgingTableTile;
import net.kayn.fallen_gems_affixes.adventure.scroll.ItemScrollAffixes;
import net.kayn.fallen_gems_affixes.adventure.scroll.ScrollAffixComp;
import net.kayn.fallen_gems_affixes.adventure.set.bonus.BonusPieceRegistry;
import net.kayn.fallen_gems_affixes.adventure.set.bonus.BonusResourceRegistry;
import net.kayn.fallen_gems_affixes.adventure.set.bonus.SetBonusRegistry;
import net.kayn.fallen_gems_affixes.adventure.set.bonus.extra_data.DeadeyeData;
import net.kayn.fallen_gems_affixes.adventure.set.set_affix.ItemSetAffixEntry;
import net.kayn.fallen_gems_affixes.adventure.set.set_affix.SetAffixRegistry;
import net.kayn.fallen_gems_affixes.adventure.socket.gem.bonus.BloodNovaBonus;
import net.kayn.fallen_gems_affixes.adventure.socket.gem.bonus.EchoingStrikeBonus;
import net.kayn.fallen_gems_affixes.adventure.socket.gem.bonus.HolyMarkBonus;
import net.kayn.fallen_gems_affixes.adventure.socket.gem.bonus.VoidHunterBonus;
import net.kayn.fallen_gems_affixes.adventure.socket.type.ItemCatalystSockets;
import net.kayn.fallen_gems_affixes.adventure.socket.type.ItemSocketTiers;
import net.kayn.fallen_gems_affixes.adventure.socket.type.SocketTierManager;
import net.kayn.fallen_gems_affixes.attachment.augment.AugmentRecipe;
import net.kayn.fallen_gems_affixes.attachment.augment.AugmentRegistry;
import net.kayn.fallen_gems_affixes.attachment.augment.LiveAugments;
import net.kayn.fallen_gems_affixes.attachment.permanent_effect_v2.PermanentEffectCapability;
import net.kayn.fallen_gems_affixes.attachment.permanent_effect_v2.PermanentEffectContainer;
import net.kayn.fallen_gems_affixes.attributes.PercentBasedAttribute;
import net.kayn.fallen_gems_affixes.augment.*;
import net.kayn.fallen_gems_affixes.compat.iss.SpellCastData;
import net.kayn.fallen_gems_affixes.entity.ShadowCloneEntity;
import net.kayn.fallen_gems_affixes.entity.SpiritEchoEntity;
import net.kayn.fallen_gems_affixes.init.loot.GemLootModifier;
import net.kayn.fallen_gems_affixes.init.loot.SocketGemModifier;
import net.kayn.fallen_gems_affixes.item.*;
import net.kayn.fallen_gems_affixes.recipe.*;
import net.kayn.fallen_gems_affixes.types.augment.IAugment;
import net.kayn.fallen_gems_affixes.util.ArrowFireCache;
import net.kayn.fallen_gems_affixes.util.LootCategoryUtil;
import net.kayn.fallen_gems_affixes.util.MiscUtil;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.TagKey;
import net.minecraft.world.Container;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.RangedAttribute;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.*;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModList;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.capabilities.EntityCapability;
import net.neoforged.neoforge.common.crafting.IngredientType;
import net.neoforged.neoforge.common.loot.IGlobalLootModifier;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.event.entity.EntityAttributeModificationEvent;
import net.neoforged.neoforge.registries.*;
import net.rtxyd.fallen.lib.runtime.forgemod.network.Connection;
import net.rtxyd.fallen.lib.runtime.forgemod.network.RegistryPayloadHelper;
import net.rtxyd.fallen.lib.runtime.forgemod.util.CallKey;
import net.rtxyd.fallen.lib.runtime.forgemod.util.GameLifecycleHelper;
import net.rtxyd.fallen.lib.util.CakyKey;
import net.rtxyd.fallen.lib.util.LongBitty;

import java.util.Map;
import java.util.Set;

import static net.kayn.fallen_gems_affixes.Fallen.DeferredRegisters.*;
import static net.kayn.fallen_gems_affixes.Fallen.FGARegistries.AUGMENT_REGISTRY;

public class Fallen {

    public static void bootstrap(IEventBus bus) {
        // Augments must before registries
        Augments.bootstrap();
        // Registries must register first
        FGARegistries.bootstrap();
        DeferredRegisters.register(bus);
        ModCreativeTabs.register(bus);
        TricksterEntities.register(bus);
        DeadeyeEntities.register(bus);
        AAAttributes.register(bus);

        ModItems.boostrap();
        FabledReforging.bootstrap();
        DataComponents.bootstrap();
        AttachmentTypes.bootstrap();
        Capabilities.bootstrap();
        RecipeSerializers.bootstrap();
        LootModifiers.bootstrap();

        Misc.bootstrap();
        ContextKeys.bootstrap();
        IngredientTypes.bootstrap();
    }

    public static class DeferredRegisters {

        public static final DeferredHelper R = DeferredHelper.create(FallenGemsAffixes.MOD_ID);

        public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, FallenGemsAffixes.MOD_ID);
        public static final DeferredRegister<EntityType<?>> ENTITY_TYPES = DeferredRegister.create(BuiltInRegistries.ENTITY_TYPE, FallenGemsAffixes.MOD_ID);
        public static final DeferredRegister<AttachmentType<?>> ATTACHMENT_TYPES = DeferredRegister.create(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, FallenGemsAffixes.MOD_ID);
        public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(FallenGemsAffixes.MOD_ID);
        public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(FallenGemsAffixes.MOD_ID);
        public static final DeferredRegister<MapCodec<? extends IGlobalLootModifier>> LOOT_MODIFIERS_SERIALIZER = DeferredRegister.create(NeoForgeRegistries.Keys.GLOBAL_LOOT_MODIFIER_SERIALIZERS, FallenGemsAffixes.MOD_ID);
        public static final DeferredRegister<IngredientType<?>> INGREDIENT_TYPES = DeferredRegister.create(NeoForgeRegistries.Keys.INGREDIENT_TYPES, FallenGemsAffixes.MOD_ID);
        public static final DeferredRegister.DataComponents DATA_COMPONENTS = DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, FallenGemsAffixes.MOD_ID);
        public static final DeferredRegister<BlockEntityType<?>> TILES = DeferredRegister.create(BuiltInRegistries.BLOCK_ENTITY_TYPE, FallenGemsAffixes.MOD_ID);
        public static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(BuiltInRegistries.MENU, FallenGemsAffixes.MOD_ID);
        public static final DeferredRegister<SoundEvent> SOUNDS = DeferredRegister.create(BuiltInRegistries.SOUND_EVENT, FallenGemsAffixes.MOD_ID);
        public static final DeferredRegister<RecipeType<?>> RECIPE_TYPES = DeferredRegister.create(BuiltInRegistries.RECIPE_TYPE, FallenGemsAffixes.MOD_ID);
        public static final DeferredRegister<RecipeSerializer<?>> RECIPE_SERIALIZERS = DeferredRegister.create(BuiltInRegistries.RECIPE_SERIALIZER, FallenGemsAffixes.MOD_ID);
        public static final DeferredRegister<Attribute> ATTRIBUTES = DeferredRegister.create(BuiltInRegistries.ATTRIBUTE, FallenGemsAffixes.MOD_ID);

        public static void register(IEventBus modBus) {
            CREATIVE_MODE_TABS.register(modBus);
            ATTACHMENT_TYPES.register(modBus);
            DATA_COMPONENTS.register(modBus);
            ENTITY_TYPES.register(modBus);
            BLOCKS.register(modBus);
            ITEMS.register(modBus);
            TILES.register(modBus);
            MENUS.register(modBus);
            SOUNDS.register(modBus);
            RECIPE_TYPES.register(modBus);
            RECIPE_SERIALIZERS.register(modBus);
            INGREDIENT_TYPES.register(modBus);
            LOOT_MODIFIERS_SERIALIZER.register(modBus);
            ATTRIBUTES.register(modBus);
            modBus.register(R);
        }
    }

    public static class DataComponents {

        public static final DataComponentType<Boolean> MALICE_REVEALED = DataComponentType.<Boolean>builder().persistent(Codec.BOOL).networkSynchronized(ByteBufCodecs.BOOL).build();
        public static final DataComponentType<Boolean> AFFIX_COMBINED = DataComponentType.<Boolean>builder().persistent(Codec.BOOL).networkSynchronized(ByteBufCodecs.BOOL).build();
        // State indicator
        public static final DataComponentType<Integer> GEM_DATA_STATE = DataComponentType.<Integer>builder().persistent(Codec.INT).networkSynchronized(ByteBufCodecs.INT).build();
        public static final DataComponentType<Integer> EXTRA_SOCKETS_STATE = DataComponentType.<Integer>builder().persistent(Codec.INT).networkSynchronized(ByteBufCodecs.INT).build();

        public static final DataComponentType<Integer> AUGMENT_SLOTS = DataComponentType.<Integer>builder().persistent(Codec.INT).networkSynchronized(ByteBufCodecs.INT).build();
        public static final DataComponentType<Float> STORED_DAMAGE = DataComponentType.<Float>builder().persistent(Codec.FLOAT).networkSynchronized(ByteBufCodecs.FLOAT).build();

        public static final DataComponentType<ItemSetAffixEntry> SET_AFFIXES = DataComponentType.<ItemSetAffixEntry>builder().persistent(ItemSetAffixEntry.CODEC).networkSynchronized(ItemSetAffixEntry.STREAM_CODEC).build();
        public static final DataComponentType<LiveAugments> AUGMENTS = DataComponentType.<LiveAugments>builder().persistent(LiveAugments.CODEC).networkSynchronized(LiveAugments.STREAM_CODEC).build();
        public static final DataComponentType<ResourceLocation> AUGMENT_META_ID = DataComponentType.<ResourceLocation>builder().persistent(ResourceLocation.CODEC).networkSynchronized(ResourceLocation.STREAM_CODEC).build();
        public static final DataComponentType<ItemSocketTiers> SOCKET_TIERS = DataComponentType.<ItemSocketTiers>builder().persistent(ItemSocketTiers.CODEC).networkSynchronized(ItemSocketTiers.STREAM_CODEC).build();
        public static final DataComponentType<ItemCatalystSockets> CATALYST_SOCKETS = DataComponentType.<ItemCatalystSockets>builder().persistent(ItemCatalystSockets.CODEC).networkSynchronized(ItemCatalystSockets.STREAM_CODEC).build();
        public static final DataComponentType<ItemScrollAffixes> SCROLL_AFFIXES = DataComponentType.<ItemScrollAffixes>builder().persistent(ItemScrollAffixes.CODEC).networkSynchronized(ItemScrollAffixes.STREAM_CODEC).build();
        public static final DataComponentType<ScrollAffixComp> SCROLL_AFFIX_COMP = DataComponentType.<ScrollAffixComp>builder().persistent(ScrollAffixComp.CODEC).networkSynchronized(ScrollAffixComp.STREAM_CODEC).build();

        static {
            DATA_COMPONENTS.register("malice_revealed", () -> MALICE_REVEALED);
            DATA_COMPONENTS.register("affix_combined", () -> AFFIX_COMBINED);
            DATA_COMPONENTS.register("augment_slots", () -> AUGMENT_SLOTS);
            DATA_COMPONENTS.register("set_affixes", () -> SET_AFFIXES);
            DATA_COMPONENTS.register("augments", () -> AUGMENTS);
            DATA_COMPONENTS.register("aug_meta_id", () -> AUGMENT_META_ID);
            DATA_COMPONENTS.register("extra_sockets", () -> EXTRA_SOCKETS_STATE);
            DATA_COMPONENTS.register("socket_tiers", () -> SOCKET_TIERS);
            DATA_COMPONENTS.register("catalyst_sockets", () -> CATALYST_SOCKETS);
            DATA_COMPONENTS.register("scroll_affixes", () -> SCROLL_AFFIXES);
            DATA_COMPONENTS.register("scroll_affix_comp", () -> SCROLL_AFFIX_COMP);
            DATA_COMPONENTS.register("gem_data_dirty_flag", () -> GEM_DATA_STATE);
        }

        public static void bootstrap() {};
    }

    public static class AttachmentTypes {
        /**
         * Permanent effect container
         */
        public static final DeferredHolder<AttachmentType<?>, AttachmentType<PermanentEffectContainer>> PE_CONTAINER =
                DeferredRegisters.ATTACHMENT_TYPES.register("pe_container",
                        () -> AttachmentType.builder(PermanentEffectContainer::new).build());
        /**
         * Entity Affixes
         */
        public static final AttachmentType<EntityAffixes> ENTITY_AFFIXES =
                AttachmentType.<EntityAffixes>builder(() -> EntityAffixes.EMPTY.toBuilder().build())
                        .serialize(EntityAffixes.CODEC).sync(EntityAffixes.STREAM_CODEC).build();
        // Resource and set features
        /**
         * Entity Set Hash, it's used to compute set affixes and set bonuses
         */
        public static final AttachmentType<LongBitty> ENTITY_SET_HASH =
                AttachmentType.<LongBitty>builder(() -> LongBitty.EMPTY)
                        .sync(ByteBufCodecs.VAR_LONG.map(LongBitty::new, LongBitty::value)).build();
        /**
         * Colossus max orb effect
         */
        public static final AttachmentType<Boolean> IS_UNSTOPPABLE =
                AttachmentType.<Boolean>builder(() -> false).build();
        /**
         * Colossus death immune effect
         */
        public static final AttachmentType<Boolean> LAST_STAND =
                AttachmentType.<Boolean>builder(() -> false).build();
        /**
         * Deadeye mark
         */
        public static final AttachmentType<DeadeyeData.MarkData> MARKED_DATA =
                AttachmentType.<DeadeyeData.MarkData>builder(() -> DeadeyeData.MarkData.EMPTY).build();
        /**
         * Deadeye extra data
         */
        public static final AttachmentType<DeadeyeData> DEADEYE_DATA =
                AttachmentType.<DeadeyeData>builder(DeadeyeData::new).build();

        // Spell cast
        /**
         * Spell cast runtime data
         */
        public static final AttachmentType<SpellCastData> SPELL_CAST_DATA =
                AttachmentType.<SpellCastData>builder(SpellCastData::new).build();

        // Gem bonus
        /**
         * Holy mark bonus runtime data
         */
        public static final AttachmentType<HolyMarkBonus.HolyMarkAttach> HOLY_MARK_ATTACH =
                AttachmentType.<HolyMarkBonus.HolyMarkAttach>builder(HolyMarkBonus.HolyMarkAttach::new).build();
        /**
         * Blood nova bonus runtime data
         */
        public static final AttachmentType<BloodNovaBonus.BloodNovaAttach> BLOOD_NOVA_ATTACH =
                AttachmentType.<BloodNovaBonus.BloodNovaAttach>builder(BloodNovaBonus.BloodNovaAttach::new).build();
        /**
         * Afflicted affix/entity affix damage bonus
         */
        public static final AttachmentType<AfflictedAffix.AfflictedAttach> AFFLICTED_ATTACH =
                AttachmentType.<AfflictedAffix.AfflictedAttach>builder(() -> new AfflictedAffix.AfflictedAttach(0f, 0f)).build();

        public static final AttachmentType<BerserkerAffix.BerserkerAttach> BERSERKER_ATTACH =
                AttachmentType.<BerserkerAffix.BerserkerAttach>builder(BerserkerAffix.BerserkerAttach::new).build();

        public static final AttachmentType<AdaptiveAffix.AdaptiveMapAttach> ADAPTIVE_ATTACH =
                AttachmentType.<AdaptiveAffix.AdaptiveMapAttach>builder(AdaptiveAffix.AdaptiveMapAttach::new).build();

        public static final AttachmentType<EchoingStrikeBonus.EchoingStrikeAttach> ECHOING_STRIKE_ATTACH =
                AttachmentType.<EchoingStrikeBonus.EchoingStrikeAttach>builder(EchoingStrikeBonus.EchoingStrikeAttach::new).build();
        public static final AttachmentType<VoidHunterBonus.VoidHunterAttach> VOID_HUNTER_ATTACH =
                AttachmentType.<VoidHunterBonus.VoidHunterAttach>builder(VoidHunterBonus.VoidHunterAttach::new).build();;

        static {
            DeferredRegisters.ATTACHMENT_TYPES.register("entity_affixes", () -> ENTITY_AFFIXES);
            // Set
            DeferredRegisters.ATTACHMENT_TYPES.register("entity_set_hash", () -> ENTITY_SET_HASH);
            DeferredRegisters.ATTACHMENT_TYPES.register("is_unstoppable", () -> IS_UNSTOPPABLE);
            DeferredRegisters.ATTACHMENT_TYPES.register("last_stand", () -> LAST_STAND);
            DeferredRegisters.ATTACHMENT_TYPES.register("dead_eye_data", () -> DEADEYE_DATA);
            DeferredRegisters.ATTACHMENT_TYPES.register("marked_data", () -> MARKED_DATA);
            // Spell
            DeferredRegisters.ATTACHMENT_TYPES.register("spell_cast_data", () -> SPELL_CAST_DATA);
            // Affix/Gem Bonus
            DeferredRegisters.ATTACHMENT_TYPES.register("holy_mark_data", () -> HOLY_MARK_ATTACH);
            DeferredRegisters.ATTACHMENT_TYPES.register("blood_nova_data", () -> BLOOD_NOVA_ATTACH);
            DeferredRegisters.ATTACHMENT_TYPES.register("afflicted_data", () -> AFFLICTED_ATTACH);
            DeferredRegisters.ATTACHMENT_TYPES.register("berserker_data", () -> BERSERKER_ATTACH);
            DeferredRegisters.ATTACHMENT_TYPES.register("adaptive_map", () -> ADAPTIVE_ATTACH);
        }

        public static void bootstrap() {};
    }

    public static class ContextKeys {
        public static final CallKey<Level> AUG_RECIPE_LEVEL = GameLifecycleHelper.registerCallKey("fga.augment_recipe.level");
        public static final CallKey<Container> AUG_RECIPE_CONTAINER = GameLifecycleHelper.registerCallKey("fga.augment_recipe.container");
        public static final CallKey<Map<DynamicHolder<? extends Affix>, AffixInstance>> AFFIXES_HOLER = GameLifecycleHelper.registerCallKey("fga.special_event.affixes_holder");

        public static final CallKey<Void> DELAYED_RARITY_REGISTER = GameLifecycleHelper.registerCallKey("fga.reload.delayed_rarity");
        public static final CallKey<AffixInstance> APPLIED_AFFIX = GameLifecycleHelper.registerCallKey("fga.affix.applied_affix");
        public static final CallKey<Pair<DynamicHolder<Affix>, Float>> REROLLED_AFFIX = GameLifecycleHelper.registerCallKey("fga.affix.rerolled_affix");
        public static final CallKey<DynamicHolder<Affix>> REROLLED_REMOVE = GameLifecycleHelper.registerCallKey("fga.affix.rerolled_remove");
        public static final CallKey<ArrowFireCache> ARROW_FIRE_CACHE = GameLifecycleHelper.registerCallKey("fga.cache.arrow_fire");
        public static final CallKey<Boolean> SCROLL_COMP_RELOAD_FLAG = GameLifecycleHelper.registerCallKey("fga.cache.scroll_comp_reload");

        public static void bootstrap() {}
    }

    public static class CakyKeys {

        /**
         * used for augment cache
         */
        public static final CakyKey AUGMENT_CACHED_OBJECT = create("augments", CakyKey.Type.FINAL);
        public static final CakyKey GEM_BONUS_MODIFIER_OBJECT = create("gem_bonus_modifier", CakyKey.Type.FINAL);
        public static final CakyKey ADDITIONAL_SOCKET_AFFIX = create("additional_socket", CakyKey.Type.FINAL);
        /**
         * used to refresh affixes manually
         */
        public static final CakyKey AFFIXES_REFRESH_MARKER = create("refresh_marker", CakyKey.Type.MANUAL);
        /**
         * used to store to modify affixes for affix power
         */
        public static final CakyKey TO_MODIFY_AFFIXES_OBJECT = create("tm_affixes", CakyKey.Type.MANUAL);
        /**
         * used to store to modify affixes version for cache refresh
         */
        public static final CakyKey TO_MODIFY_AFFIXES_VERSION = create("tma_version", CakyKey.Type.MANUAL);
        public static final CakyKey ENTITY_AFFIXES = create("entity_affixes", CakyKey.Type.FINAL);
        public static final CakyKey ENTITY_SET_AFFIXES = create("entity_set_affixes", CakyKey.Type.FINAL);
        public static final CakyKey ENTITY_BONUS_RESOURCES = create("entity_bonus_resources", CakyKey.Type.SINGLETON);
        public static final CakyKey ENTITY_SET_DATA = create("entity_set_data", CakyKey.Type.SINGLETON);
        public static final CakyKey AFFIX_SCROLL_CACHE = create("affix_scroll_cache", CakyKey.Type.FINAL);

        private static CakyKey create(String postfix, CakyKey.Type type) {
            return CakyKey.of(FallenGemsAffixes.MOD_ID.concat(":").concat(postfix), type);
        }
    }

    public static class Common {
        public static final ResourceLocation FABLED_ID = ResourceLocation.fromNamespaceAndPath(FallenGemsAffixes.MOD_ID, "fabled");
        public static final String KEY_ARROW_FIRE_CACHE = "fga.cache.arrow_fire";
        public static final Set<ResourceLocation> FALLEN_RARITIES = Set.of(FABLED_ID);
        public static final float STANDARD_MAX_LEVEL = 1.0f;
        public static final float MAX_AFFIX_LEVEL = 2.0f;

        public static void bootstrap(FMLCommonSetupEvent event) {}
    }

    public static class FGARegistries {
        public static final AugmentRegistry AUGMENT_REGISTRY = new AugmentRegistry();
        public static final SetAffixRegistry SET_AFFIX_REGISTRY = new SetAffixRegistry();
        public static final SocketTierManager SOCKET_TIER_MANAGER = new SocketTierManager();
        public static final EntityAffixRegistry ENTITY_AFFIX_REGISTRY = new EntityAffixRegistry();
        public static final UniversalBossConfigRegistry UNIVERSAL_BOSS_CONFIGS = new UniversalBossConfigRegistry();
        public static final SetBonusRegistry SET_BONUS_REGISTRY = new SetBonusRegistry();
        public static final BonusResourceRegistry BONUS_RESOURCE_REGISTRY = new BonusResourceRegistry();
        public static final BonusPieceRegistry BONUS_PIECE_REGISTRY = new BonusPieceRegistry();

        public static void bootstrap() {
            Connection.register(RegistryPayloadHelper.ofDefault(SET_AFFIX_REGISTRY));
            Connection.register(RegistryPayloadHelper.ofDefault(SOCKET_TIER_MANAGER));
            Connection.register(RegistryPayloadHelper.ofDefault(UNIVERSAL_BOSS_CONFIGS));
            Connection.register(RegistryPayloadHelper.ofDefault(SET_BONUS_REGISTRY));
            Connection.register(RegistryPayloadHelper.ofDefault(BONUS_RESOURCE_REGISTRY));
            Connection.register(RegistryPayloadHelper.ofDefault(BONUS_PIECE_REGISTRY));
            Connection.register(RegistryPayloadHelper.ofDefault(ENTITY_AFFIX_REGISTRY));
            Connection.register(RegistryPayloadHelper.ofSimple(
                    AUGMENT_REGISTRY, FallenGemsAffixes.id("augment_payload"), FallenGemsAffixes.LOGGER, AUGMENT_REGISTRY.getCodec())
            );

            for (IAugment augment : AUGMENT_REGISTRY.augmentsView().values()) {
                AUGMENT_REGISTRY.registerCodec(augment.getId(), augment.getMetaDataCodec());
            }
        }
    }

    public static class Tags {

        public static final TagKey<EntityType<?>> BOSS_TAG = TagKey.create(
                BuiltInRegistries.ENTITY_TYPE.key(),
                FallenGemsAffixes.id("boss_slayer"));
        public static final TagKey<EntityType<?>> DRAGON_TAG = TagKey.create(
                Registries.ENTITY_TYPE,
                ResourceLocation.fromNamespaceAndPath(FallenGemsAffixes.MOD_ID, "dragon_slayer")
        );
        public static final TagKey<EntityType<?>> FORGE_BOSSES =
                TagKey.create(Registries.ENTITY_TYPE, ResourceLocation.parse("neoforge:bosses"));
        public static final TagKey<DamageType> EXECUTE_DAMAGE = TagKey.create(Registries.DAMAGE_TYPE, FallenGemsAffixes.id("execute_damage"));

    }

    public static class Capabilities {
        public static final ResourceLocation PE_CAP_ID =
                ResourceLocation.fromNamespaceAndPath(FallenGemsAffixes.MOD_ID, "pe_capability");

        public static final EntityCapability<PermanentEffectCapability, Void> PE_CAP =
                EntityCapability.createVoid(PE_CAP_ID, PermanentEffectCapability.class);

        public static void bootstrap() {}
    }

    public static class RecipeSerializers {
        public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<AugmentRecipe>> ADD_AUGMENT =
                DeferredRegisters.RECIPE_SERIALIZERS.register("add_augment",
                        MiscUtil.simpleRecipeSerializer(AugmentRecipe::new));

        public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<SocketConversionRecipe>> SOCKET_CONVERSION =
                DeferredRegisters.RECIPE_SERIALIZERS.register("socket_conversion",
                        MiscUtil.simpleRecipeSerializer(SocketConversionRecipe::new));

        public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<TransmutationRecipe>> TRANSMUTATION =
                DeferredRegisters.RECIPE_SERIALIZERS.register("transmutation",
                        MiscUtil.simpleRecipeSerializer(TransmutationRecipe::new));

        public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<SeveranceRecipe>> SEVERANCE =
                DeferredRegisters.RECIPE_SERIALIZERS.register("severance",
                        MiscUtil.simpleRecipeSerializer(SeveranceRecipe::new));

        public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<ErasureRecipe>> ERASURE =
                DeferredRegisters.RECIPE_SERIALIZERS.register("erasure",
                        MiscUtil.simpleRecipeSerializer(ErasureRecipe::new));
        public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<ElevationRecipe>> SOCKET_ELEVATION =
                DeferredRegisters.RECIPE_SERIALIZERS.register("elevation",
                        MiscUtil.simpleRecipeSerializer(ElevationRecipe::new));
        public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<PrismaticConversionRecipe>> PRISMATIC_CONVERSION =
                DeferredRegisters.RECIPE_SERIALIZERS.register("prismatic_conversion",
                        MiscUtil.simpleRecipeSerializer(PrismaticConversionRecipe::new));
        public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<ConfluenceRecipe>> CONFLUENCE =
                DeferredRegisters.RECIPE_SERIALIZERS.register("confluence",
                        MiscUtil.simpleRecipeSerializer(ConfluenceRecipe::new));

        private static void bootstrap() {}
    }

    public static class IngredientTypes {
        public static final DeferredHolder<IngredientType<?>, IngredientType<AffixScrollIngredient>> AFFIX_SCROLL_INGREDIENT =
                INGREDIENT_TYPES.register("affix_scroll", () -> AffixScrollIngredient.TYPE);
        private static void bootstrap() {}
    }

    public static class Misc {
        public static final String UNIVERSAL_BOSS_TAG = "fga.universal_boss";
        public static final String FALLEN_RARITY_TAG = "fga.universal_boss.rarity";
        public static final ResourceLocation FABLED_MATERIAL = FallenGemsAffixes.id("relic_of_the_renowned");
        public static final ResourceLocation FABLED_RARITY = FallenGemsAffixes.id("fabled");

        public static final ResourceLocation AUGMENT_CAP_ID = FallenGemsAffixes.id("augment_cap");

        /**
         * stores augment id for {@link AugmentItem}
         */
        public static final ResourceLocation AUGMENT_ID = FallenGemsAffixes.id("augment_id");
        /**
         * fabled id
         */
        public static final ResourceLocation FABLED_ID = FallenGemsAffixes.id("fabled");
        /**
         * Marks an item as the product of a Sigil of Confluence merge.
         * Items carrying this tag cannot receive augments.
         */
        public static final String AFFIX_COMBINED = "fallen_gems_affixes:affix_combined";
        // 3nd-level tags
        /**
         * a compound tag element to store Augment id
         */
        public static final String TYPE = "type";
        /**
         * a compound tag element to store Augment inner data
         */
        public static final String INNER_DATA = "inner_data";
        /**
         * a compound tag element to store Augment uuid,
         * it's intended to function on augment that needs to attach to entity.
         */
        public static final String UNIQUE_ID = "uuid";

        public static void bootstrap() {
        }
    }

    public static class Augments {
        public static final IAugment GEM_POWER = FGARegistries.AUGMENT_REGISTRY.registerAug(new GemPowerAugment());
        public static final IAugment SUPREMACY = FGARegistries.AUGMENT_REGISTRY.registerAug(new SupremacyAugment());
        public static final IAugment GENESIS = FGARegistries.AUGMENT_REGISTRY.registerAug(new GenesisAugment());
        public static final IAugment CASCADE = FGARegistries.AUGMENT_REGISTRY.registerAug(new CascadeAugment());
        public static final IAugment DUALITY = FGARegistries.AUGMENT_REGISTRY.registerAug(new DualityAugment());
        public static final IAugment MALICE = FGARegistries.AUGMENT_REGISTRY.registerAug(new MaliceAugment());
        public static final IAugment CONVERGENCE = FGARegistries.AUGMENT_REGISTRY.registerAug(new ConvergenceAugment());

        public static void bootstrap() {

        }
    }

    public static class FabledReforging {

        public static final DeferredBlock<FabledReforgingTableBlock> BLOCK =
                BLOCKS.register("fabled_reforging_table", () ->
                        new FabledReforgingTableBlock(
                                BlockBehaviour.Properties.of()
                                        .mapColor(MapColor.COLOR_PURPLE)
                                        .strength(2.5F, 1200F)
                                        .sound(SoundType.METAL)
                                        .requiresCorrectToolForDrops(),
                                5)
                );

        public static final DeferredItem<BlockItem> FABLED_REFORGING_TABLE =
                ITEMS.register("fabled_reforging_table", () ->
                        new BlockItem(BLOCK.get(), new Item.Properties())
                );

        public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<FabledReforgingTableTile>> TILE_TYPE =
                TILES.register("fabled_reforging_table", () ->
                        new TickingBlockEntityType<>(FabledReforgingTableTile::new, ImmutableSet.of(BLOCK.get()), TickingBlockEntityType.TickSide.CLIENT)
                );

        public static final DeferredHolder<MenuType<?>, MenuType<FabledReforgingMenu>> MENU_TYPE =
                MENUS.register("fabled_reforging", () -> MenuUtil.posType(FabledReforgingMenu::new));

        public static final DeferredHolder<SoundEvent, SoundEvent> REFORGE_SOUND =
                SOUNDS.register("fabled_reforge", () ->
                        SoundEvent.createVariableRangeEvent(FallenGemsAffixes.id("fabled_reforge"))
                );

        public static final DeferredHolder<RecipeType<?>, RecipeType<FabledReforgingRecipe>> FABLED_REFORGING_TYPE =
                RECIPE_TYPES.register("fabled_reforging", () -> RecipeType.simple(ResourceLocation.fromNamespaceAndPath(FallenGemsAffixes.MOD_ID, "fabled_reforging")));

        public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<FabledReforgingRecipe>> FABLED_REFORGING_SERIALIZER =
                RECIPE_SERIALIZERS.register("fabled_reforging", () -> FabledReforgingRecipe.Serializer.INSTANCE);

        public static void bootstrap() {

        }
    }

    public static class TricksterEntities {

        public static final DeferredHolder<EntityType<?>, EntityType<ShadowCloneEntity>> SHADOW_CLONE =
                ENTITY_TYPES.register("shadow_clone", () ->
                        EntityType.Builder.<ShadowCloneEntity>of(ShadowCloneEntity::new, MobCategory.MISC)
                                .sized(0.6F, 1.8F)
                                .clientTrackingRange(64)
                                .updateInterval(1)
                                .build("shadow_clone"));

        public static void register(IEventBus bus) {
            bus.addListener(TricksterEntities::registerAttributes);
        }

        public static void registerAttributes(EntityAttributeCreationEvent event) {
            event.put(SHADOW_CLONE.get(), ShadowCloneEntity.createAttributes().build());
        }
    }

    public static class ModItems {
        public static final DeferredItem<AugmentItem> AUGMENT_ITEM = ITEMS.register("augment",
                () -> new AugmentItem(new Item.Properties().stacksTo(16).rarity(Rarity.EPIC)
                ));

        public static final DeferredItem<SigilOfAscensionItem> SIGIL_OF_ASCENSION = ITEMS.register("sigil_of_ascension",
                () -> new SigilOfAscensionItem(new Item.Properties().stacksTo(64).rarity(Rarity.UNCOMMON)
                ));
        public static final DeferredItem<SigilOfTransmutationItem> SIGIL_OF_TRANSMUTATION = ITEMS.register("sigil_of_transmutation",
                () -> new SigilOfTransmutationItem(new Item.Properties().stacksTo(64).rarity(Rarity.UNCOMMON)
                ));
        public static final DeferredItem<SigilOfSeveranceItem> SIGIL_OF_SEVERANCE = ITEMS.register("sigil_of_severance",
                () -> new SigilOfSeveranceItem(new Item.Properties().stacksTo(64).rarity(Rarity.UNCOMMON)
                ));
        public static final DeferredItem<AffixScrollItem> AFFIX_SCROLL = ITEMS.register("affix_scroll", () ->
                new AffixScrollItem(new Item.Properties().stacksTo(1)
                ));
        public static final DeferredItem<SigilOfErasureItem> SIGIL_OF_ERASURE = ITEMS.register("sigil_of_erasure", () ->
                new SigilOfErasureItem(new Item.Properties().stacksTo(64).rarity(Rarity.UNCOMMON)
                ));
        public static final DeferredItem<ReinforcedGemSlateItem> REINFORCED_GEM_SLATE = ITEMS.register("reinforced_gem_slate",
                () -> new ReinforcedGemSlateItem(new Item.Properties().stacksTo(64).rarity(Rarity.RARE)
                ));
        public static final DeferredItem<SigilOfElevationItem> SIGIL_OF_ELEVATION = ITEMS.register("sigil_of_elevation",
                () -> new SigilOfElevationItem(new Item.Properties().stacksTo(64).rarity(Rarity.UNCOMMON)
                ));
        public static final DeferredItem<SalvageItem> RELIC_OF_THE_RENOWNED = ITEMS.register("relic_of_the_renowned",
                () -> new SalvageItem(
                        RarityRegistry.INSTANCE.holder(ResourceLocation.fromNamespaceAndPath(FallenGemsAffixes.MOD_ID, "fabled")),
                        new Item.Properties().stacksTo(64)));

        public static final DeferredItem<SigilOfPrismaticConversionItem> SIGIL_OF_PRISMATIC_CONVERSION = ITEMS.register("sigil_of_prismatic_conversion",
                () -> new SigilOfPrismaticConversionItem(new Item.Properties().stacksTo(64).rarity(Rarity.UNCOMMON)));

        public static final DeferredItem<SigilOfConfluenceItem> SIGIL_OF_CONFLUENCE = ITEMS.register("sigil_of_confluence",
                        () -> new SigilOfConfluenceItem(new Item.Properties().stacksTo(64).rarity(Rarity.UNCOMMON)));
        public static void boostrap() {}
    }

    public static class DeadeyeEntities {

        public static final DeferredHolder<EntityType<?> ,EntityType<SpiritEchoEntity>> SPIRIT_ECHO =
                ENTITY_TYPES.register("spirit_echo", () ->
                        EntityType.Builder.<SpiritEchoEntity>of(SpiritEchoEntity::new, MobCategory.MISC)
                                .sized(0.25F, 0.25F)
                                .clientTrackingRange(64)
                                .updateInterval(1)
                                .fireImmune()
                                .build("spirit_echo"));

        public static void register(IEventBus bus) {
            bus.addListener(DeadeyeEntities::registerAttributes);
        }

        public static void registerAttributes(EntityAttributeCreationEvent event) {
            event.put(SPIRIT_ECHO.get(), SpiritEchoEntity.createAttributes().build());
        }
    }

    public static class ModCreativeTabs {

        public static final DeferredHolder<CreativeModeTab ,CreativeModeTab> AUGMENTS_TAB = CREATIVE_MODE_TABS.register("augments",
                () -> CreativeModeTab.builder()
                        .title(Component.translatable("itemGroup.fallen_gems_affixes.fallen_gems_affixes"))
                        .icon(() -> new ItemStack(ModItems.SIGIL_OF_ASCENSION.get()))
                        .displayItems((parameters, output) -> {
                            output.accept(ModItems.SIGIL_OF_ASCENSION.get());
                            output.accept(ModItems.SIGIL_OF_TRANSMUTATION.get());
                            output.accept(ModItems.SIGIL_OF_SEVERANCE.get());
                            output.accept(ModItems.REINFORCED_GEM_SLATE.get());
                            output.accept(ModItems.AFFIX_SCROLL.get());
                            output.accept(ModItems.SIGIL_OF_ERASURE.get());
                            output.accept(ModItems.SIGIL_OF_ELEVATION.get());
                            output.accept(ModItems.RELIC_OF_THE_RENOWNED.get());
                            output.accept(ModItems.SIGIL_OF_PRISMATIC_CONVERSION.get());
                            output.accept(ModItems.SIGIL_OF_CONFLUENCE.get());
                            output.accept(FabledReforging.FABLED_REFORGING_TABLE);
                        })
                        .build());

        public static void register(IEventBus eventBus) {
            eventBus.addListener(ModCreativeTabs::buildContents);
        }

        public static void buildContents(BuildCreativeModeTabContentsEvent event) {
            if (event.getTab() == ModCreativeTabs.AUGMENTS_TAB.get()) {
                AUGMENT_REGISTRY.getValues().forEach(meta -> {
                    event.accept(AugmentItem.createAugment(meta));
                });
            }
        }
    }

    public static class AAAttributes {

        public static final DeferredHolder<Attribute, Attribute> KICK_REDUCTION = ATTRIBUTES.register("kick_reduction",
                () -> new PercentBasedAttribute("attribute.fallen_gems_affixes.kick_reduction", 0.0, 0.0, 1.0).setSyncable(true));

        public static final DeferredHolder<Attribute, Attribute> PROJECTILE_SPEED = ATTRIBUTES.register("projectile_speed",
                () -> new RangedAttribute("attribute.fallen_gems_affixes.projectile_speed", 0.0, -0.99, 10.0).setSyncable(true));

        public static final DeferredHolder<Attribute, Attribute> FIRE_RATE = ATTRIBUTES.register("fire_rate",
                () -> new RangedAttribute("attribute.fallen_gems_affixes.fire_rate", 0.0, -0.99, 10.0).setSyncable(true));

        public static final DeferredHolder<Attribute, Attribute> ADDITIONAL_AMMO = ATTRIBUTES.register("additional_ammo",
                () -> new RangedAttribute("attribute.fallen_gems_affixes.additional_ammo", 0.0, 0.0, 100.0).setSyncable(true));

        public static final DeferredHolder<Attribute, Attribute> SPREAD_REDUCTION = ATTRIBUTES.register("spread_reduction",
                () -> new PercentBasedAttribute("attribute.fallen_gems_affixes.spread_reduction", 0.0, 0.0, 1.0).setSyncable(true));

        public static final DeferredHolder<Attribute, Attribute> RELOAD_SPEED = ATTRIBUTES.register("reload_speed",
                () -> new RangedAttribute("attribute.fallen_gems_affixes.reload_speed", 0.0, -0.99, 10.0).setSyncable(true));

        public static final DeferredHolder<Attribute, Attribute> BULLET_DAMAGE = ATTRIBUTES.register("bullet_damage",
                () -> new RangedAttribute("attribute.fallen_gems_affixes.bullet_damage", 0.0, -0.99, 10.0).setSyncable(true));

        public static final DeferredHolder<Attribute, Attribute> MAX_HEALTH_DAMAGE = ATTRIBUTES.register("max_health_damage",
                () -> new PercentBasedAttribute("attribute.fallen_gems_affixes.max_health_damage", 0.0D, 0.0D, 1.0D).setSyncable(true));

        public static void register(IEventBus bus) {
            bus.addListener(AAAttributes::onEntityAttributeModification);
        }
        public static void onEntityAttributeModification(EntityAttributeModificationEvent event) {
            event.add(EntityType.PLAYER, AAAttributes.KICK_REDUCTION);
            event.add(EntityType.PLAYER, AAAttributes.PROJECTILE_SPEED);
            event.add(EntityType.PLAYER, AAAttributes.FIRE_RATE);
            event.add(EntityType.PLAYER, AAAttributes.ADDITIONAL_AMMO);
            event.add(EntityType.PLAYER, AAAttributes.SPREAD_REDUCTION);
            event.add(EntityType.PLAYER, AAAttributes.RELOAD_SPEED);
            event.add(EntityType.PLAYER, AAAttributes.BULLET_DAMAGE);
            event.add(EntityType.PLAYER, AAAttributes.MAX_HEALTH_DAMAGE);
        }
    }

    public static class LootModifiers {

        public static final DeferredHolder<MapCodec<? extends IGlobalLootModifier>, MapCodec<GemLootModifier>> GEM_MODIFIER =
                LOOT_MODIFIERS_SERIALIZER.register("gem_modifier", GemLootModifier.CODEC);

        public static final DeferredHolder<MapCodec<? extends IGlobalLootModifier>, MapCodec<SocketGemModifier>> SOCKET_GEM_MODIFIER =
                LOOT_MODIFIERS_SERIALIZER.register("socket_gem_modifier", () -> SocketGemModifier.CODEC);

        public static void bootstrap() {
        }
    }

    public static class ISSLootCategories {
        public static final LootCategory STAFFS = LootCategoryUtil.registerLootCategoryOrFalse("staffs",
                ALObjects.EquipmentSlotGroups.MAINHAND,
                i -> i.getItem() instanceof CastingItem,
                1200,
                true
        );
        public static final LootCategory SPELLBOOK = LootCategoryUtil.registerCurioCategoryOrFalse("spellbook",
                i -> i.getItem() instanceof SpellBook,
                1200,
                true
        );
        public static void bootstrap() {};
    }

    public static class StaffLootCategory {
        public static void bootstrap() {
            if (ModList.get().isLoaded("irons_spellbooks") && !ModList.get().isLoaded("irons_apothic")) {
                ISSLootCategories.bootstrap();
            }
        }
    }
}
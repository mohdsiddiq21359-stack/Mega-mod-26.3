package com.example.megamod;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.commands.Commands;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.Unit;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.*;
import net.minecraft.world.item.component.Consumable;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.component.Unbreakable;
import net.minecraft.world.item.consume_effects.ApplyStatusEffectsConsumeEffect;
import net.minecraft.world.item.consume_effects.ClearAllStatusEffectsConsumeEffect;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.item.equipment.EquipmentAsset;
import net.minecraft.world.item.equipment.EquipmentAssets;
import net.minecraft.world.item.equipment.Equippable;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

public class MegaMod implements ModInitializer {
    public static final String MOD_ID = "megamod";
    public static final double MEGA_VAL = 1_000_000.0;
    public static final int MEGA_LVL = 1_000_000;

    public static final List<Item> ALL_ITEMS = new ArrayList<>();

    public static final ResourceKey<EquipmentAsset> MEGA_COSMIC_ASSET =
            ResourceKey.create(EquipmentAssets.ROOT_ID, Identifier.fromNamespaceAndPath(MOD_ID, "mega_cosmic"));

    public static final ArmorMaterial MEGA_COSMIC_MATERIAL = new ArmorMaterial(
            999_999,
            Map.of(
                    ArmorType.HELMET, 1_000_000,
                    ArmorType.CHESTPLATE, 1_000_000,
                    ArmorType.LEGGINGS, 1_000_000,
                    ArmorType.BOOTS, 1_000_000,
                    ArmorType.BODY, 1_000_000
            ),
            255,
            SoundEvents.ARMOR_EQUIP_NETHERITE,
            1_000_000.0f,
            1_000_000.0f,
            ItemTags.REPAIRS_NETHERITE_ARMOR,
            MEGA_COSMIC_ASSET
    );

    private static Item.Properties baseProps(ResourceKey<Item> key) {
        return new Item.Properties().setId(key).stacksTo(64).rarity(Rarity.EPIC).fireResistant();
    }

    @SafeVarargs
    private static Consumable cosmicConsumable(int sec, boolean clearNegative, Holder<MobEffect>... effects) {
        List<MobEffectInstance> list = new ArrayList<>();
        for (Holder<MobEffect> e : effects) {
            list.add(new MobEffectInstance(e, sec * 20, 255));
        }
        Consumable.Builder builder = Consumable.builder()
                .onConsume(new ApplyStatusEffectsConsumeEffect(list, 1.0f));
        if (clearNegative) {
            builder.onConsume(ClearAllStatusEffectsConsumeEffect.INSTANCE);
        }
        return builder.build();
    }

    private static <T extends Item> T register(String name, Function<Item.Properties, T> factory) {
        ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(MOD_ID, name));
        T item = Registry.register(BuiltInRegistries.ITEM, key, factory.apply(baseProps(key)));
        ALL_ITEMS.add(item);
        return item;
    }

    public static final Item MEGA_ELYTRA = register("mega_elytra", props -> new Item(props
            .component(DataComponents.GLIDER, Unit.INSTANCE)
            .component(DataComponents.EQUIPPABLE, Equippable.builder(EquipmentSlot.CHEST)
                    .setEquipSound(SoundEvents.ARMOR_EQUIP_ELYTRA)
                    .setAsset(MEGA_COSMIC_ASSET)
                    .build())));

    public static final Item MEGA_HELMET = register("mega_helmet",
            props -> new Item(props.humanoidArmor(MEGA_COSMIC_MATERIAL, ArmorType.HELMET)));

    public static final Item MEGA_CHESTPLATE = register("mega_chestplate",
            props -> new Item(props.humanoidArmor(MEGA_COSMIC_MATERIAL, ArmorType.CHESTPLATE)
                    .component(DataComponents.GLIDER, Unit.INSTANCE)));

    public static final Item MEGA_LEGGINGS = register("mega_leggings",
            props -> new Item(props.humanoidArmor(MEGA_COSMIC_MATERIAL, ArmorType.LEGGINGS)));

    public static final Item MEGA_BOOTS = register("mega_boots",
            props -> new Item(props.humanoidArmor(MEGA_COSMIC_MATERIAL, ArmorType.BOOTS)));

    public static final Item NETHERITE_CLUSTER = register("netherite_cluster", Item::new);

    public static final Item MEGA_SWORD = register("mega_sword",
            props -> new Item(props.sword(ToolMaterial.NETHERITE, 1_000_000.0f, 1_000_000.0f)));

    public static final Item MEGA_AXE = register("mega_axe",
            props -> new AxeItem(ToolMaterial.NETHERITE, 1_000_000.0f, 1_000_000.0f, props));

    public static final Item MEGA_PICKAXE = register("mega_pickaxe",
            props -> new Item(props.pickaxe(ToolMaterial.NETHERITE, 1_000_000.0f, 1_000_000.0f)));

    public static final Item MEGA_SHOVEL = register("mega_shovel",
            props -> new ShovelItem(ToolMaterial.NETHERITE, 1_000_000.0f, 1_000_000.0f, props));

    public static final Item MEGA_HOE = register("mega_hoe",
            props -> new HoeItem(ToolMaterial.NETHERITE, 1_000_000.0f, 1_000_000.0f, props));

    public static final Item MEGA_SHIELD = register("mega_shield", ShieldItem::new);
    public static final Item MEGA_BOW = register("mega_bow", BowItem::new);

    private static final FoodProperties COSMIC_FOOD = new FoodProperties.Builder()
            .nutrition(20)
            .saturationModifier(20.0f)
            .alwaysEdible()
            .build();

    public static final Item SINGULARITY_APPLE = register("singularity_apple",
            props -> new Item(props.food(COSMIC_FOOD, cosmicConsumable(600, false,
                    MobEffects.REGENERATION, MobEffects.ABSORPTION, MobEffects.RESISTANCE, MobEffects.FIRE_RESISTANCE))));

    public static final Item NEBULA_AMBROSIA = register("nebula_ambrosia",
            props -> new Item(props.food(COSMIC_FOOD, cosmicConsumable(600, false,
                    MobEffects.SPEED, MobEffects.JUMP_BOOST, MobEffects.NIGHT_VISION, MobEffects.CONDUIT_POWER, MobEffects.DOLPHINS_GRACE))));

    public static final Item SUPERNOVA_STEAK = register("supernova_steak",
            props -> new Item(props.food(COSMIC_FOOD, cosmicConsumable(600, false,
                    MobEffects.STRENGTH, MobEffects.HASTE, MobEffects.HEALTH_BOOST, MobEffects.SATURATION))));

    public static final Item UNIVERSAL_HEART = register("universal_heart",
            props -> new Item(props.food(COSMIC_FOOD, cosmicConsumable(1200, true,
                    MobEffects.REGENERATION, MobEffects.RESISTANCE, MobEffects.STRENGTH, MobEffects.HASTE,
                    MobEffects.ABSORPTION, MobEffects.HEALTH_BOOST, MobEffects.FIRE_RESISTANCE,
                    MobEffects.WATER_BREATHING, MobEffects.NIGHT_VISION, MobEffects.LUCK))));

    private static final List<Holder<Attribute>> ATTRS = List.of(
            Attributes.ATTACK_DAMAGE, Attributes.ATTACK_SPEED, Attributes.ARMOR, Attributes.ARMOR_TOUGHNESS,
            Attributes.MAX_HEALTH, Attributes.MOVEMENT_SPEED, Attributes.KNOCKBACK_RESISTANCE, Attributes.ATTACK_KNOCKBACK,
            Attributes.LUCK, Attributes.BLOCK_BREAK_SPEED, Attributes.ENTITY_INTERACTION_RANGE, Attributes.BLOCK_INTERACTION_RANGE
    );

    @Override
    public void onInitialize() {
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> giveKit(handler.getPlayer()));

        ServerTickEvents.END_SERVER_TICK.register(server -> {
            for (ServerPlayer player : server.getPlayerManager().getPlayerList()) {
                keepInfinite(player);
                armorEffects(player);
            }
        });

        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) ->
                dispatcher.register(Commands.literal("megakit").executes(ctx -> {
                    giveKit(ctx.getSource().getPlayerOrThrow());
                    return 1;
                }))
        );
    }

    public static void giveKit(ServerPlayer p) {
        RegistryAccess reg = p.level().registryAccess();
        for (Item item : ALL_ITEMS) {
            p.getInventory().add(megaStack(item, reg));
        }
    }

    public static ItemStack megaStack(Item item, RegistryAccess reg) {
        ItemStack s = new ItemStack(item, 64);
        s.set(DataComponents.UNBREAKABLE, new Unbreakable(true));

        ItemAttributeModifiers.Builder ab = ItemAttributeModifiers.builder();
        for (int i = 0; i < ATTRS.size(); i++) {
            ab.add(ATTRS.get(i),
                    new AttributeModifier(Identifier.fromNamespaceAndPath(MOD_ID, "a" + i), MEGA_VAL, AttributeModifier.Operation.ADD_VALUE),
                    EquipmentSlotGroup.ANY);
        }
        s.set(DataComponents.ATTRIBUTE_MODIFIERS, ab.build());

        ItemEnchantments.Mutable eb = new ItemEnchantments.Mutable(ItemEnchantments.EMPTY);
        reg.lookupOrThrow(Registries.ENCHANTMENT).listElements().forEach(h -> eb.set(h, MEGA_LVL));
        s.set(DataComponents.ENCHANTMENTS, eb.toImmutable());
        return s;
    }

    private static void keepInfinite(ServerPlayer p) {
        var inv = p.getInventory();
        for (int i = 0; i < inv.getContainerSize(); i++) {
            ItemStack s = inv.getItem(i);
            if (!s.isEmpty() && MOD_ID.equals(BuiltInRegistries.ITEM.getKey(s.getItem()).getNamespace())) {
                s.setCount(s.getMaxStackSize());
                s.setDamageValue(0);
            }
        }
    }

    private static void armorEffects(ServerPlayer p) {
        Item h = p.getItemBySlot(EquipmentSlot.HEAD).getItem();
        Item c = p.getItemBySlot(EquipmentSlot.CHEST).getItem();
        Item l = p.getItemBySlot(EquipmentSlot.LEGS).getItem();
        Item f = p.getItemBySlot(EquipmentSlot.FEET).getItem();

        boolean hasH = h == MEGA_HELMET;
        boolean hasC = c == MEGA_CHESTPLATE || c == MEGA_ELYTRA;
        boolean hasL = l == MEGA_LEGGINGS;
        boolean hasF = f == MEGA_BOOTS;

        if (hasH) { buff(p, MobEffects.NIGHT_VISION, 0); buff(p, MobEffects.WATER_BREATHING, 255); buff(p, MobEffects.CONDUIT_POWER, 255); }
        if (hasC) { buff(p, MobEffects.RESISTANCE, 255); buff(p, MobEffects.REGENERATION, 255); buff(p, MobEffects.FIRE_RESISTANCE, 255); }
        if (hasL) { buff(p, MobEffects.SPEED, 15); buff(p, MobEffects.HASTE, 255); buff(p, MobEffects.SATURATION, 255); }
        if (hasF) { buff(p, MobEffects.JUMP_BOOST, 10); buff(p, MobEffects.DOLPHINS_GRACE, 25); }
        if (hasH && hasC && hasL && hasF) {
            buff(p, MobEffects.STRENGTH, 255); buff(p, MobEffects.ABSORPTION, 255); buff(p, MobEffects.HEALTH_BOOST, 255);
            p.removeEffect(MobEffects.POISON); p.removeEffect(MobEffects.WITHER);
            p.removeEffect(MobEffects.BLINDNESS); p.removeEffect(MobEffects.DARKNESS);
        }
        if ((hasH || hasC || hasL || hasF) && p.level() instanceof ServerLevel sl) {
            sl.sendParticles(ParticleTypes.DRAGON_BREATH, p.getX(), p.getY(0.5), p.getZ(), 3, 0.35, 0.5, 0.35, 0.01);
        }
    }

    private static void buff(ServerPlayer p, Holder<MobEffect> e, int amp) {
        MobEffectInstance cur = p.getEffect(e);
        if (cur == null || cur.getDuration() < 220) {
            p.addEffect(new MobEffectInstance(e, 300, amp, true, false, true));
        }
    }
}

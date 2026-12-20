package org.moddy.bodyguard;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;

public final class BodyguardConstants {

    public static final String MODID = "bodyguard_reinvented";

    public static final Identifier BODYGUARD_ID =
            Identifier.fromNamespaceAndPath(MODID, "bodyguard");

    public static final Identifier BODYGUARD_SPAWN_EGG_ID =
            Identifier.fromNamespaceAndPath(MODID, "bodyguard_spawn_egg");

    public static final Identifier BODYGUARD_MENU_ID =
            Identifier.fromNamespaceAndPath(MODID, "bodyguard_menu");

    public static final ResourceKey<EntityType<?>> BODYGUARD_KEY =
            ResourceKey.create(Registries.ENTITY_TYPE, BODYGUARD_ID);

    public static final ResourceKey<Item> BODYGUARD_SPAWN_EGG_KEY =
            ResourceKey.create(Registries.ITEM, BODYGUARD_SPAWN_EGG_ID);

    private BodyguardConstants() {
    }
}

package org.moddy.bodyguard.entity.util;

import net.minecraft.tags.ItemTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.MaceItem;
import net.minecraft.world.item.TridentItem;

import java.util.function.Predicate;

/**
 * Utilidades de clasificación de armas y equipamiento de mano secundaria
 * usadas por la GUI de equipamiento y el sistema de recogida del suelo.
 */
public class BodyguardWeaponHandler {

    /**
     * Comprueba si un ítem cuenta como arma de combate principal (cuerpo a cuerpo, lanza o a distancia).
     */
    public static boolean isWeapon(ItemStack stack) {
        return stack.is(ItemTags.SWORDS) ||
                stack.is(ItemTags.AXES) ||
                stack.is(ItemTags.SPEARS) ||
                stack.is(ItemTags.PICKAXES) ||
                stack.is(ItemTags.SHOVELS) ||
                stack.is(ItemTags.HOES) ||
                stack.getItem() instanceof MaceItem ||
                stack.getItem() instanceof TridentItem ||
                isRangedWeapon(stack);
    }

    /**
     * Comprueba si un ítem es un arma a distancia (arco o ballesta).
     */
    public static boolean isRangedWeapon(ItemStack stack) {
        return stack.getItem() instanceof BowItem || stack.getItem() instanceof CrossbowItem;
    }

    /**
     * Comprueba si un ítem se equipa en la mano secundaria (escudo o tótem de inmortalidad).
     */
    public static boolean isOffhandGear(ItemStack stack) {
        return stack.is(Items.SHIELD) || stack.is(Items.TOTEM_OF_UNDYING);
    }

    /**
     * Equivalente multi-loader de {@code ProjectileUtil.getWeaponHoldingHand(LivingEntity, Predicate)}.
     */
    public static InteractionHand getWeaponHoldingHand(LivingEntity entity, Predicate<Item> itemPredicate) {
        return itemPredicate.test(entity.getMainHandItem().getItem())
                ? InteractionHand.MAIN_HAND
                : InteractionHand.OFF_HAND;
    }
}

package org.moddy.bodyguard.platform;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;
import org.moddy.bodyguard.entity.BodyguardEntity;
import org.moddy.bodyguard.menu.BodyguardMenu;

public interface BodyguardPlatform {

    String getLoaderName();

    EntityType<BodyguardEntity> getBodyguardEntityType();

    MenuType<BodyguardMenu> getBodyguardMenuType();

    BodyguardConfigValues getConfig();

    void openBodyguardMenu(ServerPlayer player, BodyguardEntity bodyguard);

    default AbstractArrow customizeBowArrow(ItemStack bowStack, ItemStack ammoStack, AbstractArrow arrow) {
        return arrow;
    }
}

package org.moddy.bodyguard.fabric;

import net.fabricmc.fabric.api.menu.v1.ExtendedMenuProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import org.jetbrains.annotations.NotNull;
import org.moddy.bodyguard.entity.BodyguardEntity;
import org.moddy.bodyguard.menu.BodyguardMenu;
import org.moddy.bodyguard.platform.BodyguardConfigValues;
import org.moddy.bodyguard.platform.BodyguardPlatform;

public final class FabricPlatform implements BodyguardPlatform {

    @Override
    public String getLoaderName() {
        return "Fabric";
    }

    @Override
    public EntityType<BodyguardEntity> getBodyguardEntityType() {
        return BodyguardFabric.BODYGUARD;
    }

    @Override
    public MenuType<BodyguardMenu> getBodyguardMenuType() {
        return BodyguardFabric.BODYGUARD_MENU;
    }

    @Override
    public BodyguardConfigValues getConfig() {
        return FabricBodyguardConfig.INSTANCE;
    }

    @Override
    public void openBodyguardMenu(ServerPlayer player, BodyguardEntity bodyguard) {
        player.openMenu(new ExtendedMenuProvider<Integer>() {
            @Override
            public Integer getScreenOpeningData(ServerPlayer serverPlayer) {
                return bodyguard.getId();
            }

            @Override
            public @NotNull Component getDisplayName() {
                return bodyguard.getDisplayName();
            }

            @Override
            public @NotNull AbstractContainerMenu createMenu(int containerId, @NotNull Inventory playerInventory, @NotNull Player p) {
                return new BodyguardMenu(containerId, playerInventory, bodyguard);
            }
        });
    }
}

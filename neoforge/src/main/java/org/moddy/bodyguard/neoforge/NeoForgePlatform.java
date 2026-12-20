package org.moddy.bodyguard.neoforge;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.ItemStack;
import org.moddy.bodyguard.entity.BodyguardEntity;
import org.moddy.bodyguard.menu.BodyguardMenu;
import org.moddy.bodyguard.platform.BodyguardConfigValues;
import org.moddy.bodyguard.platform.BodyguardPlatform;

public final class NeoForgePlatform implements BodyguardPlatform {

    @Override
    public String getLoaderName() {
        return "NeoForge";
    }

    @Override
    public EntityType<BodyguardEntity> getBodyguardEntityType() {
        return BodyguardNeoForge.BODYGUARD.get();
    }

    @Override
    public MenuType<BodyguardMenu> getBodyguardMenuType() {
        return BodyguardNeoForge.BODYGUARD_MENU.get();
    }

    @Override
    public BodyguardConfigValues getConfig() {
        return NeoForgeBodyguardConfig.INSTANCE;
    }

    @Override
    public void openBodyguardMenu(ServerPlayer player, BodyguardEntity bodyguard) {
        player.openMenu(new SimpleMenuProvider(
                (containerId, playerInv, p) -> new BodyguardMenu(containerId, playerInv, bodyguard),
                bodyguard.getDisplayName()
        ) {
            @Override
            public void writeClientSideData(AbstractContainerMenu menu, RegistryFriendlyByteBuf buffer) {
                buffer.writeVarInt(bodyguard.getId());
            }
        });
    }

    @Override
    public AbstractArrow customizeBowArrow(ItemStack bowStack, ItemStack ammoStack, AbstractArrow arrow) {
        if (bowStack.getItem() instanceof BowItem bow) {
            return bow.customArrow(arrow, ammoStack, bowStack);
        }
        return arrow;
    }
}

package org.moddy.bodyguard.forge;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.ItemStack;
import org.moddy.bodyguard.Bodyguard;
import org.moddy.bodyguard.entity.BodyguardEntity;
import org.moddy.bodyguard.menu.BodyguardMenu;
import org.moddy.bodyguard.platform.BodyguardConfigValues;
import org.moddy.bodyguard.platform.BodyguardPlatform;

public final class ForgePlatform implements BodyguardPlatform {

    @Override
    public String getLoaderName() {
        return "Forge";
    }

    @Override
    public EntityType<BodyguardEntity> getBodyguardEntityType() {
        return Bodyguard.BODYGUARD.get();
    }

    @Override
    public MenuType<BodyguardMenu> getBodyguardMenuType() {
        return Bodyguard.BODYGUARD_MENU.get();
    }

    @Override
    public BodyguardConfigValues getConfig() {
        return ForgeBodyguardConfig.INSTANCE;
    }

    @Override
    public void openBodyguardMenu(ServerPlayer player, BodyguardEntity bodyguard) {
        player.openMenu(
                new SimpleMenuProvider(
                        (containerId, playerInv, p) -> new BodyguardMenu(containerId, playerInv, bodyguard),
                        bodyguard.getDisplayName()
                ),
                buf -> buf.writeVarInt(bodyguard.getId())
        );
    }

    @Override
    public AbstractArrow customizeBowArrow(ItemStack bowStack, ItemStack ammoStack, AbstractArrow arrow) {
        if (bowStack.getItem() instanceof BowItem bow) {
            return bow.customArrow(arrow);
        }
        return arrow;
    }
}

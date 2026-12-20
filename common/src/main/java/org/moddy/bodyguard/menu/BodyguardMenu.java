package org.moddy.bodyguard.menu;

import net.minecraft.core.component.DataComponents;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.Container;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.equipment.Equippable;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.moddy.bodyguard.entity.BodyguardEntity;
import org.moddy.bodyguard.entity.BodyguardMode;
import org.moddy.bodyguard.entity.util.BodyguardWeaponHandler;
import org.moddy.bodyguard.platform.BodyguardServices;

public class BodyguardMenu extends AbstractContainerMenu {

    public static final int BUTTON_FOLLOW = 0;
    public static final int BUTTON_PATROL = 1;
    public static final int BUTTON_STAY = 2;
    public static final int BUTTON_PASSIVE = 3;

    private static final EquipmentSlot[] BODYGUARD_SLOTS = {
            EquipmentSlot.HEAD,
            EquipmentSlot.CHEST,
            EquipmentSlot.LEGS,
            EquipmentSlot.FEET,
            EquipmentSlot.MAINHAND,
            EquipmentSlot.OFFHAND
    };

    private static final int BODYGUARD_SLOT_COUNT = BODYGUARD_SLOTS.length;
    private static final int PLAYER_INV_START = BODYGUARD_SLOT_COUNT;
    private static final int PLAYER_INV_END = PLAYER_INV_START + 27;
    private static final int PLAYER_HOTBAR_END = PLAYER_INV_END + 9;

    private final @Nullable BodyguardEntity bodyguard;

    // Constructor del lado cliente (lee el ID de entidad desde el buffer de red)
    public BodyguardMenu(int containerId, Inventory playerInventory, FriendlyByteBuf extraData) {
        this(containerId, playerInventory, resolveBodyguard(playerInventory.player, extraData.readVarInt()));
    }

    // Factoría del lado cliente para loaders que pasan el ID de entidad directamente (Fabric)
    public static BodyguardMenu fromEntityId(int containerId, Inventory playerInventory, int entityId) {
        return new BodyguardMenu(containerId, playerInventory, resolveBodyguard(playerInventory.player, entityId));
    }

    // Constructor del lado servidor
    public BodyguardMenu(int containerId, Inventory playerInventory, @Nullable BodyguardEntity bodyguard) {
        super(BodyguardServices.PLATFORM.getBodyguardMenuType(), containerId);
        this.bodyguard = bodyguard;

        if (bodyguard != null && !playerInventory.player.level().isClientSide()) {
            bodyguard.openGuiFor(playerInventory.player);
        }

        Container equipmentContainer = new BodyguardEquipmentContainer(bodyguard);

        // 4 ranuras de armadura (columna izquierda)
        for (int i = 0; i < 4; i++) {
            EquipmentSlot armorSlot = BODYGUARD_SLOTS[i];
            this.addSlot(new Slot(equipmentContainer, i, 8, 18 + i * 18, Slot.Section.EQUIPMENT) {
                @Override
                public int getMaxStackSize() {
                    return 1;
                }

                @Override
                public boolean mayPlace(@NotNull ItemStack stack) {
                    return isMatchingArmor(stack, armorSlot);
                }
            });
        }

        // Ranura de mano principal (armas / arco / ballesta / tridente / lanza)
        this.addSlot(new Slot(equipmentContainer, 4, 80, 18, Slot.Section.EQUIPMENT) {
            @Override
            public int getMaxStackSize() {
                return 1;
            }

            @Override
            public boolean mayPlace(@NotNull ItemStack stack) {
                return BodyguardWeaponHandler.isWeapon(stack);
            }
        });

        // Ranura de mano secundaria (escudo / tótem de inmortalidad)
        this.addSlot(new Slot(equipmentContainer, 5, 80, 36, Slot.Section.EQUIPMENT) {
            @Override
            public int getMaxStackSize() {
                return 1;
            }

            @Override
            public boolean mayPlace(@NotNull ItemStack stack) {
                return BodyguardWeaponHandler.isOffhandGear(stack);
            }
        });

        // Inventario estándar del jugador (3 filas + barra rápida)
        this.addStandardInventorySlots(playerInventory, 8, 109);
    }

    private static @Nullable BodyguardEntity resolveBodyguard(Player player, int entityId) {
        Entity entity = player.level().getEntity(entityId);
        return entity instanceof BodyguardEntity bg ? bg : null;
    }

    public @Nullable BodyguardEntity getBodyguard() {
        return this.bodyguard;
    }

    @Override
    public boolean clickMenuButton(@NotNull Player player, int buttonId) {
        if (this.bodyguard == null || !this.bodyguard.isAlive() || !this.bodyguard.isOwnedBy(player)) {
            return false;
        }

        BodyguardMode newMode = switch (buttonId) {
            case BUTTON_FOLLOW -> BodyguardMode.FOLLOW;
            case BUTTON_PATROL -> BodyguardMode.PATROL;
            case BUTTON_STAY -> BodyguardMode.STAY;
            case BUTTON_PASSIVE -> BodyguardMode.PASSIVE;
            default -> null;
        };

        if (newMode == null) {
            return false;
        }

        if (!player.level().isClientSide()) {
            this.bodyguard.setMode(newMode);
        }
        return true;
    }

    @Override
    public @NotNull ItemStack quickMoveStack(@NotNull Player player, int index) {
        Slot slot = this.slots.get(index);
        if (!slot.hasItem()) {
            return ItemStack.EMPTY;
        }

        ItemStack stack = slot.getItem();
        ItemStack copy = stack.copy();

        if (index < BODYGUARD_SLOT_COUNT) {
            // Desde el guardaespaldas hacia el inventario del jugador
            if (!this.moveItemStackTo(stack, PLAYER_INV_START, PLAYER_HOTBAR_END, true)) {
                return ItemStack.EMPTY;
            }
        } else {
            // Desde el jugador hacia la ranura correspondiente del guardaespaldas
            boolean moved = false;

            Equippable equippable = stack.get(DataComponents.EQUIPPABLE);
            if (equippable != null && equippable.slot().getType() == EquipmentSlot.Type.HUMANOID_ARMOR) {
                int targetSlot = switch (equippable.slot()) {
                    case HEAD -> 0;
                    case CHEST -> 1;
                    case LEGS -> 2;
                    case FEET -> 3;
                    default -> -1;
                };
                if (targetSlot >= 0 && !this.slots.get(targetSlot).hasItem()) {
                    moved = this.moveItemStackTo(stack, targetSlot, targetSlot + 1, false);
                }
            } else if (BodyguardWeaponHandler.isOffhandGear(stack) && !this.slots.get(5).hasItem()) {
                moved = this.moveItemStackTo(stack, 5, 6, false);
            } else if (BodyguardWeaponHandler.isWeapon(stack) && !this.slots.get(4).hasItem()) {
                moved = this.moveItemStackTo(stack, 4, 5, false);
            }

            if (!moved) {
                if (index < PLAYER_INV_END) {
                    if (!this.moveItemStackTo(stack, PLAYER_INV_END, PLAYER_HOTBAR_END, false)) {
                        return ItemStack.EMPTY;
                    }
                } else if (!this.moveItemStackTo(stack, PLAYER_INV_START, PLAYER_INV_END, false)) {
                    return ItemStack.EMPTY;
                }
            }
        }

        if (stack.isEmpty()) {
            slot.setByPlayer(ItemStack.EMPTY);
        } else {
            slot.setChanged();
        }

        if (stack.getCount() == copy.getCount()) {
            return ItemStack.EMPTY;
        }

        slot.onTake(player, stack);
        return copy;
    }

    @Override
    public void removed(@NotNull Player player) {
        super.removed(player);
        if (this.bodyguard != null && !player.level().isClientSide()) {
            this.bodyguard.closeGuiFor(player);
        }
    }

    @Override
    public boolean stillValid(@NotNull Player player) {
        return this.bodyguard != null
                && this.bodyguard.isAlive()
                && this.bodyguard.isOwnedBy(player)
                && this.bodyguard.distanceToSqr(player) <= 64.0D;
    }

    private static boolean isMatchingArmor(ItemStack stack, EquipmentSlot expectedSlot) {
        Equippable equippable = stack.get(DataComponents.EQUIPPABLE);
        return equippable != null && equippable.slot() == expectedSlot;
    }

    /**
     * Adaptador de Container directo sobre las ranuras de equipamiento del guardaespaldas.
     */
    private static class BodyguardEquipmentContainer implements Container {

        private final @Nullable BodyguardEntity bodyguard;

        private BodyguardEquipmentContainer(@Nullable BodyguardEntity bodyguard) {
            this.bodyguard = bodyguard;
        }

        @Override
        public int getContainerSize() {
            return BODYGUARD_SLOT_COUNT;
        }

        @Override
        public boolean isEmpty() {
            if (this.bodyguard == null) {
                return true;
            }
            for (EquipmentSlot slot : BODYGUARD_SLOTS) {
                if (!this.bodyguard.getItemBySlot(slot).isEmpty()) {
                    return false;
                }
            }
            return true;
        }

        @Override
        public @NotNull ItemStack getItem(int index) {
            if (this.bodyguard == null || index < 0 || index >= BODYGUARD_SLOT_COUNT) {
                return ItemStack.EMPTY;
            }
            return this.bodyguard.getItemBySlot(BODYGUARD_SLOTS[index]);
        }

        @Override
        public @NotNull ItemStack removeItem(int index, int count) {
            ItemStack current = getItem(index);
            if (current.isEmpty() || count <= 0) {
                return ItemStack.EMPTY;
            }
            ItemStack taken = current.split(count);
            if (current.isEmpty()) {
                setItem(index, ItemStack.EMPTY);
            } else {
                setChanged();
            }
            return taken;
        }

        @Override
        public @NotNull ItemStack removeItemNoUpdate(int index) {
            ItemStack current = getItem(index);
            if (this.bodyguard != null && index >= 0 && index < BODYGUARD_SLOT_COUNT) {
                this.bodyguard.setItemSlot(BODYGUARD_SLOTS[index], ItemStack.EMPTY);
            }
            return current;
        }

        @Override
        public void setItem(int index, @NotNull ItemStack stack) {
            if (this.bodyguard != null && index >= 0 && index < BODYGUARD_SLOT_COUNT) {
                this.bodyguard.setItemSlot(BODYGUARD_SLOTS[index], stack);
            }
        }

        @Override
        public int getMaxStackSize() {
            return 1;
        }

        @Override
        public void setChanged() {
        }

        @Override
        public boolean stillValid(@NotNull Player player) {
            return this.bodyguard != null && this.bodyguard.isAlive() && this.bodyguard.isOwnedBy(player);
        }

        @Override
        public void clearContent() {
            if (this.bodyguard == null) {
                return;
            }
            for (EquipmentSlot slot : BODYGUARD_SLOTS) {
                this.bodyguard.setItemSlot(slot, ItemStack.EMPTY);
            }
        }
    }
}

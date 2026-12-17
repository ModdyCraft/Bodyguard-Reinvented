package org.moddy.bodyguard.client.screen;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.social.EntityPortraitWidget;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Inventory;
import org.jetbrains.annotations.NotNull;
import org.moddy.bodyguard.entity.BodyguardEntity;
import org.moddy.bodyguard.entity.BodyguardMode;
import org.moddy.bodyguard.menu.BodyguardMenu;

public class BodyguardScreen extends AbstractContainerScreen<BodyguardMenu> {

    private static final int PANEL_BG = 0xFFC6C6C6;
    private static final int BORDER_OUTER = 0xFF000000;
    private static final int BORDER_LIGHT = 0xFFFFFFFF;
    private static final int BORDER_DARK = 0xFF555555;
    private static final int SLOT_BG = 0xFF8B8B8B;
    private static final int SLOT_DARK = 0xFF373737;
    private static final int PORTRAIT_BG = 0xFF1A1D24;
    private static final int TEXT_DARK = 0xFF404040;
    private static final int HINT_COLOR = 0xFF6B6B6B;

    private Button followBtn;
    private Button patrolBtn;
    private Button stayBtn;
    private Button passiveBtn;

    public BodyguardScreen(BodyguardMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title, 176, 191);
        this.titleLabelX = 8;
        this.titleLabelY = 6;
        this.inventoryLabelX = 8;
        this.inventoryLabelY = 98;
    }

    @Override
    protected void init() {
        super.init();
        int x = this.leftPos + 102;
        int w = 66;
        int h = 13;

        this.followBtn = this.addRenderableWidget(
                Button.builder(Component.translatable("gui.bodyguard.mode.follow"), b -> selectMode(BodyguardMenu.BUTTON_FOLLOW))
                        .bounds(x, this.topPos + 45, w, h)
                        .build()
        );
        this.patrolBtn = this.addRenderableWidget(
                Button.builder(Component.translatable("gui.bodyguard.mode.patrol"), b -> selectMode(BodyguardMenu.BUTTON_PATROL))
                        .bounds(x, this.topPos + 59, w, h)
                        .build()
        );
        this.stayBtn = this.addRenderableWidget(
                Button.builder(Component.translatable("gui.bodyguard.mode.stay"), b -> selectMode(BodyguardMenu.BUTTON_STAY))
                        .bounds(x, this.topPos + 73, w, h)
                        .build()
        );
        this.passiveBtn = this.addRenderableWidget(
                Button.builder(Component.translatable("gui.bodyguard.mode.passive"), b -> selectMode(BodyguardMenu.BUTTON_PASSIVE))
                        .bounds(x, this.topPos + 87, w, h)
                        .build()
        );

        updateButtonStates();
    }

    private void selectMode(int buttonId) {
        if (this.minecraft != null && this.minecraft.gameMode != null) {
            this.minecraft.gameMode.handleInventoryButtonClick(this.menu.containerId, buttonId);
        }
    }

    private void updateButtonStates() {
        BodyguardEntity bodyguard = this.menu.getBodyguard();
        if (bodyguard == null) {
            return;
        }
        BodyguardMode current = bodyguard.getMode();
        this.followBtn.active = current != BodyguardMode.FOLLOW;
        this.patrolBtn.active = current != BodyguardMode.PATROL;
        this.stayBtn.active = current != BodyguardMode.STAY;
        this.passiveBtn.active = current != BodyguardMode.PASSIVE;
    }

    @Override
    public void containerTick() {
        super.containerTick();
        updateButtonStates();
    }

    @Override
    public void extractBackground(@NotNull GuiGraphicsExtractor graphics) {
        super.extractBackground(graphics);
        int x = this.leftPos;
        int y = this.topPos;

        // Panel principal estilo Minecraft con bisel 3D
        drawBeveledPanel(graphics, x, y, this.imageWidth, this.imageHeight);

        // 4 ranuras de armadura + 2 de manos del guardaespaldas
        String[] slotHints = {"H", "C", "L", "B"};
        for (int i = 0; i < 4; i++) {
            drawSlotBox(graphics, x + 7, y + 17 + i * 18);
            if (!this.menu.getSlot(i).hasItem()) {
                graphics.centeredText(this.font, slotHints[i], x + 16, y + 22 + i * 18, HINT_COLOR);
            }
        }
        drawSlotBox(graphics, x + 79, y + 17);
        if (!this.menu.getSlot(4).hasItem()) {
            graphics.centeredText(this.font, "W", x + 88, y + 22, HINT_COLOR);
        }
        drawSlotBox(graphics, x + 79, y + 35);
        if (!this.menu.getSlot(5).hasItem()) {
            graphics.centeredText(this.font, "S", x + 88, y + 40, HINT_COLOR);
        }

        // Ranuras del inventario del jugador (3x9 + hotbar)
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                drawSlotBox(graphics, x + 7 + col * 18, y + 108 + row * 18);
            }
        }
        for (int col = 0; col < 9; col++) {
            drawSlotBox(graphics, x + 7 + col * 18, y + 166);
        }

        // Marco del retrato 3D del guardaespaldas
        drawRecessedBox(graphics, x + 27, y + 17, 50, 72, PORTRAIT_BG);

        BodyguardEntity bodyguard = this.menu.getBodyguard();
        if (bodyguard != null) {
            EntityPortraitWidget.extractEntityInInventoryFollowsMouse(
                    graphics,
                    x + 28,
                    y + 18,
                    x + 76,
                    y + 88,
                    28.0F,
                    0.0625F,
                    bodyguard
            );

            // Barra de salud dinámica
            drawHealthBar(graphics, x + 102, y + 18, 66, 11, bodyguard);

            // Resumen compacto de ataque y armadura
            double atk = bodyguard.getAttributeValue(Attributes.ATTACK_DAMAGE);
            double arm = bodyguard.getAttributeValue(Attributes.ARMOR);
            String statsLine = String.format("ATK %.0f  ARM %.0f", atk, arm);
            graphics.text(this.font, statsLine, x + 102, y + 33, TEXT_DARK, false);
        }
    }

    private void drawHealthBar(GuiGraphicsExtractor graphics, int x, int y, int width, int height, BodyguardEntity bodyguard) {
        float hp = bodyguard.getHealth();
        float maxHp = Math.max(1.0F, bodyguard.getMaxHealth());
        float ratio = Math.clamp(hp / maxHp, 0.0F, 1.0F);

        drawRecessedBox(graphics, x, y, width, height, 0xFF2B2B2B);

        int barColor;
        if (ratio > 0.6F) {
            barColor = 0xFF3CB34A;
        } else if (ratio > 0.3F) {
            barColor = 0xFFE0A82E;
        } else {
            barColor = 0xFFD93838;
        }

        int fillWidth = Math.round((width - 2) * ratio);
        if (fillWidth > 0) {
            graphics.fill(x + 1, y + 1, x + 1 + fillWidth, y + height - 1, barColor);
        }

        String hpText = String.format("%.0f/%.0f", hp, maxHp);
        graphics.centeredText(this.font, hpText, x + width / 2, y + 2, 0xFFFFFFFF);
    }

    private static void drawBeveledPanel(GuiGraphicsExtractor graphics, int x, int y, int w, int h) {
        graphics.fill(x, y, x + w, y + h, BORDER_OUTER);
        graphics.fill(x + 1, y + 1, x + w - 1, y + h - 1, PANEL_BG);
        // Brillo superior e izquierdo
        graphics.fill(x + 1, y + 1, x + w - 2, y + 3, BORDER_LIGHT);
        graphics.fill(x + 1, y + 1, x + 3, y + h - 2, BORDER_LIGHT);
        // Sombra inferior y derecha
        graphics.fill(x + 2, y + h - 3, x + w - 1, y + h - 1, BORDER_DARK);
        graphics.fill(x + w - 3, y + 2, x + w - 1, y + h - 1, BORDER_DARK);
    }

    private static void drawSlotBox(GuiGraphicsExtractor graphics, int x, int y) {
        drawRecessedBox(graphics, x, y, 18, 18, SLOT_BG);
    }

    private static void drawRecessedBox(GuiGraphicsExtractor graphics, int x, int y, int w, int h, int bgColor) {
        graphics.fill(x, y, x + w - 1, y + 1, SLOT_DARK);
        graphics.fill(x, y, x + 1, y + h - 1, SLOT_DARK);
        graphics.fill(x + 1, y + h - 1, x + w, y + h, BORDER_LIGHT);
        graphics.fill(x + w - 1, y + 1, x + w, y + h, BORDER_LIGHT);
        graphics.fill(x + 1, y + 1, x + w - 1, y + h - 1, bgColor);
    }
}

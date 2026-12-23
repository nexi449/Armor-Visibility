package com.example.armorvisibility.compat;

import com.example.armorvisibility.ArmorConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EquipmentSlot;

import java.time.Duration;
import java.util.Locale;
import java.util.function.Consumer;

public final class TrimSettingsScreen extends Screen {
    private final Screen parent;

    private int previewX;
    private int previewY;
    private int previewWidth;
    private int previewHeight;
    private int settingsX;
    private int settingsWidth;
    private int rowStartY;
    private int rowSpacing;
    private boolean sideBySide;

    public TrimSettingsScreen(Screen parent) {
        super(Component.translatable("armorvisibility.trims.title"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        super.init();
        sideBySide = width >= 520;
        if (sideBySide) {
            int contentWidth = Math.min(600, width - 32);
            previewWidth = Math.min(230, Math.round(contentWidth * 0.4F));
            previewHeight = Math.min(260, height - 90);
            int contentX = (width - contentWidth) / 2;
            previewX = contentX;
            settingsX = previewX + previewWidth + 16;
            settingsWidth = contentWidth - previewWidth - 16;
            previewY = Math.max(40, (height - previewHeight) / 2);
            rowSpacing = Math.min(36, Math.max(28, (height - 80) / 4));
            rowStartY = Math.max(68, (height - rowSpacing * 4) / 2);
        } else {
            previewWidth = Math.min(220, width - 32);
            previewHeight = Math.max(60, Math.min(150, height - 230));
            previewX = (width - previewWidth) / 2;
            previewY = 38;
            settingsX = 16;
            settingsWidth = width - 32;
            rowStartY = previewY + previewHeight + 8;
            int availableHeight = Math.max(80, height - 28 - 8 - rowStartY - 20);
            rowSpacing = Math.min(28, Math.max(22, availableHeight / 3));
        }

        int toggleWidth = Math.min(124, settingsWidth * 45 / 100);
        int opacityWidth = Math.max(1, settingsWidth - toggleWidth - 4);
        for (ArmorConfig.ArmorPart part : ArmorConfig.ArmorPart.values()) {
            int y = rowStartY + part.ordinal() * rowSpacing;
            EquipmentSlot slot = part.getSlot();
            Button toggle = Button.builder(trimToggleText(part), button -> {
                ArmorConfig.INSTANCE.setShowTrim(slot, !ArmorConfig.INSTANCE.shouldShowTrim(slot));
                rebuildWidgets();
            })
                    .bounds(settingsX, y, toggleWidth, 20).build();
            toggle.setTooltip(Tooltip.create(Component.translatable(
                    "armorvisibility.trims.toggle.tooltip",
                    Component.translatable("armorvisibility.setting." + part.name().toLowerCase(Locale.ROOT)))));
            toggle.setTooltipDelay(Duration.ofMillis(250));
            addRenderableWidget(toggle);

            addRenderableWidget(new TrimOpacitySlider(settingsX + toggleWidth + 4, y, opacityWidth,
                    Component.translatable("armorvisibility.setting." + part.name().toLowerCase(Locale.ROOT)),
                    ArmorConfig.INSTANCE.getTrimOpacity(slot),
                    opacity -> ArmorConfig.INSTANCE.setTrimOpacity(slot, opacity)));
        }

        int doneWidth = Math.min(200, Math.max(0, width - 32));
        Button done = Button.builder(CommonComponents.GUI_DONE, button -> onClose())
                .bounds((width - doneWidth) / 2, height - 28, doneWidth, 20).build();
        done.setTooltip(Tooltip.create(Component.translatable("armorvisibility.tooltip.done")));
        addRenderableWidget(done);
    }

    private Component trimToggleText(ArmorConfig.ArmorPart part) {
        EquipmentSlot slot = part.getSlot();
        return Component.translatable(
                "armorvisibility.trims.toggle",
                Component.translatable("armorvisibility.setting." + part.name().toLowerCase(Locale.ROOT)),
                Component.translatable(ArmorConfig.INSTANCE.shouldShowTrim(slot)
                        ? "armorvisibility.state.on" : "armorvisibility.state.off"));
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        super.extractRenderState(graphics, mouseX, mouseY, delta);
        graphics.centeredText(font, title, width / 2, 18, 0xFFFFFF);
        int panelBottom = previewY + previewHeight;
        int panelRight = previewX + previewWidth;
        graphics.fill(previewX, previewY, panelRight, panelBottom, 0xCC202020);
        graphics.fill(previewX, previewY, panelRight, previewY + 1, 0xFFC0C0C0);
        graphics.fill(previewX, panelBottom - 1, panelRight, panelBottom, 0xFFC0C0C0);
        graphics.fill(previewX, previewY, previewX + 1, panelBottom, 0xFFC0C0C0);
        graphics.fill(panelRight - 1, previewY, panelRight, panelBottom, 0xFFC0C0C0);
        graphics.centeredText(font, Component.translatable("armorvisibility.trims.preview"),
                previewX + previewWidth / 2, previewY + 6, 0xFFFFFF);

        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player != null && previewHeight > 54) {
            int entitySize = Math.round(Math.min(previewWidth, previewHeight - 24) * 0.42F);
            InventoryScreen.extractEntityInInventoryFollowsMouse(graphics, previewX + 1, previewY + 18,
                    panelRight - 1, panelBottom - 1, entitySize, 0.0F, mouseX, mouseY, minecraft.player);
        } else {
            graphics.centeredText(font, Component.translatable("armorvisibility.trims.preview.no_player"),
                    previewX + previewWidth / 2, previewY + previewHeight / 2, 0xFFB8B8B8);
        }
        if (sideBySide || previewHeight >= 105) {
            graphics.centeredText(font, Component.translatable("armorvisibility.trims.preview.hint"),
                    previewX + previewWidth / 2, panelBottom + 5, 0xFFB8B8B8);
        }
    }

    private static void showScreen(Screen screen) {
        try {
            java.lang.reflect.Method method;
            try {
                method = Minecraft.class.getMethod("setScreenAndShow", Screen.class);
            } catch (NoSuchMethodException ignored) {
                method = Minecraft.class.getMethod("setScreen", Screen.class);
            }
            method.invoke(Minecraft.getInstance(), screen);
        } catch (ReflectiveOperationException exception) {
            throw new IllegalStateException("Unable to open Armor Visibility screen", exception);
        }
    }

    @Override
    public void removed() {
        ArmorConfig.INSTANCE.save();
        super.removed();
    }

    @Override
    public void onClose() {
        showScreen(parent);
    }

    private final class TrimOpacitySlider extends AbstractSliderButton {
        private final Consumer<Float> setter;

        private TrimOpacitySlider(int x, int y, int width, Component pieceName,
                                  float opacity, Consumer<Float> setter) {
            super(x, y, width, 20, Component.empty(), opacity);
            this.setter = setter;
            updateMessage();
            setTooltip(Tooltip.create(Component.translatable("armorvisibility.trims.opacity.tooltip", pieceName)));
            setTooltipDelay(Duration.ofMillis(250));
        }

        @Override
        protected void updateMessage() {
            setMessage(Component.translatable("armorvisibility.trims.opacity", Math.round(value * 100.0)));
        }

        @Override
        protected void applyValue() {
            setter.accept((float) value);
        }

        @Override
        public void updateWidgetNarration(NarrationElementOutput output) {
            defaultButtonNarrationText(output);
        }
    }
}

package com.example.armorvisibility.compat;

import com.example.armorvisibility.ArmorConfig;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.client.gui.tooltip.Tooltip;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.SliderWidget;
import net.minecraft.client.input.MouseInput;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.screen.ScreenTexts;
import net.minecraft.text.Text;

import java.time.Duration;
import java.util.Locale;
import java.util.function.Consumer;

@Environment(EnvType.CLIENT)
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
        super(Text.translatable("armorvisibility.trims.title"));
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
            ButtonWidget toggleButton = ButtonWidget.builder(trimToggleText(part), button -> {
                ArmorConfig.INSTANCE.setShowTrim(slot, !ArmorConfig.INSTANCE.shouldShowTrim(slot));
                button.setMessage(trimToggleText(part));
            }).dimensions(settingsX, y, toggleWidth, 20).build();
            toggleButton.setTooltip(Tooltip.of(Text.translatable(
                    "armorvisibility.trims.toggle.tooltip",
                    Text.translatable("armorvisibility.setting." + part.name().toLowerCase(Locale.ROOT))
            )));
            toggleButton.setTooltipDelay(Duration.ofMillis(250));
            addDrawableChild(toggleButton);

            addDrawableChild(new TrimOpacitySlider(
                    settingsX + toggleWidth + 4,
                    y,
                    opacityWidth,
                    Text.translatable("armorvisibility.setting." + part.name().toLowerCase(Locale.ROOT)),
                    ArmorConfig.INSTANCE.getTrimOpacity(slot),
                    opacity -> ArmorConfig.INSTANCE.setTrimOpacity(slot, opacity)
            ));
        }

        int doneWidth = Math.min(200, Math.max(0, width - 32));
        ButtonWidget doneButton = ButtonWidget.builder(ScreenTexts.DONE, button -> close())
                .dimensions((width - doneWidth) / 2, height - 28, doneWidth, 20)
                .build();
        doneButton.setTooltip(Tooltip.of(Text.translatable("armorvisibility.tooltip.done")));
        addDrawableChild(doneButton);
    }

    private Text trimToggleText(ArmorConfig.ArmorPart part) {
        return Text.translatable(
                "armorvisibility.trims.toggle",
                Text.translatable("armorvisibility.setting." + part.name().toLowerCase(Locale.ROOT)),
                Text.translatable(ArmorConfig.INSTANCE.shouldShowTrim(part.getSlot())
                        ? "armorvisibility.state.on"
                        : "armorvisibility.state.off")
        );
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(textRenderer, title, width / 2, 18, 0xFFFFFF);

        int panelBottom = previewY + previewHeight;
        int panelRight = previewX + previewWidth;
        context.fill(previewX, previewY, panelRight, panelBottom, 0xCC202020);
        context.fill(previewX, previewY, panelRight, previewY + 1, 0xFFC0C0C0);
        context.fill(previewX, panelBottom - 1, panelRight, panelBottom, 0xFFC0C0C0);
        context.fill(previewX, previewY, previewX + 1, panelBottom, 0xFFC0C0C0);
        context.fill(panelRight - 1, previewY, panelRight, panelBottom, 0xFFC0C0C0);
        context.drawCenteredTextWithShadow(textRenderer,
                Text.translatable("armorvisibility.trims.preview"),
                previewX + previewWidth / 2, previewY + 6, 0xFFFFFF);

        if (client != null && client.player != null && previewHeight > 54) {
            int entitySize = Math.round(Math.min(previewWidth, previewHeight - 24) * 0.42F);
            int entityLeft = previewX + 1;
            int entityTop = previewY + 18;
            int entityRight = panelRight - 1;
            int entityBottom = panelBottom - 1;
            InventoryScreen.drawEntity(context, entityLeft, entityTop, entityRight, entityBottom,
                    entitySize, 0.0F, mouseX, mouseY, client.player);
        } else {
            context.drawCenteredTextWithShadow(textRenderer,
                    Text.translatable("armorvisibility.trims.preview.no_player"),
                    previewX + previewWidth / 2, previewY + previewHeight / 2, 0xFFB8B8B8);
        }

        if (sideBySide || previewHeight >= 105) {
            context.drawCenteredTextWithShadow(textRenderer,
                    Text.translatable("armorvisibility.trims.preview.hint"),
                    previewX + previewWidth / 2, panelBottom + 5, 0xFFB8B8B8);
        }
    }

    @Override
    public void removed() {
        ArmorConfig.INSTANCE.save();
        super.removed();
    }

    @Override
    public void close() {
        if (client != null) {
            client.setScreen(parent);
        }
    }

    private static final class TrimOpacitySlider extends SliderWidget {
        private final Consumer<Float> setter;

        private TrimOpacitySlider(int x, int y, int width, Text pieceName,
                                  float opacity, Consumer<Float> setter) {
            super(x, y, width, 20, Text.empty(), opacity);
            this.setter = setter;
            updateMessage();
            setTooltip(Tooltip.of(Text.translatable("armorvisibility.trims.opacity.tooltip", pieceName)));
            setTooltipDelay(Duration.ofMillis(250));
        }

        @Override
        protected void updateMessage() {
            setMessage(Text.translatable("armorvisibility.trims.opacity", Math.round(value * 100.0)));
        }

        @Override
        protected void applyValue() {
            setter.accept((float) value);
        }

        @Override
        protected boolean isValidClickButton(MouseInput input) {
            return input.button() == 0;
        }
    }
}

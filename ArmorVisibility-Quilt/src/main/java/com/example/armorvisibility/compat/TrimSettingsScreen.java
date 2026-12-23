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
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.screen.ScreenTexts;
import net.minecraft.text.Text;

import java.time.Duration;
import java.util.Locale;
import java.util.function.Consumer;

@Environment(EnvType.CLIENT)
public final class TrimSettingsScreen extends Screen {
    private final Screen parent;

    public TrimSettingsScreen(Screen parent) {
        super(Text.translatable("armorvisibility.trims.title"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        super.init();
        int contentWidth = Math.min(520, width - 32);
        int x = (width - contentWidth) / 2;
        int previewWidth = Math.min(200, contentWidth * 2 / 5);
        int previewHeight = Math.min(220, height - 90);
        int controlsX = x + previewWidth + 16;
        int controlsWidth = contentWidth - previewWidth - 16;
        int startY = Math.max(70, (height - 150) / 2);
        int toggleWidth = Math.min(122, controlsWidth * 45 / 100);
        int sliderWidth = Math.max(1, controlsWidth - toggleWidth - 4);

        for (ArmorConfig.ArmorPart part : ArmorConfig.ArmorPart.values()) {
            EquipmentSlot slot = part.getSlot();
            String key = "armorvisibility.setting." + part.name().toLowerCase(Locale.ROOT);
            int y = startY + part.ordinal() * 34;
            ButtonWidget toggle = ButtonWidget.builder(trimToggleText(key, slot), button -> {
                ArmorConfig.INSTANCE.setShowTrim(slot, !ArmorConfig.INSTANCE.shouldShowTrim(slot));
                button.setMessage(trimToggleText(key, slot));
            }).dimensions(controlsX, y, toggleWidth, 20).build();
            toggle.setTooltip(Tooltip.of(Text.translatable("armorvisibility.trims.toggle.tooltip",
                    Text.translatable(key))));
            toggle.setTooltipDelay(Duration.ofMillis(250));
            addDrawableChild(toggle);
            addDrawableChild(new TrimOpacitySlider(controlsX + toggleWidth + 4, y, sliderWidth,
                    Text.translatable(key), ArmorConfig.INSTANCE.getTrimOpacity(slot),
                    opacity -> ArmorConfig.INSTANCE.setTrimOpacity(slot, opacity)));
        }

        int doneWidth = Math.min(200, width - 32);
        ButtonWidget done = ButtonWidget.builder(ScreenTexts.DONE, button -> close())
                .dimensions((width - doneWidth) / 2, height - 28, doneWidth, 20).build();
        done.setTooltip(Tooltip.of(Text.translatable("armorvisibility.tooltip.done")));
        addDrawableChild(done);
    }

    private Text trimToggleText(String partKey, EquipmentSlot slot) {
        return Text.translatable("armorvisibility.trims.toggle", Text.translatable(partKey),
                Text.translatable(ArmorConfig.INSTANCE.shouldShowTrim(slot)
                        ? "armorvisibility.state.on" : "armorvisibility.state.off"));
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(textRenderer, title, width / 2, 18, 0xFFFFFF);
        int panelWidth = Math.min(200, Math.min(520, width - 32) * 2 / 5);
        int panelHeight = Math.min(220, height - 90);
        int panelX = (width - Math.min(520, width - 32)) / 2;
        int panelY = Math.max(42, (height - panelHeight) / 2);
        context.fill(panelX, panelY, panelX + panelWidth, panelY + panelHeight, 0xCC202020);
        context.drawCenteredTextWithShadow(textRenderer, Text.translatable("armorvisibility.trims.preview"),
                panelX + panelWidth / 2, panelY + 6, 0xFFFFFF);
        if (client != null && client.player != null && panelHeight > 54) {
            int size = Math.round(Math.min(panelWidth, panelHeight - 24) * 0.42F);
            InventoryScreen.drawEntity(context, panelX + 1, panelY + 18, panelX + panelWidth - 1,
                    panelY + panelHeight - 1, size, 0.0F, mouseX, mouseY, client.player);
        } else {
            context.drawCenteredTextWithShadow(textRenderer,
                    Text.translatable("armorvisibility.trims.preview.no_player"),
                    panelX + panelWidth / 2, panelY + panelHeight / 2, 0xFFB8B8B8);
        }
        context.drawCenteredTextWithShadow(textRenderer, Text.translatable("armorvisibility.trims.preview.hint"),
                panelX + panelWidth / 2, panelY + panelHeight + 5, 0xFFB8B8B8);
    }

    @Override
    public void removed() {
        ArmorConfig.INSTANCE.save();
        super.removed();
    }

    @Override
    public void close() {
        if (client != null) client.setScreen(parent);
    }

    private static final class TrimOpacitySlider extends SliderWidget {
        private final Consumer<Float> setter;

        private TrimOpacitySlider(int x, int y, int width, Text pieceName, float opacity,
                                  Consumer<Float> setter) {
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
    }
}

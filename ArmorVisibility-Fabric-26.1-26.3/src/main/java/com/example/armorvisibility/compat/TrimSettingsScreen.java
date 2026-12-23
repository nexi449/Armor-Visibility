package com.example.armorvisibility.compat;

import com.example.armorvisibility.ArmorConfig;
import com.example.armorvisibility.ArmorClient;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EquipmentSlot;

import java.time.Duration;
import java.util.Locale;
import java.util.function.Consumer;

@Environment(EnvType.CLIENT)
public final class TrimSettingsScreen extends Screen {
    private final Screen parent;

    public TrimSettingsScreen(Screen parent) {
        super(Component.translatable("armorvisibility.trims.title"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        super.init();
        int contentWidth = Math.min(600, width - 32);
        int x = (width - contentWidth) / 2;
        int previewWidth = Math.min(230, Math.round(contentWidth * 0.4F));
        int previewHeight = Math.min(260, height - 90);
        int controlsX = x + previewWidth + 16;
        int controlsWidth = contentWidth - previewWidth - 16;
        int startY = Math.max(68, (height - 150) / 2);
        int toggleWidth = Math.min(124, controlsWidth * 45 / 100);
        int sliderWidth = Math.max(1, controlsWidth - toggleWidth - 4);
        for (ArmorConfig.ArmorPart part : ArmorConfig.ArmorPart.values()) {
            EquipmentSlot slot = part.getSlot();
            String key = "armorvisibility.setting." + part.name().toLowerCase(Locale.ROOT);
            int y = startY + part.ordinal() * 36;
            Button toggle = Button.builder(trimText(key, slot), button -> {
                ArmorConfig.INSTANCE.setShowTrim(slot, !ArmorConfig.INSTANCE.shouldShowTrim(slot));
                rebuildWidgets();
            }).bounds(controlsX, y, toggleWidth, 20).build();
            toggle.setTooltip(Tooltip.create(Component.translatable("armorvisibility.trims.toggle.tooltip",
                    Component.translatable(key))));
            toggle.setTooltipDelay(Duration.ofMillis(250));
            addRenderableWidget(toggle);
            addRenderableWidget(new TrimOpacitySlider(controlsX + toggleWidth + 4, y, sliderWidth,
                    Component.translatable(key), ArmorConfig.INSTANCE.getTrimOpacity(slot),
                    opacity -> ArmorConfig.INSTANCE.setTrimOpacity(slot, opacity)));
        }
        Button done = Button.builder(Component.translatable("gui.done"),
                button -> ArmorClient.showScreen(Minecraft.getInstance(), parent))
                .bounds((width - 200) / 2, height - 28, 200, 20).build();
        done.setTooltip(Tooltip.create(Component.translatable("armorvisibility.tooltip.done")));
        addRenderableWidget(done);
    }

    private Component trimText(String partKey, EquipmentSlot slot) {
        return Component.translatable("armorvisibility.trims.toggle", Component.translatable(partKey),
                Component.translatable(ArmorConfig.INSTANCE.shouldShowTrim(slot)
                        ? "armorvisibility.state.on" : "armorvisibility.state.off"));
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor context, int mouseX, int mouseY, float delta) {
        super.extractRenderState(context, mouseX, mouseY, delta);
        context.centeredText(font, title, width / 2, 18, 0xFFFFFF);
        int contentWidth = Math.min(600, width - 32);
        int previewWidth = Math.min(230, Math.round(contentWidth * 0.4F));
        int panelHeight = Math.min(260, height - 90);
        int panelX = (width - contentWidth) / 2;
        int panelY = Math.max(40, (height - panelHeight) / 2);
        context.fill(panelX, panelY, panelX + previewWidth, panelY + panelHeight, 0xCC202020);
        context.centeredText(font, Component.translatable("armorvisibility.trims.preview"),
                panelX + previewWidth / 2, panelY + 6, 0xFFFFFF);
        if (Minecraft.getInstance().player != null && panelHeight > 54) {
            InventoryScreen.extractEntityInInventoryFollowsMouse(context, panelX + 1, panelY + 18,
                    panelX + previewWidth - 1, panelY + panelHeight - 1,
                    Math.round(Math.min(previewWidth, panelHeight - 24) * 0.42F), 0.0F,
                    mouseX, mouseY, Minecraft.getInstance().player);
        } else {
            context.centeredText(font, Component.translatable("armorvisibility.trims.preview.no_player"),
                    panelX + previewWidth / 2, panelY + panelHeight / 2, 0xFFB8B8B8);
        }
        context.centeredText(font, Component.translatable("armorvisibility.trims.preview.hint"),
                panelX + previewWidth / 2, panelY + panelHeight + 5, 0xFFB8B8B8);
    }

    private static final class TrimOpacitySlider extends AbstractSliderButton {
        private final Consumer<Float> setter;

        private TrimOpacitySlider(int x, int y, int width, Component pieceName, float opacity,
                                  Consumer<Float> setter) {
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

    }
}

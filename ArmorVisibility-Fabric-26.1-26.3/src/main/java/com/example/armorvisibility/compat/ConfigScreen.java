package com.example.armorvisibility.compat;

import com.example.armorvisibility.ArmorConfig;
import com.example.armorvisibility.ArmorClient;
import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.input.MouseButtonInfo;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EquipmentSlot;

import java.time.Duration;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;

@Environment(EnvType.CLIENT)
public class ConfigScreen extends Screen {
    private static final net.minecraft.resources.Identifier NO_PRESET_ICON = net.minecraft.resources.Identifier.fromNamespaceAndPath("armorvisibility", "textures/gui/nopreset.png");
    private static final net.minecraft.resources.Identifier PRESET_SET_ICON = net.minecraft.resources.Identifier.fromNamespaceAndPath("armorvisibility", "textures/gui/presetset.png");
    private final Screen parent;

    private int settingsX;
    private int settingsWidth;
    private int contentWidth;
    private int previewX;
    private int previewWidth;
    private int presetHeadingY;
    private int startY;
    private float layoutScale = 1.0F;
    private int controlHeight = 20;
    private int presetHeight = 30;
    private int presetY;
    private boolean showPreview;
    private boolean presetsBesidePreview;
    public ConfigScreen(Screen parent) {
        super(Component.translatable("armorvisibility.screen.title"));
        this.parent = parent;
        ArmorConfig.INSTANCE.load();
    }

    @Override
    protected void init() {
        super.init();

        contentWidth = Math.min(368, Math.max(0, width - 32));
        showPreview = contentWidth >= 280;
        settingsWidth = showPreview ? (contentWidth - 12) * 60 / 100 : contentWidth;
        settingsX = (width - contentWidth) / 2;
        previewX = settingsX + settingsWidth + 12;
        previewWidth = showPreview ? contentWidth - settingsWidth - 12 : 0;
        startY = Math.max(36, (height - 386) / 2);
        layoutScale = 1.0F;
        controlHeight = 20;
        presetHeight = 30;

        int toggleGap = 4;
        int toggleWidth = (settingsWidth - toggleGap) / 2;
        addToggleButton("armorvisibility.setting.cape", ArmorConfig.INSTANCE::shouldKeepCapeVisible,
                ArmorConfig.INSTANCE::setKeepCapeVisible, "armorvisibility.tooltip.cape", settingsX, startY, toggleWidth);
        addForceElytraToggle(settingsX + toggleWidth + toggleGap, startY, toggleWidth);

        addToggleButton("armorvisibility.setting.global_armor", ArmorConfig.INSTANCE::isArmorVisible,
                ArmorConfig.INSTANCE::setArmorVisible, "armorvisibility.tooltip.global_armor", settingsX, layoutY(24), toggleWidth);
        addToggleButton("armorvisibility.setting.player_only", ArmorConfig.INSTANCE::isPlayerOnly,
                ArmorConfig.INSTANCE::setPlayerOnly, "armorvisibility.tooltip.player_only",
                settingsX + toggleWidth + toggleGap, layoutY(24), toggleWidth);

        addArmorControls("armorvisibility.setting.helmet", ArmorConfig.ArmorPart.HELMET, layoutY(48));
        addToggleButton("armorvisibility.setting.affect_skulls", ArmorConfig.INSTANCE::shouldAffectSkulls,
                ArmorConfig.INSTANCE::setAffectSkulls, "armorvisibility.tooltip.affect_skulls", settingsX, layoutY(72), settingsWidth);
        addArmorControls("armorvisibility.setting.chestplate", ArmorConfig.ArmorPart.CHESTPLATE, layoutY(96));
        addOpacitySlider("armorvisibility.setting.elytra", ArmorConfig.INSTANCE.getElytraOpacity(),
                ArmorConfig.INSTANCE::setElytraOpacity, settingsWidth, layoutY(120));
        addArmorControls("armorvisibility.setting.leggings", ArmorConfig.ArmorPart.LEGGINGS, layoutY(144));
        addArmorControls("armorvisibility.setting.boots", ArmorConfig.ArmorPart.BOOTS, layoutY(168));

        addOpacitySlider("armorvisibility.setting.offhand", ArmorConfig.INSTANCE.getOffhandOpacity(),
                ArmorConfig.INSTANCE::setOffhandOpacity, settingsWidth, layoutY(192));
        addToggleButton("armorvisibility.setting.apply_to_others", ArmorConfig.INSTANCE::shouldHideForOtherPlayers,
                ArmorConfig.INSTANCE::setHideForOtherPlayers, "armorvisibility.tooltip.apply_to_others",
                settingsX, layoutY(216), Math.max(1, settingsWidth - Math.min(88, settingsWidth / 3) - 4));
        addTrimsButton(settingsX + Math.max(1, settingsWidth - Math.min(88, settingsWidth / 3)), layoutY(216),
                Math.min(88, Math.max(1, settingsWidth / 3)));
        int panelBottom = previewPanelBottom();
        presetsBesidePreview = showPreview && previewWidth >= 80 && panelBottom - startY >= 120;
        if (presetsBesidePreview) {
            presetHeadingY = startY + 8;
            addPresetsBesidePreview();
        } else {
            int presetsY = Math.max(0, Math.min(layoutY(280), height - 64));
            presetHeadingY = presetsY - 12;
            addPresets(presetsY);
        }

        int doneWidth = Math.min(200, Math.max(0, width - 32));
        Button done = Button.builder(Component.translatable("gui.done"),
                        button -> ArmorClient.showScreen(Minecraft.getInstance(), parent))
                .bounds((width - doneWidth) / 2, height - 28, doneWidth, 20).build();
        done.setTooltip(Tooltip.create(Component.translatable("armorvisibility.tooltip.done")));
        addRenderableWidget(done);
    }

    private void addPresetsBesidePreview() {
        int size = 16;
        int gap = 2;
        int x = previewX + 6;
        int y = startY + 8;
        for (int index = 0; index < 5; index++) {
            addRenderableWidget(new PresetButton(index, x, y + index * (size + gap), size, size));
        }
    }

    private int previewPanelBottom() {
        return Math.min(height - 38, startY + Math.min(220, previewWidth + 24));
    }
    private String localizePresetDescription(String details) {
        return details
                .replace("Empty preset", Component.translatable("armorvisibility.preset.empty").getString())
                .replace("Click to save current settings", Component.translatable("armorvisibility.preset.save_hint").getString())
                .replace("Left-click to save current settings", Component.translatable("armorvisibility.preset.save_hint").getString())
                .replace("Armor", Component.translatable("armorvisibility.preset.armor").getString())
                .replace("Helmet", Component.translatable("armorvisibility.preset.helmet").getString())
                .replace("Chestplate", Component.translatable("armorvisibility.preset.chestplate").getString())
                .replace("Leggings", Component.translatable("armorvisibility.preset.leggings").getString())
                .replace("Boots", Component.translatable("armorvisibility.preset.boots").getString())
                .replace("Glint", Component.translatable("armorvisibility.preset.glint").getString())
                .replace("trim", Component.translatable("armorvisibility.preset.trim").getString())
                .replace("Offhand", Component.translatable("armorvisibility.preset.offhand").getString())
                .replace("Cape", Component.translatable("armorvisibility.preset.cape").getString())
                .replace("Force Elytra while gliding", Component.translatable("armorvisibility.preset.force_elytra").getString())
                .replace("Elytra", Component.translatable("armorvisibility.preset.elytra").getString())
                .replace("Player only", Component.translatable("armorvisibility.preset.player_only").getString())
                .replace("Others", Component.translatable("armorvisibility.preset.others").getString())
                .replace("Left-click to load", Component.translatable("armorvisibility.preset.load_hint").getString())
                .replace("Right-click to delete", Component.translatable("armorvisibility.preset.delete_hint").getString())
                .replace("ON", Component.translatable("armorvisibility.state.on").getString())
                .replace("OFF", Component.translatable("armorvisibility.state.off").getString());
    }
    private int layoutY(int offset) {
        return startY + Math.round(offset * layoutScale);
    }

    private void addArmorControls(String label, ArmorConfig.ArmorPart part, int y) {
        int glintWidth = Math.min(58, settingsWidth / 3);
        int gap = 4;
        int sliderWidth = Math.max(0, settingsWidth - glintWidth - gap);
        addOpacitySlider(label, ArmorConfig.INSTANCE.getArmorOpacity(part.getSlot()),
                opacity -> ArmorConfig.INSTANCE.setArmorOpacity(part.getSlot(), opacity),
                sliderWidth, y);

        Button glint = Button.builder(glintText(part.getSlot()), button -> {
            EquipmentSlot slot = part.getSlot();
            ArmorConfig.INSTANCE.setShowGlint(slot,
                    !ArmorConfig.INSTANCE.shouldShowGlint(slot));
            rebuildWidgets();
        }).bounds(settingsX + sliderWidth + gap, y, glintWidth, controlHeight).build();
        glint.setTooltip(Tooltip.create(Component.translatable("armorvisibility.tooltip.glint",
                Component.translatable(label))));
        addRenderableWidget(glint);
    }

    private void addPresets(int y) {
        int gap = 3;
        int cardWidth = Math.max(1, (contentWidth - gap * 4) / 5);
        for (int index = 0; index < 5; index++) {
            int x = settingsX + index * (cardWidth + gap);
            addRenderableWidget(new PresetButton(index, x, y, cardWidth, presetHeight));
        }
    }

    private void handlePresetClick(int index, int button) {
        boolean populated = ArmorConfig.INSTANCE.hasPreset(index);
        if (button == InputConstants.MOUSE_BUTTON_RIGHT && populated) {
            ArmorConfig.INSTANCE.deletePreset(index);
        } else if (button == InputConstants.MOUSE_BUTTON_LEFT && populated) {
            ArmorConfig.INSTANCE.applyPreset(index);
        } else if (button == InputConstants.MOUSE_BUTTON_LEFT) {
            ArmorConfig.INSTANCE.savePreset(index);
        }
        rebuildWidgets();
    }

    private void addOpacitySlider(String label, float opacity, Consumer<Float> setter, int sliderWidth, int y) {
        addRenderableWidget(new OpacitySlider(settingsX, y, sliderWidth, controlHeight, label, opacity, setter));
    }

    private void addToggleButton(String label, BooleanSupplier state, Consumer<Boolean> setter,
                                 String tooltipKey, int x, int y, int buttonWidth) {
        Button button = Button.builder(toggleText(label, state.getAsBoolean()), clicked -> {
            setter.accept(!state.getAsBoolean());
            rebuildWidgets();
        }).bounds(x, y, buttonWidth, controlHeight).build();
        button.setTooltip(Tooltip.create(Component.translatable(tooltipKey)));
        button.setTooltipDelay(Duration.ofMillis(250));
        addRenderableWidget(button);
    }

    private void addForceElytraToggle(int x, int y, int buttonWidth) {
        Button button = Button.builder(forceElytraText(), clicked -> {
            ArmorConfig.INSTANCE.setForceElytraVisibleWhileGliding(
                    !ArmorConfig.INSTANCE.shouldForceElytraVisibleWhileGliding());
            rebuildWidgets();
        }).bounds(x, y, buttonWidth, controlHeight).build();
        boolean enabled = ArmorConfig.INSTANCE.shouldForceElytraVisibleWhileGliding();
        button.setTooltip(Tooltip.create(Component.translatable(enabled
                ? "armorvisibility.tooltip.force_elytra.enabled"
                : "armorvisibility.tooltip.force_elytra.disabled")));
        button.setTooltipDelay(Duration.ofMillis(250));
        addRenderableWidget(button);
    }

    private Component forceElytraText() {
        return toggleText("armorvisibility.setting.force_elytra",
                ArmorConfig.INSTANCE.shouldForceElytraVisibleWhileGliding());
    }

    private void addTrimsButton(int x, int y, int buttonWidth) {
        Button button = Button.builder(Component.translatable("armorvisibility.trims.open"),
                clicked -> ArmorClient.showScreen(Minecraft.getInstance(), new TrimSettingsScreen(this)))
                .bounds(x, y, buttonWidth, controlHeight).build();
        button.setTooltip(Tooltip.create(Component.translatable("armorvisibility.tooltip.trims.open")));
        addRenderableWidget(button);
    }

    private Component toggleText(String label, boolean enabled) {
        return Component.translatable("armorvisibility.setting.toggle", Component.translatable(label), Component.translatable(enabled ? "armorvisibility.state.on" : "armorvisibility.state.off"));
    }

    private Component glintText(EquipmentSlot slot) {
        return Component.translatable("armorvisibility.setting.glint", Component.translatable(ArmorConfig.INSTANCE.shouldShowGlint(slot) ? "armorvisibility.state.on" : "armorvisibility.state.off"));
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor context, int mouseX, int mouseY, float delta) {
        renderArmorPreview(context, mouseX, mouseY, delta);
        super.extractRenderState(context, mouseX, mouseY, delta);
        context.centeredText(font, title, width / 2, 18, 0xFFFFFF);
        if (!presetsBesidePreview) {
            context.text(font, Component.translatable("armorvisibility.presets.title"), settingsX, presetHeadingY, 0xFFFFFF);
        }
    }

    private void renderArmorPreview(GuiGraphicsExtractor context, int mouseX, int mouseY, float delta) {
        if (!showPreview || Minecraft.getInstance().player == null || previewWidth < 80) {
            return;
        }

        int panelY = startY;
        int panelBottom = Math.min(height - 38, panelY + Math.min(220, previewWidth + 24));
        if (panelBottom - panelY < 70) {
            return;
        }

        int panelRight = previewX + previewWidth;
        context.fill(previewX, panelY, panelRight, panelBottom, 0xCC202020);
        context.fill(previewX, panelY, panelRight, panelY + 1, 0xFFC0C0C0);
        context.fill(previewX, panelBottom - 1, panelRight, panelBottom, 0xFFC0C0C0);
        context.fill(previewX, panelY, previewX + 1, panelBottom, 0xFFC0C0C0);
        context.fill(panelRight - 1, panelY, panelRight, panelBottom, 0xFFC0C0C0);
        context.centeredText(font, Component.translatable("armorvisibility.preview.title"), previewX + previewWidth / 2, panelY + 8,
                0xFFFFFF);
        InventoryScreen.extractEntityInInventoryFollowsMouse(context, previewX + 1, panelY + 1,
                panelRight - 1, panelBottom - 1, Math.round(Math.min(previewWidth,
                        panelBottom - panelY) * 0.42F), 0.0F, mouseX, mouseY, Minecraft.getInstance().player);
    }

    @Override
    public void removed() {
        ArmorConfig.INSTANCE.save();
        super.removed();
    }

    private final class PresetButton extends AbstractWidget {
        private final int index;

        private PresetButton(int index, int x, int y, int width, int height) {
            super(x, y, width, height, Component.empty());
            this.index = index;
            setTooltipDelay(Duration.ofMillis(250));
            updateDisplay();
        }

        private void updateDisplay() {
            boolean populated = ArmorConfig.INSTANCE.hasPreset(index);
            Component presetTitle = Component.translatable("armorvisibility.preset.title", index + 1);
            setMessage(getWidth() < font.width(presetTitle) + 8
                    ? Component.translatable("armorvisibility.preset.short", index + 1)
                    : presetTitle);
            String details = ArmorConfig.INSTANCE.describePreset(index);
            if (populated) {
                details = details.replace("\nRight-click to delete",
                        "\nLeft-click to load\nRight-click to delete");
            }
            setTooltip(Tooltip.create(Component.literal(localizePresetDescription(details))));
        }

        @Override
        public void onClick(MouseButtonEvent event, boolean doubleClick) {
            handlePresetClick(index, event.button());
        }

        @Override
        protected boolean isValidClickButton(MouseButtonInfo button) {
            return button.button() == InputConstants.MOUSE_BUTTON_LEFT
                    || button.button() == InputConstants.MOUSE_BUTTON_RIGHT;
        }

        @Override
        protected void extractWidgetRenderState(GuiGraphicsExtractor context, int mouseX, int mouseY,
                                                float delta) {
            boolean populated = ArmorConfig.INSTANCE.hasPreset(index);
            net.minecraft.resources.Identifier buttonTexture = !active
                    ? net.minecraft.resources.Identifier.fromNamespaceAndPath("minecraft", "widget/button_disabled")
                    : isHovered() || isFocused()
                            ? net.minecraft.resources.Identifier.fromNamespaceAndPath("minecraft", "widget/button_highlighted")
                            : net.minecraft.resources.Identifier.fromNamespaceAndPath("minecraft", "widget/button");

            context.blitSprite(net.minecraft.client.renderer.RenderPipelines.GUI_TEXTURED, buttonTexture, getX(), getY(), getWidth(), getHeight());
            net.minecraft.resources.Identifier icon = populated ? PRESET_SET_ICON : NO_PRESET_ICON;
            int iconSize = Math.max(1, Math.min(16, Math.min(getWidth(), getHeight())));
            int iconX = getX() + (getWidth() - iconSize) / 2;
            int iconY = getY() + (getHeight() - iconSize) / 2;
            context.blit(net.minecraft.client.renderer.RenderPipelines.GUI_TEXTURED, icon, iconX, iconY, 0, 0, iconSize, iconSize, 16, 16);
            handleCursor(context);
        }

        @Override
        public void updateWidgetNarration(NarrationElementOutput output) {
            defaultButtonNarrationText(output);
        }
    }

    private static final class OpacitySlider extends AbstractSliderButton {
        private final String label;
        private final Consumer<Float> setter;

        private OpacitySlider(int x, int y, int width, int height, String label,
                              float opacity, Consumer<Float> setter) {
            super(x, y, width, height, Component.translatable(label), opacity);
            this.label = label;
            this.setter = setter;
            updateMessage();
            setTooltip(Tooltip.create(Component.translatable(label.equals("armorvisibility.setting.elytra")
                    ? "armorvisibility.tooltip.elytra_opacity" : "armorvisibility.tooltip.opacity",
                    Component.translatable(label))));
            setTooltipDelay(Duration.ofMillis(250));
        }

        @Override
        protected void updateMessage() {
            setMessage(Component.translatable("armorvisibility.setting.opacity", Component.translatable(label), Math.round(value * 100.0)));
        }

        @Override
        protected void applyValue() {
            setter.accept((float) value);
        }
    }
}

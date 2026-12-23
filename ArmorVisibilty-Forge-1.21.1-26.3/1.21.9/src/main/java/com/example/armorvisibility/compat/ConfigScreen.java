package com.example.armorvisibility.compat;

import com.example.armorvisibility.ArmorConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EquipmentSlot;

import java.time.Duration;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;

public class ConfigScreen extends Screen {
    private static final net.minecraft.resources.ResourceLocation NO_PRESET_ICON = net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("armorvisibility", "textures/gui/nopreset.png");
    private static final net.minecraft.resources.ResourceLocation PRESET_SET_ICON = net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("armorvisibility", "textures/gui/presetset.png");
    private final Screen parent;
    private int settingsX;
    private int settingsWidth;
    private int contentWidth;
    private int previewX;
    private int previewWidth;
    private int presetHeadingY;
    private int startY;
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
        startY = Math.max(36, (height - 420) / 2);

        int gap = 4;
        int toggleWidth = Math.max(1, (settingsWidth - gap) / 2);
        addToggleButton("armorvisibility.setting.cape", ArmorConfig.INSTANCE::shouldKeepCapeVisible,
                ArmorConfig.INSTANCE::setKeepCapeVisible, "armorvisibility.tooltip.cape",
                settingsX, y(0), toggleWidth);
        addForceElytraToggle(settingsX + toggleWidth + gap, y(0), toggleWidth);
        addToggleButton("armorvisibility.setting.global_armor", ArmorConfig.INSTANCE::isArmorVisible,
                ArmorConfig.INSTANCE::setArmorVisible, "armorvisibility.tooltip.global_armor",
                settingsX, y(24), toggleWidth);
        addToggleButton("armorvisibility.setting.player_only", ArmorConfig.INSTANCE::isPlayerOnly,
                ArmorConfig.INSTANCE::setPlayerOnly, "armorvisibility.tooltip.player_only",
                settingsX + toggleWidth + gap, y(24), toggleWidth);

        addArmorControls("armorvisibility.setting.helmet", ArmorConfig.ArmorPart.HELMET, y(48));
        addToggleButton("armorvisibility.setting.affect_skulls", ArmorConfig.INSTANCE::shouldAffectSkulls,
                ArmorConfig.INSTANCE::setAffectSkulls, "armorvisibility.tooltip.affect_skulls",
                settingsX, y(72), settingsWidth);
        addArmorControls("armorvisibility.setting.chestplate", ArmorConfig.ArmorPart.CHESTPLATE, y(96));
        addOpacitySlider("armorvisibility.setting.elytra", ArmorConfig.INSTANCE.getElytraOpacity(),
                ArmorConfig.INSTANCE::setElytraOpacity, settingsWidth, y(120), true);
        addArmorControls("armorvisibility.setting.leggings", ArmorConfig.ArmorPart.LEGGINGS, y(144));
        addArmorControls("armorvisibility.setting.boots", ArmorConfig.ArmorPart.BOOTS, y(168));
        addOpacitySlider("armorvisibility.setting.offhand", ArmorConfig.INSTANCE.getOffhandOpacity(),
                ArmorConfig.INSTANCE::setOffhandOpacity, settingsWidth, y(192), false);

        int trimsWidth = Math.min(88, Math.max(56, settingsWidth / 3));
        int othersWidth = Math.max(1, settingsWidth - trimsWidth - gap);
        addToggleButton("armorvisibility.setting.apply_to_others",
                ArmorConfig.INSTANCE::shouldHideForOtherPlayers,
                ArmorConfig.INSTANCE::setHideForOtherPlayers, "armorvisibility.tooltip.apply_to_others",
                settingsX, y(216), othersWidth);
        Button trims = Button.builder(Component.translatable("armorvisibility.trims.open"),
                button -> Minecraft.getInstance().setScreen(new TrimSettingsScreen(this)))
                .bounds(settingsX + othersWidth + gap, y(216), trimsWidth, 20).build();
        tooltip(trims, "armorvisibility.tooltip.trims.open");
        addRenderableWidget(trims);

        int panelBottom = previewPanelBottom();
        presetsBesidePreview = showPreview && previewWidth >= 80 && panelBottom - startY >= 120;
        if (presetsBesidePreview) {
            presetHeadingY = startY + 8;
            addPresetsBesidePreview();
        } else {
            int presetsY = Math.max(0, Math.min(y(280), height - 64));
            presetHeadingY = presetsY - 12;
            addPresets(presetsY);
        }

        int doneWidth = Math.min(200, Math.max(0, width - 32));
        Button done = Button.builder(CommonComponents.GUI_DONE, button -> onClose())
                .bounds((width - doneWidth) / 2, height - 28, doneWidth, 20).build();
        tooltip(done, "armorvisibility.tooltip.done");
        addRenderableWidget(done);
    }

    private int y(int offset) {
        return startY + offset;
    }

    private void addArmorControls(String label, ArmorConfig.ArmorPart part, int y) {
        int glintWidth = Math.min(58, settingsWidth / 3);
        int sliderWidth = Math.max(1, settingsWidth - glintWidth - 4);
        EquipmentSlot slot = part.getSlot();
        addOpacitySlider(label, ArmorConfig.INSTANCE.getArmorOpacity(slot),
                opacity -> ArmorConfig.INSTANCE.setArmorOpacity(slot, opacity), sliderWidth, y, false);
        Button glint = Button.builder(glintText(slot), button -> {
            ArmorConfig.INSTANCE.setShowGlint(slot, !ArmorConfig.INSTANCE.shouldShowGlint(slot));
            button.setMessage(glintText(slot));
        }).bounds(settingsX + sliderWidth + 4, y, glintWidth, 20).build();
        glint.setTooltip(Tooltip.create(Component.translatable("armorvisibility.tooltip.glint",
                Component.translatable(label))));
        glint.setTooltipDelay(Duration.ofMillis(250));
        addRenderableWidget(glint);
    }

    private void addOpacitySlider(String label, float opacity, Consumer<Float> setter,
                                  int sliderWidth, int y, boolean elytra) {
        addRenderableWidget(new OpacitySlider(settingsX, y, sliderWidth, 20, label,
                opacity, setter, elytra ? "armorvisibility.tooltip.elytra_opacity"
                        : "armorvisibility.tooltip.opacity"));
    }

    private void addToggleButton(String label, BooleanSupplier state, Consumer<Boolean> setter,
                                 String tooltipKey, int x, int y, int buttonWidth) {
        Button button = Button.builder(toggleText(label, state.getAsBoolean()), clicked -> {
            setter.accept(!state.getAsBoolean());
            clicked.setMessage(toggleText(label, state.getAsBoolean()));
        }).bounds(x, y, buttonWidth, 20).build();
        tooltip(button, tooltipKey);
        addRenderableWidget(button);
    }

    private void addForceElytraToggle(int x, int y, int buttonWidth) {
        Button button = Button.builder(toggleText("armorvisibility.setting.force_elytra",
                ArmorConfig.INSTANCE.shouldForceElytraVisibleWhileGliding()), clicked -> {
            ArmorConfig.INSTANCE.setForceElytraVisibleWhileGliding(
                    !ArmorConfig.INSTANCE.shouldForceElytraVisibleWhileGliding());
            updateForceElytraButton(clicked);
        }).bounds(x, y, buttonWidth, 20).build();
        updateForceElytraButton(button);
        addRenderableWidget(button);
    }

    private void updateForceElytraButton(Button button) {
        boolean enabled = ArmorConfig.INSTANCE.shouldForceElytraVisibleWhileGliding();
        button.setMessage(toggleText("armorvisibility.setting.force_elytra", enabled));
        button.setTooltip(Tooltip.create(Component.translatable(enabled
                ? "armorvisibility.tooltip.force_elytra.enabled"
                : "armorvisibility.tooltip.force_elytra.disabled")));
        button.setTooltipDelay(Duration.ofMillis(250));
    }

    private static void tooltip(AbstractWidget widget, String key) {
        widget.setTooltip(Tooltip.create(Component.translatable(key)));
        widget.setTooltipDelay(Duration.ofMillis(250));
    }

    private Component toggleText(String label, boolean enabled) {
        return Component.translatable("armorvisibility.setting.toggle", Component.translatable(label),
                Component.translatable(enabled ? "armorvisibility.state.on" : "armorvisibility.state.off"));
    }

    private Component glintText(EquipmentSlot slot) {
        return Component.translatable("armorvisibility.setting.glint", Component.translatable(
                ArmorConfig.INSTANCE.shouldShowGlint(slot)
                        ? "armorvisibility.state.on" : "armorvisibility.state.off"));
    }

    private void addPresets(int y) {
        int gap = 3;
        int width = Math.max(1, (contentWidth - gap * 4) / 5);
        for (int index = 0; index < 5; index++) {
            int x = settingsX + index * (width + gap);
            addRenderableWidget(new PresetButton(index, x, y, width, 30));
        }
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
                .replace("Affect skulls", Component.translatable("armorvisibility.setting.affect_skulls").getString())
                .replace("Left-click to load", Component.translatable("armorvisibility.preset.load_hint").getString())
                .replace("Right-click to delete", Component.translatable("armorvisibility.preset.delete_hint").getString())
                .replace("ON", Component.translatable("armorvisibility.state.on").getString())
                .replace("OFF", Component.translatable("armorvisibility.state.off").getString());
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
        renderArmorPreview(graphics, mouseX, mouseY, delta);
        super.render(graphics, mouseX, mouseY, delta);
        graphics.drawCenteredString(font, title, width / 2, 18, 0xFFFFFF);
        if (!presetsBesidePreview) {
            graphics.drawString(font, Component.translatable("armorvisibility.presets.title"),
                    settingsX, presetHeadingY, 0xFFFFFF);
        }
    }

    private void renderArmorPreview(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
        Minecraft minecraft = Minecraft.getInstance();
        if (!showPreview || minecraft.player == null || previewWidth < 80) {
            return;
        }
        int panelY = startY;
        int panelBottom = Math.min(height - 38, panelY + Math.min(220, previewWidth + 24));
        if (panelBottom - panelY < 70) {
            return;
        }
        int panelRight = previewX + previewWidth;
        graphics.fill(previewX, panelY, panelRight, panelBottom, 0xCC202020);
        graphics.fill(previewX, panelY, panelRight, panelY + 1, 0xFFC0C0C0);
        graphics.fill(previewX, panelBottom - 1, panelRight, panelBottom, 0xFFC0C0C0);
        graphics.fill(previewX, panelY, previewX + 1, panelBottom, 0xFFC0C0C0);
        graphics.fill(panelRight - 1, panelY, panelRight, panelBottom, 0xFFC0C0C0);
        graphics.drawCenteredString(font, Component.translatable("armorvisibility.preview.title"),
                previewX + previewWidth / 2, panelY + 8, 0xFFFFFF);
        int entitySize = Math.round(Math.min(previewWidth, panelBottom - panelY) * 0.42F);
        InventoryScreen.renderEntityInInventoryFollowsMouse(graphics, previewX + 1, panelY + 1,
                panelRight - 1, panelBottom - 1, entitySize, 0.0F, mouseX, mouseY, minecraft.player);
    }

    @Override
    public void removed() {
        ArmorConfig.INSTANCE.save();
        super.removed();
    }

    @Override
    public void onClose() {
        Minecraft.getInstance().setScreen(parent);
    }

    private final class PresetButton extends AbstractWidget {
        private final int index;

        private PresetButton(int index, int x, int y, int width, int height) {
            super(x, y, width, height, Component.translatable("armorvisibility.preset.title", index + 1));
            this.index = index;
            setTooltipDelay(Duration.ofMillis(250));
            updateTooltip();
        }

        private void updateTooltip() {
            String details = ArmorConfig.INSTANCE.describePreset(index);
            if (ArmorConfig.INSTANCE.hasPreset(index)) {
                details = details.replace("Right-click to delete", "Left-click to load\nRight-click to delete");
            }
            setTooltip(Tooltip.create(Component.literal(
                    getMessage().getString() + "\n" + localizePresetDescription(details))));
        }

        private void activate(int button) {
            if (button == 1) {
                if (ArmorConfig.INSTANCE.hasPreset(index)) {
                    ArmorConfig.INSTANCE.deletePreset(index);
                }
                updateTooltip();
            } else if (ArmorConfig.INSTANCE.hasPreset(index)) {
                ArmorConfig.INSTANCE.applyPreset(index);
                rebuildWidgets();
            } else {
                ArmorConfig.INSTANCE.savePreset(index);
                updateTooltip();
            }
        }

        @Override
        public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
            if (active && visible && isMouseOver(event.x(), event.y()) && event.button() == 1) {
                activate(event.button());
                return true;
            }
            return super.mouseClicked(event, doubleClick);
        }

        @Override
        public void onClick(MouseButtonEvent event, boolean doubleClick) {
            activate(event.button());
        }

        @Override
        protected void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
            boolean populated = ArmorConfig.INSTANCE.hasPreset(index);
            net.minecraft.resources.ResourceLocation buttonTexture = !active
                    ? net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("minecraft", "widget/button_disabled")
                    : isHovered() || isFocused()
                            ? net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("minecraft", "widget/button_highlighted")
                            : net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("minecraft", "widget/button");

            graphics.blitSprite(net.minecraft.client.renderer.RenderPipelines.GUI_TEXTURED, buttonTexture, getX(), getY(), getWidth(), getHeight());
            net.minecraft.resources.ResourceLocation icon = populated ? PRESET_SET_ICON : NO_PRESET_ICON;
            int iconSize = Math.max(1, Math.min(16, Math.min(getWidth(), getHeight())));
            int iconX = getX() + (getWidth() - iconSize) / 2;
            int iconY = getY() + (getHeight() - iconSize) / 2;
            graphics.blit(net.minecraft.client.renderer.RenderPipelines.GUI_TEXTURED, icon, iconX, iconY, 0, 0, iconSize, iconSize, 16, 16);
        }

        @Override
        public void updateWidgetNarration(NarrationElementOutput output) {
            defaultButtonNarrationText(output);
        }
    }

    private static final class OpacitySlider extends AbstractSliderButton {
        private final String label;
        private final Consumer<Float> setter;

        private OpacitySlider(int x, int y, int width, int height, String label, float opacity,
                              Consumer<Float> setter, String tooltipKey) {
            super(x, y, width, height, Component.translatable(label), opacity);
            this.label = label;
            this.setter = setter;
            updateMessage();
            setTooltip(Tooltip.create(Component.translatable(tooltipKey, Component.translatable(label))));
            setTooltipDelay(Duration.ofMillis(250));
        }

        @Override
        protected void updateMessage() {
            setMessage(Component.translatable("armorvisibility.setting.opacity",
                    Component.translatable(label), Math.round(value * 100.0)));
        }

        @Override
        protected void applyValue() {
            setter.accept((float) value);
        }
    }
}

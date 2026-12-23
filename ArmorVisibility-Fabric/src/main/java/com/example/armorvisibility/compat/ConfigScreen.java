package com.example.armorvisibility.compat;

import com.example.armorvisibility.ArmorConfig;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.ClickableWidget;
import net.minecraft.client.gui.widget.SliderWidget;
import net.minecraft.client.gui.tooltip.Tooltip;
import net.minecraft.client.input.MouseInput;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.screen.ScreenTexts;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

import java.time.Duration;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;

@Environment(EnvType.CLIENT)
public class ConfigScreen extends Screen {
    private static final Identifier NO_PRESET_ICON =
            Identifier.of("armorvisibility", "textures/gui/nopreset.png");
    private static final Identifier PRESET_SET_ICON =
            Identifier.of("armorvisibility", "textures/gui/presetset.png");

    private final Screen parent;

    private int settingsX;
    private int settingsWidth;
    private int contentWidth;
    private int previewX;
    private int previewWidth;
    private int startY;
    private float layoutScale = 1.0F;
    private int controlHeight = 20;
    private int presetHeight = 30;
    private int presetHeadingY;
    private int previewPresetButtonSize;
    private boolean showPreview;
    private boolean presetsBesidePreview;

    public ConfigScreen(Screen parent) {
        super(Text.translatable("armorvisibility.screen.title"));
        this.parent = parent;
        ArmorConfig.INSTANCE.load();
    }

    @Override
    protected void init() {
        super.init();

        contentWidth = Math.min(368, Math.max(0, width - 32));
        showPreview = contentWidth >= 280;
        settingsWidth = showPreview ? (contentWidth - 12) * 60 / 100 : contentWidth;
        int contentX = (width - contentWidth) / 2;
        settingsX = contentX;
        previewX = settingsX + settingsWidth + 12;
        previewWidth = showPreview ? contentWidth - settingsWidth - 12 : 0;
        startY = Math.max(36, (height - 386) / 2);
        layoutScale = 1.0F;
        controlHeight = 20;
        presetHeight = 30;

        int toggleGap = 4;
        int toggleWidth = (settingsWidth - toggleGap) / 2;
        addToggleButton("armorvisibility.setting.cape", ArmorConfig.INSTANCE::shouldKeepCapeVisible,
                ArmorConfig.INSTANCE::setKeepCapeVisible, "armorvisibility.tooltip.cape",
                settingsX, startY, toggleWidth);
        addForceElytraToggle(settingsX + toggleWidth + toggleGap, startY, toggleWidth);

        addToggleButton("armorvisibility.setting.global_armor", ArmorConfig.INSTANCE::isArmorVisible,
                ArmorConfig.INSTANCE::setArmorVisible, "armorvisibility.tooltip.global_armor",
                settingsX, layoutY(24), toggleWidth);
        addToggleButton("armorvisibility.setting.player_only", ArmorConfig.INSTANCE::isPlayerOnly,
                ArmorConfig.INSTANCE::setPlayerOnly, "armorvisibility.tooltip.player_only",
                settingsX + toggleWidth + toggleGap, layoutY(24), toggleWidth);

        addArmorControls("armorvisibility.setting.helmet", ArmorConfig.ArmorPart.HELMET, layoutY(48));
        addToggleButton("armorvisibility.setting.affect_skulls", ArmorConfig.INSTANCE::shouldAffectSkulls,
                ArmorConfig.INSTANCE::setAffectSkulls, "armorvisibility.tooltip.affect_skulls",
                settingsX, layoutY(72), settingsWidth);

        addArmorControls("armorvisibility.setting.chestplate", ArmorConfig.ArmorPart.CHESTPLATE, layoutY(96));
        addOpacitySlider("armorvisibility.setting.elytra", ArmorConfig.INSTANCE.getElytraOpacity(),
                ArmorConfig.INSTANCE::setElytraOpacity, settingsWidth, layoutY(120));
        addArmorControls("armorvisibility.setting.leggings", ArmorConfig.ArmorPart.LEGGINGS, layoutY(144));
        addArmorControls("armorvisibility.setting.boots", ArmorConfig.ArmorPart.BOOTS, layoutY(168));

        addOpacitySlider("armorvisibility.setting.offhand", ArmorConfig.INSTANCE.getOffhandOpacity(),
                ArmorConfig.INSTANCE::setOffhandOpacity, settingsWidth, layoutY(192));

        int trimsButtonWidth = Math.min(88, Math.max(56, settingsWidth / 3));
        int applyToOthersWidth = Math.max(1, settingsWidth - trimsButtonWidth - 4);
        addToggleButton("armorvisibility.setting.apply_to_others", ArmorConfig.INSTANCE::shouldHideForOtherPlayers,
                ArmorConfig.INSTANCE::setHideForOtherPlayers, "armorvisibility.tooltip.apply_to_others",
                settingsX, layoutY(216), applyToOthersWidth);

        ButtonWidget trimsButton = ButtonWidget.builder(Text.translatable("armorvisibility.trims.open"), button -> {
            if (client != null) {
                client.setScreen(new TrimSettingsScreen(this));
            }
        }).dimensions(settingsX + applyToOthersWidth + 4, layoutY(216), trimsButtonWidth, controlHeight).build();
        trimsButton.setTooltip(Tooltip.of(Text.translatable("armorvisibility.tooltip.trims.open")));
        trimsButton.setTooltipDelay(Duration.ofMillis(250));
        addDrawableChild(trimsButton);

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
        ButtonWidget doneButton = ButtonWidget.builder(ScreenTexts.DONE, button -> close())
                .dimensions((width - doneWidth) / 2, height - 28, doneWidth, 20)
                .build();
        doneButton.setTooltip(Tooltip.of(Text.translatable("armorvisibility.tooltip.done")));
        addDrawableChild(doneButton);
    }

    private void addPresets(int y) {
        int gap = 3;
        int presetWidth = Math.max(1, (contentWidth - gap * 4) / 5);
        for (int index = 0; index < 5; index++) {
            int x = settingsX + index * (presetWidth + gap);
            addDrawableChild(new PresetButton(index, x, y, presetWidth, presetHeight));
        }
    }

    private void addPresetsBesidePreview() {
        previewPresetButtonSize = 16;
        int gap = 2;
        int y = startY + 8;
        int x = previewX + 6;

        for (int index = 0; index < 5; index++) {
            addDrawableChild(new PresetButton(index, x,
                    y + index * (previewPresetButtonSize + gap),
                    previewPresetButtonSize, previewPresetButtonSize));
        }
    }

    private int previewPanelBottom() {
        return Math.min(height - 38, startY + Math.min(220, previewWidth + 24));
    }

    private String localizePresetDescription(String details) {
        return details
                .replace("Empty preset", Text.translatable("armorvisibility.preset.empty").getString())
                .replace("Click to save current settings", Text.translatable("armorvisibility.preset.save_hint").getString())
                .replace("Left-click to save current settings", Text.translatable("armorvisibility.preset.save_hint").getString())
                .replace("Armor", Text.translatable("armorvisibility.preset.armor").getString())
                .replace("Helmet", Text.translatable("armorvisibility.preset.helmet").getString())
                .replace("Chestplate", Text.translatable("armorvisibility.preset.chestplate").getString())
                .replace("Leggings", Text.translatable("armorvisibility.preset.leggings").getString())
                .replace("Boots", Text.translatable("armorvisibility.preset.boots").getString())
                .replace("Glint", Text.translatable("armorvisibility.preset.glint").getString())
                .replace("trim", Text.translatable("armorvisibility.preset.trim").getString())
                .replace("Offhand", Text.translatable("armorvisibility.preset.offhand").getString())
                .replace("Cape", Text.translatable("armorvisibility.preset.cape").getString())
                .replace("Force Elytra while gliding", Text.translatable("armorvisibility.preset.force_elytra").getString())
                .replace("Elytra", Text.translatable("armorvisibility.preset.elytra").getString())
                .replace("Player only", Text.translatable("armorvisibility.preset.player_only").getString())
                .replace("Others", Text.translatable("armorvisibility.preset.others").getString())
                .replace("Affect skulls", Text.translatable("armorvisibility.setting.affect_skulls").getString())
                .replace("Left-click to load", Text.translatable("armorvisibility.preset.load_hint").getString())
                .replace("Right-click to delete", Text.translatable("armorvisibility.preset.delete_hint").getString())
                .replace("ON", Text.translatable("armorvisibility.state.on").getString())
                .replace("OFF", Text.translatable("armorvisibility.state.off").getString());
    }

    private int layoutY(int offset) {
        return startY + Math.round(offset * layoutScale);
    }

    private void addArmorControls(String label, ArmorConfig.ArmorPart part, int y) {
        int glintWidth = Math.min(58, settingsWidth / 3);
        int gap = 4;
        int sliderWidth = Math.max(0, settingsWidth - glintWidth - gap);
        addOpacitySlider(
                label,
                ArmorConfig.INSTANCE.getArmorOpacity(part.getSlot()),
                opacity -> ArmorConfig.INSTANCE.setArmorOpacity(part.getSlot(), opacity),
                sliderWidth,
                y
        );

        ButtonWidget glintButton = ButtonWidget.builder(glintText(part.getSlot()), button -> {
            EquipmentSlot slot = part.getSlot();
            ArmorConfig.INSTANCE.setShowGlint(slot, !ArmorConfig.INSTANCE.shouldShowGlint(slot));
            button.setMessage(glintText(slot));
        }).dimensions(settingsX + sliderWidth + gap, y, glintWidth, controlHeight).build();
        glintButton.setTooltip(Tooltip.of(Text.translatable("armorvisibility.tooltip.glint", Text.translatable(label))));
        glintButton.setTooltipDelay(Duration.ofMillis(250));
        addDrawableChild(glintButton);
    }

    private void addOpacitySlider(String label, float opacity, Consumer<Float> setter, int sliderWidth, int y) {
        addDrawableChild(new OpacitySlider(
                settingsX,
                y,
                sliderWidth,
                controlHeight,
                label,
                opacity,
                setter,
                label.equals("armorvisibility.setting.elytra")
                        ? "armorvisibility.tooltip.elytra_opacity"
                        : "armorvisibility.tooltip.opacity"
        ));
    }

    private void addToggleButton(String label, BooleanSupplier state, Consumer<Boolean> setter,
                                 String tooltipKey, int x, int y, int buttonWidth) {
        ButtonWidget button = ButtonWidget.builder(toggleText(label, state.getAsBoolean()), clicked -> {
            setter.accept(!state.getAsBoolean());
            clicked.setMessage(toggleText(label, state.getAsBoolean()));
        }).dimensions(x, y, buttonWidth, controlHeight).build();
        button.setTooltip(Tooltip.of(Text.translatable(tooltipKey)));
        button.setTooltipDelay(Duration.ofMillis(250));
        addDrawableChild(button);
    }

    private void addForceElytraToggle(int x, int y, int buttonWidth) {
        ButtonWidget button = ButtonWidget.builder(forceElytraText(), clicked -> {
            ArmorConfig.INSTANCE.setForceElytraVisibleWhileGliding(
                    !ArmorConfig.INSTANCE.shouldForceElytraVisibleWhileGliding());
            updateForceElytraButton(clicked);
        }).dimensions(x, y, buttonWidth, controlHeight).build();
        updateForceElytraButton(button);
        addDrawableChild(button);
    }

    private void updateForceElytraButton(ButtonWidget button) {
        boolean enabled = ArmorConfig.INSTANCE.shouldForceElytraVisibleWhileGliding();
        button.setMessage(toggleText("armorvisibility.setting.force_elytra", enabled));
        button.setTooltip(Tooltip.of(Text.translatable(enabled
                ? "armorvisibility.tooltip.force_elytra.enabled"
                : "armorvisibility.tooltip.force_elytra.disabled")));
        button.setTooltipDelay(Duration.ofMillis(250));
    }

    private Text forceElytraText() {
        return toggleText("armorvisibility.setting.force_elytra",
                ArmorConfig.INSTANCE.shouldForceElytraVisibleWhileGliding());
    }

    private Text toggleText(String label, boolean enabled) {
        return Text.translatable("armorvisibility.setting.toggle", Text.translatable(label), Text.translatable(enabled ? "armorvisibility.state.on" : "armorvisibility.state.off"));
    }

    private Text glintText(EquipmentSlot slot) {
        return Text.translatable("armorvisibility.setting.glint", Text.translatable(ArmorConfig.INSTANCE.shouldShowGlint(slot) ? "armorvisibility.state.on" : "armorvisibility.state.off"));
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(textRenderer, title, width / 2, 18, 0xFFFFFF);
        if (!presetsBesidePreview) {
            context.drawTextWithShadow(textRenderer, Text.translatable("armorvisibility.presets.title"), settingsX, presetHeadingY, 0xFFFFFF);
        }

        if (showPreview && previewWidth >= 80) {
            context.drawCenteredTextWithShadow(textRenderer, Text.translatable("armorvisibility.preview.title"),
                    previewX + previewWidth / 2, startY + 8, 0xFFFFFF);
        }
    }

    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {
        super.renderBackground(context, mouseX, mouseY, delta);
        if (!showPreview || previewWidth < 80) {
            return;
        }

        int panelBottom = previewPanelBottom();
        if (panelBottom - startY < 70) {
            return;
        }

        int panelRight = previewX + previewWidth;
        context.fill(previewX, startY, panelRight, panelBottom, 0xCC202020);
        context.fill(previewX, startY, panelRight, startY + 1, 0xFFC0C0C0);
        context.fill(previewX, panelBottom - 1, panelRight, panelBottom, 0xFFC0C0C0);
        context.fill(previewX, startY, previewX + 1, panelBottom, 0xFFC0C0C0);
        context.fill(panelRight - 1, startY, panelRight, panelBottom, 0xFFC0C0C0);
        if (client == null || client.player == null) {
            return;
        }

        int entitySize = Math.round(Math.min(previewWidth, panelBottom - startY) * 0.42F);
        InventoryScreen.drawEntity(context, previewX + 1, startY + 1, panelRight - 1, panelBottom - 1,
                entitySize, 0.0F, mouseX, mouseY, client.player);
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

    private static final class OpacitySlider extends SliderWidget {
        private final String label;
        private final Consumer<Float> setter;

        private OpacitySlider(int x, int y, int width, int height, String label,
                              float opacity, Consumer<Float> setter, String tooltipKey) {
            super(x, y, width, height, Text.translatable(label), opacity);
            this.label = label;
            this.setter = setter;
            updateMessage();
            setTooltip(Tooltip.of(Text.translatable(tooltipKey, Text.translatable(label))));
            setTooltipDelay(Duration.ofMillis(250));
        }

        @Override
        protected void updateMessage() {
            setMessage(Text.translatable("armorvisibility.setting.opacity", Text.translatable(label), Math.round(value * 100.0)));
        }

        @Override
        protected void applyValue() {
            setter.accept((float) value);
        }
    }

    private final class PresetButton extends ClickableWidget {
        private final int index;

        private PresetButton(int index, int x, int y, int width, int height) {
            super(x, y, width, height, Text.empty());
            this.index = index;
            setTooltipDelay(Duration.ofMillis(250));
            updateDisplay();
        }

        private void updateDisplay() {
            boolean populated = ArmorConfig.INSTANCE.hasPreset(index);
            Text presetTitle = Text.translatable("armorvisibility.preset.title", index + 1);
            setMessage(getWidth() < textRenderer.getWidth(presetTitle) + 8
                    ? Text.translatable("armorvisibility.preset.short", index + 1)
                    : presetTitle);
            String details = ArmorConfig.INSTANCE.describePreset(index);
            if (populated) {
                details = details.replace("\nRight-click to delete", "\nLeft-click to load\nRight-click to delete");
            }
            setTooltip(Tooltip.of(Text.literal(
                    presetTitle.getString() + "\n" + localizePresetDescription(details))));
        }

        @Override
        public void onClick(Click click, boolean doubleClick) {
            if (click.button() == 1) {
                if (ArmorConfig.INSTANCE.hasPreset(index)) {
                    ArmorConfig.INSTANCE.deletePreset(index);
                }
                updateDisplay();
                return;
            }

            if (ArmorConfig.INSTANCE.hasPreset(index)) {
                ArmorConfig.INSTANCE.applyPreset(index);
                clearAndInit();
            } else {
                ArmorConfig.INSTANCE.savePreset(index);
                updateDisplay();
            }
        }

        @Override
        protected boolean isValidClickButton(MouseInput input) {
            return input.button() == 0 || input.button() == 1;
        }

        @Override
        protected void renderWidget(DrawContext context, int mouseX, int mouseY, float delta) {
            boolean populated = ArmorConfig.INSTANCE.hasPreset(index);
            net.minecraft.util.Identifier buttonTexture = !active
                    ? net.minecraft.util.Identifier.of("minecraft", "widget/button_disabled")
                    : isHovered() || isFocused()
                            ? net.minecraft.util.Identifier.of("minecraft", "widget/button_highlighted")
                            : net.minecraft.util.Identifier.of("minecraft", "widget/button");

            context.drawGuiTexture(net.minecraft.client.gl.RenderPipelines.GUI_TEXTURED, buttonTexture, getX(), getY(), getWidth(), getHeight());
            Identifier icon = populated ? PRESET_SET_ICON : NO_PRESET_ICON;
            int iconSize = Math.max(1, Math.min(16, Math.min(getWidth(), getHeight())));
            int iconX = getX() + (getWidth() - iconSize) / 2;
            int iconY = getY() + (getHeight() - iconSize) / 2;
            context.drawTexture(RenderPipelines.GUI_TEXTURED, icon, iconX, iconY,
                    0.0F, 0.0F, iconSize, iconSize, 16, 16, 16, 16);
        }

        @Override
        protected void appendClickableNarrations(
                net.minecraft.client.gui.screen.narration.NarrationMessageBuilder builder
        ) {
            appendDefaultNarrations(builder);
        }
    }
}

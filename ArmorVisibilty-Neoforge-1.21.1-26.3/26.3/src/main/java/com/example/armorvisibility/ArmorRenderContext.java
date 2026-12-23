package com.example.armorvisibility;

import net.minecraft.world.entity.EquipmentSlot;

public final class ArmorRenderContext {
    private static final ThreadLocal<ArmorState> ARMOR_STATE = new ThreadLocal<>();
    private static final ThreadLocal<Float> OFFHAND_OPACITY = new ThreadLocal<>();
    private static final ThreadLocal<Float> SKULL_OPACITY = new ThreadLocal<>();

    private ArmorRenderContext() {
    }

    public static ArmorState setArmorState(EquipmentSlot slot, float opacity, boolean applySettings) {
        return setArmorState(slot, opacity, applySettings, true, 1.0F, false);
    }

    public static ArmorState setArmorState(EquipmentSlot slot, float opacity, boolean applySettings,
                                      boolean trimVisible, float trimOpacity, boolean elytra) {
        ArmorState previous = ARMOR_STATE.get();
        ARMOR_STATE.set(new ArmorState(slot, opacity, applySettings, trimVisible, trimOpacity, elytra));
        return previous;
    }

    public static ArmorState getArmorState() {
        return ARMOR_STATE.get();
    }

    public static void restoreArmorState(ArmorState state) {
        if (state == null) {
            ARMOR_STATE.remove();
        } else {
            ARMOR_STATE.set(state);
        }
    }

    public static EquipmentSlot getCurrentSlot() {
        ArmorState state = ARMOR_STATE.get();
        return state == null ? null : state.slot();
    }

    public static float getCurrentOpacity() {
        ArmorState state = ARMOR_STATE.get();
        return state == null ? 1.0F : state.opacity();
    }

    public static boolean shouldApplySettings() {
        ArmorState state = ARMOR_STATE.get();
        return state != null && state.applySettings();
    }

    public static boolean shouldShowTrim() {
        ArmorState state = ARMOR_STATE.get();
        return state == null || state.trimVisible();
    }

    public static float getTrimOpacity() {
        ArmorState state = ARMOR_STATE.get();
        return state == null ? 1.0F : state.trimOpacity();
    }

    public static boolean isElytra() {
        ArmorState state = ARMOR_STATE.get();
        return state != null && state.elytra();
    }

    public static Float setOffhandOpacity(float opacity) {
        Float previous = OFFHAND_OPACITY.get();
        OFFHAND_OPACITY.set(opacity);
        return previous;
    }

    public static boolean hasOffhandOpacity() {
        return OFFHAND_OPACITY.get() != null;
    }

    public static float getOffhandOpacity() {
        Float opacity = OFFHAND_OPACITY.get();
        return opacity == null ? 1.0F : opacity;
    }

    public static void restoreOffhandOpacity(Float opacity) {
        if (opacity == null) {
            OFFHAND_OPACITY.remove();
        } else {
            OFFHAND_OPACITY.set(opacity);
        }
    }

    public static float getSkullOpacity() {
        Float opacity = SKULL_OPACITY.get();
        return opacity == null ? 1.0F : opacity;
    }

    public static Float setSkullOpacity(float opacity) {
        Float previous = SKULL_OPACITY.get();
        SKULL_OPACITY.set(opacity);
        return previous;
    }

    public static void restoreSkullOpacity(Float opacity) {
        if (opacity == null) {
            SKULL_OPACITY.remove();
        } else {
            SKULL_OPACITY.set(opacity);
        }
    }

    public record ArmorState(EquipmentSlot slot, float opacity, boolean applySettings,
                            boolean trimVisible, float trimOpacity, boolean elytra) {
    }
}

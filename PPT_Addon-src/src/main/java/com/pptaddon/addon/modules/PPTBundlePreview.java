/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  meteordevelopment.meteorclient.events.meteor.KeyEvent
 *  meteordevelopment.meteorclient.mixin.HandledScreenAccessor
 *  meteordevelopment.meteorclient.settings.KeybindSetting$Builder
 *  meteordevelopment.meteorclient.settings.Setting
 *  meteordevelopment.meteorclient.settings.SettingGroup
 *  meteordevelopment.meteorclient.utils.misc.Keybind
 *  meteordevelopment.meteorclient.utils.misc.input.KeyAction
 *  net.minecraft.class_1735
 *  net.minecraft.class_1799
 *  net.minecraft.class_437
 *  net.minecraft.class_465
 *  net.minecraft.class_5537
 */
package com.pptaddon.addon.modules;

import com.pptaddon.addon.PPTAddon;
import com.pptaddon.addon.modules.PPTBundlePreviewScreen;
import com.pptaddon.addon.modules.PPTHandler;
import com.pptaddon.addon.modules.PPTModule;
import meteordevelopment.meteorclient.events.meteor.KeyEvent;
import meteordevelopment.meteorclient.mixin.HandledScreenAccessor;
import meteordevelopment.meteorclient.settings.KeybindSetting;
import meteordevelopment.meteorclient.settings.Setting;
import meteordevelopment.meteorclient.settings.SettingGroup;
import meteordevelopment.meteorclient.utils.misc.Keybind;
import meteordevelopment.meteorclient.utils.misc.input.KeyAction;
import net.minecraft.class_1735;
import net.minecraft.class_1799;
import net.minecraft.class_437;
import net.minecraft.class_465;
import net.minecraft.class_5537;

public final class PPTBundlePreview
extends PPTModule {
    private final SettingGroup sgGeneral;
    private final Setting<Keybind> activeKey;

    public PPTBundlePreview() {
        super(PPTAddon.PPT_SPAWNER, "Bundle Preview", "Shows every item stored in a Bundle, including nested Bundles.");
        this.sgGeneral = this.settings.getDefaultGroup();
        this.activeKey = this.sgGeneral.add((Setting)((KeybindSetting.Builder)((KeybindSetting.Builder)((KeybindSetting.Builder)new KeybindSetting.Builder().name("active-key")).description("mo bundle duoi con tro, hoac bundle dang cam o tay chinh")).defaultValue((Object)Keybind.fromKey((int)84))).build());
    }

    @PPTHandler(priority=100)
    public void onKey(KeyEvent event) {
        if (!this.isActive() || event.action != KeyAction.Press || !((Keybind)this.activeKey.get()).matches(true, event.key(), event.modifiers())) {
            return;
        }
        class_437 class_4372 = this.mc.field_1755;
        if (class_4372 instanceof PPTBundlePreviewScreen) {
            PPTBundlePreviewScreen previewScreen = (PPTBundlePreviewScreen)class_4372;
            if (previewScreen.openHoveredBundle()) {
                event.cancel();
            }
            return;
        }
        if (this.openFromCurrentContext()) {
            event.cancel();
        }
    }

    String activeKeyLabel() {
        return ((Keybind)this.activeKey.get()).toString();
    }

    private boolean openFromCurrentContext() {
        class_1799 stack;
        if (this.mc.field_1724 == null) {
            return false;
        }
        class_437 parent = this.mc.field_1755;
        if (parent instanceof class_465) {
            class_465 handledScreen = (class_465)parent;
            if (!(handledScreen instanceof HandledScreenAccessor)) {
                return false;
            }
            HandledScreenAccessor accessor = (HandledScreenAccessor)handledScreen;
            class_1735 focusedSlot = accessor.meteor$getFocusedSlot();
            if (focusedSlot == null) {
                return false;
            }
            stack = focusedSlot.method_7677();
        } else if (parent == null) {
            stack = this.mc.field_1724.method_6047();
        } else {
            return false;
        }
        if (!(stack.method_7909() instanceof class_5537)) {
            return false;
        }
        this.mc.method_1507((class_437)new PPTBundlePreviewScreen(this, stack, parent));
        return true;
    }
}


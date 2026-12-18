/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  meteordevelopment.meteorclient.events.world.TickEvent$Pre
 *  meteordevelopment.meteorclient.settings.KeybindSetting$Builder
 *  meteordevelopment.meteorclient.settings.Setting
 *  meteordevelopment.meteorclient.utils.misc.Keybind
 *  meteordevelopment.meteorclient.utils.player.FindItemResult
 *  meteordevelopment.meteorclient.utils.player.InvUtils
 *  net.minecraft.class_1268
 *  net.minecraft.class_1657
 *  net.minecraft.class_1792
 *  net.minecraft.class_1802
 */
package com.pptaddon.addon.modules;

import com.pptaddon.addon.PPTAddon;
import com.pptaddon.addon.modules.PPTHandler;
import com.pptaddon.addon.modules.PPTModule;
import meteordevelopment.meteorclient.events.world.TickEvent;
import meteordevelopment.meteorclient.settings.KeybindSetting;
import meteordevelopment.meteorclient.settings.Setting;
import meteordevelopment.meteorclient.utils.misc.Keybind;
import meteordevelopment.meteorclient.utils.player.FindItemResult;
import meteordevelopment.meteorclient.utils.player.InvUtils;
import net.minecraft.class_1268;
import net.minecraft.class_1657;
import net.minecraft.class_1792;
import net.minecraft.class_1802;

public final class PPTKeyPearl
extends PPTModule {
    private final Setting<Keybind> key;
    private boolean pressed;

    public PPTKeyPearl() {
        super(PPTAddon.PPT_COMBAT, "key-pearl", "Throw pearl even if not in hotbar.");
        this.key = this.settings.getDefaultGroup().add((Setting)((KeybindSetting.Builder)((KeybindSetting.Builder)new KeybindSetting.Builder().name("throw-key")).description("nem pearl tu trong inventory")).build());
    }

    @PPTHandler
    private void onTick(TickEvent.Pre event) {
        if (this.mc.field_1724 == null || this.mc.field_1687 == null) {
            return;
        }
        if (((Keybind)this.key.get()).isPressed()) {
            if (!this.pressed) {
                this.throwPearl();
                this.pressed = true;
            }
        } else {
            this.pressed = false;
        }
    }

    private void throwPearl() {
        FindItemResult pearl = InvUtils.find((class_1792[])new class_1792[]{class_1802.field_8634});
        if (!pearl.found()) {
            return;
        }
        int previousSlot = this.mc.field_1724.method_31548().method_67532();
        if (pearl.slot() >= 9) {
            InvUtils.move().from(pearl.slot()).toHotbar(previousSlot);
        } else {
            InvUtils.swap((int)pearl.slot(), (boolean)false);
        }
        this.mc.field_1761.method_2919((class_1657)this.mc.field_1724, class_1268.field_5808);
        InvUtils.swap((int)previousSlot, (boolean)false);
    }
}


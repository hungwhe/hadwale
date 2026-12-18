/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  meteordevelopment.meteorclient.events.world.TickEvent$Post
 *  meteordevelopment.meteorclient.settings.BoolSetting$Builder
 *  meteordevelopment.meteorclient.settings.IntSetting$Builder
 *  meteordevelopment.meteorclient.settings.Setting
 *  meteordevelopment.meteorclient.settings.SettingGroup
 *  meteordevelopment.meteorclient.utils.player.InvUtils
 *  net.minecraft.class_1268
 *  net.minecraft.class_1297
 *  net.minecraft.class_1657
 *  net.minecraft.class_1743
 *  net.minecraft.class_239
 *  net.minecraft.class_3966
 */
package com.pptaddon.addon.modules;

import com.pptaddon.addon.PPTAddon;
import com.pptaddon.addon.modules.PPTHandler;
import com.pptaddon.addon.modules.PPTModule;
import meteordevelopment.meteorclient.events.world.TickEvent;
import meteordevelopment.meteorclient.settings.BoolSetting;
import meteordevelopment.meteorclient.settings.IntSetting;
import meteordevelopment.meteorclient.settings.Setting;
import meteordevelopment.meteorclient.settings.SettingGroup;
import meteordevelopment.meteorclient.utils.player.InvUtils;
import net.minecraft.class_1268;
import net.minecraft.class_1297;
import net.minecraft.class_1657;
import net.minecraft.class_1743;
import net.minecraft.class_239;
import net.minecraft.class_3966;

public final class PPTShieldDisable
extends PPTModule {
    private final SettingGroup sgGeneral;
    private final Setting<Integer> hitDelay;
    private final Setting<Integer> switchDelay;
    private final Setting<Boolean> switchBack;
    private final Setting<Boolean> stun;
    private final Setting<Boolean> clickSimulation;
    private final Setting<Boolean> requireHoldAxe;
    private int previousSlot;
    private int hitClock;
    private int switchClock;

    public PPTShieldDisable() {
        super(PPTAddon.PPT_COMBAT, "PPTShieldDisable", "Switches to an axe and attacks players who are actively blocking.");
        this.sgGeneral = this.settings.getDefaultGroup();
        this.hitDelay = this.sgGeneral.add((Setting)((IntSetting.Builder)((IntSetting.Builder)((IntSetting.Builder)new IntSetting.Builder().name("hit-delay")).description("tick giua cac lan danh riu pha khien")).defaultValue((Object)0)).min(0).sliderMax(20).build());
        this.switchDelay = this.sgGeneral.add((Setting)((IntSetting.Builder)((IntSetting.Builder)((IntSetting.Builder)new IntSetting.Builder().name("switch-delay")).description("tick cho sau khi chuyen sang riu")).defaultValue((Object)0)).min(0).sliderMax(20).build());
        this.switchBack = this.sgGeneral.add((Setting)((BoolSetting.Builder)((BoolSetting.Builder)((BoolSetting.Builder)new BoolSetting.Builder().name("switch-back")).description("quay ve slot cu khi muc tieu ngung dung khien")).defaultValue((Object)true)).build());
        this.stun = this.sgGeneral.add((Setting)((BoolSetting.Builder)((BoolSetting.Builder)((BoolSetting.Builder)new BoolSetting.Builder().name("stun")).description("danh them 1 phat riu khi pha khien")).defaultValue((Object)false)).build());
        this.clickSimulation = this.sgGeneral.add((Setting)((BoolSetting.Builder)((BoolSetting.Builder)((BoolSetting.Builder)new BoolSetting.Builder().name("click-simulation")).description("chi chuyen sang riu va de cho click vat ly thuc hien cu danh")).defaultValue((Object)false)).build());
        this.requireHoldAxe = this.sgGeneral.add((Setting)((BoolSetting.Builder)((BoolSetting.Builder)((BoolSetting.Builder)new BoolSetting.Builder().name("hold-axe")).description("chi chay khi dang cam riu")).defaultValue((Object)false)).build());
        this.previousSlot = -1;
    }

    @Override
    public void onActivate() {
        this.previousSlot = -1;
        this.hitClock = (Integer)this.hitDelay.get();
        this.switchClock = (Integer)this.switchDelay.get();
        super.onActivate();
    }

    @Override
    public void onDeactivate() {
        this.restorePreviousSlot();
        super.onDeactivate();
    }

    @PPTHandler
    private void onTick(TickEvent.Post event) {
        class_1657 target;
        if (this.mc.field_1724 == null || this.mc.field_1687 == null || this.mc.field_1761 == null || this.mc.field_1755 != null) {
            this.restorePreviousSlot();
            return;
        }
        class_239 class_2392 = this.mc.field_1765;
        if (!(class_2392 instanceof class_3966)) {
            this.restorePreviousSlot();
            return;
        }
        class_3966 entityHit = (class_3966)class_2392;
        class_1297 class_12972 = entityHit.method_17782();
        if (!(class_12972 instanceof class_1657) || !(target = (class_1657)class_12972).method_6039()) {
            this.restorePreviousSlot();
            return;
        }
        if (this.mc.field_1724.method_6115()) {
            return;
        }
        if (((Boolean)this.requireHoldAxe.get()).booleanValue() && !(this.mc.field_1724.method_6047().method_7909() instanceof class_1743)) {
            return;
        }
        if (this.previousSlot == -1) {
            this.previousSlot = this.mc.field_1724.method_31548().method_67532();
        }
        if (!(this.mc.field_1724.method_6047().method_7909() instanceof class_1743)) {
            if (this.switchClock > 0) {
                --this.switchClock;
                return;
            }
            int axeSlot = this.findAxeSlot();
            if (axeSlot == -1) {
                this.restorePreviousSlot();
                return;
            }
            InvUtils.swap((int)axeSlot, (boolean)false);
            this.switchClock = (Integer)this.switchDelay.get();
            return;
        }
        if (this.switchClock > 0) {
            --this.switchClock;
            return;
        }
        if (this.hitClock > 0) {
            --this.hitClock;
            return;
        }
        if (((Boolean)this.clickSimulation.get()).booleanValue()) {
            return;
        }
        this.attack(target);
        if (((Boolean)this.stun.get()).booleanValue()) {
            this.attack(target);
        }
        this.hitClock = (Integer)this.hitDelay.get();
        this.switchClock = (Integer)this.switchDelay.get();
    }

    private void attack(class_1657 target) {
        this.mc.field_1761.method_2918((class_1657)this.mc.field_1724, (class_1297)target);
        this.mc.field_1724.method_6104(class_1268.field_5808);
    }

    private int findAxeSlot() {
        for (int slot = 0; slot < 9; ++slot) {
            if (!(this.mc.field_1724.method_31548().method_5438(slot).method_7909() instanceof class_1743)) continue;
            return slot;
        }
        return -1;
    }

    private void restorePreviousSlot() {
        if (this.previousSlot != -1 && ((Boolean)this.switchBack.get()).booleanValue() && this.mc.field_1724 != null && this.mc.field_1761 != null) {
            InvUtils.swap((int)this.previousSlot, (boolean)false);
        }
        this.previousSlot = -1;
        this.hitClock = (Integer)this.hitDelay.get();
        this.switchClock = (Integer)this.switchDelay.get();
    }
}


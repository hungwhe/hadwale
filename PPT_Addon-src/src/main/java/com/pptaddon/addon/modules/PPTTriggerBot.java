/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  meteordevelopment.meteorclient.events.world.TickEvent$Post
 *  meteordevelopment.meteorclient.settings.BoolSetting$Builder
 *  meteordevelopment.meteorclient.settings.IntSetting$Builder
 *  meteordevelopment.meteorclient.settings.Setting
 *  meteordevelopment.meteorclient.settings.SettingGroup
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
import net.minecraft.class_1268;
import net.minecraft.class_1297;
import net.minecraft.class_1657;
import net.minecraft.class_1743;
import net.minecraft.class_239;
import net.minecraft.class_3966;

public final class PPTTriggerBot
extends PPTModule {
    private final SettingGroup sgGeneral;
    private final Setting<Boolean> playersOnly;
    private final Setting<Integer> swordDelay;
    private final Setting<Integer> axeDelay;
    private final Setting<Boolean> swing;
    private long lastAttackTime;

    public PPTTriggerBot() {
        super(PPTAddon.PPT_COMBAT, "PPTTriggerBot", "Attacks a valid entity when the crosshair is directly over it.");
        this.sgGeneral = this.settings.getDefaultGroup();
        this.playersOnly = this.sgGeneral.add((Setting)((BoolSetting.Builder)((BoolSetting.Builder)((BoolSetting.Builder)new BoolSetting.Builder().name("players-only")).description("chi danh thuc the nguoi choi")).defaultValue((Object)true)).build());
        this.swordDelay = this.sgGeneral.add((Setting)((IntSetting.Builder)((IntSetting.Builder)((IntSetting.Builder)new IntSetting.Builder().name("sword-delay")).description("thoi gian tre giua cac lan danh khong phai riu (ms)")).defaultValue((Object)600)).min(0).sliderMax(1000).build());
        this.axeDelay = this.sgGeneral.add((Setting)((IntSetting.Builder)((IntSetting.Builder)((IntSetting.Builder)new IntSetting.Builder().name("axe-delay")).description("thoi gian tre giua cac lan danh bang riu (ms)")).defaultValue((Object)800)).min(0).sliderMax(1000).build());
        this.swing = this.sgGeneral.add((Setting)((BoolSetting.Builder)((BoolSetting.Builder)((BoolSetting.Builder)new BoolSetting.Builder().name("swing-hand")).description("hien thi hieu ung vung tay sau khi danh")).defaultValue((Object)true)).build());
    }

    @Override
    public void onActivate() {
        this.lastAttackTime = 0L;
        super.onActivate();
    }

    @PPTHandler
    private void onTick(TickEvent.Post event) {
        class_239 class_2392;
        if (this.mc.field_1724 == null || this.mc.field_1687 == null || this.mc.field_1761 == null || this.mc.field_1755 != null || !((class_2392 = this.mc.field_1765) instanceof class_3966)) {
            return;
        }
        class_3966 entityHit = (class_3966)class_2392;
        class_1297 target = entityHit.method_17782();
        if (target == this.mc.field_1724 || !target.method_5805() || target.method_31481()) {
            return;
        }
        if (((Boolean)this.playersOnly.get()).booleanValue() && !(target instanceof class_1657)) {
            return;
        }
        long delay = (this.mc.field_1724.method_6047().method_7909() instanceof class_1743 ? (Integer)this.axeDelay.get() : (Integer)this.swordDelay.get()).intValue();
        long now = System.currentTimeMillis();
        if (now - this.lastAttackTime < delay) {
            return;
        }
        this.mc.field_1761.method_2918((class_1657)this.mc.field_1724, target);
        if (((Boolean)this.swing.get()).booleanValue()) {
            this.mc.field_1724.method_6104(class_1268.field_5808);
        }
        this.lastAttackTime = now;
    }
}


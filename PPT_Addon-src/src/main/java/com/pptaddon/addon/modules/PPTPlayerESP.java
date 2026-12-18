/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  meteordevelopment.meteorclient.events.render.Render3DEvent
 *  meteordevelopment.meteorclient.renderer.ShapeMode
 *  meteordevelopment.meteorclient.settings.BoolSetting$Builder
 *  meteordevelopment.meteorclient.settings.ColorSetting$Builder
 *  meteordevelopment.meteorclient.settings.EnumSetting$Builder
 *  meteordevelopment.meteorclient.settings.IntSetting$Builder
 *  meteordevelopment.meteorclient.settings.Setting
 *  meteordevelopment.meteorclient.settings.SettingGroup
 *  meteordevelopment.meteorclient.utils.render.RenderUtils
 *  meteordevelopment.meteorclient.utils.render.color.Color
 *  meteordevelopment.meteorclient.utils.render.color.SettingColor
 *  net.minecraft.class_1297
 *  net.minecraft.class_1657
 *  net.minecraft.class_238
 *  net.minecraft.class_3532
 */
package com.pptaddon.addon.modules;

import com.pptaddon.addon.PPTAddon;
import com.pptaddon.addon.modules.PPTHandler;
import com.pptaddon.addon.modules.PPTModule;
import meteordevelopment.meteorclient.events.render.Render3DEvent;
import meteordevelopment.meteorclient.renderer.ShapeMode;
import meteordevelopment.meteorclient.settings.BoolSetting;
import meteordevelopment.meteorclient.settings.ColorSetting;
import meteordevelopment.meteorclient.settings.EnumSetting;
import meteordevelopment.meteorclient.settings.IntSetting;
import meteordevelopment.meteorclient.settings.Setting;
import meteordevelopment.meteorclient.settings.SettingGroup;
import meteordevelopment.meteorclient.utils.render.RenderUtils;
import meteordevelopment.meteorclient.utils.render.color.Color;
import meteordevelopment.meteorclient.utils.render.color.SettingColor;
import net.minecraft.class_1297;
import net.minecraft.class_1657;
import net.minecraft.class_238;
import net.minecraft.class_3532;

public final class PPTPlayerESP
extends PPTModule {
    private final SettingGroup sgRender;
    private final SettingGroup sgTracers;
    private final Setting<SettingColor> espColor;
    private final Setting<ShapeMode> shapeMode;
    private final Setting<Integer> renderDistance;
    private final Setting<Boolean> excludeSelf;
    private final Setting<Boolean> tracersEnabled;
    private final Setting<SettingColor> tracerColor;

    public PPTPlayerESP() {
        super(PPTAddon.PPT_ESP, "ppt-player-esp", "ESP nguoi choi - box + tracer, loai tru ban than");
        this.sgRender = this.settings.createGroup("Render");
        this.sgTracers = this.settings.createGroup("Tracers");
        this.espColor = this.sgRender.add((Setting)((ColorSetting.Builder)((ColorSetting.Builder)new ColorSetting.Builder().name("esp-color")).description("Mau box ESP nguoi choi")).defaultValue(new SettingColor(255, 25, 25, 80)).build());
        this.shapeMode = this.sgRender.add((Setting)((EnumSetting.Builder)((EnumSetting.Builder)((EnumSetting.Builder)new EnumSetting.Builder().name("shape-mode")).description("Kieu render ESP box")).defaultValue((Object)ShapeMode.Both)).build());
        this.renderDistance = this.sgRender.add((Setting)((IntSetting.Builder)((IntSetting.Builder)((IntSetting.Builder)new IntSetting.Builder().name("render-distance")).description("Khoang cach toi da de render nguoi choi (blocks)")).defaultValue((Object)128)).range(16, 512).sliderRange(16, 256).build());
        this.excludeSelf = this.sgRender.add((Setting)((BoolSetting.Builder)((BoolSetting.Builder)((BoolSetting.Builder)new BoolSetting.Builder().name("exclude-self")).description("Khong render ban than minh")).defaultValue((Object)true)).build());
        this.tracersEnabled = this.sgTracers.add((Setting)((BoolSetting.Builder)((BoolSetting.Builder)((BoolSetting.Builder)new BoolSetting.Builder().name("tracers-enabled")).description("Ve duong tracer toi nguoi choi")).defaultValue((Object)true)).build());
        this.tracerColor = this.sgTracers.add((Setting)((ColorSetting.Builder)((ColorSetting.Builder)((ColorSetting.Builder)new ColorSetting.Builder().name("tracer-color")).description("Mau tracer toi nguoi choi")).defaultValue(new SettingColor(255, 25, 25, 200)).visible(() -> (Boolean)this.tracersEnabled.get())).build());
    }

    @PPTHandler
    private void onRender(Render3DEvent event) {
        if (this.mc.field_1687 == null || this.mc.field_1724 == null) {
            return;
        }
        Color fill = new Color((Color)this.espColor.get());
        Color line = new Color((Color)this.espColor.get());
        line.a = 255;
        Color tracer = new Color((Color)this.tracerColor.get());
        int maxDist = (Integer)this.renderDistance.get();
        for (class_1657 player : this.mc.field_1687.method_18456()) {
            if (((Boolean)this.excludeSelf.get()).booleanValue() && player == this.mc.field_1724 || this.mc.field_1724.method_5739((class_1297)player) > (float)maxDist) continue;
            double x = class_3532.method_16436((double)event.tickDelta, (double)player.field_6038, (double)player.method_23317());
            double y = class_3532.method_16436((double)event.tickDelta, (double)player.field_5971, (double)player.method_23318());
            double z = class_3532.method_16436((double)event.tickDelta, (double)player.field_5989, (double)player.method_23321());
            float w = player.method_17681() / 2.0f;
            float h = player.method_17682();
            class_238 box = new class_238(x - (double)w, y, z - (double)w, x + (double)w, y + (double)h, z + (double)w);
            event.renderer.box(box, fill, line, (ShapeMode)this.shapeMode.get(), 0);
            if (!((Boolean)this.tracersEnabled.get()).booleanValue()) continue;
            event.renderer.line(RenderUtils.center.field_1352, RenderUtils.center.field_1351, RenderUtils.center.field_1350, x, y + (double)h / 2.0, z, tracer);
        }
    }
}


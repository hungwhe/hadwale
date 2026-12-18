/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  meteordevelopment.meteorclient.events.render.Render3DEvent
 *  meteordevelopment.meteorclient.events.world.TickEvent$Post
 *  meteordevelopment.meteorclient.renderer.ShapeMode
 *  meteordevelopment.meteorclient.settings.BoolSetting$Builder
 *  meteordevelopment.meteorclient.settings.ColorSetting$Builder
 *  meteordevelopment.meteorclient.settings.DoubleSetting$Builder
 *  meteordevelopment.meteorclient.settings.Setting
 *  meteordevelopment.meteorclient.settings.SettingGroup
 *  meteordevelopment.meteorclient.utils.render.color.Color
 *  meteordevelopment.meteorclient.utils.render.color.SettingColor
 *  net.minecraft.class_2246
 *  net.minecraft.class_2338
 *  net.minecraft.class_2350
 *  net.minecraft.class_238
 */
package com.pptaddon.addon.modules;

import com.pptaddon.addon.PPTAddon;
import com.pptaddon.addon.modules.PPTHandler;
import com.pptaddon.addon.modules.PPTModule;
import java.util.ArrayList;
import java.util.List;
import meteordevelopment.meteorclient.events.render.Render3DEvent;
import meteordevelopment.meteorclient.events.world.TickEvent;
import meteordevelopment.meteorclient.renderer.ShapeMode;
import meteordevelopment.meteorclient.settings.BoolSetting;
import meteordevelopment.meteorclient.settings.ColorSetting;
import meteordevelopment.meteorclient.settings.DoubleSetting;
import meteordevelopment.meteorclient.settings.Setting;
import meteordevelopment.meteorclient.settings.SettingGroup;
import meteordevelopment.meteorclient.utils.render.color.Color;
import meteordevelopment.meteorclient.utils.render.color.SettingColor;
import net.minecraft.class_2246;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_238;

public final class PPTPhaseESP
extends PPTModule {
    private static final class_2350[] HORIZONTAL_FACES = new class_2350[]{class_2350.field_11043, class_2350.field_11035, class_2350.field_11034, class_2350.field_11039};
    private final SettingGroup sgFill;
    private final SettingGroup sgOutline;
    private final SettingGroup sgBedrock;
    private final SettingGroup sgObsidian;
    private final SettingGroup sgAir;
    private final Setting<Boolean> fillEnabled;
    private final Setting<Double> fillHeight;
    private final Setting<Boolean> outlineEnabled;
    private final Setting<Double> outlineHeight;
    private final Setting<Boolean> bedrockEnabled;
    private final Setting<SettingColor> bedrockFillColor;
    private final Setting<SettingColor> bedrockOutlineColor;
    private final Setting<Boolean> obsidianEnabled;
    private final Setting<SettingColor> obsidianFillColor;
    private final Setting<SettingColor> obsidianOutlineColor;
    private final Setting<Boolean> airEnabled;
    private final Setting<SettingColor> airFillColor;
    private final Setting<SettingColor> airOutlineColor;
    private final List<PhaseBlock> phaseBlocks;
    private static final Color TRANSPARENT = new Color(0, 0, 0, 0);

    public PPTPhaseESP() {
        super(PPTAddon.PPT_ESP, "ppt-phase-esp", "Render ESP cac khoi Bedrock/Obsidian co the phase qua, phan loai theo khoi duoi day");
        this.sgFill = this.settings.createGroup("Fill");
        this.sgOutline = this.settings.createGroup("Outline");
        this.sgBedrock = this.settings.createGroup("Bedrock");
        this.sgObsidian = this.settings.createGroup("Obsidian");
        this.sgAir = this.settings.createGroup("Air");
        this.fillEnabled = this.sgFill.add((Setting)((BoolSetting.Builder)((BoolSetting.Builder)((BoolSetting.Builder)new BoolSetting.Builder().name("fill-enabled")).description("Bat render mau phu ben trong khoi phase")).defaultValue((Object)true)).build());
        this.fillHeight = this.sgFill.add((Setting)((DoubleSetting.Builder)((DoubleSetting.Builder)new DoubleSetting.Builder().name("fill-height")).description("Chieu cao mau phu, tinh tu day khoi")).defaultValue(1.0).range(-2.0, 2.0).sliderRange(-2.0, 2.0).build());
        this.outlineEnabled = this.sgOutline.add((Setting)((BoolSetting.Builder)((BoolSetting.Builder)((BoolSetting.Builder)new BoolSetting.Builder().name("outline-enabled")).description("Bat render vien quanh khoi phase")).defaultValue((Object)true)).build());
        this.outlineHeight = this.sgOutline.add((Setting)((DoubleSetting.Builder)((DoubleSetting.Builder)new DoubleSetting.Builder().name("outline-height")).description("Chieu cao vien, tinh tu day khoi")).defaultValue(1.0).range(-2.0, 2.0).sliderRange(-2.0, 2.0).build());
        this.bedrockEnabled = this.sgBedrock.add((Setting)((BoolSetting.Builder)((BoolSetting.Builder)((BoolSetting.Builder)new BoolSetting.Builder().name("bedrock-enabled")).description("Render khoi co day la Bedrock")).defaultValue((Object)true)).build());
        this.bedrockFillColor = this.sgBedrock.add((Setting)((ColorSetting.Builder)((ColorSetting.Builder)new ColorSetting.Builder().name("bedrock-fill-color")).description("Mau phu cho khoi day Bedrock")).defaultValue(new SettingColor(0, 255, 0, 50)).build());
        this.bedrockOutlineColor = this.sgBedrock.add((Setting)((ColorSetting.Builder)((ColorSetting.Builder)new ColorSetting.Builder().name("bedrock-outline-color")).description("Mau vien cho khoi day Bedrock")).defaultValue(new SettingColor(0, 255, 0, 255)).build());
        this.obsidianEnabled = this.sgObsidian.add((Setting)((BoolSetting.Builder)((BoolSetting.Builder)((BoolSetting.Builder)new BoolSetting.Builder().name("obsidian-enabled")).description("Render khoi co day la Obsidian")).defaultValue((Object)true)).build());
        this.obsidianFillColor = this.sgObsidian.add((Setting)((ColorSetting.Builder)((ColorSetting.Builder)new ColorSetting.Builder().name("obsidian-fill-color")).description("Mau phu cho khoi day Obsidian")).defaultValue(new SettingColor(255, 255, 0, 50)).build());
        this.obsidianOutlineColor = this.sgObsidian.add((Setting)((ColorSetting.Builder)((ColorSetting.Builder)new ColorSetting.Builder().name("obsidian-outline-color")).description("Mau vien cho khoi day Obsidian")).defaultValue(new SettingColor(255, 255, 0, 255)).build());
        this.airEnabled = this.sgAir.add((Setting)((BoolSetting.Builder)((BoolSetting.Builder)((BoolSetting.Builder)new BoolSetting.Builder().name("air-enabled")).description("Render khoi co day la Air (roi xuong khoang khong)")).defaultValue((Object)true)).build());
        this.airFillColor = this.sgAir.add((Setting)((ColorSetting.Builder)((ColorSetting.Builder)new ColorSetting.Builder().name("air-fill-color")).description("Mau phu cho khoi day Air")).defaultValue(new SettingColor(255, 0, 0, 50)).build());
        this.airOutlineColor = this.sgAir.add((Setting)((ColorSetting.Builder)((ColorSetting.Builder)new ColorSetting.Builder().name("air-outline-color")).description("Mau vien cho khoi day Air")).defaultValue(new SettingColor(255, 0, 0, 255)).build());
        this.phaseBlocks = new ArrayList<PhaseBlock>();
    }

    @Override
    public void onDeactivate() {
        this.phaseBlocks.clear();
        super.onDeactivate();
    }

    @PPTHandler
    private void onTick(TickEvent.Post event) {
        this.phaseBlocks.clear();
        if (this.mc.field_1724 == null || this.mc.field_1687 == null) {
            return;
        }
        class_2338 playerPos = this.mc.field_1724.method_24515();
        for (class_2350 direction : HORIZONTAL_FACES) {
            PhaseType type;
            boolean isBedrockOrObsidian;
            class_2338 offsetPos = playerPos.method_10093(direction);
            boolean bl = isBedrockOrObsidian = this.mc.field_1687.method_8320(offsetPos).method_27852(class_2246.field_9987) || this.mc.field_1687.method_8320(offsetPos).method_27852(class_2246.field_10540);
            if (!isBedrockOrObsidian || (type = this.phaseTypeOf(offsetPos)) == null) continue;
            this.phaseBlocks.add(new PhaseBlock(new class_238(offsetPos), type));
        }
    }

    @PPTHandler
    private void onRender(Render3DEvent event) {
        if (this.phaseBlocks.isEmpty()) {
            return;
        }
        for (PhaseBlock phaseBlock : this.phaseBlocks) {
            class_238 box = phaseBlock.box;
            if (((Boolean)this.fillEnabled.get()).booleanValue()) {
                class_238 fillBox = new class_238(box.field_1323, box.field_1322, box.field_1321, box.field_1320, box.field_1322 + (Double)this.fillHeight.get(), box.field_1324);
                Color fill = this.fillColorFor(phaseBlock.type);
                event.renderer.box(fillBox, fill, TRANSPARENT, ShapeMode.Sides, 0);
            }
            if (!((Boolean)this.outlineEnabled.get()).booleanValue()) continue;
            class_238 outlineBox = new class_238(box.field_1323, box.field_1322, box.field_1321, box.field_1320, box.field_1322 + (Double)this.outlineHeight.get(), box.field_1324);
            Color outline = this.outlineColorFor(phaseBlock.type);
            event.renderer.box(outlineBox, TRANSPARENT, outline, ShapeMode.Lines, 0);
        }
    }

    private Color fillColorFor(PhaseType type) {
        return switch (type.ordinal()) {
            default -> throw new MatchException(null, null);
            case 0 -> new Color((Color)this.bedrockFillColor.get());
            case 1 -> new Color((Color)this.obsidianFillColor.get());
            case 2 -> new Color((Color)this.airFillColor.get());
        };
    }

    private Color outlineColorFor(PhaseType type) {
        return switch (type.ordinal()) {
            default -> throw new MatchException(null, null);
            case 0 -> new Color((Color)this.bedrockOutlineColor.get());
            case 1 -> new Color((Color)this.obsidianOutlineColor.get());
            case 2 -> new Color((Color)this.airOutlineColor.get());
        };
    }

    private PhaseType phaseTypeOf(class_2338 pos) {
        class_2338 below = pos.method_10074();
        if (((Boolean)this.bedrockEnabled.get()).booleanValue() && this.mc.field_1687.method_8320(below).method_27852(class_2246.field_9987)) {
            return PhaseType.BEDROCK;
        }
        if (((Boolean)this.obsidianEnabled.get()).booleanValue() && this.mc.field_1687.method_8320(below).method_27852(class_2246.field_10540)) {
            return PhaseType.OBSIDIAN;
        }
        if (((Boolean)this.airEnabled.get()).booleanValue() && this.mc.field_1687.method_8320(below).method_26215()) {
            return PhaseType.AIR;
        }
        return null;
    }

    private static enum PhaseType {
        BEDROCK,
        OBSIDIAN,
        AIR;

    }

    private record PhaseBlock(class_238 box, PhaseType type) {
    }
}


/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  meteordevelopment.meteorclient.events.packets.PacketEvent$Receive
 *  meteordevelopment.meteorclient.events.world.TickEvent$Pre
 *  meteordevelopment.meteorclient.settings.BoolSetting$Builder
 *  meteordevelopment.meteorclient.settings.DoubleSetting$Builder
 *  meteordevelopment.meteorclient.settings.EnumSetting$Builder
 *  meteordevelopment.meteorclient.settings.Setting
 *  meteordevelopment.meteorclient.settings.SettingGroup
 *  net.minecraft.class_2338
 *  net.minecraft.class_2350
 *  net.minecraft.class_243
 *  net.minecraft.class_2596
 *  net.minecraft.class_2708
 *  net.minecraft.class_2743
 *  net.minecraft.class_2828$class_2830
 *  net.minecraft.class_2846
 *  net.minecraft.class_2846$class_2847
 */
package com.pptaddon.addon.modules;

import com.pptaddon.addon.PPTAddon;
import com.pptaddon.addon.bridge.VelocityPlusPlusBridge;
import com.pptaddon.addon.modules.PPTHandler;
import com.pptaddon.addon.modules.PPTModule;
import meteordevelopment.meteorclient.events.packets.PacketEvent;
import meteordevelopment.meteorclient.events.world.TickEvent;
import meteordevelopment.meteorclient.settings.BoolSetting;
import meteordevelopment.meteorclient.settings.DoubleSetting;
import meteordevelopment.meteorclient.settings.EnumSetting;
import meteordevelopment.meteorclient.settings.Setting;
import meteordevelopment.meteorclient.settings.SettingGroup;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_243;
import net.minecraft.class_2596;
import net.minecraft.class_2708;
import net.minecraft.class_2743;
import net.minecraft.class_2828;
import net.minecraft.class_2846;

public final class PPTVelocityPlusPlus
extends PPTModule {
    private final SettingGroup sgGeneral;
    private final SettingGroup sgJump;
    private final SettingGroup sgPause;
    private final Setting<Mode> mode;
    private final Setting<Double> horizontal;
    private final Setting<Double> vertical;
    private final Setting<Boolean> explosions;
    private final Setting<Boolean> push;
    private final Setting<Boolean> liquids;
    private final Setting<JumpMode> jumpMode;
    private final Setting<Double> motion;
    private final Setting<Boolean> fail;
    private final Setting<Double> failRate;
    private final Setting<Double> jumpRate;
    private final Setting<Boolean> pauseOnFlag;
    private boolean doJump;
    private boolean failJump;
    private boolean skip;
    private boolean flag;
    private int grimTicks;
    private int ccCooldown;
    private boolean paused;

    public PPTVelocityPlusPlus() {
        super(PPTAddon.PPT_COMBAT, "velocity++", "Modifies player velocity.");
        this.sgGeneral = this.settings.getDefaultGroup();
        this.sgJump = this.settings.createGroup("Jump");
        this.sgPause = this.settings.createGroup("Pause");
        this.mode = this.sgGeneral.add((Setting)((EnumSetting.Builder)((EnumSetting.Builder)((EnumSetting.Builder)new EnumSetting.Builder().name("mode")).description("Velocity mode.")).defaultValue((Object)Mode.Custom)).build());
        this.horizontal = this.sgGeneral.add((Setting)((DoubleSetting.Builder)((DoubleSetting.Builder)((DoubleSetting.Builder)new DoubleSetting.Builder().name("horizontal")).description("Horizontal velocity percentage.")).defaultValue(0.0).range(0.0, 100.0).sliderRange(0.0, 100.0).visible(() -> this.mode.get() == Mode.Custom || this.mode.get() == Mode.Jump)).build());
        this.vertical = this.sgGeneral.add((Setting)((DoubleSetting.Builder)((DoubleSetting.Builder)((DoubleSetting.Builder)new DoubleSetting.Builder().name("vertical")).description("Vertical velocity percentage.")).defaultValue(40.0).range(0.0, 100.0).sliderRange(0.0, 100.0).visible(() -> this.mode.get() == Mode.Custom)).build());
        this.explosions = this.sgGeneral.add((Setting)((BoolSetting.Builder)((BoolSetting.Builder)((BoolSetting.Builder)new BoolSetting.Builder().name("explosions")).description("Cancels explosion knockback.")).defaultValue((Object)true)).build());
        this.push = this.sgGeneral.add((Setting)((BoolSetting.Builder)((BoolSetting.Builder)((BoolSetting.Builder)new BoolSetting.Builder().name("push")).description("Cancels entity push-out from blocks.")).defaultValue((Object)true)).build());
        this.liquids = this.sgGeneral.add((Setting)((BoolSetting.Builder)((BoolSetting.Builder)((BoolSetting.Builder)new BoolSetting.Builder().name("liquids")).description("Cancels flowing-liquid velocity.")).defaultValue((Object)true)).build());
        this.jumpMode = this.sgJump.add((Setting)((EnumSetting.Builder)((EnumSetting.Builder)((EnumSetting.Builder)((EnumSetting.Builder)new EnumSetting.Builder().name("jump-mode")).description("How to jump on hit.")).defaultValue((Object)JumpMode.Jump)).visible(() -> this.mode.get() == Mode.Jump)).build());
        this.motion = this.sgJump.add((Setting)((DoubleSetting.Builder)((DoubleSetting.Builder)((DoubleSetting.Builder)new DoubleSetting.Builder().name("motion")).description("Vertical motion for Motion and Both modes.")).defaultValue(0.42).range(0.1, 1.0).sliderRange(0.1, 1.0).visible(() -> this.mode.get() == Mode.Jump)).build());
        this.fail = this.sgJump.add((Setting)((BoolSetting.Builder)((BoolSetting.Builder)((BoolSetting.Builder)((BoolSetting.Builder)new BoolSetting.Builder().name("smart-fail")).description("Randomly fails some jumps.")).defaultValue((Object)true)).visible(() -> this.mode.get() == Mode.Jump)).build());
        this.failRate = this.sgJump.add((Setting)((DoubleSetting.Builder)((DoubleSetting.Builder)((DoubleSetting.Builder)new DoubleSetting.Builder().name("fail-rate")).description("Chance to fail a jump.")).defaultValue(0.3).range(0.0, 1.0).sliderRange(0.0, 1.0).visible(() -> this.mode.get() == Mode.Jump && (Boolean)this.fail.get() != false)).build());
        this.jumpRate = this.sgJump.add((Setting)((DoubleSetting.Builder)((DoubleSetting.Builder)((DoubleSetting.Builder)new DoubleSetting.Builder().name("fail-jump-rate")).description("Chance to actually jump after failing.")).defaultValue(0.25).range(0.0, 1.0).sliderRange(0.0, 1.0).visible(() -> this.mode.get() == Mode.Jump && (Boolean)this.fail.get() != false)).build());
        this.pauseOnFlag = this.sgPause.add((Setting)((BoolSetting.Builder)((BoolSetting.Builder)((BoolSetting.Builder)new BoolSetting.Builder().name("pause-on-flag")).description("Pause velocity when Grim detects cheating.")).defaultValue((Object)true)).build());
    }

    @Override
    public void onActivate() {
        VelocityPlusPlusBridge.install((Object)this, () -> this.push.get(), () -> this.liquids.get(), this::shouldCancelExplosion, this::shouldScaleVelocity);
        this.grimTicks = 0;
        this.paused = false;
        super.onActivate();
    }

    @Override
    public void onDeactivate() {
        VelocityPlusPlusBridge.uninstall((Object)this);
        this.paused = false;
        super.onDeactivate();
    }

    private boolean shouldCancelExplosion() {
        return (Boolean)this.explosions.get() != false && (this.mode.get() == Mode.Cancel || this.mode.get() == Mode.Grim) && !this.paused;
    }

    private boolean shouldScaleVelocity() {
        if (this.paused) {
            return false;
        }
        return switch (((Mode)((Object)this.mode.get())).ordinal()) {
            case 0 -> {
                if ((Double)this.horizontal.get() != 100.0 || (Double)this.vertical.get() != 100.0) {
                    yield true;
                }
                yield false;
            }
            case 2 -> {
                if ((Double)this.horizontal.get() != 100.0) {
                    yield true;
                }
                yield false;
            }
            default -> false;
        };
    }

    @PPTHandler
    private void onPacketReceive(PacketEvent.Receive event) {
        if (this.mc.field_1724 == null) {
            return;
        }
        if (this.paused && !this.flag) {
            this.paused = false;
        }
        if (this.flag && ((Boolean)this.pauseOnFlag.get()).booleanValue()) {
            this.paused = true;
            return;
        }
        class_2596 class_25962 = event.packet;
        if (class_25962 instanceof class_2743) {
            class_2743 packet = (class_2743)class_25962;
            if (packet.method_11818() != this.mc.field_1724.method_5628()) {
                return;
            }
            switch (((Mode)((Object)this.mode.get())).ordinal()) {
                case 0: {
                    int h = ((Double)this.horizontal.get()).intValue();
                    int v = ((Double)this.vertical.get()).intValue();
                    if (h == 0 && v == 0) {
                        event.setCancelled(true);
                        return;
                    }
                    class_243 vel = PPTVelocityPlusPlus.scaleVelocity(packet.method_73085(), h, v);
                    this.mc.field_1724.method_18799(vel);
                    event.setCancelled(true);
                    break;
                }
                case 1: {
                    event.setCancelled(true);
                    break;
                }
                case 2: {
                    int h = ((Double)this.horizontal.get()).intValue();
                    if (h == 0) {
                        event.setCancelled(true);
                        return;
                    }
                    class_243 vel = PPTVelocityPlusPlus.scaleVelocity(packet.method_73085(), h, 100);
                    this.mc.field_1724.method_18799(vel);
                    event.setCancelled(true);
                    break;
                }
                case 3: {
                    if (this.paused) break;
                    event.setCancelled(true);
                    this.flag = true;
                }
            }
        }
        if (event.packet instanceof class_2708 && this.mode.get() == Mode.Grim) {
            this.ccCooldown = 5;
        }
    }

    @PPTHandler
    private void onTick(TickEvent.Pre event) {
        if (this.mc.field_1724 == null) {
            return;
        }
        switch (((Mode)((Object)this.mode.get())).ordinal()) {
            case 2: {
                if (!this.failJump && this.mc.field_1724.field_6235 <= 6 || !this.mc.field_1724.method_24828()) break;
                if (this.failJump) {
                    this.failJump = false;
                }
                if (!this.doJump) {
                    this.skip = true;
                }
                if (((Boolean)this.fail.get()).booleanValue() && Math.random() <= (Double)this.failRate.get()) {
                    if (Math.random() <= (Double)this.jumpRate.get()) {
                        this.doJump = true;
                        this.failJump = true;
                    } else {
                        this.doJump = false;
                        this.failJump = false;
                    }
                } else {
                    this.doJump = true;
                    this.failJump = false;
                }
                if (this.skip) {
                    this.skip = false;
                    return;
                }
                switch (((JumpMode)((Object)this.jumpMode.get())).ordinal()) {
                    case 1: {
                        this.mc.field_1724.method_6043();
                        break;
                    }
                    case 0: {
                        this.mc.field_1724.method_18800(this.mc.field_1724.method_18798().method_10216(), ((Double)this.motion.get()).doubleValue(), this.mc.field_1724.method_18798().method_10215());
                        break;
                    }
                    case 2: {
                        this.mc.field_1724.method_6043();
                        this.mc.field_1724.method_18800(this.mc.field_1724.method_18798().method_10216(), ((Double)this.motion.get()).doubleValue(), this.mc.field_1724.method_18798().method_10215());
                    }
                }
                break;
            }
            case 3: {
                if (!this.flag) break;
                if (this.ccCooldown <= 0) {
                    this.mc.method_1562().method_52787((class_2596)new class_2828.class_2830(this.mc.field_1724.method_23317(), this.mc.field_1724.method_23318(), this.mc.field_1724.method_23321(), this.mc.field_1724.method_36454(), this.mc.field_1724.method_36455(), this.mc.field_1724.method_24828(), false));
                    this.mc.method_1562().method_52787((class_2596)new class_2846(class_2846.class_2847.field_12973, class_2338.method_49637((double)this.mc.field_1724.method_23317(), (double)this.mc.field_1724.method_23318(), (double)this.mc.field_1724.method_23321()), class_2350.field_11033));
                }
                this.flag = false;
            }
        }
        if (this.grimTicks > 0) {
            --this.grimTicks;
        }
        if (this.ccCooldown > 0) {
            --this.ccCooldown;
        }
        if (this.mode.get() == Mode.Grim && this.grimTicks > 0) {
            --this.grimTicks;
        }
    }

    public static class_243 scaleVelocity(class_243 incoming, int horizontal, int vertical) {
        if (horizontal == 0 && vertical == 0) {
            return class_243.field_1353;
        }
        double h = (double)horizontal / 100.0;
        double v = (double)vertical / 100.0;
        return new class_243(incoming.field_1352 * h, incoming.field_1351 * v, incoming.field_1350 * h);
    }

    public static enum Mode {
        Custom,
        Cancel,
        Jump,
        Grim;

    }

    public static enum JumpMode {
        Motion,
        Jump,
        Both;

    }
}


/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  meteordevelopment.meteorclient.events.packets.PacketEvent$Receive
 *  meteordevelopment.meteorclient.events.world.TickEvent$Pre
 *  meteordevelopment.meteorclient.mixininterface.IExplosionS2CPacket
 *  meteordevelopment.meteorclient.settings.BoolSetting$Builder
 *  meteordevelopment.meteorclient.settings.DoubleSetting$Builder
 *  meteordevelopment.meteorclient.settings.EnumSetting$Builder
 *  meteordevelopment.meteorclient.settings.Setting
 *  meteordevelopment.meteorclient.settings.SettingGroup
 *  net.minecraft.class_1297
 *  net.minecraft.class_1922
 *  net.minecraft.class_2338
 *  net.minecraft.class_2350
 *  net.minecraft.class_238
 *  net.minecraft.class_243
 *  net.minecraft.class_2596
 *  net.minecraft.class_265
 *  net.minecraft.class_2664
 *  net.minecraft.class_2680
 *  net.minecraft.class_2708
 *  net.minecraft.class_2743
 *  net.minecraft.class_2828$class_2830
 *  net.minecraft.class_2846
 *  net.minecraft.class_2846$class_2847
 *  net.minecraft.class_3532
 */
package com.pptaddon.addon.modules;

import com.pptaddon.addon.PPTAddon;
import com.pptaddon.addon.bridge.VelocityPlusPlusBridge;
import com.pptaddon.addon.modules.PPTHandler;
import com.pptaddon.addon.modules.PPTModule;
import java.lang.reflect.Field;
import java.util.Optional;
import meteordevelopment.meteorclient.events.packets.PacketEvent;
import meteordevelopment.meteorclient.events.world.TickEvent;
import meteordevelopment.meteorclient.mixininterface.IExplosionS2CPacket;
import meteordevelopment.meteorclient.settings.BoolSetting;
import meteordevelopment.meteorclient.settings.DoubleSetting;
import meteordevelopment.meteorclient.settings.EnumSetting;
import meteordevelopment.meteorclient.settings.Setting;
import meteordevelopment.meteorclient.settings.SettingGroup;
import net.minecraft.class_1297;
import net.minecraft.class_1922;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_238;
import net.minecraft.class_243;
import net.minecraft.class_2596;
import net.minecraft.class_265;
import net.minecraft.class_2664;
import net.minecraft.class_2680;
import net.minecraft.class_2708;
import net.minecraft.class_2743;
import net.minecraft.class_2828;
import net.minecraft.class_2846;
import net.minecraft.class_3532;

public final class PPTVelocity
extends PPTModule {
    private final SettingGroup sgGeneral;
    private final SettingGroup sgJump;
    private final SettingGroup sgGrim;
    private final Setting<Mode> mode;
    private final Setting<Double> horizontal;
    private final Setting<Double> vertical;
    private final Setting<Boolean> onlyOnGround;
    private final Setting<Boolean> explosions;
    private final Setting<Boolean> push;
    private final Setting<Boolean> liquids;
    private final Setting<Boolean> conceal;
    private final Setting<Double> fallDistance;
    private final Setting<JumpMode> jumpMode;
    private final Setting<Double> motion;
    private final Setting<Boolean> fail;
    private final Setting<Double> failRate;
    private final Setting<Double> jumpRate;
    private final Setting<Boolean> pauseOnFlag;
    private final Setting<Boolean> onlyPhased;
    private final Setting<Boolean> onlyWhenHeadCovered;
    private boolean doJump;
    private boolean failJump;
    private boolean skip;
    private boolean flag;
    private int grimTicks;
    private int ccCooldown;
    private boolean paused;
    private boolean pendingConcealment;
    private static final Field KNOCKBACK_FIELD = PPTVelocity.findKnockbackField();

    public PPTVelocity() {
        super(PPTAddon.PPT_COMBAT, "ppt-velocity", "Modifies player velocity (port day du tu Night-Client VelocityModule vao PPTVelocityPlusPlus cu).");
        this.sgGeneral = this.settings.getDefaultGroup();
        this.sgJump = this.settings.createGroup("Jump");
        this.sgGrim = this.settings.createGroup("Grim");
        this.mode = this.sgGeneral.add((Setting)((EnumSetting.Builder)((EnumSetting.Builder)((EnumSetting.Builder)new EnumSetting.Builder().name("mode")).description("Velocity mode.")).defaultValue((Object)Mode.Custom)).build());
        this.horizontal = this.sgGeneral.add((Setting)((DoubleSetting.Builder)((DoubleSetting.Builder)((DoubleSetting.Builder)new DoubleSetting.Builder().name("horizontal")).description("Horizontal velocity percentage.")).defaultValue(0.0).range(0.0, 100.0).sliderRange(0.0, 100.0).visible(() -> this.mode.get() == Mode.Custom || this.mode.get() == Mode.Jump || this.mode.get() == Mode.Walls)).build());
        this.vertical = this.sgGeneral.add((Setting)((DoubleSetting.Builder)((DoubleSetting.Builder)((DoubleSetting.Builder)new DoubleSetting.Builder().name("vertical")).description("Vertical velocity percentage.")).defaultValue(40.0).range(0.0, 100.0).sliderRange(0.0, 100.0).visible(() -> this.mode.get() == Mode.Custom || this.mode.get() == Mode.Walls)).build());
        this.onlyOnGround = this.sgGeneral.add((Setting)((BoolSetting.Builder)((BoolSetting.Builder)((BoolSetting.Builder)((BoolSetting.Builder)new BoolSetting.Builder().name("only-on-ground")).description("Walls mode: chi giam knockback khi dang phased VA dang o duoi dat.")).defaultValue((Object)false)).visible(() -> this.mode.get() == Mode.Walls)).build());
        this.explosions = this.sgGeneral.add((Setting)((BoolSetting.Builder)((BoolSetting.Builder)((BoolSetting.Builder)new BoolSetting.Builder().name("explosions")).description("Scale/huy knockback no (explosion) giong het cach xu ly velocity thuong.")).defaultValue((Object)true)).build());
        this.push = this.sgGeneral.add((Setting)((BoolSetting.Builder)((BoolSetting.Builder)((BoolSetting.Builder)new BoolSetting.Builder().name("push")).description("Cancels entity push-out from blocks. (Can mixin rieng de hoat dong that \u2014 xem doc file.)")).defaultValue((Object)true)).build());
        this.liquids = this.sgGeneral.add((Setting)((BoolSetting.Builder)((BoolSetting.Builder)((BoolSetting.Builder)new BoolSetting.Builder().name("liquids")).description("Cancels flowing-liquid velocity. (Can mixin rieng de hoat dong that \u2014 xem doc file.)")).defaultValue((Object)true)).build());
        this.conceal = this.sgGeneral.add((Setting)((BoolSetting.Builder)((BoolSetting.Builder)((BoolSetting.Builder)new BoolSetting.Builder().name("conceal")).description("Bo qua goi velocity gia 0-0-0 ma server gui ngay sau 1 lan setback/resync (PlayerPositionLookS2CPacket), de khong lo hanh vi scale/huy bat thuong.")).defaultValue((Object)false)).build());
        this.fallDistance = this.sgGeneral.add((Setting)((DoubleSetting.Builder)((DoubleSetting.Builder)new DoubleSetting.Builder().name("fall-distance")).description("Tam dung toan bo xu ly velocity khi dang roi cao hon nguong nay (block). 0 = tat.")).defaultValue(10.0).range(0.0, 50.0).sliderRange(0.0, 50.0).build());
        this.jumpMode = this.sgJump.add((Setting)((EnumSetting.Builder)((EnumSetting.Builder)((EnumSetting.Builder)((EnumSetting.Builder)new EnumSetting.Builder().name("jump-mode")).description("How to jump on hit.")).defaultValue((Object)JumpMode.Jump)).visible(() -> this.mode.get() == Mode.Jump)).build());
        this.motion = this.sgJump.add((Setting)((DoubleSetting.Builder)((DoubleSetting.Builder)((DoubleSetting.Builder)new DoubleSetting.Builder().name("motion")).description("Vertical motion for Motion and Both modes.")).defaultValue(0.42).range(0.1, 1.0).sliderRange(0.1, 1.0).visible(() -> this.mode.get() == Mode.Jump)).build());
        this.fail = this.sgJump.add((Setting)((BoolSetting.Builder)((BoolSetting.Builder)((BoolSetting.Builder)((BoolSetting.Builder)new BoolSetting.Builder().name("smart-fail")).description("Randomly fails some jumps.")).defaultValue((Object)true)).visible(() -> this.mode.get() == Mode.Jump)).build());
        this.failRate = this.sgJump.add((Setting)((DoubleSetting.Builder)((DoubleSetting.Builder)((DoubleSetting.Builder)new DoubleSetting.Builder().name("fail-rate")).description("Chance to fail a jump.")).defaultValue(0.3).range(0.0, 1.0).sliderRange(0.0, 1.0).visible(() -> this.mode.get() == Mode.Jump && (Boolean)this.fail.get() != false)).build());
        this.jumpRate = this.sgJump.add((Setting)((DoubleSetting.Builder)((DoubleSetting.Builder)((DoubleSetting.Builder)new DoubleSetting.Builder().name("fail-jump-rate")).description("Chance to actually jump after failing.")).defaultValue(0.25).range(0.0, 1.0).sliderRange(0.0, 1.0).visible(() -> this.mode.get() == Mode.Jump && (Boolean)this.fail.get() != false)).build());
        this.pauseOnFlag = this.sgGrim.add((Setting)((BoolSetting.Builder)((BoolSetting.Builder)((BoolSetting.Builder)((BoolSetting.Builder)new BoolSetting.Builder().name("pause-on-flag")).description("Pause velocity when Grim detects cheating.")).defaultValue((Object)true)).visible(() -> this.mode.get() == Mode.Grim)).build());
        this.onlyPhased = this.sgGrim.add((Setting)((BoolSetting.Builder)((BoolSetting.Builder)((BoolSetting.Builder)((BoolSetting.Builder)new BoolSetting.Builder().name("only-phased")).description("Grim mode: chi giam knockback khi dang phased (lot vao khoi).")).defaultValue((Object)false)).visible(() -> this.mode.get() == Mode.Grim)).build());
        this.onlyWhenHeadCovered = this.sgGrim.add((Setting)((BoolSetting.Builder)((BoolSetting.Builder)((BoolSetting.Builder)((BoolSetting.Builder)new BoolSetting.Builder().name("only-when-head-covered")).description("Grim mode: chi giam knockback khi co khoi o tren dau.")).defaultValue((Object)false)).visible(() -> this.mode.get() == Mode.Grim)).build());
    }

    @Override
    public void onActivate() {
        VelocityPlusPlusBridge.install((Object)this, () -> this.push.get(), () -> this.liquids.get(), this::shouldCancelExplosion, this::shouldScaleVelocity);
        this.grimTicks = 0;
        this.paused = false;
        this.pendingConcealment = false;
        super.onActivate();
    }

    @Override
    public void onDeactivate() {
        VelocityPlusPlusBridge.uninstall((Object)this);
        this.paused = false;
        this.pendingConcealment = false;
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
            case 0, 4 -> {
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
        class_2743 packet;
        class_2596 class_25962;
        if (this.mc.field_1724 == null) {
            return;
        }
        if ((Double)this.fallDistance.get() > 0.0 && this.mc.field_1724.field_6017 >= (Double)this.fallDistance.get()) {
            return;
        }
        if (this.paused && !this.flag) {
            this.paused = false;
        }
        if (this.flag && this.mode.get() == Mode.Grim && ((Boolean)this.pauseOnFlag.get()).booleanValue()) {
            this.paused = true;
            return;
        }
        if (event.packet instanceof class_2708) {
            if (this.mode.get() == Mode.Grim) {
                this.ccCooldown = 5;
            }
            if (((Boolean)this.conceal.get()).booleanValue()) {
                this.pendingConcealment = true;
            }
        }
        if ((class_25962 = event.packet) instanceof class_2743) {
            packet = (class_2743)class_25962;
            if (packet.method_11818() != this.mc.field_1724.method_5628()) {
                return;
            }
            class_243 incoming = packet.method_73085();
            if (this.pendingConcealment && incoming.field_1352 == 0.0 && incoming.field_1351 == 0.0 && incoming.field_1350 == 0.0) {
                this.pendingConcealment = false;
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
                    this.mc.field_1724.method_18799(PPTVelocity.scaleVelocity(incoming, h, v));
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
                    this.mc.field_1724.method_18799(PPTVelocity.scaleVelocity(incoming, h, 100));
                    event.setCancelled(true);
                    break;
                }
                case 4: {
                    if (!this.isPhased((class_1297)this.mc.field_1724) || ((Boolean)this.onlyOnGround.get()).booleanValue() && !this.mc.field_1724.method_24828()) {
                        return;
                    }
                    int h = ((Double)this.horizontal.get()).intValue();
                    int v = ((Double)this.vertical.get()).intValue();
                    if (h == 0 && v == 0) {
                        event.setCancelled(true);
                        return;
                    }
                    this.mc.field_1724.method_18799(PPTVelocity.scaleVelocity(incoming, h, v));
                    event.setCancelled(true);
                    break;
                }
                case 3: {
                    if (((Boolean)this.onlyPhased.get()).booleanValue() && !this.isPhased((class_1297)this.mc.field_1724)) {
                        return;
                    }
                    if (((Boolean)this.onlyWhenHeadCovered.get()).booleanValue() && !this.headCovered()) {
                        return;
                    }
                    if (this.paused) break;
                    event.setCancelled(true);
                    this.flag = true;
                }
            }
        }
        if (((Boolean)this.explosions.get()).booleanValue() && (class_25962 = event.packet) instanceof class_2664) {
            packet = (class_2664)class_25962;
            switch (((Mode)((Object)this.mode.get())).ordinal()) {
                case 0: {
                    this.scaleExplosion((class_2664)packet);
                    break;
                }
                case 1: {
                    event.setCancelled(true);
                    break;
                }
                case 4: {
                    if (!this.isPhased((class_1297)this.mc.field_1724)) break;
                    this.scaleExplosion((class_2664)packet);
                    break;
                }
                case 3: {
                    if (((Boolean)this.onlyPhased.get()).booleanValue() && !this.isPhased((class_1297)this.mc.field_1724)) {
                        return;
                    }
                    if (((Boolean)this.onlyWhenHeadCovered.get()).booleanValue() && !this.headCovered()) {
                        return;
                    }
                    if (this.paused) break;
                    this.scaleExplosion((class_2664)packet);
                    this.flag = true;
                    break;
                }
            }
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
                break;
            }
        }
        if (this.grimTicks > 0) {
            --this.grimTicks;
        }
        if (this.ccCooldown > 0) {
            --this.ccCooldown;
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

    private static Field findKnockbackField() {
        try {
            for (Field f : class_2664.class.getDeclaredFields()) {
                if (f.getType() != Optional.class) continue;
                f.setAccessible(true);
                return f;
            }
        }
        catch (Throwable throwable) {
            // empty catch block
        }
        return null;
    }

    private void scaleExplosion(class_2664 packet) {
        Optional raw;
        if (KNOCKBACK_FIELD == null) {
            return;
        }
        try {
            raw = (Optional)KNOCKBACK_FIELD.get(packet);
        }
        catch (Throwable ignored) {
            return;
        }
        if (raw == null || raw.isEmpty()) {
            return;
        }
        Object t = raw.get();
        if (!(t instanceof class_243)) {
            return;
        }
        class_243 kb = (class_243)t;
        double h = (Double)this.horizontal.get() / 100.0;
        double v = (Double)this.vertical.get() / 100.0;
        IExplosionS2CPacket accessor = (IExplosionS2CPacket)packet;
        accessor.meteor$setVelocityX((float)(kb.field_1352 * h));
        accessor.meteor$setVelocityY((float)(kb.field_1351 * v));
        accessor.meteor$setVelocityZ((float)(kb.field_1350 * h));
    }

    private boolean isPhased(class_1297 entity) {
        if (entity == null || this.mc.field_1687 == null) {
            return false;
        }
        class_238 box = entity.method_5829();
        int minX = class_3532.method_15357((double)box.field_1323);
        int maxX = class_3532.method_15384((double)box.field_1320);
        int minY = class_3532.method_15357((double)box.field_1322);
        int maxY = class_3532.method_15384((double)box.field_1325);
        int minZ = class_3532.method_15357((double)box.field_1321);
        int maxZ = class_3532.method_15384((double)box.field_1324);
        for (int x = minX; x < maxX; ++x) {
            for (int y = minY; y < maxY; ++y) {
                for (int z = minZ; z < maxZ; ++z) {
                    class_2338 pos = new class_2338(x, y, z);
                    class_2680 state = this.mc.field_1687.method_8320(pos);
                    class_265 shape = state.method_26220((class_1922)this.mc.field_1687, pos);
                    if (shape.method_1110() || !shape.method_1107().method_996(pos).method_994(box)) continue;
                    return true;
                }
            }
        }
        return false;
    }

    private boolean headCovered() {
        if (this.mc.field_1724 == null || this.mc.field_1687 == null) {
            return false;
        }
        class_2338 above = this.mc.field_1724.method_24515().method_10086(this.mc.field_1724.method_20448() ? 1 : 2);
        return !this.mc.field_1687.method_8320(above).method_26215();
    }

    public String getInfoString() {
        if (this.mode.get() == Mode.Cancel) {
            return "0%, 0%";
        }
        if (this.mode.get() == Mode.Grim) {
            return "Grim";
        }
        if (this.mode.get() == Mode.Walls) {
            return "Walls";
        }
        return ((Double)this.horizontal.get()).intValue() + "%, " + ((Double)this.vertical.get()).intValue() + "%";
    }

    public static enum Mode {
        Custom,
        Cancel,
        Jump,
        Grim,
        Walls;

    }

    public static enum JumpMode {
        Motion,
        Jump,
        Both;

    }
}


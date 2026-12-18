/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  it.unimi.dsi.fastutil.longs.LongArrayList
 *  meteordevelopment.meteorclient.events.entity.EntityAddedEvent
 *  meteordevelopment.meteorclient.events.entity.EntityRemovedEvent
 *  meteordevelopment.meteorclient.events.entity.player.PlayerTickMovementEvent
 *  meteordevelopment.meteorclient.events.entity.player.SendMovementPacketsEvent$Post
 *  meteordevelopment.meteorclient.events.packets.PacketEvent$Sent
 *  meteordevelopment.meteorclient.events.render.Render2DEvent
 *  meteordevelopment.meteorclient.events.render.Render3DEvent
 *  meteordevelopment.meteorclient.renderer.ShapeMode
 *  meteordevelopment.meteorclient.renderer.text.TextRenderer
 *  meteordevelopment.meteorclient.settings.BoolSetting$Builder
 *  meteordevelopment.meteorclient.settings.ColorSetting$Builder
 *  meteordevelopment.meteorclient.settings.DoubleSetting$Builder
 *  meteordevelopment.meteorclient.settings.EnumSetting$Builder
 *  meteordevelopment.meteorclient.settings.IntSetting$Builder
 *  meteordevelopment.meteorclient.settings.Setting
 *  meteordevelopment.meteorclient.settings.SettingGroup
 *  meteordevelopment.meteorclient.systems.friends.Friends
 *  meteordevelopment.meteorclient.utils.entity.DamageUtils
 *  meteordevelopment.meteorclient.utils.entity.DamageUtils$RaycastFactory
 *  meteordevelopment.meteorclient.utils.player.InvUtils
 *  meteordevelopment.meteorclient.utils.player.Rotations
 *  meteordevelopment.meteorclient.utils.render.NametagUtils
 *  meteordevelopment.meteorclient.utils.render.WireframeEntityRenderer
 *  meteordevelopment.meteorclient.utils.render.color.Color
 *  meteordevelopment.meteorclient.utils.render.color.SettingColor
 *  net.minecraft.class_10185
 *  net.minecraft.class_1268
 *  net.minecraft.class_1294
 *  net.minecraft.class_1297
 *  net.minecraft.class_1309
 *  net.minecraft.class_1511
 *  net.minecraft.class_1657
 *  net.minecraft.class_1792
 *  net.minecraft.class_1799
 *  net.minecraft.class_1802
 *  net.minecraft.class_1922
 *  net.minecraft.class_2246
 *  net.minecraft.class_2338
 *  net.minecraft.class_2350
 *  net.minecraft.class_2350$class_2351
 *  net.minecraft.class_238
 *  net.minecraft.class_239$class_240
 *  net.minecraft.class_241
 *  net.minecraft.class_243
 *  net.minecraft.class_2596
 *  net.minecraft.class_2680
 *  net.minecraft.class_2824
 *  net.minecraft.class_2828
 *  net.minecraft.class_2885
 *  net.minecraft.class_310
 *  net.minecraft.class_3532
 *  net.minecraft.class_3959
 *  net.minecraft.class_3959$class_242
 *  net.minecraft.class_3959$class_3960
 *  net.minecraft.class_3965
 *  net.minecraft.class_4538
 *  net.minecraft.class_636
 *  net.minecraft.class_638
 *  net.minecraft.class_7204
 *  net.minecraft.class_744
 *  net.minecraft.class_746
 *  org.joml.Vector3d
 */
package com.pptaddon.addon.modules;

import com.pptaddon.addon.PPTAddon;
import com.pptaddon.addon.modules.GrimCombatCoordinator;
import com.pptaddon.addon.modules.GrimHotbarRefill;
import com.pptaddon.addon.modules.GrimLookGate;
import com.pptaddon.addon.modules.PPTHandler;
import com.pptaddon.addon.modules.PPTModule;
import it.unimi.dsi.fastutil.longs.LongArrayList;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;
import meteordevelopment.meteorclient.events.entity.EntityAddedEvent;
import meteordevelopment.meteorclient.events.entity.EntityRemovedEvent;
import meteordevelopment.meteorclient.events.entity.player.PlayerTickMovementEvent;
import meteordevelopment.meteorclient.events.entity.player.SendMovementPacketsEvent;
import meteordevelopment.meteorclient.events.packets.PacketEvent;
import meteordevelopment.meteorclient.events.render.Render2DEvent;
import meteordevelopment.meteorclient.events.render.Render3DEvent;
import meteordevelopment.meteorclient.renderer.ShapeMode;
import meteordevelopment.meteorclient.renderer.text.TextRenderer;
import meteordevelopment.meteorclient.settings.BoolSetting;
import meteordevelopment.meteorclient.settings.ColorSetting;
import meteordevelopment.meteorclient.settings.DoubleSetting;
import meteordevelopment.meteorclient.settings.EnumSetting;
import meteordevelopment.meteorclient.settings.IntSetting;
import meteordevelopment.meteorclient.settings.Setting;
import meteordevelopment.meteorclient.settings.SettingGroup;
import meteordevelopment.meteorclient.systems.friends.Friends;
import meteordevelopment.meteorclient.utils.entity.DamageUtils;
import meteordevelopment.meteorclient.utils.player.InvUtils;
import meteordevelopment.meteorclient.utils.player.Rotations;
import meteordevelopment.meteorclient.utils.render.NametagUtils;
import meteordevelopment.meteorclient.utils.render.WireframeEntityRenderer;
import meteordevelopment.meteorclient.utils.render.color.Color;
import meteordevelopment.meteorclient.utils.render.color.SettingColor;
import net.minecraft.class_10185;
import net.minecraft.class_1268;
import net.minecraft.class_1294;
import net.minecraft.class_1297;
import net.minecraft.class_1309;
import net.minecraft.class_1511;
import net.minecraft.class_1657;
import net.minecraft.class_1792;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_1922;
import net.minecraft.class_2246;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_238;
import net.minecraft.class_239;
import net.minecraft.class_241;
import net.minecraft.class_243;
import net.minecraft.class_2596;
import net.minecraft.class_2680;
import net.minecraft.class_2824;
import net.minecraft.class_2828;
import net.minecraft.class_2885;
import net.minecraft.class_310;
import net.minecraft.class_3532;
import net.minecraft.class_3959;
import net.minecraft.class_3965;
import net.minecraft.class_4538;
import net.minecraft.class_636;
import net.minecraft.class_638;
import net.minecraft.class_7204;
import net.minecraft.class_744;
import net.minecraft.class_746;
import org.joml.Vector3d;

public final class PPTCrystal
extends PPTModule
implements GrimCombatCoordinator.Participant {
    private static final int CLIENT_PACED_RENDER_TICKS = 1;
    private static final double RANGE_EPSILON = 0.0;
    private static final double FACE_TOLERANCE = 0.03;
    private static final double[] MULTI_POINT_FIRST = new double[]{0.0, -0.3, 0.3, 0.0, 0.0, -0.3, -0.3, 0.3, 0.3};
    private static final double[] MULTI_POINT_SECOND = new double[]{0.0, 0.0, 0.0, -0.3, 0.3, -0.3, 0.3, -0.3, 0.3};
    private static final MethodHandle SEQUENCED_PACKET_SENDER = PPTCrystal.findSequencedPacketSender();
    private final SettingGroup sgGeneral;
    private final SettingGroup sgPlace;
    private final SettingGroup sgBreak;
    private final SettingGroup sgRotation;
    private final SettingGroup sgPause;
    private final SettingGroup sgRender;
    private final Setting<Double> targetRange;
    private final Setting<Integer> maxTargets;
    private final Setting<Double> minDamage;
    private final Setting<Double> facePlaceHealth;
    private final Setting<Double> maxSelfDamage;
    private final Setting<Double> minAdvantage;
    private final Setting<Boolean> antiSuicide;
    private final Setting<Double> safetyReserve;
    private final Setting<Boolean> predictMovement;
    private final Setting<Boolean> speedMode;
    private final Setting<Boolean> dangerMode;
    private final Setting<Boolean> sync;
    private final Setting<PickItemMode> pickItem;
    private final Setting<Boolean> doPlace;
    private final Setting<RaycastMode> raycastMode;
    private final Setting<Double> placeRange;
    private final Setting<Integer> minPlaceDelayMs;
    private final Setting<Integer> maxPlaceDelayMs;
    private final Setting<Boolean> multiPointPlace;
    private final Setting<Boolean> support;
    private final Setting<Boolean> doBreak;
    private final Setting<Double> breakRange;
    private final Setting<Integer> minBreakDelayMs;
    private final Setting<Integer> maxBreakDelayMs;
    private final Setting<Integer> retryDelay;
    private final Setting<Integer> maxAttempts;
    private final Setting<Boolean> antiWeakness;
    private final Setting<Double> yawStep;
    private final Setting<Double> pitchStep;
    private final Setting<Boolean> pauseOnUse;
    private final Setting<Boolean> pauseOnMine;
    private final Setting<Double> pauseHealth;
    private final Setting<Boolean> renderEnabled;
    private final Setting<Boolean> crystalChams;
    private final Setting<Double> chamsRange;
    private final Setting<Double> chamsScale;
    private final Setting<ShapeMode> chamsShapeMode;
    private final Setting<SettingColor> chamsSideColor;
    private final Setting<SettingColor> chamsLineColor;
    private final Setting<Boolean> renderPlace;
    private final Setting<Boolean> renderBreak;
    private final Setting<Boolean> renderPending;
    private final Setting<Boolean> renderDamage;
    private final Setting<Boolean> renderFade;
    private final Setting<Integer> fadeTime;
    private final Setting<ShapeMode> shapeMode;
    private final Setting<SettingColor> placeSideColor;
    private final Setting<SettingColor> placeLineColor;
    private final Setting<SettingColor> breakSideColor;
    private final Setting<SettingColor> breakLineColor;
    private final Setting<SettingColor> pendingSideColor;
    private final Setting<SettingColor> pendingLineColor;
    private final Setting<SettingColor> damageColor;
    private final Setting<Double> damageScale;
    private final GrimLookGate lookGate;
    private final GrimHotbarRefill refill;
    private int lastCrystalHotbarSlot;
    private final Map<Integer, AttackRecord> attacks;
    private int highestEntityId;
    private PlacePlan fastPlaceCandidate;
    private class_2338 fastBreakLocation;
    private int clientTick;
    private long nextPlaceActionAtNanos;
    private long nextBreakActionAtNanos;
    private class_2338 lastPlaceDelayBase;
    private class_2338 lastBreakDelayBase;
    private long placePointSequence;
    private PendingSupport pendingSupport;
    private PendingCrystal pendingCrystal;
    private RenderSnapshot selectedRender;
    private final List<RenderPulse> renderHistory;
    private final Vector3d renderTextPos;
    private float sentYaw;
    private float sentPitch;
    private boolean sentLookKnown;
    private RotationIntent queuedRotation;
    private AuraRotationInput rotationInput;
    private final Map<class_2338, SupportState> supportStates;
    private final Map<Integer, class_2338> crystalToSupport;
    private class_2338 lastSupportPos;
    private long lastSupportCleanup;

    public PPTCrystal() {
        super(PPTAddon.PPT_COMBAT, "ppt crystal auto", "Server-authoritative Crystal Aura tuned to Grim 2.3.74 with exact damage exposure and stable rotations.");
        this.sgGeneral = this.settings.getDefaultGroup();
        this.sgPlace = this.settings.createGroup("Place");
        this.sgBreak = this.settings.createGroup("Break");
        this.sgRotation = this.settings.createGroup("Rotation");
        this.sgPause = this.settings.createGroup("Pause");
        this.sgRender = this.settings.createGroup("Render");
        this.targetRange = this.sgGeneral.add((Setting)((DoubleSetting.Builder)((DoubleSetting.Builder)new DoubleSetting.Builder().name("target-range")).description("tam toi da toi muc tieu")).defaultValue(10.0).range(1.0, 16.0).sliderRange(1.0, 16.0).build());
        this.maxTargets = this.sgGeneral.add((Setting)((IntSetting.Builder)((IntSetting.Builder)((IntSetting.Builder)new IntSetting.Builder().name("max-targets")).description("so luong muc tieu danh cung luc")).defaultValue((Object)2)).range(1, 8).sliderRange(1, 8).build());
        this.minDamage = this.sgGeneral.add((Setting)((DoubleSetting.Builder)((DoubleSetting.Builder)new DoubleSetting.Builder().name("min-damage")).description("damage toi thieu de danh muc tieu")).defaultValue(2.0).range(0.0, 36.0).sliderRange(0.0, 20.0).build());
        this.facePlaceHealth = this.sgGeneral.add((Setting)((DoubleSetting.Builder)((DoubleSetting.Builder)new DoubleSetting.Builder().name("face-place-health")).description("HP thap nhat cua ke dich de crystal lien tuc")).defaultValue(9.0).range(0.0, 36.0).sliderRange(0.0, 20.0).build());
        this.maxSelfDamage = this.sgGeneral.add((Setting)((DoubleSetting.Builder)((DoubleSetting.Builder)new DoubleSetting.Builder().name("max-self-damage")).description("sat thuong toi da ban than co the nhan khi danh muc tieu")).defaultValue(5.0).range(0.0, 36.0).sliderRange(0.0, 20.0).build());
        this.minAdvantage = this.sgGeneral.add((Setting)((DoubleSetting.Builder)((DoubleSetting.Builder)new DoubleSetting.Builder().name("min-advantage")).description("loi the = sat thuong len muc tieu - sat thuong ban than")).defaultValue(1.0).range(-20.0, 36.0).sliderRange(-5.0, 12.0).build());
        this.antiSuicide = this.sgGeneral.add((Setting)((BoolSetting.Builder)((BoolSetting.Builder)((BoolSetting.Builder)new BoolSetting.Builder().name("anti-suicide")).description("bao ve ban than khoi viec danh chinh minh")).defaultValue((Object)false)).build());
        this.safetyReserve = this.sgGeneral.add((Setting)((DoubleSetting.Builder)((DoubleSetting.Builder)((DoubleSetting.Builder)new DoubleSetting.Builder().name("safety-reserve")).description("luong HP muon giu lai")).defaultValue(1.0).range(0.0, 20.0).sliderRange(0.0, 10.0).visible(() -> this.antiSuicide.get())).build());
        this.predictMovement = this.sgGeneral.add((Setting)((BoolSetting.Builder)((BoolSetting.Builder)((BoolSetting.Builder)new BoolSetting.Builder().name("predict-movement")).description("du doan chuyen dong cua dich")).defaultValue((Object)true)).build());
        this.speedMode = this.sgGeneral.add((Setting)((BoolSetting.Builder)((BoolSetting.Builder)((BoolSetting.Builder)new BoolSetting.Builder().name("speed-mode")).description("Aggressive scheduler: skip look-gate delay, event-driven break, and entity ID tracking. May flag on strict Grim servers.")).defaultValue((Object)true)).build());
        this.dangerMode = this.sgGeneral.add((Setting)((BoolSetting.Builder)((BoolSetting.Builder)((BoolSetting.Builder)((BoolSetting.Builder)new BoolSetting.Builder().name("danger-mode")).description("Bypass GrimCombatCoordinator's 1-action-per-epoch limit for same-tick break-after-place. Extreme flag risk.")).defaultValue((Object)false)).visible(() -> this.speedMode.get())).build());
        this.sync = this.sgGeneral.add((Setting)((BoolSetting.Builder)((BoolSetting.Builder)((BoolSetting.Builder)new BoolSetting.Builder().name("sync")).description("cho server xac nhan truoc khi dat/pha")).defaultValue((Object)true)).build());
        this.pickItem = this.sgGeneral.add((Setting)((EnumSetting.Builder)((EnumSetting.Builder)((EnumSetting.Builder)new EnumSetting.Builder().name("pick-item")).description("chon item theo mode")).defaultValue((Object)PickItemMode.Silent)).build());
        this.doPlace = this.sgPlace.add((Setting)((BoolSetting.Builder)((BoolSetting.Builder)((BoolSetting.Builder)new BoolSetting.Builder().name("place")).description("dat crystal")).defaultValue((Object)true)).build());
        this.raycastMode = this.sgGeneral.add((Setting)((EnumSetting.Builder)((EnumSetting.Builder)((EnumSetting.Builder)new EnumSetting.Builder().name("raycast-mode")).description("chon mode raycast")).defaultValue((Object)RaycastMode.Grim)).build());
        this.placeRange = this.sgPlace.add((Setting)((DoubleSetting.Builder)((DoubleSetting.Builder)new DoubleSetting.Builder().name("place-range")).description("toi da tam dat crystal")).defaultValue(4.5).range(1.0, 6.0).sliderRange(1.0, 6.0).build());
        this.minPlaceDelayMs = this.sgPlace.add((Setting)((IntSetting.Builder)((IntSetting.Builder)((IntSetting.Builder)new IntSetting.Builder().name("min-place-delay-ms")).description("so mili-giay toi thieu giua cac goi place va support-place")).defaultValue((Object)0)).range(0, 1000).sliderRange(0, 500).build());
        this.maxPlaceDelayMs = this.sgPlace.add((Setting)((IntSetting.Builder)((IntSetting.Builder)((IntSetting.Builder)new IntSetting.Builder().name("max-place-delay-ms")).description("so mili-giay toi da giua cac goi place va support-place")).defaultValue((Object)0)).range(0, 1000).sliderRange(0, 500).build());
        this.multiPointPlace = this.sgPlace.add((Setting)((BoolSetting.Builder)((BoolSetting.Builder)((BoolSetting.Builder)new BoolSetting.Builder().name("multi-point-place")).description("phan tan place qua nhieu base gan tuong duong thay vi lap lien tuc mot diem")).defaultValue((Object)false)).build());
        this.support = this.sgPlace.add((Setting)((BoolSetting.Builder)((BoolSetting.Builder)((BoolSetting.Builder)new BoolSetting.Builder().name("support")).description("dat obsidian")).defaultValue((Object)true)).build());
        this.doBreak = this.sgBreak.add((Setting)((BoolSetting.Builder)((BoolSetting.Builder)((BoolSetting.Builder)new BoolSetting.Builder().name("break")).description("tan cong crystal")).defaultValue((Object)true)).build());
        this.breakRange = this.sgBreak.add((Setting)((DoubleSetting.Builder)((DoubleSetting.Builder)new DoubleSetting.Builder().name("break-range")).description("tam tan cong crystal")).defaultValue(3.0).range(1.0, 6.0).sliderRange(1.0, 6.0).build());
        this.minBreakDelayMs = this.sgBreak.add((Setting)((IntSetting.Builder)((IntSetting.Builder)((IntSetting.Builder)new IntSetting.Builder().name("min-break-delay-ms")).description("so mili-giay toi thieu giua cac goi dap crystal")).defaultValue((Object)0)).range(0, 1000).sliderRange(0, 500).build());
        this.maxBreakDelayMs = this.sgBreak.add((Setting)((IntSetting.Builder)((IntSetting.Builder)((IntSetting.Builder)new IntSetting.Builder().name("max-break-delay-ms")).description("so mili-giay toi da giua cac goi dap crystal (0 = dap nhanh nhat co the, cung muc voi place mac dinh)")).defaultValue((Object)0)).range(0, 1000).sliderRange(0, 500).build());
        this.retryDelay = this.sgBreak.add((Setting)((IntSetting.Builder)((IntSetting.Builder)((IntSetting.Builder)new IntSetting.Builder().name("retry-delay")).description("so tick nghi truoc khi thu dap lai CUNG 1 muc tieu (sau 1 lan dap khong thanh cong)")).defaultValue((Object)1)).range(1, 10).sliderRange(1, 10).build());
        this.maxAttempts = this.sgBreak.add((Setting)((IntSetting.Builder)((IntSetting.Builder)((IntSetting.Builder)new IntSetting.Builder().name("max-attempts")).description("so lan thu dap toi da vao CUNG 1 muc tieu (cach nhau retry-delay tick) truoc khi bo qua, chuyen sang muc tieu khac")).defaultValue((Object)1)).range(1, 5).sliderRange(1, 5).build());
        this.antiWeakness = this.sgBreak.add((Setting)((BoolSetting.Builder)((BoolSetting.Builder)((BoolSetting.Builder)new BoolSetting.Builder().name("anti-weakness")).description("dung vu khi trong hotbar co the pha crystal khi dang bi weakness")).defaultValue((Object)true)).build());
        this.yawStep = this.sgRotation.add((Setting)((DoubleSetting.Builder)((DoubleSetting.Builder)new DoubleSetting.Builder().name("yaw-step")).description("goc yaw thay doi toi da tren server moi chu ky")).defaultValue(180.0).range(1.0, 180.0).sliderRange(1.0, 180.0).build());
        this.pitchStep = this.sgRotation.add((Setting)((DoubleSetting.Builder)((DoubleSetting.Builder)new DoubleSetting.Builder().name("pitch-step")).description("goc pitch thay doi toi da tren server moi chu ky")).defaultValue(90.0).range(1.0, 90.0).sliderRange(1.0, 90.0).build());
        this.pauseOnUse = this.sgPause.add((Setting)((BoolSetting.Builder)((BoolSetting.Builder)((BoolSetting.Builder)new BoolSetting.Builder().name("pause-on-use")).description("tam dung khi ban dang dung item de tranh xung dot")).defaultValue((Object)false)).build());
        this.pauseOnMine = this.sgPause.add((Setting)((BoolSetting.Builder)((BoolSetting.Builder)((BoolSetting.Builder)new BoolSetting.Builder().name("pause-on-mine")).description("tam dung khi giu nut danh de tranh xung dot")).defaultValue((Object)true)).build());
        this.pauseHealth = this.sgPause.add((Setting)((DoubleSetting.Builder)((DoubleSetting.Builder)new DoubleSetting.Builder().name("pause-health")).description("tam dung khi mau thap hon muc nay")).defaultValue(0.0).range(0.0, 36.0).sliderRange(0.0, 20.0).build());
        this.renderEnabled = this.sgRender.add((Setting)((BoolSetting.Builder)((BoolSetting.Builder)((BoolSetting.Builder)new BoolSetting.Builder().name("render")).description("cong tac chinh cho moi overlay va nhan sat thuong cua Crystal Aura++")).defaultValue((Object)true)).build());
        this.crystalChams = this.sgRender.add((Setting)((BoolSetting.Builder)((BoolSetting.Builder)((BoolSetting.Builder)((BoolSetting.Builder)new BoolSetting.Builder().name("crystal-chams")).description("hien thi model crystal that xuyen tuong ma khong gay anh huong den server")).defaultValue((Object)true)).visible(() -> this.renderEnabled.get())).build());
        this.chamsRange = this.sgRender.add((Setting)((DoubleSetting.Builder)((DoubleSetting.Builder)((DoubleSetting.Builder)new DoubleSetting.Builder().name("chams-range")).description("tam toi da de render crystal xuyen tuong")).defaultValue(16.0).range(4.0, 64.0).sliderRange(4.0, 32.0).visible(() -> (Boolean)this.renderEnabled.get() != false && (Boolean)this.crystalChams.get() != false)).build());
        this.chamsScale = this.sgRender.add((Setting)((DoubleSetting.Builder)((DoubleSetting.Builder)((DoubleSetting.Builder)new DoubleSetting.Builder().name("chams-scale")).description("ty le cua model crystal xuyen tuong")).defaultValue(1.0).range(0.25, 2.0).sliderRange(0.5, 1.5).visible(() -> (Boolean)this.renderEnabled.get() != false && (Boolean)this.crystalChams.get() != false)).build());
        this.chamsShapeMode = this.sgRender.add((Setting)((EnumSetting.Builder)((EnumSetting.Builder)((EnumSetting.Builder)((EnumSetting.Builder)new EnumSetting.Builder().name("chams-shape-mode")).description("ve cac mat, canh hoac ca hai cua model crystal xuyen tuong")).defaultValue((Object)ShapeMode.Both)).visible(() -> (Boolean)this.renderEnabled.get() != false && (Boolean)this.crystalChams.get() != false)).build());
        this.chamsSideColor = this.sgRender.add((Setting)((ColorSetting.Builder)((ColorSetting.Builder)((ColorSetting.Builder)new ColorSetting.Builder().name("chams-side-color")).description("mau nen cua model crystal xuyen tuong")).defaultValue(new SettingColor(255, 0, 0, 45)).visible(() -> (Boolean)this.renderEnabled.get() != false && (Boolean)this.crystalChams.get() != false && ((ShapeMode)this.chamsShapeMode.get()).sides())).build());
        this.chamsLineColor = this.sgRender.add((Setting)((ColorSetting.Builder)((ColorSetting.Builder)((ColorSetting.Builder)new ColorSetting.Builder().name("chams-line-color")).description("mau vien cua model crystal xuyen tuong")).defaultValue(new SettingColor(255, 0, 0, 220)).visible(() -> (Boolean)this.renderEnabled.get() != false && (Boolean)this.crystalChams.get() != false && ((ShapeMode)this.chamsShapeMode.get()).lines())).build());
        this.renderPlace = this.sgRender.add((Setting)((BoolSetting.Builder)((BoolSetting.Builder)((BoolSetting.Builder)((BoolSetting.Builder)new BoolSetting.Builder().name("render-place")).description("hien thi khoi be do da duoc xac nhan")).defaultValue((Object)true)).visible(() -> this.renderEnabled.get())).build());
        this.renderBreak = this.sgRender.add((Setting)((BoolSetting.Builder)((BoolSetting.Builder)((BoolSetting.Builder)((BoolSetting.Builder)new BoolSetting.Builder().name("render-break")).description("hien thi hitbox cua crystal muc tieu da duoc xac nhan")).defaultValue((Object)true)).visible(() -> this.renderEnabled.get())).build());
        this.renderPending = this.sgRender.add((Setting)((BoolSetting.Builder)((BoolSetting.Builder)((BoolSetting.Builder)((BoolSetting.Builder)new BoolSetting.Builder().name("render-pending")).description("hien thi cac hanh dong dang cho server cap nhat")).defaultValue((Object)true)).visible(() -> this.renderEnabled.get())).build());
        this.renderDamage = this.sgRender.add((Setting)((BoolSetting.Builder)((BoolSetting.Builder)((BoolSetting.Builder)((BoolSetting.Builder)new BoolSetting.Builder().name("render-damage")).description("hien thi sat thuong muc tieu va ban than")).defaultValue((Object)true)).visible(() -> this.renderEnabled.get())).build());
        this.renderFade = this.sgRender.add((Setting)((BoolSetting.Builder)((BoolSetting.Builder)((BoolSetting.Builder)((BoolSetting.Builder)new BoolSetting.Builder().name("render-fade")).description("Keeps completed place and break overlays visible while smoothly fading them out.")).defaultValue((Object)true)).visible(() -> this.renderEnabled.get())).build());
        this.fadeTime = this.sgRender.add((Setting)((IntSetting.Builder)((IntSetting.Builder)((IntSetting.Builder)((IntSetting.Builder)new IntSetting.Builder().name("fade-time")).description("thoi gian (tick) de mo dan hanh dong da hoan thanh")).defaultValue((Object)8)).range(1, 40).sliderRange(1, 20).visible(() -> (Boolean)this.renderEnabled.get() != false && (Boolean)this.renderFade.get() != false)).build());
        this.shapeMode = this.sgRender.add((Setting)((EnumSetting.Builder)((EnumSetting.Builder)((EnumSetting.Builder)((EnumSetting.Builder)new EnumSetting.Builder().name("shape-mode")).description("ve cac mat, vien hoac ca hai cua overlay")).defaultValue((Object)ShapeMode.Both)).visible(() -> this.renderEnabled.get())).build());
        this.placeSideColor = this.sgRender.add((Setting)((ColorSetting.Builder)((ColorSetting.Builder)((ColorSetting.Builder)new ColorSetting.Builder().name("place-side-color")).description("mau nen cua overlay hien thi vi tri dat")).defaultValue(new SettingColor(255, 0, 0, 45)).visible(() -> (Boolean)this.renderEnabled.get() != false && ((ShapeMode)this.shapeMode.get()).sides())).build());
        this.placeLineColor = this.sgRender.add((Setting)((ColorSetting.Builder)((ColorSetting.Builder)((ColorSetting.Builder)new ColorSetting.Builder().name("place-line-color")).description("mau vien cho lop phu dat")).defaultValue(new SettingColor(255, 0, 0, 220)).visible(() -> (Boolean)this.renderEnabled.get() != false && ((ShapeMode)this.shapeMode.get()).lines())).build());
        this.breakSideColor = this.sgRender.add((Setting)((ColorSetting.Builder)((ColorSetting.Builder)((ColorSetting.Builder)new ColorSetting.Builder().name("break-side-color")).description("mau nen cua overlay hien thi vi tri dap")).defaultValue(new SettingColor(255, 0, 0, 45)).visible(() -> (Boolean)this.renderEnabled.get() != false && ((ShapeMode)this.shapeMode.get()).sides())).build());
        this.breakLineColor = this.sgRender.add((Setting)((ColorSetting.Builder)((ColorSetting.Builder)((ColorSetting.Builder)new ColorSetting.Builder().name("break-line-color")).description("mau vien cho lop phu dap")).defaultValue(new SettingColor(255, 0, 0, 220)).visible(() -> (Boolean)this.renderEnabled.get() != false && ((ShapeMode)this.shapeMode.get()).lines())).build());
        this.pendingSideColor = this.sgRender.add((Setting)((ColorSetting.Builder)((ColorSetting.Builder)((ColorSetting.Builder)new ColorSetting.Builder().name("pending-side-color")).description("mau nen cho cac hanh dong dang cho server xac nhan")).defaultValue(new SettingColor(255, 0, 0, 35)).visible(() -> (Boolean)this.renderEnabled.get() != false && (Boolean)this.renderPending.get() != false && ((ShapeMode)this.shapeMode.get()).sides())).build());
        this.pendingLineColor = this.sgRender.add((Setting)((ColorSetting.Builder)((ColorSetting.Builder)((ColorSetting.Builder)new ColorSetting.Builder().name("pending-line-color")).description("mau vien cho cac thao tac dang cho server")).defaultValue(new SettingColor(255, 0, 0, 220)).visible(() -> (Boolean)this.renderEnabled.get() != false && (Boolean)this.renderPending.get() != false && ((ShapeMode)this.shapeMode.get()).lines())).build());
        this.damageColor = this.sgRender.add((Setting)((ColorSetting.Builder)((ColorSetting.Builder)((ColorSetting.Builder)new ColorSetting.Builder().name("damage-color")).description("mau cua nhan hien thi sat thuong len muc tieu/ban than")).defaultValue(new SettingColor(255, 0, 0, 255)).visible(() -> (Boolean)this.renderEnabled.get() != false && (Boolean)this.renderDamage.get() != false)).build());
        this.damageScale = this.sgRender.add((Setting)((DoubleSetting.Builder)((DoubleSetting.Builder)((DoubleSetting.Builder)new DoubleSetting.Builder().name("damage-scale")).description("ty le scale cho nhan hien thi sat thuong the gioi")).defaultValue(1.0).range(0.5, 3.0).sliderRange(0.5, 2.0).visible(() -> (Boolean)this.renderEnabled.get() != false && (Boolean)this.renderDamage.get() != false)).build());
        this.lookGate = new GrimLookGate();
        this.refill = new GrimHotbarRefill(this);
        this.lastCrystalHotbarSlot = -1;
        this.attacks = new HashMap<Integer, AttackRecord>();
        this.highestEntityId = -1;
        this.renderHistory = new ArrayList<RenderPulse>();
        this.renderTextPos = new Vector3d();
        this.supportStates = new HashMap<class_2338, SupportState>();
        this.crystalToSupport = new HashMap<Integer, class_2338>();
        this.lastSupportPos = null;
        this.lastSupportCleanup = 0L;
    }

    @Override
    public void onActivate() {
        this.resetState();
        GrimCombatCoordinator.activate(this);
        super.onActivate();
    }

    @Override
    public void onDeactivate() {
        this.restoreRotationInput();
        GrimCombatCoordinator.deactivate(this);
        this.resetState();
        super.onDeactivate();
    }

    private void resetState() {
        this.attacks.clear();
        this.highestEntityId = -1;
        this.fastPlaceCandidate = null;
        this.fastBreakLocation = null;
        this.pendingSupport = null;
        this.pendingCrystal = null;
        this.lookGate.invalidate();
        this.refill.cancel();
        this.lastCrystalHotbarSlot = -1;
        this.supportStates.clear();
        this.crystalToSupport.clear();
        this.lastSupportPos = null;
        this.lastSupportCleanup = 0L;
        this.restoreRotationInput();
        this.clientTick = 0;
        this.nextPlaceActionAtNanos = 0L;
        this.nextBreakActionAtNanos = 0L;
        this.lastPlaceDelayBase = null;
        this.lastBreakDelayBase = null;
        this.placePointSequence = 0L;
        this.selectedRender = null;
        this.renderHistory.clear();
        this.sentYaw = 0.0f;
        this.sentPitch = 0.0f;
        this.sentLookKnown = false;
        this.queuedRotation = null;
    }

    @PPTHandler(priority=100)
    private void onPlayerTickMovement(PlayerTickMovementEvent event) {
        this.refill.onPlayerTickMovement();
        this.applyQueuedRotationInput();
    }

    @PPTHandler(priority=-200)
    private void onSendMovementPacketsPost(SendMovementPacketsEvent.Post event) {
        this.restoreRotationInput();
        this.lookGate.onMovementPacketsPost();
        this.refill.onSendMovementPacketsPost();
    }

    @PPTHandler(priority=200)
    private void onEntityAdded(EntityAddedEvent event) {
        class_1297 class_12972 = event.entity;
        if (!(class_12972 instanceof class_1511)) {
            return;
        }
        class_1511 crystal = (class_1511)class_12972;
        if (crystal.method_5628() > this.highestEntityId) {
            this.highestEntityId = crystal.method_5628();
        }
        class_2338 support = crystal.method_24515().method_10074();
        this.crystalToSupport.put(crystal.method_5628(), support);
        if (!((Boolean)this.speedMode.get()).booleanValue()) {
            return;
        }
        PendingCrystal pending = this.pendingCrystal;
        if (pending != null && PPTCrystal.crystalMatchesBase(crystal, pending.base)) {
            BreakPlan plan;
            List<class_1657> targets;
            this.pendingCrystal = null;
            if (((Boolean)this.doBreak.get()).booleanValue() && this.actionCooldownPassed(CrystalAction.Break, support) && this.canAttackCrystal(crystal) && !(targets = this.collectTargets()).isEmpty() && (plan = this.scoreBreakCandidate(crystal, targets)) != null) {
                this.dangerBreakFromEvent(plan);
            }
        }
    }

    @PPTHandler
    private void onEntityRemoved(EntityRemovedEvent event) {
        if (event.entity instanceof class_1511) {
            this.attacks.remove(event.entity.method_5628());
            this.crystalToSupport.remove(event.entity.method_5628());
        }
    }

    @PPTHandler(priority=-1000)
    private void onPacketSent(PacketEvent.Sent event) {
        class_2828 packet;
        class_2596 class_25962 = event.packet;
        if (!(class_25962 instanceof class_2828) || !(packet = (class_2828)class_25962).method_36172()) {
            return;
        }
        this.sentYaw = packet.method_12271(this.sentYaw);
        this.sentPitch = packet.method_12270(this.sentPitch);
        this.sentLookKnown = true;
        if (this.rotationInput != null && this.rotationInput.applied) {
            GrimCombatCoordinator.observeOwnedLook(this, this.sentYaw, this.sentPitch);
        }
    }

    @Override
    public GrimCombatCoordinator.Intent prepareCombatIntent() {
        PlacePlan plan;
        BreakPlan breakPlan;
        this.restoreRotationInput();
        this.queuedRotation = null;
        this.selectedRender = null;
        ++this.clientTick;
        this.pruneState();
        this.pruneRenderHistory();
        if (this.pickItem.get() != PickItemMode.Silent && GrimCombatCoordinator.hasSilentSlot(this)) {
            return this.cleanupIntent();
        }
        if (!this.canRun()) {
            this.lookGate.invalidate();
            this.refill.cancel();
            return GrimCombatCoordinator.hasSilentSlot(this) ? this.cleanupIntent() : null;
        }
        List<class_1657> targets = this.collectTargets();
        if (targets.isEmpty()) {
            this.lookGate.invalidate();
            this.refill.cancel();
            return GrimCombatCoordinator.hasSilentSlot(this) ? this.cleanupIntent() : null;
        }
        if (((Boolean)this.doBreak.get()).booleanValue() && (breakPlan = this.findBestBreak(targets)) != null && this.actionCooldownPassed(CrystalAction.Break, breakPlan.base) && this.weaknessWeaponSlot(breakPlan.crystal) != Integer.MIN_VALUE) {
            if (((Boolean)this.speedMode.get()).booleanValue() && ((Boolean)this.doPlace.get()).booleanValue()) {
                this.fastPlaceCandidate = this.findBestPlace(targets, false);
                if (this.fastPlaceCandidate == null && ((Boolean)this.support.get()).booleanValue()) {
                    this.fastPlaceCandidate = this.findBestPlace(targets, true);
                }
            }
            return this.breakIntent(breakPlan);
        }
        if (!((Boolean)this.doPlace.get()).booleanValue()) {
            this.lookGate.invalidate();
            this.refill.cancel();
            return GrimCombatCoordinator.hasSilentSlot(this) ? this.cleanupIntent() : null;
        }
        PendingSupport pending = this.pendingSupport;
        if (!((Boolean)this.sync.get()).booleanValue() && pending != null) {
            if (this.clientTick > pending.sentTick && (plan = this.makeClientPacedSupportPlan(pending.base, targets)) != null && this.hasItemAvailable(class_1802.field_8301)) {
                if (this.actionCooldownPassed(CrystalAction.Place, plan.base)) {
                    return this.placeIntent(plan, true);
                }
                this.lookGate.invalidate();
                this.refill.cancel();
                return GrimCombatCoordinator.hasSilentSlot(this) ? this.cleanupIntent() : null;
            }
            this.pendingSupport = null;
        }
        plan = this.findBestPlace(targets, false);
        if (((Boolean)this.speedMode.get()).booleanValue() && this.fastPlaceCandidate != null) {
            plan = this.fastPlaceCandidate;
            this.fastPlaceCandidate = null;
        } else if (plan == null && ((Boolean)this.support.get()).booleanValue()) {
            plan = this.findBestPlace(targets, true);
        }
        if (plan == null || !this.hasPlacementItems(plan)) {
            this.lookGate.invalidate();
            this.refill.cancel();
            return GrimCombatCoordinator.hasSilentSlot(this) ? this.cleanupIntent() : null;
        }
        if (!this.actionCooldownPassed(CrystalAction.Place, plan.base)) {
            this.lookGate.invalidate();
            this.refill.cancel();
            return GrimCombatCoordinator.hasSilentSlot(this) ? this.cleanupIntent() : null;
        }
        if (((Boolean)this.speedMode.get()).booleanValue()) {
            this.fastBreakLocation = plan.base;
        }
        return this.placeIntent(plan, false);
    }

    @Override
    public int combatPriority() {
        return 100;
    }

    @Override
    public boolean canFollowEmergencyOffhandSwap() {
        return true;
    }

    private GrimCombatCoordinator.Intent breakIntent(final BreakPlan plan) {
        return new GrimCombatCoordinator.Intent(){

            @Override
            public GrimCombatCoordinator.Participant owner() {
                return PPTCrystal.this;
            }

            @Override
            public void execute() {
                PPTCrystal.this.runBreak(plan);
            }
        };
    }

    private GrimCombatCoordinator.Intent placeIntent(final PlacePlan plan, final boolean pendingFollowup) {
        return new GrimCombatCoordinator.Intent(){

            @Override
            public GrimCombatCoordinator.Participant owner() {
                return PPTCrystal.this;
            }

            @Override
            public void execute() {
                PPTCrystal.this.runPlace(plan, pendingFollowup);
            }
        };
    }

    private GrimCombatCoordinator.Intent cleanupIntent() {
        return new GrimCombatCoordinator.Intent(){

            @Override
            public GrimCombatCoordinator.Participant owner() {
                return PPTCrystal.this;
            }

            @Override
            public void execute() {
                PPTCrystal.this.restoreSilentSlot();
            }
        };
    }

    @PPTHandler
    private void onRender3D(Render3DEvent event) {
        PendingCrystal crystal;
        RenderSnapshot selected;
        if (!((Boolean)this.renderEnabled.get()).booleanValue() || this.mc.field_1724 == null || this.mc.field_1687 == null) {
            return;
        }
        if (((Boolean)this.crystalChams.get()).booleanValue()) {
            this.renderCrystalChams(event);
        }
        if (((Boolean)this.renderFade.get()).booleanValue()) {
            for (RenderPulse pulse : this.renderHistory) {
                double alpha;
                if (this.isPendingSnapshot(pulse.snapshot) || !this.shouldRender(pulse.snapshot.kind) || !((alpha = this.fadeAlpha(pulse, event.tickDelta)) > 0.0)) continue;
                this.drawSnapshot3D(event, pulse.snapshot, false, alpha);
            }
        }
        if ((selected = this.selectedRender) != null && !this.isPendingSnapshot(selected) && this.shouldRender(selected.kind)) {
            this.drawSnapshot3D(event, selected, false, 1.0);
        }
        if (!((Boolean)this.renderPending.get()).booleanValue()) {
            return;
        }
        PendingSupport support = this.pendingSupport;
        if (support != null) {
            this.drawSnapshot3D(event, support.render, true, 1.0);
        }
        if ((crystal = this.pendingCrystal) != null) {
            this.drawSnapshot3D(event, crystal.render, true, 1.0);
        }
        for (AttackRecord record : this.attacks.values()) {
            if (record.render == null) continue;
            this.drawSnapshot3D(event, record.render, true, 1.0);
        }
    }

    private void renderCrystalChams(Render3DEvent event) {
        double rangeSquared = (Double)this.chamsRange.get() * (Double)this.chamsRange.get();
        for (class_1297 entity : this.mc.field_1687.method_18112()) {
            class_1511 crystal;
            if (!(entity instanceof class_1511) || !(crystal = (class_1511)entity).method_5805() || this.mc.field_1724.method_5858((class_1297)crystal) > rangeSquared) continue;
            WireframeEntityRenderer.render((Render3DEvent)event, (class_1297)crystal, (double)((Double)this.chamsScale.get()), (Color)((Color)this.chamsSideColor.get()), (Color)((Color)this.chamsLineColor.get()), (ShapeMode)((ShapeMode)this.chamsShapeMode.get()));
        }
    }

    @PPTHandler
    private void onRender2D(Render2DEvent event) {
        PendingCrystal crystal;
        RenderSnapshot selected;
        if (!((Boolean)this.renderEnabled.get()).booleanValue() || !((Boolean)this.renderDamage.get()).booleanValue() || this.mc.field_1724 == null || this.mc.field_1687 == null) {
            return;
        }
        if (((Boolean)this.renderFade.get()).booleanValue()) {
            for (RenderPulse pulse : this.renderHistory) {
                double alpha;
                if (this.isPendingSnapshot(pulse.snapshot) || !this.shouldRender(pulse.snapshot.kind) || !((alpha = this.fadeAlpha(pulse, event.tickDelta)) > 0.0)) continue;
                this.drawDamageLabel(pulse.snapshot, alpha);
            }
        }
        if ((selected = this.selectedRender) != null && !this.isPendingSnapshot(selected) && this.shouldRender(selected.kind)) {
            this.drawDamageLabel(selected, 1.0);
        }
        if (!((Boolean)this.renderPending.get()).booleanValue()) {
            return;
        }
        PendingSupport support = this.pendingSupport;
        if (support != null) {
            this.drawDamageLabel(support.render, 1.0);
        }
        if ((crystal = this.pendingCrystal) != null) {
            this.drawDamageLabel(crystal.render, 1.0);
        }
        for (AttackRecord record : this.attacks.values()) {
            if (record.render == null) continue;
            this.drawDamageLabel(record.render, 1.0);
        }
    }

    private void drawSnapshot3D(Render3DEvent event, RenderSnapshot snapshot, boolean pending, double alpha) {
        SettingColor side;
        SettingColor settingColor = pending ? (SettingColor)this.pendingSideColor.get() : (side = snapshot.kind == RenderKind.Place ? (SettingColor)this.placeSideColor.get() : (SettingColor)this.breakSideColor.get());
        SettingColor line = pending ? (SettingColor)this.pendingLineColor.get() : (snapshot.kind == RenderKind.Place ? (SettingColor)this.placeLineColor.get() : (SettingColor)this.breakLineColor.get());
        event.renderer.box(snapshot.box, PPTCrystal.colorWithAlpha((Color)side, alpha), PPTCrystal.colorWithAlpha((Color)line, alpha), (ShapeMode)this.shapeMode.get(), 0);
    }

    private void drawDamageLabel(RenderSnapshot snapshot, double alpha) {
        this.renderTextPos.set(snapshot.label.field_1352, snapshot.label.field_1351, snapshot.label.field_1350);
        if (!NametagUtils.to2D((Vector3d)this.renderTextPos, (double)((Double)this.damageScale.get()))) {
            return;
        }
        String label = snapshot.damageLabel;
        TextRenderer text = TextRenderer.get();
        if (text == null) {
            return;
        }
        NametagUtils.begin((Vector3d)this.renderTextPos);
        text.begin(1.0, false, true);
        double width = text.getWidth(label, true);
        double height = text.getHeight(true);
        text.render(label, -width / 2.0, -height / 2.0, PPTCrystal.colorWithAlpha((Color)this.damageColor.get(), alpha), true);
        text.end();
        NametagUtils.end();
    }

    private boolean shouldRender(RenderKind kind) {
        return kind == RenderKind.Place ? (Boolean)this.renderPlace.get() : (Boolean)this.renderBreak.get();
    }

    private boolean isPendingSnapshot(RenderSnapshot snapshot) {
        if (snapshot == null) {
            return false;
        }
        PendingSupport support = this.pendingSupport;
        if (support != null && support.render == snapshot) {
            return true;
        }
        PendingCrystal crystal = this.pendingCrystal;
        if (crystal != null && crystal.render == snapshot) {
            return true;
        }
        for (AttackRecord record : this.attacks.values()) {
            if (record.render != snapshot) continue;
            return true;
        }
        return false;
    }

    private double fadeAlpha(RenderPulse pulse, float tickDelta) {
        double age = Math.max(0.0, (double)((float)(this.clientTick - pulse.startedTick) + tickDelta));
        return class_3532.method_15350((double)(1.0 - age / (double)((Integer)this.fadeTime.get()).intValue()), (double)0.0, (double)1.0);
    }

    private static Color colorWithAlpha(Color color, double alpha) {
        if (alpha >= 0.999) {
            return color;
        }
        return new Color(color.r, color.g, color.b, class_3532.method_15340((int)((int)Math.round((double)color.a * alpha)), (int)0, (int)255));
    }

    private boolean canRun() {
        if (this.mc.field_1724 == null || this.mc.field_1687 == null || this.mc.field_1761 == null || this.mc.method_1562() == null || !this.mc.field_1724.method_5805() || this.mc.field_1724.method_68878() || this.mc.field_1724.method_7325() || this.mc.field_1724.method_5765() || this.mc.field_1724.method_6128() || this.mc.field_1724.method_31549().field_7479) {
            return false;
        }
        if (PPTCrystal.totalHealth((class_1657)this.mc.field_1724) < (Double)this.pauseHealth.get()) {
            return false;
        }
        if (((Boolean)this.pauseOnUse.get()).booleanValue() && (this.mc.field_1724.method_6115() || this.mc.field_1755 == null && this.mc.field_1690.field_1904.method_1434())) {
            return false;
        }
        return (Boolean)this.pauseOnMine.get() == false || this.mc.field_1755 != null || !this.mc.field_1690.field_1886.method_1434();
    }

    private List<class_1657> collectTargets() {
        double rangeSquared = (Double)this.targetRange.get() * (Double)this.targetRange.get();
        ArrayList<class_1657> targets = new ArrayList<class_1657>();
        for (class_1657 player2 : this.mc.field_1687.method_18456()) {
            if (player2 == this.mc.field_1724 || !player2.method_5805() || player2.method_68878() || player2.method_7325() || !Friends.get().shouldAttack(player2) || this.mc.field_1724.method_5858((class_1297)player2) > rangeSquared) continue;
            targets.add(player2);
        }
        targets.sort(Comparator.comparingDouble(player -> this.mc.field_1724.method_5858((class_1297)player)).thenComparingInt(class_1297::method_5628));
        if (targets.size() > (Integer)this.maxTargets.get()) {
            return new ArrayList<class_1657>(targets.subList(0, (Integer)this.maxTargets.get()));
        }
        return targets;
    }

    private BreakPlan findBestBreak(List<class_1657> targets) {
        BreakPlan best = null;
        for (class_1297 entity : this.mc.field_1687.method_18112()) {
            class_1511 crystal;
            BreakPlan plan;
            if (!(entity instanceof class_1511) || (plan = this.scoreBreakCandidate(crystal = (class_1511)entity, targets)) == null) continue;
            if (best == null) {
                best = plan;
                continue;
            }
            double rawDiff = plan.damage.score() - best.damage.score();
            if (Math.abs(rawDiff) > 0.5) {
                if (!(rawDiff > 0.0)) continue;
                best = plan;
                continue;
            }
            if (!(plan.adaptiveScore > best.adaptiveScore) && (!PPTCrystal.sameScore(plan.adaptiveScore, best.adaptiveScore) || plan.crystal.method_5628() >= best.crystal.method_5628())) continue;
            best = plan;
        }
        return best;
    }

    private BreakPlan scoreBreakCandidate(class_1511 crystal, List<class_1657> targets) {
        class_243 aim;
        if (!crystal.method_5805() || !this.canAttackCrystal(crystal)) {
            return null;
        }
        AttackRecord record = this.attacks.get(crystal.method_5628());
        if (record != null) {
            if (record.attempts >= (Integer)this.maxAttempts.get()) {
                return null;
            }
            if (this.clientTick - record.lastTick < (Integer)this.retryDelay.get()) {
                return null;
            }
        }
        if ((aim = this.findBreakAim(crystal)) == null) {
            return null;
        }
        DamageProfile damage = this.scoreExplosion(crystal.method_73189(), null, targets);
        if (damage == null) {
            return null;
        }
        class_2338 support = this.crystalToSupport.get(crystal.method_5628());
        if (support == null) {
            support = crystal.method_24515().method_10074();
        }
        double adaptiveScore = damage.score();
        return new BreakPlan(crystal, support, aim, damage, adaptiveScore);
    }

    private void runBreak(BreakPlan plan) {
        int weaponSlot = this.weaknessWeaponSlot(plan.crystal);
        if (weaponSlot == Integer.MIN_VALUE) {
            this.lookGate.invalidate();
            this.refill.cancel();
            this.restoreSilentSlot();
            return;
        }
        if (!this.prepareAttackSlot(weaponSlot)) {
            return;
        }
        if (!this.canAttackCrystal(plan.crystal) || !this.scoreStillSafe(plan.crystal.method_73189(), null, plan.damage.target)) {
            this.lookGate.invalidate();
            return;
        }
        this.selectedRender = PPTCrystal.breakRenderSnapshot(plan);
        double[] rotation = PPTCrystal.rotationTo(plan.aim);
        if (!this.holdAndGateEntity(plan.crystal, rotation[0], rotation[1])) {
            return;
        }
        if (!this.actionWindowOpen(CrystalAction.Break, plan.base)) {
            return;
        }
        this.mc.field_1724.field_3944.method_52787((class_2596)class_2824.method_34206((class_1297)plan.crystal, (boolean)this.mc.field_1724.method_5715()));
        this.mc.field_1724.method_6104(class_1268.field_5808);
        this.armActionCooldown(CrystalAction.Break, plan.base);
        this.recordSupportBreak(plan.base);
        AttackRecord record = this.attacks.computeIfAbsent(plan.crystal.method_5628(), ignored -> new AttackRecord());
        record.render = this.selectedRender;
        ++record.attempts;
        record.lastTick = this.clientTick;
        this.recordRenderAction(this.selectedRender);
    }

    private void runPlace(PlacePlan plan, boolean pendingFollowup) {
        if (plan.support) {
            this.placeSupport(plan);
        } else if (this.placeCrystal(plan, pendingFollowup) && pendingFollowup) {
            this.pendingSupport = null;
        }
    }

    private boolean hasPlacementItems(PlacePlan plan) {
        return plan.support ? this.hasItemAvailable(class_1802.field_8281) && this.hasItemAvailable(class_1802.field_8301) : this.hasItemAvailable(class_1802.field_8301);
    }

    private boolean hasItemAvailable(class_1792 item) {
        if (this.mc.field_1724.method_6079().method_31574(item)) {
            return true;
        }
        int selected = this.mc.field_1724.method_31548().method_67532();
        if (this.pickItem.get() == PickItemMode.None) {
            return this.mc.field_1724.method_31548().method_5438(selected).method_31574(item);
        }
        return InvUtils.find((class_1792[])new class_1792[]{item}).found();
    }

    private void recordSupportPlace(class_2338 pos) {
        if (!((Boolean)this.multiPointPlace.get()).booleanValue()) {
            return;
        }
        SupportState state = this.supportStates.computeIfAbsent(pos, SupportState::new);
        state.recordPlace(System.currentTimeMillis());
        if (this.lastSupportPos != null && this.lastSupportPos.equals((Object)pos)) {
            ++state.consecutiveUses;
        } else {
            SupportState prev;
            if (this.lastSupportPos != null && (prev = this.supportStates.get(this.lastSupportPos)) != null) {
                prev.consecutiveUses = 0;
            }
            state.consecutiveUses = 1;
            this.lastSupportPos = pos;
        }
    }

    private void recordSupportBreak(class_2338 pos) {
        if (!((Boolean)this.multiPointPlace.get()).booleanValue() || pos == null) {
            return;
        }
        SupportState state = this.supportStates.computeIfAbsent(pos, SupportState::new);
        state.recordBreak(System.currentTimeMillis());
    }

    private double applyAdaptivePenalty(double rawScore, class_2338 support) {
        if (!((Boolean)this.multiPointPlace.get()).booleanValue()) {
            return rawScore;
        }
        SupportState state = this.supportStates.get(support);
        if (state == null) {
            return rawScore;
        }
        long now = System.currentTimeMillis();
        int places = state.recentPlaces(now, 500L);
        int breaks = state.recentBreaks(now, 500L);
        double penalty = (double)places * 0.1 + (double)breaks * 0.1 + (double)state.consecutiveUses * 0.05;
        return rawScore - Math.min(0.5, penalty);
    }

    private void cleanupSupportStates() {
        if (!((Boolean)this.multiPointPlace.get()).booleanValue()) {
            this.supportStates.clear();
            this.lastSupportPos = null;
            return;
        }
        long now = System.currentTimeMillis();
        if (now - this.lastSupportCleanup > 1000L) {
            this.supportStates.values().removeIf(s -> now - s.lastActivity() > 2000L);
            this.lastSupportCleanup = now;
        }
    }

    private PlacePlan findBestPlace(List<class_1657> targets, boolean supportCandidate) {
        this.cleanupSupportStates();
        int radius = class_3532.method_15384((double)((Double)this.placeRange.get())) + 1;
        PlacePlan best = null;
        for (class_2338 iterated : class_2338.method_25996((class_2338)this.mc.field_1724.method_24515(), (int)radius, (int)radius, (int)radius)) {
            class_2338 base = iterated.method_10062();
            PlacePlan candidate = this.makePlacePlan(base, supportCandidate, targets);
            if (candidate == null) continue;
            if (best == null) {
                best = candidate;
                continue;
            }
            double rawDiff = candidate.damage.score - best.damage.score;
            if (Math.abs(rawDiff) > 0.5) {
                if (!(rawDiff > 0.0)) continue;
                best = candidate;
                continue;
            }
            if (!(candidate.adaptiveScore > best.adaptiveScore) && (!PPTCrystal.sameScore(candidate.adaptiveScore, best.adaptiveScore) || PPTCrystal.comparePos(candidate.base, best.base) >= 0)) continue;
            best = candidate;
        }
        return best;
    }

    private PlacePlan makePlacePlan(class_2338 base, boolean supportCandidate, List<class_1657> targets) {
        class_3965 hit;
        if (supportCandidate ? !this.canBecomeSupport(base) : !this.isExistingBaseValid(base)) {
            return null;
        }
        class_243 explosion = PPTCrystal.crystalSpawn(base);
        DamageProfile damage = this.scoreExplosion(explosion, (class_2338)(supportCandidate ? base : null), targets);
        if (damage == null) {
            return null;
        }
        class_3965 class_39652 = hit = supportCandidate ? this.findSupportPlacementHit(base) : this.findCrystalBaseHit(base);
        if (hit == null) {
            return null;
        }
        double adaptiveScore = this.applyAdaptivePenalty(damage.score, base);
        return new PlacePlan(base, hit, supportCandidate, damage, adaptiveScore);
    }

    private PlacePlan makeClientPacedSupportPlan(class_2338 base, List<class_1657> targets) {
        if (!this.canUseClientPacedSupport(base)) {
            return null;
        }
        DamageProfile damage = this.scoreExplosion(PPTCrystal.crystalSpawn(base), base, targets);
        if (damage == null) {
            return null;
        }
        class_3965 hit = this.findTargetHit(base, class_2350.field_11036);
        if (hit == null) {
            return null;
        }
        double adaptiveScore = this.applyAdaptivePenalty(damage.score, base);
        return new PlacePlan(base, hit, false, damage, adaptiveScore);
    }

    private boolean placeCrystal(PlacePlan plan, boolean assumedSupport) {
        boolean baseValid;
        HeldItem crystal = this.ensureHeld(class_1802.field_8301, this.chooseDestination());
        if (crystal == null) {
            return false;
        }
        boolean bl = baseValid = assumedSupport ? this.canUseClientPacedSupport(plan.base) : this.isExistingBaseValid(plan.base);
        if (!baseValid || !this.scoreStillSafe(PPTCrystal.crystalSpawn(plan.base), assumedSupport ? plan.base : null, plan.damage.target)) {
            this.lookGate.invalidate();
            return false;
        }
        class_3965 hit = this.findTargetHit(plan.base, plan.hit.method_17780());
        if (hit == null) {
            this.lookGate.invalidate();
            return false;
        }
        this.selectedRender = PPTCrystal.placeRenderSnapshot(plan);
        double[] rotation = PPTCrystal.rotationTo(hit.method_17784());
        if (!this.holdAndGateBlock(hit, rotation[0], rotation[1])) {
            return false;
        }
        if (!this.actionWindowOpen(CrystalAction.Place, plan.base)) {
            return false;
        }
        if (!this.interactBlock(crystal, hit)) {
            return false;
        }
        this.mc.field_1724.method_6104(crystal.hand);
        this.armActionCooldown(CrystalAction.Place, plan.base);
        ++this.placePointSequence;
        this.pendingCrystal = new PendingCrystal(plan.base, this.clientTick, this.selectedRender, null);
        this.recordSupportPlace(plan.base);
        this.recordRenderAction(this.selectedRender);
        return true;
    }

    private void placeSupport(PlacePlan plan) {
        HeldItem obsidian = this.ensureHeld(class_1802.field_8281, this.chooseDestination());
        if (obsidian == null) {
            return;
        }
        if (!this.canBecomeSupport(plan.base) || !this.scoreStillSafe(PPTCrystal.crystalSpawn(plan.base), plan.base, plan.damage.target)) {
            this.lookGate.invalidate();
            return;
        }
        class_3965 hit = this.findSupportPlacementHit(plan.base);
        if (hit == null) {
            this.lookGate.invalidate();
            return;
        }
        this.selectedRender = PPTCrystal.placeRenderSnapshot(plan);
        double[] rotation = PPTCrystal.rotationTo(hit.method_17784());
        if (!this.holdAndGateBlock(hit, rotation[0], rotation[1])) {
            return;
        }
        if (!this.actionWindowOpen(CrystalAction.Place, plan.base)) {
            return;
        }
        if (!this.interactBlock(obsidian, hit)) {
            return;
        }
        this.mc.field_1724.method_6104(obsidian.hand);
        this.armActionCooldown(CrystalAction.Place, plan.base);
        ++this.placePointSequence;
        this.pendingSupport = new PendingSupport(plan.base, this.clientTick, this.selectedRender);
        this.recordSupportPlace(plan.base);
        this.recordRenderAction(this.selectedRender);
    }

    private HeldItem ensureHeld(class_1792 item, int destination) {
        if (this.mc.field_1724.method_6079().method_31574(item)) {
            this.refill.cancel();
            this.restoreSilentSlot();
            return new HeldItem(class_1268.field_5810, -1);
        }
        int selected = this.mc.field_1724.method_31548().method_67532();
        if (this.pickItem.get() == PickItemMode.None) {
            this.refill.cancel();
            this.restoreSilentSlot();
            if (!this.mc.field_1724.method_31548().method_5438(selected).method_31574(item)) {
                return null;
            }
            this.rememberCrystalSlot(item, selected);
            return new HeldItem(class_1268.field_5808, selected);
        }
        int hotbar = this.findHotbarSlot(item);
        if (hotbar < 0) {
            int refillDestination;
            int n = refillDestination = item == class_1802.field_8301 ? this.lastCrystalHotbarSlot : destination;
            if (refillDestination < 0 || refillDestination > 8) {
                this.refill.cancel();
                this.lookGate.invalidate();
                return null;
            }
            GrimHotbarRefill.Result result = this.refill.request(item, refillDestination);
            if (!(result instanceof GrimHotbarRefill.Result.Ready)) {
                this.lookGate.invalidate();
                return null;
            }
            GrimHotbarRefill.Result.Ready ready = (GrimHotbarRefill.Result.Ready)result;
            hotbar = ready.hotbarSlot();
        } else {
            this.refill.cancel();
        }
        this.rememberCrystalSlot(item, hotbar);
        if (!this.selectSlotForAction(hotbar)) {
            return null;
        }
        return new HeldItem(class_1268.field_5808, hotbar);
    }

    private void rememberCrystalSlot(class_1792 item, int slot) {
        if (item == class_1802.field_8301 && slot >= 0 && slot <= 8) {
            this.lastCrystalHotbarSlot = slot;
        }
    }

    private boolean prepareAttackSlot(int weaponSlot) {
        if (weaponSlot < 0) {
            if (this.pickItem.get() == PickItemMode.Silent) {
                this.restoreSilentSlot();
            }
            return true;
        }
        if (this.pickItem.get() == PickItemMode.None) {
            this.restoreSilentSlot();
            return this.mc.field_1724.method_31548().method_67532() == weaponSlot;
        }
        return this.selectSlotForAction(weaponSlot);
    }

    private boolean selectSlotForAction(int slot) {
        if (slot < 0 || slot > 8) {
            return false;
        }
        if (this.pickItem.get() == PickItemMode.Silent) {
            return GrimCombatCoordinator.selectSilent(this, slot);
        }
        this.restoreSilentSlot();
        return this.mc.field_1724.method_31548().method_67532() == slot || InvUtils.swap((int)slot, (boolean)false);
    }

    private void restoreSilentSlot() {
        GrimCombatCoordinator.restoreSilent(this);
    }

    private boolean interactBlock(HeldItem heldItem, class_3965 hit) {
        if (SEQUENCED_PACKET_SENDER == null) {
            return false;
        }
        class_7204 creator = sequence -> new class_2885(heldItem.hand, hit, sequence);
        try {
            SEQUENCED_PACKET_SENDER.invoke(this.mc.field_1761, this.mc.field_1687, creator);
            return true;
        }
        catch (Throwable ignored) {
            return false;
        }
    }

    private static MethodHandle findSequencedPacketSender() {
        for (Method method : class_636.class.getDeclaredMethods()) {
            Class<?>[] parameters = method.getParameterTypes();
            if (method.getReturnType() != Void.TYPE || parameters.length != 2 || parameters[0] != class_638.class || parameters[1] != class_7204.class) continue;
            try {
                method.setAccessible(true);
                return MethodHandles.lookup().unreflect(method);
            }
            catch (IllegalAccessException | RuntimeException ignored) {
                return null;
            }
        }
        return null;
    }

    static boolean sequencedPacketSenderAvailable() {
        return SEQUENCED_PACKET_SENDER != null;
    }

    private int weaknessWeaponSlot(class_1511 crystal) {
        if (!((Boolean)this.antiWeakness.get()).booleanValue() || !this.mc.field_1724.method_6059(class_1294.field_5911)) {
            return -1;
        }
        if (this.pickItem.get() == PickItemMode.None) {
            int selected = this.mc.field_1724.method_31548().method_67532();
            class_1799 held = this.mc.field_1724.method_31548().method_5438(selected);
            return DamageUtils.getAttackDamage((class_1309)this.mc.field_1724, (class_1297)crystal, (class_1799)held) > 0.0f ? selected : Integer.MIN_VALUE;
        }
        int bestSlot = -1;
        float bestDamage = 0.0f;
        for (int slot = 0; slot < 9; ++slot) {
            class_1799 stack = this.mc.field_1724.method_31548().method_5438(slot);
            float damage = DamageUtils.getAttackDamage((class_1309)this.mc.field_1724, (class_1297)crystal, (class_1799)stack);
            if (!(damage > bestDamage)) continue;
            bestDamage = damage;
            bestSlot = slot;
        }
        return bestSlot < 0 ? Integer.MIN_VALUE : bestSlot;
    }

    private DamageProfile scoreExplosion(class_243 explosion, class_2338 obsidianOverride, List<class_1657> targets) {
        float selfDamage = this.conservativeDamage((class_1657)this.mc.field_1724, explosion, obsidianOverride, false);
        if ((double)selfDamage > (Double)this.maxSelfDamage.get()) {
            return null;
        }
        if (((Boolean)this.antiSuicide.get()).booleanValue() && PPTCrystal.totalHealth((class_1657)this.mc.field_1724) - (double)selfDamage <= (Double)this.safetyReserve.get()) {
            return null;
        }
        DamageProfile best = null;
        for (class_1657 target : targets) {
            float targetDamage = this.conservativeDamage(target, explosion, obsidianOverride, true);
            double required = PPTCrystal.totalHealth(target) <= (Double)this.facePlaceHealth.get() ? Math.min((Double)this.minDamage.get(), 1.0) : (Double)this.minDamage.get();
            if ((double)targetDamage < required || (double)(targetDamage - selfDamage) < (Double)this.minAdvantage.get()) continue;
            double score = (double)targetDamage * 10.0 - (double)selfDamage;
            if ((double)targetDamage >= PPTCrystal.totalHealth(target)) {
                score += 1000.0;
            }
            DamageProfile candidate = new DamageProfile(target, targetDamage, selfDamage, score);
            if (best != null && !PPTCrystal.better(candidate, best)) continue;
            best = candidate;
        }
        return best;
    }

    private boolean scoreStillSafe(class_243 explosion, class_2338 obsidianOverride, class_1657 target) {
        if (target == null || !target.method_5805() || !Friends.get().shouldAttack(target)) {
            return false;
        }
        if (target.method_68878() || target.method_7325() || this.mc.field_1724.method_5858((class_1297)target) > (Double)this.targetRange.get() * (Double)this.targetRange.get()) {
            return false;
        }
        return this.scoreExplosion(explosion, obsidianOverride, List.of(target)) != null;
    }

    private float conservativeDamage(class_1657 entity, class_243 explosion, class_2338 obsidianOverride, boolean target) {
        DamageUtils.RaycastFactory exactFactory = (context, pos) -> {
            class_2680 state = obsidianOverride != null && pos.equals((Object)obsidianOverride) ? class_2246.field_10540.method_9564() : this.mc.field_1687.method_8320(pos);
            return state.method_26220((class_1922)this.mc.field_1687, pos).method_1092(context.start(), context.end(), pos);
        };
        float current = DamageUtils.crystalDamage((class_1309)entity, (class_243)entity.method_73189(), (class_238)entity.method_5829(), (class_243)explosion, (DamageUtils.RaycastFactory)exactFactory);
        if (!((Boolean)this.predictMovement.get()).booleanValue()) {
            return current;
        }
        class_243 velocity = entity.method_18798();
        float predicted = DamageUtils.crystalDamage((class_1309)entity, (class_243)entity.method_73189().method_1019(velocity), (class_238)entity.method_5829().method_997(velocity), (class_243)explosion, (DamageUtils.RaycastFactory)exactFactory);
        return target ? Math.min(current, predicted) : Math.max(current, predicted);
    }

    private boolean canAttackCrystal(class_1511 crystal) {
        if (!this.mc.field_1724.method_76729(crystal.method_5829(), 0.0)) {
            return false;
        }
        double range = this.effectiveBreakRange();
        return PPTCrystal.squaredDistanceToBox(this.mc.field_1724.method_33571(), crystal.method_5829()) <= range * range;
    }

    private double effectiveBreakRange() {
        return (Double)this.breakRange.get();
    }

    private boolean isExistingBaseValid(class_2338 base) {
        class_2680 state = this.mc.field_1687.method_8320(base);
        if (!state.method_27852(class_2246.field_10540) && !state.method_27852(class_2246.field_9987)) {
            return false;
        }
        if (!this.mc.field_1687.method_22347(base.method_10084())) {
            return false;
        }
        if (!this.mc.field_1724.method_56093(base, 0.0)) {
            return false;
        }
        class_238 class_2383 = new class_238(base);
        if (PPTCrystal.squaredDistanceToBox(this.mc.field_1724.method_33571(), class_2383) > (Double)this.placeRange.get() * (Double)this.placeRange.get()) {
            return false;
        }
        return this.placementSpaceClear(base);
    }

    private boolean canBecomeSupport(class_2338 base) {
        if (!(this.mc.field_1687.method_8320(base).method_45474() && this.mc.field_1687.method_22347(base.method_10084()) && class_2246.field_10540.method_9564().method_26184((class_4538)this.mc.field_1687, base) && this.placementSpaceClear(base))) {
            return false;
        }
        return this.findSupportPlacementHit(base) != null;
    }

    private boolean canUseClientPacedSupport(class_2338 base) {
        if (!this.mc.field_1724.method_56093(base, 0.0)) {
            return false;
        }
        class_238 class_2383 = new class_238(base);
        if (PPTCrystal.squaredDistanceToBox(this.mc.field_1724.method_33571(), class_2383) > (Double)this.placeRange.get() * (Double)this.placeRange.get()) {
            return false;
        }
        return this.mc.field_1687.method_22347(base.method_10084()) && this.placementSpaceClear(base);
    }

    private boolean placementSpaceClear(class_2338 base) {
        for (class_1297 entity : this.mc.field_1687.method_8335(null, PPTCrystal.crystalPlacementBox(base))) {
            if (entity instanceof class_1511) {
                AttackRecord record;
                class_1511 crystal = (class_1511)entity;
                if (!((Boolean)this.sync.get()).booleanValue() && (record = this.attacks.get(crystal.method_5628())) != null && record.attempts >= (Integer)this.maxAttempts.get()) continue;
            }
            return false;
        }
        return true;
    }

    private class_3965 findSupportPlacementHit(class_2338 target) {
        for (class_2350 face : class_2350.values()) {
            class_3965 hit;
            class_2338 clicked = target.method_10093(face.method_10153());
            class_2680 clickedState = this.mc.field_1687.method_8320(clicked);
            if (clickedState.method_26215() || clickedState.method_45474() || !this.mc.field_1724.method_56093(clicked, 0.0) || PPTCrystal.squaredDistanceToBox(this.mc.field_1724.method_33571(), new class_238(clicked)) > (Double)this.placeRange.get() * (Double)this.placeRange.get() || (hit = this.findTargetHit(clicked, face)) == null) continue;
            return hit;
        }
        return null;
    }

    private class_3965 findTargetHit(class_2338 clicked, class_2350 requiredFace) {
        class_2350 face;
        class_3965 visible = this.visibleHit(clicked, requiredFace);
        if (visible != null) {
            return visible;
        }
        if (this.raycastMode.get() == RaycastMode.Visible) {
            return null;
        }
        class_2350 class_23502 = face = requiredFace == null ? PPTCrystal.choosePlausibleFace(clicked, this.mc.field_1724.method_33571()) : requiredFace;
        if (face == null || !PPTCrystal.isPlausibleFace(clicked, face, this.mc.field_1724.method_33571())) {
            return null;
        }
        class_243 point = this.placementPoint(clicked, face, 0);
        return new class_3965(point, face, clicked, false);
    }

    private class_3965 findCrystalBaseHit(class_2338 base) {
        class_3965 top = this.findTargetHit(base, class_2350.field_11036);
        return top != null ? top : this.findTargetHit(base, null);
    }

    private class_3965 visibleHit(class_2338 clicked, class_2350 requiredFace) {
        class_2350[] faces;
        class_2350[] class_2350Array;
        class_243 eye = this.mc.field_1724.method_33571();
        if (requiredFace == null) {
            class_2350Array = class_2350.values();
        } else {
            class_2350[] class_2350Array2 = new class_2350[1];
            class_2350Array = class_2350Array2;
            class_2350Array2[0] = requiredFace;
        }
        for (class_2350 face : faces = class_2350Array) {
            for (int attempt = 0; attempt < MULTI_POINT_FIRST.length; ++attempt) {
                class_243 point = this.placementPoint(clicked, face, attempt);
                class_243 inside = point.method_1023((double)face.method_10148() * 0.001, (double)face.method_10164() * 0.001, (double)face.method_10165() * 0.001);
                class_3965 result = this.mc.field_1687.method_17742(new class_3959(eye, inside, class_3959.class_3960.field_17558, class_3959.class_242.field_1348, (class_1297)this.mc.field_1724));
                if (result.method_17783() != class_239.class_240.field_1332 || !result.method_17777().equals((Object)clicked) || requiredFace != null && result.method_17780() != requiredFace) continue;
                return result;
            }
        }
        return null;
    }

    private class_243 placementPoint(class_2338 pos, class_2350 side, int attempt) {
        int ordinal = PPTCrystal.multiPointOrdinal(pos, side, this.placePointSequence, attempt);
        return PPTCrystal.facePoint(pos, side, MULTI_POINT_FIRST[ordinal], MULTI_POINT_SECOND[ordinal]);
    }

    static int multiPointOrdinal(class_2338 pos, class_2350 side, long sequence, int attempt) {
        long mixed = (pos.method_10063() ^ (long)side.ordinal() * -4417276706812531889L) + sequence;
        int start = Math.floorMod(mixed, MULTI_POINT_FIRST.length);
        return Math.floorMod(start + attempt, MULTI_POINT_FIRST.length);
    }

    private class_243 findBreakAim(class_1511 crystal) {
        class_238 box = crystal.method_5829();
        if (this.raycastMode.get() == RaycastMode.Grim) {
            return box.method_1005();
        }
        double centerX = (box.field_1323 + box.field_1320) * 0.5;
        double centerY = (box.field_1322 + box.field_1325) * 0.5;
        double centerZ = (box.field_1321 + box.field_1324) * 0.5;
        double xInset = Math.min(0.35, (box.field_1320 - box.field_1323) * 0.35);
        double yInset = Math.min(0.65, (box.field_1325 - box.field_1322) * 0.35);
        double zInset = Math.min(0.35, (box.field_1324 - box.field_1321) * 0.35);
        for (double y : new double[]{centerY, centerY - yInset, centerY + yInset}) {
            for (double x : new double[]{centerX, centerX - xInset, centerX + xInset}) {
                for (double z : new double[]{centerZ, centerZ - zInset, centerZ + zInset}) {
                    class_243 aim = new class_243(x, y, z);
                    if (!this.hasClearBlockRay(aim)) continue;
                    return aim;
                }
            }
        }
        return null;
    }

    private boolean hasClearBlockRay(class_243 target) {
        class_3965 hit = this.mc.field_1687.method_17742(new class_3959(this.mc.field_1724.method_33571(), target, class_3959.class_3960.field_17558, class_3959.class_242.field_1348, (class_1297)this.mc.field_1724));
        if (hit.method_17783() == class_239.class_240.field_1333) {
            return true;
        }
        double targetDistance = this.mc.field_1724.method_33571().method_1025(target);
        return this.mc.field_1724.method_33571().method_1025(hit.method_17784()) + 1.0E-4 >= targetDistance;
    }

    private boolean holdAndGateBlock(class_3965 hit, double yaw, double pitch) {
        if (this.sentLookHitsBlock(hit)) {
            this.holdSentLook();
            this.lookGate.invalidate();
            return true;
        }
        if (!this.queueSteppedRotation(yaw, pitch)) {
            this.lookGate.invalidate();
            return false;
        }
        if (((Boolean)this.speedMode.get()).booleanValue()) {
            this.lookGate.invalidate();
            return true;
        }
        if (!this.lookGate.readyFor(hit)) {
            return false;
        }
        boolean valid = this.sentLookHitsBlock(hit);
        if (!valid) {
            this.lookGate.invalidate();
        }
        return valid;
    }

    private boolean holdAndGateEntity(class_1511 crystal, double yaw, double pitch) {
        if (this.sentLookHitsEntity(crystal)) {
            this.holdSentLook();
            this.lookGate.invalidate();
            return true;
        }
        if (!this.queueSteppedRotation(yaw, pitch)) {
            this.lookGate.invalidate();
            return false;
        }
        if (((Boolean)this.speedMode.get()).booleanValue()) {
            this.lookGate.invalidate();
            return true;
        }
        if (!this.lookGate.readyForEntity(crystal.method_5628())) {
            return false;
        }
        boolean valid = this.sentLookHitsEntity(crystal);
        if (!valid) {
            this.lookGate.invalidate();
        }
        return valid;
    }

    private void dangerBreakFromEvent(BreakPlan plan) {
        if (this.mc.field_1724 == null || this.mc.field_1687 == null) {
            return;
        }
        if (!this.actionCooldownPassed(CrystalAction.Break, plan.base)) {
            return;
        }
        if (((Boolean)this.dangerMode.get()).booleanValue()) {
            GrimCombatCoordinator.forceAllowNextAction();
        } else if (!GrimCombatCoordinator.claimAction(this)) {
            return;
        }
        int weaponSlot = this.weaknessWeaponSlot(plan.crystal);
        if (weaponSlot == Integer.MIN_VALUE) {
            return;
        }
        if (!this.prepareAttackSlot(weaponSlot)) {
            return;
        }
        class_243 aim = this.findBreakAim(plan.crystal);
        if (aim == null) {
            return;
        }
        double[] rotation = PPTCrystal.rotationTo(aim);
        this.queueSteppedRotation(rotation[0], rotation[1]);
        this.mc.field_1724.field_3944.method_52787((class_2596)class_2824.method_34206((class_1297)plan.crystal, (boolean)this.mc.field_1724.method_5715()));
        this.mc.field_1724.method_6104(class_1268.field_5808);
        this.armActionCooldown(CrystalAction.Break, plan.base);
        AttackRecord record = this.attacks.computeIfAbsent(plan.crystal.method_5628(), ignored -> new AttackRecord());
        ++record.attempts;
        record.lastTick = this.clientTick;
    }

    private boolean queueSteppedRotation(double targetYaw, double targetPitch) {
        double currentYaw;
        double d = this.sentLookKnown ? (double)this.sentYaw : (currentYaw = GrimCombatCoordinator.serverLookKnown() ? (double)GrimCombatCoordinator.serverYaw() : (double)Rotations.serverYaw);
        double currentPitch = this.sentLookKnown ? (double)this.sentPitch : (GrimCombatCoordinator.serverLookKnown() ? (double)GrimCombatCoordinator.serverPitch() : (double)Rotations.serverPitch);
        double yawDelta = class_3532.method_15338((double)(targetYaw - currentYaw));
        double pitchDelta = targetPitch - currentPitch;
        double nextYaw = PPTCrystal.steppedAngle(currentYaw, targetYaw, (Double)this.yawStep.get());
        double nextPitch = class_3532.method_15350((double)(currentPitch + class_3532.method_15350((double)pitchDelta, (double)(-((Double)this.pitchStep.get()).doubleValue()), (double)((Double)this.pitchStep.get()))), (double)-90.0, (double)90.0);
        boolean finalRotation = Math.abs(yawDelta) <= (Double)this.yawStep.get() + 1.0E-4 && Math.abs(pitchDelta) <= (Double)this.pitchStep.get() + 1.0E-4;
        this.queuedRotation = new RotationIntent((float)nextYaw, (float)nextPitch);
        return finalRotation;
    }

    private void holdSentLook() {
        this.queuedRotation = new RotationIntent(this.sentYaw, this.sentPitch);
    }

    private void applyQueuedRotationInput() {
        RotationIntent intent = this.queuedRotation;
        this.queuedRotation = null;
        class_746 player = this.mc.field_1724;
        if (intent == null || player == null || player.method_5765() || player.field_3913 == null) {
            return;
        }
        this.restoreRotationInput();
        this.rotationInput = new AuraRotationInput(player.field_3913, player, intent);
        player.field_3913 = this.rotationInput;
    }

    private void restoreRotationInput() {
        AuraRotationInput input = this.rotationInput;
        if (input == null) {
            return;
        }
        input.restorePlayerRotation();
        if (this.mc.field_1724 == input.player && this.mc.field_1724.field_3913 == input) {
            this.mc.field_1724.field_3913 = input.delegate;
        }
        this.rotationInput = null;
    }

    @Override
    public void suspendForItemUse() {
        this.restoreRotationInput();
        this.queuedRotation = null;
        this.lookGate.invalidate();
    }

    static class_10185 remapPlayerInput(class_10185 original, class_241 movement, float cameraYaw, float silentYaw) {
        class_241 sourceMovement;
        class_10185 source = original == null ? class_10185.field_54098 : original;
        class_241 class_2412 = sourceMovement = movement == null ? class_241.field_1340 : movement;
        if (sourceMovement.method_35587() <= 1.0E-5f) {
            return new class_10185(false, false, false, false, source.comp_3163(), source.comp_3164(), false);
        }
        float delta = (cameraYaw - silentYaw) * ((float)Math.PI / 180);
        float cos = class_3532.method_15362((double)delta);
        float sin = class_3532.method_15374((double)delta);
        int sideways = class_3532.method_15340((int)Math.round(sourceMovement.field_1343 * cos - sourceMovement.field_1342 * sin), (int)-1, (int)1);
        int forward = class_3532.method_15340((int)Math.round(sourceMovement.field_1342 * cos + sourceMovement.field_1343 * sin), (int)-1, (int)1);
        return new class_10185(forward > 0, forward < 0, sideways > 0, sideways < 0, source.comp_3163(), source.comp_3164(), source.comp_3165() && forward > 0);
    }

    private static class_241 movementFor(class_10185 input) {
        float sideways = (input.comp_3161() ? 1.0f : 0.0f) - (input.comp_3162() ? 1.0f : 0.0f);
        float forward = (input.comp_3159() ? 1.0f : 0.0f) - (input.comp_3160() ? 1.0f : 0.0f);
        return new class_241(sideways, forward).method_35581();
    }

    private boolean sentLookHitsBlock(class_3965 target) {
        double rayLength;
        if (!this.sentLookKnown || target == null || this.mc.field_1724 == null) {
            return false;
        }
        class_243 eye = this.mc.field_1724.method_33571();
        if (!PPTCrystal.rayIntersectsBox(eye, this.sentYaw, this.sentPitch, rayLength = ((Double)this.placeRange.get()).doubleValue(), new class_238(target.method_17777()))) {
            return false;
        }
        if (this.raycastMode.get() == RaycastMode.Grim) {
            return true;
        }
        class_243 end = eye.method_1019(class_243.method_1030((float)this.sentPitch, (float)this.sentYaw).method_1021(rayLength));
        class_3965 visible = this.mc.field_1687.method_17742(new class_3959(eye, end, class_3959.class_3960.field_17558, class_3959.class_242.field_1348, (class_1297)this.mc.field_1724));
        return visible.method_17783() == class_239.class_240.field_1332 && visible.method_17777().equals((Object)target.method_17777()) && visible.method_17780() == target.method_17780();
    }

    private boolean sentLookHitsEntity(class_1511 crystal) {
        return this.sentLookKnown && crystal != null && this.mc.field_1724 != null && PPTCrystal.rayIntersectsBox(this.mc.field_1724.method_33571(), this.sentYaw, this.sentPitch, this.effectiveBreakRange(), crystal.method_5829());
    }

    private boolean actionWindowOpen(CrystalAction action, class_2338 base) {
        return !(!this.actionCooldownPassed(action, base) || !GrimCombatCoordinator.claimAction(this) || (Boolean)this.pauseOnUse.get() != false && (this.mc.field_1724.method_6115() || this.mc.field_1755 == null && this.mc.field_1690.field_1904.method_1434()) || (Boolean)this.pauseOnMine.get() != false && this.mc.field_1755 == null && this.mc.field_1690.field_1886.method_1434());
    }

    private void pruneState() {
        this.attacks.entrySet().removeIf(entry -> {
            class_1297 entity = this.mc.field_1687 == null ? null : this.mc.field_1687.method_8469(((Integer)entry.getKey()).intValue());
            return !(entity instanceof class_1511) || !entity.method_5805();
        });
        if (this.pendingCrystal != null && this.clientTick - this.pendingCrystal.sentTick > 1) {
            this.pendingCrystal = null;
        }
    }

    private void pruneRenderHistory() {
        if (!((Boolean)this.renderEnabled.get()).booleanValue() || !((Boolean)this.renderFade.get()).booleanValue()) {
            this.renderHistory.clear();
            return;
        }
        this.renderHistory.removeIf(pulse -> this.clientTick - pulse.startedTick > (Integer)this.fadeTime.get());
    }

    private void recordRenderAction(RenderSnapshot snapshot) {
        if (snapshot == null || !((Boolean)this.renderEnabled.get()).booleanValue() || !((Boolean)this.renderFade.get()).booleanValue()) {
            return;
        }
        this.renderHistory.removeIf(pulse -> PPTCrystal.sameRenderTarget(pulse.snapshot, snapshot));
        if (this.renderHistory.size() >= 64) {
            this.renderHistory.remove(0);
        }
        this.renderHistory.add(new RenderPulse(snapshot, this.clientTick));
    }

    private static boolean sameRenderTarget(RenderSnapshot first, RenderSnapshot second) {
        class_243 secondCenter;
        if (first.kind != second.kind) {
            return false;
        }
        class_243 firstCenter = PPTCrystal.center(first.box);
        return firstCenter.method_1025(secondCenter = PPTCrystal.center(second.box)) < 1.0E-4;
    }

    private static RenderSnapshot placeRenderSnapshot(PlacePlan plan) {
        class_2338 base = plan.base;
        return new RenderSnapshot(RenderKind.Place, new class_238(base), new class_243((double)base.method_10263() + 0.5, (double)base.method_10264() + 1.25, (double)base.method_10260() + 0.5), PPTCrystal.damageLabel(plan.damage));
    }

    private static RenderSnapshot breakRenderSnapshot(BreakPlan plan) {
        class_238 box = plan.crystal.method_5829();
        class_238 snapshot = new class_238(box.field_1323, box.field_1322, box.field_1321, box.field_1320, box.field_1325, box.field_1324);
        class_243 center = PPTCrystal.center(snapshot);
        return new RenderSnapshot(RenderKind.Break, snapshot, new class_243(center.field_1352, snapshot.field_1325 + 0.2, center.field_1350), PPTCrystal.damageLabel(plan.damage));
    }

    private static String damageLabel(DamageProfile damage) {
        return String.format(Locale.ROOT, "T %.1f | S %.1f", Float.valueOf(damage.targetDamage), Float.valueOf(damage.selfDamage));
    }

    private static class_243 center(class_238 box) {
        return new class_243((box.field_1323 + box.field_1320) * 0.5, (box.field_1322 + box.field_1325) * 0.5, (box.field_1321 + box.field_1324) * 0.5);
    }

    private int findHotbarSlot(class_1792 item) {
        for (int slot = 0; slot < 9; ++slot) {
            if (!this.mc.field_1724.method_31548().method_5438(slot).method_31574(item)) continue;
            return slot;
        }
        return -1;
    }

    private int chooseDestination() {
        int selected = this.mc.field_1724.method_31548().method_67532();
        if (this.mc.field_1724.method_31548().method_5438(selected).method_7960()) {
            return selected;
        }
        for (int slot = 0; slot < 9; ++slot) {
            if (!this.mc.field_1724.method_31548().method_5438(slot).method_7960()) continue;
            return slot;
        }
        return selected;
    }

    private static boolean better(DamageProfile candidate, DamageProfile current) {
        if (Math.abs(candidate.score - current.score) > 1.0E-4) {
            return candidate.score > current.score;
        }
        if ((double)Math.abs(candidate.targetDamage - current.targetDamage) > 1.0E-4) {
            return candidate.targetDamage > current.targetDamage;
        }
        if ((double)Math.abs(candidate.selfDamage - current.selfDamage) > 1.0E-4) {
            return candidate.selfDamage < current.selfDamage;
        }
        return candidate.target.method_5628() < current.target.method_5628();
    }

    private static boolean sameScore(DamageProfile first, DamageProfile second) {
        return Math.abs(first.score - second.score) <= 1.0E-4;
    }

    private static boolean sameScore(double first, double second) {
        return Math.abs(first - second) <= 1.0E-4;
    }

    private static int comparePos(class_2338 first, class_2338 second) {
        int y = Integer.compare(first.method_10264(), second.method_10264());
        if (y != 0) {
            return y;
        }
        int x = Integer.compare(first.method_10263(), second.method_10263());
        return x != 0 ? x : Integer.compare(first.method_10260(), second.method_10260());
    }

    private boolean actionCooldownPassed(CrystalAction action, class_2338 base) {
        long now = System.nanoTime();
        long actionDeadline = action == CrystalAction.Place ? this.nextPlaceActionAtNanos : this.nextBreakActionAtNanos;
        class_2338 lastBase = action == CrystalAction.Place ? this.lastPlaceDelayBase : this.lastBreakDelayBase;
        return PPTCrystal.baseDelayPassed(lastBase, base, actionDeadline, now);
    }

    private void armActionCooldown(CrystalAction action, class_2338 base) {
        long now = System.nanoTime();
        if (action == CrystalAction.Place) {
            this.lastPlaceDelayBase = base.method_10062();
            this.nextPlaceActionAtNanos = now + PPTCrystal.randomDelayNanos((Integer)this.minPlaceDelayMs.get(), (Integer)this.maxPlaceDelayMs.get());
        } else {
            this.lastBreakDelayBase = base.method_10062();
            this.nextBreakActionAtNanos = now + PPTCrystal.randomDelayNanos((Integer)this.minBreakDelayMs.get(), (Integer)this.maxBreakDelayMs.get());
        }
    }

    static boolean baseDelayPassed(class_2338 lastBase, class_2338 candidateBase, long deadline, long now) {
        return candidateBase != null && (lastBase == null || !lastBase.equals((Object)candidateBase) || PPTCrystal.deadlinePassed(deadline, now));
    }

    private static boolean deadlinePassed(long deadline, long now) {
        return deadline == 0L || now - deadline >= 0L;
    }

    static long randomDelayNanos(int minimumMs, int maximumMs) {
        int upper;
        int lower = Math.max(0, Math.min(minimumMs, maximumMs));
        long delayMs = lower == (upper = Math.max(0, Math.max(minimumMs, maximumMs))) ? (long)lower : ThreadLocalRandom.current().nextLong(lower, (long)upper + 1L);
        return delayMs * 1000000L;
    }

    private static class_243 crystalSpawn(class_2338 base) {
        return new class_243((double)base.method_10263() + 0.5, (double)base.method_10264() + 1.0, (double)base.method_10260() + 0.5);
    }

    private static class_238 crystalPlacementBox(class_2338 base) {
        class_2338 up = base.method_10084();
        return new class_238((double)up.method_10263(), (double)up.method_10264(), (double)up.method_10260(), (double)up.method_10263() + 1.0, (double)up.method_10264() + 2.0, (double)up.method_10260() + 1.0);
    }

    private static boolean crystalMatchesBase(class_1511 crystal, class_2338 base) {
        class_243 expected = PPTCrystal.crystalSpawn(base);
        return crystal.method_73189().method_1025(expected) < 0.26;
    }

    private static class_243 faceCenter(class_2338 pos, class_2350 side) {
        return new class_243((double)pos.method_10263() + 0.5 + (double)side.method_10148() * 0.5, (double)pos.method_10264() + 0.5 + (double)side.method_10164() * 0.5, (double)pos.method_10260() + 0.5 + (double)side.method_10165() * 0.5);
    }

    private static class_243 facePoint(class_2338 pos, class_2350 side, double first, double second) {
        class_243 center = PPTCrystal.faceCenter(pos, side);
        return switch (side.method_10166()) {
            default -> throw new MatchException(null, null);
            case class_2350.class_2351.field_11052 -> center.method_1031(first, 0.0, second);
            case class_2350.class_2351.field_11051 -> center.method_1031(first, second, 0.0);
            case class_2350.class_2351.field_11048 -> center.method_1031(0.0, second, first);
        };
    }

    static class_2350 choosePlausibleFace(class_2338 pos, class_243 eye) {
        class_2350 best = null;
        double bestSeparation = Double.NEGATIVE_INFINITY;
        for (class_2350 side : class_2350.values()) {
            double separation;
            if (!PPTCrystal.isPlausibleFace(pos, side, eye)) continue;
            switch (side) {
                default: {
                    throw new MatchException(null, null);
                }
                case field_11033: {
                    double d = (double)pos.method_10264() - eye.field_1351;
                    break;
                }
                case field_11036: {
                    double d = eye.field_1351 - ((double)pos.method_10264() + 1.0);
                    break;
                }
                case field_11043: {
                    double d = (double)pos.method_10260() - eye.field_1350;
                    break;
                }
                case field_11035: {
                    double d = eye.field_1350 - ((double)pos.method_10260() + 1.0);
                    break;
                }
                case field_11039: {
                    double d = (double)pos.method_10263() - eye.field_1352;
                    break;
                }
                case field_11034: {
                    double d = separation = eye.field_1352 - ((double)pos.method_10263() + 1.0);
                }
            }
            if (!(separation > bestSeparation)) continue;
            bestSeparation = separation;
            best = side;
        }
        return best;
    }

    static boolean isPlausibleFace(class_2338 pos, class_2350 side, class_243 eye) {
        return switch (side) {
            default -> throw new MatchException(null, null);
            case class_2350.field_11033 -> {
                if (eye.field_1351 <= (double)pos.method_10264() + 0.03) {
                    yield true;
                }
                yield false;
            }
            case class_2350.field_11036 -> {
                if (eye.field_1351 >= (double)pos.method_10264() + 1.0 - 0.03) {
                    yield true;
                }
                yield false;
            }
            case class_2350.field_11043 -> {
                if (eye.field_1350 <= (double)pos.method_10260() + 0.03) {
                    yield true;
                }
                yield false;
            }
            case class_2350.field_11035 -> {
                if (eye.field_1350 >= (double)pos.method_10260() + 1.0 - 0.03) {
                    yield true;
                }
                yield false;
            }
            case class_2350.field_11039 -> {
                if (eye.field_1352 <= (double)pos.method_10263() + 0.03) {
                    yield true;
                }
                yield false;
            }
            case class_2350.field_11034 -> eye.field_1352 >= (double)pos.method_10263() + 1.0 - 0.03;
        };
    }

    static double steppedAngle(double current, double target, double maxStep) {
        return current + class_3532.method_15350((double)class_3532.method_15338((double)(target - current)), (double)(-maxStep), (double)maxStep);
    }

    static boolean rayIntersectsBox(class_243 eye, float yaw, float pitch, double distance, class_238 box) {
        class_243 end = eye.method_1019(class_243.method_1030((float)pitch, (float)yaw).method_1021(distance));
        return box.method_1006(eye) || box.method_992(eye, end).isPresent();
    }

    private static double[] rotationTo(class_243 target) {
        class_243 eye = class_310.method_1551().field_1724.method_33571();
        double x = target.field_1352 - eye.field_1352;
        double y = target.field_1351 - eye.field_1351;
        double z = target.field_1350 - eye.field_1350;
        double horizontal = Math.sqrt(x * x + z * z);
        return new double[]{Math.toDegrees(Math.atan2(z, x)) - 90.0, -Math.toDegrees(Math.atan2(y, horizontal))};
    }

    private static double squaredDistanceToBox(class_243 point, class_238 box) {
        double x = Math.max(box.field_1323 - point.field_1352, Math.max(0.0, point.field_1352 - box.field_1320));
        double y = Math.max(box.field_1322 - point.field_1351, Math.max(0.0, point.field_1351 - box.field_1325));
        double z = Math.max(box.field_1321 - point.field_1350, Math.max(0.0, point.field_1350 - box.field_1324));
        return x * x + y * y + z * z;
    }

    private static double totalHealth(class_1657 player) {
        return player.method_6032() + player.method_6067();
    }

    public static enum PickItemMode {
        Silent,
        Pick,
        None;

    }

    public static enum RaycastMode {
        Visible,
        Grim;

    }

    private record PlacePlan(class_2338 base, class_3965 hit, boolean support, DamageProfile damage, double adaptiveScore) {
    }

    private static final class PendingSupport {
        private final class_2338 base;
        private final int sentTick;
        private final RenderSnapshot render;

        private PendingSupport(class_2338 base, int sentTick, RenderSnapshot render) {
            this.base = base;
            this.sentTick = sentTick;
            this.render = render;
        }
    }

    private record PendingCrystal(class_2338 base, int sentTick, RenderSnapshot render, class_1511 dummyEntity) {
    }

    private record RenderSnapshot(RenderKind kind, class_238 box, class_243 label, String damageLabel) {
    }

    private record RotationIntent(float yaw, float pitch) {
    }

    private static enum CrystalAction {
        Place,
        Break;

    }

    private record BreakPlan(class_1511 crystal, class_2338 base, class_243 aim, DamageProfile damage, double adaptiveScore) {
    }

    private final class AuraRotationInput
    extends class_744 {
        private final class_744 delegate;
        private final class_746 player;
        private final RotationIntent intent;
        private boolean applied;
        private float restoreYaw;
        private float restorePitch;

        private AuraRotationInput(class_744 delegate, class_746 player, RotationIntent intent) {
            this.delegate = delegate;
            this.player = player;
            this.intent = intent;
            this.setState(delegate.field_54155, delegate.method_3128());
        }

        public void method_3129() {
            this.delegate.method_3129();
            class_10185 original = this.delegate.field_54155 == null ? class_10185.field_54098 : this.delegate.field_54155;
            class_241 originalMovement = this.delegate.method_3128();
            this.setState(original, originalMovement);
            if (((PPTCrystal)PPTCrystal.this).mc.field_1724 != this.player || ((PPTCrystal)PPTCrystal.this).mc.field_1724.field_3913 != this) {
                return;
            }
            this.restoreYaw = this.player.method_36454();
            this.restorePitch = this.player.method_36455();
            class_10185 corrected = PPTCrystal.remapPlayerInput(original, originalMovement, this.restoreYaw, this.intent.yaw);
            this.setState(corrected, PPTCrystal.movementFor(corrected));
            this.player.method_36456(this.intent.yaw);
            this.player.method_36457(this.intent.pitch);
            this.applied = true;
        }

        private void restorePlayerRotation() {
            if (!this.applied || ((PPTCrystal)PPTCrystal.this).mc.field_1724 != this.player) {
                return;
            }
            this.player.method_36456(this.restoreYaw);
            this.player.method_36457(this.restorePitch);
            this.applied = false;
        }

        private void setState(class_10185 input, class_241 movement) {
            this.field_54155 = input == null ? class_10185.field_54098 : input;
            this.field_55868 = movement == null ? class_241.field_1340 : movement;
        }
    }

    private record RenderPulse(RenderSnapshot snapshot, int startedTick) {
    }

    private static enum RenderKind {
        Place,
        Break;

    }

    private static final class AttackRecord {
        private int attempts;
        private int lastTick;
        private RenderSnapshot render;

        private AttackRecord() {
        }
    }

    private record DamageProfile(class_1657 target, float targetDamage, float selfDamage, double score) {
    }

    private static final class SupportState {
        public final class_2338 pos;
        public final LongArrayList placeTimes = new LongArrayList();
        public final LongArrayList breakTimes = new LongArrayList();
        public int consecutiveUses;

        public SupportState(class_2338 pos) {
            this.pos = pos;
        }

        public void recordPlace(long now) {
            this.placeTimes.add(now);
        }

        public void recordBreak(long now) {
            this.breakTimes.add(now);
        }

        public int recentPlaces(long now, long windowMs) {
            long threshold = now - windowMs;
            int count = 0;
            for (int i = this.placeTimes.size() - 1; i >= 0 && this.placeTimes.getLong(i) >= threshold; --i) {
                ++count;
            }
            return count;
        }

        public int recentBreaks(long now, long windowMs) {
            long threshold = now - windowMs;
            int count = 0;
            for (int i = this.breakTimes.size() - 1; i >= 0 && this.breakTimes.getLong(i) >= threshold; --i) {
                ++count;
            }
            return count;
        }

        public long lastActivity() {
            long lastPlace = this.placeTimes.isEmpty() ? 0L : this.placeTimes.getLong(this.placeTimes.size() - 1);
            long lastBreak = this.breakTimes.isEmpty() ? 0L : this.breakTimes.getLong(this.breakTimes.size() - 1);
            return Math.max(lastPlace, lastBreak);
        }
    }

    private record HeldItem(class_1268 hand, int slot) {
    }
}


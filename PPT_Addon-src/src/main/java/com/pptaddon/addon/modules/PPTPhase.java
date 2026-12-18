/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  meteordevelopment.meteorclient.settings.BoolSetting$Builder
 *  meteordevelopment.meteorclient.settings.EnumSetting$Builder
 *  meteordevelopment.meteorclient.settings.Setting
 *  meteordevelopment.meteorclient.settings.SettingGroup
 *  meteordevelopment.meteorclient.utils.misc.input.Input
 *  meteordevelopment.meteorclient.utils.player.FindItemResult
 *  meteordevelopment.meteorclient.utils.player.InvUtils
 *  net.minecraft.class_1268
 *  net.minecraft.class_1657
 *  net.minecraft.class_1792
 *  net.minecraft.class_1799
 *  net.minecraft.class_1802
 *  net.minecraft.class_1922
 *  net.minecraft.class_1935
 *  net.minecraft.class_2246
 *  net.minecraft.class_2338
 *  net.minecraft.class_243
 *  net.minecraft.class_2680
 *  net.minecraft.class_304
 *  net.minecraft.class_3532
 */
package com.pptaddon.addon.modules;

import com.pptaddon.addon.PPTAddon;
import com.pptaddon.addon.modules.GrimCombatCoordinator;
import com.pptaddon.addon.modules.PPTModule;
import meteordevelopment.meteorclient.settings.BoolSetting;
import meteordevelopment.meteorclient.settings.EnumSetting;
import meteordevelopment.meteorclient.settings.Setting;
import meteordevelopment.meteorclient.settings.SettingGroup;
import meteordevelopment.meteorclient.utils.misc.input.Input;
import meteordevelopment.meteorclient.utils.player.FindItemResult;
import meteordevelopment.meteorclient.utils.player.InvUtils;
import net.minecraft.class_1268;
import net.minecraft.class_1657;
import net.minecraft.class_1792;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_1922;
import net.minecraft.class_1935;
import net.minecraft.class_2246;
import net.minecraft.class_2338;
import net.minecraft.class_243;
import net.minecraft.class_2680;
import net.minecraft.class_304;
import net.minecraft.class_3532;

public final class PPTPhase
extends PPTModule
implements GrimCombatCoordinator.Participant {
    private final SettingGroup sgGeneral;
    private final Setting<PhaseLogic> logic;
    private final Setting<Boolean> antiVoid;
    private final Setting<Boolean> debug;
    private boolean pendingThrow;

    public PPTPhase() {
        super(PPTAddon.PPT_COMBAT, "ppt-phase", "Nem Ender Pearl de phase xuyen khoi (KingMC/Grim, silent qua GrimCombatCoordinator). Bat la nem ngay 1 lan roi tu tat.");
        this.sgGeneral = this.settings.getDefaultGroup();
        this.logic = this.sgGeneral.add((Setting)((EnumSetting.Builder)((EnumSetting.Builder)((EnumSetting.Builder)new EnumSetting.Builder().name("logic")).description("Cach tinh diem nem: KingMC (dung thang) hoac Grim (chia 8 huong theo goc).")).defaultValue((Object)PhaseLogic.KingMC)).build());
        this.antiVoid = this.sgGeneral.add((Setting)((BoolSetting.Builder)((BoolSetting.Builder)((BoolSetting.Builder)new BoolSetting.Builder().name("anti-void")).description("Huy nem neu diem den va huong di chuyen deu khong co san duoi (tranh roi xuong khoang khong).")).defaultValue((Object)true)).build());
        this.debug = this.sgGeneral.add((Setting)((BoolSetting.Builder)((BoolSetting.Builder)((BoolSetting.Builder)new BoolSetting.Builder().name("debug")).description("In ra chat vi tri/goc/diem den moi lan thu nem, de doi chieu khi nem khong thanh cong.")).defaultValue((Object)false)).build());
    }

    @Override
    public void onActivate() {
        this.pendingThrow = true;
        GrimCombatCoordinator.activate(this);
        super.onActivate();
    }

    @Override
    public void onDeactivate() {
        this.pendingThrow = false;
        GrimCombatCoordinator.deactivate(this);
        super.onDeactivate();
    }

    @Override
    public GrimCombatCoordinator.Intent prepareCombatIntent() {
        if (!this.pendingThrow || this.mc.field_1724 == null || this.mc.field_1687 == null || this.mc.field_1761 == null) {
            return null;
        }
        final ThrowPlan plan = this.computeThrowPlan();
        if (plan == null) {
            this.pendingThrow = false;
            this.toggle();
            return null;
        }
        return new GrimCombatCoordinator.Intent(){

            @Override
            public GrimCombatCoordinator.Participant owner() {
                return PPTPhase.this;
            }

            @Override
            public void execute() {
                PPTPhase.this.runThrow(plan);
            }
        };
    }

    @Override
    public void suspendForItemUse() {
    }

    @Override
    public int combatPriority() {
        return -200;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private void runThrow(ThrowPlan plan) {
        if (!this.pendingThrow || this.mc.field_1724 == null || this.mc.field_1761 == null) {
            return;
        }
        FindItemResult pearl = InvUtils.find((class_1792[])new class_1792[]{class_1802.field_8634});
        if (!pearl.found()) {
            this.info("Khong tim thay Ender Pearl trong kho.", new Object[0]);
            this.pendingThrow = false;
            this.toggle();
            return;
        }
        if (!GrimCombatCoordinator.selectSilent(this, pearl.slot())) {
            return;
        }
        if (!GrimCombatCoordinator.claimAction(this)) {
            return;
        }
        float restoreYaw = this.mc.field_1724.method_36454();
        float restorePitch = this.mc.field_1724.method_36455();
        this.mc.field_1724.method_36456(plan.yaw);
        this.mc.field_1724.method_36457(plan.pitch);
        try {
            this.mc.field_1761.method_2919((class_1657)this.mc.field_1724, class_1268.field_5808);
        }
        finally {
            this.mc.field_1724.method_36456(restoreYaw);
            this.mc.field_1724.method_36457(restorePitch);
        }
        this.mc.field_1724.method_6104(class_1268.field_5808);
        this.pendingThrow = false;
        this.toggle();
    }

    private ThrowPlan computeThrowPlan() {
        class_243 target;
        boolean grim;
        boolean groundOk;
        if (this.mc.field_1724.method_5715()) {
            return null;
        }
        if (this.mc.field_1724.method_7357().method_7904(new class_1799((class_1935)class_1802.field_8634))) {
            return null;
        }
        if (!InvUtils.find((class_1792[])new class_1792[]{class_1802.field_8634}).found()) {
            return null;
        }
        class_2338 feet = this.mc.field_1724.method_24515();
        class_2680 feetState = this.mc.field_1687.method_8320(feet);
        boolean bl = groundOk = feetState.method_26215() || feetState.method_45474() || feetState.method_27852(class_2246.field_10343) || feetState.method_27852(class_2246.field_9983);
        if (!groundOk) {
            return null;
        }
        float rawYaw = class_3532.method_15393((float)this.getPhaseYaw());
        boolean onBedrock = this.isOnBedrock();
        boolean bl2 = grim = this.logic.get() == PhaseLogic.Grim;
        if (grim) {
            target = this.calculateGrimSectorTarget();
        } else if (!onBedrock) {
            target = this.calculateKingMCStandingTarget(rawYaw);
        } else {
            float mod90 = (rawYaw % 90.0f + 90.0f) % 90.0f;
            boolean nearCardinal = Math.min(mod90, 90.0f - mod90) < 22.5f;
            class_243 class_2432 = target = nearCardinal ? this.boundaryTarget(rawYaw) : this.calculateTargetPos();
        }
        if (((Boolean)this.antiVoid.get()).booleanValue() && this.isVoidHazard(target, rawYaw)) {
            this.info("Da huy nem de tranh roi xuong khoang khong.", new Object[0]);
            return null;
        }
        float yaw = this.calcYaw(target);
        float pitch = this.solvePitch(target);
        if (((Boolean)this.debug.get()).booleanValue()) {
            this.info(String.format("pos=(%.3f, %.3f, %.3f) yaw=%.2f pitch=%.2f target=(%.3f, %.3f, %.3f)", this.mc.field_1724.method_23317(), this.mc.field_1724.method_23318(), this.mc.field_1724.method_23321(), Float.valueOf(yaw), Float.valueOf(pitch), target.field_1352, target.field_1351, target.field_1350), new Object[0]);
        }
        return new ThrowPlan(yaw, pitch);
    }

    private float getPhaseYaw() {
        float realYaw = this.mc.field_1724.method_36454();
        int inputX = (Input.isPressed((class_304)this.mc.field_1690.field_1849) ? 1 : 0) - (Input.isPressed((class_304)this.mc.field_1690.field_1913) ? 1 : 0);
        int inputZ = (Input.isPressed((class_304)this.mc.field_1690.field_1894) ? 1 : 0) - (Input.isPressed((class_304)this.mc.field_1690.field_1881) ? 1 : 0);
        if (inputX != 0 || inputZ != 0) {
            float moveAngle = (float)Math.toDegrees(Math.atan2(inputX, inputZ));
            return class_3532.method_15393((float)(realYaw + moveAngle));
        }
        return realYaw;
    }

    private boolean isOnBedrock() {
        double minY = this.mc.field_1724.method_5829().field_1322;
        class_2338 below = class_2338.method_49637((double)this.mc.field_1724.method_23317(), (double)(minY - 0.1), (double)this.mc.field_1724.method_23321());
        if (this.mc.field_1687.method_8320(below).method_27852(class_2246.field_9987)) {
            return true;
        }
        if (this.mc.field_1687.method_8320(this.mc.field_1724.method_24515().method_10074()).method_27852(class_2246.field_9987)) {
            return true;
        }
        return this.mc.field_1687.method_8320(this.mc.field_1724.method_24515()).method_27852(class_2246.field_9987);
    }

    private class_243 calculateKingMCStandingTarget(float rawYaw) {
        double px = this.mc.field_1724.method_23317();
        double py = this.mc.field_1724.method_23318();
        double pz = this.mc.field_1724.method_23321();
        double yawRad = Math.toRadians(rawYaw);
        class_243 lookDir = new class_243(-Math.sin(yawRad), 0.0, Math.cos(yawRad)).method_1029();
        float mod90 = (rawYaw % 90.0f + 90.0f) % 90.0f;
        boolean nearCardinal = Math.min(mod90, 90.0f - mod90) < 22.5f;
        double safeOffset = 0.165;
        if (nearCardinal) {
            boolean zAxis;
            boolean bl = zAxis = Math.abs(lookDir.field_1350) > Math.abs(lookDir.field_1352);
            if (zAxis) {
                double boundaryZ = lookDir.field_1350 > 0.0 ? Math.floor(pz) + 1.0 : Math.floor(pz);
                double targetZ = lookDir.field_1350 > 0.0 ? boundaryZ - safeOffset : boundaryZ + safeOffset;
                return new class_243(px, py, targetZ);
            }
            double boundaryX = lookDir.field_1352 > 0.0 ? Math.floor(px) + 1.0 : Math.floor(px);
            double targetX = lookDir.field_1352 > 0.0 ? boundaryX - safeOffset : boundaryX + safeOffset;
            return new class_243(targetX, py, pz);
        }
        double boundaryX = lookDir.field_1352 > 0.0 ? Math.floor(px) + 1.0 : Math.floor(px);
        double boundaryZ = lookDir.field_1350 > 0.0 ? Math.floor(pz) + 1.0 : Math.floor(pz);
        double targetX = lookDir.field_1352 > 0.0 ? boundaryX - safeOffset : boundaryX + safeOffset;
        double targetZ = lookDir.field_1350 > 0.0 ? boundaryZ - safeOffset : boundaryZ + safeOffset;
        return new class_243(targetX, py, targetZ);
    }

    private class_243 calculateTargetPos() {
        double playerX = this.mc.field_1724.method_23317();
        double playerZ = this.mc.field_1724.method_23321();
        double y = this.mc.field_1724.method_23318() - 0.5;
        double nearestIntX = Math.round(playerX);
        double nearestIntZ = Math.round(playerZ);
        double dxCorner = nearestIntX - playerX;
        double dzCorner = nearestIntZ - playerZ;
        if (Math.abs(dxCorner) <= 0.5 && Math.abs(dzCorner) <= 0.5) {
            return new class_243(playerX + class_3532.method_15350((double)dxCorner, (double)-0.5, (double)0.5), y, playerZ + class_3532.method_15350((double)dzCorner, (double)-0.5, (double)0.5));
        }
        double x = playerX + class_3532.method_15350((double)(this.toClosest(playerX, Math.floor(playerX) + 0.241660973353061, Math.floor(playerX) + 0.7853981633974483) - playerX), (double)-0.2, (double)0.2);
        double z = playerZ + class_3532.method_15350((double)(this.toClosest(playerZ, Math.floor(playerZ) + 0.241660973353061, Math.floor(playerZ) + 0.7853981633974483) - playerZ), (double)-0.2, (double)0.2);
        return new class_243(x, y, z);
    }

    private double toClosest(double num, double min, double max) {
        return num - min > max - num ? max : min;
    }

    private class_243 calculateGrimSectorTarget() {
        double centerX;
        double px = this.mc.field_1724.method_23317();
        double pz = this.mc.field_1724.method_23321();
        double y = this.mc.field_1724.method_23318() - 0.5;
        double floorX = Math.floor(px);
        double floorZ = Math.floor(pz);
        double centerZ = floorZ + 0.5;
        double angle = Math.toDegrees(Math.atan2(pz - centerZ, px - (centerX = floorX + 0.5)));
        if (angle < 0.0) {
            angle += 360.0;
        }
        int sector = (int)Math.floor((angle + 22.5) / 45.0) & 7;
        double x1 = floorX + 1.0;
        double z1 = floorZ + 1.0;
        return switch (sector) {
            case 0 -> new class_243(x1, y, centerZ);
            case 1 -> new class_243(x1, y, z1);
            case 2 -> new class_243(centerX, y, z1);
            case 3 -> new class_243(floorX, y, z1);
            case 4 -> new class_243(floorX, y, centerZ);
            case 5 -> new class_243(floorX, y, floorZ);
            case 6 -> new class_243(centerX, y, floorZ);
            default -> new class_243(x1, y, floorZ);
        };
    }

    private class_243 boundaryTarget(float yawDeg) {
        boolean zAxis;
        double px = this.mc.field_1724.method_23317();
        double pz = this.mc.field_1724.method_23321();
        double y = this.mc.field_1724.method_23318() - 0.5;
        double rad = Math.toRadians(yawDeg);
        class_243 lookDir = new class_243(-Math.sin(rad), 0.0, Math.cos(rad)).method_1029();
        boolean bl = zAxis = Math.abs(lookDir.field_1350) > Math.abs(lookDir.field_1352);
        if (zAxis) {
            double boundaryZ = lookDir.field_1350 > 0.0 ? Math.floor(pz) + 1.0 : Math.floor(pz);
            return new class_243(px, y, boundaryZ);
        }
        double boundaryX = lookDir.field_1352 > 0.0 ? Math.floor(px) + 1.0 : Math.floor(px);
        return new class_243(boundaryX, y, pz);
    }

    private class_243 getEffectiveEyePos() {
        double eyeY = this.mc.field_1724.method_23320() - 0.1;
        return new class_243(this.mc.field_1724.method_23317(), eyeY, this.mc.field_1724.method_23321());
    }

    private float calcYaw(class_243 target) {
        class_243 eye = this.getEffectiveEyePos();
        class_243 diff = target.method_1020(eye);
        return (float)Math.toDegrees(Math.atan2(-diff.field_1352, diff.field_1350));
    }

    private float solvePitch(class_243 target) {
        class_243 eye = this.getEffectiveEyePos();
        double d = Math.hypot(target.field_1352 - eye.field_1352, target.field_1350 - eye.field_1350);
        double dy = target.field_1351 - eye.field_1351;
        if (d < 1.0E-4) {
            return dy < 0.0 ? 85.0f : -85.0f;
        }
        double lo = -85.0;
        double hi = 89.9;
        for (int i = 0; i < 30; ++i) {
            double mid = (lo + hi) * 0.5;
            double simY = PPTPhase.simulatePearlYAtDist(mid, d);
            if (simY < dy) {
                hi = mid;
                continue;
            }
            lo = mid;
        }
        return (float)((lo + hi) * 0.5);
    }

    private static double simulatePearlYAtDist(double pitchDeg, double targetDist) {
        double p = Math.toRadians(pitchDeg);
        double vh = 1.5 * Math.cos(p);
        double vy = -1.5 * Math.sin(p);
        double x = 0.0;
        double y = 0.0;
        for (int i = 0; i < 100; ++i) {
            double prevX = x;
            double prevY = y;
            x += vh;
            y += vy;
            if (x >= targetDist) {
                double f = (targetDist - prevX) / (x - prevX);
                return prevY + (y - prevY) * f;
            }
            vh *= 0.99;
            vy = vy * 0.99 - 0.03;
        }
        return y;
    }

    private boolean isFloorVoid(double x, double y, double z) {
        int minY = this.mc.field_1687.method_31607();
        int startY = (int)Math.floor(y);
        if (startY < minY) {
            return true;
        }
        for (int checkY = startY; checkY >= minY; --checkY) {
            class_2338 pos = class_2338.method_49637((double)x, (double)checkY, (double)z);
            class_2680 state = this.mc.field_1687.method_8320(pos);
            if (state.method_26215() || state.method_26220((class_1922)this.mc.field_1687, pos).method_1110()) continue;
            return false;
        }
        return true;
    }

    private boolean isVoidHazard(class_243 target, float rawYaw) {
        double px = this.mc.field_1724.method_23317();
        double py = this.mc.field_1724.method_23318();
        double pz = this.mc.field_1724.method_23321();
        if (py < (double)this.mc.field_1687.method_31607()) {
            return true;
        }
        double rad = Math.toRadians(rawYaw);
        class_243 lookDir = new class_243(-Math.sin(rad), 0.0, Math.cos(rad)).method_1029();
        class_2338 targetPos = class_2338.method_49637((double)target.field_1352, (double)target.field_1351, (double)target.field_1350);
        class_2338 destPos = class_2338.method_49637((double)(px + lookDir.field_1352 * 0.5), (double)py, (double)(pz + lookDir.field_1350 * 0.5));
        boolean targetHasFloor = !this.isFloorVoid((double)targetPos.method_10263() + 0.5, target.field_1351, (double)targetPos.method_10260() + 0.5);
        boolean destHasFloor = !this.isFloorVoid((double)destPos.method_10263() + 0.5, py, (double)destPos.method_10260() + 0.5);
        return !targetHasFloor && !destHasFloor;
    }

    private static enum PhaseLogic {
        KingMC,
        Grim;

    }

    private record ThrowPlan(float yaw, float pitch) {
    }
}


/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  meteordevelopment.meteorclient.events.entity.player.PlayerTickMovementEvent
 *  meteordevelopment.meteorclient.events.entity.player.SendMovementPacketsEvent$Post
 *  meteordevelopment.meteorclient.events.packets.PacketEvent$Sent
 *  meteordevelopment.meteorclient.events.world.TickEvent$Pre
 *  meteordevelopment.meteorclient.settings.BoolSetting$Builder
 *  meteordevelopment.meteorclient.settings.DoubleSetting$Builder
 *  meteordevelopment.meteorclient.settings.EnumSetting$Builder
 *  meteordevelopment.meteorclient.settings.IntSetting$Builder
 *  meteordevelopment.meteorclient.settings.Setting
 *  meteordevelopment.meteorclient.settings.SettingGroup
 *  meteordevelopment.meteorclient.systems.friends.Friends
 *  meteordevelopment.meteorclient.utils.player.FindItemResult
 *  meteordevelopment.meteorclient.utils.player.InvUtils
 *  meteordevelopment.meteorclient.utils.player.Rotations
 *  net.minecraft.class_10185
 *  net.minecraft.class_1268
 *  net.minecraft.class_1297
 *  net.minecraft.class_1657
 *  net.minecraft.class_1792
 *  net.minecraft.class_1802
 *  net.minecraft.class_2338
 *  net.minecraft.class_2350
 *  net.minecraft.class_2350$class_2351
 *  net.minecraft.class_238
 *  net.minecraft.class_239$class_240
 *  net.minecraft.class_241
 *  net.minecraft.class_243
 *  net.minecraft.class_2596
 *  net.minecraft.class_2680
 *  net.minecraft.class_2828
 *  net.minecraft.class_2885
 *  net.minecraft.class_310
 *  net.minecraft.class_3532
 *  net.minecraft.class_3959
 *  net.minecraft.class_3959$class_242
 *  net.minecraft.class_3959$class_3960
 *  net.minecraft.class_3965
 *  net.minecraft.class_636
 *  net.minecraft.class_638
 *  net.minecraft.class_7204
 *  net.minecraft.class_744
 *  net.minecraft.class_746
 */
package com.pptaddon.addon.modules;

import com.pptaddon.addon.PPTAddon;
import com.pptaddon.addon.modules.GrimCombatCoordinator;
import com.pptaddon.addon.modules.GrimLookGate;
import com.pptaddon.addon.modules.PPTHandler;
import com.pptaddon.addon.modules.PPTModule;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import meteordevelopment.meteorclient.events.entity.player.PlayerTickMovementEvent;
import meteordevelopment.meteorclient.events.entity.player.SendMovementPacketsEvent;
import meteordevelopment.meteorclient.events.packets.PacketEvent;
import meteordevelopment.meteorclient.events.world.TickEvent;
import meteordevelopment.meteorclient.settings.BoolSetting;
import meteordevelopment.meteorclient.settings.DoubleSetting;
import meteordevelopment.meteorclient.settings.EnumSetting;
import meteordevelopment.meteorclient.settings.IntSetting;
import meteordevelopment.meteorclient.settings.Setting;
import meteordevelopment.meteorclient.settings.SettingGroup;
import meteordevelopment.meteorclient.systems.friends.Friends;
import meteordevelopment.meteorclient.utils.player.FindItemResult;
import meteordevelopment.meteorclient.utils.player.InvUtils;
import meteordevelopment.meteorclient.utils.player.Rotations;
import net.minecraft.class_10185;
import net.minecraft.class_1268;
import net.minecraft.class_1297;
import net.minecraft.class_1657;
import net.minecraft.class_1792;
import net.minecraft.class_1802;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_238;
import net.minecraft.class_239;
import net.minecraft.class_241;
import net.minecraft.class_243;
import net.minecraft.class_2596;
import net.minecraft.class_2680;
import net.minecraft.class_2828;
import net.minecraft.class_2885;
import net.minecraft.class_310;
import net.minecraft.class_3532;
import net.minecraft.class_3959;
import net.minecraft.class_3965;
import net.minecraft.class_636;
import net.minecraft.class_638;
import net.minecraft.class_7204;
import net.minecraft.class_744;
import net.minecraft.class_746;

public final class PPTAntiPhase
extends PPTModule
implements GrimCombatCoordinator.Participant {
    private static final double PLACE_RANGE = 4.5;
    private static final double YAW_STEP = 180.0;
    private static final double PITCH_STEP = 90.0;
    private static final double[] MULTI_POINT_FIRST = new double[]{0.0, -0.3, 0.3, 0.0, 0.0, -0.3, -0.3, 0.3, 0.3};
    private static final double[] MULTI_POINT_SECOND = new double[]{0.0, 0.0, 0.0, -0.3, 0.3, -0.3, 0.3, -0.3, 0.3};
    private static final MethodHandle SEQUENCED_PACKET_SENDER = PPTAntiPhase.findSequencedPacketSender();
    private static final class_2350[] HORIZONTAL_FACES = new class_2350[]{class_2350.field_11043, class_2350.field_11035, class_2350.field_11034, class_2350.field_11039};
    private final SettingGroup sgGeneral;
    private final Setting<BlockChoice> block;
    private final Setting<Integer> blockSlot;
    private final Setting<Double> range;
    private final Setting<Double> wallRange;
    private final Setting<Boolean> onlyHole;
    private final Setting<Boolean> pauseOnEat;
    private final GrimLookGate lookGate;
    private class_1657 target;
    private int blockRefillCooldown;
    private RotationIntent queuedRotation;
    private AuraRotationInput rotationInput;
    private float sentYaw;
    private float sentPitch;
    private boolean sentLookKnown;

    public PPTAntiPhase() {
        super(PPTAddon.PPT_COMBAT, "ppt-anti-phase", "Dat khoi leo duoc (Scaffolding/Ladder/Vine) vao chan dich gan nhat de chan phase-qua-block (raycast + silent-rotation + GrimCombatCoordinator giong PPTSelfTrap).");
        this.sgGeneral = this.settings.getDefaultGroup();
        this.block = this.sgGeneral.add((Setting)((EnumSetting.Builder)((EnumSetting.Builder)((EnumSetting.Builder)new EnumSetting.Builder().name("block")).description("Loai khoi leo duoc se dat vao chan dich.")).defaultValue((Object)BlockChoice.Scaffolding)).build());
        this.blockSlot = this.sgGeneral.add((Setting)((IntSetting.Builder)((IntSetting.Builder)((IntSetting.Builder)new IntSetting.Builder().name("block-slot")).description("Slot hotbar (1-9) duoc tu dong giu day loai khoi da chon de dat silent (khong doi slot hien tren man hinh).")).defaultValue((Object)8)).range(1, 9).sliderRange(1, 9).build());
        this.range = this.sgGeneral.add((Setting)((DoubleSetting.Builder)((DoubleSetting.Builder)new DoubleSetting.Builder().name("range")).description("Khoang cach toi da de chon dich.")).defaultValue(5.0).range(1.0, 6.0).sliderRange(1.0, 6.0).build());
        this.wallRange = this.sgGeneral.add((Setting)((DoubleSetting.Builder)((DoubleSetting.Builder)new DoubleSetting.Builder().name("wall-range")).description("Khoang cach toi da de van chon dich DU KHONG thay (xuyen tuong) \u2014 qua khoang nay thi bat buoc phai thay dich.")).defaultValue(3.0).range(0.0, 6.0).sliderRange(0.0, 6.0).build());
        this.onlyHole = this.sgGeneral.add((Setting)((BoolSetting.Builder)((BoolSetting.Builder)((BoolSetting.Builder)new BoolSetting.Builder().name("only-hole")).description("Chi dat khi dich da bi vay quanh ca 4 huong ngang o ngang chan (rut gon so voi ban goc \u2014 xem doc o dau file).")).defaultValue((Object)false)).build());
        this.pauseOnEat = this.sgGeneral.add((Setting)((BoolSetting.Builder)((BoolSetting.Builder)((BoolSetting.Builder)new BoolSetting.Builder().name("pause-on-eat")).description("Tam dung dat block khi ban than dang an/dang dung item (vd gapple).")).defaultValue((Object)false)).build());
        this.lookGate = new GrimLookGate();
    }

    @Override
    public void onActivate() {
        this.target = null;
        this.blockRefillCooldown = 0;
        this.sentYaw = 0.0f;
        this.sentPitch = 0.0f;
        this.sentLookKnown = false;
        this.queuedRotation = null;
        this.lookGate.invalidate();
        GrimCombatCoordinator.activate(this);
        super.onActivate();
    }

    @Override
    public void onDeactivate() {
        this.restoreRotationInput();
        this.queuedRotation = null;
        GrimCombatCoordinator.deactivate(this);
        this.target = null;
        super.onDeactivate();
    }

    @PPTHandler
    private void onTick(TickEvent.Pre event) {
        if (this.mc.field_1724 == null || this.mc.field_1687 == null) {
            this.target = null;
            return;
        }
        this.maintainBlockSlot();
        if (((Boolean)this.pauseOnEat.get()).booleanValue() && this.mc.field_1724.method_6115()) {
            this.target = null;
            return;
        }
        this.target = this.findTarget();
    }

    @PPTHandler(priority=100)
    private void onPlayerTickMovement(PlayerTickMovementEvent event) {
        this.applyQueuedRotationInput();
    }

    @PPTHandler(priority=-200)
    private void onSendMovementPacketsPost(SendMovementPacketsEvent.Post event) {
        this.restoreRotationInput();
        this.lookGate.onMovementPacketsPost();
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
    }

    @Override
    public GrimCombatCoordinator.Intent prepareCombatIntent() {
        this.restoreRotationInput();
        this.queuedRotation = null;
        if (this.mc.field_1724 == null || this.mc.field_1687 == null || this.mc.field_1761 == null) {
            return null;
        }
        if (((Boolean)this.pauseOnEat.get()).booleanValue() && this.mc.field_1724.method_6115()) {
            return null;
        }
        class_1657 currentTarget = this.target;
        if (!this.isValidTarget(currentTarget)) {
            return null;
        }
        if (((Boolean)this.onlyHole.get()).booleanValue() && !this.isBoxedIn(currentTarget)) {
            return null;
        }
        if (!this.blockReady()) {
            return null;
        }
        class_2338 cell = this.nextCell(currentTarget);
        if (cell == null) {
            return null;
        }
        class_3965 hit = this.findPlacementHit(cell);
        if (hit == null) {
            return null;
        }
        return this.placeIntent(currentTarget, cell, hit);
    }

    @Override
    public void suspendForItemUse() {
        this.restoreRotationInput();
        this.queuedRotation = null;
        this.lookGate.invalidate();
    }

    @Override
    public int combatPriority() {
        return -100;
    }

    private GrimCombatCoordinator.Intent placeIntent(final class_1657 expectedTarget, final class_2338 cell, final class_3965 hit) {
        return new GrimCombatCoordinator.Intent(){

            @Override
            public GrimCombatCoordinator.Participant owner() {
                return PPTAntiPhase.this;
            }

            @Override
            public void execute() {
                PPTAntiPhase.this.runPlace(expectedTarget, cell, hit);
            }
        };
    }

    private void runPlace(class_1657 expectedTarget, class_2338 cell, class_3965 hit) {
        if (this.mc.field_1724 == null || this.mc.field_1687 == null || !this.needsBlock(cell) || !this.blockReady()) {
            return;
        }
        if (this.target != expectedTarget || !this.isValidTarget(expectedTarget)) {
            return;
        }
        double[] rotation = PPTAntiPhase.rotationTo(hit.method_17784());
        if (!this.holdAndGateBlock(hit, rotation[0], rotation[1])) {
            return;
        }
        if (!GrimCombatCoordinator.selectSilent(this, (Integer)this.blockSlot.get() - 1)) {
            return;
        }
        if (!GrimCombatCoordinator.claimAction(this)) {
            return;
        }
        if (!this.interactBlock(class_1268.field_5808, hit)) {
            return;
        }
        this.mc.field_1724.method_6104(class_1268.field_5808);
    }

    private class_1657 findTarget() {
        double rangeSquared = (Double)this.range.get() * (Double)this.range.get();
        double wallRangeSquared = (Double)this.wallRange.get() * (Double)this.wallRange.get();
        class_1657 best = null;
        double bestDistSq = Double.MAX_VALUE;
        for (class_1657 player : this.mc.field_1687.method_18456()) {
            double distSq;
            if (player == this.mc.field_1724 || !player.method_5805() || player.method_68878() || player.method_7325() || !Friends.get().shouldAttack(player) || (distSq = this.mc.field_1724.method_5858((class_1297)player)) > rangeSquared || distSq > wallRangeSquared && !this.hasLineOfSight(player) || !(distSq < bestDistSq)) continue;
            bestDistSq = distSq;
            best = player;
        }
        return best;
    }

    private boolean isValidTarget(class_1657 player) {
        if (player == null || player == this.mc.field_1724 || !player.method_5805() || player.method_68878() || player.method_7325() || !Friends.get().shouldAttack(player)) {
            return false;
        }
        double distSq = this.mc.field_1724.method_5858((class_1297)player);
        if (distSq > (Double)this.range.get() * (Double)this.range.get()) {
            return false;
        }
        double wallRangeSquared = (Double)this.wallRange.get() * (Double)this.wallRange.get();
        return distSq <= wallRangeSquared || this.hasLineOfSight(player);
    }

    private boolean hasLineOfSight(class_1657 player) {
        class_243 end;
        class_243 eye = this.mc.field_1724.method_33571();
        class_3965 hit = this.mc.field_1687.method_17742(new class_3959(eye, end = player.method_33571(), class_3959.class_3960.field_17558, class_3959.class_242.field_1348, (class_1297)this.mc.field_1724));
        return hit.method_17783() == class_239.class_240.field_1333;
    }

    private boolean isBoxedIn(class_1657 player) {
        class_2338 feet = player.method_24515();
        for (class_2350 dir : HORIZONTAL_FACES) {
            class_2680 state = this.mc.field_1687.method_8320(feet.method_10093(dir));
            if (!state.method_26215() && !state.method_45474()) continue;
            return false;
        }
        return true;
    }

    private List<class_2338> footCells(class_1657 player) {
        ArrayList<class_2338> cells = new ArrayList<class_2338>();
        class_238 box = player.method_5829();
        int y = player.method_24515().method_10264();
        int minX = (int)Math.floor(box.field_1323);
        int maxX = (int)Math.ceil(box.field_1320);
        int minZ = (int)Math.floor(box.field_1321);
        int maxZ = (int)Math.ceil(box.field_1324);
        for (int x = minX; x < maxX; ++x) {
            for (int z = minZ; z < maxZ; ++z) {
                cells.add(new class_2338(x, y, z));
            }
        }
        return cells;
    }

    private class_2338 nextCell(class_1657 player) {
        for (class_2338 pos : this.footCells(player)) {
            if (!this.needsBlock(pos)) continue;
            return pos;
        }
        return null;
    }

    private boolean needsBlock(class_2338 pos) {
        class_2680 state = this.mc.field_1687.method_8320(pos);
        return state.method_26215() || state.method_45474();
    }

    private class_1792 resolveBlockItem() {
        return switch (((BlockChoice)((Object)this.block.get())).ordinal()) {
            default -> throw new MatchException(null, null);
            case 1 -> class_1802.field_8121;
            case 2 -> class_1802.field_17523;
            case 0 -> class_1802.field_16482;
        };
    }

    private boolean blockReady() {
        return this.mc.field_1724.method_31548().method_5438((Integer)this.blockSlot.get() - 1).method_31574(this.resolveBlockItem());
    }

    private void maintainBlockSlot() {
        int slot = (Integer)this.blockSlot.get() - 1;
        class_1792 item = this.resolveBlockItem();
        if (this.mc.field_1724.method_31548().method_5438(slot).method_31574(item)) {
            return;
        }
        if (this.blockRefillCooldown > 0) {
            --this.blockRefillCooldown;
            return;
        }
        FindItemResult found = InvUtils.find((class_1792[])new class_1792[]{item});
        if (!found.found() || found.slot() == slot) {
            return;
        }
        InvUtils.move().from(found.slot()).toHotbar(slot);
        this.blockRefillCooldown = 5;
    }

    private class_3965 findPlacementHit(class_2338 target) {
        for (class_2350 face : class_2350.values()) {
            class_3965 hit;
            class_2338 clicked = target.method_10093(face.method_10153());
            class_2680 clickedState = this.mc.field_1687.method_8320(clicked);
            if (clickedState.method_26215() || clickedState.method_45474() || !this.mc.field_1724.method_56093(clicked, 0.0) || PPTAntiPhase.squaredDistanceToBox(this.mc.field_1724.method_33571(), clicked) > 20.25 || (hit = this.visibleHit(clicked, face)) == null) continue;
            return hit;
        }
        return null;
    }

    private class_3965 visibleHit(class_2338 clicked, class_2350 face) {
        class_243 eye = this.mc.field_1724.method_33571();
        for (int attempt = 0; attempt < MULTI_POINT_FIRST.length; ++attempt) {
            class_243 point = PPTAntiPhase.facePoint(clicked, face, MULTI_POINT_FIRST[attempt], MULTI_POINT_SECOND[attempt]);
            class_243 inside = point.method_1023((double)face.method_10148() * 0.001, (double)face.method_10164() * 0.001, (double)face.method_10165() * 0.001);
            class_3965 result = this.mc.field_1687.method_17742(new class_3959(eye, inside, class_3959.class_3960.field_17558, class_3959.class_242.field_1348, (class_1297)this.mc.field_1724));
            if (result.method_17783() != class_239.class_240.field_1332 || !result.method_17777().equals((Object)clicked) || result.method_17780() != face) continue;
            return result;
        }
        return null;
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
        if (!this.lookGate.readyFor(hit)) {
            return false;
        }
        boolean valid = this.sentLookHitsBlock(hit);
        if (!valid) {
            this.lookGate.invalidate();
        }
        return valid;
    }

    private boolean queueSteppedRotation(double targetYaw, double targetPitch) {
        double currentYaw;
        double d = this.sentLookKnown ? (double)this.sentYaw : (currentYaw = GrimCombatCoordinator.serverLookKnown() ? (double)GrimCombatCoordinator.serverYaw() : (double)Rotations.serverYaw);
        double currentPitch = this.sentLookKnown ? (double)this.sentPitch : (GrimCombatCoordinator.serverLookKnown() ? (double)GrimCombatCoordinator.serverPitch() : (double)Rotations.serverPitch);
        double yawDelta = class_3532.method_15338((double)(targetYaw - currentYaw));
        double pitchDelta = targetPitch - currentPitch;
        double nextYaw = PPTAntiPhase.steppedAngle(currentYaw, targetYaw, 180.0);
        double nextPitch = class_3532.method_15350((double)(currentPitch + class_3532.method_15350((double)pitchDelta, (double)-90.0, (double)90.0)), (double)-90.0, (double)90.0);
        boolean finalRotation = Math.abs(yawDelta) <= 180.0001 && Math.abs(pitchDelta) <= 90.0001;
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

    private boolean sentLookHitsBlock(class_3965 hitTarget) {
        if (!this.sentLookKnown || hitTarget == null || this.mc.field_1724 == null) {
            return false;
        }
        class_243 eye = this.mc.field_1724.method_33571();
        if (!PPTAntiPhase.rayIntersectsBox(eye, this.sentYaw, this.sentPitch, 4.5, new class_238(hitTarget.method_17777()))) {
            return false;
        }
        class_243 end = eye.method_1019(class_243.method_1030((float)this.sentPitch, (float)this.sentYaw).method_1021(4.5));
        class_3965 visible = this.mc.field_1687.method_17742(new class_3959(eye, end, class_3959.class_3960.field_17558, class_3959.class_242.field_1348, (class_1297)this.mc.field_1724));
        return visible.method_17783() == class_239.class_240.field_1332 && visible.method_17777().equals((Object)hitTarget.method_17777()) && visible.method_17780() == hitTarget.method_17780();
    }

    private boolean interactBlock(class_1268 hand, class_3965 hit) {
        if (SEQUENCED_PACKET_SENDER == null) {
            return false;
        }
        class_7204 creator = sequence -> new class_2885(hand, hit, sequence);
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

    private static double[] rotationTo(class_243 point) {
        class_243 eye = class_310.method_1551().field_1724.method_33571();
        double x = point.field_1352 - eye.field_1352;
        double y = point.field_1351 - eye.field_1351;
        double z = point.field_1350 - eye.field_1350;
        double horizontal = Math.sqrt(x * x + z * z);
        return new double[]{Math.toDegrees(Math.atan2(z, x)) - 90.0, -Math.toDegrees(Math.atan2(y, horizontal))};
    }

    private static double steppedAngle(double current, double targetAngle, double maxStep) {
        return current + class_3532.method_15350((double)class_3532.method_15338((double)(targetAngle - current)), (double)(-maxStep), (double)maxStep);
    }

    private static boolean rayIntersectsBox(class_243 eye, float yaw, float pitch, double distance, class_238 box) {
        class_243 end = eye.method_1019(class_243.method_1030((float)pitch, (float)yaw).method_1021(distance));
        return box.method_1006(eye) || box.method_992(eye, end).isPresent();
    }

    private static class_10185 remapPlayerInput(class_10185 original, class_241 movement, float cameraYaw, float silentYaw) {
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

    private static double squaredDistanceToBox(class_243 point, class_2338 pos) {
        class_238 box = new class_238(pos);
        double x = Math.max(box.field_1323 - point.field_1352, Math.max(0.0, point.field_1352 - box.field_1320));
        double y = Math.max(box.field_1322 - point.field_1351, Math.max(0.0, point.field_1351 - box.field_1325));
        double z = Math.max(box.field_1321 - point.field_1350, Math.max(0.0, point.field_1350 - box.field_1324));
        return x * x + y * y + z * z;
    }

    private static class_243 faceCenter(class_2338 pos, class_2350 side) {
        return new class_243((double)pos.method_10263() + 0.5 + (double)side.method_10148() * 0.5, (double)pos.method_10264() + 0.5 + (double)side.method_10164() * 0.5, (double)pos.method_10260() + 0.5 + (double)side.method_10165() * 0.5);
    }

    private static class_243 facePoint(class_2338 pos, class_2350 side, double first, double second) {
        class_243 center = PPTAntiPhase.faceCenter(pos, side);
        return switch (side.method_10166()) {
            default -> throw new MatchException(null, null);
            case class_2350.class_2351.field_11052 -> center.method_1031(first, 0.0, second);
            case class_2350.class_2351.field_11051 -> center.method_1031(first, second, 0.0);
            case class_2350.class_2351.field_11048 -> center.method_1031(0.0, second, first);
        };
    }

    public String getInfoString() {
        class_1657 current = this.target;
        return current == null ? null : current.method_5477().getString();
    }

    private static enum BlockChoice {
        Scaffolding,
        Ladder,
        Vine;

    }

    private record RotationIntent(float yaw, float pitch) {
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
            if (((PPTAntiPhase)PPTAntiPhase.this).mc.field_1724 != this.player || ((PPTAntiPhase)PPTAntiPhase.this).mc.field_1724.field_3913 != this) {
                return;
            }
            this.restoreYaw = this.player.method_36454();
            this.restorePitch = this.player.method_36455();
            class_10185 corrected = PPTAntiPhase.remapPlayerInput(original, originalMovement, this.restoreYaw, this.intent.yaw);
            this.setState(corrected, PPTAntiPhase.movementFor(corrected));
            this.player.method_36456(this.intent.yaw);
            this.player.method_36457(this.intent.pitch);
            this.applied = true;
        }

        private void restorePlayerRotation() {
            if (!this.applied || ((PPTAntiPhase)PPTAntiPhase.this).mc.field_1724 != this.player) {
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
}


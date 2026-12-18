/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  meteordevelopment.meteorclient.events.entity.player.PlayerTickMovementEvent
 *  meteordevelopment.meteorclient.events.entity.player.SendMovementPacketsEvent$Post
 *  meteordevelopment.meteorclient.events.packets.PacketEvent$Sent
 *  meteordevelopment.meteorclient.events.world.TickEvent$Pre
 *  meteordevelopment.meteorclient.settings.BoolSetting$Builder
 *  meteordevelopment.meteorclient.settings.IntSetting$Builder
 *  meteordevelopment.meteorclient.settings.Setting
 *  meteordevelopment.meteorclient.settings.SettingGroup
 *  meteordevelopment.meteorclient.utils.player.FindItemResult
 *  meteordevelopment.meteorclient.utils.player.InvUtils
 *  meteordevelopment.meteorclient.utils.player.Rotations
 *  net.minecraft.class_10185
 *  net.minecraft.class_1268
 *  net.minecraft.class_1297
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
import meteordevelopment.meteorclient.settings.IntSetting;
import meteordevelopment.meteorclient.settings.Setting;
import meteordevelopment.meteorclient.settings.SettingGroup;
import meteordevelopment.meteorclient.utils.player.FindItemResult;
import meteordevelopment.meteorclient.utils.player.InvUtils;
import meteordevelopment.meteorclient.utils.player.Rotations;
import net.minecraft.class_10185;
import net.minecraft.class_1268;
import net.minecraft.class_1297;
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

public final class PPTSelfTrap
extends PPTModule
implements GrimCombatCoordinator.Participant {
    private static final double RANGE = 4.5;
    private static final double YAW_STEP = 180.0;
    private static final double PITCH_STEP = 90.0;
    private static final double[] MULTI_POINT_FIRST = new double[]{0.0, -0.3, 0.3, 0.0, 0.0, -0.3, -0.3, 0.3, 0.3};
    private static final double[] MULTI_POINT_SECOND = new double[]{0.0, 0.0, 0.0, -0.3, 0.3, -0.3, 0.3, -0.3, 0.3};
    private static final MethodHandle SEQUENCED_PACKET_SENDER = PPTSelfTrap.findSequencedPacketSender();
    private static final class_2350[] HORIZONTAL_FACES = new class_2350[]{class_2350.field_11043, class_2350.field_11035, class_2350.field_11034, class_2350.field_11039};
    private final SettingGroup sgGeneral;
    private final Setting<Boolean> stayActive;
    private final Setting<Boolean> singleLayer;
    private final Setting<Integer> obsidianSlot;
    private final GrimLookGate lookGate;
    private List<class_2338> targets;
    private int ticks;
    private int lastProgressTick;
    private int obsidianRefillCooldown;
    private RotationIntent queuedRotation;
    private AuraRotationInput rotationInput;
    private float sentYaw;
    private float sentPitch;
    private boolean sentLookKnown;

    public PPTSelfTrap() {
        super(PPTAddon.PPT_COMBAT, "self-trap-logic", "Dat obsidian bao quanh 4 mat de tu bao ve (raycast + silent-rotation + GrimCombatCoordinator giong PPTCrystal). Mac dinh dat 2 tang roi tu tat khi xong \u2014 co setting doi thanh 1 tang va/hoac khong tu tat.");
        this.sgGeneral = this.settings.getDefaultGroup();
        this.stayActive = this.sgGeneral.add((Setting)((BoolSetting.Builder)((BoolSetting.Builder)((BoolSetting.Builder)new BoolSetting.Builder().name("stay-active")).description("Bat thi KHONG tu tat sau khi dat du obsidian \u2014 tiep tuc giu/dat lai neu khoi bi pha, chi tu tat khi bi ket (het obsidian/khong dat duoc) qua 5s.")).defaultValue((Object)false)).build());
        this.singleLayer = this.sgGeneral.add((Setting)((BoolSetting.Builder)((BoolSetting.Builder)((BoolSetting.Builder)new BoolSetting.Builder().name("single-layer")).description("Bat thi chi dat 1 tang (4 khoi, ngang chan) thay vi 2 tang (8 khoi, ngang chan + ngang dau).")).defaultValue((Object)false)).build());
        this.obsidianSlot = this.sgGeneral.add((Setting)((IntSetting.Builder)((IntSetting.Builder)((IntSetting.Builder)new IntSetting.Builder().name("obsidian-slot")).description("Slot hotbar (1-9) duoc tu dong giu luon co Obsidian de dat silent (khong doi slot dang chon hien tren man hinh, giong PPTCrystal/PPTAutoExp).")).defaultValue((Object)9)).range(1, 9).sliderRange(1, 9).build());
        this.lookGate = new GrimLookGate();
    }

    @Override
    public void onActivate() {
        this.targets = this.buildTargets();
        this.ticks = 0;
        this.lastProgressTick = 0;
        this.obsidianRefillCooldown = 0;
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
        this.targets = null;
        super.onDeactivate();
    }

    private List<class_2338> buildTargets() {
        class_2338 base = this.mc.field_1724.method_24515();
        boolean single = (Boolean)this.singleLayer.get();
        ArrayList<class_2338> list = new ArrayList<class_2338>(single ? 4 : 8);
        for (class_2350 dir : HORIZONTAL_FACES) {
            class_2338 side = base.method_10093(dir);
            list.add(side);
            if (single) continue;
            list.add(side.method_10084());
        }
        return list;
    }

    @PPTHandler
    private void onTick(TickEvent.Pre event) {
        if (this.mc.field_1724 == null || this.mc.field_1687 == null || this.targets == null) {
            return;
        }
        ++this.ticks;
        this.maintainObsidianSlot();
        class_2338 next = this.nextTarget();
        if (next == null) {
            if (!((Boolean)this.stayActive.get()).booleanValue()) {
                this.toggle();
                return;
            }
            this.lastProgressTick = this.ticks;
            return;
        }
        if (this.ticks - this.lastProgressTick > 100) {
            this.toggle();
        }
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
        if (this.mc.field_1724 == null || this.mc.field_1687 == null || this.mc.field_1761 == null || this.targets == null) {
            return null;
        }
        class_2338 target = this.nextTarget();
        if (target == null) {
            return null;
        }
        if (!this.obsidianReady()) {
            return null;
        }
        class_3965 hit = this.findPlacementHit(target);
        if (hit == null) {
            return null;
        }
        return this.placeIntent(target, hit);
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

    private GrimCombatCoordinator.Intent placeIntent(final class_2338 target, final class_3965 hit) {
        return new GrimCombatCoordinator.Intent(){

            @Override
            public GrimCombatCoordinator.Participant owner() {
                return PPTSelfTrap.this;
            }

            @Override
            public void execute() {
                PPTSelfTrap.this.runPlace(target, hit);
            }
        };
    }

    private void runPlace(class_2338 target, class_3965 hit) {
        if (this.mc.field_1724 == null || this.mc.field_1687 == null || !this.needsBlock(target) || !this.obsidianReady()) {
            return;
        }
        double[] rotation = PPTSelfTrap.rotationTo(hit.method_17784());
        if (!this.holdAndGateBlock(hit, rotation[0], rotation[1])) {
            return;
        }
        if (!GrimCombatCoordinator.selectSilent(this, (Integer)this.obsidianSlot.get() - 1)) {
            return;
        }
        if (!GrimCombatCoordinator.claimAction(this)) {
            return;
        }
        if (!this.interactBlock(class_1268.field_5808, hit)) {
            return;
        }
        this.mc.field_1724.method_6104(class_1268.field_5808);
        this.lastProgressTick = this.ticks;
    }

    private boolean obsidianReady() {
        return this.mc.field_1724.method_31548().method_5438((Integer)this.obsidianSlot.get() - 1).method_31574(class_1802.field_8281);
    }

    private void maintainObsidianSlot() {
        int slot = (Integer)this.obsidianSlot.get() - 1;
        if (this.mc.field_1724.method_31548().method_5438(slot).method_31574(class_1802.field_8281)) {
            return;
        }
        if (this.obsidianRefillCooldown > 0) {
            --this.obsidianRefillCooldown;
            return;
        }
        FindItemResult obsidian = InvUtils.find((class_1792[])new class_1792[]{class_1802.field_8281});
        if (!obsidian.found() || obsidian.slot() == slot) {
            return;
        }
        InvUtils.move().from(obsidian.slot()).toHotbar(slot);
        this.obsidianRefillCooldown = 5;
    }

    private class_2338 nextTarget() {
        for (class_2338 pos : this.targets) {
            if (!this.needsBlock(pos)) continue;
            return pos;
        }
        return null;
    }

    private boolean needsBlock(class_2338 pos) {
        class_2680 state = this.mc.field_1687.method_8320(pos);
        return state.method_26215() || state.method_45474();
    }

    private class_3965 findPlacementHit(class_2338 target) {
        for (class_2350 face : class_2350.values()) {
            class_3965 hit;
            class_2338 clicked = target.method_10093(face.method_10153());
            class_2680 clickedState = this.mc.field_1687.method_8320(clicked);
            if (clickedState.method_26215() || clickedState.method_45474() || !this.mc.field_1724.method_56093(clicked, 0.0) || PPTSelfTrap.squaredDistanceToBox(this.mc.field_1724.method_33571(), clicked) > 20.25 || (hit = this.visibleHit(clicked, face)) == null) continue;
            return hit;
        }
        return null;
    }

    private class_3965 visibleHit(class_2338 clicked, class_2350 face) {
        class_243 eye = this.mc.field_1724.method_33571();
        for (int attempt = 0; attempt < MULTI_POINT_FIRST.length; ++attempt) {
            class_243 point = PPTSelfTrap.facePoint(clicked, face, MULTI_POINT_FIRST[attempt], MULTI_POINT_SECOND[attempt]);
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
        double nextYaw = PPTSelfTrap.steppedAngle(currentYaw, targetYaw, 180.0);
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

    private boolean sentLookHitsBlock(class_3965 target) {
        if (!this.sentLookKnown || target == null || this.mc.field_1724 == null) {
            return false;
        }
        class_243 eye = this.mc.field_1724.method_33571();
        if (!PPTSelfTrap.rayIntersectsBox(eye, this.sentYaw, this.sentPitch, 4.5, new class_238(target.method_17777()))) {
            return false;
        }
        class_243 end = eye.method_1019(class_243.method_1030((float)this.sentPitch, (float)this.sentYaw).method_1021(4.5));
        class_3965 visible = this.mc.field_1687.method_17742(new class_3959(eye, end, class_3959.class_3960.field_17558, class_3959.class_242.field_1348, (class_1297)this.mc.field_1724));
        return visible.method_17783() == class_239.class_240.field_1332 && visible.method_17777().equals((Object)target.method_17777()) && visible.method_17780() == target.method_17780();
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

    private static double[] rotationTo(class_243 target) {
        class_243 eye = class_310.method_1551().field_1724.method_33571();
        double x = target.field_1352 - eye.field_1352;
        double y = target.field_1351 - eye.field_1351;
        double z = target.field_1350 - eye.field_1350;
        double horizontal = Math.sqrt(x * x + z * z);
        return new double[]{Math.toDegrees(Math.atan2(z, x)) - 90.0, -Math.toDegrees(Math.atan2(y, horizontal))};
    }

    private static double steppedAngle(double current, double target, double maxStep) {
        return current + class_3532.method_15350((double)class_3532.method_15338((double)(target - current)), (double)(-maxStep), (double)maxStep);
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
        class_243 center = PPTSelfTrap.faceCenter(pos, side);
        return switch (side.method_10166()) {
            default -> throw new MatchException(null, null);
            case class_2350.class_2351.field_11052 -> center.method_1031(first, 0.0, second);
            case class_2350.class_2351.field_11051 -> center.method_1031(first, second, 0.0);
            case class_2350.class_2351.field_11048 -> center.method_1031(0.0, second, first);
        };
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
            if (((PPTSelfTrap)PPTSelfTrap.this).mc.field_1724 != this.player || ((PPTSelfTrap)PPTSelfTrap.this).mc.field_1724.field_3913 != this) {
                return;
            }
            this.restoreYaw = this.player.method_36454();
            this.restorePitch = this.player.method_36455();
            class_10185 corrected = PPTSelfTrap.remapPlayerInput(original, originalMovement, this.restoreYaw, this.intent.yaw);
            this.setState(corrected, PPTSelfTrap.movementFor(corrected));
            this.player.method_36456(this.intent.yaw);
            this.player.method_36457(this.intent.pitch);
            this.applied = true;
        }

        private void restorePlayerRotation() {
            if (!this.applied || ((PPTSelfTrap)PPTSelfTrap.this).mc.field_1724 != this.player) {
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


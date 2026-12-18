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
 *  meteordevelopment.meteorclient.utils.entity.fakeplayer.FakePlayerEntity
 *  meteordevelopment.meteorclient.utils.player.FindItemResult
 *  meteordevelopment.meteorclient.utils.player.InvUtils
 *  net.minecraft.class_10185
 *  net.minecraft.class_1268
 *  net.minecraft.class_1297
 *  net.minecraft.class_1657
 *  net.minecraft.class_1792
 *  net.minecraft.class_1802
 *  net.minecraft.class_2246
 *  net.minecraft.class_2338
 *  net.minecraft.class_2350
 *  net.minecraft.class_239$class_240
 *  net.minecraft.class_241
 *  net.minecraft.class_243
 *  net.minecraft.class_2596
 *  net.minecraft.class_2828
 *  net.minecraft.class_2885
 *  net.minecraft.class_3959
 *  net.minecraft.class_3959$class_242
 *  net.minecraft.class_3959$class_3960
 *  net.minecraft.class_3965
 *  net.minecraft.class_744
 *  net.minecraft.class_746
 */
package com.pptaddon.addon.modules;

import com.pptaddon.addon.PPTAddon;
import com.pptaddon.addon.modules.GrimCombatCoordinator;
import com.pptaddon.addon.modules.PPTCrystal;
import com.pptaddon.addon.modules.PPTHandler;
import com.pptaddon.addon.modules.PPTModule;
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
import meteordevelopment.meteorclient.utils.entity.fakeplayer.FakePlayerEntity;
import meteordevelopment.meteorclient.utils.player.FindItemResult;
import meteordevelopment.meteorclient.utils.player.InvUtils;
import net.minecraft.class_10185;
import net.minecraft.class_1268;
import net.minecraft.class_1297;
import net.minecraft.class_1657;
import net.minecraft.class_1792;
import net.minecraft.class_1802;
import net.minecraft.class_2246;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_239;
import net.minecraft.class_241;
import net.minecraft.class_243;
import net.minecraft.class_2596;
import net.minecraft.class_2828;
import net.minecraft.class_2885;
import net.minecraft.class_3959;
import net.minecraft.class_3965;
import net.minecraft.class_744;
import net.minecraft.class_746;

public class PPTPistonPush
extends PPTModule
implements GrimCombatCoordinator.Participant {
    private final SettingGroup sgGeneral;
    public final Setting<Double> range;
    public final Setting<Integer> blocksPerTick;
    public final Setting<Integer> delayPerPlace;
    public final Setting<Boolean> rotate;
    public final Setting<ChargeType> chargeType;
    public final Setting<PistonType> pistonType;
    public final Setting<Boolean> autoSwap;
    public final Setting<Boolean> swing;
    private class_1657 target;
    private class_2350 pushDirection;
    private class_2350 chargeFace;
    private class_2338 supportPos;
    private class_2338 pistonPos;
    private class_2338 chargePos;
    private Step step;
    private int delay;
    private boolean completedForTarget;
    private boolean rotationPending;
    private float pendingYaw;
    private float pendingPitch;
    private RotationIntent queuedRotation;
    private PistonRotationInput appliedRotation;
    private boolean placingPacket;
    private boolean placePacketSent;

    public PPTPistonPush() {
        super(PPTAddon.PPT_COMBAT, "piston-push", "Pushes block-phased enemies out using an obsidian support, piston and redstone.");
        this.sgGeneral = this.settings.getDefaultGroup();
        this.range = this.sgGeneral.add((Setting)((DoubleSetting.Builder)new DoubleSetting.Builder().name("target-range")).defaultValue(5.0).min(1.5).sliderMax(7.0).build());
        this.blocksPerTick = this.sgGeneral.add((Setting)((IntSetting.Builder)((IntSetting.Builder)new IntSetting.Builder().name("blocks-per-tick")).defaultValue((Object)2)).min(1).max(2).build());
        this.delayPerPlace = this.sgGeneral.add((Setting)((IntSetting.Builder)((IntSetting.Builder)new IntSetting.Builder().name("delay-per-place")).defaultValue((Object)0)).min(0).max(5).build());
        this.rotate = this.sgGeneral.add((Setting)((BoolSetting.Builder)((BoolSetting.Builder)new BoolSetting.Builder().name("rotate")).defaultValue((Object)false)).build());
        this.chargeType = this.sgGeneral.add((Setting)((EnumSetting.Builder)((EnumSetting.Builder)new EnumSetting.Builder().name("charge-type")).defaultValue((Object)ChargeType.All)).build());
        this.pistonType = this.sgGeneral.add((Setting)((EnumSetting.Builder)((EnumSetting.Builder)new EnumSetting.Builder().name("piston-type")).defaultValue((Object)PistonType.All)).build());
        this.autoSwap = this.sgGeneral.add((Setting)((BoolSetting.Builder)((BoolSetting.Builder)new BoolSetting.Builder().name("auto-swap")).defaultValue((Object)true)).build());
        this.swing = this.sgGeneral.add((Setting)((BoolSetting.Builder)((BoolSetting.Builder)new BoolSetting.Builder().name("swing")).defaultValue((Object)true)).build());
    }

    @Override
    public void onActivate() {
        this.resetState();
        GrimCombatCoordinator.activate(this);
        super.onActivate();
    }

    @Override
    public void onDeactivate() {
        GrimCombatCoordinator.deactivate(this);
        this.resetState();
        super.onDeactivate();
    }

    @PPTHandler(priority=100)
    private void onTick(TickEvent.Pre event) {
        if (!this.hasWorld()) {
            this.resetState();
            return;
        }
        if (!this.isPlayerTargetCorrect(this.target)) {
            this.clearRotationState();
            this.clearPlan();
            this.completedForTarget = false;
            this.findTarget();
            if (this.target != null) {
                this.findPlacementPlan();
            }
            return;
        }
        if (this.completedForTarget) {
            this.clearRotationState();
            return;
        }
        if (this.rotationPending || this.queuedRotation != null) {
            GrimCombatCoordinator.reserveExternalEpoch();
            return;
        }
        if (this.step == null) {
            this.findPlacementPlan();
            return;
        }
        if (!(this.step != Step.Charge || this.chargeFace != null && this.chargePos != null && this.mc.field_1687.method_8320(this.chargePos).method_26215())) {
            this.clearRotationState();
            this.findChargePlacement();
            if (this.chargePos == null) {
                return;
            }
        }
        if (this.delay > 0) {
            --this.delay;
            return;
        }
    }

    @PPTHandler(priority=90)
    private void onPlayerTickMovement(PlayerTickMovementEvent event) {
        if (!this.rotationPending || this.queuedRotation == null || this.appliedRotation != null) {
            return;
        }
        class_746 player = this.mc.field_1724;
        if (player == null || player.field_3913 == null || player.method_5765()) {
            this.clearRotationState();
            return;
        }
        RotationIntent intent = this.queuedRotation;
        this.queuedRotation = null;
        this.appliedRotation = new PistonRotationInput(player.field_3913, player, intent, (Boolean)this.rotate.get());
        player.field_3913 = this.appliedRotation;
    }

    @PPTHandler(priority=-50)
    private void onSendMovementPacketsPost(SendMovementPacketsEvent.Post event) {
        PistonRotationInput input = this.appliedRotation;
        if (input == null) {
            return;
        }
        input.restorePlayerRotation(false);
        if (this.mc.field_1724 == input.player && this.mc.field_1724.field_3913 == input) {
            this.mc.field_1724.field_3913 = input.delegate;
        }
        this.appliedRotation = null;
        if (this.rotationPending && GrimCombatCoordinator.sameLook(this.pendingYaw, this.pendingPitch, input.intent.yaw, input.intent.pitch)) {
            this.rotationPending = false;
        }
    }

    @Override
    public GrimCombatCoordinator.Intent prepareCombatIntent() {
        if (!this.hasWorld() || this.mc.field_1755 != null || this.target == null || this.pushDirection == null || this.supportPos == null || this.pistonPos == null || this.step == null || this.delay > 0 || !this.isPlayerTargetCorrect(this.target)) {
            return null;
        }
        class_2338 actionPos = this.actionPosition();
        if (!this.isActionPositionReady(actionPos)) {
            this.clearRotationState();
            return null;
        }
        FindItemResult item = this.actionItem();
        if (!item.found() || !((Boolean)this.autoSwap.get()).booleanValue() && !item.isMainHand()) {
            this.clearRotationState();
            return null;
        }
        float[] rotation = this.actionRotation();
        if (rotation == null) {
            return null;
        }
        if (!this.serverLookMatches(rotation)) {
            if (this.rotationPending || this.queuedRotation != null || this.appliedRotation != null) {
                return this.intent(() -> {});
            }
            return this.intent(() -> this.queueRotation(rotation));
        }
        return switch (this.step.ordinal()) {
            default -> throw new MatchException(null, null);
            case 0 -> this.intent(() -> this.placeSupport(rotation));
            case 1 -> this.intent(() -> this.placePiston(rotation));
            case 2 -> this.intent(() -> this.placeCharge(rotation));
        };
    }

    @PPTHandler(priority=-1000)
    private void onPacketSent(PacketEvent.Sent event) {
        float sentPitch;
        class_2828 packet;
        if (event.packet instanceof class_2885) {
            if (this.placingPacket) {
                this.placePacketSent = true;
            }
            return;
        }
        class_2596 class_25962 = event.packet;
        if (!(class_25962 instanceof class_2828) || !(packet = (class_2828)class_25962).method_36172()) {
            return;
        }
        if (!this.rotationPending) {
            return;
        }
        float sentYaw = packet.method_12271(this.pendingYaw);
        if (!GrimCombatCoordinator.sameLook(sentYaw, sentPitch = packet.method_12270(this.pendingPitch), this.pendingYaw, this.pendingPitch)) {
            this.queuedRotation = null;
        }
        this.rotationPending = false;
    }

    @Override
    public void suspendForItemUse() {
        this.clearRotationState();
    }

    @Override
    public int combatPriority() {
        return 75;
    }

    private GrimCombatCoordinator.Intent intent(final Runnable action) {
        return new GrimCombatCoordinator.Intent(){

            @Override
            public GrimCombatCoordinator.Participant owner() {
                return PPTPistonPush.this;
            }

            @Override
            public void execute() {
                action.run();
            }
        };
    }

    private void placeSupport(float[] rotation) {
        if (!GrimCombatCoordinator.claimAction(this) || this.step != Step.Support || this.supportPos == null || !this.mc.field_1687.method_8320(this.supportPos).method_45474()) {
            return;
        }
        class_2338 targetPos = this.target.method_24515();
        class_3965 hit = this.faceHit(targetPos, this.pushDirection);
        if (this.place(this.getSupportSlot(), hit, rotation)) {
            this.advanceStep(Step.Piston);
            this.queueNextStepRotation();
        }
    }

    private void placePiston(float[] rotation) {
        if (!GrimCombatCoordinator.claimAction(this) || this.step != Step.Piston || this.pistonPos == null || !this.mc.field_1687.method_8320(this.pistonPos).method_45474()) {
            return;
        }
        class_3965 hit = this.faceHit(this.supportPos, class_2350.field_11036);
        if (this.place(this.getPistonSlot(), hit, rotation)) {
            this.advanceStep(Step.Charge);
            this.findChargePlacement();
            this.queueNextStepRotation();
        }
    }

    private void placeCharge(float[] rotation) {
        if (!GrimCombatCoordinator.claimAction(this) || this.step != Step.Charge || this.chargeFace == null || this.chargePos == null || !this.mc.field_1687.method_8320(this.chargePos).method_26215()) {
            return;
        }
        class_3965 hit = this.faceHit(this.pistonPos, this.chargeFace);
        if (!this.place(this.getChargeSlot(), hit, rotation)) {
            return;
        }
        this.clearPlan();
        this.completedForTarget = true;
        this.delay = (Integer)this.delayPerPlace.get();
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private boolean place(FindItemResult item, class_3965 hit, float[] rotation) {
        if (!this.selectItem(item)) {
            return false;
        }
        this.placingPacket = true;
        this.placePacketSent = false;
        try {
            if (!this.serverLookMatches(rotation)) {
                boolean bl = false;
                return bl;
            }
            this.mc.field_1761.method_2896(this.mc.field_1724, class_1268.field_5808, hit);
            if (!this.placePacketSent) {
                boolean bl = false;
                return bl;
            }
            if (((Boolean)this.swing.get()).booleanValue()) {
                this.mc.field_1724.method_6104(class_1268.field_5808);
            }
            boolean bl = true;
            return bl;
        }
        finally {
            this.placingPacket = false;
            GrimCombatCoordinator.restoreSilent(this);
        }
    }

    private boolean selectItem(FindItemResult item) {
        if (!item.found()) {
            return false;
        }
        if (!((Boolean)this.autoSwap.get()).booleanValue()) {
            return item.isMainHand();
        }
        return GrimCombatCoordinator.selectSilent(this, item.slot());
    }

    private class_3965 faceHit(class_2338 blockPos, class_2350 face) {
        class_243 center = blockPos.method_46558();
        class_243 hitPos = center.method_1031((double)face.method_10148() * 0.5, (double)face.method_10164() * 0.5, (double)face.method_10165() * 0.5);
        return new class_3965(hitPos, face, blockPos, false);
    }

    private float[] rotationTo(class_243 point) {
        class_243 eye = this.mc.field_1724.method_33571();
        double dx = point.field_1352 - eye.field_1352;
        double dy = point.field_1351 - eye.field_1351;
        double dz = point.field_1350 - eye.field_1350;
        double horizontal = Math.sqrt(dx * dx + dz * dz);
        return new float[]{(float)(Math.toDegrees(Math.atan2(dz, dx)) - 90.0), (float)(-Math.toDegrees(Math.atan2(dy, horizontal)))};
    }

    private float yawFor(class_2350 direction) {
        return (float)Math.toDegrees(Math.atan2(-direction.method_10148(), direction.method_10165()));
    }

    private float[] actionRotation() {
        float[] fArray;
        switch (this.step.ordinal()) {
            default: {
                throw new MatchException(null, null);
            }
            case 0: {
                fArray = this.rotationTo(this.faceHit(this.target.method_24515(), this.pushDirection).method_17784());
                break;
            }
            case 1: {
                class_3965 hit = this.faceHit(this.supportPos, class_2350.field_11036);
                float[] aim = this.rotationTo(hit.method_17784());
                float[] fArray2 = new float[2];
                fArray2[0] = this.yawFor(this.pushDirection);
                fArray = fArray2;
                fArray2[1] = aim[1];
                break;
            }
            case 2: {
                fArray = this.chargeFace == null ? null : this.rotationTo(this.faceHit(this.pistonPos, this.chargeFace).method_17784());
            }
        }
        return fArray;
    }

    private boolean serverLookMatches(float[] rotation) {
        return rotation != null && GrimCombatCoordinator.serverLookKnown() && GrimCombatCoordinator.sameLook(GrimCombatCoordinator.serverYaw(), GrimCombatCoordinator.serverPitch(), rotation[0], rotation[1]);
    }

    private void queueRotation(float[] rotation) {
        if (this.rotationPending || rotation == null || !GrimCombatCoordinator.claimAction(this)) {
            return;
        }
        this.armRotation(rotation);
    }

    private void queueNextStepRotation() {
        if (this.delay > 0 || this.step == null) {
            return;
        }
        float[] rotation = this.actionRotation();
        if (rotation != null) {
            this.armRotation(rotation);
        }
    }

    private void armRotation(float[] rotation) {
        if (this.rotationPending || this.queuedRotation != null || rotation == null) {
            return;
        }
        this.pendingYaw = rotation[0];
        this.pendingPitch = rotation[1];
        this.rotationPending = true;
        this.queuedRotation = new RotationIntent(this.pendingYaw, this.pendingPitch);
    }

    private void clearRotationState() {
        this.queuedRotation = null;
        this.rotationPending = false;
        PistonRotationInput input = this.appliedRotation;
        if (input != null) {
            input.restorePlayerRotation(true);
            if (this.mc.field_1724 == input.player && this.mc.field_1724.field_3913 == input) {
                this.mc.field_1724.field_3913 = input.delegate;
            }
            this.appliedRotation = null;
        }
    }

    private class_2338 actionPosition() {
        return switch (this.step.ordinal()) {
            default -> throw new MatchException(null, null);
            case 0 -> this.supportPos;
            case 1 -> this.pistonPos;
            case 2 -> this.chargePos;
        };
    }

    private boolean isActionPositionReady(class_2338 pos) {
        if (pos == null) {
            return false;
        }
        return this.step == Step.Charge ? this.mc.field_1687.method_8320(pos).method_26215() : this.mc.field_1687.method_8320(pos).method_45474();
    }

    private FindItemResult actionItem() {
        return switch (this.step.ordinal()) {
            default -> throw new MatchException(null, null);
            case 0 -> this.getSupportSlot();
            case 1 -> this.getPistonSlot();
            case 2 -> this.getChargeSlot();
        };
    }

    private void advanceStep(Step next) {
        this.step = next;
        if ((Integer)this.blocksPerTick.get() == 1) {
            this.delay = 1;
        }
    }

    private FindItemResult getSupportSlot() {
        return InvUtils.findInHotbar((class_1792[])new class_1792[]{class_1802.field_8281});
    }

    private FindItemResult getPistonSlot() {
        FindItemResult sticky = InvUtils.findInHotbar((class_1792[])new class_1792[]{class_1802.field_8105});
        FindItemResult normal = InvUtils.findInHotbar((class_1792[])new class_1792[]{class_1802.field_8249});
        return switch (((PistonType)((Object)this.pistonType.get())).ordinal()) {
            default -> throw new MatchException(null, null);
            case 1 -> normal;
            case 0 -> sticky;
            case 2 -> normal.found() ? normal : sticky;
        };
    }

    private FindItemResult getChargeSlot() {
        FindItemResult block = InvUtils.findInHotbar((class_1792[])new class_1792[]{class_1802.field_8793});
        FindItemResult torch = InvUtils.findInHotbar((class_1792[])new class_1792[]{class_1802.field_8530});
        return switch (((ChargeType)((Object)this.chargeType.get())).ordinal()) {
            default -> throw new MatchException(null, null);
            case 0 -> block;
            case 1 -> torch;
            case 2 -> block.found() ? block : torch;
        };
    }

    private void findPlacementPlan() {
        this.clearPlan();
        class_2338 targetPos = this.target.method_24515();
        boolean horizontalAirAvailable = false;
        for (class_2350 direction : new class_2350[]{class_2350.field_11043, class_2350.field_11035, class_2350.field_11034, class_2350.field_11039}) {
            if (!this.mc.field_1687.method_8320(targetPos.method_10093(direction)).method_26215()) continue;
            horizontalAirAvailable = true;
            break;
        }
        if (!horizontalAirAvailable) {
            return;
        }
        class_2350 fallbackDirection = null;
        class_2338 fallbackSupport = null;
        class_2338 fallbackPiston = null;
        Step fallbackStep = null;
        for (class_2350 direction : new class_2350[]{class_2350.field_11043, class_2350.field_11035, class_2350.field_11034, class_2350.field_11039}) {
            Step candidateStep;
            class_2338 candidateSupport = targetPos.method_10093(direction);
            class_2338 candidatePiston = candidateSupport.method_10084();
            boolean needsSupport = this.mc.field_1687.method_8320(candidateSupport).method_26215();
            if (!needsSupport && !this.isSupportBlock(candidateSupport) || !this.mc.field_1687.method_8320(candidatePiston).method_45474() || !this.withinReach(this.faceHit(candidateSupport, class_2350.field_11036))) continue;
            Step step = candidateStep = needsSupport ? Step.Support : Step.Piston;
            if (this.isVisibleFace(this.faceHit(candidateSupport, class_2350.field_11036))) {
                this.setPlacementPlan(direction, candidateSupport, candidatePiston, candidateStep);
                return;
            }
            if (fallbackDirection != null) continue;
            fallbackDirection = direction;
            fallbackSupport = candidateSupport;
            fallbackPiston = candidatePiston;
            fallbackStep = candidateStep;
        }
        if (fallbackDirection != null) {
            this.setPlacementPlan(fallbackDirection, fallbackSupport, fallbackPiston, fallbackStep);
        }
    }

    private void setPlacementPlan(class_2350 direction, class_2338 support, class_2338 piston, Step initialStep) {
        this.pushDirection = direction;
        this.supportPos = support;
        this.pistonPos = piston;
        this.step = initialStep;
    }

    private void findChargePlacement() {
        this.chargeFace = null;
        this.chargePos = null;
        if (this.pistonPos == null || this.pushDirection == null || !this.hasWorld()) {
            return;
        }
        class_2350 faceTowardTarget = this.pushDirection.method_10153();
        class_2350 fallbackFace = null;
        class_2338 fallbackPos = null;
        for (class_2350 face : new class_2350[]{class_2350.field_11043, class_2350.field_11035, class_2350.field_11034, class_2350.field_11039}) {
            class_3965 hit;
            class_2338 candidate;
            if (face == faceTowardTarget || !this.mc.field_1687.method_8320(candidate = this.pistonPos.method_10093(face)).method_26215() || !this.withinReach(hit = this.faceHit(this.pistonPos, face))) continue;
            if (this.isVisibleFace(hit)) {
                this.chargeFace = face;
                this.chargePos = candidate;
                return;
            }
            if (fallbackPos != null) continue;
            fallbackFace = face;
            fallbackPos = candidate;
        }
        if (fallbackPos != null) {
            this.chargeFace = fallbackFace;
            this.chargePos = fallbackPos;
            return;
        }
        class_2338 top = this.pistonPos.method_10084();
        if (this.mc.field_1687.method_8320(top).method_26215() && this.withinReach(this.faceHit(this.pistonPos, class_2350.field_11036))) {
            this.chargeFace = class_2350.field_11036;
            this.chargePos = top;
        }
    }

    private boolean withinReach(class_3965 hit) {
        double reach = this.mc.field_1724.method_55754();
        return this.mc.field_1724.method_33571().method_1025(hit.method_17784()) <= reach * reach;
    }

    private boolean isVisibleFace(class_3965 hit) {
        class_243 eye = this.mc.field_1724.method_33571();
        if (!this.withinReach(hit)) {
            return false;
        }
        class_3965 raycast = this.mc.field_1687.method_17742(new class_3959(eye, hit.method_17784(), class_3959.class_3960.field_17558, class_3959.class_242.field_1348, (class_1297)this.mc.field_1724));
        return raycast.method_17783() == class_239.class_240.field_1333 || raycast.method_17777().equals((Object)hit.method_17777()) && raycast.method_17780() == hit.method_17780();
    }

    private boolean isSupportBlock(class_2338 pos) {
        return this.mc.field_1687.method_8320(pos).method_27852(class_2246.field_10540) || this.mc.field_1687.method_8320(pos).method_27852(class_2246.field_9987);
    }

    private boolean isPlayerTargetCorrect(class_1657 player) {
        if (!this.hasWorld() || player == null || player == this.mc.field_1724 || player instanceof FakePlayerEntity || !player.method_5805() || player.method_31481() || player.method_68878() || player.method_7325() || !Friends.get().shouldAttack(player)) {
            return false;
        }
        if ((double)this.mc.field_1724.method_5739((class_1297)player) > (Double)this.range.get()) {
            return false;
        }
        class_2338 playerPos = player.method_24515();
        return this.mc.field_1687.method_8320(playerPos).method_27852(class_2246.field_10540) || this.mc.field_1687.method_8320(playerPos).method_27852(class_2246.field_9987);
    }

    private static class_241 movementFor(class_10185 input) {
        float sideways = (input.comp_3161() ? 1.0f : 0.0f) - (input.comp_3162() ? 1.0f : 0.0f);
        float forward = (input.comp_3159() ? 1.0f : 0.0f) - (input.comp_3160() ? 1.0f : 0.0f);
        return new class_241(sideways, forward).method_35581();
    }

    private void findTarget() {
        this.target = null;
        if (!this.hasWorld()) {
            return;
        }
        for (class_1657 player : this.mc.field_1687.method_18456()) {
            if (!this.isPlayerTargetCorrect(player)) continue;
            this.target = player;
            return;
        }
    }

    private boolean hasWorld() {
        return this.mc.field_1724 != null && this.mc.field_1687 != null && this.mc.field_1761 != null && this.mc.method_1562() != null;
    }

    private void clearPlan() {
        this.pushDirection = null;
        this.chargeFace = null;
        this.supportPos = null;
        this.pistonPos = null;
        this.chargePos = null;
        this.step = null;
    }

    private void resetState() {
        this.target = null;
        this.clearPlan();
        this.delay = 0;
        this.completedForTarget = false;
        this.clearRotationState();
        this.pendingYaw = 0.0f;
        this.pendingPitch = 0.0f;
        this.placingPacket = false;
        this.placePacketSent = false;
    }

    public static enum ChargeType {
        Block,
        Torch,
        All;

    }

    public static enum PistonType {
        Sticky,
        Normal,
        All;

    }

    private record RotationIntent(float yaw, float pitch) {
    }

    private static enum Step {
        Support,
        Piston,
        Charge;

    }

    private final class PistonRotationInput
    extends class_744 {
        private final class_744 delegate;
        private final class_746 player;
        private final RotationIntent intent;
        private final boolean keepCamera;
        private boolean applied;
        private float restoreYaw;
        private float restorePitch;

        private PistonRotationInput(class_744 delegate, class_746 player, RotationIntent intent, boolean keepCamera) {
            this.delegate = delegate;
            this.player = player;
            this.intent = intent;
            this.keepCamera = keepCamera;
            this.setState(delegate.field_54155, delegate.method_3128());
        }

        public void method_3129() {
            this.delegate.method_3129();
            class_10185 original = this.delegate.field_54155 == null ? class_10185.field_54098 : this.delegate.field_54155;
            class_241 originalMovement = this.delegate.method_3128();
            this.setState(original, originalMovement);
            if (((PPTPistonPush)PPTPistonPush.this).mc.field_1724 != this.player || ((PPTPistonPush)PPTPistonPush.this).mc.field_1724.field_3913 != this) {
                return;
            }
            this.restoreYaw = this.player.method_36454();
            this.restorePitch = this.player.method_36455();
            class_10185 corrected = PPTCrystal.remapPlayerInput(original, originalMovement, this.restoreYaw, this.intent.yaw);
            this.setState(corrected, PPTPistonPush.movementFor(corrected));
            this.player.method_36456(this.intent.yaw);
            this.player.method_36457(this.intent.pitch);
            this.applied = true;
        }

        private void restorePlayerRotation(boolean force) {
            if (!this.applied || ((PPTPistonPush)PPTPistonPush.this).mc.field_1724 != this.player) {
                return;
            }
            if (force || !this.keepCamera) {
                this.player.method_36456(this.restoreYaw);
                this.player.method_36457(this.restorePitch);
            }
            this.applied = false;
        }

        private void setState(class_10185 input, class_241 movement) {
            this.field_54155 = input == null ? class_10185.field_54098 : input;
            this.field_55868 = movement == null ? class_241.field_1340 : movement;
        }
    }
}


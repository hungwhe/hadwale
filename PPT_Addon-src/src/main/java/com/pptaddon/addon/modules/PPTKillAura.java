/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  meteordevelopment.meteorclient.events.entity.player.PlayerTickMovementEvent
 *  meteordevelopment.meteorclient.events.entity.player.SendMovementPacketsEvent$Post
 *  meteordevelopment.meteorclient.events.packets.PacketEvent$Sent
 *  meteordevelopment.meteorclient.settings.BoolSetting$Builder
 *  meteordevelopment.meteorclient.settings.DoubleSetting$Builder
 *  meteordevelopment.meteorclient.settings.EnumSetting$Builder
 *  meteordevelopment.meteorclient.settings.Setting
 *  meteordevelopment.meteorclient.settings.SettingGroup
 *  meteordevelopment.meteorclient.systems.friends.Friends
 *  meteordevelopment.meteorclient.utils.entity.DamageUtils
 *  meteordevelopment.meteorclient.utils.entity.fakeplayer.FakePlayerEntity
 *  meteordevelopment.meteorclient.utils.player.InvUtils
 *  meteordevelopment.meteorclient.utils.player.Rotations
 *  net.minecraft.class_10185
 *  net.minecraft.class_1268
 *  net.minecraft.class_1297
 *  net.minecraft.class_1309
 *  net.minecraft.class_1657
 *  net.minecraft.class_1799
 *  net.minecraft.class_238
 *  net.minecraft.class_239$class_240
 *  net.minecraft.class_241
 *  net.minecraft.class_243
 *  net.minecraft.class_2596
 *  net.minecraft.class_2828
 *  net.minecraft.class_310
 *  net.minecraft.class_3489
 *  net.minecraft.class_3532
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
import com.pptaddon.addon.modules.GrimLookGate;
import com.pptaddon.addon.modules.PPTCrystal;
import com.pptaddon.addon.modules.PPTHandler;
import com.pptaddon.addon.modules.PPTModule;
import java.util.ArrayList;
import meteordevelopment.meteorclient.events.entity.player.PlayerTickMovementEvent;
import meteordevelopment.meteorclient.events.entity.player.SendMovementPacketsEvent;
import meteordevelopment.meteorclient.events.packets.PacketEvent;
import meteordevelopment.meteorclient.settings.BoolSetting;
import meteordevelopment.meteorclient.settings.DoubleSetting;
import meteordevelopment.meteorclient.settings.EnumSetting;
import meteordevelopment.meteorclient.settings.Setting;
import meteordevelopment.meteorclient.settings.SettingGroup;
import meteordevelopment.meteorclient.systems.friends.Friends;
import meteordevelopment.meteorclient.utils.entity.DamageUtils;
import meteordevelopment.meteorclient.utils.entity.fakeplayer.FakePlayerEntity;
import meteordevelopment.meteorclient.utils.player.InvUtils;
import meteordevelopment.meteorclient.utils.player.Rotations;
import net.minecraft.class_10185;
import net.minecraft.class_1268;
import net.minecraft.class_1297;
import net.minecraft.class_1309;
import net.minecraft.class_1657;
import net.minecraft.class_1799;
import net.minecraft.class_238;
import net.minecraft.class_239;
import net.minecraft.class_241;
import net.minecraft.class_243;
import net.minecraft.class_2596;
import net.minecraft.class_2828;
import net.minecraft.class_310;
import net.minecraft.class_3489;
import net.minecraft.class_3532;
import net.minecraft.class_3959;
import net.minecraft.class_3965;
import net.minecraft.class_744;
import net.minecraft.class_746;

public final class PPTKillAura
extends PPTModule
implements GrimCombatCoordinator.Participant {
    private static final double RAY_EPSILON = 1.0E-4;
    private final SettingGroup sgGeneral;
    private final SettingGroup sgTargeting;
    private final SettingGroup sgRotation;
    private final SettingGroup sgPause;
    private final Setting<WeaponSwapMode> weaponSwap;
    private final Setting<Boolean> swap;
    private final Setting<RaycastMode> raycastMode;
    private final Setting<Double> attackRange;
    private final Setting<TargetMode> targetMode;
    private final Setting<Boolean> lockTarget;
    private final Setting<Double> yawStep;
    private final Setting<Double> pitchStep;
    private final Setting<Boolean> pauseOnUse;
    private final Setting<Boolean> pauseOnMine;
    private final GrimLookGate lookGate;
    private class_1657 target;
    private float sentYaw;
    private float sentPitch;
    private boolean sentLookKnown;
    private RotationIntent queuedRotation;
    private AuraRotationInput rotationInput;

    public PPTKillAura() {
        super(PPTAddon.PPT_COMBAT, "ppt kill aura", "Thunder-like client-cooldown aura with Grim-safe reach, rotation and Crystal Aura++ coordination.");
        this.sgGeneral = this.settings.getDefaultGroup();
        this.sgTargeting = this.settings.createGroup("Targeting");
        this.sgRotation = this.settings.createGroup("Rotation");
        this.sgPause = this.settings.createGroup("Pause");
        this.weaponSwap = this.sgGeneral.add((Setting)((EnumSetting.Builder)((EnumSetting.Builder)((EnumSetting.Builder)new EnumSetting.Builder().name("weapon-swap")).description("none: danh bang do dang cam, pick: cam do ngon nhat, silent: chi doi slot tren server")).defaultValue((Object)WeaponSwapMode.None)).build());
        this.swap = this.sgGeneral.add((Setting)((BoolSetting.Builder)((BoolSetting.Builder)((BoolSetting.Builder)new BoolSetting.Builder().name("swap")).description("chi ap dung khi weapon-swap = none: moi lan tan cong tu dong doi sang Sword trong hotbar neu co, khong co Sword thi giu nguyen slot")).defaultValue((Object)false)).build());
        this.raycastMode = this.sgGeneral.add((Setting)((EnumSetting.Builder)((EnumSetting.Builder)((EnumSetting.Builder)new EnumSetting.Builder().name("raycast-mode")).description("grim chi yeu cau tia chieu vao hitbox cua thuc: the. visible con yeu cau tia khong bi chan boi the gioi")).defaultValue((Object)RaycastMode.Grim)).build());
        this.attackRange = this.sgTargeting.add((Setting)((DoubleSetting.Builder)((DoubleSetting.Builder)new DoubleSetting.Builder().name("attack-range")).description("gioi han tam danh cuc bo ap dung cung voi he thong cua minecraft 1.21.11, khong bu tru")).defaultValue(3.0).range(1.0, 6.0).sliderRange(1.0, 6.0).build());
        this.targetMode = this.sgTargeting.add((Setting)((EnumSetting.Builder)((EnumSetting.Builder)((EnumSetting.Builder)new EnumSetting.Builder().name("target-mode")).description("chon mot che do uu tien danh muc tieu nhat dinh")).defaultValue((Object)TargetMode.LowestHealth)).build());
        this.lockTarget = this.sgTargeting.add((Setting)((BoolSetting.Builder)((BoolSetting.Builder)((BoolSetting.Builder)new BoolSetting.Builder().name("lock-target")).description("Keeps the selected player until it is no longer valid.")).defaultValue((Object)true)).build());
        this.yawStep = this.sgRotation.add((Setting)((DoubleSetting.Builder)((DoubleSetting.Builder)new DoubleSetting.Builder().name("yaw-step")).description("goc yaw thay doi toi da tren server moi chu ky")).defaultValue(180.0).range(1.0, 180.0).sliderRange(1.0, 180.0).build());
        this.pitchStep = this.sgRotation.add((Setting)((DoubleSetting.Builder)((DoubleSetting.Builder)new DoubleSetting.Builder().name("pitch-step")).description("goc pitch thay doi toi da tren server moi chu ky")).defaultValue(90.0).range(1.0, 90.0).sliderRange(1.0, 90.0).build());
        this.pauseOnUse = this.sgPause.add((Setting)((BoolSetting.Builder)((BoolSetting.Builder)((BoolSetting.Builder)new BoolSetting.Builder().name("pause-on-use")).description("tam dung khi dang dung item de tranh xung dot packet")).defaultValue((Object)true)).build());
        this.pauseOnMine = this.sgPause.add((Setting)((BoolSetting.Builder)((BoolSetting.Builder)((BoolSetting.Builder)new BoolSetting.Builder().name("pause-on-mine")).description("tam dung khi giu nut danh de tranh xung dot")).defaultValue((Object)true)).build());
        this.lookGate = new GrimLookGate();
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
        if (this.rotationInput != null && this.rotationInput.applied) {
            GrimCombatCoordinator.observeOwnedLook(this, this.sentYaw, this.sentPitch);
        }
    }

    @Override
    public GrimCombatCoordinator.Intent prepareCombatIntent() {
        this.restoreRotationInput();
        this.queuedRotation = null;
        if (this.weaponSwap.get() != WeaponSwapMode.Silent && GrimCombatCoordinator.hasSilentSlot(this)) {
            return this.cleanupIntent();
        }
        if (!this.canRun()) {
            this.clearTarget();
            return GrimCombatCoordinator.hasSilentSlot(this) ? this.cleanupIntent() : null;
        }
        this.target = this.selectTarget();
        if (this.target == null) {
            this.lookGate.invalidate();
            return GrimCombatCoordinator.hasSilentSlot(this) ? this.cleanupIntent() : null;
        }
        int desiredSlot = this.desiredWeaponSlot(this.target);
        if (this.needsSlotPreparation(desiredSlot)) {
            return this.slotIntent(desiredSlot);
        }
        if (this.thunderCooldownProgress() + 1.0E-4f < 1.0f) {
            this.lookGate.invalidate();
            return null;
        }
        class_243 aim = this.target.method_5829().method_1005();
        double[] rotation = PPTKillAura.rotationTo(aim);
        return this.attackIntent(this.target, desiredSlot, rotation[0], rotation[1]);
    }

    @Override
    public void suspendForItemUse() {
        this.restoreRotationInput();
        this.queuedRotation = null;
        this.lookGate.invalidate();
    }

    private GrimCombatCoordinator.Intent slotIntent(final int slot) {
        return new GrimCombatCoordinator.Intent(){

            @Override
            public GrimCombatCoordinator.Participant owner() {
                return PPTKillAura.this;
            }

            @Override
            public void execute() {
                PPTKillAura.this.prepareSlot(slot);
            }
        };
    }

    private GrimCombatCoordinator.Intent attackIntent(final class_1657 plannedTarget, final int slot, final double yaw, final double pitch) {
        return new GrimCombatCoordinator.Intent(){

            @Override
            public GrimCombatCoordinator.Participant owner() {
                return PPTKillAura.this;
            }

            @Override
            public void execute() {
                PPTKillAura.this.runAttack(plannedTarget, slot, yaw, pitch);
            }
        };
    }

    private GrimCombatCoordinator.Intent cleanupIntent() {
        return new GrimCombatCoordinator.Intent(){

            @Override
            public GrimCombatCoordinator.Participant owner() {
                return PPTKillAura.this;
            }

            @Override
            public void execute() {
                GrimCombatCoordinator.restoreSilent(PPTKillAura.this);
            }
        };
    }

    private void runAttack(class_1657 plannedTarget, int slot, double yaw, double pitch) {
        if (this.target != plannedTarget || !this.isValidTarget(plannedTarget) || this.needsSlotPreparation(slot) || this.thunderCooldownProgress() + 1.0E-4f < 1.0f) {
            this.lookGate.invalidate();
            return;
        }
        if (!this.holdAndGateTarget(plannedTarget, yaw, pitch)) {
            return;
        }
        if (!GrimCombatCoordinator.claimAction(this)) {
            return;
        }
        int previousSlot = this.applySwordSwap();
        this.mc.field_1761.method_2918((class_1657)this.mc.field_1724, (class_1297)plannedTarget);
        this.mc.field_1724.method_6104(class_1268.field_5808);
        this.restoreSwordSwap(previousSlot);
    }

    private int applySwordSwap() {
        if (!((Boolean)this.swap.get()).booleanValue() || this.weaponSwap.get() != WeaponSwapMode.None || this.mc.field_1724 == null) {
            return -1;
        }
        int selected = this.mc.field_1724.method_31548().method_67532();
        if (this.mc.field_1724.method_31548().method_5438(selected).method_31573(class_3489.field_42611)) {
            return -1;
        }
        int swordSlot = this.findSwordSlot();
        if (swordSlot < 0 || swordSlot == selected) {
            return -1;
        }
        return InvUtils.swap((int)swordSlot, (boolean)false) ? selected : -1;
    }

    private void restoreSwordSwap(int previousSlot) {
        if (previousSlot < 0) {
            return;
        }
        InvUtils.swap((int)previousSlot, (boolean)false);
    }

    private int findSwordSlot() {
        for (int slotIndex = 0; slotIndex < 9; ++slotIndex) {
            if (!this.mc.field_1724.method_31548().method_5438(slotIndex).method_31573(class_3489.field_42611)) continue;
            return slotIndex;
        }
        return -1;
    }

    private boolean canRun() {
        if (this.mc.field_1724 == null || this.mc.field_1687 == null || this.mc.field_1761 == null || this.mc.method_1562() == null || !this.mc.field_1724.method_5805() || this.mc.field_1724.method_68878() || this.mc.field_1724.method_7325() || this.mc.field_1724.method_5765() || this.mc.field_1724.method_6128() || this.mc.field_1724.method_31549().field_7479) {
            return false;
        }
        if (((Boolean)this.pauseOnUse.get()).booleanValue() && (this.mc.field_1724.method_6115() || this.mc.field_1755 == null && this.mc.field_1690.field_1904.method_1434())) {
            return false;
        }
        return (Boolean)this.pauseOnMine.get() == false || this.mc.field_1755 != null || !this.mc.field_1690.field_1886.method_1434();
    }

    private class_1657 selectTarget() {
        if (((Boolean)this.lockTarget.get()).booleanValue() && this.isValidTarget(this.target)) {
            return this.target;
        }
        ArrayList<class_1657> candidates = new ArrayList<class_1657>();
        for (class_1657 player : this.mc.field_1687.method_18456()) {
            if (!this.isValidTarget(player)) continue;
            candidates.add(player);
        }
        candidates.sort(this::compareTargets);
        return candidates.isEmpty() ? null : (class_1657)candidates.getFirst();
    }

    private boolean isValidTarget(class_1657 player) {
        class_238 box;
        if (player == null || player == this.mc.field_1724 || !player.method_5805() || player.method_31481() || player.method_68878() || player.method_7325() || !Friends.get().shouldAttack(player)) {
            return false;
        }
        if (player instanceof FakePlayerEntity) {
            FakePlayerEntity fakePlayer = (FakePlayerEntity)player;
            if (fakePlayer.noHit) {
                return false;
            }
        }
        if (!this.mc.field_1724.method_76729(box = player.method_5829(), 0.0)) {
            return false;
        }
        double range = this.effectiveRange();
        return PPTKillAura.squaredDistanceToBox(this.mc.field_1724.method_33571(), box) <= range * range;
    }

    private int compareTargets(class_1657 first, class_1657 second) {
        int comparison;
        switch (((TargetMode)((Object)this.targetMode.get())).ordinal()) {
            default: {
                throw new MatchException(null, null);
            }
            case 0: {
                int n = Float.compare(PPTKillAura.totalHealth(first), PPTKillAura.totalHealth(second));
                break;
            }
            case 1: {
                int n = Double.compare(this.targetDistance(first), this.targetDistance(second));
                break;
            }
            case 2: {
                int n = Double.compare(this.targetAngle(first), this.targetAngle(second));
                break;
            }
            case 3: {
                int n = Integer.compare(first.method_6096(), second.method_6096());
                break;
            }
            case 4: {
                int n = comparison = Integer.compare(second.method_6096(), first.method_6096());
            }
        }
        if (comparison != 0) {
            return comparison;
        }
        comparison = Double.compare(this.targetDistance(first), this.targetDistance(second));
        return comparison != 0 ? comparison : Integer.compare(first.method_5628(), second.method_5628());
    }

    private double targetDistance(class_1657 player) {
        return PPTKillAura.squaredDistanceToBox(this.mc.field_1724.method_33571(), player.method_5829());
    }

    private double targetAngle(class_1657 player) {
        float baseYaw;
        double[] rotation = PPTKillAura.rotationTo(player.method_5829().method_1005());
        float f = this.sentLookKnown ? this.sentYaw : (baseYaw = GrimCombatCoordinator.serverLookKnown() ? GrimCombatCoordinator.serverYaw() : this.mc.field_1724.method_36454());
        float basePitch = this.sentLookKnown ? this.sentPitch : (GrimCombatCoordinator.serverLookKnown() ? GrimCombatCoordinator.serverPitch() : this.mc.field_1724.method_36455());
        double yaw = class_3532.method_15338((double)(rotation[0] - (double)baseYaw));
        double pitch = rotation[1] - (double)basePitch;
        return yaw * yaw + pitch * pitch;
    }

    private int desiredWeaponSlot(class_1657 plannedTarget) {
        int selected;
        if (this.weaponSwap.get() == WeaponSwapMode.None) {
            return this.mc.field_1724.method_31548().method_67532();
        }
        int bestSlot = selected = this.mc.field_1724.method_31548().method_67532();
        float bestDamage = DamageUtils.getAttackDamage((class_1309)this.mc.field_1724, (class_1297)plannedTarget, (class_1799)this.mc.field_1724.method_31548().method_5438(selected));
        for (int slot = 0; slot < 9; ++slot) {
            class_1799 stack = this.mc.field_1724.method_31548().method_5438(slot);
            float damage = DamageUtils.getAttackDamage((class_1309)this.mc.field_1724, (class_1297)plannedTarget, (class_1799)stack);
            if (!(damage > bestDamage + 1.0E-4f)) continue;
            bestDamage = damage;
            bestSlot = slot;
        }
        return bestSlot;
    }

    private boolean needsSlotPreparation(int slot) {
        if (slot < 0 || slot > 8) {
            return true;
        }
        int selected = this.mc.field_1724.method_31548().method_67532();
        return switch (((WeaponSwapMode)((Object)this.weaponSwap.get())).ordinal()) {
            default -> throw new MatchException(null, null);
            case 0 -> {
                if (GrimCombatCoordinator.serverSlot() != selected) {
                    yield true;
                }
                yield false;
            }
            case 1 -> {
                if (selected != slot || GrimCombatCoordinator.serverSlot() != slot) {
                    yield true;
                }
                yield false;
            }
            case 2 -> GrimCombatCoordinator.serverSlot() != slot;
        };
    }

    private void prepareSlot(int slot) {
        if (slot < 0 || slot > 8 || this.mc.field_1724 == null) {
            return;
        }
        int selected = this.mc.field_1724.method_31548().method_67532();
        switch (((WeaponSwapMode)((Object)this.weaponSwap.get())).ordinal()) {
            case 0: {
                GrimCombatCoordinator.selectSilent(this, selected);
                break;
            }
            case 1: {
                if (selected != slot) {
                    InvUtils.swap((int)slot, (boolean)false);
                    break;
                }
                GrimCombatCoordinator.selectSilent(this, slot);
                break;
            }
            case 2: {
                GrimCombatCoordinator.selectSilent(this, slot);
            }
        }
        this.lookGate.invalidate();
    }

    private boolean holdAndGateTarget(class_1657 plannedTarget, double yaw, double pitch) {
        if (this.sentLookHitsTarget(plannedTarget)) {
            this.holdSentLook();
            this.lookGate.invalidate();
            return true;
        }
        if (!this.queueSteppedRotation(yaw, pitch)) {
            this.lookGate.invalidate();
            return false;
        }
        if (!this.lookGate.readyForEntity(plannedTarget.method_5628())) {
            return false;
        }
        boolean valid = this.sentLookHitsTarget(plannedTarget);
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
        double nextYaw = PPTCrystal.steppedAngle(currentYaw, targetYaw, (Double)this.yawStep.get());
        double nextPitch = class_3532.method_15350((double)(currentPitch + class_3532.method_15350((double)pitchDelta, (double)(-((Double)this.pitchStep.get()).doubleValue()), (double)((Double)this.pitchStep.get()))), (double)-90.0, (double)90.0);
        boolean finalRotation = Math.abs(yawDelta) <= (Double)this.yawStep.get() + 1.0E-4 && Math.abs(pitchDelta) <= (Double)this.pitchStep.get() + 1.0E-4;
        this.queuedRotation = new RotationIntent((float)nextYaw, (float)nextPitch);
        return finalRotation;
    }

    private void holdSentLook() {
        this.queuedRotation = new RotationIntent(this.sentYaw, this.sentPitch);
    }

    private boolean sentLookHitsTarget(class_1657 plannedTarget) {
        class_243 entityHit;
        if (!this.sentLookKnown || plannedTarget == null || this.mc.field_1724 == null || !this.isValidTarget(plannedTarget)) {
            return false;
        }
        class_243 eye = this.mc.field_1724.method_33571();
        double rayLength = this.effectiveRange();
        class_238 box = plannedTarget.method_5829();
        class_243 end = eye.method_1019(class_243.method_1030((float)this.sentPitch, (float)this.sentYaw).method_1021(rayLength));
        class_243 class_2432 = entityHit = box.method_1006(eye) ? eye : (class_243)box.method_992(eye, end).orElse(null);
        if (entityHit == null) {
            return false;
        }
        if (this.raycastMode.get() == RaycastMode.Grim) {
            return true;
        }
        class_3965 blockHit = this.mc.field_1687.method_17742(new class_3959(eye, end, class_3959.class_3960.field_17558, class_3959.class_242.field_1348, (class_1297)this.mc.field_1724));
        return blockHit.method_17783() == class_239.class_240.field_1333 || eye.method_1025(blockHit.method_17784()) + 1.0E-4 >= eye.method_1025(entityHit);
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

    private void clearTarget() {
        this.target = null;
        this.lookGate.invalidate();
        this.queuedRotation = null;
    }

    private void resetState() {
        this.restoreRotationInput();
        this.clearTarget();
        this.sentYaw = 0.0f;
        this.sentPitch = 0.0f;
        this.sentLookKnown = false;
    }

    private double effectiveRange() {
        return (Double)this.attackRange.get();
    }

    private float thunderCooldownProgress() {
        return this.mc.field_1724 == null ? 0.0f : this.mc.field_1724.method_7261(0.5f);
    }

    static int compareTargetValues(TargetMode mode, float firstHealth, float secondHealth, double firstDistance, double secondDistance, double firstAngle, double secondAngle, int firstArmor, int secondArmor) {
        return switch (mode.ordinal()) {
            default -> throw new MatchException(null, null);
            case 0 -> Float.compare(firstHealth, secondHealth);
            case 1 -> Double.compare(firstDistance, secondDistance);
            case 2 -> Double.compare(firstAngle, secondAngle);
            case 3 -> Integer.compare(firstArmor, secondArmor);
            case 4 -> Integer.compare(secondArmor, firstArmor);
        };
    }

    static double squaredDistanceToBox(class_243 point, class_238 box) {
        double x = Math.max(box.field_1323 - point.field_1352, Math.max(0.0, point.field_1352 - box.field_1320));
        double y = Math.max(box.field_1322 - point.field_1351, Math.max(0.0, point.field_1351 - box.field_1325));
        double z = Math.max(box.field_1321 - point.field_1350, Math.max(0.0, point.field_1350 - box.field_1324));
        return x * x + y * y + z * z;
    }

    private static double[] rotationTo(class_243 target) {
        class_746 player = class_310.method_1551().field_1724;
        class_243 eye = player.method_33571();
        double x = target.field_1352 - eye.field_1352;
        double y = target.field_1351 - eye.field_1351;
        double z = target.field_1350 - eye.field_1350;
        double horizontal = Math.sqrt(x * x + z * z);
        return new double[]{Math.toDegrees(Math.atan2(z, x)) - 90.0, -Math.toDegrees(Math.atan2(y, horizontal))};
    }

    private static float totalHealth(class_1657 player) {
        return player.method_6032() + player.method_6067();
    }

    private static class_241 movementFor(class_10185 input) {
        float sideways = (input.comp_3161() ? 1.0f : 0.0f) - (input.comp_3162() ? 1.0f : 0.0f);
        float forward = (input.comp_3159() ? 1.0f : 0.0f) - (input.comp_3160() ? 1.0f : 0.0f);
        return new class_241(sideways, forward).method_35581();
    }

    public String getInfoString() {
        return this.target == null ? null : this.target.method_5477().getString();
    }

    public static enum WeaponSwapMode {
        None,
        Pick,
        Silent;

    }

    public static enum RaycastMode {
        Grim,
        Visible;

    }

    public static enum TargetMode {
        LowestHealth,
        ClosestDistance,
        ClosestAngle,
        LowestArmor,
        HighestArmor;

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
            if (((PPTKillAura)PPTKillAura.this).mc.field_1724 != this.player || ((PPTKillAura)PPTKillAura.this).mc.field_1724.field_3913 != this) {
                return;
            }
            this.restoreYaw = this.player.method_36454();
            this.restorePitch = this.player.method_36455();
            class_10185 corrected = PPTCrystal.remapPlayerInput(original, originalMovement, this.restoreYaw, this.intent.yaw);
            this.setState(corrected, PPTKillAura.movementFor(corrected));
            this.player.method_36456(this.intent.yaw);
            this.player.method_36457(this.intent.pitch);
            this.applied = true;
        }

        private void restorePlayerRotation() {
            if (!this.applied || ((PPTKillAura)PPTKillAura.this).mc.field_1724 != this.player) {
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

    private record RotationIntent(float yaw, float pitch) {
    }
}


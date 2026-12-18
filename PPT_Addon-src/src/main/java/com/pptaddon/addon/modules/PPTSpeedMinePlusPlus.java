/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  meteordevelopment.meteorclient.events.entity.player.PlayerTickMovementEvent
 *  meteordevelopment.meteorclient.events.entity.player.SendMovementPacketsEvent$Post
 *  meteordevelopment.meteorclient.events.entity.player.StartBreakingBlockEvent
 *  meteordevelopment.meteorclient.events.packets.PacketEvent$Receive
 *  meteordevelopment.meteorclient.events.packets.PacketEvent$Sent
 *  meteordevelopment.meteorclient.events.render.Render3DEvent
 *  meteordevelopment.meteorclient.events.world.TickEvent$Pre
 *  meteordevelopment.meteorclient.renderer.ShapeMode
 *  meteordevelopment.meteorclient.settings.BoolSetting$Builder
 *  meteordevelopment.meteorclient.settings.ColorSetting$Builder
 *  meteordevelopment.meteorclient.settings.EnumSetting$Builder
 *  meteordevelopment.meteorclient.settings.IntSetting$Builder
 *  meteordevelopment.meteorclient.settings.Setting
 *  meteordevelopment.meteorclient.settings.SettingGroup
 *  meteordevelopment.meteorclient.utils.player.FindItemResult
 *  meteordevelopment.meteorclient.utils.player.InvUtils
 *  meteordevelopment.meteorclient.utils.render.color.Color
 *  meteordevelopment.meteorclient.utils.render.color.SettingColor
 *  meteordevelopment.meteorclient.utils.world.BlockUtils
 *  net.minecraft.class_10185
 *  net.minecraft.class_1268
 *  net.minecraft.class_1922
 *  net.minecraft.class_2338
 *  net.minecraft.class_2350
 *  net.minecraft.class_238
 *  net.minecraft.class_2382
 *  net.minecraft.class_241
 *  net.minecraft.class_243
 *  net.minecraft.class_2596
 *  net.minecraft.class_2626
 *  net.minecraft.class_2637
 *  net.minecraft.class_2680
 *  net.minecraft.class_2828
 *  net.minecraft.class_2846
 *  net.minecraft.class_2846$class_2847
 *  net.minecraft.class_3532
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
import com.pptaddon.addon.modules.PPTCrystal;
import com.pptaddon.addon.modules.PPTHandler;
import com.pptaddon.addon.modules.PPTModule;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.reflect.Method;
import java.util.ArrayDeque;
import java.util.concurrent.TimeUnit;
import meteordevelopment.meteorclient.events.entity.player.PlayerTickMovementEvent;
import meteordevelopment.meteorclient.events.entity.player.SendMovementPacketsEvent;
import meteordevelopment.meteorclient.events.entity.player.StartBreakingBlockEvent;
import meteordevelopment.meteorclient.events.packets.PacketEvent;
import meteordevelopment.meteorclient.events.render.Render3DEvent;
import meteordevelopment.meteorclient.events.world.TickEvent;
import meteordevelopment.meteorclient.renderer.ShapeMode;
import meteordevelopment.meteorclient.settings.BoolSetting;
import meteordevelopment.meteorclient.settings.ColorSetting;
import meteordevelopment.meteorclient.settings.EnumSetting;
import meteordevelopment.meteorclient.settings.IntSetting;
import meteordevelopment.meteorclient.settings.Setting;
import meteordevelopment.meteorclient.settings.SettingGroup;
import meteordevelopment.meteorclient.utils.player.FindItemResult;
import meteordevelopment.meteorclient.utils.player.InvUtils;
import meteordevelopment.meteorclient.utils.render.color.Color;
import meteordevelopment.meteorclient.utils.render.color.SettingColor;
import meteordevelopment.meteorclient.utils.world.BlockUtils;
import net.minecraft.class_10185;
import net.minecraft.class_1268;
import net.minecraft.class_1922;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_238;
import net.minecraft.class_2382;
import net.minecraft.class_241;
import net.minecraft.class_243;
import net.minecraft.class_2596;
import net.minecraft.class_2626;
import net.minecraft.class_2637;
import net.minecraft.class_2680;
import net.minecraft.class_2828;
import net.minecraft.class_2846;
import net.minecraft.class_3532;
import net.minecraft.class_3965;
import net.minecraft.class_636;
import net.minecraft.class_638;
import net.minecraft.class_7204;
import net.minecraft.class_744;
import net.minecraft.class_746;

public final class PPTSpeedMinePlusPlus
extends PPTModule
implements GrimCombatCoordinator.Participant {
    private static final int MINE_PRIORITY = 200;
    private static final int ACK_TIMEOUT_TICKS = 60;
    private static final int FADE_TICKS = 10;
    private static final long TICK_NANOS = TimeUnit.MILLISECONDS.toNanos(50L);
    private static final long START_INTERVAL_NANOS = TimeUnit.MILLISECONDS.toNanos(300L);
    private static final int MAX_RENDER_PULSES = 8;
    private static final MethodHandle SEQUENCED_PACKET_SENDER = PPTSpeedMinePlusPlus.findSequencedPacketSender();
    private final SettingGroup sgGeneral;
    private final SettingGroup sgRender;
    private final Setting<AutoSwapMode> autoSwap;
    private final Setting<Boolean> rebreak;
    private final Setting<Boolean> instantRebreak;
    private final Setting<Boolean> esp;
    private final Setting<ShapeMode> shapeMode;
    private final Setting<Boolean> fade;
    private final Setting<Integer> fadeTime;
    private final Setting<SettingColor> sideColor;
    private final Setting<SettingColor> lineColor;
    private final GrimLookGate lookGate;
    private class_2338 targetPos;
    private class_2350 targetFace;
    private class_2338 abortPos;
    private Phase phase;
    private int clientTick;
    private int actionTick;
    private boolean serverAirConfirmed;
    private long mineReadyAtNanos;
    private long nextStartAtNanos;
    private final ArrayDeque<RenderPulse> renderPulses;
    private RotationIntent queuedRotation;
    private MiningRotationInput rotationInput;
    private float sentYaw;
    private float sentPitch;
    private boolean sentLookKnown;

    public PPTSpeedMinePlusPlus() {
        super(PPTAddon.PPT_COMBAT, "speed-mine++", "Automatic Grim-safe packet mining with silent tool and look control.");
        this.sgGeneral = this.settings.getDefaultGroup();
        this.sgRender = this.settings.createGroup("ESP");
        this.autoSwap = this.sgGeneral.add((Setting)((EnumSetting.Builder)((EnumSetting.Builder)((EnumSetting.Builder)new EnumSetting.Builder().name("auto-swap")).description("Silent uses the fastest suitable hotbar tool on the server.")).defaultValue((Object)AutoSwapMode.Silent)).build());
        this.rebreak = this.sgGeneral.add((Setting)((BoolSetting.Builder)((BoolSetting.Builder)((BoolSetting.Builder)new BoolSetting.Builder().name("rebreak")).description("Automatically mines the target again after the server replaces it.")).defaultValue((Object)true)).build());
        this.instantRebreak = this.sgGeneral.add((Setting)((BoolSetting.Builder)((BoolSetting.Builder)((BoolSetting.Builder)((BoolSetting.Builder)new BoolSetting.Builder().name("instant-rebreak")).description("Sends STOP immediately when the server replaces the target. This can flag FastBreak.")).defaultValue((Object)true)).visible(() -> this.rebreak.get())).build());
        this.esp = this.sgRender.add((Setting)((BoolSetting.Builder)((BoolSetting.Builder)((BoolSetting.Builder)new BoolSetting.Builder().name("esp")).description("Renders the active mining target.")).defaultValue((Object)true)).build());
        this.shapeMode = this.sgRender.add((Setting)((EnumSetting.Builder)((EnumSetting.Builder)((EnumSetting.Builder)((EnumSetting.Builder)new EnumSetting.Builder().name("shape-mode")).description("Controls which parts of the target box are rendered.")).defaultValue((Object)ShapeMode.Both)).visible(() -> this.esp.get())).build());
        this.fade = this.sgRender.add((Setting)((BoolSetting.Builder)((BoolSetting.Builder)((BoolSetting.Builder)((BoolSetting.Builder)new BoolSetting.Builder().name("fade")).description("Fades completed target boxes instead of removing them immediately.")).defaultValue((Object)true)).visible(() -> this.esp.get())).build());
        this.fadeTime = this.sgRender.add((Setting)((IntSetting.Builder)((IntSetting.Builder)((IntSetting.Builder)((IntSetting.Builder)new IntSetting.Builder().name("fade-time")).description("Fade duration in ticks.")).defaultValue((Object)10)).range(1, 40).sliderRange(1, 20).visible(() -> (Boolean)this.esp.get() != false && (Boolean)this.fade.get() != false)).build());
        this.sideColor = this.sgRender.add((Setting)((ColorSetting.Builder)((ColorSetting.Builder)((ColorSetting.Builder)new ColorSetting.Builder().name("side-color")).description("Target box side color.")).defaultValue(new SettingColor(255, 0, 0, 32)).visible(() -> (Boolean)this.esp.get() != false && this.shapeMode.get() != ShapeMode.Lines)).build());
        this.lineColor = this.sgRender.add((Setting)((ColorSetting.Builder)((ColorSetting.Builder)((ColorSetting.Builder)new ColorSetting.Builder().name("line-color")).description("Target box outline color.")).defaultValue(new SettingColor(255, 0, 0, 193)).visible(() -> (Boolean)this.esp.get() != false && this.shapeMode.get() != ShapeMode.Sides)).build());
        this.lookGate = new GrimLookGate();
        this.phase = Phase.Idle;
        this.renderPulses = new ArrayDeque();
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
        this.abortOpenBreak();
        GrimCombatCoordinator.deactivate(this);
        this.resetState();
        super.onDeactivate();
    }

    @PPTHandler(priority=500)
    private void onStartBreakingBlock(StartBreakingBlockEvent event) {
        class_2350 requestedFace;
        if (!this.canTarget(event.blockPos)) {
            return;
        }
        event.cancel();
        class_2338 requested = event.blockPos.method_10062();
        class_2350 class_23502 = requestedFace = event.direction == null ? this.choosePlausibleFace(requested) : event.direction;
        if (requested.equals((Object)this.targetPos)) {
            if (this.phase == Phase.Armed && this.serverAirConfirmed && !this.mc.field_1687.method_8320(requested).method_26215()) {
                this.armReplacement(requested);
            }
            return;
        }
        this.queueAbortIfOpen();
        this.addFade(this.targetPos);
        this.targetPos = requested;
        this.targetFace = requestedFace == null ? class_2350.field_11033 : requestedFace;
        this.phase = Phase.NeedsStart;
        this.actionTick = this.clientTick;
        this.serverAirConfirmed = false;
        this.mineReadyAtNanos = 0L;
        this.lookGate.invalidate();
        this.queuedRotation = null;
    }

    @PPTHandler(priority=100)
    private void onTickPre(TickEvent.Pre event) {
        ++this.clientTick;
        if (this.mc.field_1724 == null || this.mc.field_1687 == null || this.mc.method_1562() == null) {
            this.resetState();
            return;
        }
        this.pruneRenderPulses();
        if (this.targetPos == null) {
            return;
        }
        if (!(((Boolean)this.rebreak.get()).booleanValue() || this.phase != Phase.Armed && this.phase != Phase.InstantRebreak)) {
            this.clearTarget(false);
            return;
        }
        if (!((Boolean)this.instantRebreak.get()).booleanValue() && this.phase == Phase.InstantRebreak) {
            this.phase = Phase.NeedsStart;
        }
        if (this.autoSwap.get() == AutoSwapMode.None && GrimCombatCoordinator.hasSilentSlot(this)) {
            GrimCombatCoordinator.restoreSilent(this);
        }
        if (!this.canKeepTarget(this.targetPos)) {
            this.clearTarget(true);
            return;
        }
        if (this.phase == Phase.AwaitingAir && this.clientTick - this.actionTick > 60) {
            this.clearTarget(false);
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
        if (this.rotationInput != null && this.rotationInput.applied) {
            GrimCombatCoordinator.observeOwnedLook(this, this.sentYaw, this.sentPitch);
        }
    }

    @PPTHandler(priority=-1000)
    private void onPacketReceive(PacketEvent.Receive event) {
        class_2596 class_25962 = event.packet;
        if (class_25962 instanceof class_2626) {
            class_2626 update = (class_2626)class_25962;
            this.observeServerBlock(update.method_11309(), update.method_11308());
        } else {
            class_25962 = event.packet;
            if (class_25962 instanceof class_2637) {
                class_2637 update = (class_2637)class_25962;
                update.method_30621(this::observeServerBlock);
            }
        }
    }

    @PPTHandler
    private void onRender3D(Render3DEvent event) {
        if (!((Boolean)this.esp.get()).booleanValue() || this.mc.field_1687 == null) {
            return;
        }
        class_2338 active = this.targetPos;
        if (active != null && !this.mc.field_1687.method_8320(active).method_26215()) {
            this.drawBox(event, active, 1.0);
        }
        if (!((Boolean)this.fade.get()).booleanValue()) {
            return;
        }
        for (RenderPulse pulse : this.renderPulses) {
            double alpha = this.fadeAlpha(pulse, event.tickDelta);
            if (alpha <= 0.0) continue;
            double progress = 1.0 - alpha;
            this.drawBox(event, new class_238(pulse.pos).method_1014(progress * 0.12), alpha);
        }
    }

    @Override
    public GrimCombatCoordinator.Intent prepareCombatIntent() {
        this.restoreRotationInput();
        this.queuedRotation = null;
        if (this.mc.field_1724 == null || this.mc.field_1687 == null || this.mc.field_1761 == null || this.mc.method_1562() == null) {
            return null;
        }
        if (this.abortPos != null) {
            class_2338 plannedPos = this.abortPos;
            return this.intent(() -> this.runAbort(plannedPos));
        }
        if (this.targetPos == null || this.isPaused()) {
            GrimCombatCoordinator.restoreSilent(this);
            this.lookGate.invalidate();
            return null;
        }
        class_2338 plannedPos = this.targetPos;
        class_2680 state = this.mc.field_1687.method_8320(plannedPos);
        if (state.method_26215()) {
            return null;
        }
        if (state.method_26214((class_1922)this.mc.field_1687, plannedPos) < 0.0f) {
            this.clearTarget(false);
            return null;
        }
        class_2350 plannedFace = this.choosePlausibleFace(plannedPos);
        if (plannedFace == null) {
            plannedFace = this.targetFace;
        }
        if (plannedFace == null) {
            plannedFace = class_2350.field_11033;
        }
        if (this.phase == Phase.NeedsStart) {
            if (System.nanoTime() < this.nextStartAtNanos) {
                return null;
            }
            class_2350 finalFace = plannedFace;
            return this.intent(() -> this.runStart(plannedPos, finalFace));
        }
        if (this.phase == Phase.InstantRebreak) {
            class_2350 finalFace = plannedFace;
            return this.intent(() -> this.runInstantRebreak(plannedPos, finalFace));
        }
        if (this.phase == Phase.Mining && System.nanoTime() >= this.mineReadyAtNanos) {
            class_2350 finalFace = plannedFace;
            return this.intent(() -> this.runFinish(plannedPos, finalFace));
        }
        return null;
    }

    @Override
    public void suspendForItemUse() {
        GrimCombatCoordinator.restoreSilent(this);
        this.restoreRotationInput();
        this.queuedRotation = null;
        this.lookGate.invalidate();
    }

    @Override
    public int combatPriority() {
        return 200;
    }

    private GrimCombatCoordinator.Intent intent(final Runnable action) {
        return new GrimCombatCoordinator.Intent(){

            @Override
            public GrimCombatCoordinator.Participant owner() {
                return PPTSpeedMinePlusPlus.this;
            }

            @Override
            public void execute() {
                action.run();
            }
        };
    }

    private void runStart(class_2338 plannedPos, class_2350 plannedFace) {
        if (this.phase != Phase.NeedsStart || !plannedPos.equals((Object)this.targetPos) || !this.canKeepTarget(plannedPos) || System.nanoTime() < this.nextStartAtNanos) {
            return;
        }
        class_2680 state = this.mc.field_1687.method_8320(plannedPos);
        if (state.method_26215() || state.method_26214((class_1922)this.mc.field_1687, plannedPos) < 0.0f) {
            return;
        }
        if (!this.holdAndGateBlock(plannedPos, plannedFace)) {
            return;
        }
        if (!GrimCombatCoordinator.claimAction(this)) {
            return;
        }
        int slot = this.toolSlot(state);
        double delta = BlockUtils.getBreakDelta((int)slot, (class_2680)state);
        if (delta <= 0.0 || !Double.isFinite(delta) || !this.sendMiningAction(class_2846.class_2847.field_12968, plannedPos, plannedFace, slot, this.autoSwap.get() == AutoSwapMode.Silent && delta < 1.0)) {
            return;
        }
        this.targetFace = plannedFace;
        this.actionTick = this.clientTick;
        this.serverAirConfirmed = false;
        if (delta >= 1.0) {
            this.mineReadyAtNanos = 0L;
            this.phase = Phase.AwaitingAir;
        } else {
            this.mineReadyAtNanos = System.nanoTime() + PPTSpeedMinePlusPlus.miningDurationNanos(delta);
            this.phase = Phase.Mining;
        }
    }

    private void runFinish(class_2338 plannedPos, class_2350 plannedFace) {
        if (this.phase != Phase.Mining || !plannedPos.equals((Object)this.targetPos) || !this.canKeepTarget(plannedPos) || System.nanoTime() < this.mineReadyAtNanos) {
            return;
        }
        class_2680 state = this.mc.field_1687.method_8320(plannedPos);
        if (state.method_26215() || state.method_26214((class_1922)this.mc.field_1687, plannedPos) < 0.0f) {
            return;
        }
        int slot = this.toolSlot(state);
        double delta = BlockUtils.getBreakDelta((int)slot, (class_2680)state);
        if (delta <= 0.0 || !Double.isFinite(delta)) {
            return;
        }
        if (!this.holdAndGateBlock(plannedPos, plannedFace)) {
            return;
        }
        if (!GrimCombatCoordinator.claimAction(this)) {
            return;
        }
        if (!this.sendMiningAction(class_2846.class_2847.field_12973, plannedPos, plannedFace, slot, false)) {
            return;
        }
        long now = System.nanoTime();
        this.nextStartAtNanos = Math.max(this.nextStartAtNanos, now + START_INTERVAL_NANOS);
        this.targetFace = plannedFace;
        this.serverAirConfirmed = false;
        this.mineReadyAtNanos = 0L;
        this.actionTick = this.clientTick;
        this.phase = Phase.AwaitingAir;
    }

    private void runInstantRebreak(class_2338 plannedPos, class_2350 plannedFace) {
        if (this.phase != Phase.InstantRebreak || !plannedPos.equals((Object)this.targetPos) || !this.canKeepTarget(plannedPos)) {
            return;
        }
        class_2680 state = this.mc.field_1687.method_8320(plannedPos);
        if (state.method_26215() || state.method_26214((class_1922)this.mc.field_1687, plannedPos) < 0.0f) {
            return;
        }
        int slot = this.toolSlot(state);
        if (!GrimCombatCoordinator.selectSilent(this, slot)) {
            return;
        }
        if (!this.holdAndGateBlock(plannedPos, plannedFace)) {
            return;
        }
        if (!GrimCombatCoordinator.claimAction(this)) {
            return;
        }
        if (!this.sendMiningAction(class_2846.class_2847.field_12973, plannedPos, plannedFace, slot, false)) {
            return;
        }
        this.targetFace = plannedFace;
        this.serverAirConfirmed = false;
        this.mineReadyAtNanos = 0L;
        this.actionTick = this.clientTick;
        this.phase = Phase.AwaitingAir;
    }

    private void runAbort(class_2338 plannedPos) {
        if (this.abortPos == null || !this.abortPos.equals((Object)plannedPos) || !GrimCombatCoordinator.claimAction(this)) {
            return;
        }
        this.mc.method_1562().method_52787((class_2596)new class_2846(class_2846.class_2847.field_12971, plannedPos, class_2350.field_11033));
        GrimCombatCoordinator.restoreSilent(this);
        if (plannedPos.equals((Object)this.abortPos)) {
            this.abortPos = null;
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private boolean sendMiningAction(class_2846.class_2847 action, class_2338 pos, class_2350 face, int slot, boolean keepSilentSlot) {
        if (!GrimCombatCoordinator.selectSilent(this, slot)) {
            return false;
        }
        boolean sent = false;
        try {
            this.mc.field_1724.method_6104(class_1268.field_5808);
            boolean bl = sent = this.sendSequencedAction(action, pos, face);
            return bl;
        }
        finally {
            if (!sent || !keepSilentSlot) {
                GrimCombatCoordinator.restoreSilent(this);
            }
        }
    }

    private boolean sendSequencedAction(class_2846.class_2847 action, class_2338 pos, class_2350 face) {
        if (SEQUENCED_PACKET_SENDER == null) {
            return false;
        }
        class_7204 creator = sequence -> new class_2846(action, pos, face == null ? class_2350.field_11033 : face, sequence);
        try {
            SEQUENCED_PACKET_SENDER.invoke(this.mc.field_1761, this.mc.field_1687, creator);
            return true;
        }
        catch (Throwable ignored) {
            return false;
        }
    }

    private void observeServerBlock(class_2338 pos, class_2680 state) {
        if (this.targetPos == null || pos == null || !this.targetPos.equals((Object)pos)) {
            return;
        }
        if (state.method_26215()) {
            GrimCombatCoordinator.restoreSilent(this);
            this.serverAirConfirmed = true;
            this.mineReadyAtNanos = 0L;
            this.addFade(pos);
            this.lookGate.invalidate();
            this.queuedRotation = null;
            if (!((Boolean)this.rebreak.get()).booleanValue()) {
                this.clearTarget(false);
                return;
            }
            this.phase = Phase.Armed;
            return;
        }
        if (!this.serverAirConfirmed || this.phase != Phase.Armed) {
            return;
        }
        if (state.method_26214((class_1922)this.mc.field_1687, pos) < 0.0f) {
            this.clearTarget(false);
            return;
        }
        this.armReplacement(pos);
    }

    private void armReplacement(class_2338 pos) {
        this.serverAirConfirmed = false;
        this.mineReadyAtNanos = 0L;
        this.actionTick = this.clientTick;
        class_2350 plausible = this.choosePlausibleFace(pos);
        if (plausible != null) {
            this.targetFace = plausible;
        }
        this.phase = (Boolean)this.instantRebreak.get() != false ? Phase.InstantRebreak : Phase.NeedsStart;
        this.lookGate.invalidate();
        this.queuedRotation = null;
    }

    private int toolSlot(class_2680 state) {
        int selected = this.mc.field_1724.method_31548().method_67532();
        if (this.autoSwap.get() == AutoSwapMode.None) {
            return selected;
        }
        FindItemResult fastest = InvUtils.findFastestTool((class_2680)state);
        return fastest.found() && fastest.slot() >= 0 && fastest.slot() < 9 ? fastest.slot() : selected;
    }

    private boolean canTarget(class_2338 pos) {
        return this.mc.field_1724 != null && this.mc.field_1687 != null && this.mc.field_1761 != null && this.mc.method_1562() != null && !this.mc.field_1724.method_68878() && !this.mc.field_1724.method_7325() && BlockUtils.canBreak((class_2338)pos, (class_2680)this.mc.field_1687.method_8320(pos)) && this.canKeepTarget(pos);
    }

    private boolean canKeepTarget(class_2338 pos) {
        return this.mc.field_1724 != null && this.mc.field_1687 != null && pos != null && this.mc.field_1724.method_56093(pos, 0.0);
    }

    private boolean isPaused() {
        return this.mc.field_1755 != null || this.mc.field_1724.method_6115() || this.mc.field_1690.field_1904.method_1434();
    }

    private class_2350 choosePlausibleFace(class_2338 pos) {
        return this.mc.field_1724 == null ? this.targetFace : PPTCrystal.choosePlausibleFace(pos, this.mc.field_1724.method_33571());
    }

    private boolean holdAndGateBlock(class_2338 pos, class_2350 face) {
        if (this.sentLookHitsBlock(pos)) {
            this.holdSentLook();
            this.lookGate.invalidate();
            return true;
        }
        this.queueRotation(pos);
        class_3965 hit = new class_3965(class_243.method_24953((class_2382)pos), face, pos, false);
        if (!this.lookGate.readyFor(hit)) {
            return false;
        }
        boolean valid = this.sentLookHitsBlock(pos);
        if (!valid) {
            this.lookGate.invalidate();
        }
        return valid;
    }

    private boolean sentLookHitsBlock(class_2338 pos) {
        return this.sentLookKnown && this.canKeepTarget(pos) && PPTCrystal.rayIntersectsBox(this.mc.field_1724.method_33571(), this.sentYaw, this.sentPitch, this.mc.field_1724.method_55754(), new class_238(pos));
    }

    private void queueRotation(class_2338 pos) {
        class_243 direction = class_243.method_24953((class_2382)pos).method_1020(this.mc.field_1724.method_33571());
        double horizontal = Math.sqrt(direction.field_1352 * direction.field_1352 + direction.field_1350 * direction.field_1350);
        float yaw = (float)(Math.toDegrees(Math.atan2(direction.field_1350, direction.field_1352)) - 90.0);
        float pitch = (float)(-Math.toDegrees(Math.atan2(direction.field_1351, horizontal)));
        this.queuedRotation = new RotationIntent(yaw, pitch);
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
        this.rotationInput = new MiningRotationInput(player.field_3913, player, intent);
        player.field_3913 = this.rotationInput;
    }

    private void restoreRotationInput() {
        MiningRotationInput input = this.rotationInput;
        if (input == null) {
            return;
        }
        input.restorePlayerRotation();
        if (this.mc.field_1724 == input.player && this.mc.field_1724.field_3913 == input) {
            this.mc.field_1724.field_3913 = input.delegate;
        }
        this.rotationInput = null;
    }

    private void queueAbortIfOpen() {
        if (this.targetPos == null || this.phase != Phase.Mining) {
            return;
        }
        this.abortPos = this.targetPos;
    }

    private void clearTarget(boolean abortOpen) {
        if (abortOpen) {
            this.queueAbortIfOpen();
        }
        this.addFade(this.targetPos);
        GrimCombatCoordinator.restoreSilent(this);
        this.restoreRotationInput();
        this.targetPos = null;
        this.targetFace = null;
        this.phase = Phase.Idle;
        this.actionTick = 0;
        this.serverAirConfirmed = false;
        this.mineReadyAtNanos = 0L;
        this.queuedRotation = null;
        this.lookGate.invalidate();
    }

    private void abortOpenBreak() {
        if (this.targetPos == null || this.phase != Phase.Mining || this.mc.method_1562() == null) {
            return;
        }
        this.mc.method_1562().method_52787((class_2596)new class_2846(class_2846.class_2847.field_12971, this.targetPos, class_2350.field_11033));
        GrimCombatCoordinator.restoreSilent(this);
    }

    private void drawBox(Render3DEvent event, class_2338 pos, double alpha) {
        this.drawBox(event, new class_238(pos), alpha);
    }

    private void drawBox(Render3DEvent event, class_238 box, double alpha) {
        event.renderer.box(box, PPTSpeedMinePlusPlus.colorWithAlpha((Color)this.sideColor.get(), alpha), PPTSpeedMinePlusPlus.colorWithAlpha((Color)this.lineColor.get(), alpha), (ShapeMode)this.shapeMode.get(), 0);
    }

    private void addFade(class_2338 pos) {
        if (!((Boolean)this.fade.get()).booleanValue() || pos == null) {
            return;
        }
        RenderPulse latest = this.renderPulses.peekLast();
        if (latest != null && latest.startedTick == this.clientTick && latest.pos.equals((Object)pos)) {
            return;
        }
        while (this.renderPulses.size() >= 8) {
            this.renderPulses.removeFirst();
        }
        this.renderPulses.addLast(new RenderPulse(pos.method_10062(), this.clientTick));
    }

    private void pruneRenderPulses() {
        if (!((Boolean)this.fade.get()).booleanValue()) {
            this.renderPulses.clear();
            return;
        }
        this.renderPulses.removeIf(pulse -> this.clientTick - pulse.startedTick > (Integer)this.fadeTime.get());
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

    static long miningDurationNanos(double breakDelta) {
        if (!(breakDelta > 0.0) || !Double.isFinite(breakDelta)) {
            return Long.MAX_VALUE;
        }
        double ticks = Math.ceil(1.0 / breakDelta) + 1.0;
        if (ticks >= 9.223372036854776E18 / (double)TICK_NANOS) {
            return Long.MAX_VALUE;
        }
        return Math.max(TICK_NANOS, (long)ticks * TICK_NANOS);
    }

    private void resetState() {
        this.restoreRotationInput();
        this.targetPos = null;
        this.targetFace = null;
        this.abortPos = null;
        this.phase = Phase.Idle;
        this.clientTick = 0;
        this.actionTick = 0;
        this.serverAirConfirmed = false;
        this.mineReadyAtNanos = 0L;
        this.nextStartAtNanos = 0L;
        this.renderPulses.clear();
        this.queuedRotation = null;
        this.sentYaw = 0.0f;
        this.sentPitch = 0.0f;
        this.sentLookKnown = false;
        this.lookGate.invalidate();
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

    private static class_241 movementFor(class_10185 input) {
        float sideways = (input.comp_3161() ? 1.0f : 0.0f) - (input.comp_3162() ? 1.0f : 0.0f);
        float forward = (input.comp_3159() ? 1.0f : 0.0f) - (input.comp_3160() ? 1.0f : 0.0f);
        return new class_241(sideways, forward).method_35581();
    }

    private static enum AutoSwapMode {
        None,
        Silent;

    }

    private static enum Phase {
        Idle,
        NeedsStart,
        Mining,
        AwaitingAir,
        Armed,
        InstantRebreak;

    }

    private record RotationIntent(float yaw, float pitch) {
    }

    private final class MiningRotationInput
    extends class_744 {
        private final class_744 delegate;
        private final class_746 player;
        private final RotationIntent intent;
        private boolean applied;
        private float restoreYaw;
        private float restorePitch;

        private MiningRotationInput(class_744 delegate, class_746 player, RotationIntent intent) {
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
            if (((PPTSpeedMinePlusPlus)PPTSpeedMinePlusPlus.this).mc.field_1724 != this.player || ((PPTSpeedMinePlusPlus)PPTSpeedMinePlusPlus.this).mc.field_1724.field_3913 != this) {
                return;
            }
            this.restoreYaw = this.player.method_36454();
            this.restorePitch = this.player.method_36455();
            class_10185 corrected = PPTCrystal.remapPlayerInput(original, originalMovement, this.restoreYaw, this.intent.yaw);
            this.setState(corrected, PPTSpeedMinePlusPlus.movementFor(corrected));
            this.player.method_36456(this.intent.yaw);
            this.player.method_36457(this.intent.pitch);
            this.applied = true;
        }

        private void restorePlayerRotation() {
            if (!this.applied || ((PPTSpeedMinePlusPlus)PPTSpeedMinePlusPlus.this).mc.field_1724 != this.player) {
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

    private record RenderPulse(class_2338 pos, int startedTick) {
    }
}


/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  meteordevelopment.meteorclient.MeteorClient
 *  meteordevelopment.meteorclient.events.entity.player.DoAttackEvent
 *  meteordevelopment.meteorclient.events.entity.player.DoItemUseEvent
 *  meteordevelopment.meteorclient.events.entity.player.SendMovementPacketsEvent$Post
 *  meteordevelopment.meteorclient.events.entity.player.StartBreakingBlockEvent
 *  meteordevelopment.meteorclient.events.game.GameJoinedEvent
 *  meteordevelopment.meteorclient.events.game.GameLeftEvent
 *  meteordevelopment.meteorclient.events.packets.PacketEvent$Receive
 *  meteordevelopment.meteorclient.events.packets.PacketEvent$Send
 *  meteordevelopment.meteorclient.events.packets.PacketEvent$Sent
 *  meteordevelopment.meteorclient.events.world.TickEvent$Pre
 *  meteordevelopment.orbit.listeners.IListener
 *  net.minecraft.class_10370
 *  net.minecraft.class_10371
 *  net.minecraft.class_2338
 *  net.minecraft.class_2350
 *  net.minecraft.class_2596
 *  net.minecraft.class_2735
 *  net.minecraft.class_2799
 *  net.minecraft.class_2813
 *  net.minecraft.class_2824
 *  net.minecraft.class_2828
 *  net.minecraft.class_2846
 *  net.minecraft.class_2846$class_2847
 *  net.minecraft.class_2848
 *  net.minecraft.class_2868
 *  net.minecraft.class_2879
 *  net.minecraft.class_2885
 *  net.minecraft.class_2886
 *  net.minecraft.class_310
 *  net.minecraft.class_9836
 */
package com.pptaddon.addon.modules;

import com.pptaddon.addon.modules.PPTAutoTotemV2;
import java.util.ArrayList;
import java.util.List;
import meteordevelopment.meteorclient.MeteorClient;
import meteordevelopment.meteorclient.events.entity.player.DoAttackEvent;
import meteordevelopment.meteorclient.events.entity.player.DoItemUseEvent;
import meteordevelopment.meteorclient.events.entity.player.SendMovementPacketsEvent;
import meteordevelopment.meteorclient.events.entity.player.StartBreakingBlockEvent;
import meteordevelopment.meteorclient.events.game.GameJoinedEvent;
import meteordevelopment.meteorclient.events.game.GameLeftEvent;
import meteordevelopment.meteorclient.events.packets.PacketEvent;
import meteordevelopment.meteorclient.events.world.TickEvent;
import meteordevelopment.orbit.listeners.IListener;
import net.minecraft.class_10370;
import net.minecraft.class_10371;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_2596;
import net.minecraft.class_2735;
import net.minecraft.class_2799;
import net.minecraft.class_2813;
import net.minecraft.class_2824;
import net.minecraft.class_2828;
import net.minecraft.class_2846;
import net.minecraft.class_2848;
import net.minecraft.class_2868;
import net.minecraft.class_2879;
import net.minecraft.class_2885;
import net.minecraft.class_2886;
import net.minecraft.class_310;
import net.minecraft.class_9836;

public final class GrimCombatCoordinator {
    private static final int FIRST_PRIORITY = 1000000;
    private static final int LAST_PRIORITY = -1000000;
    private static final int EVENT_TICK_PRE_EARLY = 0;
    private static final int EVENT_TICK_PRE_LATE = 1;
    private static final int EVENT_PACKET_SEND = 2;
    private static final int EVENT_PACKET_SENT = 3;
    private static final int EVENT_PACKET_RECEIVE = 4;
    private static final int EVENT_MOVEMENT_POST = 5;
    private static final int EVENT_ATTACK = 6;
    private static final int EVENT_USE = 7;
    private static final int EVENT_BREAK = 8;
    private static final int EVENT_JOIN = 9;
    private static final int EVENT_LEFT = 10;
    private static final GrimCombatCoordinator INSTANCE = new GrimCombatCoordinator();
    private final class_310 mc = class_310.method_1551();
    private final List<Participant> activeParticipants = new ArrayList<Participant>(2);
    private final IListener[] listeners = new IListener[]{new CoordinatorListener(TickEvent.Pre.class, 1000000, 0), new CoordinatorListener(TickEvent.Pre.class, -1000000, 1), new CoordinatorListener(PacketEvent.Send.class, 1000000, 2), new CoordinatorListener(PacketEvent.Sent.class, -1000000, 3), new CoordinatorListener(PacketEvent.Receive.class, -1000000, 4), new CoordinatorListener(SendMovementPacketsEvent.Post.class, -1000000, 5), new CoordinatorListener(DoAttackEvent.class, 1000000, 6), new CoordinatorListener(DoItemUseEvent.class, 1000000, 7), new CoordinatorListener(StartBreakingBlockEvent.class, 1000000, 8), new CoordinatorListener(GameJoinedEvent.class, 1000000, 9), new CoordinatorListener(GameLeftEvent.class, 1000000, 10)};
    private boolean installed;
    private Participant preferredParticipant;
    private Participant executingParticipant;
    private Participant silentSlotOwner;
    private Participant lookOwner;
    private boolean managedSlotSend;
    private boolean ownsSilentSlot;
    private boolean pendingSlotRestore;
    private boolean pendingLookRestore;
    private boolean allowPendingItemUse;
    private boolean actionTakenThisEpoch;
    private boolean externalEpochReserved;
    private boolean packetWindowClean;
    private volatile boolean emergencyOffhandCorrectionPending;
    private volatile long emergencyOffhandCorrectionToken;
    private class_2846 managedOffhandSwapPacket;
    private boolean managedOffhandSwapSent;
    private int emergencyRestoreSlot = -1;
    private boolean forceNextAction;
    private int serverSlot = -1;
    private int lastSentSlot = -1;
    private float serverYaw;
    private float serverPitch;
    private boolean serverLookKnown;

    private GrimCombatCoordinator() {
    }

    public static void install() {
        INSTANCE.installListeners();
    }

    static void activate(Participant participant) {
        INSTANCE.activateParticipant(participant);
    }

    static void deactivate(Participant participant) {
        INSTANCE.deactivateParticipant(participant);
    }

    static boolean selectSilent(Participant participant, int slot) {
        return INSTANCE.selectSilentSlot(participant, slot);
    }

    static void restoreSilent(Participant participant) {
        INSTANCE.restoreSilentSlot(participant);
    }

    static boolean hasSilentSlot(Participant participant) {
        return GrimCombatCoordinator.INSTANCE.silentSlotOwner == participant && GrimCombatCoordinator.INSTANCE.ownsSilentSlot;
    }

    static void observeOwnedLook(Participant participant, float yaw, float pitch) {
        INSTANCE.observeParticipantLook(participant, yaw, pitch);
    }

    static boolean claimAction(Participant participant) {
        return GrimCombatCoordinator.INSTANCE.executingParticipant == participant && GrimCombatCoordinator.INSTANCE.activeParticipants.contains(participant) && !GrimCombatCoordinator.INSTANCE.actionTakenThisEpoch && !INSTANCE.participantInteractionBlocked(participant);
    }

    static float serverYaw() {
        return GrimCombatCoordinator.INSTANCE.serverYaw;
    }

    static float serverPitch() {
        return GrimCombatCoordinator.INSTANCE.serverPitch;
    }

    static boolean serverLookKnown() {
        return GrimCombatCoordinator.INSTANCE.serverLookKnown;
    }

    static int serverSlot() {
        return GrimCombatCoordinator.INSTANCE.serverSlot;
    }

    static boolean externalActionAvailable() {
        return !GrimCombatCoordinator.INSTANCE.actionTakenThisEpoch && !INSTANCE.interactionBlocked() && GrimCombatCoordinator.INSTANCE.executingParticipant == null;
    }

    static boolean cleanInventoryWindowAvailable() {
        return GrimCombatCoordinator.INSTANCE.packetWindowClean;
    }

    static void reserveExternalEpoch() {
        if (GrimCombatCoordinator.externalActionAvailable()) {
            GrimCombatCoordinator.INSTANCE.externalEpochReserved = true;
        }
    }

    static boolean claimCleanExternalInventoryEpoch() {
        return INSTANCE.claimCleanExternalInventoryEpochInternal();
    }

    static void releaseCleanExternalInventoryEpoch() {
        GrimCombatCoordinator.INSTANCE.externalEpochReserved = false;
    }

    static boolean swapHotbarItemToOffhand(int hotbarSlot, long token) {
        return INSTANCE.swapHotbarItemToOffhandInternal(hotbarSlot, token);
    }

    static void finishEmergencyOffhandCorrection(long token) {
        if (token <= 0L || GrimCombatCoordinator.INSTANCE.emergencyOffhandCorrectionToken != token) {
            return;
        }
        GrimCombatCoordinator.INSTANCE.emergencyOffhandCorrectionPending = false;
        GrimCombatCoordinator.INSTANCE.emergencyOffhandCorrectionToken = 0L;
    }

    static boolean emergencyOffhandCorrectionPending() {
        return GrimCombatCoordinator.INSTANCE.emergencyOffhandCorrectionPending || GrimCombatCoordinator.INSTANCE.emergencyRestoreSlot >= 0;
    }

    static void forceAllowNextAction() {
        GrimCombatCoordinator.INSTANCE.forceNextAction = true;
    }

    private void installListeners() {
        if (this.installed) {
            return;
        }
        this.installed = true;
        this.initializeConnectionState();
        for (IListener listener : this.listeners) {
            MeteorClient.EVENT_BUS.subscribe(listener);
        }
    }

    private void activateParticipant(Participant participant) {
        if (participant == null || this.activeParticipants.contains(participant)) {
            return;
        }
        this.activeParticipants.add(participant);
        if (this.preferredParticipant == null || participant.combatPriority() > this.preferredParticipant.combatPriority()) {
            this.preferredParticipant = participant;
        }
        this.initializeSlotIfUnknown();
    }

    private void deactivateParticipant(Participant participant) {
        if (participant == null) {
            return;
        }
        this.activeParticipants.remove(participant);
        participant.suspendForItemUse();
        if (this.silentSlotOwner == participant && this.ownsSilentSlot) {
            this.pendingSlotRestore = true;
        }
        if (this.lookOwner == participant && this.serverLookKnown && this.mc.field_1724 != null && !GrimCombatCoordinator.sameLook(this.serverYaw, this.serverPitch, this.mc.field_1724.method_36454(), this.mc.field_1724.method_36455())) {
            this.pendingLookRestore = true;
        }
        if (this.preferredParticipant == participant) {
            this.preferredParticipant = this.highestPriorityParticipant();
        }
        if (this.executingParticipant == participant) {
            this.executingParticipant = null;
        }
        this.finishCleanupIfReady();
    }

    private void onTickPreEarly() {
        int restoreSlot;
        if (this.mc.field_1724 == null || this.mc.method_1562() == null) {
            this.resetConnectionState();
            return;
        }
        this.initializeSlotIfUnknown();
        if (this.emergencyRestoreSlot >= 0 && (this.serverSlot == (restoreSlot = this.emergencyRestoreSlot) || this.sendManagedSlot(restoreSlot))) {
            this.emergencyRestoreSlot = -1;
        }
        if (this.pendingSlotRestore) {
            this.restoreOwnedSilentSlot();
        }
        if (this.pendingLookRestore && this.serverLookKnown && GrimCombatCoordinator.sameLook(this.serverYaw, this.serverPitch, this.mc.field_1724.method_36454(), this.mc.field_1724.method_36455())) {
            this.pendingLookRestore = false;
            this.lookOwner = null;
        }
        this.finishCleanupIfReady();
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private void onTickPreLate() {
        if (this.cleanupInteractionBlocked() || this.actionTakenThisEpoch || this.externalEpochReserved || this.mc.field_1724 == null || this.mc.field_1687 == null || this.activeParticipants.isEmpty()) {
            return;
        }
        ArrayList<Intent> intents = new ArrayList<Intent>(this.activeParticipants.size());
        for (Participant participant : List.copyOf(this.activeParticipants)) {
            if (this.participantInteractionBlocked(participant)) continue;
            try {
                Intent intent = participant.prepareCombatIntent();
                if (intent == null || intent.owner() != participant) continue;
                intents.add(intent);
            }
            catch (Throwable throwable) {
                throwable.printStackTrace();
            }
        }
        if (intents.isEmpty()) {
            return;
        }
        Intent selected = null;
        if (this.preferredParticipant != null) {
            for (Intent intent : intents) {
                if (intent.owner() != this.preferredParticipant) continue;
                selected = intent;
                break;
            }
        }
        if (selected == null) {
            selected = (Intent)intents.getFirst();
            for (Intent intent : intents) {
                if (intent.owner().combatPriority() <= selected.owner().combatPriority()) continue;
                selected = intent;
            }
        }
        this.executingParticipant = selected.owner();
        try {
            selected.execute();
        }
        catch (Throwable throwable) {
            throwable.printStackTrace();
        }
        finally {
            this.executingParticipant = null;
        }
    }

    private boolean selectSilentSlot(Participant participant, int slot) {
        if (this.executingParticipant != participant || !this.activeParticipants.contains(participant) || slot < 0 || slot > 8 || this.mc.field_1724 == null || this.mc.method_1562() == null) {
            return false;
        }
        this.initializeSlotIfUnknown();
        int visibleSlot = this.mc.field_1724.method_31548().method_67532();
        if (this.serverSlot != slot && !this.sendManagedSlot(slot)) {
            return false;
        }
        this.silentSlotOwner = participant;
        this.ownsSilentSlot = slot != visibleSlot;
        return this.serverSlot == slot;
    }

    private void restoreSilentSlot(Participant participant) {
        if (this.silentSlotOwner != participant || !this.ownsSilentSlot) {
            return;
        }
        this.restoreOwnedSilentSlot();
    }

    private void restoreOwnedSilentSlot() {
        if (!this.ownsSilentSlot || this.mc.field_1724 == null || this.mc.method_1562() == null) {
            return;
        }
        int visibleSlot = this.mc.field_1724.method_31548().method_67532();
        if (this.serverSlot == visibleSlot || this.sendManagedSlot(visibleSlot)) {
            this.ownsSilentSlot = false;
            this.silentSlotOwner = null;
            this.pendingSlotRestore = false;
            this.finishCleanupIfReady();
        }
    }

    private void observeParticipantLook(Participant participant, float yaw, float pitch) {
        if (!this.activeParticipants.contains(participant)) {
            return;
        }
        this.serverYaw = yaw;
        this.serverPitch = pitch;
        this.serverLookKnown = true;
        this.lookOwner = participant;
    }

    private void onPacketSend(PacketEvent.Send event) {
        boolean blocked;
        if ((this.emergencyOffhandCorrectionPending || this.emergencyRestoreSlot >= 0) && GrimCombatCoordinator.isEmergencyBlockedPacket(event.packet) && !this.emergencyCombatPacketAllowed()) {
            event.setCancelled(true);
            return;
        }
        if (event.packet instanceof class_2886 && this.allowPendingItemUse) {
            this.allowPendingItemUse = false;
            return;
        }
        if (!GrimCombatCoordinator.isTargetedInteraction(event.packet)) {
            return;
        }
        boolean bl = blocked = this.executingParticipant == null ? this.interactionBlocked() : this.participantInteractionBlocked(this.executingParticipant);
        if (blocked || this.actionTakenThisEpoch) {
            if (this.forceNextAction) {
                this.forceNextAction = false;
            } else {
                event.setCancelled(true);
            }
        }
    }

    private void onPacketSent(PacketEvent.Sent event) {
        if (event.packet == this.managedOffhandSwapPacket) {
            this.managedOffhandSwapSent = true;
            return;
        }
        class_2596 class_25962 = event.packet;
        if (class_25962 instanceof class_2868) {
            class_2868 packet = (class_2868)class_25962;
            this.serverSlot = packet.method_12442();
            this.lastSentSlot = packet.method_12442();
            if (!this.managedSlotSend) {
                this.ownsSilentSlot = false;
                this.silentSlotOwner = null;
                this.pendingSlotRestore = false;
                this.finishCleanupIfReady();
            }
            return;
        }
        if (event.packet instanceof class_9836) {
            this.actionTakenThisEpoch = false;
            this.externalEpochReserved = false;
            this.packetWindowClean = true;
            PPTAutoTotemV2.tryQueuedDirectSwapAfterClientTickEnd();
            return;
        }
        if (GrimCombatCoordinator.isPacketOrderConflict(event.packet)) {
            this.packetWindowClean = false;
        }
        if (event.packet instanceof class_2824) {
            this.markActionSent();
            return;
        }
        if (event.packet instanceof class_2885 || event.packet instanceof class_2886 || GrimCombatCoordinator.isTargetedPlayerAction(event.packet)) {
            this.markActionSent();
            return;
        }
        class_25962 = event.packet;
        if (!(class_25962 instanceof class_2828)) {
            return;
        }
        class_2828 packet = (class_2828)class_25962;
        this.packetWindowClean = false;
        if (packet.method_36172()) {
            this.serverYaw = packet.method_12271(this.serverYaw);
            this.serverPitch = packet.method_12270(this.serverPitch);
            this.serverLookKnown = true;
        }
    }

    private void markActionSent() {
        this.actionTakenThisEpoch = true;
        Participant actionOwner = this.executingParticipant;
        if (actionOwner != null) {
            this.preferredParticipant = this.nextParticipant(actionOwner);
        }
    }

    private void onPacketReceive(PacketEvent.Receive event) {
        class_2596 class_25962 = event.packet;
        if (!(class_25962 instanceof class_2735)) {
            return;
        }
        class_2735 packet = (class_2735)class_25962;
        final int slot = packet.comp_3325();
        this.mc.execute(new Runnable(){

            @Override
            public void run() {
                GrimCombatCoordinator.this.observeServerSlot(slot);
            }
        });
    }

    private void observeServerSlot(int slot) {
        this.serverSlot = slot;
        if (slot == this.emergencyRestoreSlot) {
            this.emergencyRestoreSlot = -1;
        }
        this.ownsSilentSlot = false;
        this.silentSlotOwner = null;
        this.pendingSlotRestore = false;
        this.finishCleanupIfReady();
    }

    private void onMovementPacketsPost() {
        if (!this.pendingLookRestore || this.mc.field_1724 == null || !this.serverLookKnown) {
            return;
        }
        if (!GrimCombatCoordinator.sameLook(this.serverYaw, this.serverPitch, this.mc.field_1724.method_36454(), this.mc.field_1724.method_36455())) {
            return;
        }
        this.pendingLookRestore = false;
        this.lookOwner = null;
        this.allowPendingItemUse = false;
        this.finishCleanupIfReady();
    }

    private void cancelAttack(DoAttackEvent event) {
        if (this.interactionBlocked() || this.actionTakenThisEpoch) {
            event.setCancelled(true);
        }
    }

    private void cancelUse(DoItemUseEvent event) {
        if (this.interactionBlocked() || this.actionTakenThisEpoch) {
            event.setCancelled(true);
            return;
        }
        if (this.activeParticipants.isEmpty()) {
            return;
        }
        boolean lookMismatch = this.lookDiffersFromCamera();
        if (!this.ownsSilentSlot && !lookMismatch) {
            return;
        }
        for (Participant participant : List.copyOf(this.activeParticipants)) {
            participant.suspendForItemUse();
        }
        if (this.ownsSilentSlot) {
            this.pendingSlotRestore = true;
            if (lookMismatch) {
                this.pendingLookRestore = true;
            }
            event.setCancelled(true);
            return;
        }
        this.pendingLookRestore = true;
        this.allowPendingItemUse = true;
    }

    private void cancelBreak(StartBreakingBlockEvent event) {
        if (this.interactionBlocked() || this.actionTakenThisEpoch) {
            event.setCancelled(true);
        }
    }

    private boolean sendManagedSlot(int slot) {
        int bridge;
        if (slot < 0 || slot > 8 || this.mc.method_1562() == null) {
            return false;
        }
        if (this.serverSlot == slot) {
            return true;
        }
        if (!(this.lastSentSlot != slot || this.sendOneSlot(bridge = GrimCombatCoordinator.bridgeSlot(slot)) && this.serverSlot == bridge)) {
            return false;
        }
        return this.sendOneSlot(slot) && this.serverSlot == slot;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private boolean swapHotbarItemToOffhandInternal(int hotbarSlot, long token) {
        class_2846 swap;
        if (hotbarSlot < 0 || hotbarSlot > 8 || token <= 0L || this.mc.field_1724 == null || this.mc.method_1562() == null || !this.packetWindowClean || this.emergencyOffhandCorrectionPending || this.emergencyRestoreSlot >= 0 || this.externalEpochReserved || !GrimCombatCoordinator.externalActionAvailable()) {
            return false;
        }
        this.initializeSlotIfUnknown();
        int restoreSlot = this.serverSlot;
        if (restoreSlot < 0 || restoreSlot > 8) {
            return false;
        }
        this.externalEpochReserved = true;
        if (this.serverSlot != hotbarSlot && !this.sendManagedSlot(hotbarSlot)) {
            this.actionTakenThisEpoch = true;
            if (this.serverSlot != restoreSlot && !this.sendManagedSlot(restoreSlot)) {
                this.emergencyRestoreSlot = restoreSlot;
            }
            return false;
        }
        this.managedOffhandSwapPacket = swap = new class_2846(class_2846.class_2847.field_12969, class_2338.field_10980, class_2350.field_11033);
        this.managedOffhandSwapSent = false;
        try {
            this.mc.method_1562().method_52787((class_2596)swap);
        }
        finally {
            this.managedOffhandSwapPacket = null;
        }
        if (!this.managedOffhandSwapSent) {
            this.actionTakenThisEpoch = true;
            if (this.serverSlot != restoreSlot && !this.sendManagedSlot(restoreSlot)) {
                this.emergencyRestoreSlot = restoreSlot;
            }
            return false;
        }
        this.emergencyOffhandCorrectionPending = true;
        this.emergencyOffhandCorrectionToken = token;
        if (this.serverSlot != restoreSlot && !this.sendManagedSlot(restoreSlot)) {
            this.emergencyRestoreSlot = restoreSlot;
        } else {
            this.externalEpochReserved = false;
        }
        return true;
    }

    private boolean claimCleanExternalInventoryEpochInternal() {
        if (!this.packetWindowClean || this.externalEpochReserved || !GrimCombatCoordinator.externalActionAvailable()) {
            return false;
        }
        this.externalEpochReserved = true;
        return true;
    }

    private boolean sendOneSlot(int slot) {
        if (slot < 0 || slot > 8 || slot == this.lastSentSlot || this.mc.method_1562() == null) {
            return false;
        }
        this.managedSlotSend = true;
        try {
            this.mc.method_1562().method_52787((class_2596)new class_2868(slot));
        }
        finally {
            this.managedSlotSend = false;
        }
        return this.serverSlot == slot;
    }

    private void initializeConnectionState() {
        this.resetConnectionState();
        this.initializeSlotIfUnknown();
        if (this.mc.field_1724 != null) {
            this.serverYaw = this.mc.field_1724.method_36454();
            this.serverPitch = this.mc.field_1724.method_36455();
            this.serverLookKnown = true;
        }
    }

    private void initializeSlotIfUnknown() {
        if (this.serverSlot >= 0 || this.mc.field_1724 == null) {
            return;
        }
        this.lastSentSlot = this.serverSlot = this.mc.field_1724.method_31548().method_67532();
    }

    private void resetConnectionState() {
        this.preferredParticipant = this.highestPriorityParticipant();
        this.executingParticipant = null;
        this.silentSlotOwner = null;
        this.lookOwner = null;
        this.managedSlotSend = false;
        this.ownsSilentSlot = false;
        this.pendingSlotRestore = false;
        this.pendingLookRestore = false;
        this.allowPendingItemUse = false;
        this.actionTakenThisEpoch = false;
        this.externalEpochReserved = false;
        this.packetWindowClean = false;
        this.emergencyOffhandCorrectionPending = false;
        this.emergencyOffhandCorrectionToken = 0L;
        this.managedOffhandSwapPacket = null;
        this.managedOffhandSwapSent = false;
        this.forceNextAction = false;
        this.emergencyRestoreSlot = -1;
        this.serverSlot = -1;
        this.lastSentSlot = -1;
        this.serverYaw = 0.0f;
        this.serverPitch = 0.0f;
        this.serverLookKnown = false;
    }

    private Participant highestPriorityParticipant() {
        Participant best = null;
        for (Participant participant : this.activeParticipants) {
            if (best != null && participant.combatPriority() <= best.combatPriority()) continue;
            best = participant;
        }
        return best;
    }

    private Participant nextParticipant(Participant owner) {
        Participant best = null;
        for (Participant participant : this.activeParticipants) {
            if (participant == owner || best != null && participant.combatPriority() <= best.combatPriority()) continue;
            best = participant;
        }
        return best == null && this.activeParticipants.contains(owner) ? owner : best;
    }

    private boolean interactionBlocked() {
        return this.pendingSlotRestore || this.pendingLookRestore || this.emergencyOffhandCorrectionPending || this.emergencyRestoreSlot >= 0;
    }

    private boolean cleanupInteractionBlocked() {
        return this.pendingSlotRestore || this.pendingLookRestore || this.emergencyRestoreSlot >= 0;
    }

    private boolean participantInteractionBlocked(Participant participant) {
        return this.cleanupInteractionBlocked() || this.emergencyOffhandCorrectionPending && (participant == null || !participant.canFollowEmergencyOffhandSwap());
    }

    private boolean emergencyCombatPacketAllowed() {
        return this.emergencyOffhandCorrectionPending && this.emergencyRestoreSlot < 0 && this.executingParticipant != null && this.executingParticipant.canFollowEmergencyOffhandSwap();
    }

    private boolean lookDiffersFromCamera() {
        return this.mc.field_1724 != null && this.serverLookKnown && !GrimCombatCoordinator.sameLook(this.serverYaw, this.serverPitch, this.mc.field_1724.method_36454(), this.mc.field_1724.method_36455());
    }

    private void finishCleanupIfReady() {
        if (this.pendingSlotRestore || this.pendingLookRestore) {
            return;
        }
        if (!this.ownsSilentSlot) {
            this.silentSlotOwner = null;
        }
        if (this.lookOwner != null && !this.activeParticipants.contains(this.lookOwner)) {
            this.lookOwner = null;
        }
    }

    static int bridgeSlot(int desiredSlot) {
        return (desiredSlot + 1) % 9;
    }

    static boolean sameLook(float firstYaw, float firstPitch, float secondYaw, float secondPitch) {
        return Float.compare(firstYaw, secondYaw) == 0 && Float.compare(firstPitch, secondPitch) == 0;
    }

    private static boolean isTargetedInteraction(Object packet) {
        return packet instanceof class_2886 || packet instanceof class_2885 || packet instanceof class_2824 || GrimCombatCoordinator.isTargetedPlayerAction(packet);
    }

    private static boolean isTargetedPlayerAction(Object packet) {
        if (!(packet instanceof class_2846)) {
            return false;
        }
        class_2846 action = (class_2846)packet;
        return action.method_12363() == class_2846.class_2847.field_12968 || action.method_12363() == class_2846.class_2847.field_12973 || action.method_12363() == class_2846.class_2847.field_12971 || action.method_12363() == class_2846.class_2847.field_63165 || action.method_12363() == class_2846.class_2847.field_12969;
    }

    private static boolean isEmergencyBlockedPacket(Object packet) {
        return packet instanceof class_2886 || packet instanceof class_2885 || packet instanceof class_2824 || packet instanceof class_2846 || packet instanceof class_10370 || packet instanceof class_10371 || packet instanceof class_2879;
    }

    private static boolean isPacketOrderConflict(Object packet) {
        return packet instanceof class_2886 || packet instanceof class_2885 || packet instanceof class_2824 || packet instanceof class_2846 || packet instanceof class_2813 || packet instanceof class_10370 || packet instanceof class_10371 || packet instanceof class_2848 || packet instanceof class_2799;
    }

    private void dispatch(int eventKind, Object event) {
        switch (eventKind) {
            case 0: {
                this.onTickPreEarly();
                break;
            }
            case 1: {
                this.onTickPreLate();
                break;
            }
            case 2: {
                this.onPacketSend((PacketEvent.Send)event);
                break;
            }
            case 3: {
                this.onPacketSent((PacketEvent.Sent)event);
                break;
            }
            case 4: {
                this.onPacketReceive((PacketEvent.Receive)event);
                break;
            }
            case 5: {
                this.onMovementPacketsPost();
                break;
            }
            case 6: {
                this.cancelAttack((DoAttackEvent)event);
                break;
            }
            case 7: {
                this.cancelUse((DoItemUseEvent)event);
                break;
            }
            case 8: {
                this.cancelBreak((StartBreakingBlockEvent)event);
                break;
            }
            case 9: {
                this.initializeConnectionState();
                break;
            }
            case 10: {
                this.resetConnectionState();
                break;
            }
            default: {
                throw new IllegalStateException("Unknown combat coordinator event " + eventKind);
            }
        }
    }

    private final class CoordinatorListener
    implements IListener {
        private final Class<?> target;
        private final int priority;
        private final int eventKind;

        private CoordinatorListener(Class<?> target, int priority, int eventKind) {
            this.target = target;
            this.priority = priority;
            this.eventKind = eventKind;
        }

        public void call(Object event) {
            GrimCombatCoordinator.this.dispatch(this.eventKind, event);
        }

        public Class<?> getTarget() {
            return this.target;
        }

        public int getPriority() {
            return this.priority;
        }

        public boolean isStatic() {
            return false;
        }
    }

    static interface Participant {
        public Intent prepareCombatIntent();

        public void suspendForItemUse();

        default public boolean canFollowEmergencyOffhandSwap() {
            return false;
        }

        default public int combatPriority() {
            return 0;
        }
    }

    static interface Intent {
        public Participant owner();

        public void execute();
    }
}


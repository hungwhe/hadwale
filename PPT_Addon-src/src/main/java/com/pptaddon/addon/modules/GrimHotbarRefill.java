/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  meteordevelopment.meteorclient.utils.player.SlotUtils
 *  net.minecraft.class_10185
 *  net.minecraft.class_1657
 *  net.minecraft.class_1713
 *  net.minecraft.class_1792
 *  net.minecraft.class_241
 *  net.minecraft.class_310
 *  net.minecraft.class_744
 *  net.minecraft.class_746
 */
package com.pptaddon.addon.modules;

import com.pptaddon.addon.modules.EasyPlace;
import com.pptaddon.addon.modules.GrimCombatCoordinator;
import meteordevelopment.meteorclient.utils.player.SlotUtils;
import net.minecraft.class_10185;
import net.minecraft.class_1657;
import net.minecraft.class_1713;
import net.minecraft.class_1792;
import net.minecraft.class_241;
import net.minecraft.class_310;
import net.minecraft.class_744;
import net.minecraft.class_746;

final class GrimHotbarRefill {
    private static GrimHotbarRefill activeLocalWindow;
    private final class_310 mc = class_310.method_1551();
    private final Object owner;
    private PendingRefill pending;
    private int completedDestinationHotbarSlot = -1;
    private boolean inventoryClickSafe;
    private class_746 neutralPlayer;
    private RefillInput refillInput;

    GrimHotbarRefill(Object owner) {
        this.owner = owner;
    }

    static void yieldLocalWindowToAutoTotem() {
        GrimHotbarRefill window = activeLocalWindow;
        if (window != null) {
            window.cancel();
        }
    }

    Result request(class_1792 item, int destinationHotbarSlot) {
        return this.request(item, destinationHotbarSlot, false);
    }

    Result requestExact(class_1792 item, int destinationHotbarSlot) {
        return this.request(item, destinationHotbarSlot, true);
    }

    private Result request(class_1792 item, int destinationHotbarSlot, boolean exactDestination) {
        EasyPlace.ExternalInventoryWindowState easyPlaceWindow;
        int hotbarSlot;
        if (GrimCombatCoordinator.emergencyOffhandCorrectionPending()) {
            this.cancel();
            return Result.Waiting;
        }
        if (this.mc.field_1724 == null || item == null) {
            return Result.Waiting;
        }
        int n = hotbarSlot = exactDestination ? this.findExactHotbarSlot(item, destinationHotbarSlot) : this.findHotbarSlot(item);
        if (hotbarSlot >= 0) {
            this.cancel();
            return new Result.Ready(hotbarSlot);
        }
        int sourceInventorySlot = this.findMainInventorySlot(item);
        if (sourceInventorySlot < 0) {
            this.cancel();
            return Result.Missing;
        }
        if (destinationHotbarSlot < 0 || destinationHotbarSlot > 8) {
            return Result.Waiting;
        }
        if (!this.canUsePlayerInventory()) {
            this.cancel();
            return Result.Waiting;
        }
        if (this.pending == null || this.pending.item != item || this.pending.destinationHotbarSlot != destinationHotbarSlot || this.pending.exactDestination != exactDestination) {
            this.cancel();
            this.pending = new PendingRefill(item, destinationHotbarSlot, exactDestination);
        }
        if ((easyPlaceWindow = EasyPlace.requestExternalInventoryWindow(this.owner)) == EasyPlace.ExternalInventoryWindowState.Ready) {
            this.performSwap();
            return Result.Waiting;
        }
        if (easyPlaceWindow == EasyPlace.ExternalInventoryWindowState.Waiting) {
            return Result.Waiting;
        }
        if (!this.acquireLocalWindow()) {
            return Result.Waiting;
        }
        if (this.pending.phase == Phase.NeutralArmed || this.pending.phase == Phase.NeutralApplied) {
            return Result.Waiting;
        }
        if (this.pending.phase == Phase.NeutralReady) {
            if (this.pending.neutralWindowReady) {
                this.performSwap();
            } else {
                this.pending.phase = Phase.NeutralArmed;
            }
            return Result.Waiting;
        }
        this.pending.phase = Phase.NeutralArmed;
        return Result.Waiting;
    }

    void onPlayerTickMovement() {
        if (this.pending == null || activeLocalWindow != this || this.pending.phase != Phase.NeutralArmed) {
            return;
        }
        this.ensureRefillInput();
    }

    void onSendMovementPacketsPost() {
        this.inventoryClickSafe = this.hasSafeInventoryClickInput();
        if (this.pending == null || this.pending.phase != Phase.NeutralApplied) {
            return;
        }
        boolean safe = this.inventoryClickSafe && this.mc.field_1724 == this.neutralPlayer && this.mc.field_1724 != null && this.mc.field_1724.field_3913 == this.refillInput;
        this.restoreRefillInput();
        this.neutralPlayer = null;
        this.pending.neutralWindowReady = safe;
        this.pending.phase = safe ? Phase.NeutralReady : Phase.NeutralArmed;
    }

    void cancel() {
        this.completedDestinationHotbarSlot = -1;
        EasyPlace.releaseExternalInventoryWindow(this.owner);
        this.restoreRefillInput();
        this.neutralPlayer = null;
        this.pending = null;
        this.releaseLocalWindow();
    }

    int consumeCompletedDestinationHotbarSlot() {
        int slot = this.completedDestinationHotbarSlot;
        this.completedDestinationHotbarSlot = -1;
        return slot;
    }

    private boolean acquireLocalWindow() {
        if (activeLocalWindow != null && activeLocalWindow != this) {
            return false;
        }
        activeLocalWindow = this;
        return true;
    }

    private void releaseLocalWindow() {
        if (activeLocalWindow == this) {
            activeLocalWindow = null;
        }
    }

    private void performSwap() {
        int satisfiedHotbarSlot;
        PendingRefill refill = this.pending;
        if (refill == null || GrimCombatCoordinator.emergencyOffhandCorrectionPending() || !this.canUsePlayerInventory()) {
            this.cancel();
            return;
        }
        int n = satisfiedHotbarSlot = refill.exactDestination ? this.findExactHotbarSlot(refill.item, refill.destinationHotbarSlot) : this.findHotbarSlot(refill.item);
        if (satisfiedHotbarSlot >= 0) {
            this.cancel();
            this.completedDestinationHotbarSlot = satisfiedHotbarSlot;
            return;
        }
        int sourceInventorySlot = this.findMainInventorySlot(refill.item);
        int sourceHandlerSlot = SlotUtils.indexToId((int)sourceInventorySlot);
        if (sourceInventorySlot < 9 || sourceInventorySlot >= 36 || sourceHandlerSlot < 0 || sourceHandlerSlot >= this.mc.field_1724.field_7498.field_7761.size() || !this.mc.field_1724.field_7498.method_7611(sourceHandlerSlot).method_7677().method_31574(refill.item)) {
            this.cancel();
            return;
        }
        int destinationHotbarSlot = refill.destinationHotbarSlot;
        this.mc.field_1761.method_2906(this.mc.field_1724.field_7498.field_7763, sourceHandlerSlot, destinationHotbarSlot, class_1713.field_7791, (class_1657)this.mc.field_1724);
        this.cancel();
        this.completedDestinationHotbarSlot = destinationHotbarSlot;
    }

    private boolean canUsePlayerInventory() {
        return this.mc.field_1724 != null && this.mc.field_1761 != null && !this.mc.field_1724.method_68878() && !this.mc.field_1724.method_7325() && this.mc.field_1755 == null && this.mc.field_1724.field_7512 == this.mc.field_1724.field_7498;
    }

    private int findHotbarSlot(class_1792 item) {
        if (this.mc.field_1724 == null) {
            return -1;
        }
        for (int slot = 0; slot < 9; ++slot) {
            if (!this.mc.field_1724.method_31548().method_5438(slot).method_31574(item)) continue;
            return slot;
        }
        return -1;
    }

    private int findExactHotbarSlot(class_1792 item, int destinationHotbarSlot) {
        if (this.mc.field_1724 == null || destinationHotbarSlot < 0 || destinationHotbarSlot > 8) {
            return -1;
        }
        return this.mc.field_1724.method_31548().method_5438(destinationHotbarSlot).method_31574(item) ? destinationHotbarSlot : -1;
    }

    private int findMainInventorySlot(class_1792 item) {
        if (this.mc.field_1724 == null) {
            return -1;
        }
        for (int slot = 9; slot < 36; ++slot) {
            if (!this.mc.field_1724.method_31548().method_5438(slot).method_31574(item)) continue;
            return slot;
        }
        return -1;
    }

    private boolean hasSafeInventoryClickInput() {
        class_746 player = this.mc.field_1724;
        if (player == null || player.method_5624()) {
            return false;
        }
        class_744 input = player.field_3913;
        if (input == null) {
            return true;
        }
        class_241 movement = input.method_3128();
        if (movement != null && movement.method_35587() > 1.0E-5f) {
            return false;
        }
        class_10185 playerInput = input.field_54155;
        return playerInput == null || !playerInput.comp_3159() && !playerInput.comp_3160() && !playerInput.comp_3161() && !playerInput.comp_3162();
    }

    private void ensureRefillInput() {
        class_746 player = this.mc.field_1724;
        if (player == null || player.method_5765()) {
            return;
        }
        if (this.refillInput != null) {
            return;
        }
        this.refillInput = new RefillInput(player.field_3913);
        player.field_3913 = this.refillInput;
    }

    private void restoreRefillInput() {
        class_746 player = this.mc.field_1724;
        if (player != null && this.refillInput != null && player.field_3913 == this.refillInput) {
            player.field_3913 = this.refillInput.delegate;
        }
        this.refillInput = null;
    }

    static sealed interface Result {
        public static final Result Missing = new Missing();
        public static final Result Waiting = new Waiting();

        public static final class Missing
        implements Result {
            private Missing() {
            }
        }

        public static final class Waiting
        implements Result {
            private Waiting() {
            }
        }

        public record Ready(int hotbarSlot) implements Result
        {
        }
    }

    private static final class PendingRefill {
        private final class_1792 item;
        private final int destinationHotbarSlot;
        private final boolean exactDestination;
        private Phase phase = Phase.Queued;
        private boolean neutralWindowReady;

        private PendingRefill(class_1792 item, int destinationHotbarSlot, boolean exactDestination) {
            this.item = item;
            this.destinationHotbarSlot = destinationHotbarSlot;
            this.exactDestination = exactDestination;
        }
    }

    private static enum Phase {
        Queued,
        NeutralArmed,
        NeutralApplied,
        NeutralReady;

    }

    private final class RefillInput
    extends class_744 {
        private final class_744 delegate;

        private RefillInput(class_744 delegate) {
            this.delegate = delegate;
            this.setState(delegate.field_54155, delegate.method_3128());
        }

        public void method_3129() {
            this.delegate.method_3129();
            class_10185 original = this.delegate.field_54155 == null ? class_10185.field_54098 : this.delegate.field_54155;
            this.setState(original, this.delegate.method_3128());
            if (GrimHotbarRefill.this.pending == null || GrimHotbarRefill.this.pending.phase != Phase.NeutralArmed || activeLocalWindow != GrimHotbarRefill.this || GrimHotbarRefill.this.mc.field_1724 == null || GrimHotbarRefill.this.mc.field_1724.field_3913 != this) {
                return;
            }
            class_10185 neutral = new class_10185(false, false, false, false, false, original.comp_3164(), false);
            this.setState(neutral, class_241.field_1340);
            GrimHotbarRefill.this.mc.field_1724.method_5728(false);
            GrimHotbarRefill.this.neutralPlayer = GrimHotbarRefill.this.mc.field_1724;
            GrimHotbarRefill.this.pending.phase = Phase.NeutralApplied;
        }

        private void setState(class_10185 input, class_241 movement) {
            this.field_54155 = input == null ? class_10185.field_54098 : input;
            this.field_55868 = movement == null ? class_241.field_1340 : movement;
        }
    }
}


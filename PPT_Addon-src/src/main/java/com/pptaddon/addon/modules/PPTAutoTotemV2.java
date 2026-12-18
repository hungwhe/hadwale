/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  meteordevelopment.meteorclient.events.entity.player.PlayerTickMovementEvent
 *  meteordevelopment.meteorclient.events.entity.player.SendMovementPacketsEvent$Post
 *  meteordevelopment.meteorclient.events.packets.PacketEvent$Receive
 *  meteordevelopment.meteorclient.events.world.TickEvent$Pre
 *  meteordevelopment.meteorclient.settings.BoolSetting$Builder
 *  meteordevelopment.meteorclient.settings.IntSetting$Builder
 *  meteordevelopment.meteorclient.settings.Setting
 *  meteordevelopment.meteorclient.settings.SettingGroup
 *  meteordevelopment.meteorclient.systems.modules.Module
 *  meteordevelopment.meteorclient.systems.modules.Modules
 *  meteordevelopment.meteorclient.systems.modules.combat.Offhand
 *  meteordevelopment.meteorclient.utils.player.FindItemResult
 *  meteordevelopment.meteorclient.utils.player.InvUtils
 *  net.minecraft.class_10185
 *  net.minecraft.class_1657
 *  net.minecraft.class_1661
 *  net.minecraft.class_1703
 *  net.minecraft.class_1713
 *  net.minecraft.class_1735
 *  net.minecraft.class_1792
 *  net.minecraft.class_1802
 *  net.minecraft.class_1937
 *  net.minecraft.class_241
 *  net.minecraft.class_2596
 *  net.minecraft.class_2663
 *  net.minecraft.class_744
 *  net.minecraft.class_746
 */
package com.pptaddon.addon.modules;

import com.pptaddon.addon.PPTAddon;
import com.pptaddon.addon.modules.GrimCombatCoordinator;
import com.pptaddon.addon.modules.PPTHandler;
import com.pptaddon.addon.modules.PPTModule;
import meteordevelopment.meteorclient.events.entity.player.PlayerTickMovementEvent;
import meteordevelopment.meteorclient.events.entity.player.SendMovementPacketsEvent;
import meteordevelopment.meteorclient.events.packets.PacketEvent;
import meteordevelopment.meteorclient.events.world.TickEvent;
import meteordevelopment.meteorclient.settings.BoolSetting;
import meteordevelopment.meteorclient.settings.IntSetting;
import meteordevelopment.meteorclient.settings.Setting;
import meteordevelopment.meteorclient.settings.SettingGroup;
import meteordevelopment.meteorclient.systems.modules.Module;
import meteordevelopment.meteorclient.systems.modules.Modules;
import meteordevelopment.meteorclient.systems.modules.combat.Offhand;
import meteordevelopment.meteorclient.utils.player.FindItemResult;
import meteordevelopment.meteorclient.utils.player.InvUtils;
import net.minecraft.class_10185;
import net.minecraft.class_1657;
import net.minecraft.class_1661;
import net.minecraft.class_1703;
import net.minecraft.class_1713;
import net.minecraft.class_1735;
import net.minecraft.class_1792;
import net.minecraft.class_1802;
import net.minecraft.class_1937;
import net.minecraft.class_241;
import net.minecraft.class_2596;
import net.minecraft.class_2663;
import net.minecraft.class_744;
import net.minecraft.class_746;

public class PPTAutoTotemV2
extends PPTModule {
    private static final int OFFHAND_SWAP_BUTTON = 40;
    private static PPTAutoTotemV2 activeInstance;
    private final SettingGroup sgGeneral;
    private final Setting<Integer> delay;
    private final Setting<Boolean> yieldMeteorOffhand;
    private final Setting<Boolean> keepHotbarSlot;
    private final Setting<Integer> hotbarSlot;
    private final Setting<Integer> hotbarRefillDelay;
    private int hotbarRefillCooldown;
    private int cooldown;
    private SwapPhase swapPhase;
    private class_746 neutralPlayer;
    private NeutralInput neutralInput;
    private boolean mioPending;
    private boolean mioDirectAllowed;

    public PPTAutoTotemV2() {
        super(PPTAddon.PPT_COMBAT, "auto totem v2", "Tu dong swap totem tu inventory sang offhand.");
        this.sgGeneral = this.settings.getDefaultGroup();
        this.delay = this.sgGeneral.add((Setting)((IntSetting.Builder)((IntSetting.Builder)((IntSetting.Builder)new IntSetting.Builder().name("delay")).description("so tick cho giua moi lan swap sang offhand")).defaultValue((Object)0)).min(0).sliderMax(20).build());
        this.yieldMeteorOffhand = this.sgGeneral.add((Setting)((BoolSetting.Builder)((BoolSetting.Builder)((BoolSetting.Builder)new BoolSetting.Builder().name("yield-meteor-offhand")).description("tu dong tat khi Meteor's Offhand module dang active")).defaultValue((Object)true)).build());
        this.keepHotbarSlot = this.sgGeneral.add((Setting)((BoolSetting.Builder)((BoolSetting.Builder)((BoolSetting.Builder)new BoolSetting.Builder().name("keep-hotbar-slot")).description("Luon giu 1 slot hotbar co dinh co san Totem of Undying du phong, giong PPTAutoExp (InvUtils.move, khong qua GrimCombatCoordinator).")).defaultValue((Object)false)).build());
        this.hotbarSlot = this.sgGeneral.add((Setting)((IntSetting.Builder)((IntSetting.Builder)((IntSetting.Builder)((IntSetting.Builder)new IntSetting.Builder().name("hotbar-slot")).description("Slot hotbar (1-9) duoc tu dong giu luon co Totem of Undying khi bat keep-hotbar-slot.")).defaultValue((Object)9)).range(1, 9).sliderRange(1, 9).visible(() -> (Boolean)this.keepHotbarSlot.get())).build());
        this.hotbarRefillDelay = this.sgGeneral.add((Setting)((IntSetting.Builder)((IntSetting.Builder)((IntSetting.Builder)((IntSetting.Builder)new IntSetting.Builder().name("hotbar-refill-delay")).description("So tick toi thieu giua 2 lan tu dong bu Totem of Undying tu inventory vao hotbar-slot.")).defaultValue((Object)5)).range(0, 20).sliderRange(0, 20).visible(() -> (Boolean)this.keepHotbarSlot.get())).build());
        this.swapPhase = SwapPhase.Idle;
    }

    static void tryQueuedDirectSwapAfterClientTickEnd() {
        PPTAutoTotemV2 inst = activeInstance;
        if (inst != null) {
            inst.tryQueuedMioSwap();
        }
    }

    @Override
    public void onActivate() {
        activeInstance = this;
        this.cooldown = 0;
        this.swapPhase = SwapPhase.Idle;
        this.neutralPlayer = null;
        this.mioPending = false;
        this.mioDirectAllowed = false;
        this.hotbarRefillCooldown = 0;
        this.restoreNeutralInput();
        super.onActivate();
    }

    @Override
    public void onDeactivate() {
        if (activeInstance == this) {
            activeInstance = null;
        }
        this.cooldown = 0;
        this.swapPhase = SwapPhase.Idle;
        this.neutralPlayer = null;
        this.mioPending = false;
        this.mioDirectAllowed = false;
        this.hotbarRefillCooldown = 0;
        this.restoreNeutralInput();
        super.onDeactivate();
    }

    @PPTHandler(priority=-10000)
    private void onPlayerTickMovement(PlayerTickMovementEvent event) {
        if (this.swapPhase == SwapPhase.NeutralArmed) {
            this.ensureNeutralInput();
        }
    }

    @PPTHandler(priority=10000)
    private void onSendMovementPacketsPost(SendMovementPacketsEvent.Post event) {
        if (this.swapPhase != SwapPhase.NeutralApplied) {
            return;
        }
        boolean safe = this.hasSafeInventoryClickInput() && this.mc.field_1724 == this.neutralPlayer && this.mc.field_1724 != null && this.mc.field_1724.field_3913 == this.neutralInput;
        this.restoreNeutralInput();
        this.neutralPlayer = null;
        this.swapPhase = safe ? SwapPhase.NeutralReady : SwapPhase.Idle;
    }

    @PPTHandler
    private void onPacketReceive(PacketEvent.Receive event) {
        class_2596 class_25962 = event.packet;
        if (!(class_25962 instanceof class_2663)) {
            return;
        }
        class_2663 packet = (class_2663)class_25962;
        if (packet.method_11470() != 35) {
            return;
        }
        if (this.mc.field_1687 == null || this.mc.field_1724 == null) {
            return;
        }
        if (packet.method_11469((class_1937)this.mc.field_1687) != this.mc.field_1724) {
            return;
        }
        if (!this.mc.field_1724.method_6079().method_31574(class_1802.field_8288)) {
            return;
        }
        if (this.mc.field_1724.method_6047().method_31574(class_1802.field_8288)) {
            return;
        }
        if (!this.isActive() || ((Boolean)this.yieldMeteorOffhand.get()).booleanValue() && PPTAutoTotemV2.isMeteorOffhandActive()) {
            return;
        }
        this.mioPending = true;
        this.mioDirectAllowed = true;
        if (this.swapPhase == SwapPhase.Idle) {
            this.swapPhase = SwapPhase.NeutralArmed;
        }
        if (this.swapPhase == SwapPhase.NeutralReady) {
            this.tryQueuedMioSwap();
        }
    }

    @PPTHandler
    private void onTick(TickEvent.Pre event) {
        boolean offhandHasTotem;
        if (this.mc.field_1724 == null || this.mc.field_1687 == null || this.mc.field_1761 == null || this.mc.field_1724.method_68878() || this.mc.field_1724.method_7325()) {
            this.cooldown = 0;
            this.swapPhase = SwapPhase.Idle;
            this.mioPending = false;
            this.mioDirectAllowed = false;
            this.restoreNeutralInput();
            return;
        }
        this.maintainHotbarSlot();
        if (((Boolean)this.yieldMeteorOffhand.get()).booleanValue() && PPTAutoTotemV2.isMeteorOffhandActive()) {
            return;
        }
        boolean urgent = this.mioPending;
        if (this.cooldown > 0 && !urgent) {
            --this.cooldown;
            return;
        }
        if (urgent) {
            this.cooldown = 0;
        }
        if (offhandHasTotem = this.mc.field_1724.method_6079().method_31574(class_1802.field_8288)) {
            if (this.mioPending) {
                this.mioPending = false;
                this.mioDirectAllowed = false;
            }
            this.swapPhase = SwapPhase.Idle;
            return;
        }
        int totemSlot = this.findTotemSlot();
        if (totemSlot < 0) {
            return;
        }
        if (this.swapPhase == SwapPhase.NeutralArmed || this.swapPhase == SwapPhase.NeutralApplied) {
            return;
        }
        if (this.swapPhase == SwapPhase.NeutralReady) {
            this.swapPhase = SwapPhase.Idle;
            this.mioDirectAllowed = false;
            if (this.swapTotemToOffhand(totemSlot)) {
                this.cooldown = (Integer)this.delay.get();
                this.mioPending = false;
            }
            return;
        }
        this.swapPhase = SwapPhase.NeutralArmed;
        if (!this.mioPending) {
            // empty if block
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private boolean tryQueuedMioSwap() {
        if (!this.mioPending || !this.mioDirectAllowed) {
            return false;
        }
        if (this.mc.field_1724 == null || this.mc.field_1687 == null || this.mc.field_1761 == null) {
            return false;
        }
        if (this.mc.field_1724.method_68878() || this.mc.field_1724.method_7325()) {
            return false;
        }
        if (this.swapPhase != SwapPhase.NeutralReady) {
            return false;
        }
        if (this.mc.field_1724.method_6079().method_31574(class_1802.field_8288)) {
            this.mioPending = false;
            this.mioDirectAllowed = false;
            this.swapPhase = SwapPhase.Idle;
            return false;
        }
        int totemSlot = this.findTotemSlot();
        if (totemSlot < 0) {
            return false;
        }
        if (!GrimCombatCoordinator.claimCleanExternalInventoryEpoch()) {
            return false;
        }
        boolean swapped = false;
        try {
            this.swapPhase = SwapPhase.Idle;
            this.mioDirectAllowed = false;
            swapped = this.swapTotemToOffhand(totemSlot);
            if (swapped) {
                this.cooldown = (Integer)this.delay.get();
                this.mioPending = false;
            }
            boolean bl = swapped;
            return bl;
        }
        finally {
            if (!swapped) {
                GrimCombatCoordinator.releaseCleanExternalInventoryEpoch();
            }
        }
    }

    private void maintainHotbarSlot() {
        if (!((Boolean)this.keepHotbarSlot.get()).booleanValue() || this.mc.field_1724 == null) {
            return;
        }
        if (this.hotbarRefillCooldown > 0) {
            --this.hotbarRefillCooldown;
            return;
        }
        int slot = (Integer)this.hotbarSlot.get() - 1;
        if (this.mc.field_1724.method_31548().method_5438(slot).method_31574(class_1802.field_8288)) {
            return;
        }
        FindItemResult totem = InvUtils.find((class_1792[])new class_1792[]{class_1802.field_8288});
        if (!totem.found() || totem.slot() == slot) {
            return;
        }
        InvUtils.move().from(totem.slot()).toHotbar(slot);
        this.hotbarRefillCooldown = Math.max(1, (Integer)this.hotbarRefillDelay.get());
    }

    private int findTotemSlot() {
        if (this.mc.field_1724 == null) {
            return -1;
        }
        for (int i = 0; i < 36; ++i) {
            if (!this.mc.field_1724.method_31548().method_5438(i).method_31574(class_1802.field_8288)) continue;
            return i;
        }
        return -1;
    }

    private boolean swapTotemToOffhand(int totemSlotIndex) {
        class_1703 handler;
        if (this.mc.field_1724 == null || this.mc.field_1761 == null || totemSlotIndex < 0 || totemSlotIndex >= 36 || !this.mc.field_1724.method_31548().method_5438(totemSlotIndex).method_31574(class_1802.field_8288)) {
            return false;
        }
        if (this.mioPending && this.mc.field_1724.method_6079().method_31574(class_1802.field_8288)) {
            this.mc.field_1724.method_6079().method_7934(1);
        }
        if ((handler = this.mc.field_1724.field_7512) == null) {
            return false;
        }
        int handlerSlot = PPTAutoTotemV2.resolvePlayerHandlerSlot(handler, totemSlotIndex);
        if (handlerSlot < 0 || handlerSlot >= handler.field_7761.size()) {
            return false;
        }
        class_1735 source = handler.method_7611(handlerSlot);
        if (source.field_7871 != this.mc.field_1724.method_31548() || source.method_34266() != totemSlotIndex || !source.method_7677().method_31574(class_1802.field_8288)) {
            return false;
        }
        this.mc.field_1761.method_2906(handler.field_7763, handlerSlot, 40, class_1713.field_7791, (class_1657)this.mc.field_1724);
        return true;
    }

    private void ensureNeutralInput() {
        class_746 player = this.mc.field_1724;
        if (player == null || player.method_5765()) {
            return;
        }
        if (this.neutralInput != null && player.field_3913 == this.neutralInput) {
            return;
        }
        this.neutralInput = new NeutralInput(player.field_3913);
        player.field_3913 = this.neutralInput;
    }

    private void restoreNeutralInput() {
        class_746 player = this.mc.field_1724;
        if (player != null && this.neutralInput != null && player.field_3913 == this.neutralInput) {
            player.field_3913 = this.neutralInput.delegate;
        }
        this.neutralInput = null;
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

    private static int resolvePlayerHandlerSlot(class_1703 handler, int playerInventoryIndex) {
        for (int i = 0; i < handler.field_7761.size(); ++i) {
            class_1735 slot = handler.method_7611(i);
            if (!(slot.field_7871 instanceof class_1661) || slot.method_34266() != playerInventoryIndex) continue;
            return i;
        }
        return -1;
    }

    private static boolean isMeteorOffhandActive() {
        Module offhand = Modules.get().get(Offhand.class);
        return offhand != null && offhand.isActive();
    }

    private static enum SwapPhase {
        Idle,
        NeutralArmed,
        NeutralApplied,
        NeutralReady;

    }

    private final class NeutralInput
    extends class_744 {
        final class_744 delegate;

        NeutralInput(class_744 delegate) {
            this.delegate = delegate;
            this.setState(delegate.field_54155, delegate.method_3128());
        }

        public void method_3129() {
            this.delegate.method_3129();
            class_10185 original = this.delegate.field_54155 == null ? class_10185.field_54098 : this.delegate.field_54155;
            this.setState(original, this.delegate.method_3128());
            if (PPTAutoTotemV2.this.swapPhase != SwapPhase.NeutralArmed || ((PPTAutoTotemV2)PPTAutoTotemV2.this).mc.field_1724 == null || ((PPTAutoTotemV2)PPTAutoTotemV2.this).mc.field_1724.field_3913 != this) {
                return;
            }
            class_10185 neutral = new class_10185(false, false, false, false, false, original.comp_3164(), false);
            this.setState(neutral, class_241.field_1340);
            ((PPTAutoTotemV2)PPTAutoTotemV2.this).mc.field_1724.method_5728(false);
            PPTAutoTotemV2.this.neutralPlayer = ((PPTAutoTotemV2)PPTAutoTotemV2.this).mc.field_1724;
            PPTAutoTotemV2.this.swapPhase = SwapPhase.NeutralApplied;
        }

        private void setState(class_10185 input, class_241 movement) {
            this.field_54155 = input == null ? class_10185.field_54098 : input;
            this.field_55868 = movement == null ? class_241.field_1340 : movement;
        }
    }
}


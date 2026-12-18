/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  meteordevelopment.meteorclient.events.world.TickEvent$Pre
 *  meteordevelopment.meteorclient.settings.DoubleSetting$Builder
 *  meteordevelopment.meteorclient.settings.IntSetting$Builder
 *  meteordevelopment.meteorclient.settings.Setting
 *  meteordevelopment.meteorclient.settings.SettingGroup
 *  meteordevelopment.meteorclient.utils.player.FindItemResult
 *  meteordevelopment.meteorclient.utils.player.InvUtils
 *  net.minecraft.class_1268
 *  net.minecraft.class_1304
 *  net.minecraft.class_1657
 *  net.minecraft.class_1792
 *  net.minecraft.class_1799
 *  net.minecraft.class_1802
 */
package com.pptaddon.addon.modules;

import com.pptaddon.addon.PPTAddon;
import com.pptaddon.addon.modules.GrimCombatCoordinator;
import com.pptaddon.addon.modules.PPTHandler;
import com.pptaddon.addon.modules.PPTModule;
import meteordevelopment.meteorclient.events.world.TickEvent;
import meteordevelopment.meteorclient.settings.DoubleSetting;
import meteordevelopment.meteorclient.settings.IntSetting;
import meteordevelopment.meteorclient.settings.Setting;
import meteordevelopment.meteorclient.settings.SettingGroup;
import meteordevelopment.meteorclient.utils.player.FindItemResult;
import meteordevelopment.meteorclient.utils.player.InvUtils;
import net.minecraft.class_1268;
import net.minecraft.class_1304;
import net.minecraft.class_1657;
import net.minecraft.class_1792;
import net.minecraft.class_1799;
import net.minecraft.class_1802;

public final class PPTAutoExp
extends PPTModule
implements GrimCombatCoordinator.Participant {
    private final SettingGroup sgGeneral;
    private final Setting<Integer> hotbarSlot;
    private final Setting<Double> durabilityThreshold;
    private final Setting<Integer> refillDelay;
    private int ticks;
    private int lastRefillTick;

    public PPTAutoExp() {
        super(PPTAddon.PPT_COMBAT, "ppt-auto-exp", "Do ben giap con 1 nua thi tu dong nem Experience Bottle xuong chan (silent swap nhu PPTCrystal) de sua bang Mending.");
        this.sgGeneral = this.settings.getDefaultGroup();
        this.hotbarSlot = this.sgGeneral.add((Setting)((IntSetting.Builder)((IntSetting.Builder)((IntSetting.Builder)new IntSetting.Builder().name("hotbar-slot")).description("Slot hotbar (1-9) duoc tu dong giu day Experience Bottle de nem.")).defaultValue((Object)8)).range(1, 9).sliderRange(1, 9).build());
        this.durabilityThreshold = this.sgGeneral.add((Setting)((DoubleSetting.Builder)((DoubleSetting.Builder)new DoubleSetting.Builder().name("durability-threshold")).description("Kich hoat khi 1 manh giap dang mac con lai <= % do ben nay (50 = giam di 1 nua).")).defaultValue(50.0).range(1.0, 99.0).sliderRange(1.0, 99.0).build());
        this.refillDelay = this.sgGeneral.add((Setting)((IntSetting.Builder)((IntSetting.Builder)((IntSetting.Builder)new IntSetting.Builder().name("refill-delay")).description("So tick toi thieu giua 2 lan tu dong bu Experience Bottle tu inventory vao hotbar-slot.")).defaultValue((Object)5)).range(0, 20).sliderRange(0, 20).build());
        this.lastRefillTick = -1073741824;
    }

    @Override
    public void onActivate() {
        this.ticks = 0;
        this.lastRefillTick = -1073741824;
        GrimCombatCoordinator.activate(this);
        super.onActivate();
    }

    @Override
    public void onDeactivate() {
        GrimCombatCoordinator.deactivate(this);
        super.onDeactivate();
    }

    @PPTHandler
    private void onTick(TickEvent.Pre event) {
        ++this.ticks;
        this.maintainHotbarSlot();
    }

    @Override
    public GrimCombatCoordinator.Intent prepareCombatIntent() {
        if (!this.canRun() || !this.armorNeedsRepair()) {
            return null;
        }
        int slot = (Integer)this.hotbarSlot.get() - 1;
        if (!this.mc.field_1724.method_31548().method_5438(slot).method_31574(class_1802.field_8287)) {
            return null;
        }
        return this.throwIntent(slot);
    }

    @Override
    public void suspendForItemUse() {
    }

    @Override
    public int combatPriority() {
        return -100;
    }

    private GrimCombatCoordinator.Intent throwIntent(final int slot) {
        return new GrimCombatCoordinator.Intent(){

            @Override
            public GrimCombatCoordinator.Participant owner() {
                return PPTAutoExp.this;
            }

            @Override
            public void execute() {
                PPTAutoExp.this.runThrow(slot);
            }
        };
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private void runThrow(int slot) {
        if (!(this.canRun() && this.armorNeedsRepair() && this.mc.field_1724.method_31548().method_5438(slot).method_31574(class_1802.field_8287))) {
            return;
        }
        if (!GrimCombatCoordinator.selectSilent(this, slot)) {
            return;
        }
        if (!GrimCombatCoordinator.claimAction(this)) {
            return;
        }
        float restoreYaw = this.mc.field_1724.method_36454();
        float restorePitch = this.mc.field_1724.method_36455();
        this.mc.field_1724.method_36457(90.0f);
        try {
            this.mc.field_1761.method_2919((class_1657)this.mc.field_1724, class_1268.field_5808);
        }
        finally {
            this.mc.field_1724.method_36456(restoreYaw);
            this.mc.field_1724.method_36457(restorePitch);
        }
    }

    private void maintainHotbarSlot() {
        if (this.mc.field_1724 == null) {
            return;
        }
        int slot = (Integer)this.hotbarSlot.get() - 1;
        if (this.mc.field_1724.method_31548().method_5438(slot).method_31574(class_1802.field_8287)) {
            return;
        }
        int sinceLast = Integer.MAX_VALUE;
        if (this.lastRefillTick != -1073741824) {
            sinceLast = this.ticks - this.lastRefillTick;
        }
        if (sinceLast < Math.max(1, (Integer)this.refillDelay.get())) {
            return;
        }
        FindItemResult bottle = InvUtils.find((class_1792[])new class_1792[]{class_1802.field_8287});
        if (!bottle.found() || bottle.slot() == slot) {
            return;
        }
        InvUtils.move().from(bottle.slot()).toHotbar(slot);
        this.lastRefillTick = this.ticks;
    }

    private boolean canRun() {
        return this.mc.field_1724 != null && this.mc.field_1687 != null && this.mc.field_1761 != null && this.mc.field_1724.method_5805() && !this.mc.field_1724.method_68878() && !this.mc.field_1724.method_7325();
    }

    private boolean armorNeedsRepair() {
        return this.pieceNeedsRepair(class_1304.field_6169) || this.pieceNeedsRepair(class_1304.field_6174) || this.pieceNeedsRepair(class_1304.field_6172) || this.pieceNeedsRepair(class_1304.field_6166);
    }

    private boolean pieceNeedsRepair(class_1304 slot) {
        class_1799 stack = this.mc.field_1724.method_6118(slot);
        if (stack.method_7960() || !stack.method_7963()) {
            return false;
        }
        int maxDamage = stack.method_7936();
        if (maxDamage <= 0) {
            return false;
        }
        double remainingPercent = (1.0 - (double)stack.method_7919() / (double)maxDamage) * 100.0;
        return remainingPercent <= (Double)this.durabilityThreshold.get();
    }

    public String getInfoString() {
        return this.mc.field_1724 != null && this.armorNeedsRepair() ? "repairing" : null;
    }
}


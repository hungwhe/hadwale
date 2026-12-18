/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  meteordevelopment.meteorclient.events.packets.PacketEvent$Receive
 *  meteordevelopment.meteorclient.events.world.TickEvent$Pre
 *  meteordevelopment.meteorclient.settings.BoolSetting$Builder
 *  meteordevelopment.meteorclient.settings.IntSetting$Builder
 *  meteordevelopment.meteorclient.settings.Setting
 *  meteordevelopment.meteorclient.settings.SettingGroup
 *  meteordevelopment.meteorclient.systems.modules.Module
 *  meteordevelopment.orbit.EventHandler
 *  net.minecraft.class_124
 *  net.minecraft.class_1297
 *  net.minecraft.class_1657
 *  net.minecraft.class_1661
 *  net.minecraft.class_1703
 *  net.minecraft.class_1713
 *  net.minecraft.class_1735
 *  net.minecraft.class_1792
 *  net.minecraft.class_1799
 *  net.minecraft.class_1937
 *  net.minecraft.class_2561
 *  net.minecraft.class_2596
 *  net.minecraft.class_2663
 *  net.minecraft.class_2960
 *  net.minecraft.class_7923
 */
package com.pptaddon.addon.modules;

import com.pptaddon.addon.PPTAddon;
import meteordevelopment.meteorclient.events.packets.PacketEvent;
import meteordevelopment.meteorclient.events.world.TickEvent;
import meteordevelopment.meteorclient.settings.BoolSetting;
import meteordevelopment.meteorclient.settings.IntSetting;
import meteordevelopment.meteorclient.settings.Setting;
import meteordevelopment.meteorclient.settings.SettingGroup;
import meteordevelopment.meteorclient.systems.modules.Module;
import meteordevelopment.orbit.EventHandler;
import net.minecraft.class_124;
import net.minecraft.class_1297;
import net.minecraft.class_1657;
import net.minecraft.class_1661;
import net.minecraft.class_1703;
import net.minecraft.class_1713;
import net.minecraft.class_1735;
import net.minecraft.class_1792;
import net.minecraft.class_1799;
import net.minecraft.class_1937;
import net.minecraft.class_2561;
import net.minecraft.class_2596;
import net.minecraft.class_2663;
import net.minecraft.class_2960;
import net.minecraft.class_7923;

public class PPTAutoTotem
extends Module {
    private final SettingGroup sgGeneral;
    private final Setting<Integer> delay;
    private final Setting<Boolean> smart;
    private final Setting<Integer> healthThreshold;
    private final Setting<Boolean> plus;
    private final Setting<Integer> plusSlot;
    private final Setting<Boolean> fillMainhand;
    private final Setting<Boolean> slotLogic;
    private final Setting<Integer> slotLogicSlot;
    private final Setting<Boolean> chatFeedback;
    private static final int OFFHAND_BUTTON = 40;
    private final class_1792 totemItem;
    private int ticks;
    private boolean prevHadTotem;
    private int lastMainhandTick;
    private int lastSlotLogicTick;

    public PPTAutoTotem() {
        super(PPTAddon.PPT_COMBAT, "ppt-auto-totem", "T\u1ef1 \u0111\u1ed9ng gi\u1eef Totem of Undying \u1edf tay ph\u1ee5.");
        this.sgGeneral = this.settings.getDefaultGroup();
        this.delay = this.sgGeneral.add((Setting)((IntSetting.Builder)((IntSetting.Builder)((IntSetting.Builder)new IntSetting.Builder().name("delay")).description("Tick gi\u1eefa c\u00e1c l\u1ea7n ki\u1ec3m tra/\u0111\u1ed5i slot.")).defaultValue((Object)0)).range(0, 20).sliderRange(0, 20).build());
        this.smart = this.sgGeneral.add((Setting)((BoolSetting.Builder)((BoolSetting.Builder)((BoolSetting.Builder)new BoolSetting.Builder().name("smart")).description("Ch\u1ec9 trang b\u1ecb khi m\u00e1u d\u01b0\u1edbi ng\u01b0\u1ee1ng; t\u1eaft th\u00ec lu\u00f4n gi\u1eef Totem (Strict).")).defaultValue((Object)false)).build());
        this.healthThreshold = this.sgGeneral.add((Setting)((IntSetting.Builder)((IntSetting.Builder)((IntSetting.Builder)((IntSetting.Builder)new IntSetting.Builder().name("health-threshold")).description("Ng\u01b0\u1ee1ng m\u00e1u (+gi\u00e1p h\u1ea5p th\u1ee5) \u0111\u1ec3 trang b\u1ecb Totem.")).defaultValue((Object)10)).range(0, 36).sliderRange(0, 36).visible(() -> (Boolean)this.smart.get())).build());
        this.plus = this.sgGeneral.add((Setting)((BoolSetting.Builder)((BoolSetting.Builder)((BoolSetting.Builder)new BoolSetting.Builder().name("plus")).description("\u01afu ti\u00ean l\u1ea5y Totem t\u1eeb m\u1ed9t slot c\u1ed1 \u0111\u1ecbnh (Plus Slot).")).defaultValue((Object)true)).build());
        this.plusSlot = this.sgGeneral.add((Setting)((IntSetting.Builder)((IntSetting.Builder)((IntSetting.Builder)((IntSetting.Builder)new IntSetting.Builder().name("plus-slot")).description("Slot inventory (1-9) \u01b0u ti\u00ean ch\u1ee9a Totem d\u1ef1 ph\u00f2ng.")).defaultValue((Object)9)).range(1, 9).sliderRange(1, 9).visible(() -> (Boolean)this.plus.get())).build());
        this.fillMainhand = this.sgGeneral.add((Setting)((BoolSetting.Builder)((BoolSetting.Builder)((BoolSetting.Builder)new BoolSetting.Builder().name("fill-mainhand")).description("Nh\u00e9t Totem d\u1ef1 ph\u00f2ng v\u00e0o tay ch\u00ednh khi slot \u0111ang ch\u1ecdn tr\u1ed1ng.")).defaultValue((Object)true)).build());
        this.slotLogic = this.sgGeneral.add((Setting)((BoolSetting.Builder)((BoolSetting.Builder)((BoolSetting.Builder)new BoolSetting.Builder().name("slot-logic")).description("Lu\u00f4n gi\u1eef Totem \u1edf m\u1ed9t slot hotbar c\u1ed1 \u0111\u1ecbnh (ch\u1ecdn b\u00ean d\u01b0\u1edbi), t\u1ef1 \u0111\u1ed9ng l\u1ea5y t\u1eeb inventory b\u00f9 v\u00e0o khi slot \u0111\u00f3 tr\u1ed1ng, kh\u00f4ng ph\u1ee5 thu\u1ed9c slot \u0111ang ch\u1ecdn.")).defaultValue((Object)false)).build());
        this.slotLogicSlot = this.sgGeneral.add((Setting)((IntSetting.Builder)((IntSetting.Builder)((IntSetting.Builder)((IntSetting.Builder)new IntSetting.Builder().name("slot-logic-slot")).description("Slot hotbar (1-9) \u0111\u01b0\u1ee3c gi\u1eef lu\u00f4n c\u00f3 Totem khi b\u1eadt slot-logic.")).defaultValue((Object)9)).range(1, 9).sliderRange(1, 9).visible(() -> (Boolean)this.slotLogic.get())).build());
        this.chatFeedback = this.sgGeneral.add((Setting)((BoolSetting.Builder)((BoolSetting.Builder)((BoolSetting.Builder)new BoolSetting.Builder().name("chat-feedback")).description("B\u00e1o trong chat m\u1ed7i l\u1ea7n \u0111\u1ed5i Totem ra tay ph\u1ee5.")).defaultValue((Object)false)).build());
        this.totemItem = (class_1792)class_7923.field_41178.method_63535(class_2960.method_60654((String)"minecraft:totem_of_undying"));
        this.lastMainhandTick = -1073741824;
        this.lastSlotLogicTick = -1073741824;
    }

    public void onDeactivate() {
        this.ticks = 0;
        this.prevHadTotem = false;
    }

    public String getInfoString() {
        return String.valueOf(this.countTotems());
    }

    @EventHandler(priority=100)
    private void onPacket(PacketEvent.Receive event) {
        class_2596 class_25962 = event.packet;
        if (!(class_25962 instanceof class_2663)) {
            return;
        }
        class_2663 p = (class_2663)class_25962;
        if (p.method_11470() != 35) {
            return;
        }
        if (this.mc.field_1724 == null || this.mc.field_1687 == null) {
            return;
        }
        class_1297 entity = p.method_11469((class_1937)this.mc.field_1687);
        if (entity == null || !entity.equals((Object)this.mc.field_1724)) {
            return;
        }
        this.ticks = 0;
    }

    @EventHandler(priority=200)
    private void onTick(TickEvent.Pre event) {
        if (this.mc.field_1724 == null || this.mc.field_1687 == null || this.mc.field_1761 == null) {
            return;
        }
        boolean hasTotem = this.mc.field_1724.method_6079().method_31574(this.totemItem);
        if (this.prevHadTotem && !hasTotem) {
            this.ticks = 0;
        }
        this.prevHadTotem = hasTotem;
        if (hasTotem || !this.shouldEquip()) {
            this.maintainMainhand();
            this.maintainSlotLogic();
            return;
        }
        if (this.ticks < (Integer)this.delay.get()) {
            ++this.ticks;
            this.maintainMainhand();
            this.maintainSlotLogic();
            return;
        }
        int source = this.findOffhandSource();
        if (source < 0) {
            this.maintainMainhand();
            this.maintainSlotLogic();
            return;
        }
        class_1735 slot = this.resolveSlot(source);
        if (slot == null) {
            this.maintainMainhand();
            this.maintainSlotLogic();
            return;
        }
        this.mc.field_1761.method_2906(this.mc.field_1724.field_7512.field_7763, slot.field_7874, 40, class_1713.field_7791, (class_1657)this.mc.field_1724);
        this.ticks = 0;
        this.notify("\u0110\u00e3 g\u1eedi l\u1ec7nh \u0111\u1ed5i Totem ra tay ph\u1ee5 (" + this.countTotems() + " c\u00f2n l\u1ea1i).");
        this.maintainMainhand();
        this.maintainSlotLogic();
    }

    private boolean shouldEquip() {
        if (!((Boolean)this.smart.get()).booleanValue()) {
            return true;
        }
        float hp = this.mc.field_1724.method_6032() + this.mc.field_1724.method_6067();
        return hp <= (float)((Integer)this.healthThreshold.get()).intValue();
    }

    private void maintainMainhand() {
        if (!((Boolean)this.fillMainhand.get()).booleanValue()) {
            return;
        }
        int selected = this.mc.field_1724.method_31548().method_67532();
        if (!this.mc.field_1724.method_31548().method_5438(selected).method_7960()) {
            return;
        }
        int sinceLast = Integer.MAX_VALUE;
        if (this.lastMainhandTick != -1073741824) {
            sinceLast = this.ticks - this.lastMainhandTick;
        }
        if (sinceLast < Math.max(1, (Integer)this.delay.get())) {
            return;
        }
        int source = this.findSpareTotem(selected);
        if (source < 0) {
            return;
        }
        class_1735 sourceSlot = this.resolveSlot(source);
        class_1735 destSlot = this.resolveSlot(selected);
        if (sourceSlot == null || destSlot == null) {
            return;
        }
        int syncId = this.mc.field_1724.field_7512.field_7763;
        this.mc.field_1761.method_2906(syncId, sourceSlot.field_7874, 0, class_1713.field_7790, (class_1657)this.mc.field_1724);
        this.mc.field_1761.method_2906(syncId, destSlot.field_7874, 0, class_1713.field_7790, (class_1657)this.mc.field_1724);
        this.lastMainhandTick = this.ticks;
    }

    private void maintainSlotLogic() {
        if (!((Boolean)this.slotLogic.get()).booleanValue()) {
            return;
        }
        int targetIndex = (Integer)this.slotLogicSlot.get() - 1;
        if (!this.mc.field_1724.method_31548().method_5438(targetIndex).method_7960()) {
            return;
        }
        int sinceLast = Integer.MAX_VALUE;
        if (this.lastSlotLogicTick != -1073741824) {
            sinceLast = this.ticks - this.lastSlotLogicTick;
        }
        if (sinceLast < Math.max(1, (Integer)this.delay.get())) {
            return;
        }
        int source = this.findSpareTotem(targetIndex);
        if (source < 0) {
            return;
        }
        class_1735 sourceSlot = this.resolveSlot(source);
        class_1735 destSlot = this.resolveSlot(targetIndex);
        if (sourceSlot == null || destSlot == null) {
            return;
        }
        int syncId = this.mc.field_1724.field_7512.field_7763;
        this.mc.field_1761.method_2906(syncId, sourceSlot.field_7874, 0, class_1713.field_7790, (class_1657)this.mc.field_1724);
        this.mc.field_1761.method_2906(syncId, destSlot.field_7874, 0, class_1713.field_7790, (class_1657)this.mc.field_1724);
        this.lastSlotLogicTick = this.ticks;
    }

    private int findOffhandSource() {
        if (((Boolean)this.plus.get()).booleanValue()) {
            int idx = (Integer)this.plusSlot.get() - 1;
            if (this.mc.field_1724.method_31548().method_5438(idx).method_31574(this.totemItem)) {
                return idx;
            }
        }
        return this.findInventoryTotem(-1);
    }

    private int findSpareTotem(int exclude) {
        int idx;
        if (((Boolean)this.plus.get()).booleanValue() && (idx = (Integer)this.plusSlot.get() - 1) != exclude && this.mc.field_1724.method_31548().method_5438(idx).method_31574(this.totemItem)) {
            return idx;
        }
        return this.findInventoryTotem(exclude);
    }

    private int findInventoryTotem(int exclude) {
        for (int i = 0; i < 36; ++i) {
            if (i == exclude || !this.mc.field_1724.method_31548().method_5438(i).method_31574(this.totemItem)) continue;
            return i;
        }
        return -1;
    }

    private int countTotems() {
        if (this.mc.field_1724 == null) {
            return 0;
        }
        int count = 0;
        for (int i = 0; i < 36; ++i) {
            class_1799 stack = this.mc.field_1724.method_31548().method_5438(i);
            if (!stack.method_31574(this.totemItem)) continue;
            count += stack.method_7947();
        }
        class_1799 off = this.mc.field_1724.method_6079();
        if (off.method_31574(this.totemItem)) {
            count += off.method_7947();
        }
        return count;
    }

    private class_1735 resolveSlot(int inventoryIndex) {
        class_1703 handler = this.mc.field_1724.field_7512;
        if (handler == null) {
            return null;
        }
        class_1661 inv = this.mc.field_1724.method_31548();
        for (class_1735 slot : handler.field_7761) {
            if (slot.field_7871 != inv || slot.method_34266() != inventoryIndex) continue;
            return slot;
        }
        return null;
    }

    private void notify(String message) {
        if (!((Boolean)this.chatFeedback.get()).booleanValue() || this.mc.field_1724 == null) {
            return;
        }
        this.mc.field_1724.method_7353((class_2561)class_2561.method_43470((String)"[AutoTotem] ").method_27692(this.formatting("AQUA")).method_10852((class_2561)class_2561.method_43470((String)message).method_27692(this.formatting("GREEN"))), false);
    }

    private class_124 formatting(String name) {
        for (class_124 value : class_124.values()) {
            if (!value.name().equals(name)) continue;
            return value;
        }
        throw new IllegalStateException("Missing Formatting " + name + ".");
    }
}


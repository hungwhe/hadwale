/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  meteordevelopment.meteorclient.events.game.OpenScreenEvent
 *  meteordevelopment.meteorclient.events.world.TickEvent$Pre
 *  meteordevelopment.meteorclient.settings.EnumSetting$Builder
 *  meteordevelopment.meteorclient.settings.IntSetting$Builder
 *  meteordevelopment.meteorclient.settings.ItemSetting$Builder
 *  meteordevelopment.meteorclient.settings.KeybindSetting$Builder
 *  meteordevelopment.meteorclient.settings.Setting
 *  meteordevelopment.meteorclient.settings.SettingGroup
 *  meteordevelopment.meteorclient.utils.misc.Keybind
 *  net.minecraft.class_1657
 *  net.minecraft.class_1703
 *  net.minecraft.class_1713
 *  net.minecraft.class_1722
 *  net.minecraft.class_1735
 *  net.minecraft.class_1792
 *  net.minecraft.class_1799
 *  net.minecraft.class_1802
 *  net.minecraft.class_488
 */
package com.pptaddon.addon.modules;

import com.pptaddon.addon.PPTAddon;
import com.pptaddon.addon.modules.PPTHandler;
import com.pptaddon.addon.modules.PPTModule;
import com.pptaddon.addon.modules.SetupModuleLogic;
import meteordevelopment.meteorclient.events.game.OpenScreenEvent;
import meteordevelopment.meteorclient.events.world.TickEvent;
import meteordevelopment.meteorclient.settings.EnumSetting;
import meteordevelopment.meteorclient.settings.IntSetting;
import meteordevelopment.meteorclient.settings.ItemSetting;
import meteordevelopment.meteorclient.settings.KeybindSetting;
import meteordevelopment.meteorclient.settings.Setting;
import meteordevelopment.meteorclient.settings.SettingGroup;
import meteordevelopment.meteorclient.utils.misc.Keybind;
import net.minecraft.class_1657;
import net.minecraft.class_1703;
import net.minecraft.class_1713;
import net.minecraft.class_1722;
import net.minecraft.class_1735;
import net.minecraft.class_1792;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_488;

public class PPTHopperSetup
extends PPTModule {
    private static final int HOPPER_SLOT_COUNT = 5;
    private static final int PLAYER_INVENTORY_SIZE = 36;
    private final SettingGroup sgGeneral;
    private final Setting<TriggerMode> mode;
    private final Setting<Keybind> fillKey;
    private final Setting<class_1792> item1;
    private final Setting<Integer> count1;
    private final Setting<class_1792> item2;
    private final Setting<Integer> count2;
    private final Setting<class_1792> item3;
    private final Setting<Integer> count3;
    private final Setting<class_1792> item4;
    private final Setting<Integer> count4;
    private final Setting<class_1792> item5;
    private final Setting<Integer> count5;
    private boolean pendingAutomaticSetup;
    private boolean keyWasPressed;

    public PPTHopperSetup() {
        super(PPTAddon.PPT_SPAWNER, "PPTHopperSetup", "Builds a saved five-slot hopper layout from items in your inventory.");
        this.sgGeneral = this.settings.getDefaultGroup();
        this.mode = this.sgGeneral.add((Setting)((EnumSetting.Builder)((EnumSetting.Builder)((EnumSetting.Builder)new EnumSetting.Builder().name("trigger-mode")).description("chon tu dong setup khi mo hoac dung phim tat de setup thu cong")).defaultValue((Object)TriggerMode.Auto)).build());
        this.fillKey = this.sgGeneral.add((Setting)((KeybindSetting.Builder)((KeybindSetting.Builder)((KeybindSetting.Builder)new KeybindSetting.Builder().name("setup-key")).description("ap dung layout hopper da cau hinh khi mo GUI")).visible(() -> this.mode.get() == TriggerMode.Keybind)).build());
        this.item1 = this.itemSetting(1);
        this.count1 = this.countSetting(1);
        this.item2 = this.itemSetting(2);
        this.count2 = this.countSetting(2);
        this.item3 = this.itemSetting(3);
        this.count3 = this.countSetting(3);
        this.item4 = this.itemSetting(4);
        this.count4 = this.countSetting(4);
        this.item5 = this.itemSetting(5);
        this.count5 = this.countSetting(5);
    }

    @Override
    public void onActivate() {
        super.onActivate();
        this.pendingAutomaticSetup = false;
        this.keyWasPressed = false;
    }

    @Override
    public void onDeactivate() {
        super.onDeactivate();
        this.pendingAutomaticSetup = false;
        this.keyWasPressed = false;
    }

    @PPTHandler
    public void onOpenScreen(OpenScreenEvent event) {
        if (!this.isActive() || this.mode.get() != TriggerMode.Auto) {
            return;
        }
        if (event.screen instanceof class_488) {
            this.pendingAutomaticSetup = true;
        }
    }

    @PPTHandler
    public void onTick(TickEvent.Pre event) {
        if (!this.isActive() || this.mc.field_1724 == null || this.mc.field_1761 == null) {
            return;
        }
        class_1703 class_17032 = this.mc.field_1724.field_7512;
        if (!(class_17032 instanceof class_1722)) {
            this.pendingAutomaticSetup = false;
            this.keyWasPressed = false;
            return;
        }
        class_1722 handler = (class_1722)class_17032;
        if (this.mode.get() == TriggerMode.Auto) {
            if (!this.pendingAutomaticSetup) {
                return;
            }
            this.pendingAutomaticSetup = false;
            this.applyLayout(handler);
            return;
        }
        boolean pressed = ((Keybind)this.fillKey.get()).isPressed();
        if (pressed && !this.keyWasPressed) {
            this.applyLayout(handler);
        }
        this.keyWasPressed = pressed;
    }

    private void applyLayout(class_1722 handler) {
        if (!handler.method_34255().method_7960()) {
            this.info("Clear the cursor before applying PPTHopperSetup.", new Object[0]);
            return;
        }
        class_1792[] items = new class_1792[]{(class_1792)this.item1.get(), (class_1792)this.item2.get(), (class_1792)this.item3.get(), (class_1792)this.item4.get(), (class_1792)this.item5.get()};
        int[] counts = new int[]{(Integer)this.count1.get(), (Integer)this.count2.get(), (Integer)this.count3.get(), (Integer)this.count4.get(), (Integer)this.count5.get()};
        for (int hopperSlot = 0; hopperSlot < 5; ++hopperSlot) {
            class_1792 item = items[hopperSlot];
            if (item == null || item == class_1802.field_8162) continue;
            this.fillSlot(handler, hopperSlot, item, counts[hopperSlot]);
        }
    }

    private void fillSlot(class_1722 handler, int hopperSlot, class_1792 item, int amount) {
        class_1799 destination = handler.method_7611(hopperSlot).method_7677();
        int remaining = SetupModuleLogic.requiredTransfer(destination.method_7960(), destination.method_31574(item), destination.method_7947(), amount, item.method_7882());
        if (remaining <= 0) {
            return;
        }
        for (int inventoryIndex = 0; inventoryIndex < 36 && remaining > 0; ++inventoryIndex) {
            int sourceSlotId;
            class_1799 source = this.mc.field_1724.method_31548().method_5438(inventoryIndex);
            if (!source.method_31574(item) || (sourceSlotId = this.findPlayerSlotId(handler, inventoryIndex)) < 0) continue;
            int sourceCount = source.method_7947();
            int transferred = Math.min(sourceCount, remaining);
            this.click(handler, sourceSlotId, 0);
            if (transferred == sourceCount) {
                this.click(handler, hopperSlot, 0);
                if (!handler.method_34255().method_7960()) {
                    this.click(handler, sourceSlotId, 0);
                }
            } else {
                for (int unit = 0; unit < transferred; ++unit) {
                    this.click(handler, hopperSlot, 1);
                }
                this.click(handler, sourceSlotId, 0);
            }
            remaining -= transferred;
        }
    }

    private int findPlayerSlotId(class_1722 handler, int inventoryIndex) {
        for (class_1735 slot : handler.field_7761) {
            if (slot.field_7871 != this.mc.field_1724.method_31548() || slot.method_34266() != inventoryIndex) continue;
            return slot.field_7874;
        }
        return -1;
    }

    private void click(class_1722 handler, int slotId, int button) {
        this.mc.field_1761.method_2906(handler.field_7763, slotId, button, class_1713.field_7790, (class_1657)this.mc.field_1724);
    }

    private Setting<class_1792> itemSetting(int slot) {
        return this.sgGeneral.add((Setting)((ItemSetting.Builder)((ItemSetting.Builder)((ItemSetting.Builder)new ItemSetting.Builder().name("hopper-slot-" + slot)).description("item duoc chon cho slot " + slot + ".")).defaultValue((Object)class_1802.field_8162)).build());
    }

    private Setting<Integer> countSetting(int slot) {
        return this.sgGeneral.add((Setting)((IntSetting.Builder)((IntSetting.Builder)((IntSetting.Builder)new IntSetting.Builder().name("slot-" + slot + "-amount")).description("so luong muc tieu cho hopper slot " + slot + ".")).defaultValue((Object)1)).min(1).max(64).sliderMax(64).build());
    }

    public static enum TriggerMode {
        Auto,
        Keybind;

    }
}


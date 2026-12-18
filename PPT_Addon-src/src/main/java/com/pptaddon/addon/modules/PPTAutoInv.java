/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  meteordevelopment.meteorclient.events.world.TickEvent$Pre
 *  meteordevelopment.meteorclient.settings.BoolSetting$Builder
 *  meteordevelopment.meteorclient.settings.IntSetting$Builder
 *  meteordevelopment.meteorclient.settings.Setting
 *  meteordevelopment.meteorclient.settings.SettingGroup
 *  meteordevelopment.meteorclient.utils.misc.input.Input
 *  net.minecraft.class_10185
 *  net.minecraft.class_1657
 *  net.minecraft.class_1713
 *  net.minecraft.class_1723
 *  net.minecraft.class_1735
 *  net.minecraft.class_1802
 *  net.minecraft.class_241
 *  net.minecraft.class_2596
 *  net.minecraft.class_2868
 *  net.minecraft.class_304
 *  net.minecraft.class_437
 *  net.minecraft.class_465
 *  net.minecraft.class_490
 *  net.minecraft.class_744
 *  net.minecraft.class_746
 *  org.lwjgl.glfw.GLFW
 */
package com.pptaddon.addon.modules;

import com.pptaddon.addon.PPTAddon;
import com.pptaddon.addon.modules.PPTHandler;
import com.pptaddon.addon.modules.PPTModule;
import meteordevelopment.meteorclient.events.world.TickEvent;
import meteordevelopment.meteorclient.settings.BoolSetting;
import meteordevelopment.meteorclient.settings.IntSetting;
import meteordevelopment.meteorclient.settings.Setting;
import meteordevelopment.meteorclient.settings.SettingGroup;
import meteordevelopment.meteorclient.utils.misc.input.Input;
import net.minecraft.class_10185;
import net.minecraft.class_1657;
import net.minecraft.class_1713;
import net.minecraft.class_1723;
import net.minecraft.class_1735;
import net.minecraft.class_1802;
import net.minecraft.class_241;
import net.minecraft.class_2596;
import net.minecraft.class_2868;
import net.minecraft.class_304;
import net.minecraft.class_437;
import net.minecraft.class_465;
import net.minecraft.class_490;
import net.minecraft.class_744;
import net.minecraft.class_746;
import org.lwjgl.glfw.GLFW;

public final class PPTAutoInv
extends PPTModule {
    private static final int OFFHAND_BUTTON = 40;
    public static PPTAutoInv INSTANCE;
    private final SettingGroup sgGeneral;
    private final Setting<Integer> targetHotbarSlot;
    private final Setting<Boolean> hideGui;
    private int delayTimer;
    private Stage stage;
    private LiveMovementInput movementInput;

    public PPTAutoInv() {
        super(PPTAddon.PPT_COMBAT, "ppt-auto-inv", "Tu refill Totem offhand + hotbar bang cach mo man hinh inventory (E) qua 5 buoc, an GUI dong thoi giu di chuyen duoc.");
        this.sgGeneral = this.settings.getDefaultGroup();
        this.targetHotbarSlot = this.sgGeneral.add((Setting)((IntSetting.Builder)((IntSetting.Builder)((IntSetting.Builder)new IntSetting.Builder().name("hotbar-slot")).description("Slot hotbar (1-9) can refill Totem of Undying.")).defaultValue((Object)1)).range(1, 9).sliderRange(1, 9).build());
        this.hideGui = this.sgGeneral.add((Setting)((BoolSetting.Builder)((BoolSetting.Builder)((BoolSetting.Builder)new BoolSetting.Builder().name("hide-gui")).description("An man hinh inventory (E / balo) trong luc dang refill (van tuong tac binh thuong o server), kem giu di chuyen duoc.")).defaultValue((Object)true)).build());
        this.stage = Stage.Idle;
        INSTANCE = this;
    }

    @Override
    public void onActivate() {
        this.delayTimer = 0;
        this.stage = Stage.Idle;
        super.onActivate();
    }

    @Override
    public void onDeactivate() {
        this.stage = Stage.Idle;
        this.restoreMovementInput();
        super.onDeactivate();
    }

    @PPTHandler
    private void onTick(TickEvent.Pre event) {
        if (this.mc.field_1724 == null || this.mc.method_1562() == null) {
            return;
        }
        this.maintainMovementWhileHidden();
        int totalTotems = this.countAllTotems();
        if (totalTotems <= 2) {
            if (this.stage != Stage.Idle && this.mc.field_1755 instanceof class_490) {
                this.mc.field_1724.method_7346();
            }
            this.stage = Stage.Idle;
            return;
        }
        boolean offhandEmpty = !this.mc.field_1724.method_6079().method_31574(class_1802.field_8288);
        int targetIdx = (Integer)this.targetHotbarSlot.get() - 1;
        boolean hotbarNeedsRefill = !this.mc.field_1724.method_31548().method_5438(targetIdx).method_31574(class_1802.field_8288);
        switch (this.stage.ordinal()) {
            case 0: {
                if (!offhandEmpty && !hotbarNeedsRefill) break;
                this.stage = Stage.Step1_Tap;
                break;
            }
            case 1: {
                int hotbarTotem = this.findHotbarTotem();
                if (offhandEmpty && hotbarTotem != -1) {
                    this.simulatePhysicalTap(hotbarTotem);
                    this.delayTimer = 1;
                }
                this.stage = Stage.Step2_Open;
                break;
            }
            case 2: {
                if (this.mc.field_1755 == null && this.hasSpareTotem()) {
                    this.mc.method_1507((class_437)new class_490((class_1657)this.mc.field_1724));
                    this.stage = Stage.Step3_Offhand;
                    this.delayTimer = 1;
                    break;
                }
                if (this.mc.field_1755 instanceof class_490) {
                    this.stage = Stage.Step3_Offhand;
                    break;
                }
                this.stage = Stage.Idle;
                break;
            }
            case 3: {
                if (offhandEmpty && this.hasSpareTotem()) {
                    this.handleReplenish(true, false);
                    this.delayTimer = 1;
                }
                this.stage = Stage.Step4_Hotbar;
                break;
            }
            case 4: {
                if (hotbarNeedsRefill && this.hasSpareTotem()) {
                    this.handleReplenish(false, true);
                    this.delayTimer = 1;
                }
                this.stage = Stage.Step5_Close;
                break;
            }
            case 5: {
                if (this.mc.field_1755 instanceof class_490) {
                    this.mc.field_1724.method_7346();
                }
                this.stage = Stage.Idle;
                this.delayTimer = 1;
            }
        }
    }

    private void handleReplenish(boolean offhand, boolean hotbar) {
        int totemSlot = this.findTotemInInventoryOnly();
        if (totemSlot == -1) {
            return;
        }
        this.simulateMouseOverSlot(totemSlot);
        if (offhand) {
            this.executeKeybindSwap(totemSlot, 40);
        } else if (hotbar) {
            this.executeKeybindSwap(totemSlot, (Integer)this.targetHotbarSlot.get() - 1);
        }
    }

    private void simulatePhysicalTap(int slot) {
        this.mc.field_1724.method_31548().method_61496(slot);
        this.mc.method_1562().method_52787((class_2596)new class_2868(slot));
    }

    private void simulateMouseOverSlot(int slotId) {
        class_437 screen = this.mc.field_1755;
        if (!(screen instanceof class_490)) {
            return;
        }
        class_490 inv = (class_490)screen;
        class_1735 slot = ((class_1723)inv.method_17577()).method_7611(slotId);
        if (slot == null) {
            return;
        }
        int guiLeft = (inv.field_22789 - 176) / 2;
        int guiTop = (inv.field_22790 - 166) / 2;
        double mouseX = guiLeft + slot.field_7873 + 10;
        double mouseY = guiTop + slot.field_7872 + 10;
        long handle = this.mc.method_22683().method_4490();
        double scale = (double)this.mc.method_22683().method_4480() / (double)inv.field_22789;
        GLFW.glfwSetCursorPos((long)handle, (double)(mouseX * scale), (double)(mouseY * scale));
    }

    private void executeKeybindSwap(int slotId, int button) {
        class_437 screen = this.mc.field_1755;
        if (!(screen instanceof class_490)) {
            return;
        }
        class_490 inv = (class_490)screen;
        class_1723 handler = (class_1723)inv.method_17577();
        this.mc.field_1761.method_2906(handler.field_7763, slotId, button, class_1713.field_7791, (class_1657)this.mc.field_1724);
    }

    private int countAllTotems() {
        int count = 0;
        for (int i = 0; i < 36; ++i) {
            if (!this.mc.field_1724.method_31548().method_5438(i).method_31574(class_1802.field_8288)) continue;
            ++count;
        }
        if (this.mc.field_1724.method_6079().method_31574(class_1802.field_8288)) {
            ++count;
        }
        return count;
    }

    private int findHotbarTotem() {
        for (int i = 0; i < 9; ++i) {
            if (!this.mc.field_1724.method_31548().method_5438(i).method_31574(class_1802.field_8288)) continue;
            return i;
        }
        return -1;
    }

    private int findTotemInInventoryOnly() {
        if (this.mc.field_1724.field_7498 == null) {
            return -1;
        }
        for (class_1735 slot : this.mc.field_1724.field_7498.field_7761) {
            if (slot.field_7874 < 9 || slot.field_7874 > 35 || !slot.method_7677().method_31574(class_1802.field_8288)) continue;
            return slot.field_7874;
        }
        return -1;
    }

    private boolean hasSpareTotem() {
        for (int i = 9; i < 36; ++i) {
            if (!this.mc.field_1724.method_31548().method_5438(i).method_31574(class_1802.field_8288)) continue;
            return true;
        }
        return false;
    }

    public static boolean shouldHideScreen(class_465<?> screen) {
        PPTAutoInv module = INSTANCE;
        return module != null && module.isActive() && (Boolean)module.hideGui.get() != false && module.stage != Stage.Idle && module.mc.field_1755 == screen;
    }

    private void maintainMovementWhileHidden() {
        boolean shouldOverride = this.isActive() && (Boolean)this.hideGui.get() != false && this.stage != Stage.Idle && this.mc.field_1755 instanceof class_465;
        class_746 player = this.mc.field_1724;
        if (!shouldOverride || player == null || player.field_3913 == null) {
            this.restoreMovementInput();
            return;
        }
        if (this.movementInput == null || player.field_3913 != this.movementInput) {
            this.movementInput = new LiveMovementInput(player.field_3913, player);
            player.field_3913 = this.movementInput;
        }
    }

    private void restoreMovementInput() {
        if (this.movementInput == null) {
            return;
        }
        if (this.mc.field_1724 != null && this.mc.field_1724.field_3913 == this.movementInput) {
            this.mc.field_1724.field_3913 = this.movementInput.delegate;
        }
        this.movementInput = null;
    }

    private static class_241 movementFor(class_10185 input) {
        float sideways = (input.comp_3161() ? 1.0f : 0.0f) - (input.comp_3162() ? 1.0f : 0.0f);
        float forward = (input.comp_3159() ? 1.0f : 0.0f) - (input.comp_3160() ? 1.0f : 0.0f);
        return new class_241(sideways, forward).method_35581();
    }

    private static enum Stage {
        Idle,
        Step1_Tap,
        Step2_Open,
        Step3_Offhand,
        Step4_Hotbar,
        Step5_Close;

    }

    private final class LiveMovementInput
    extends class_744 {
        private final class_744 delegate;
        private final class_746 player;

        private LiveMovementInput(class_744 delegate, class_746 player) {
            this.delegate = delegate;
            this.player = player;
            this.setState(delegate.field_54155, delegate.method_3128());
        }

        public void method_3129() {
            if (((PPTAutoInv)PPTAutoInv.this).mc.field_1724 != this.player || ((PPTAutoInv)PPTAutoInv.this).mc.field_1724.field_3913 != this) {
                return;
            }
            class_10185 live = new class_10185(Input.isPressed((class_304)((PPTAutoInv)PPTAutoInv.this).mc.field_1690.field_1894), Input.isPressed((class_304)((PPTAutoInv)PPTAutoInv.this).mc.field_1690.field_1881), Input.isPressed((class_304)((PPTAutoInv)PPTAutoInv.this).mc.field_1690.field_1913), Input.isPressed((class_304)((PPTAutoInv)PPTAutoInv.this).mc.field_1690.field_1849), Input.isPressed((class_304)((PPTAutoInv)PPTAutoInv.this).mc.field_1690.field_1903), Input.isPressed((class_304)((PPTAutoInv)PPTAutoInv.this).mc.field_1690.field_1832), Input.isPressed((class_304)((PPTAutoInv)PPTAutoInv.this).mc.field_1690.field_1867));
            this.setState(live, PPTAutoInv.movementFor(live));
        }

        private void setState(class_10185 input, class_241 movement) {
            this.field_54155 = input == null ? class_10185.field_54098 : input;
            this.field_55868 = movement == null ? class_241.field_1340 : movement;
        }
    }
}


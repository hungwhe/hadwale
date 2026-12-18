/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  meteordevelopment.meteorclient.events.world.TickEvent$Post
 *  meteordevelopment.meteorclient.settings.BoolSetting$Builder
 *  meteordevelopment.meteorclient.settings.IntSetting$Builder
 *  meteordevelopment.meteorclient.settings.Setting
 *  meteordevelopment.meteorclient.settings.SettingGroup
 *  meteordevelopment.meteorclient.utils.misc.input.Input
 *  meteordevelopment.meteorclient.utils.player.ChatUtils
 *  net.minecraft.class_10185
 *  net.minecraft.class_1657
 *  net.minecraft.class_1703
 *  net.minecraft.class_1713
 *  net.minecraft.class_1792
 *  net.minecraft.class_1799
 *  net.minecraft.class_1802
 *  net.minecraft.class_241
 *  net.minecraft.class_304
 *  net.minecraft.class_465
 *  net.minecraft.class_744
 *  net.minecraft.class_746
 */
package com.pptaddon.addon.modules;

import com.pptaddon.addon.PPTAddon;
import com.pptaddon.addon.modules.PPTHandler;
import com.pptaddon.addon.modules.PPTModule;
import java.util.EnumMap;
import java.util.Map;
import meteordevelopment.meteorclient.events.world.TickEvent;
import meteordevelopment.meteorclient.settings.BoolSetting;
import meteordevelopment.meteorclient.settings.IntSetting;
import meteordevelopment.meteorclient.settings.Setting;
import meteordevelopment.meteorclient.settings.SettingGroup;
import meteordevelopment.meteorclient.utils.misc.input.Input;
import meteordevelopment.meteorclient.utils.player.ChatUtils;
import net.minecraft.class_10185;
import net.minecraft.class_1657;
import net.minecraft.class_1703;
import net.minecraft.class_1713;
import net.minecraft.class_1792;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_241;
import net.minecraft.class_304;
import net.minecraft.class_465;
import net.minecraft.class_744;
import net.minecraft.class_746;

public final class PPTAutoBuyTotem
extends PPTModule {
    public static PPTAutoBuyTotem INSTANCE;
    private final SettingGroup sgGeneral;
    private final SettingGroup sgTotem;
    private final SettingGroup sgCrystal;
    private final SettingGroup sgObsidian;
    private final SettingGroup sgGlowstone;
    private final SettingGroup sgExpBottle;
    private final SettingGroup sgTiming;
    private final Setting<Boolean> silentBuy;
    private final Map<BuyMode, ModeConfig> configs;
    private final Setting<Integer> clickDelay;
    private final Setting<Integer> menuDelay;
    private BuyMode buyMode;
    private State state;
    private int waitTicks;
    private int clickTicks;
    private int buyTargetCount;
    private boolean shopSession;
    private LiveMovementInput movementInput;

    public PPTAutoBuyTotem() {
        super(PPTAddon.PPT_SPAWNER, "auto-buy-totem-logic", "Tu dong mua Totem/Crystal/Obsidian/Glowstone/Binh Exp khi kho sap het, khong can bam phim.");
        this.sgGeneral = this.settings.getDefaultGroup();
        this.sgTotem = this.settings.createGroup("Totem");
        this.sgCrystal = this.settings.createGroup("Crystal");
        this.sgObsidian = this.settings.createGroup("Obsidian");
        this.sgGlowstone = this.settings.createGroup("Glowstone");
        this.sgExpBottle = this.settings.createGroup("Exp Bottle");
        this.sgTiming = this.settings.createGroup("Timing");
        this.silentBuy = this.sgGeneral.add((Setting)((BoolSetting.Builder)((BoolSetting.Builder)((BoolSetting.Builder)new BoolSetting.Builder().name("silent-buy")).description("An man hinh shop luc dang mua, van di chuyen duoc binh thuong.")).defaultValue((Object)true)).build());
        this.configs = new EnumMap<BuyMode, ModeConfig>(BuyMode.class);
        this.clickDelay = this.sgTiming.add((Setting)((IntSetting.Builder)((IntSetting.Builder)((IntSetting.Builder)new IntSetting.Builder().name("click-delay")).description("So tick giua 2 lan bam mua.")).defaultValue((Object)1)).min(1).sliderMax(20).build());
        this.menuDelay = this.sgTiming.add((Setting)((IntSetting.Builder)((IntSetting.Builder)((IntSetting.Builder)new IntSetting.Builder().name("menu-delay")).description("So tick cho truoc khi bam sang slot menu tiep theo.")).defaultValue((Object)5)).min(0).sliderMax(40).build());
        this.buyMode = BuyMode.Totem;
        this.state = State.Idle;
        INSTANCE = this;
        this.configs.put(BuyMode.Totem, new ModeConfig(this.sgTotem, 13, 13, 23, true));
        this.configs.put(BuyMode.Crystal, new ModeConfig(this.sgCrystal, 0, 1, 2, true));
        this.configs.put(BuyMode.Obsidian, new ModeConfig(this.sgObsidian, 0, 1, 2, true));
        this.configs.put(BuyMode.Glowstone, new ModeConfig(this.sgGlowstone, 0, 1, 2, false));
        this.configs.put(BuyMode.ExpBottle, new ModeConfig(this.sgExpBottle, 0, 1, 2, false));
    }

    private static Setting<Integer> createSlotSetting(SettingGroup group, String name, String description, int defaultSlot) {
        return group.add((Setting)((IntSetting.Builder)((IntSetting.Builder)((IntSetting.Builder)new IntSetting.Builder().name(name)).description(description + " Slot tinh tu 0.")).defaultValue((Object)defaultSlot)).min(0).sliderMax(53).build());
    }

    @Override
    public void onActivate() {
        this.state = State.Idle;
        this.waitTicks = 0;
        this.clickTicks = 0;
        this.shopSession = false;
        super.onActivate();
    }

    @Override
    public void onDeactivate() {
        this.state = State.Idle;
        this.waitTicks = 0;
        this.clickTicks = 0;
        this.shopSession = false;
        this.restoreMovementInput();
        super.onDeactivate();
    }

    private boolean isModeEnabled(BuyMode mode) {
        return (Boolean)this.configs.get((Object)((Object)mode)).enabled.get();
    }

    private int getLowThreshold(BuyMode mode) {
        return (Integer)this.configs.get((Object)((Object)mode)).lowThreshold.get();
    }

    private int getBuyStacks(BuyMode mode) {
        return (Integer)this.configs.get((Object)((Object)mode)).buyStacks.get();
    }

    private int getFirstSlot() {
        return (Integer)this.configs.get((Object)((Object)this.buyMode)).firstSlot.get();
    }

    private int getSecondSlot() {
        return (Integer)this.configs.get((Object)((Object)this.buyMode)).secondSlot.get();
    }

    private int getBuySlot() {
        return (Integer)this.configs.get((Object)((Object)this.buyMode)).buySlot.get();
    }

    private int currentCount(BuyMode mode) {
        class_1792 item = mode.item();
        if (item == null || this.mc.field_1724 == null) {
            return 0;
        }
        int total = 0;
        for (int i = 0; i < 36; ++i) {
            class_1799 stack = this.mc.field_1724.method_31548().method_5438(i);
            if (stack.method_7960() || stack.method_7909() != item) continue;
            total += stack.method_7947();
        }
        return total;
    }

    private boolean isLow(BuyMode mode) {
        class_1792 item = mode.item();
        if (item == null || this.mc.field_1724 == null) {
            return false;
        }
        int threshold = this.getLowThreshold(mode);
        boolean foundAny = false;
        for (int i = 0; i < 36; ++i) {
            class_1799 stack = this.mc.field_1724.method_31548().method_5438(i);
            if (stack.method_7960() || stack.method_7909() != item) continue;
            foundAny = true;
            if (stack.method_7947() > threshold) continue;
            return true;
        }
        return !foundAny;
    }

    private int safeMaxCount(BuyMode mode) {
        class_1792 item = mode.item();
        return item != null ? item.method_7882() : 64;
    }

    private void beginBuying(BuyMode mode) {
        this.buyMode = mode;
        this.buyTargetCount = this.currentCount(mode) + this.getBuyStacks(mode) * this.safeMaxCount(mode);
        this.state = State.OpenShop;
        this.waitTicks = 0;
        this.clickTicks = 0;
        this.shopSession = false;
    }

    public static boolean shouldHideScreen(class_465<?> screen) {
        PPTAutoBuyTotem module = INSTANCE;
        return module != null && module.isActive() && (Boolean)module.silentBuy.get() != false && module.shopSession && module.mc.field_1755 == screen;
    }

    @PPTHandler
    private void onTick(TickEvent.Post event) {
        if (this.mc.field_1724 == null || this.mc.field_1687 == null || this.mc.field_1761 == null || this.mc.method_1562() == null) {
            return;
        }
        this.maintainMovementWhileHidden();
        block0 : switch (this.state.ordinal()) {
            case 0: {
                for (BuyMode mode : BuyMode.values()) {
                    if (!this.isModeEnabled(mode) || !this.isLow(mode)) continue;
                    this.beginBuying(mode);
                    break block0;
                }
                break;
            }
            case 1: {
                ChatUtils.sendPlayerMsg((String)"/shop");
                this.shopSession = true;
                this.waitTicks = 0;
                this.state = State.WaitFirstMenu;
                break;
            }
            case 2: {
                if (!(this.mc.field_1755 instanceof class_465)) {
                    this.waitTicks = 0;
                    return;
                }
                if (++this.waitTicks < (Integer)this.menuDelay.get()) {
                    return;
                }
                if (!this.clickSlot(this.getFirstSlot())) {
                    this.stopModule();
                    return;
                }
                this.waitTicks = 0;
                this.state = State.WaitSecondMenu;
                break;
            }
            case 3: {
                if (!(this.mc.field_1755 instanceof class_465)) {
                    this.waitTicks = 0;
                    return;
                }
                if (++this.waitTicks < (Integer)this.menuDelay.get()) {
                    return;
                }
                if (!this.clickSlot(this.getSecondSlot())) {
                    this.stopModule();
                    return;
                }
                this.waitTicks = 0;
                this.state = State.WaitBuyMenu;
                break;
            }
            case 4: {
                if (!(this.mc.field_1755 instanceof class_465)) {
                    this.waitTicks = 0;
                    return;
                }
                if (++this.waitTicks < (Integer)this.menuDelay.get()) {
                    return;
                }
                this.clickTicks = 0;
                this.state = State.Buying;
                break;
            }
            case 5: {
                if (!(this.mc.field_1755 instanceof class_465)) {
                    this.stopModule();
                    return;
                }
                if (this.isInventoryFull() || this.currentCount(this.buyMode) >= this.buyTargetCount) {
                    this.finishBuying();
                    return;
                }
                if (++this.clickTicks < (Integer)this.clickDelay.get()) break;
                this.clickTicks = 0;
                if (this.clickSlot(this.getBuySlot())) break;
                this.stopModule();
            }
        }
    }

    private boolean clickSlot(int slot) {
        if (this.mc.field_1724 == null || this.mc.field_1761 == null || !(this.mc.field_1755 instanceof class_465)) {
            return false;
        }
        class_1703 handler = this.mc.field_1724.field_7512;
        int slotCount = handler.field_7761.size();
        if (slot < 0 || slot >= slotCount) {
            return false;
        }
        this.mc.field_1761.method_2906(handler.field_7763, slot, 0, class_1713.field_7790, (class_1657)this.mc.field_1724);
        return true;
    }

    private boolean isInventoryFull() {
        for (int i = 0; i < 36; ++i) {
            class_1799 stack = this.mc.field_1724.method_31548().method_5438(i);
            if (!stack.method_7960()) continue;
            return false;
        }
        return true;
    }

    private void finishBuying() {
        if (this.mc.field_1755 instanceof class_465) {
            this.mc.method_1507(null);
        }
        this.state = State.Idle;
        this.shopSession = false;
    }

    private void stopModule() {
        if (this.mc.field_1755 instanceof class_465) {
            this.mc.method_1507(null);
        }
        this.state = State.Idle;
        this.shopSession = false;
    }

    public String getInfoString() {
        if (this.state == State.Idle) {
            return "Idle";
        }
        return switch (this.buyMode.ordinal()) {
            default -> throw new MatchException(null, null);
            case 0 -> "Totem";
            case 1 -> "Crystal";
            case 2 -> "Obsidian";
            case 3 -> "Glowstone";
            case 4 -> "ExpBottle";
        };
    }

    private void maintainMovementWhileHidden() {
        boolean shouldOverride = this.isActive() && (Boolean)this.silentBuy.get() != false && this.shopSession && this.mc.field_1755 instanceof class_465;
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

    private static enum BuyMode {
        Totem(class_1802.field_8288),
        Crystal(class_1802.field_8301),
        Obsidian(class_1802.field_8281),
        Glowstone(class_1802.field_8801),
        ExpBottle(class_1802.field_8287);

        private final class_1792 item;

        private BuyMode(class_1792 item) {
            this.item = item;
        }

        class_1792 item() {
            return this.item;
        }
    }

    private static enum State {
        Idle,
        OpenShop,
        WaitFirstMenu,
        WaitSecondMenu,
        WaitBuyMenu,
        Buying;

    }

    private static final class ModeConfig {
        final Setting<Boolean> enabled;
        final Setting<Integer> firstSlot;
        final Setting<Integer> secondSlot;
        final Setting<Integer> buySlot;
        final Setting<Integer> lowThreshold;
        final Setting<Integer> buyStacks;

        ModeConfig(SettingGroup group, int firstDefault, int secondDefault, int buyDefault, boolean enabledDefault) {
            this.enabled = group.add((Setting)((BoolSetting.Builder)((BoolSetting.Builder)((BoolSetting.Builder)new BoolSetting.Builder().name("enabled")).description("Bat tu dong mua loai nay.")).defaultValue((Object)enabledDefault)).build());
            this.firstSlot = PPTAutoBuyTotem.createSlotSetting(group, "first-slot", "Slot menu dau tien.", firstDefault);
            this.secondSlot = PPTAutoBuyTotem.createSlotSetting(group, "second-slot", "Slot menu thu hai.", secondDefault);
            this.buySlot = PPTAutoBuyTotem.createSlotSetting(group, "buy-slot", "Slot bam mua lien tuc.", buyDefault);
            this.lowThreshold = group.add((Setting)((IntSetting.Builder)((IntSetting.Builder)((IntSetting.Builder)new IntSetting.Builder().name("low-threshold")).description("Mua khi 1 stack con lai <= so nay.")).defaultValue((Object)20)).min(0).sliderMax(64).build());
            this.buyStacks = group.add((Setting)((IntSetting.Builder)((IntSetting.Builder)((IntSetting.Builder)new IntSetting.Builder().name("buy-stacks")).description("So stack can mua moi lan kich hoat.")).defaultValue((Object)1)).min(1).sliderMax(20).build());
        }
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
            if (((PPTAutoBuyTotem)PPTAutoBuyTotem.this).mc.field_1724 != this.player || ((PPTAutoBuyTotem)PPTAutoBuyTotem.this).mc.field_1724.field_3913 != this) {
                return;
            }
            class_10185 live = new class_10185(Input.isPressed((class_304)((PPTAutoBuyTotem)PPTAutoBuyTotem.this).mc.field_1690.field_1894), Input.isPressed((class_304)((PPTAutoBuyTotem)PPTAutoBuyTotem.this).mc.field_1690.field_1881), Input.isPressed((class_304)((PPTAutoBuyTotem)PPTAutoBuyTotem.this).mc.field_1690.field_1913), Input.isPressed((class_304)((PPTAutoBuyTotem)PPTAutoBuyTotem.this).mc.field_1690.field_1849), Input.isPressed((class_304)((PPTAutoBuyTotem)PPTAutoBuyTotem.this).mc.field_1690.field_1903), Input.isPressed((class_304)((PPTAutoBuyTotem)PPTAutoBuyTotem.this).mc.field_1690.field_1832), Input.isPressed((class_304)((PPTAutoBuyTotem)PPTAutoBuyTotem.this).mc.field_1690.field_1867));
            this.setState(live, PPTAutoBuyTotem.movementFor(live));
        }

        private void setState(class_10185 input, class_241 movement) {
            this.field_54155 = input == null ? class_10185.field_54098 : input;
            this.field_55868 = movement == null ? class_241.field_1340 : movement;
        }
    }
}


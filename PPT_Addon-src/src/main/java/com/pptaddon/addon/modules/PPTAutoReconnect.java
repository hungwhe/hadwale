/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  meteordevelopment.meteorclient.events.game.ReceiveMessageEvent
 *  meteordevelopment.meteorclient.events.world.TickEvent$Pre
 *  meteordevelopment.meteorclient.settings.BoolSetting$Builder
 *  meteordevelopment.meteorclient.settings.IntSetting$Builder
 *  meteordevelopment.meteorclient.settings.Setting
 *  meteordevelopment.meteorclient.settings.SettingGroup
 *  meteordevelopment.meteorclient.settings.StringSetting$Builder
 *  meteordevelopment.meteorclient.systems.modules.Module
 *  meteordevelopment.meteorclient.systems.modules.Modules
 *  meteordevelopment.meteorclient.systems.modules.misc.AutoReconnect
 *  meteordevelopment.meteorclient.utils.player.ChatUtils
 *  net.minecraft.class_1657
 *  net.minecraft.class_1703
 *  net.minecraft.class_1713
 *  net.minecraft.class_1799
 *  net.minecraft.class_310
 *  net.minecraft.class_437
 *  net.minecraft.class_476
 */
package com.pptaddon.addon.modules;

import com.pptaddon.addon.PPTAddon;
import com.pptaddon.addon.modules.PPTHandler;
import com.pptaddon.addon.modules.PPTModule;
import java.text.Normalizer;
import java.util.Locale;
import meteordevelopment.meteorclient.events.game.ReceiveMessageEvent;
import meteordevelopment.meteorclient.events.world.TickEvent;
import meteordevelopment.meteorclient.settings.BoolSetting;
import meteordevelopment.meteorclient.settings.IntSetting;
import meteordevelopment.meteorclient.settings.Setting;
import meteordevelopment.meteorclient.settings.SettingGroup;
import meteordevelopment.meteorclient.settings.StringSetting;
import meteordevelopment.meteorclient.systems.modules.Module;
import meteordevelopment.meteorclient.systems.modules.Modules;
import meteordevelopment.meteorclient.systems.modules.misc.AutoReconnect;
import meteordevelopment.meteorclient.utils.player.ChatUtils;
import net.minecraft.class_1657;
import net.minecraft.class_1703;
import net.minecraft.class_1713;
import net.minecraft.class_1799;
import net.minecraft.class_310;
import net.minecraft.class_437;
import net.minecraft.class_476;

public class PPTAutoReconnect
extends PPTModule {
    private static final long MENU_TIMEOUT_MS = 8000L;
    private static final long ANTIBOT_TIMEOUT_MS = 20000L;
    private static final long POST_VERIFY_WAIT_MS = 1500L;
    private static final long SPAWNER_RESTORE_SETTLE_MS = 2000L;
    private static final long GLOBAL_FLOW_TIMEOUT_MS = 180000L;
    private final class_310 mc = class_310.method_1551();
    private final SettingGroup sgGeneral = this.settings.getDefaultGroup();
    private final Setting<String> loginPassword = this.sgGeneral.add((Setting)((StringSetting.Builder)((StringSetting.Builder)((StringSetting.Builder)new StringSetting.Builder().name("login-password")).description("mat khau cho lenh /l")).defaultValue((Object)"")).build());
    private final Setting<Integer> actionDelayTicks = this.sgGeneral.add((Setting)((IntSetting.Builder)((IntSetting.Builder)((IntSetting.Builder)new IntSetting.Builder().name("click-delay-ticks")).description("thoi gian tre giua moi lenh va click")).defaultValue((Object)15)).min(15).max(40).build());
    private final Setting<Boolean> notifications = this.sgGeneral.add((Setting)((BoolSetting.Builder)((BoolSetting.Builder)((BoolSetting.Builder)new BoolSetting.Builder().name("notifications")).description("hien thi thong bao")).defaultValue((Object)true)).build());
    private State currentState = State.IDLE;
    private boolean verifySuccess = false;
    private boolean restoreSpawnerPending = false;
    private boolean spawnerWasActiveBeforeFlow = false;
    private long stateEnteredAtMs = 0L;
    private long loginSentAtMs = 0L;
    private long lastMenuSentAtMs = 0L;
    private long lastClickAtMs = 0L;
    private long restoreSpawnerAtMs = 0L;
    private long flowStartedAtMs = 0L;
    private static boolean initialized = false;

    public PPTAutoReconnect() {
        super(PPTAddon.PPT_SPAWNER, "Auto Login & Antibot & Auto Join", "nhan dien /dn, tu dong dang nhap, xu ly antibot");
    }

    public boolean isInLoginFlow() {
        return this.isActive() && this.currentState != State.IDLE;
    }

    public boolean isIdle() {
        return !this.isActive() || this.currentState == State.IDLE;
    }

    public boolean hasLoginPassword() {
        return this.loginPassword.get() != null && !((String)this.loginPassword.get()).trim().isEmpty();
    }

    public String getStateLabel() {
        if (!this.isActive()) {
            return "OFF";
        }
        if (this.currentState == State.WAITING_LOGIN_SUCCESS) {
            return "WAITING LOGIN";
        }
        if (this.currentState == State.WAITING_TO_RESTORE_SPAWNER && this.restoreSpawnerPending) {
            long remainingMs = Math.max(0L, this.restoreSpawnerAtMs - System.currentTimeMillis());
            return "RESTORE " + String.format(Locale.US, "%.1fs", (double)remainingMs / 1000.0);
        }
        return this.currentState.name().replace("_", " ");
    }

    @Override
    public void onActivate() {
        super.onActivate();
        this.resetFlowState();
        Module autoReconnect = Modules.get().get(AutoReconnect.class);
        if (autoReconnect != null && !autoReconnect.isActive()) {
            autoReconnect.toggle();
        }
    }

    @Override
    public void onDeactivate() {
        super.onDeactivate();
        this.restoreSpawnerOrder(true);
        this.resetFlowState();
    }

    @PPTHandler
    public void onReceiveMessage(ReceiveMessageEvent event) {
        if (!this.isActive()) {
            return;
        }
        String normalized = this.normalizeViet(event.getMessage().getString()).toLowerCase(Locale.ROOT);
        if (this.isMenuTriggerMessage(normalized)) {
            this.beginMenuFlowFromTrigger(normalized);
            return;
        }
        if (this.currentState == State.ANTIBOT_VERIFY && normalized.contains("xac minh thanh cong")) {
            this.verifySuccess = true;
            this.currentState = State.WAIT_AFTER_VERIFY;
            this.stateEnteredAtMs = System.currentTimeMillis();
            this.log("[AutoLogin] X\u00e1c minh antibot th\u00e0nh c\u00f4ng.");
            return;
        }
        if (this.currentState == State.WAITING_LOGIN_SUCCESS && normalized.contains("/dn")) {
            if (this.canUseChat() && System.currentTimeMillis() - this.loginSentAtMs >= Math.max(1500L, this.getActionDelayMs())) {
                this.sendLoginCommand();
                this.log("[AutoLogin] /dn xu\u1ea5t hi\u1ec7n l\u1ea1i, \u0111\u00e3 g\u1eedi l\u1ea1i /l.");
            }
            return;
        }
        if (this.currentState != State.IDLE) {
            return;
        }
        if (normalized.contains("dang nhap bang lenh") && normalized.contains("/dn")) {
            this.startLoginFlow();
        }
    }

    @PPTHandler
    public void onTick(TickEvent.Pre event) {
        if (!this.isActive()) {
            return;
        }
        if (this.currentState != State.IDLE && this.flowStartedAtMs > 0L && System.currentTimeMillis() - this.flowStartedAtMs >= 180000L) {
            this.warn("[AutoLogin] Flow timeout (3 min)! Forcing restore and returning to IDLE.");
            if (this.mc.field_1755 != null && this.mc.field_1724 != null) {
                this.mc.field_1724.method_7346();
            }
            this.restoreSpawnerOrder(true);
            this.resetFlowState();
            return;
        }
        switch (this.currentState.ordinal()) {
            case 0: {
                this.restoreSpawnerOrder(false);
                break;
            }
            case 1: {
                this.handleWaitingToSendLogin();
                break;
            }
            case 2: {
                break;
            }
            case 3: {
                this.handleSendingMenu();
                break;
            }
            case 4: {
                this.handleWaitForMenuGui();
                break;
            }
            case 5: {
                this.handleAntibotVerify();
                break;
            }
            case 6: {
                this.handleWaitAfterVerify();
                break;
            }
            case 7: {
                this.handleClickingFinalSlot();
                break;
            }
            case 8: {
                this.handleWaitingToRestoreSpawner();
            }
        }
    }

    private void startLoginFlow() {
        this.verifySuccess = false;
        this.lastClickAtMs = 0L;
        this.flowStartedAtMs = System.currentTimeMillis();
        this.stopSpawnerOrder();
        this.currentState = State.WAITING_TO_SEND_LOGIN;
        this.stateEnteredAtMs = System.currentTimeMillis();
        this.log("[AutoLogin] \u00d0\u00e3 ph\u00e1t hi\u1ec7n /dn. \u00d0ang ch\u1edd g\u1eedi /l.");
    }

    private void handleWaitingToSendLogin() {
        if (!this.canUseChat()) {
            return;
        }
        if (System.currentTimeMillis() - this.stateEnteredAtMs < this.getActionDelayMs()) {
            return;
        }
        this.sendLoginCommand();
        this.currentState = State.WAITING_LOGIN_SUCCESS;
        this.stateEnteredAtMs = this.loginSentAtMs;
        this.log("[AutoLogin] \u00d0\u00e3 g\u1eedi /l sau khi v\u00e0o game.");
    }

    private void handleSendingMenu() {
        if (!this.canUseChat()) {
            return;
        }
        if (System.currentTimeMillis() - this.stateEnteredAtMs < 2500L) {
            return;
        }
        ChatUtils.sendPlayerMsg((String)"/menu");
        this.verifySuccess = false;
        this.lastMenuSentAtMs = System.currentTimeMillis();
        this.lastClickAtMs = 0L;
        this.currentState = State.WAIT_FOR_MENU_GUI;
        this.stateEnteredAtMs = this.lastMenuSentAtMs;
        this.log("[AutoLogin] \u00d0\u00e3 g\u1eedi /menu.");
    }

    private void handleWaitForMenuGui() {
        class_437 class_4372 = this.mc.field_1755;
        if (!(class_4372 instanceof class_476)) {
            if (System.currentTimeMillis() - this.lastMenuSentAtMs >= 8000L) {
                this.currentState = State.SENDING_MENU;
                this.stateEnteredAtMs = System.currentTimeMillis();
            }
            return;
        }
        class_476 screen = (class_476)class_4372;
        if (this.hasAntibotSlot(screen)) {
            this.currentState = State.ANTIBOT_VERIFY;
            this.stateEnteredAtMs = System.currentTimeMillis();
            this.lastClickAtMs = 0L;
            this.log("[AutoLogin] Ph\u00e1t hi\u1ec7n antibot, b\u1eaft \u0111\u1ea7u x\u00e1c minh.");
        } else {
            this.currentState = State.CLICKING_FINAL_SLOT;
            this.stateEnteredAtMs = System.currentTimeMillis();
            this.lastClickAtMs = 0L;
        }
    }

    private void handleAntibotVerify() {
        class_437 class_4372 = this.mc.field_1755;
        if (!(class_4372 instanceof class_476)) {
            if (System.currentTimeMillis() - this.stateEnteredAtMs >= 8000L) {
                this.currentState = State.SENDING_MENU;
                this.stateEnteredAtMs = System.currentTimeMillis();
            }
            return;
        }
        class_476 screen = (class_476)class_4372;
        if (this.verifySuccess) {
            this.currentState = State.WAIT_AFTER_VERIFY;
            this.stateEnteredAtMs = System.currentTimeMillis();
            return;
        }
        if (System.currentTimeMillis() - this.stateEnteredAtMs >= 20000L) {
            if (this.mc.field_1724 != null) {
                this.mc.field_1724.method_7346();
            }
            this.currentState = State.SENDING_MENU;
            this.stateEnteredAtMs = System.currentTimeMillis();
            this.warn("[AutoLogin] Timeout antibot, th\u1eed l\u1ea1i /menu.");
            return;
        }
        if (!this.canClick()) {
            return;
        }
        if (System.currentTimeMillis() - this.lastClickAtMs < this.getClickDelayMs()) {
            return;
        }
        class_1703 handler = screen.method_17577();
        int slot = this.findVerifySlot(handler);
        if (slot == -1) {
            return;
        }
        this.mc.field_1761.method_2906(handler.field_7763, slot, 0, class_1713.field_7790, (class_1657)this.mc.field_1724);
        this.lastClickAtMs = System.currentTimeMillis();
    }

    private void handleWaitAfterVerify() {
        if (System.currentTimeMillis() - this.stateEnteredAtMs < 1500L) {
            return;
        }
        this.currentState = State.CLICKING_FINAL_SLOT;
        this.stateEnteredAtMs = System.currentTimeMillis();
        this.lastClickAtMs = 0L;
    }

    private void handleClickingFinalSlot() {
        class_437 class_4372 = this.mc.field_1755;
        if (!(class_4372 instanceof class_476)) {
            if (System.currentTimeMillis() - this.stateEnteredAtMs >= 8000L) {
                this.currentState = State.SENDING_MENU;
                this.stateEnteredAtMs = System.currentTimeMillis();
            }
            return;
        }
        class_476 screen = (class_476)class_4372;
        if (!this.canClick()) {
            return;
        }
        if (System.currentTimeMillis() - this.lastClickAtMs < this.getClickDelayMs()) {
            return;
        }
        class_1703 handler = screen.method_17577();
        if (handler.field_7761.size() <= 24) {
            if (System.currentTimeMillis() - this.stateEnteredAtMs >= 8000L) {
                this.currentState = State.SENDING_MENU;
                this.stateEnteredAtMs = System.currentTimeMillis();
            }
            return;
        }
        this.mc.field_1761.method_2906(handler.field_7763, 24, 0, class_1713.field_7790, (class_1657)this.mc.field_1724);
        this.lastClickAtMs = System.currentTimeMillis();
        this.verifySuccess = false;
        this.currentState = State.WAITING_TO_RESTORE_SPAWNER;
        this.stateEnteredAtMs = this.lastClickAtMs;
        this.restoreSpawnerAtMs = this.lastClickAtMs + 2000L;
        this.log("[AutoLogin] \u0110\u00e3 click slot 24.");
    }

    private void handleWaitingToRestoreSpawner() {
        if (System.currentTimeMillis() < this.restoreSpawnerAtMs) {
            return;
        }
        if (this.mc.field_1755 instanceof class_476) {
            if (this.mc.field_1724 != null && System.currentTimeMillis() - this.stateEnteredAtMs >= 8000L) {
                this.mc.field_1724.method_7346();
            }
            return;
        }
        if (!this.canUseChat()) {
            return;
        }
        this.restoreSpawnerOrder(false);
        this.currentState = State.IDLE;
        this.stateEnteredAtMs = System.currentTimeMillis();
        this.log("[AutoLogin] Ho\u00e0n t\u1ea5t flow \u0111\u0103ng nh\u1eadp.");
    }

    private void beginMenuFlowFromTrigger(String normalized) {
        if (this.isMenuFlowState(this.currentState)) {
            return;
        }
        this.stopSpawnerOrder();
        this.verifySuccess = false;
        this.lastClickAtMs = 0L;
        this.currentState = State.SENDING_MENU;
        this.stateEnteredAtMs = System.currentTimeMillis();
        this.log("[AutoLogin] Ph\u00e1t hi\u1ec7n chat trigger (" + this.getTriggerLabel(normalized) + "), b\u1eaft \u0111\u1ea7u m\u1edf /menu.");
    }

    private void sendLoginCommand() {
        String password = ((String)this.loginPassword.get()).trim();
        if (password.isBlank()) {
            this.warn("[AutoLogin] Ch\u01b0a nh\u1eadp m\u1eadt kh\u1ea9u! H\u00e3y \u0111i\u1ec1n v\u00e0o setting 'login-password'.");
            this.currentState = State.IDLE;
            this.stateEnteredAtMs = System.currentTimeMillis();
            return;
        }
        ChatUtils.sendPlayerMsg((String)("/l " + password));
        this.loginSentAtMs = System.currentTimeMillis();
    }

    private void stopSpawnerOrder() {
    }

    private void restoreSpawnerOrder(boolean forceNow) {
        if (!this.restoreSpawnerPending || !this.spawnerWasActiveBeforeFlow) {
            return;
        }
        if (!forceNow) {
            if (!this.canUseChat()) {
                return;
            }
            if (this.mc.field_1755 != null) {
                return;
            }
        }
        this.restoreSpawnerPending = false;
        this.spawnerWasActiveBeforeFlow = false;
        this.restoreSpawnerAtMs = 0L;
    }

    private boolean hasAntibotSlot(class_476 screen) {
        class_1703 handler = screen.method_17577();
        for (int i = 0; i < Math.min(handler.field_7761.size(), 54); ++i) {
            String name;
            class_1799 stack = handler.method_7611(i).method_7677();
            if (stack.method_7960() || !(name = this.normalizeViet(stack.method_7964().getString()).toLowerCase(Locale.ROOT)).contains("xac minh") && !name.contains("la nguoi") && !name.contains("verify")) continue;
            return true;
        }
        return false;
    }

    private int findVerifySlot(class_1703 handler) {
        for (int i = 0; i < Math.min(handler.field_7761.size(), 54); ++i) {
            String name;
            class_1799 stack = handler.method_7611(i).method_7677();
            if (stack.method_7960() || !(name = this.normalizeViet(stack.method_7964().getString()).toLowerCase(Locale.ROOT)).contains("xac minh") && !name.contains("la nguoi") && !name.contains("verify")) continue;
            return i;
        }
        return -1;
    }

    private boolean isMenuTriggerMessage(String normalized) {
        return normalized.contains("dang nhap thanh cong, neu chua tao ma pin, hay vao") || normalized.contains("server con moi nen neu co") || normalized.contains("khong duoc phep ban cac vat pham");
    }

    private String getTriggerLabel(String normalized) {
        if (normalized.contains("dang nhap thanh cong, neu chua tao ma pin, hay vao")) {
            return "login-success";
        }
        if (normalized.contains("server con moi nen neu co")) {
            return "server-moi";
        }
        if (normalized.contains("khong duoc phep ban cac vat pham")) {
            return "khong-duoc-phep-ban";
        }
        return "unknown";
    }

    private boolean isMenuFlowState(State state) {
        return state == State.SENDING_MENU || state == State.WAIT_FOR_MENU_GUI || state == State.ANTIBOT_VERIFY || state == State.WAIT_AFTER_VERIFY || state == State.CLICKING_FINAL_SLOT;
    }

    private long getClickDelayMs() {
        return (long)((Integer)this.actionDelayTicks.get()).intValue() * 50L;
    }

    private long getActionDelayMs() {
        return (long)((Integer)this.actionDelayTicks.get()).intValue() * 50L;
    }

    private boolean canUseChat() {
        return this.mc.field_1724 != null && this.mc.field_1687 != null;
    }

    private boolean canClick() {
        return this.canUseChat() && this.mc.field_1761 != null;
    }

    private void resetFlowState() {
        this.currentState = State.IDLE;
        this.verifySuccess = false;
        this.stateEnteredAtMs = 0L;
        this.loginSentAtMs = 0L;
        this.lastMenuSentAtMs = 0L;
        this.lastClickAtMs = 0L;
        this.restoreSpawnerPending = false;
        this.spawnerWasActiveBeforeFlow = false;
        this.restoreSpawnerAtMs = 0L;
        this.flowStartedAtMs = 0L;
    }

    private String normalizeViet(String input) {
        if (input == null) {
            return "";
        }
        return Normalizer.normalize(input, Normalizer.Form.NFD).replaceAll("\\p{InCombiningDiacriticalMarks}+", "").replace("\u0111", "d").replace("\u0110", "D");
    }

    private void log(String msg) {
    }

    private void warn(String msg) {
    }

    public String getInfoString() {
        return this.isActive() ? this.getStateLabel() : null;
    }

    public static void init() {
        if (initialized) {
            return;
        }
        initialized = true;
    }

    private static enum State {
        IDLE,
        WAITING_TO_SEND_LOGIN,
        WAITING_LOGIN_SUCCESS,
        SENDING_MENU,
        WAIT_FOR_MENU_GUI,
        ANTIBOT_VERIFY,
        WAIT_AFTER_VERIFY,
        CLICKING_FINAL_SLOT,
        WAITING_TO_RESTORE_SPAWNER;

    }
}


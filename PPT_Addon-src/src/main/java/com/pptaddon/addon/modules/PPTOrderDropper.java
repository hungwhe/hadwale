/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  meteordevelopment.meteorclient.events.entity.EntityAddedEvent
 *  meteordevelopment.meteorclient.events.game.GameJoinedEvent
 *  meteordevelopment.meteorclient.events.game.GameLeftEvent
 *  meteordevelopment.meteorclient.events.game.ReceiveMessageEvent
 *  meteordevelopment.meteorclient.events.render.Render2DEvent
 *  meteordevelopment.meteorclient.events.world.TickEvent$Pre
 *  meteordevelopment.meteorclient.settings.BoolSetting$Builder
 *  meteordevelopment.meteorclient.settings.EnumSetting$Builder
 *  meteordevelopment.meteorclient.settings.IntSetting$Builder
 *  meteordevelopment.meteorclient.settings.ItemSetting$Builder
 *  meteordevelopment.meteorclient.settings.Setting
 *  meteordevelopment.meteorclient.settings.SettingGroup
 *  meteordevelopment.meteorclient.systems.modules.Module
 *  meteordevelopment.meteorclient.systems.modules.Modules
 *  meteordevelopment.meteorclient.systems.modules.misc.AutoReconnect
 *  net.fabricmc.fabric.api.client.screen.v1.ScreenEvents
 *  net.fabricmc.fabric.api.client.screen.v1.ScreenEvents$AfterInit
 *  net.fabricmc.fabric.api.client.screen.v1.ScreenEvents$AfterRender
 *  net.minecraft.class_1297
 *  net.minecraft.class_1542
 *  net.minecraft.class_1657
 *  net.minecraft.class_1703
 *  net.minecraft.class_1707
 *  net.minecraft.class_1713
 *  net.minecraft.class_1792
 *  net.minecraft.class_1799
 *  net.minecraft.class_1802
 *  net.minecraft.class_310
 *  net.minecraft.class_332
 *  net.minecraft.class_437
 *  net.minecraft.class_465
 */
package com.pptaddon.addon.modules;

import com.pptaddon.addon.PPTAddon;
import com.pptaddon.addon.modules.OrderDropperLogic;
import com.pptaddon.addon.modules.PPTAutoReconnect;
import com.pptaddon.addon.modules.PPTHandler;
import com.pptaddon.addon.modules.PPTModule;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.WeakHashMap;
import meteordevelopment.meteorclient.events.entity.EntityAddedEvent;
import meteordevelopment.meteorclient.events.game.GameJoinedEvent;
import meteordevelopment.meteorclient.events.game.GameLeftEvent;
import meteordevelopment.meteorclient.events.game.ReceiveMessageEvent;
import meteordevelopment.meteorclient.events.render.Render2DEvent;
import meteordevelopment.meteorclient.events.world.TickEvent;
import meteordevelopment.meteorclient.settings.BoolSetting;
import meteordevelopment.meteorclient.settings.EnumSetting;
import meteordevelopment.meteorclient.settings.IntSetting;
import meteordevelopment.meteorclient.settings.ItemSetting;
import meteordevelopment.meteorclient.settings.Setting;
import meteordevelopment.meteorclient.settings.SettingGroup;
import meteordevelopment.meteorclient.systems.modules.Module;
import meteordevelopment.meteorclient.systems.modules.Modules;
import meteordevelopment.meteorclient.systems.modules.misc.AutoReconnect;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.minecraft.class_1297;
import net.minecraft.class_1542;
import net.minecraft.class_1657;
import net.minecraft.class_1703;
import net.minecraft.class_1707;
import net.minecraft.class_1713;
import net.minecraft.class_1792;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_310;
import net.minecraft.class_332;
import net.minecraft.class_437;
import net.minecraft.class_465;

public class PPTOrderDropper
extends PPTModule {
    private static final int OPEN_ORDERS_SLOT = 51;
    private static final int FIRST_ORDER_SLOT = 0;
    private static final int LAST_ORDER_SLOT = 25;
    private static final int DROP_45_SLOT = 15;
    private static final int DROP_1_SLOT = 16;
    private static final long GUI_TIMEOUT_MS = 5000L;
    private static final int RECONNECT_FLOW_GRACE_TICKS = 80;
    private static final int HUD_BACKGROUND = -1273752556;
    private static final int HUD_ACCENT = -11141206;
    private static final int HUD_TEXT = -1;
    private static final int HUD_COUNT = -8847496;
    private static final int HUD_PROGRESS = -8856321;
    private final SettingGroup sgGeneral;
    private final SettingGroup sgHud;
    private final Setting<Integer> delay;
    private final Setting<Integer> dropDelay;
    private final Setting<Boolean> autoReconnect;
    private final Setting<DropMode> dropMode;
    private final Setting<CountMode> countMode;
    private final Setting<Integer> count;
    private final Setting<class_1792> selectedItem;
    private final Setting<Boolean> showHud;
    private final OrderDropperLogic.TickDelay stateDelay;
    private final OrderDropperLogic.ConfirmationGate dropConfirmation;
    private final Map<Integer, Integer> nearbyItemBaseline;
    private final Set<Integer> exhaustedListingSlots;
    private final Set<class_437> hudRegisteredScreens;
    private State state;
    private int currentListingSlot;
    private long stateEnteredAtMs;
    private long lastDropClickAtMs;
    private long sessionStartedAtMs;
    private long sessionFinishedAtMs;
    private long confirmedAttempts;
    private long droppedStacks;
    private long droppedItems;
    private DropMode pendingDropMode;
    private boolean reconnectFlowObserved;
    private int reconnectFlowWaitTicks;

    public PPTOrderDropper() {
        super(PPTAddon.PPT_SPAWNER, "Order Dropper", "Receives selected order items through the server GUI and tracks confirmed drops.");
        this.sgGeneral = this.settings.getDefaultGroup();
        this.sgHud = this.settings.createGroup("HUD");
        this.delay = this.sgGeneral.add((Setting)((IntSetting.Builder)((IntSetting.Builder)((IntSetting.Builder)new IntSetting.Builder().name("delay")).description("thoi gian tre (tick) ap dung doc lap sau moi trang thai dieu huong")).defaultValue((Object)10)).min(0).max(100).sliderMax(40).build());
        this.dropDelay = this.sgGeneral.add((Setting)((IntSetting.Builder)((IntSetting.Builder)((IntSetting.Builder)new IntSetting.Builder().name("drop-delay")).description("thoi gian tre toi thieu (ms) giua cac lan bam vut do tren GUI")).defaultValue((Object)1000)).min(0).max(60000).sliderMax(5000).build());
        this.autoReconnect = this.sgGeneral.add((Setting)((BoolSetting.Builder)((BoolSetting.Builder)((BoolSetting.Builder)((BoolSetting.Builder)new BoolSetting.Builder().name("auto-reconnect")).description("bat meteor autoreconnect va ppt dang nhap, sau do tiep tuc vut do")).defaultValue((Object)true)).onChanged(ignored -> this.onAutoReconnectChanged())).build());
        this.dropMode = this.sgGeneral.add((Setting)((EnumSetting.Builder)((EnumSetting.Builder)((EnumSetting.Builder)new EnumSetting.Builder().name("drop-mode")).description("chon xem moi lan xac nhan tu server la vut 45 stack hay 1 stack")).defaultValue((Object)DropMode.FortyFiveStacks)).build());
        this.countMode = this.sgGeneral.add((Setting)((EnumSetting.Builder)((EnumSetting.Builder)((EnumSetting.Builder)new EnumSetting.Builder().name("drop-count-mode")).description("vut cho den khi het do hoac dung lai sau mot so luong nhat dinh")).defaultValue((Object)CountMode.Infinity)).build());
        this.count = this.sgGeneral.add((Setting)((IntSetting.Builder)((IntSetting.Builder)((IntSetting.Builder)((IntSetting.Builder)new IntSetting.Builder().name("count")).description("so luong lo hang duoc xac nhan truoc khi hoan thanh")).defaultValue((Object)10)).min(1).max(100000).sliderMax(100).visible(() -> this.countMode.get() == CountMode.MaxAttempt)).build());
        this.selectedItem = this.sgGeneral.add((Setting)((ItemSetting.Builder)((ItemSetting.Builder)((ItemSetting.Builder)new ItemSetting.Builder().name("select-item")).description("chon item o slot tu 0 den 25 de order")).defaultValue((Object)class_1802.field_8606)).build());
        this.showHud = this.sgHud.add((Setting)((BoolSetting.Builder)((BoolSetting.Builder)((BoolSetting.Builder)new BoolSetting.Builder().name("show-hud")).description("hien thi thong ke Order Dropper")).defaultValue((Object)true)).build());
        this.stateDelay = new OrderDropperLogic.TickDelay();
        this.dropConfirmation = new OrderDropperLogic.ConfirmationGate();
        this.nearbyItemBaseline = new HashMap<Integer, Integer>();
        this.exhaustedListingSlots = new HashSet<Integer>();
        this.hudRegisteredScreens = Collections.newSetFromMap(new WeakHashMap());
        this.state = State.Inactive;
        this.currentListingSlot = -1;
        this.pendingDropMode = DropMode.FortyFiveStacks;
        this.registerHandledScreenHud();
    }

    @Override
    public void onActivate() {
        super.onActivate();
        this.exhaustedListingSlots.clear();
        this.currentListingSlot = -1;
        this.lastDropClickAtMs = 0L;
        this.sessionStartedAtMs = System.currentTimeMillis();
        this.sessionFinishedAtMs = 0L;
        this.confirmedAttempts = 0L;
        this.droppedStacks = 0L;
        this.droppedItems = 0L;
        this.reconnectFlowObserved = false;
        this.reconnectFlowWaitTicks = 0;
        this.clearDropConfirmation();
        this.pendingDropMode = (DropMode)((Object)this.dropMode.get());
        this.stateDelay.clear();
        this.registerHudForScreen(this.mc.field_1755, this.mc);
        this.syncReconnectModules();
        this.beginOrderFlow();
    }

    @Override
    public void onDeactivate() {
        super.onDeactivate();
        this.state = State.Inactive;
        this.clearDropConfirmation();
        this.stateDelay.clear();
        this.reconnectFlowObserved = false;
        this.reconnectFlowWaitTicks = 0;
    }

    @PPTHandler
    public void onTick(TickEvent.Pre event) {
        if (this.state == State.Completed || this.state == State.Error || this.state == State.Inactive) {
            return;
        }
        if (this.mc.field_1724 == null || this.mc.field_1687 == null || this.mc.field_1761 == null) {
            return;
        }
        if (this.tickReconnectPause()) {
            return;
        }
        if (this.state == State.Dropping && this.pollDropConfirmation() && this.isTerminal()) {
            return;
        }
        if (this.countMode.get() == CountMode.MaxAttempt && this.confirmedAttempts >= (long)((Integer)this.count.get()).intValue()) {
            this.complete("Maximum confirmed attempts reached.");
            return;
        }
        if (!this.stateDelay.tick()) {
            return;
        }
        switch (this.state.ordinal()) {
            case 1: {
                this.beginOrderFlow();
                break;
            }
            case 2: {
                this.waitForOrderGui();
                break;
            }
            case 3: {
                this.findAndSelectItem();
                break;
            }
            case 4: {
                this.clickDropWhenReady();
                break;
            }
        }
    }

    @PPTHandler
    public void onGameLeft(GameLeftEvent event) {
        if (!this.isActive() || this.isTerminal() || !((Boolean)this.autoReconnect.get()).booleanValue()) {
            return;
        }
        this.state = State.WaitingReconnect;
        this.reconnectFlowObserved = false;
        this.reconnectFlowWaitTicks = 0;
        this.clearDropConfirmation();
        this.stateDelay.clear();
    }

    @PPTHandler
    public void onGameJoined(GameJoinedEvent event) {
        if (!this.isActive() || this.isTerminal()) {
            return;
        }
        this.syncReconnectModules();
        this.currentListingSlot = -1;
        this.lastDropClickAtMs = 0L;
        this.clearDropConfirmation();
        this.stateDelay.clear();
        this.reconnectFlowObserved = false;
        this.reconnectFlowWaitTicks = 0;
        if (((Boolean)this.autoReconnect.get()).booleanValue()) {
            this.state = State.WaitingReconnect;
        } else {
            this.state = State.SendOrder;
            this.stateEnteredAtMs = System.currentTimeMillis();
            this.stateDelay.arm((Integer)this.delay.get());
        }
    }

    @PPTHandler
    public void onEntityAdded(EntityAddedEvent event) {
        class_1297 class_12972;
        if (!this.isActive() || this.state != State.Dropping) {
            return;
        }
        if (this.mc.field_1724 == null || !((class_12972 = event.entity) instanceof class_1542)) {
            return;
        }
        class_1542 itemEntity = (class_1542)class_12972;
        class_1799 stack = itemEntity.method_6983();
        if (!this.dropConfirmation.confirm(stack.method_31574((class_1792)this.selectedItem.get()), OrderDropperLogic.isWithinDropRadius(itemEntity.method_5858((class_1297)this.mc.field_1724)))) {
            return;
        }
        this.recordConfirmedBatch();
    }

    private void recordConfirmedBatch() {
        this.nearbyItemBaseline.clear();
        OrderDropperLogic.BatchTotals totals = OrderDropperLogic.totalsForBatch(this.pendingDropMode == DropMode.FortyFiveStacks);
        ++this.confirmedAttempts;
        this.droppedStacks += totals.stacks();
        this.droppedItems += totals.items();
        if (this.countMode.get() == CountMode.MaxAttempt && this.confirmedAttempts >= (long)((Integer)this.count.get()).intValue()) {
            this.complete("Maximum confirmed attempts reached.");
        }
    }

    @PPTHandler
    public void onMessage(ReceiveMessageEvent event) {
        if (!this.isActive() || this.isTerminal()) {
            return;
        }
        if (!OrderDropperLogic.isOutOfStockMessage(event.getMessage().getString())) {
            return;
        }
        if (this.currentListingSlot < 0 || this.currentListingSlot > 25) {
            return;
        }
        this.exhaustedListingSlots.add(this.currentListingSlot);
        this.currentListingSlot = -1;
        this.clearDropConfirmation();
        this.beginOrderFlow();
    }

    @PPTHandler
    public void onRender2D(Render2DEvent event) {
        if (this.mc.field_1755 instanceof class_465) {
            return;
        }
        this.renderHud(event.drawContext);
    }

    public String getInfoString() {
        return this.isActive() ? this.stateLabel() : null;
    }

    private void beginOrderFlow() {
        if (this.mc.field_1724 == null || this.mc.field_1724.field_3944 == null) {
            this.state = State.SendOrder;
            this.stateEnteredAtMs = System.currentTimeMillis();
            this.stateDelay.arm((Integer)this.delay.get());
            return;
        }
        this.closeAllGui();
        this.currentListingSlot = -1;
        this.clearDropConfirmation();
        this.mc.field_1724.field_3944.method_45730("order");
        this.state = State.WaitOrderGui;
        this.stateEnteredAtMs = System.currentTimeMillis();
        this.stateDelay.arm((Integer)this.delay.get());
    }

    private void waitForOrderGui() {
        class_1707 container = this.currentContainer();
        if (container != null && container.field_7761.size() > 51) {
            this.click(container, 51);
            this.state = State.FindItem;
            this.stateEnteredAtMs = System.currentTimeMillis();
            this.stateDelay.arm((Integer)this.delay.get());
            return;
        }
        if (this.timedOut()) {
            this.beginOrderFlow();
        }
    }

    private void findAndSelectItem() {
        class_1707 container = this.currentContainer();
        if (container == null) {
            this.beginOrderFlow();
            return;
        }
        int lastSlot = Math.min(25, container.field_7761.size() - 1);
        int itemSlot = OrderDropperLogic.findFirstAvailableSlot(0, lastSlot, this.exhaustedListingSlots, slot -> container.method_7611(slot).method_7677().method_31574((class_1792)this.selectedItem.get()));
        if (itemSlot < 0) {
            this.complete("No unexhausted order listing remains for " + ((class_1792)this.selectedItem.get()).method_63680().getString() + ".");
            return;
        }
        this.currentListingSlot = itemSlot;
        this.click(container, itemSlot);
        this.state = State.Dropping;
        this.stateEnteredAtMs = System.currentTimeMillis();
        this.lastDropClickAtMs = 0L;
        this.clearDropConfirmation();
        this.stateDelay.arm((Integer)this.delay.get());
    }

    private void clickDropWhenReady() {
        int dropSlot;
        class_1707 container = this.currentContainer();
        if (container == null) {
            this.beginOrderFlow();
            return;
        }
        DropMode mode = (DropMode)((Object)this.dropMode.get());
        int n = dropSlot = mode == DropMode.FortyFiveStacks ? 15 : 16;
        if (container.field_7761.size() <= dropSlot) {
            if (this.timedOut()) {
                this.beginOrderFlow();
            }
            return;
        }
        long now = System.currentTimeMillis();
        if (this.lastDropClickAtMs > 0L && now - this.lastDropClickAtMs < (long)((Integer)this.dropDelay.get()).intValue()) {
            return;
        }
        this.pendingDropMode = mode;
        this.captureNearbyItemBaseline();
        this.dropConfirmation.open();
        this.click(container, dropSlot);
        this.lastDropClickAtMs = now;
        this.stateEnteredAtMs = now;
    }

    private boolean tickReconnectPause() {
        if (!((Boolean)this.autoReconnect.get()).booleanValue()) {
            if (this.state == State.WaitingReconnect) {
                this.reconnectFlowObserved = false;
                this.reconnectFlowWaitTicks = 0;
                this.beginOrderFlow();
                return true;
            }
            this.reconnectFlowObserved = false;
            this.reconnectFlowWaitTicks = 0;
            return false;
        }
        PPTAutoReconnect pptReconnect = (PPTAutoReconnect)Modules.get().get(PPTAutoReconnect.class);
        if (pptReconnect != null && !pptReconnect.isIdle()) {
            if (this.state != State.WaitingReconnect) {
                this.closeAllGui();
                this.clearDropConfirmation();
                this.stateDelay.clear();
            }
            this.state = State.WaitingReconnect;
            this.reconnectFlowObserved = true;
            this.reconnectFlowWaitTicks = 0;
            return true;
        }
        if (this.state != State.WaitingReconnect) {
            return false;
        }
        ++this.reconnectFlowWaitTicks;
        if (!this.reconnectFlowObserved && this.reconnectFlowWaitTicks < 80) {
            return true;
        }
        this.reconnectFlowObserved = false;
        this.reconnectFlowWaitTicks = 0;
        this.beginOrderFlow();
        return true;
    }

    private void onAutoReconnectChanged() {
        if (!this.isActive()) {
            return;
        }
        if (((Boolean)this.autoReconnect.get()).booleanValue()) {
            this.syncReconnectModules();
            return;
        }
        if (this.state == State.WaitingReconnect) {
            this.reconnectFlowObserved = false;
            this.reconnectFlowWaitTicks = 0;
            this.state = State.SendOrder;
            this.stateEnteredAtMs = System.currentTimeMillis();
            this.stateDelay.clear();
        }
    }

    private void syncReconnectModules() {
        PPTAutoReconnect pptReconnect;
        if (!this.isActive() || !((Boolean)this.autoReconnect.get()).booleanValue()) {
            return;
        }
        Module meteorReconnect = Modules.get().get(AutoReconnect.class);
        if (meteorReconnect != null && !meteorReconnect.isActive()) {
            meteorReconnect.toggle();
        }
        if ((pptReconnect = (PPTAutoReconnect)Modules.get().get(PPTAutoReconnect.class)) != null && !pptReconnect.isActive()) {
            pptReconnect.toggle();
        }
    }

    private void click(class_1707 container, int slot) {
        this.mc.field_1761.method_2906(container.field_7763, slot, 0, class_1713.field_7790, (class_1657)this.mc.field_1724);
    }

    private class_1707 currentContainer() {
        class_1707 container;
        class_1703 class_17032 = this.mc.field_1724.field_7512;
        return class_17032 instanceof class_1707 ? (container = (class_1707)class_17032) : null;
    }

    private boolean timedOut() {
        return System.currentTimeMillis() - this.stateEnteredAtMs >= 5000L;
    }

    private boolean isTerminal() {
        return this.state == State.Completed || this.state == State.Error || this.state == State.Inactive;
    }

    private void complete(String reason) {
        this.state = State.Completed;
        this.sessionFinishedAtMs = System.currentTimeMillis();
        this.clearDropConfirmation();
        this.stateDelay.clear();
        this.closeAllGui();
        this.info(reason + " Order Dropper completed.", new Object[0]);
    }

    private void closeAllGui() {
        if (this.mc.field_1755 == null) {
            return;
        }
        if (this.mc.field_1724 != null && this.mc.field_1724.field_7512 != this.mc.field_1724.field_7498) {
            this.mc.field_1724.method_7346();
        } else {
            this.mc.method_1507(null);
        }
    }

    private void captureNearbyItemBaseline() {
        this.nearbyItemBaseline.clear();
        this.nearbyItemBaseline.putAll(this.nearbySelectedItems());
    }

    private boolean pollDropConfirmation() {
        if (!this.dropConfirmation.isAwaiting()) {
            return false;
        }
        Map<Integer, Integer> current = this.nearbySelectedItems();
        if (!OrderDropperLogic.hasEntityDelta(this.nearbyItemBaseline, current)) {
            return false;
        }
        if (!this.dropConfirmation.confirm(true, true)) {
            return false;
        }
        this.recordConfirmedBatch();
        return true;
    }

    private Map<Integer, Integer> nearbySelectedItems() {
        HashMap<Integer, Integer> nearby = new HashMap<Integer, Integer>();
        if (this.mc.field_1724 == null || this.mc.field_1687 == null) {
            return nearby;
        }
        class_1792 target = (class_1792)this.selectedItem.get();
        for (class_1297 entity : this.mc.field_1687.method_18112()) {
            class_1542 itemEntity;
            if (!(entity instanceof class_1542) || !(itemEntity = (class_1542)entity).method_6983().method_31574(target) || !OrderDropperLogic.isWithinDropRadius(itemEntity.method_5858((class_1297)this.mc.field_1724))) continue;
            nearby.put(itemEntity.method_5628(), itemEntity.method_6983().method_7947());
        }
        return nearby;
    }

    private void clearDropConfirmation() {
        this.dropConfirmation.clear();
        this.nearbyItemBaseline.clear();
    }

    private long sessionElapsedMs() {
        if (this.sessionStartedAtMs <= 0L) {
            return 0L;
        }
        long end = this.sessionFinishedAtMs > 0L ? this.sessionFinishedAtMs : System.currentTimeMillis();
        return Math.max(0L, end - this.sessionStartedAtMs);
    }

    private void registerHandledScreenHud() {
        ScreenEvents.AFTER_INIT.register((Object)new ScreenEvents.AfterInit(){

            public void afterInit(class_310 client, class_437 screen, int scaledWidth, int scaledHeight) {
                PPTOrderDropper.this.registerHudForScreen(screen, client);
            }
        });
    }

    private void registerHudForScreen(class_437 screen, final class_310 client) {
        if (!(screen instanceof class_465) || !this.hudRegisteredScreens.add(screen)) {
            return;
        }
        ScreenEvents.afterRender((class_437)screen).register((Object)new ScreenEvents.AfterRender(){

            public void afterRender(class_437 renderedScreen, class_332 context, int mouseX, int mouseY, float tickDelta) {
                if (client.field_1755 == renderedScreen) {
                    PPTOrderDropper.this.renderHud(context);
                }
            }
        });
    }

    private void renderHud(class_332 context) {
        if (!this.isActive() || !((Boolean)this.showHud.get()).booleanValue() || this.mc.field_1724 == null || context == null) {
            return;
        }
        String[] lines = new String[]{"Uptime: " + this.formatDuration(this.sessionElapsedMs()), "Stacks Dropped: " + this.droppedStacks, "Items Dropped: " + this.droppedItems, "Progress: " + this.progressLabel()};
        int[] colors = new int[]{-1, -8847496, -8847496, -8856321};
        int padding = 4;
        int lineGap = 2;
        Objects.requireNonNull(this.mc.field_1772);
        int lineHeight = 9;
        int width = 0;
        for (String line : lines) {
            width = Math.max(width, this.mc.field_1772.method_1727(line));
        }
        int height = lines.length * lineHeight + (lines.length - 1) * lineGap + padding * 2 + 2;
        int x = this.mc.method_22683().method_4486() / 2 - (width += padding * 2) - 10;
        int y = this.mc.method_22683().method_4502() / 2 - height - 10;
        context.method_25294(x, y, x + width, y + height, -1273752556);
        context.method_25294(x, y, x + width, y + 2, -11141206);
        int textY = y + padding + 3;
        for (int i = 0; i < lines.length; ++i) {
            context.method_25303(this.mc.field_1772, lines[i], x + padding, textY, colors[i]);
            textY += lineHeight + lineGap;
        }
    }

    private String progressLabel() {
        String stateSuffix = " - " + this.stateLabel();
        if (this.countMode.get() == CountMode.Infinity) {
            String prefix = this.state == State.Completed ? "Completed - " : "";
            return prefix + this.confirmedAttempts + " / \u221e (N/A%)" + stateSuffix;
        }
        long target = ((Integer)this.count.get()).intValue();
        double percent = OrderDropperLogic.progressPercent(this.confirmedAttempts, target);
        String prefix = this.state == State.Completed ? "Completed - " : "";
        return String.format(Locale.ROOT, "%s%d / %d (%.1f%%)%s", prefix, this.confirmedAttempts, target, percent, stateSuffix);
    }

    private String formatDuration(long milliseconds) {
        long totalSeconds = milliseconds / 1000L;
        long hours = totalSeconds / 3600L;
        long minutes = totalSeconds % 3600L / 60L;
        long seconds = totalSeconds % 60L;
        if (hours > 0L) {
            return String.format(Locale.ROOT, "%dh %dm %ds", hours, minutes, seconds);
        }
        if (minutes > 0L) {
            return String.format(Locale.ROOT, "%dm %ds", minutes, seconds);
        }
        return seconds + "s";
    }

    private String stateLabel() {
        return switch (this.state.ordinal()) {
            default -> throw new MatchException(null, null);
            case 0 -> "Inactive";
            case 1 -> "Sending /order";
            case 2 -> "Opening Orders";
            case 3 -> "Selecting Item";
            case 4 -> {
                if (this.dropConfirmation.isAwaiting()) {
                    yield "Waiting Confirmation";
                }
                yield "Dropping";
            }
            case 5 -> "Auto Reconnect";
            case 6 -> "Completed";
            case 7 -> "Error";
        };
    }

    public static enum DropMode {
        FortyFiveStacks("45 Stacks"),
        OneStack("1 Stack");

        private final String title;

        private DropMode(String title) {
            this.title = title;
        }

        public String toString() {
            return this.title;
        }
    }

    public static enum CountMode {
        Infinity("Infinity"),
        MaxAttempt("Max Attempt");

        private final String title;

        private CountMode(String title) {
            this.title = title;
        }

        public String toString() {
            return this.title;
        }
    }

    private static enum State {
        Inactive,
        SendOrder,
        WaitOrderGui,
        FindItem,
        Dropping,
        WaitingReconnect,
        Completed,
        Error;

    }
}


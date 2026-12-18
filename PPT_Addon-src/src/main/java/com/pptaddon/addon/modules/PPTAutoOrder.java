/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  meteordevelopment.meteorclient.events.game.ReceiveMessageEvent
 *  meteordevelopment.meteorclient.events.packets.PacketEvent$Receive
 *  meteordevelopment.meteorclient.events.render.Render2DEvent
 *  meteordevelopment.meteorclient.events.world.TickEvent$Post
 *  meteordevelopment.meteorclient.settings.BoolSetting$Builder
 *  meteordevelopment.meteorclient.settings.EnumSetting$Builder
 *  meteordevelopment.meteorclient.settings.IntSetting$Builder
 *  meteordevelopment.meteorclient.settings.ItemSetting$Builder
 *  meteordevelopment.meteorclient.settings.Setting
 *  meteordevelopment.meteorclient.settings.SettingGroup
 *  meteordevelopment.meteorclient.settings.StringSetting$Builder
 *  net.fabricmc.fabric.api.client.screen.v1.ScreenEvents
 *  net.fabricmc.fabric.api.client.screen.v1.ScreenEvents$AfterInit
 *  net.fabricmc.fabric.api.client.screen.v1.ScreenEvents$AfterRender
 *  net.minecraft.class_1657
 *  net.minecraft.class_1703
 *  net.minecraft.class_1707
 *  net.minecraft.class_1713
 *  net.minecraft.class_1735
 *  net.minecraft.class_1792
 *  net.minecraft.class_1799
 *  net.minecraft.class_1802
 *  net.minecraft.class_2561
 *  net.minecraft.class_2596
 *  net.minecraft.class_2649
 *  net.minecraft.class_2653
 *  net.minecraft.class_310
 *  net.minecraft.class_332
 *  net.minecraft.class_437
 *  net.minecraft.class_465
 *  net.minecraft.class_476
 *  net.minecraft.class_640
 *  net.minecraft.class_7923
 *  net.minecraft.class_9290
 *  net.minecraft.class_9334
 */
package com.pptaddon.addon.modules;

import com.pptaddon.addon.PPTAddon;
import com.pptaddon.addon.modules.AutoOrderLogic;
import com.pptaddon.addon.modules.PPTHandler;
import com.pptaddon.addon.modules.PPTModule;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.WeakHashMap;
import meteordevelopment.meteorclient.events.game.ReceiveMessageEvent;
import meteordevelopment.meteorclient.events.packets.PacketEvent;
import meteordevelopment.meteorclient.events.render.Render2DEvent;
import meteordevelopment.meteorclient.events.world.TickEvent;
import meteordevelopment.meteorclient.settings.BoolSetting;
import meteordevelopment.meteorclient.settings.EnumSetting;
import meteordevelopment.meteorclient.settings.IntSetting;
import meteordevelopment.meteorclient.settings.ItemSetting;
import meteordevelopment.meteorclient.settings.Setting;
import meteordevelopment.meteorclient.settings.SettingGroup;
import meteordevelopment.meteorclient.settings.StringSetting;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.minecraft.class_1657;
import net.minecraft.class_1703;
import net.minecraft.class_1707;
import net.minecraft.class_1713;
import net.minecraft.class_1735;
import net.minecraft.class_1792;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_2561;
import net.minecraft.class_2596;
import net.minecraft.class_2649;
import net.minecraft.class_2653;
import net.minecraft.class_310;
import net.minecraft.class_332;
import net.minecraft.class_437;
import net.minecraft.class_465;
import net.minecraft.class_476;
import net.minecraft.class_640;
import net.minecraft.class_7923;
import net.minecraft.class_9290;
import net.minecraft.class_9334;

public final class PPTAutoOrder
extends PPTModule {
    private static final int MAX_STATE_TICKS = 200;
    private static final int MAX_PAGES_PER_PASS = 20;
    private static final int HUD_BACKGROUND = -1273752556;
    private static final int HUD_ACCENT = -11141206;
    private static final int HUD_TEXT = -1;
    private static final int HUD_MONEY = -8847496;
    private static final int HUD_STATE = -8856321;
    private final SettingGroup sgGeneral;
    private final SettingGroup sgWebhook;
    private final SettingGroup sgHud;
    private final Setting<class_1792> item;
    private final Setting<Boolean> clickCauldron;
    private final Setting<Boolean> webhook;
    private final Setting<String> webhookUrl;
    private final Setting<WebhookMode> webhookMode;
    private final Setting<Integer> sendOnMinute;
    private final Setting<Boolean> showHud;
    private final Set<class_437> hudRegisteredScreens;
    private final HttpClient httpClient;
    private final AutoOrderLogic.StackCounter stackCounter;
    private final AutoOrderLogic.MinuteSchedule minuteSchedule;
    private State state;
    private int delayTicks;
    private int stateTicks;
    private int pagesVisited;
    private String lastGuiTitle;
    private long sessionStartedAtMs;
    private double moneyEarned;
    private PendingTransfer pendingTransfer;

    public PPTAutoOrder() {
        super(PPTAddon.PPT_SPAWNER, "Auto-Order", "Repeatedly fulfills the highest-paying valid order for one selected item.");
        this.sgGeneral = this.settings.getDefaultGroup();
        this.sgWebhook = this.settings.createGroup("Webhook");
        this.sgHud = this.settings.createGroup("HUD");
        this.item = this.sgGeneral.add((Setting)((ItemSetting.Builder)((ItemSetting.Builder)((ItemSetting.Builder)new ItemSetting.Builder().name("item")).description("Item to fulfill. AIR waits without sending a command.")).defaultValue((Object)class_1802.field_8162)).build());
        this.clickCauldron = this.sgGeneral.add((Setting)((BoolSetting.Builder)((BoolSetting.Builder)((BoolSetting.Builder)new BoolSetting.Builder().name("click-cauldron")).description("mo view tim kiem order bang nut cai vac")).defaultValue((Object)true)).build());
        this.webhook = this.sgWebhook.add((Setting)((BoolSetting.Builder)((BoolSetting.Builder)((BoolSetting.Builder)new BoolSetting.Builder().name("webhook")).description("gui cap nhat session dat hang vao discord")).defaultValue((Object)false)).build());
        this.webhookUrl = this.sgWebhook.add((Setting)((StringSetting.Builder)((StringSetting.Builder)((StringSetting.Builder)((StringSetting.Builder)new StringSetting.Builder().name("webhook-url")).description("dia chi webhook discord")).defaultValue((Object)"")).visible(() -> this.webhook.get())).build());
        this.webhookMode = this.sgWebhook.add((Setting)((EnumSetting.Builder)((EnumSetting.Builder)((EnumSetting.Builder)((EnumSetting.Builder)new EnumSetting.Builder().name("webhook-mode")).description("gui sau moi don hang hoac sau moi vai phut")).defaultValue((Object)WebhookMode.SendOnMinute)).visible(() -> this.webhook.get())).build());
        this.sendOnMinute = this.sgWebhook.add((Setting)((IntSetting.Builder)((IntSetting.Builder)((IntSetting.Builder)((IntSetting.Builder)new IntSetting.Builder().name("send-on-minute")).description("so phut giua cac lan cap nhat webhook")).defaultValue((Object)5)).min(1).max(1440).sliderMax(60).visible(() -> (Boolean)this.webhook.get() != false && this.webhookMode.get() == WebhookMode.SendOnMinute)).build());
        this.showHud = this.sgHud.add((Setting)((BoolSetting.Builder)((BoolSetting.Builder)((BoolSetting.Builder)new BoolSetting.Builder().name("show-hud")).description("hien thi thong ke cua PPTAutoOrder")).defaultValue((Object)true)).build());
        this.hudRegisteredScreens = Collections.newSetFromMap(new WeakHashMap());
        this.httpClient = HttpClient.newHttpClient();
        this.stackCounter = new AutoOrderLogic.StackCounter();
        this.minuteSchedule = new AutoOrderLogic.MinuteSchedule();
        this.state = State.SelectItem;
        this.lastGuiTitle = "";
        this.registerHandledScreenHud();
    }

    @Override
    public void onActivate() {
        super.onActivate();
        this.sessionStartedAtMs = System.currentTimeMillis();
        this.moneyEarned = 0.0;
        this.stackCounter.reset();
        this.pendingTransfer = null;
        this.pagesVisited = 0;
        this.lastGuiTitle = "";
        this.minuteSchedule.reset(this.sessionStartedAtMs, (Integer)this.sendOnMinute.get());
        this.transition(this.item.get() == class_1802.field_8162 ? State.SelectItem : State.SendCommand, 0);
        this.registerHudForScreen(this.mc.field_1755, this.mc);
    }

    @Override
    public void onDeactivate() {
        this.pendingTransfer = null;
        this.state = State.Inactive;
        super.onDeactivate();
    }

    public String getInfoString() {
        return this.isActive() ? this.stateLabel() : null;
    }

    @PPTHandler
    private void onTick(TickEvent.Post event) {
        if (!this.isActive() || this.mc.field_1724 == null || this.mc.field_1687 == null || this.mc.field_1761 == null) {
            return;
        }
        this.tickWebhook();
        if (this.item.get() == class_1802.field_8162) {
            if (this.state != State.SelectItem) {
                this.closeContainer();
                this.pendingTransfer = null;
                this.transition(State.SelectItem, 0);
            }
            return;
        }
        if (this.state == State.SelectItem) {
            this.transition(State.SendCommand, 0);
        }
        if (this.delayTicks > 0) {
            --this.delayTicks;
            return;
        }
        ++this.stateTicks;
        if (this.stateTicks >= 200) {
            this.restartLoop();
            return;
        }
        switch (this.state.ordinal()) {
            case 2: {
                this.sendOrderCommand();
                break;
            }
            case 3: {
                this.waitForInitialGui();
                break;
            }
            case 4: {
                this.waitForSearchGui();
                break;
            }
            case 5: {
                this.searchCurrentPage();
                break;
            }
            case 6: {
                this.waitForNextPage();
                break;
            }
            case 7: {
                this.fillOrder();
                break;
            }
            case 8: {
                this.waitForConfirmGui();
                break;
            }
            case 9: {
                this.confirmOrder();
                break;
            }
            case 10: {
                this.waitForOrderClose();
                break;
            }
            case 11: {
                this.closeOrder();
                break;
            }
        }
    }

    @PPTHandler
    private void onPacket(PacketEvent.Receive event) {
        if (this.pendingTransfer == null) {
            return;
        }
        class_2596 class_25962 = event.packet;
        if (class_25962 instanceof class_2653) {
            class_2653 packet = (class_2653)class_25962;
            int syncId = packet.method_11452();
            int revision = packet.method_37439();
            if (syncId == this.pendingTransfer.syncId && revision >= this.pendingTransfer.baseRevision && this.pendingTransfer.accounting.hasSlot(packet.method_11450())) {
                int currentCount = packet.method_11449().method_31574((class_1792)this.item.get()) ? packet.method_11449().method_7947() : 0;
                this.stackCounter.addConfirmedItems(this.pendingTransfer.accounting.reconcileSlot(packet.method_11450(), currentCount));
            }
        } else {
            class_2596 currentCount = event.packet;
            if (currentCount instanceof class_2649) {
                class_2649 packet = (class_2649)currentCount;
                int syncId = packet.comp_3837();
                int revision = packet.comp_3838();
                if (syncId == this.pendingTransfer.syncId && revision >= this.pendingTransfer.baseRevision) {
                    HashMap<Integer, Integer> authoritativeCounts = new HashMap<Integer, Integer>();
                    for (int slot : this.pendingTransfer.accounting.slots()) {
                        class_1799 stack = slot >= 0 && slot < packet.comp_3839().size() ? (class_1799)packet.comp_3839().get(slot) : class_1799.field_8037;
                        authoritativeCounts.put(slot, stack.method_31574((class_1792)this.item.get()) ? stack.method_7947() : 0);
                    }
                    this.stackCounter.addConfirmedItems(this.pendingTransfer.accounting.reconcileAll(authoritativeCounts));
                }
            } else {
                return;
            }
        }
    }

    @PPTHandler
    private void onMessage(ReceiveMessageEvent event) {
        if (!this.isActive()) {
            return;
        }
        AutoOrderLogic.parseDelivery(event.getMessage().getString()).ifPresent(delivery -> {
            this.moneyEarned += delivery.money();
            if (((Boolean)this.webhook.get()).booleanValue() && this.webhookMode.get() == WebhookMode.SendOnOrder) {
                this.sendWebhook();
            }
            this.restartLoop();
        });
    }

    @PPTHandler
    private void onRender2D(Render2DEvent event) {
        if (this.mc.field_1755 instanceof class_465) {
            return;
        }
        this.renderHud(event.drawContext);
    }

    private void sendOrderCommand() {
        this.closeContainer();
        String commandItem = AutoOrderLogic.commandName(class_7923.field_41178.method_10221((Object)((class_1792)this.item.get())).toString());
        if (commandItem.isBlank() || this.item.get() == class_1802.field_8162) {
            this.transition(State.SelectItem, 0);
            return;
        }
        this.mc.field_1724.field_3944.method_45730("order " + commandItem);
        this.pagesVisited = 0;
        this.transition(State.WaitInitialGui, this.smartDelay());
    }

    private void waitForInitialGui() {
        class_1707 handler = this.currentContainer();
        if (handler == null) {
            return;
        }
        if (!((Boolean)this.clickCauldron.get()).booleanValue()) {
            this.transition(State.SearchPage, this.smartDelay());
            return;
        }
        for (int slot = 0; slot < handler.field_7761.size(); ++slot) {
            if (!handler.method_7611(slot).method_7677().method_31574(class_1802.field_8638)) continue;
            this.click(handler, slot, class_1713.field_7790);
            this.closeContainer();
            this.transition(State.WaitSearchGui, this.smartDelay() * 3);
            return;
        }
        this.transition(State.SearchPage, this.smartDelay());
    }

    private void waitForSearchGui() {
        if (this.currentContainer() != null) {
            this.transition(State.SearchPage, this.smartDelay());
        }
    }

    private void searchCurrentPage() {
        class_1707 handler = this.currentContainer();
        if (handler == null) {
            this.restartLoop();
            return;
        }
        int candidate = this.findBestCandidate(handler);
        if (candidate >= 0) {
            this.pagesVisited = 0;
            this.click(handler, candidate, class_1713.field_7790);
            this.transition(State.FillOrder, this.smartDelay());
            return;
        }
        if (handler.field_7761.size() > 53 && !handler.method_7611(53).method_7677().method_7960() && this.pagesVisited++ < 20) {
            this.click(handler, 53, class_1713.field_7790);
            this.lastGuiTitle = this.currentGuiTitle();
            this.transition(State.WaitPage, this.smartDelay());
            return;
        }
        this.restartLoop();
    }

    private void waitForNextPage() {
        class_437 class_4372 = this.mc.field_1755;
        if (!(class_4372 instanceof class_476)) {
            this.restartLoop();
            return;
        }
        class_476 screen = (class_476)class_4372;
        String newTitle = PPTAutoOrder.cleanTitle(screen.method_25440().getString());
        if (!newTitle.equals(this.lastGuiTitle)) {
            this.lastGuiTitle = newTitle;
            this.transition(State.SearchPage, 1);
        } else {
            this.delayTicks = 1;
        }
    }

    private void fillOrder() {
        class_437 class_4372 = this.mc.field_1755;
        if (!(class_4372 instanceof class_476)) {
            this.restartLoop();
            return;
        }
        class_476 screen = (class_476)class_4372;
        String guiTitle = PPTAutoOrder.cleanTitle(screen.method_25440().getString());
        if (!PPTAutoOrder.isExactFillGuiTitle(guiTitle)) {
            this.restartLoop();
            return;
        }
        class_1707 handler = (class_1707)screen.method_17577();
        boolean guiHasEmpty = false;
        int containerLimit = Math.min(54, handler.field_7761.size());
        for (int slotIndex = 0; slotIndex < containerLimit; ++slotIndex) {
            class_1735 slot = handler.method_7611(slotIndex);
            if (slot.field_7871 == this.mc.field_1724.method_31548() || !slot.method_7677().method_7960()) continue;
            guiHasEmpty = true;
            break;
        }
        if (!guiHasEmpty) {
            this.closeContainer();
            this.transition(State.WaitConfirmGui, this.smartDelay() * 5);
            return;
        }
        Map<Integer, Integer> beforeBySlot = this.selectedPlayerItemCounts(handler);
        if (beforeBySlot.isEmpty()) {
            this.closeContainer();
            this.transition(State.WaitConfirmGui, this.smartDelay() * 5);
            return;
        }
        this.pendingTransfer = new PendingTransfer(handler.field_7763, handler.method_37421(), new AutoOrderLogic.ConfirmedTransfer(beforeBySlot));
        for (class_1735 slot : handler.field_7761) {
            if (slot.field_7871 != this.mc.field_1724.method_31548() || !slot.method_7677().method_31574((class_1792)this.item.get())) continue;
            this.mc.field_1761.method_2906(handler.field_7763, slot.field_7874, 0, class_1713.field_7794, (class_1657)this.mc.field_1724);
        }
        this.transition(State.FillOrder, this.smartDelay() * 2);
    }

    private void waitForConfirmGui() {
        if (this.currentContainer() != null) {
            this.transition(State.ConfirmOrder, this.smartDelay());
        }
    }

    private void confirmOrder() {
        class_1707 handler = this.currentContainer();
        if (handler == null) {
            this.transition(State.CloseOrder, 0);
            return;
        }
        if (handler.field_7761.size() > 16) {
            this.click(handler, 16, class_1713.field_7790);
            this.transition(State.WaitOrderClose, this.smartDelay());
            return;
        }
        this.transition(State.CloseOrder, 0);
    }

    private void waitForOrderClose() {
        class_437 class_4372 = this.mc.field_1755;
        if (class_4372 instanceof class_476) {
            class_476 screen = (class_476)class_4372;
            if (this.hasSelectedItem()) {
                String title = PPTAutoOrder.cleanTitle(screen.method_25440().getString());
                if (PPTAutoOrder.isFillGuiTitle(title)) {
                    this.transition(State.FillOrder, this.smartDelay());
                } else if (title.contains("(") && title.contains("/")) {
                    this.transition(State.SearchPage, this.smartDelay());
                } else {
                    this.delayTicks = this.smartDelay();
                }
            } else {
                this.closeContainer();
                this.transition(State.CloseOrder, this.smartDelay());
            }
        } else if (this.hasSelectedItem()) {
            this.transition(State.SendCommand, this.smartDelay());
        } else {
            this.delayTicks = this.smartDelay();
        }
    }

    private void closeOrder() {
        this.closeContainer();
        this.pendingTransfer = null;
        this.pagesVisited = 0;
        this.transition(this.item.get() == class_1802.field_8162 ? State.SelectItem : State.SendCommand, this.smartDelay());
    }

    private int findBestCandidate(class_1707 handler) {
        ArrayList<AutoOrderLogic.Candidate> candidates = new ArrayList<AutoOrderLogic.Candidate>();
        int limit = Math.min(45, handler.field_7761.size());
        for (int slot = 0; slot < limit; ++slot) {
            class_1799 stack = handler.method_7611(slot).method_7677();
            if (stack.method_7960() || !stack.method_31574((class_1792)this.item.get())) continue;
            List<String> lore = PPTAutoOrder.loreLines(stack);
            candidates.add(new AutoOrderLogic.Candidate(slot, AutoOrderLogic.remaining(lore), AutoOrderLogic.pricePerItem(lore)));
        }
        return AutoOrderLogic.bestSlot(candidates);
    }

    private static List<String> loreLines(class_1799 stack) {
        class_9290 lore = (class_9290)stack.method_58694(class_9334.field_49632);
        if (lore == null) {
            return Collections.emptyList();
        }
        ArrayList<String> lines = new ArrayList<String>();
        for (class_2561 line : lore.comp_2400()) {
            lines.add(line.getString());
        }
        return lines;
    }

    private Map<Integer, Integer> selectedPlayerItemCounts(class_1707 handler) {
        HashMap<Integer, Integer> counts = new HashMap<Integer, Integer>();
        for (class_1735 slot : handler.field_7761) {
            if (slot.field_7871 != this.mc.field_1724.method_31548() || !slot.method_7677().method_31574((class_1792)this.item.get())) continue;
            counts.put(slot.field_7874, slot.method_7677().method_7947());
        }
        return counts;
    }

    private boolean hasSelectedItem() {
        if (this.mc.field_1724 == null || this.item.get() == class_1802.field_8162) {
            return false;
        }
        for (int slot = 0; slot < this.mc.field_1724.method_31548().method_5439(); ++slot) {
            if (!this.mc.field_1724.method_31548().method_5438(slot).method_31574((class_1792)this.item.get())) continue;
            return true;
        }
        return false;
    }

    private String currentGuiTitle() {
        String string;
        class_437 class_4372 = this.mc.field_1755;
        if (class_4372 instanceof class_476) {
            class_476 screen = (class_476)class_4372;
            string = PPTAutoOrder.cleanTitle(screen.method_25440().getString());
        } else {
            string = "";
        }
        return string;
    }

    private static String cleanTitle(String title) {
        return title == null ? "" : title.replaceAll("\u00a7.", "");
    }

    private static boolean isExactFillGuiTitle(String title) {
        return title != null && title.contains("\u0299\u1ecf \u1d20\u1ead\u1d1b \u1d18\u029c\u1ea9\u1d0d \u1d20\u00e0\u1d0f \u0111\u1ec3 \u0262\u026a\u1d00\u1d0f");
    }

    private static boolean isFillGuiTitle(String title) {
        return title != null && title.contains("\u0299\u1ecf \u1d20\u1ead\u1d1b \u1d18\u029c\u1ea9\u1d0d");
    }

    private void restartLoop() {
        this.pendingTransfer = null;
        this.closeContainer();
        this.pagesVisited = 0;
        this.transition(this.item.get() == class_1802.field_8162 ? State.SelectItem : State.SendCommand, this.smartDelay() * 3);
    }

    private void transition(State next, int delay) {
        this.state = next;
        this.delayTicks = Math.max(0, delay);
        this.stateTicks = 0;
    }

    private int smartDelay() {
        int ping;
        if (this.mc.method_1562() == null || this.mc.field_1724 == null) {
            return 5;
        }
        class_640 entry = this.mc.method_1562().method_2871(this.mc.field_1724.method_5667());
        int n = ping = entry == null ? 100 : entry.method_2959();
        if (ping < 50) {
            return 2;
        }
        if (ping < 100) {
            return 3;
        }
        if (ping < 200) {
            return 5;
        }
        if (ping < 300) {
            return 8;
        }
        return 12;
    }

    private class_1707 currentContainer() {
        class_1707 handler;
        class_1703 class_17032 = this.mc.field_1724.field_7512;
        return class_17032 instanceof class_1707 ? (handler = (class_1707)class_17032) : null;
    }

    private void click(class_1707 handler, int slot, class_1713 action) {
        if (slot < 0 || slot >= handler.field_7761.size()) {
            return;
        }
        this.mc.field_1761.method_2906(handler.field_7763, slot, 0, action, (class_1657)this.mc.field_1724);
    }

    private void closeContainer() {
        if (this.mc.field_1724 != null && this.mc.field_1755 instanceof class_476) {
            this.mc.field_1724.method_7346();
        }
    }

    private void tickWebhook() {
        if (!((Boolean)this.webhook.get()).booleanValue() || ((String)this.webhookUrl.get()).isBlank() || this.webhookMode.get() != WebhookMode.SendOnMinute) {
            return;
        }
        if (this.minuteSchedule.takeIfDue(System.currentTimeMillis(), (Integer)this.sendOnMinute.get())) {
            this.sendWebhook();
        }
    }

    private void sendWebhook() {
        String url = ((String)this.webhookUrl.get()).trim();
        if (!((Boolean)this.webhook.get()).booleanValue() || url.isBlank()) {
            return;
        }
        String json = "{\"embeds\":[{\"title\":\"Order Session\",\"color\":5635925,\"fields\":[" + PPTAutoOrder.field("Uptime", PPTAutoOrder.formatDuration(this.sessionElapsedMs())) + "," + PPTAutoOrder.field("Stacks Ordered", Long.toString(this.stackCounter.stacks())) + "," + PPTAutoOrder.field("Money Earned", PPTAutoOrder.formatMoney(this.moneyEarned)) + "]}]}";
        Thread.ofVirtual().name("order-session-webhook").start(() -> {
            try {
                HttpRequest request = HttpRequest.newBuilder().uri(URI.create(url)).header("Content-Type", "application/json").POST(HttpRequest.BodyPublishers.ofString(json)).build();
                this.httpClient.send(request, HttpResponse.BodyHandlers.discarding());
            }
            catch (Exception exception) {
                // empty catch block
            }
        });
    }

    private String stateLabel() {
        return switch (this.state.ordinal()) {
            default -> throw new MatchException(null, null);
            case 1 -> "Select Item";
            case 2 -> "Sending /order";
            case 3, 4 -> "Waiting GUI";
            case 5, 6 -> "Searching";
            case 7 -> "Delivering";
            case 8, 9, 10, 11 -> "Confirming";
            case 0 -> "Inactive";
        };
    }

    private void registerHandledScreenHud() {
        ScreenEvents.AFTER_INIT.register((Object)new ScreenEvents.AfterInit(){

            public void afterInit(class_310 client, class_437 screen, int scaledWidth, int scaledHeight) {
                PPTAutoOrder.this.registerHudForScreen(screen, client);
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
                    PPTAutoOrder.this.renderHud(context);
                }
            }
        });
    }

    private void renderHud(class_332 context) {
        if (!this.isActive() || !((Boolean)this.showHud.get()).booleanValue() || this.mc.field_1724 == null || context == null) {
            return;
        }
        String[] lines = new String[]{"Stacks Ordered: " + this.stackCounter.stacks(), "Money Earned: " + PPTAutoOrder.formatMoney(this.moneyEarned), "State: " + this.stateLabel(), "Uptime: " + PPTAutoOrder.formatDuration(this.sessionElapsedMs())};
        int[] colors = new int[]{-1, -8847496, -8856321, -1};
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

    private long sessionElapsedMs() {
        return this.sessionStartedAtMs <= 0L ? 0L : Math.max(0L, System.currentTimeMillis() - this.sessionStartedAtMs);
    }

    private static String formatDuration(long milliseconds) {
        long seconds = Math.max(0L, milliseconds / 1000L);
        return String.format(Locale.ROOT, "%02d:%02d:%02d", seconds / 3600L, seconds % 3600L / 60L, seconds % 60L);
    }

    private static String formatMoney(double value) {
        if (value >= 1.0E9) {
            return String.format(Locale.ROOT, "$%.2fB", value / 1.0E9);
        }
        if (value >= 1000000.0) {
            return String.format(Locale.ROOT, "$%.2fM", value / 1000000.0);
        }
        if (value >= 1000.0) {
            return String.format(Locale.ROOT, "$%.2fK", value / 1000.0);
        }
        return String.format(Locale.ROOT, "$%.0f", value);
    }

    private static String field(String name, String value) {
        return "{\"name\":\"" + PPTAutoOrder.escapeJson(name) + "\",\"value\":\"" + PPTAutoOrder.escapeJson(value) + "\",\"inline\":true}";
    }

    private static String escapeJson(String value) {
        return value.replace("\\", "\\\\").replace("\"", "\\\"").replace("\r", "\\r").replace("\n", "\\n");
    }

    public static enum WebhookMode {
        SendOnOrder,
        SendOnMinute;

    }

    private static enum State {
        Inactive,
        SelectItem,
        SendCommand,
        WaitInitialGui,
        WaitSearchGui,
        SearchPage,
        WaitPage,
        FillOrder,
        WaitConfirmGui,
        ConfirmOrder,
        WaitOrderClose,
        CloseOrder;

    }

    private static final class PendingTransfer {
        private final int syncId;
        private final int baseRevision;
        private final AutoOrderLogic.ConfirmedTransfer accounting;

        private PendingTransfer(int syncId, int baseRevision, AutoOrderLogic.ConfirmedTransfer accounting) {
            this.syncId = syncId;
            this.baseRevision = baseRevision;
            this.accounting = accounting;
        }
    }
}


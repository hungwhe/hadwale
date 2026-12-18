/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  meteordevelopment.meteorclient.events.entity.player.PlayerTickMovementEvent
 *  meteordevelopment.meteorclient.events.entity.player.SendMovementPacketsEvent$Post
 *  meteordevelopment.meteorclient.events.game.OpenScreenEvent
 *  meteordevelopment.meteorclient.events.render.Render2DEvent
 *  meteordevelopment.meteorclient.events.render.Render3DEvent
 *  meteordevelopment.meteorclient.events.world.TickEvent$Pre
 *  meteordevelopment.meteorclient.gui.GuiTheme
 *  meteordevelopment.meteorclient.gui.widgets.WWidget
 *  meteordevelopment.meteorclient.gui.widgets.containers.WTable
 *  meteordevelopment.meteorclient.gui.widgets.pressable.WCheckbox
 *  meteordevelopment.meteorclient.renderer.ShapeMode
 *  meteordevelopment.meteorclient.settings.BoolSetting$Builder
 *  meteordevelopment.meteorclient.settings.IntSetting$Builder
 *  meteordevelopment.meteorclient.settings.Setting
 *  meteordevelopment.meteorclient.settings.SettingGroup
 *  meteordevelopment.meteorclient.utils.render.color.Color
 *  net.fabricmc.fabric.api.client.screen.v1.ScreenEvents
 *  net.fabricmc.fabric.api.client.screen.v1.ScreenEvents$AfterInit
 *  net.fabricmc.fabric.api.client.screen.v1.ScreenEvents$AfterRender
 *  net.minecraft.class_10185
 *  net.minecraft.class_1263
 *  net.minecraft.class_1268
 *  net.minecraft.class_1269
 *  net.minecraft.class_1297
 *  net.minecraft.class_1703
 *  net.minecraft.class_2246
 *  net.minecraft.class_2338
 *  net.minecraft.class_2374
 *  net.minecraft.class_238
 *  net.minecraft.class_2382
 *  net.minecraft.class_239
 *  net.minecraft.class_239$class_240
 *  net.minecraft.class_241
 *  net.minecraft.class_243
 *  net.minecraft.class_2586
 *  net.minecraft.class_2806
 *  net.minecraft.class_2818
 *  net.minecraft.class_310
 *  net.minecraft.class_332
 *  net.minecraft.class_3532
 *  net.minecraft.class_3959
 *  net.minecraft.class_3959$class_242
 *  net.minecraft.class_3959$class_3960
 *  net.minecraft.class_3965
 *  net.minecraft.class_437
 *  net.minecraft.class_465
 *  net.minecraft.class_638
 *  net.minecraft.class_744
 *  net.minecraft.class_746
 *  net.minecraft.class_8881
 *  net.minecraft.class_8887
 *  net.minecraft.class_8898
 */
package com.pptaddon.addon.modules;

import com.pptaddon.addon.PPTAddon;
import com.pptaddon.addon.modules.PPTHandler;
import com.pptaddon.addon.modules.PPTModule;
import com.pptaddon.addon.modules.SetupModuleLogic;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.WeakHashMap;
import meteordevelopment.meteorclient.events.entity.player.PlayerTickMovementEvent;
import meteordevelopment.meteorclient.events.entity.player.SendMovementPacketsEvent;
import meteordevelopment.meteorclient.events.game.OpenScreenEvent;
import meteordevelopment.meteorclient.events.render.Render2DEvent;
import meteordevelopment.meteorclient.events.render.Render3DEvent;
import meteordevelopment.meteorclient.events.world.TickEvent;
import meteordevelopment.meteorclient.gui.GuiTheme;
import meteordevelopment.meteorclient.gui.widgets.WWidget;
import meteordevelopment.meteorclient.gui.widgets.containers.WTable;
import meteordevelopment.meteorclient.gui.widgets.pressable.WCheckbox;
import meteordevelopment.meteorclient.renderer.ShapeMode;
import meteordevelopment.meteorclient.settings.BoolSetting;
import meteordevelopment.meteorclient.settings.IntSetting;
import meteordevelopment.meteorclient.settings.Setting;
import meteordevelopment.meteorclient.settings.SettingGroup;
import meteordevelopment.meteorclient.utils.render.color.Color;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.minecraft.class_10185;
import net.minecraft.class_1263;
import net.minecraft.class_1268;
import net.minecraft.class_1269;
import net.minecraft.class_1297;
import net.minecraft.class_1703;
import net.minecraft.class_2246;
import net.minecraft.class_2338;
import net.minecraft.class_2374;
import net.minecraft.class_238;
import net.minecraft.class_2382;
import net.minecraft.class_239;
import net.minecraft.class_241;
import net.minecraft.class_243;
import net.minecraft.class_2586;
import net.minecraft.class_2806;
import net.minecraft.class_2818;
import net.minecraft.class_310;
import net.minecraft.class_332;
import net.minecraft.class_3532;
import net.minecraft.class_3959;
import net.minecraft.class_3965;
import net.minecraft.class_437;
import net.minecraft.class_465;
import net.minecraft.class_638;
import net.minecraft.class_744;
import net.minecraft.class_746;
import net.minecraft.class_8881;
import net.minecraft.class_8887;
import net.minecraft.class_8898;

public class PPTCrafterSetup
extends PPTModule {
    private static final int CRAFTER_SLOT_COUNT = 9;
    private static final int SCREEN_OPEN_TIMEOUT_TICKS = 20;
    private static final Color SETUP_SIDE = new Color(40, 220, 100, 45);
    private static final Color SETUP_LINE = new Color(80, 255, 130, 220);
    private static final Color PENDING_SIDE = new Color(255, 210, 45, 45);
    private static final Color PENDING_LINE = new Color(255, 225, 70, 230);
    private static final int HUD_BACKGROUND = -1273752556;
    private static final int HUD_ACCENT = -11141206;
    private static final int HUD_SETUP = -8847496;
    private static final int HUD_PENDING = -9131;
    private final SettingGroup sgGeneral;
    private final SettingGroup sgPattern;
    private final SettingGroup sgHud;
    private final List<Setting<Boolean>> disabledSlots;
    private final Setting<Boolean> crafterAura;
    private final Setting<Integer> maxRenderCrafters;
    private final Setting<Boolean> showHud;
    private final Set<class_437> hudRegisteredScreens;
    private final Map<class_2338, Long> configuredCrafters;
    private final Set<class_2338> discoveredCrafters;
    private List<class_2338> loadedCrafters;
    private List<class_2338> renderedCrafters;
    private class_638 trackedWorld;
    private AuraState auraState;
    private class_2338 auraTarget;
    private boolean pendingPatternApply;
    private boolean closeAfterPatternApply;
    private long clientTick;
    private long screenTimeoutTick;
    private long closeScreenTick;
    private class_744 auraOriginalInput;
    private AuraInput auraInput;
    private AppliedAuraRotation appliedRotation;
    private AuraRotationPlan auraClickRotation;
    private int patternMask;

    public PPTCrafterSetup() {
        super(PPTAddon.PPT_SPAWNER, "PPTCrafterSetup", "Applies a saved 3x3 disabled-slot pattern and can configure nearby crafters automatically.");
        this.sgGeneral = this.settings.getDefaultGroup();
        this.sgPattern = this.settings.createGroup("Pattern");
        this.sgHud = this.settings.createGroup("HUD");
        this.disabledSlots = new ArrayList<Setting<Boolean>>(9);
        this.crafterAura = this.sgGeneral.add((Setting)((BoolSetting.Builder)((BoolSetting.Builder)((BoolSetting.Builder)new BoolSetting.Builder().name("crafter-aura")).description("lang le doi huong xoay de dieu chinh crafter ma khong xoay camera")).defaultValue((Object)false)).build());
        this.maxRenderCrafters = this.sgGeneral.add((Setting)((IntSetting.Builder)((IntSetting.Builder)((IntSetting.Builder)new IntSetting.Builder().name("max-render-crafter")).description("so luong crafter toi da de hien thi tren ESP, tracer va HUD")).defaultValue((Object)64)).range(1, 256).sliderRange(1, 128).build());
        this.showHud = this.sgHud.add((Setting)((BoolSetting.Builder)((BoolSetting.Builder)((BoolSetting.Builder)new BoolSetting.Builder().name("show-hud")).description("hien thi so luong crafter dang cho")).defaultValue((Object)true)).build());
        this.hudRegisteredScreens = Collections.newSetFromMap(new WeakHashMap());
        this.configuredCrafters = new HashMap<class_2338, Long>();
        this.discoveredCrafters = new HashSet<class_2338>();
        this.loadedCrafters = List.of();
        this.renderedCrafters = List.of();
        this.auraState = AuraState.Idle;
        this.screenTimeoutTick = -1L;
        this.closeScreenTick = -1L;
        for (int slot = 0; slot < 9; ++slot) {
            int displaySlot = slot + 1;
            this.disabledSlots.add((Setting<Boolean>)this.sgPattern.add((Setting)((BoolSetting.Builder)((BoolSetting.Builder)((BoolSetting.Builder)((BoolSetting.Builder)new BoolSetting.Builder().name("disabled-slot-" + displaySlot)).description("giu nguyen trang thai vo hieu hoa cho slot " + displaySlot + ".")).defaultValue((Object)false)).visible(() -> false)).build()));
        }
        this.patternMask = this.currentPatternMask();
        this.registerHandledScreenHud();
    }

    @Override
    public void onActivate() {
        super.onActivate();
        this.resetSession();
    }

    @Override
    public void onDeactivate() {
        super.onDeactivate();
        this.resetSession();
    }

    public WWidget getWidget(GuiTheme theme) {
        WTable root = theme.table();
        root.add((WWidget)theme.label("Crafter Pattern (checked = disabled)"));
        root.row();
        WTable patternGrid = theme.table();
        for (int row = 0; row < 3; ++row) {
            for (int column = 0; column < 3; ++column) {
                int slot = row * 3 + column;
                Setting<Boolean> setting = this.disabledSlots.get(slot);
                WCheckbox checkbox = (WCheckbox)patternGrid.add((WWidget)theme.checkbox(((Boolean)setting.get()).booleanValue())).widget();
                checkbox.action = () -> setting.set((Object)checkbox.checked);
            }
            patternGrid.row();
        }
        root.add((WWidget)patternGrid);
        return root;
    }

    @PPTHandler
    public void onOpenScreen(OpenScreenEvent event) {
        if (!this.isActive() || !(event.screen instanceof class_8898)) {
            return;
        }
        this.rememberOpenCrafter();
        this.pendingPatternApply = true;
        this.closeAfterPatternApply = (Boolean)this.crafterAura.get() != false && this.auraTarget != null && this.auraState == AuraState.WaitingForScreen;
    }

    @PPTHandler
    public void onTick(TickEvent.Pre event) {
        class_1703 class_17032;
        int nextPatternMask;
        if (!this.isActive()) {
            return;
        }
        ++this.clientTick;
        if (this.mc.field_1724 == null || this.mc.field_1687 == null || this.mc.field_1761 == null) {
            this.resetWorldState();
            return;
        }
        if (this.trackedWorld != this.mc.field_1687) {
            this.resetWorldState();
            this.trackedWorld = this.mc.field_1687;
        }
        if ((nextPatternMask = this.currentPatternMask()) != this.patternMask) {
            this.patternMask = nextPatternMask;
            this.configuredCrafters.clear();
            this.cancelAuraTarget();
        }
        this.refreshCrafters();
        if (this.pendingPatternApply && (class_17032 = this.mc.field_1724.field_7512) instanceof class_8881) {
            class_8881 handler = (class_8881)class_17032;
            this.applyPattern(handler);
        }
        if (this.closeScreenTick >= 0L && this.clientTick >= this.closeScreenTick) {
            this.finishAuraScreen();
            return;
        }
        if (!((Boolean)this.crafterAura.get()).booleanValue()) {
            this.cancelAuraTarget();
            this.restoreAuraInput();
            return;
        }
        this.ensureAuraInput();
        if (this.auraState == AuraState.WaitingForClick) {
            this.interactAuraTarget();
            return;
        }
        if (this.auraState == AuraState.WaitingForScreen) {
            if (this.clientTick >= this.screenTimeoutTick) {
                this.cancelAuraTarget();
            }
            return;
        }
        if (this.auraState == AuraState.WaitingForClose) {
            return;
        }
        if (this.mc.field_1755 != null) {
            return;
        }
        if (this.auraTarget == null) {
            this.auraTarget = this.findNextReachableCrafter();
            if (this.auraTarget == null) {
                this.auraState = AuraState.Idle;
                return;
            }
            this.auraState = AuraState.Rotating;
        }
    }

    @PPTHandler(priority=90)
    public void onPlayerTickMovement(PlayerTickMovementEvent event) {
        if (!this.isActive() || !((Boolean)this.crafterAura.get()).booleanValue()) {
            return;
        }
        this.ensureAuraInput();
    }

    @PPTHandler(priority=-50)
    public void onSendMovementPacketsPost(SendMovementPacketsEvent.Post event) {
        AppliedAuraRotation applied = this.appliedRotation;
        if (applied == null) {
            return;
        }
        this.restoreAppliedRotation(applied);
        this.appliedRotation = null;
        if (!(this.isActive() && ((Boolean)this.crafterAura.get()).booleanValue() && this.auraState == AuraState.Rotating && this.auraTarget != null && this.auraTarget.equals((Object)applied.plan.target()))) {
            return;
        }
        this.auraClickRotation = applied.plan;
        this.auraState = AuraState.WaitingForClick;
    }

    @PPTHandler
    public void onRender3D(Render3DEvent event) {
        if (!this.isActive() || this.mc.field_1724 == null || this.mc.field_1687 == null) {
            return;
        }
        class_243 playerPos = this.mc.field_1724.method_30950(event.tickDelta);
        class_243 eye = new class_243(playerPos.field_1352, playerPos.field_1351 + (double)this.mc.field_1724.method_18381(this.mc.field_1724.method_18376()), playerPos.field_1350);
        if (this.mc.field_1690.method_31044().method_31034()) {
            eye = eye.method_1019(this.mc.field_1724.method_5720().method_1021(0.45));
        }
        for (class_2338 pos : this.renderedCrafters) {
            boolean configured = this.isConfigured(pos);
            event.renderer.box(pos, configured ? SETUP_SIDE : PENDING_SIDE, configured ? SETUP_LINE : PENDING_LINE, ShapeMode.Both, 0);
            if (configured) continue;
            class_243 center = class_243.method_24953((class_2382)pos);
            event.renderer.line(eye.field_1352, eye.field_1351, eye.field_1350, center.field_1352, center.field_1351, center.field_1350, PENDING_LINE);
        }
    }

    @PPTHandler
    public void onRender2D(Render2DEvent event) {
        if (this.mc.field_1755 instanceof class_465) {
            return;
        }
        this.renderHud(event.drawContext);
    }

    private void applyPattern(class_8881 handler) {
        this.pendingPatternApply = false;
        class_2338 setupPos = this.resolveOpenCrafterPos(handler);
        for (int slot = 0; slot < 9; ++slot) {
            boolean disabled = (Boolean)this.disabledSlots.get(slot).get();
            if (handler.method_54461(slot) == disabled) continue;
            boolean enabled = SetupModuleLogic.crafterSlotEnabled(disabled);
            handler.method_54458(slot, enabled);
            this.mc.field_1761.method_54634(slot, handler.field_7763, enabled);
        }
        if (setupPos != null) {
            this.discoveredCrafters.add(setupPos);
            this.applyPatternToClientBlockEntity(setupPos);
            this.configuredCrafters.put(setupPos, this.clientTick);
        }
        if (this.closeAfterPatternApply && this.auraTarget != null) {
            this.auraState = AuraState.WaitingForClose;
            this.closeScreenTick = this.clientTick + 1L;
        }
        this.closeAfterPatternApply = false;
    }

    private class_2338 resolveOpenCrafterPos(class_8881 handler) {
        if (this.auraTarget != null && this.auraState == AuraState.WaitingForScreen) {
            return this.auraTarget;
        }
        class_1263 class_12632 = handler.method_54463();
        if (class_12632 instanceof class_8887) {
            class_8887 crafter = (class_8887)class_12632;
            return crafter.method_11016().method_10062();
        }
        return null;
    }

    private void applyPatternToClientBlockEntity(class_2338 pos) {
        class_2586 blockEntity = this.mc.field_1687.method_8321(pos);
        if (!(blockEntity instanceof class_8887)) {
            return;
        }
        class_8887 crafter = (class_8887)blockEntity;
        for (int slot = 0; slot < 9; ++slot) {
            boolean enabled = SetupModuleLogic.crafterSlotEnabled((Boolean)this.disabledSlots.get(slot).get());
            crafter.method_54480(slot, enabled);
        }
    }

    private void finishAuraScreen() {
        this.closeScreenTick = -1L;
        if (this.mc.field_1724 != null && this.mc.field_1724.field_7512 instanceof class_8881) {
            this.mc.field_1724.method_7346();
        }
        this.cancelAuraTarget();
    }

    private void refreshCrafters() {
        this.discoverReachableCrafters();
        if (this.discoveredCrafters.isEmpty() || this.clientTick % 10L == 1L) {
            this.discoverLoadedChunkCrafters();
        }
        for (class_2586 blockEntity : this.mc.field_1687.method_72019()) {
            if (!(blockEntity instanceof class_8887)) continue;
            this.discoveredCrafters.add(blockEntity.method_11016().method_10062());
        }
        this.discoveredCrafters.removeIf(pos -> !this.isCrafter((class_2338)pos));
        this.configuredCrafters.keySet().removeIf(pos -> !this.isCrafter((class_2338)pos));
        ArrayList<class_2338> positions = new ArrayList<class_2338>(this.discoveredCrafters);
        class_243 eye = this.mc.field_1724.method_33571();
        positions.sort(Comparator.comparingDouble(pos -> class_243.method_24953((class_2382)pos).method_1025(eye)));
        this.loadedCrafters = List.copyOf(positions);
        int renderLimit = SetupModuleLogic.limitedRenderCount(positions.size(), (Integer)this.maxRenderCrafters.get());
        this.renderedCrafters = List.copyOf(positions.subList(0, renderLimit));
    }

    private void discoverLoadedChunkCrafters() {
        int viewDistance = (Integer)this.mc.field_1690.method_42503().method_41753() + 1;
        int centerChunkX = this.mc.field_1724.method_31477() >> 4;
        int centerChunkZ = this.mc.field_1724.method_31479() >> 4;
        for (int chunkX = centerChunkX - viewDistance; chunkX <= centerChunkX + viewDistance; ++chunkX) {
            for (int chunkZ = centerChunkZ - viewDistance; chunkZ <= centerChunkZ + viewDistance; ++chunkZ) {
                class_2818 chunk = this.mc.field_1687.method_2935().method_2857(chunkX, chunkZ, class_2806.field_12803, false);
                if (chunk == null) continue;
                for (Map.Entry entry : chunk.method_12214().entrySet()) {
                    class_2338 pos = (class_2338)entry.getKey();
                    if (!(entry.getValue() instanceof class_8887) && !chunk.method_8320(pos).method_27852(class_2246.field_46797)) continue;
                    this.discoveredCrafters.add(pos.method_10062());
                }
            }
        }
    }

    private void discoverReachableCrafters() {
        class_243 eye = this.mc.field_1724.method_33571();
        int radius = class_3532.method_15384((double)this.mc.field_1724.method_55754()) + 1;
        class_2338 center = class_2338.method_49638((class_2374)eye);
        class_2338 min = center.method_10069(-radius, -radius, -radius);
        class_2338 max = center.method_10069(radius, radius, radius);
        for (class_2338 candidate : class_2338.method_10097((class_2338)min, (class_2338)max)) {
            if (!this.mc.field_1687.method_8320(candidate).method_27852(class_2246.field_46797)) continue;
            this.discoveredCrafters.add(candidate.method_10062());
        }
    }

    private void rememberOpenCrafter() {
        class_3965 hit;
        if (this.auraTarget != null && this.isCrafter(this.auraTarget)) {
            this.discoveredCrafters.add(this.auraTarget.method_10062());
            return;
        }
        class_239 class_2392 = this.mc.field_1765;
        if (class_2392 instanceof class_3965 && (hit = (class_3965)class_2392).method_17783() == class_239.class_240.field_1332 && this.isCrafter(hit.method_17777())) {
            this.discoveredCrafters.add(hit.method_17777().method_10062());
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private void interactAuraTarget() {
        class_1269 result;
        AuraRotationPlan rotation = this.auraClickRotation;
        this.auraClickRotation = null;
        if (!(this.isActive() && ((Boolean)this.crafterAura.get()).booleanValue() && this.auraState == AuraState.WaitingForClick && rotation != null && this.auraTarget != null && this.auraTarget.equals((Object)rotation.target()) && this.mc.field_1724 != null && this.mc.field_1761 != null && this.isCrafter(rotation.target()) && this.withinVanillaReach(rotation.target()))) {
            this.cancelAuraTarget();
            return;
        }
        class_3965 hit = this.raycastAtRotation(this.mc.field_1724.method_33571(), rotation.yaw(), rotation.pitch());
        if (hit.method_17783() != class_239.class_240.field_1332 || !hit.method_17777().equals((Object)rotation.target())) {
            this.auraState = AuraState.Rotating;
            return;
        }
        float restoreYaw = this.mc.field_1724.method_36454();
        float restorePitch = this.mc.field_1724.method_36455();
        this.mc.field_1724.method_36456(rotation.yaw());
        this.mc.field_1724.method_36457(rotation.pitch());
        try {
            result = this.mc.field_1761.method_2896(this.mc.field_1724, class_1268.field_5808, hit);
        }
        finally {
            this.mc.field_1724.method_36456(restoreYaw);
            this.mc.field_1724.method_36457(restorePitch);
        }
        if (!result.method_23665()) {
            this.cancelAuraTarget();
            return;
        }
        this.auraState = AuraState.WaitingForScreen;
        this.screenTimeoutTick = this.clientTick + 20L;
    }

    private void ensureAuraInput() {
        class_746 player = this.mc.field_1724;
        if (player == null) {
            return;
        }
        if (this.auraInput != null && player.field_3913 == this.auraInput) {
            return;
        }
        this.auraOriginalInput = player.field_3913;
        this.auraInput = new AuraInput(this.auraOriginalInput);
        player.field_3913 = this.auraInput;
    }

    private void restoreAuraInput() {
        AppliedAuraRotation applied = this.appliedRotation;
        if (applied != null) {
            this.restoreAppliedRotation(applied);
            this.appliedRotation = null;
        }
        if (this.mc.field_1724 != null && this.auraInput != null && this.mc.field_1724.field_3913 == this.auraInput) {
            this.mc.field_1724.field_3913 = this.auraOriginalInput;
        }
        this.auraInput = null;
        this.auraOriginalInput = null;
    }

    private void applyAuraRotation(AuraInput input, class_10185 originalPlayerInput, class_241 originalMovement) {
        AppliedAuraRotation applied;
        class_746 player = this.mc.field_1724;
        class_2338 target = this.auraTarget;
        if (!(player != null && target != null && this.appliedRotation == null && this.auraState == AuraState.Rotating && this.isActive() && ((Boolean)this.crafterAura.get()).booleanValue() && this.isCrafter(target) && this.withinVanillaReach(target))) {
            return;
        }
        class_3965 visibleHit = this.visibleHit(target);
        if (visibleHit == null) {
            this.cancelAuraTarget();
            return;
        }
        AuraRotationPlan plan = this.createAuraRotationPlan(target, originalPlayerInput, originalMovement);
        if (plan == null) {
            this.cancelAuraTarget();
            return;
        }
        boolean sprintingOverridden = plan.stopSprinting() && player.method_5624();
        this.appliedRotation = applied = new AppliedAuraRotation(plan, player, player.method_36454(), player.method_36455(), originalPlayerInput, originalMovement, player.method_5624(), sprintingOverridden);
        input.setState(plan.input(), plan.movement());
        if (sprintingOverridden) {
            player.method_5728(false);
        }
        player.method_36456(plan.yaw());
        player.method_36457(plan.pitch());
    }

    private AuraRotationPlan createAuraRotationPlan(class_2338 target, class_10185 originalPlayerInput, class_241 originalMovement) {
        class_746 player = this.mc.field_1724;
        if (player == null) {
            return null;
        }
        class_243 eye = player.method_33571();
        float realYaw = player.method_36454();
        float realPitch = player.method_36455();
        float[] centerAim = PPTCrafterSetup.aimRotation(eye, class_243.method_24953((class_2382)target));
        boolean moving = originalMovement != null && originalMovement.method_35587() > 1.0E-5f;
        AuraRotationPlan best = null;
        double bestScore = Double.MAX_VALUE;
        if (moving) {
            for (InputDirection direction : InputDirection.MOVING) {
                float pitch;
                float yaw = SetupModuleLogic.compensatedYaw(realYaw, originalMovement.field_1343, originalMovement.field_1342, direction.sidewaysValue, direction.forwardValue);
                class_3965 hit = this.raycastAtRotation(eye, yaw, pitch = centerAim[1]);
                if (hit.method_17783() != class_239.class_240.field_1332 || !hit.method_17777().equals((Object)target) || (player.method_5624() || originalPlayerInput.comp_3165()) && !direction.forward) continue;
                double score = (double)Math.abs(class_3532.method_15393((float)(yaw - realYaw))) + (double)Math.abs(pitch - realPitch) * 0.2;
                if (direction.matches(originalPlayerInput)) {
                    score -= 40.0;
                }
                if (direction.sameMovementClass(originalPlayerInput)) {
                    score -= 8.0;
                }
                if (originalPlayerInput.comp_3165()) {
                    score += direction.forward ? -80.0 : 160.0;
                }
                if (!(score < bestScore)) continue;
                bestScore = score;
                best = new AuraRotationPlan(target, yaw, pitch, direction.apply(originalPlayerInput), direction.movement(), false);
            }
        }
        if (best != null) {
            return best;
        }
        float[] aim = PPTCrafterSetup.aimRotation(eye, class_243.method_24953((class_2382)target));
        class_3965 aimedHit = this.raycastAtRotation(eye, aim[0], aim[1]);
        if (aimedHit.method_17783() != class_239.class_240.field_1332 || !aimedHit.method_17777().equals((Object)target)) {
            return null;
        }
        return new AuraRotationPlan(target, aim[0], aim[1], PPTCrafterSetup.stationaryInput(originalPlayerInput), class_241.field_1340, true);
    }

    private void restoreAppliedRotation(AppliedAuraRotation applied) {
        if (this.mc.field_1724 == applied.player) {
            this.mc.field_1724.method_36456(applied.restoreYaw);
            this.mc.field_1724.method_36457(applied.restorePitch);
        }
        if (this.auraInput != null && this.mc.field_1724 != null && this.mc.field_1724.field_3913 == this.auraInput) {
            this.auraInput.setState(applied.restoreInput, applied.restoreMovement);
        }
        if (applied.sprintingOverridden && this.mc.field_1724 == applied.player) {
            this.mc.field_1724.method_5728(applied.restoreSprinting);
        }
    }

    private class_3965 raycastAtRotation(class_243 eye, float yaw, float pitch) {
        class_243 direction = class_243.method_1030((float)pitch, (float)yaw);
        class_243 end = eye.method_1019(direction.method_1021(this.mc.field_1724.method_55754()));
        return this.mc.field_1687.method_17742(new class_3959(eye, end, class_3959.class_3960.field_17559, class_3959.class_242.field_1348, (class_1297)this.mc.field_1724));
    }

    private static float[] aimRotation(class_243 eye, class_243 target) {
        class_243 delta = target.method_1020(eye);
        float yaw = class_3532.method_15393((float)((float)Math.toDegrees(Math.atan2(delta.field_1350, delta.field_1352)) - 90.0f));
        float pitch = class_3532.method_15363((float)((float)(-Math.toDegrees(Math.atan2(delta.field_1351, Math.hypot(delta.field_1352, delta.field_1350))))), (float)-90.0f, (float)90.0f);
        return new float[]{yaw, pitch};
    }

    private static class_10185 stationaryInput(class_10185 input) {
        return new class_10185(false, false, false, false, input.comp_3163(), input.comp_3164(), false);
    }

    private class_2338 findNextReachableCrafter() {
        for (class_2338 pos : this.loadedCrafters) {
            if (this.isConfigured(pos) || !this.withinVanillaReach(pos) || this.visibleHit(pos) == null) continue;
            return pos;
        }
        return null;
    }

    private boolean withinVanillaReach(class_2338 pos) {
        class_243 eye = this.mc.field_1724.method_33571();
        class_238 box = new class_238(pos);
        double nearestX = class_3532.method_15350((double)eye.field_1352, (double)box.field_1323, (double)box.field_1320);
        double nearestY = class_3532.method_15350((double)eye.field_1351, (double)box.field_1322, (double)box.field_1325);
        double nearestZ = class_3532.method_15350((double)eye.field_1350, (double)box.field_1321, (double)box.field_1324);
        double reach = this.mc.field_1724.method_55754();
        return eye.method_1028(nearestX, nearestY, nearestZ) <= reach * reach;
    }

    private class_3965 visibleHit(class_2338 pos) {
        class_243 center;
        class_243 eye = this.mc.field_1724.method_33571();
        class_3965 hit = this.mc.field_1687.method_17742(new class_3959(eye, center = class_243.method_24953((class_2382)pos), class_3959.class_3960.field_17559, class_3959.class_242.field_1348, (class_1297)this.mc.field_1724));
        if (hit.method_17783() != class_239.class_240.field_1332 || !hit.method_17777().equals((Object)pos)) {
            return null;
        }
        return hit;
    }

    private boolean isConfigured(class_2338 pos) {
        class_8887 crafter;
        class_2586 blockEntity;
        class_2586 class_25862 = blockEntity = this.mc.field_1687 == null ? null : this.mc.field_1687.method_8321(pos);
        if (blockEntity instanceof class_8887 && this.patternMatches(crafter = (class_8887)blockEntity)) {
            this.configuredCrafters.put(pos, this.clientTick);
            return true;
        }
        return this.configuredCrafters.containsKey(pos);
    }

    private boolean patternMatches(class_8887 crafter) {
        for (int slot = 0; slot < 9; ++slot) {
            if (crafter.method_54483(slot) == ((Boolean)this.disabledSlots.get(slot).get()).booleanValue()) continue;
            return false;
        }
        return true;
    }

    private boolean isCrafter(class_2338 pos) {
        return this.mc.field_1687 != null && this.mc.field_1687.method_8320(pos).method_27852(class_2246.field_46797);
    }

    private int currentPatternMask() {
        boolean[] disabled = new boolean[9];
        for (int slot = 0; slot < 9; ++slot) {
            disabled[slot] = (Boolean)this.disabledSlots.get(slot).get();
        }
        return SetupModuleLogic.patternMask(disabled);
    }

    private void cancelAuraTarget() {
        if (this.appliedRotation != null) {
            this.restoreAppliedRotation(this.appliedRotation);
            this.appliedRotation = null;
        }
        this.auraState = AuraState.Idle;
        this.auraTarget = null;
        this.auraClickRotation = null;
        this.closeAfterPatternApply = false;
        this.screenTimeoutTick = -1L;
        this.closeScreenTick = -1L;
    }

    private void resetSession() {
        this.restoreAuraInput();
        this.trackedWorld = this.mc.field_1687;
        this.clientTick = 0L;
        this.patternMask = this.currentPatternMask();
        this.configuredCrafters.clear();
        this.discoveredCrafters.clear();
        this.loadedCrafters = List.of();
        this.renderedCrafters = List.of();
        this.pendingPatternApply = false;
        this.cancelAuraTarget();
    }

    private void resetWorldState() {
        this.restoreAuraInput();
        this.trackedWorld = null;
        this.configuredCrafters.clear();
        this.discoveredCrafters.clear();
        this.loadedCrafters = List.of();
        this.renderedCrafters = List.of();
        this.pendingPatternApply = false;
        this.cancelAuraTarget();
    }

    private void registerHandledScreenHud() {
        ScreenEvents.AFTER_INIT.register((Object)new ScreenEvents.AfterInit(){

            public void afterInit(class_310 client, class_437 screen, int scaledWidth, int scaledHeight) {
                PPTCrafterSetup.this.registerHudForScreen(screen, client);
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
                    PPTCrafterSetup.this.renderHud(context);
                }
            }
        });
    }

    private void renderHud(class_332 context) {
        if (!this.isActive() || !((Boolean)this.showHud.get()).booleanValue() || this.mc.field_1724 == null || context == null) {
            return;
        }
        int setup = 0;
        for (class_2338 pos : this.renderedCrafters) {
            if (!this.isConfigured(pos)) continue;
            ++setup;
        }
        int pending = SetupModuleLogic.pendingCrafterCount(this.renderedCrafters.size(), setup);
        String[] lines = new String[]{"Crafters Setup: " + setup, "Crafters Pending: " + pending + " / " + String.valueOf(this.maxRenderCrafters.get())};
        int[] colors = new int[]{-8847496, -9131};
        int padding = 4;
        int lineGap = 2;
        Objects.requireNonNull(this.mc.field_1772);
        int lineHeight = 9;
        int width = 0;
        for (String line : lines) {
            width = Math.max(width, this.mc.field_1772.method_1727(line));
        }
        int height = lines.length * lineHeight + lineGap + padding * 2 + 2;
        int x = 10;
        int y = this.mc.method_22683().method_4502() / 2 - height / 2;
        context.method_25294(x, y, x + (width += padding * 2), y + height, -1273752556);
        context.method_25294(x, y, x + width, y + 2, -11141206);
        int textY = y + padding + 3;
        for (int i = 0; i < lines.length; ++i) {
            context.method_25303(this.mc.field_1772, lines[i], x + padding, textY, colors[i]);
            textY += lineHeight + lineGap;
        }
    }

    private static enum AuraState {
        Idle,
        Rotating,
        WaitingForClick,
        WaitingForScreen,
        WaitingForClose;

    }

    private static final class AppliedAuraRotation {
        private final AuraRotationPlan plan;
        private final class_746 player;
        private final float restoreYaw;
        private final float restorePitch;
        private final class_10185 restoreInput;
        private final class_241 restoreMovement;
        private final boolean restoreSprinting;
        private final boolean sprintingOverridden;

        private AppliedAuraRotation(AuraRotationPlan plan, class_746 player, float restoreYaw, float restorePitch, class_10185 restoreInput, class_241 restoreMovement, boolean restoreSprinting, boolean sprintingOverridden) {
            this.plan = plan;
            this.player = player;
            this.restoreYaw = restoreYaw;
            this.restorePitch = restorePitch;
            this.restoreInput = restoreInput;
            this.restoreMovement = restoreMovement;
            this.restoreSprinting = restoreSprinting;
            this.sprintingOverridden = sprintingOverridden;
        }
    }

    private record AuraRotationPlan(class_2338 target, float yaw, float pitch, class_10185 input, class_241 movement, boolean stopSprinting) {
    }

    private final class AuraInput
    extends class_744 {
        private final class_744 delegate;

        private AuraInput(class_744 delegate) {
            this.delegate = delegate;
            this.setState(delegate.field_54155, delegate.method_3128());
        }

        public void method_3129() {
            this.delegate.method_3129();
            class_10185 originalPlayerInput = this.delegate.field_54155;
            class_241 originalMovement = this.delegate.method_3128();
            this.setState(originalPlayerInput, originalMovement);
            PPTCrafterSetup.this.applyAuraRotation(this, originalPlayerInput, originalMovement);
        }

        public void method_64054() {
            super.method_64054();
        }

        private void setState(class_10185 input, class_241 movement) {
            this.field_54155 = input == null ? class_10185.field_54098 : input;
            this.field_55868 = movement == null ? class_241.field_1340 : movement;
        }
    }

    private record InputDirection(boolean forward, boolean backward, boolean left, boolean right, float sidewaysValue, float forwardValue) {
        private static final InputDirection[] MOVING = new InputDirection[]{new InputDirection(true, false, false, false, 0.0f, 1.0f), new InputDirection(true, false, true, false, 1.0f, 1.0f), new InputDirection(false, false, true, false, 1.0f, 0.0f), new InputDirection(false, true, true, false, 1.0f, -1.0f), new InputDirection(false, true, false, false, 0.0f, -1.0f), new InputDirection(false, true, false, true, -1.0f, -1.0f), new InputDirection(false, false, false, true, -1.0f, 0.0f), new InputDirection(true, false, false, true, -1.0f, 1.0f)};

        private class_241 movement() {
            return new class_241(this.sidewaysValue, this.forwardValue).method_35581();
        }

        private class_10185 apply(class_10185 input) {
            return new class_10185(this.forward, this.backward, this.left, this.right, input.comp_3163(), input.comp_3164(), input.comp_3165());
        }

        private boolean matches(class_10185 input) {
            return input.comp_3159() == this.forward && input.comp_3160() == this.backward && input.comp_3161() == this.left && input.comp_3162() == this.right;
        }

        private boolean sameMovementClass(class_10185 input) {
            boolean originalForward = input.comp_3159() != input.comp_3160();
            boolean originalSideways = input.comp_3161() != input.comp_3162();
            boolean candidateForward = this.forward != this.backward;
            boolean candidateSideways = this.left != this.right;
            return (originalForward && originalSideways) == (candidateForward && candidateSideways);
        }
    }
}


/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  meteordevelopment.meteorclient.events.world.TickEvent$Pre
 *  meteordevelopment.meteorclient.settings.BoolSetting$Builder
 *  meteordevelopment.meteorclient.settings.IntSetting$Builder
 *  meteordevelopment.meteorclient.settings.KeybindSetting$Builder
 *  meteordevelopment.meteorclient.settings.Setting
 *  meteordevelopment.meteorclient.settings.SettingGroup
 *  meteordevelopment.meteorclient.utils.misc.Keybind
 *  meteordevelopment.meteorclient.utils.player.InvUtils
 *  net.minecraft.class_1268
 *  net.minecraft.class_1792
 *  net.minecraft.class_1802
 *  net.minecraft.class_2246
 *  net.minecraft.class_2338
 *  net.minecraft.class_2350
 *  net.minecraft.class_239
 *  net.minecraft.class_239$class_240
 *  net.minecraft.class_2680
 *  net.minecraft.class_3965
 */
package com.pptaddon.addon.modules;

import com.pptaddon.addon.PPTAddon;
import com.pptaddon.addon.modules.GrimCombatCoordinator;
import com.pptaddon.addon.modules.PPTHandler;
import com.pptaddon.addon.modules.PPTModule;
import java.util.LinkedList;
import java.util.Queue;
import meteordevelopment.meteorclient.events.world.TickEvent;
import meteordevelopment.meteorclient.settings.BoolSetting;
import meteordevelopment.meteorclient.settings.IntSetting;
import meteordevelopment.meteorclient.settings.KeybindSetting;
import meteordevelopment.meteorclient.settings.Setting;
import meteordevelopment.meteorclient.settings.SettingGroup;
import meteordevelopment.meteorclient.utils.misc.Keybind;
import meteordevelopment.meteorclient.utils.player.InvUtils;
import net.minecraft.class_1268;
import net.minecraft.class_1792;
import net.minecraft.class_1802;
import net.minecraft.class_2246;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_239;
import net.minecraft.class_2680;
import net.minecraft.class_3965;

public class PPTAnchorMacro
extends PPTModule
implements GrimCombatCoordinator.Participant {
    private final SettingGroup sgGeneral;
    private final Setting<Keybind> activateKey;
    private final Setting<Boolean> safeTotem;
    private final Setting<Integer> totemSlot;
    private final Setting<Integer> placeDelay;
    private final Setting<Integer> chargeDelay;
    private final Setting<Boolean> safeMacro;
    private final Setting<Integer> safeMacroDelay;
    private final Setting<Boolean> useMacroDelay;
    private final Setting<Integer> macroDelay;
    private class_2338 lastExplodedPos;
    private int ticksSinceExplosion;
    private int loopDelayCounter;
    private final Queue<ActionItem> actionQueue;
    private int actionDelayCounter;

    public PPTAnchorMacro() {
        super(PPTAddon.PPT_COMBAT, "anchor-macro", "macro anchor 1 tick si\u00eau toc");
        this.sgGeneral = this.settings.getDefaultGroup();
        this.activateKey = this.sgGeneral.add((Setting)((KeybindSetting.Builder)((KeybindSetting.Builder)((KeybindSetting.Builder)new KeybindSetting.Builder().name("activate-key")).description("Key that activates the anchor macro.")).defaultValue((Object)Keybind.none())).build());
        this.safeTotem = this.sgGeneral.add((Setting)((BoolSetting.Builder)((BoolSetting.Builder)((BoolSetting.Builder)new BoolSetting.Builder().name("safe-totem")).description("doi sang totem khi bi no")).defaultValue((Object)true)).build());
        this.totemSlot = this.sgGeneral.add((Setting)((IntSetting.Builder)((IntSetting.Builder)((IntSetting.Builder)((IntSetting.Builder)new IntSetting.Builder().name("totem-slot")).description("slot hotbar (1-9) de doi item gay no")).defaultValue((Object)1)).min(1).max(9).sliderMax(9).visible(() -> this.safeTotem.get())).build());
        this.placeDelay = this.sgGeneral.add((Setting)((IntSetting.Builder)((IntSetting.Builder)((IntSetting.Builder)new IntSetting.Builder().name("place-delay")).description("thoi gian tre (tick) sau khi dat anchor. (Tang len neu bi ghost block)")).defaultValue((Object)0)).min(0).max(10).sliderMax(10).build());
        this.chargeDelay = this.sgGeneral.add((Setting)((IntSetting.Builder)((IntSetting.Builder)((IntSetting.Builder)new IntSetting.Builder().name("charge-delay")).description("thoi gian tre (tick) sau khi sac anchor")).defaultValue((Object)0)).min(0).max(10).sliderMax(10).build());
        this.safeMacro = this.sgGeneral.add((Setting)((BoolSetting.Builder)((BoolSetting.Builder)((BoolSetting.Builder)new BoolSetting.Builder().name("safe-macro")).description("dat glowstone ke ben anchor de giam sat thuong no")).defaultValue((Object)false)).build());
        this.safeMacroDelay = this.sgGeneral.add((Setting)((IntSetting.Builder)((IntSetting.Builder)((IntSetting.Builder)((IntSetting.Builder)new IntSetting.Builder().name("safe-macro-delay")).description("thoi gian tre (tick) sau khi dat safe block truoc khi no")).defaultValue((Object)1)).min(0).max(10).sliderMax(10).visible(() -> this.safeMacro.get())).build());
        this.useMacroDelay = this.sgGeneral.add((Setting)((BoolSetting.Builder)((BoolSetting.Builder)((BoolSetting.Builder)new BoolSetting.Builder().name("use-macro-delay")).description("bat thoi gian tre macro giua cac vong lap")).defaultValue((Object)false)).build());
        this.macroDelay = this.sgGeneral.add((Setting)((IntSetting.Builder)((IntSetting.Builder)((IntSetting.Builder)((IntSetting.Builder)new IntSetting.Builder().name("macro-delay")).description("thoi gian tre (tick) giua cac vong lap macro")).defaultValue((Object)2)).min(0).max(20).sliderMax(20).visible(() -> this.useMacroDelay.get())).build());
        this.lastExplodedPos = null;
        this.ticksSinceExplosion = 100;
        this.loopDelayCounter = 0;
        this.actionQueue = new LinkedList<ActionItem>();
        this.actionDelayCounter = 0;
    }

    @Override
    public void onActivate() {
        super.onActivate();
        GrimCombatCoordinator.activate(this);
        this.lastExplodedPos = null;
        this.ticksSinceExplosion = 100;
        this.loopDelayCounter = 0;
        this.actionQueue.clear();
        this.actionDelayCounter = 0;
    }

    @Override
    public void onDeactivate() {
        GrimCombatCoordinator.deactivate(this);
        super.onDeactivate();
        this.lastExplodedPos = null;
        this.ticksSinceExplosion = 100;
        this.loopDelayCounter = 0;
        this.actionQueue.clear();
        this.actionDelayCounter = 0;
    }

    @PPTHandler
    private void onTick(TickEvent.Pre event) {
        if (this.mc.field_1724 == null || this.mc.field_1687 == null || this.mc.field_1755 != null) {
            return;
        }
        ++this.ticksSinceExplosion;
        if (!this.actionQueue.isEmpty() || this.actionDelayCounter > 0) {
            this.mc.field_1690.field_1904.method_23481(false);
        }
        if (this.actionDelayCounter > 0) {
            --this.actionDelayCounter;
            return;
        }
        if (this.loopDelayCounter > 0) {
            --this.loopDelayCounter;
            return;
        }
        boolean keyPressed = ((Keybind)this.activateKey.get()).isPressed();
        if (keyPressed && this.actionQueue.isEmpty()) {
            this.mc.field_1690.field_1904.method_23481(false);
            class_239 hitResult = this.mc.field_1765;
            if (hitResult != null && hitResult.method_17783() == class_239.class_240.field_1332) {
                class_3965 bhr = (class_3965)hitResult;
                if (this.mc.field_1724.method_33571().method_1022(bhr.method_17784()) <= 4.5) {
                    this.executeSequence(bhr);
                }
            }
        }
    }

    @Override
    public GrimCombatCoordinator.Intent prepareCombatIntent() {
        if (this.mc.field_1724 == null || this.mc.field_1687 == null || this.mc.field_1755 != null || this.mc.field_1761 == null || this.actionQueue.isEmpty() || this.actionDelayCounter > 0 || !GrimCombatCoordinator.serverLookKnown() || !GrimCombatCoordinator.sameLook(GrimCombatCoordinator.serverYaw(), GrimCombatCoordinator.serverPitch(), this.mc.field_1724.method_36454(), this.mc.field_1724.method_36455())) {
            return null;
        }
        return new GrimCombatCoordinator.Intent(){

            @Override
            public GrimCombatCoordinator.Participant owner() {
                return PPTAnchorMacro.this;
            }

            @Override
            public void execute() {
                ActionItem next = PPTAnchorMacro.this.actionQueue.poll();
                if (next == null) {
                    return;
                }
                next.action.run();
                PPTAnchorMacro.this.actionDelayCounter = next.delay;
            }
        };
    }

    @Override
    public void suspendForItemUse() {
        this.actionQueue.clear();
        this.actionDelayCounter = 0;
    }

    @Override
    public int combatPriority() {
        return 100;
    }

    private void executeSequence(class_3965 bhr) {
        boolean shouldPlace;
        class_2338 targetPos = bhr.method_17777();
        class_2680 state = this.mc.field_1687.method_8320(targetPos);
        boolean isReplaceable = state.method_45474();
        boolean isAnchor = state.method_27852(class_2246.field_23152);
        boolean isTargetingOldAnchor = targetPos.equals((Object)this.lastExplodedPos);
        boolean bl = shouldPlace = !isAnchor || isTargetingOldAnchor;
        class_2338 newAnchorPos = isAnchor ? targetPos : (isReplaceable ? targetPos : targetPos.method_10093(bhr.method_17780()));
        if (shouldPlace && (newAnchorPos.equals((Object)this.lastExplodedPos) ? this.ticksSinceExplosion < 2 : !this.mc.field_1687.method_8320(newAnchorPos).method_45474())) {
            return;
        }
        class_3965 interactTarget = shouldPlace ? new class_3965(bhr.method_17784(), bhr.method_17780(), newAnchorPos, false) : bhr;
        this.actionQueue.clear();
        this.actionDelayCounter = 0;
        if (shouldPlace) {
            class_3965 finalBhr = bhr;
            this.actionQueue.add(new ActionItem(() -> {
                if (this.swapToItem(class_1802.field_23141)) {
                    this.interactBlock(finalBhr);
                }
            }, (Integer)this.placeDelay.get()));
        }
        this.actionQueue.add(new ActionItem(() -> {
            if (this.swapToItem(class_1802.field_8801)) {
                this.interactBlock(interactTarget);
            }
        }, (Integer)this.chargeDelay.get()));
        if (((Boolean)this.safeMacro.get()).booleanValue()) {
            this.actionQueue.add(new ActionItem(() -> this.placeSafeBlock(newAnchorPos), (Integer)this.safeMacroDelay.get()));
        }
        class_2338 finalTargetPos = targetPos;
        this.actionQueue.add(new ActionItem(() -> {
            this.explodeAnchor(newAnchorPos);
            this.lastExplodedPos = shouldPlace ? newAnchorPos : finalTargetPos;
            this.ticksSinceExplosion = 0;
            if (((Boolean)this.useMacroDelay.get()).booleanValue()) {
                this.loopDelayCounter = (Integer)this.macroDelay.get();
            }
        }, 0));
    }

    private void placeSafeBlock(class_2338 anchorPos) {
        if (!this.swapToItem(class_1802.field_8801)) {
            return;
        }
        class_2350 playerDir = this.mc.field_1724.method_5735().method_10153();
        class_2338 safeBlockPos = anchorPos.method_10093(playerDir);
        if (!this.mc.field_1687.method_8320(safeBlockPos).method_45474()) {
            return;
        }
        class_3965 safeHit = null;
        class_2338 downPos = safeBlockPos.method_10074();
        if (!this.mc.field_1687.method_8320(downPos).method_45474() && !downPos.equals((Object)anchorPos)) {
            safeHit = new class_3965(downPos.method_46558().method_1031(0.0, 0.5, 0.0), class_2350.field_11036, downPos, false);
        }
        if (safeHit == null) {
            for (class_2350 dir : class_2350.values()) {
                class_2338 neighbor = safeBlockPos.method_10093(dir);
                if (neighbor.equals((Object)anchorPos) || this.mc.field_1687.method_8320(neighbor).method_45474()) continue;
                safeHit = new class_3965(neighbor.method_46558().method_1031((double)dir.method_10153().method_10148() * 0.5, (double)dir.method_10153().method_10164() * 0.5, (double)dir.method_10153().method_10165() * 0.5), dir.method_10153(), neighbor, false);
                break;
            }
        }
        boolean needSneak = false;
        if (safeHit == null) {
            safeHit = new class_3965(anchorPos.method_46558().method_1031((double)playerDir.method_10148() * 0.5, (double)playerDir.method_10164() * 0.5, (double)playerDir.method_10165() * 0.5), playerDir, anchorPos, false);
            needSneak = true;
        }
        boolean wasSneaking = this.mc.field_1724.method_5715();
        if (needSneak && !wasSneaking) {
            this.mc.field_1724.method_5660(true);
        }
        this.interactBlock(safeHit);
        if (needSneak && !wasSneaking) {
            this.mc.field_1724.method_5660(false);
        }
    }

    private void explodeAnchor(class_2338 anchorPos) {
        if (((Boolean)this.safeTotem.get()).booleanValue()) {
            int selectedSlot = (Integer)this.totemSlot.get() - 1;
            InvUtils.swap((int)selectedSlot, (boolean)false);
        } else if (!this.swapToItem(class_1802.field_23141)) {
            return;
        }
        class_3965 explodeHit = new class_3965(anchorPos.method_46558().method_1031(0.0, 0.5, 0.0), class_2350.field_11036, anchorPos, false);
        this.interactBlock(explodeHit);
    }

    private boolean swapToItem(class_1792 item) {
        for (int i = 0; i < 9; ++i) {
            if (!this.mc.field_1724.method_31548().method_5438(i).method_31574(item)) continue;
            InvUtils.swap((int)i, (boolean)false);
            return true;
        }
        return false;
    }

    private void interactBlock(class_3965 hitResult) {
        this.mc.field_1761.method_2896(this.mc.field_1724, class_1268.field_5808, hitResult);
        this.mc.field_1724.method_6104(class_1268.field_5808);
    }

    private static class ActionItem {
        Runnable action;
        int delay;

        ActionItem(Runnable action, int delay) {
            this.action = action;
            this.delay = delay;
        }
    }
}


/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  meteordevelopment.meteorclient.events.world.TickEvent$Post
 *  meteordevelopment.meteorclient.events.world.TickEvent$Pre
 *  meteordevelopment.meteorclient.systems.modules.Module
 *  meteordevelopment.meteorclient.utils.player.InvUtils
 *  meteordevelopment.orbit.EventHandler
 *  net.minecraft.class_1268
 *  net.minecraft.class_1799
 *  net.minecraft.class_2338
 *  net.minecraft.class_2350
 *  net.minecraft.class_2382
 *  net.minecraft.class_239
 *  net.minecraft.class_239$class_240
 *  net.minecraft.class_243
 *  net.minecraft.class_2680
 *  net.minecraft.class_3965
 *  net.minecraft.class_7923
 */
package com.pptaddon.addon.modules;

import com.pptaddon.addon.PPTAddon;
import meteordevelopment.meteorclient.events.world.TickEvent;
import meteordevelopment.meteorclient.systems.modules.Module;
import meteordevelopment.meteorclient.utils.player.InvUtils;
import meteordevelopment.orbit.EventHandler;
import net.minecraft.class_1268;
import net.minecraft.class_1799;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_2382;
import net.minecraft.class_239;
import net.minecraft.class_243;
import net.minecraft.class_2680;
import net.minecraft.class_3965;
import net.minecraft.class_7923;

public class PPTAnchorActivator
extends Module {
    private static final int RETRY_TICKS = 5;
    private static final int TIMEOUT_TICKS = 40;
    private Phase phase = Phase.IDLE;
    private class_2338 target;
    private class_3965 placementHit;
    private int anchorSlot = -1;
    private int phaseTicks;
    private int retryTicks;
    private boolean useSuppressed;
    private boolean savedUsePressed;

    public PPTAnchorActivator() {
        super(PPTAddon.PPT_COMBAT, "ppt-anchor-activator", "\u0110\u1eb7t Anchor, n\u1ea1p Glowstone v\u00e0 k\u00edch n\u1ed5; h\u1ed7 tr\u1ee3 Anchor \u0111\u00e3 \u0111\u1eb7t khi nh\u1ea5n ho\u1eb7c gi\u1eef chu\u1ed9t ph\u1ea3i.");
    }

    public void onActivate() {
        this.releaseUseKey();
        this.reset();
    }

    public void onDeactivate() {
        this.releaseUseKey();
        this.restoreAnchor();
        this.reset();
    }

    @EventHandler
    private void onTickPre(TickEvent.Pre event) {
        this.releaseUseKey();
        if (this.mc.field_1724 == null || this.mc.field_1687 == null || this.mc.field_1761 == null) {
            this.reset();
            return;
        }
        if (this.mc.field_1755 != null || this.isNether()) {
            this.finish();
            return;
        }
        boolean usePressed = this.mc.field_1690.field_1904.method_1434();
        if (this.phase == Phase.IDLE) {
            if (!usePressed || !this.selectTarget()) {
                return;
            }
            this.suppressUseKey();
            if (this.isAnchor(this.target)) {
                this.advanceExistingAnchor();
            } else {
                this.placeAnchor();
            }
            return;
        }
        this.suppressUseKey();
        if (this.target == null || !this.inReach(this.target)) {
            this.finish();
            return;
        }
        ++this.phaseTicks;
        ++this.retryTicks;
        if (this.phaseTicks > 40) {
            this.finish();
            return;
        }
        switch (this.phase.ordinal()) {
            case 1: {
                if (this.isAnchor(this.target)) {
                    this.advanceExistingAnchor();
                    break;
                }
                if (this.retryTicks < 5) break;
                this.placeAnchor();
                break;
            }
            case 2: {
                if (!this.isAnchor(this.target)) {
                    this.finish();
                    break;
                }
                if (this.charges(this.target) > 0) {
                    this.explodeAnchor();
                    break;
                }
                if (this.retryTicks < 5) break;
                this.chargeAnchor();
                break;
            }
            case 3: {
                if (!this.isAnchor(this.target)) {
                    this.finish();
                    break;
                }
                if (this.retryTicks < 5) break;
                if (this.charges(this.target) > 0) {
                    this.explodeAnchor();
                    break;
                }
                this.chargeAnchor();
                break;
            }
        }
    }

    @EventHandler
    private void onTickPost(TickEvent.Post event) {
        this.releaseUseKey();
    }

    private boolean selectTarget() {
        class_3965 hit;
        class_239 class_2392 = this.mc.field_1765;
        if (!(class_2392 instanceof class_3965) || (hit = (class_3965)class_2392).method_17783() != class_239.class_240.field_1332) {
            return false;
        }
        class_2338 clicked = hit.method_17777().method_10062();
        if (this.isAnchor(clicked)) {
            if (!this.inReach(clicked)) {
                return false;
            }
            this.anchorSlot = this.findHotbar("respawn_anchor");
            this.target = clicked;
            this.placementHit = null;
            return this.charges(clicked) > 0 || this.findHotbar("glowstone") >= 0;
        }
        int selected = this.mc.field_1724.method_31548().method_67532();
        if (!this.isItem(this.mc.field_1724.method_31548().method_5438(selected), "respawn_anchor")) {
            return false;
        }
        if (this.findHotbar("glowstone") < 0) {
            return false;
        }
        class_2350 side = hit.method_17780();
        class_2338 candidate = clicked.method_10069(side.method_10148(), side.method_10164(), side.method_10165()).method_10062();
        if (!this.inReach(candidate)) {
            return false;
        }
        this.anchorSlot = selected;
        this.target = candidate;
        this.placementHit = hit;
        return true;
    }

    private void advanceExistingAnchor() {
        if (this.charges(this.target) > 0) {
            this.explodeAnchor();
        } else {
            this.chargeAnchor();
        }
    }

    private void placeAnchor() {
        if (this.placementHit == null || !this.validAnchorSlot()) {
            this.finish();
            return;
        }
        InvUtils.swap((int)this.anchorSlot, (boolean)false);
        this.enter(Phase.WAIT_PLACE);
        this.mc.field_1761.method_2896(this.mc.field_1724, class_1268.field_5808, this.placementHit);
    }

    private void chargeAnchor() {
        int glowstone = this.findHotbar("glowstone");
        if (glowstone < 0) {
            this.finish();
            return;
        }
        InvUtils.swap((int)glowstone, (boolean)false);
        this.enter(Phase.WAIT_CHARGE);
        this.interactAnchor();
        this.restoreAnchor();
    }

    private void explodeAnchor() {
        int activationSlot = this.findActivationSlot();
        if (activationSlot < 0) {
            this.finish();
            return;
        }
        InvUtils.swap((int)activationSlot, (boolean)false);
        this.enter(Phase.WAIT_EXPLOSION);
        this.interactAnchor();
        this.restoreAnchor();
    }

    private int findActivationSlot() {
        if (this.isItem(this.mc.field_1724.method_6079(), "glowstone")) {
            return -1;
        }
        if (this.validAnchorSlot()) {
            return this.anchorSlot;
        }
        for (int slot = 0; slot < 9; ++slot) {
            class_1799 stack = this.mc.field_1724.method_31548().method_5438(slot);
            if (this.isItem(stack, "glowstone")) continue;
            return slot;
        }
        return -1;
    }

    private void interactAnchor() {
        class_243 center = class_243.method_24953((class_2382)this.target);
        class_243 eye = this.mc.field_1724.method_33571();
        class_2350 side = class_2350.method_10142((double)(eye.field_1352 - center.field_1352), (double)(eye.field_1351 - center.field_1351), (double)(eye.field_1350 - center.field_1350));
        class_243 hitPos = center.method_1031((double)side.method_10148() * 0.5, (double)side.method_10164() * 0.5, (double)side.method_10165() * 0.5);
        this.mc.field_1761.method_2896(this.mc.field_1724, class_1268.field_5808, new class_3965(hitPos, side, this.target, false));
    }

    private boolean isAnchor(class_2338 pos) {
        if (pos == null || this.mc.field_1687 == null) {
            return false;
        }
        return "Block{minecraft:respawn_anchor}".equals(String.valueOf(this.mc.field_1687.method_8320(pos).method_26204()));
    }

    private int charges(class_2338 pos) {
        class_2680 state = this.mc.field_1687.method_8320(pos);
        String properties = state.toString();
        for (int charge = 0; charge <= 4; ++charge) {
            if (!properties.contains("charges=" + charge)) continue;
            return charge;
        }
        return -1;
    }

    private boolean isNether() {
        return "minecraft:the_nether".equals(this.mc.field_1687.method_27983().method_29177().toString());
    }

    private boolean inReach(class_2338 pos) {
        class_243 eye = this.mc.field_1724.method_33571();
        class_243 center = class_243.method_24953((class_2382)pos);
        double dx = eye.field_1352 - center.field_1352;
        double dy = eye.field_1351 - center.field_1351;
        double dz = eye.field_1350 - center.field_1350;
        return dx * dx + dy * dy + dz * dz <= 20.25;
    }

    private int findHotbar(String id) {
        for (int slot = 0; slot < 9; ++slot) {
            if (!this.isItem(this.mc.field_1724.method_31548().method_5438(slot), id)) continue;
            return slot;
        }
        return -1;
    }

    private boolean isItem(class_1799 stack, String id) {
        return stack != null && !stack.method_7960() && id.equals(class_7923.field_41178.method_10221((Object)stack.method_7909()).method_12832());
    }

    private boolean validAnchorSlot() {
        return this.mc.field_1724 != null && this.anchorSlot >= 0 && this.anchorSlot < 9 && this.isItem(this.mc.field_1724.method_31548().method_5438(this.anchorSlot), "respawn_anchor");
    }

    private void restoreAnchor() {
        if (this.mc.field_1724 != null && this.anchorSlot >= 0 && this.anchorSlot < 9) {
            InvUtils.swap((int)this.anchorSlot, (boolean)false);
        }
    }

    private void suppressUseKey() {
        if (this.useSuppressed) {
            return;
        }
        this.savedUsePressed = this.mc.field_1690.field_1904.method_1434();
        this.mc.field_1690.field_1904.method_23481(false);
        this.useSuppressed = true;
    }

    private void releaseUseKey() {
        if (!this.useSuppressed) {
            return;
        }
        this.mc.field_1690.field_1904.method_23481(this.savedUsePressed);
        this.useSuppressed = false;
        this.savedUsePressed = false;
    }

    private void enter(Phase next) {
        if (this.phase != next) {
            this.phaseTicks = 0;
        }
        this.phase = next;
        this.retryTicks = 0;
    }

    private void finish() {
        this.restoreAnchor();
        this.reset();
    }

    private void reset() {
        this.phase = Phase.IDLE;
        this.target = null;
        this.placementHit = null;
        this.anchorSlot = -1;
        this.phaseTicks = 0;
        this.retryTicks = 0;
    }

    private static enum Phase {
        IDLE,
        WAIT_PLACE,
        WAIT_CHARGE,
        WAIT_EXPLOSION;

    }
}


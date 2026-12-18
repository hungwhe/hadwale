/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  meteordevelopment.meteorclient.events.entity.player.PlayerTickMovementEvent
 *  meteordevelopment.meteorclient.events.entity.player.SendMovementPacketsEvent$Post
 *  meteordevelopment.meteorclient.events.packets.PacketEvent$Receive
 *  meteordevelopment.meteorclient.events.world.TickEvent$Pre
 *  meteordevelopment.meteorclient.settings.BoolSetting$Builder
 *  meteordevelopment.meteorclient.settings.DoubleSetting$Builder
 *  meteordevelopment.meteorclient.settings.Setting
 *  meteordevelopment.meteorclient.settings.SettingGroup
 *  meteordevelopment.meteorclient.utils.player.InvUtils
 *  net.minecraft.class_1268
 *  net.minecraft.class_1297
 *  net.minecraft.class_1511
 *  net.minecraft.class_1542
 *  net.minecraft.class_1621
 *  net.minecraft.class_1657
 *  net.minecraft.class_1792
 *  net.minecraft.class_1799
 *  net.minecraft.class_1802
 *  net.minecraft.class_1937
 *  net.minecraft.class_2246
 *  net.minecraft.class_2338
 *  net.minecraft.class_2350
 *  net.minecraft.class_238
 *  net.minecraft.class_239
 *  net.minecraft.class_239$class_240
 *  net.minecraft.class_243
 *  net.minecraft.class_2596
 *  net.minecraft.class_2663
 *  net.minecraft.class_2680
 *  net.minecraft.class_3489
 *  net.minecraft.class_3965
 *  net.minecraft.class_3966
 */
package com.pptaddon.addon.modules;

import com.pptaddon.addon.PPTAddon;
import com.pptaddon.addon.modules.GrimHotbarRefill;
import com.pptaddon.addon.modules.PPTHandler;
import com.pptaddon.addon.modules.PPTModule;
import java.util.Random;
import meteordevelopment.meteorclient.events.entity.player.PlayerTickMovementEvent;
import meteordevelopment.meteorclient.events.entity.player.SendMovementPacketsEvent;
import meteordevelopment.meteorclient.events.packets.PacketEvent;
import meteordevelopment.meteorclient.events.world.TickEvent;
import meteordevelopment.meteorclient.settings.BoolSetting;
import meteordevelopment.meteorclient.settings.DoubleSetting;
import meteordevelopment.meteorclient.settings.Setting;
import meteordevelopment.meteorclient.settings.SettingGroup;
import meteordevelopment.meteorclient.utils.player.InvUtils;
import net.minecraft.class_1268;
import net.minecraft.class_1297;
import net.minecraft.class_1511;
import net.minecraft.class_1542;
import net.minecraft.class_1621;
import net.minecraft.class_1657;
import net.minecraft.class_1792;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_1937;
import net.minecraft.class_2246;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_238;
import net.minecraft.class_239;
import net.minecraft.class_243;
import net.minecraft.class_2596;
import net.minecraft.class_2663;
import net.minecraft.class_2680;
import net.minecraft.class_3489;
import net.minecraft.class_3965;
import net.minecraft.class_3966;

public final class PPTCrystalLegit
extends PPTModule {
    private final SettingGroup sgGeneral;
    private final Setting<Boolean> sync;
    private final Setting<Double> minCps;
    private final Setting<Double> maxCps;
    private final Setting<Boolean> placeObsidian;
    private final Setting<Boolean> stopOnKill;
    private final Setting<Boolean> autoRefillCrystal;
    private static final double LOOT_RADIUS = 10.0;
    private static final double CRYSTAL_RANGE_SQUARED = 25.0;
    private final Random random;
    private int breakDelayCounter;
    private int cooldownCounter;
    private int nextBreakDelay;
    private boolean useWasHeld;
    private long pausedUntil;
    private final GrimHotbarRefill refill;
    private int lastCrystalHotbarSlot;

    public PPTCrystalLegit() {
        super(PPTAddon.PPT_COMBAT, "Crystal Macro", "dat va dap crystal khi ban giu chuot phai");
        this.sgGeneral = this.settings.getDefaultGroup();
        this.sync = this.sgGeneral.add((Setting)((BoolSetting.Builder)((BoolSetting.Builder)((BoolSetting.Builder)new BoolSetting.Builder().name("sync")).description("cho server xac nhan truoc khi dat/pha")).defaultValue((Object)false)).build());
        this.minCps = this.sgGeneral.add((Setting)((DoubleSetting.Builder)((DoubleSetting.Builder)new DoubleSetting.Builder().name("min-cps")).description("toc do pha cham nhat")).defaultValue(8.0).min(1.0).max(20.0).sliderRange(1.0, 20.0).build());
        this.maxCps = this.sgGeneral.add((Setting)((DoubleSetting.Builder)((DoubleSetting.Builder)new DoubleSetting.Builder().name("max-cps")).description("toc do pha nhanh nhat")).defaultValue(12.0).min(1.0).max(20.0).sliderRange(1.0, 20.0).build());
        this.placeObsidian = this.sgGeneral.add((Setting)((BoolSetting.Builder)((BoolSetting.Builder)((BoolSetting.Builder)new BoolSetting.Builder().name("place-obsidian")).description("dat obsidian truoc khi ban khong nhin vao obsidian hoac bedrock")).defaultValue((Object)false)).build());
        this.stopOnKill = this.sgGeneral.add((Setting)((BoolSetting.Builder)((BoolSetting.Builder)((BoolSetting.Builder)new BoolSetting.Builder().name("stop-on-kill")).description("tam dung khi co nguoi chet gan do de tranh lam no do")).defaultValue((Object)true)).build());
        this.autoRefillCrystal = this.sgGeneral.add((Setting)((BoolSetting.Builder)((BoolSetting.Builder)((BoolSetting.Builder)new BoolSetting.Builder().name("auto-refill-crystal")).description("tu dong bom crystal vao hotbar")).defaultValue((Object)false)).build());
        this.random = new Random();
        this.refill = new GrimHotbarRefill((Object)this);
        this.lastCrystalHotbarSlot = -1;
    }

    @Override
    public void onActivate() {
        super.onActivate();
        this.resetLocal();
        this.rollBreakDelay();
    }

    @Override
    public void onDeactivate() {
        super.onDeactivate();
        this.resetLocal();
    }

    private void resetLocal() {
        this.breakDelayCounter = 0;
        this.cooldownCounter = 0;
        this.useWasHeld = false;
        this.pausedUntil = 0L;
        this.refill.cancel();
        this.lastCrystalHotbarSlot = -1;
    }

    private void rollBreakDelay() {
        double max;
        double min = (Double)this.minCps.get();
        if (min > (max = ((Double)this.maxCps.get()).doubleValue())) {
            double swap = min;
            min = max;
            max = swap;
        }
        double cps = min + (max - min) * this.random.nextDouble();
        this.nextBreakDelay = Math.max(1, (int)(20.0 / cps));
    }

    @PPTHandler(priority=100)
    private void onPlayerTickMovement(PlayerTickMovementEvent event) {
        this.refill.onPlayerTickMovement();
    }

    @PPTHandler(priority=-200)
    private void onSendMovementPacketsPost(SendMovementPacketsEvent.Post event) {
        this.refill.onSendMovementPacketsPost();
    }

    @PPTHandler
    private void onPacket(PacketEvent.Receive event) {
        if (!((Boolean)this.stopOnKill.get()).booleanValue()) {
            return;
        }
        class_2596 class_25962 = event.packet;
        if (!(class_25962 instanceof class_2663)) {
            return;
        }
        class_2663 packet = (class_2663)class_25962;
        if (packet.method_11470() != 3) {
            return;
        }
        if (this.mc.field_1687 == null || this.mc.field_1724 == null) {
            return;
        }
        class_1297 dead = packet.method_11469((class_1937)this.mc.field_1687);
        if (dead == null || dead == this.mc.field_1724) {
            return;
        }
        if ((double)dead.method_5739((class_1297)this.mc.field_1724) > 10.0) {
            return;
        }
        this.pausedUntil = System.currentTimeMillis() + 1500L;
    }

    @PPTHandler
    private void onTick(TickEvent.Pre event) {
        class_1511 nearest;
        int existingCrystalSlot;
        if (this.mc.field_1724 == null || this.mc.field_1755 != null) {
            this.refill.cancel();
            return;
        }
        this.tickCounters();
        if (((Boolean)this.stopOnKill.get()).booleanValue() && System.currentTimeMillis() < this.pausedUntil) {
            this.refill.cancel();
            return;
        }
        if (this.mc.field_1724.method_6115()) {
            return;
        }
        boolean useHeld = this.mc.field_1690.field_1904.method_1434();
        if (!useHeld) {
            this.useWasHeld = false;
            this.cooldownCounter = 0;
            this.refill.cancel();
            return;
        }
        if (!this.useWasHeld) {
            this.useWasHeld = true;
            this.cooldownCounter = 0;
        }
        if ((existingCrystalSlot = this.hotbarSlot(class_1802.field_8301)) >= 0) {
            this.lastCrystalHotbarSlot = existingCrystalSlot;
        }
        if (((Boolean)this.autoRefillCrystal.get()).booleanValue()) {
            int existing = existingCrystalSlot;
            if (existing >= 0) {
                this.refill.cancel();
            } else if (this.lastCrystalHotbarSlot >= 0) {
                GrimHotbarRefill.Result result = this.refill.request(class_1802.field_8301, this.lastCrystalHotbarSlot);
                if (result == GrimHotbarRefill.Result.Waiting) {
                    return;
                }
                if (result instanceof GrimHotbarRefill.Result.Ready) {
                    GrimHotbarRefill.Result.Ready ready = (GrimHotbarRefill.Result.Ready)result;
                    this.lastCrystalHotbarSlot = ready.hotbarSlot();
                    InvUtils.swap((int)ready.hotbarSlot(), (boolean)false);
                }
            } else {
                this.refill.cancel();
            }
        } else {
            this.refill.cancel();
        }
        class_1268 hand = class_1268.field_5808;
        if (this.mc.field_1724.method_6079().method_31574(class_1802.field_8301)) {
            hand = class_1268.field_5810;
        } else if (this.mc.field_1724.method_6047().method_31574(class_1802.field_8301)) {
            hand = class_1268.field_5808;
        } else {
            return;
        }
        class_239 target = this.mc.field_1765;
        if (target instanceof class_3966) {
            class_3966 entityHit = (class_3966)target;
            boolean attacked = this.onEntity(entityHit.method_17782());
            if (attacked && ((Boolean)this.sync.get()).booleanValue()) {
                return;
            }
        } else if (!((Boolean)this.sync.get()).booleanValue() && (nearest = this.findNearestCrystal()) != null) {
            this.onEntity((class_1297)nearest);
        }
        if (target instanceof class_3965) {
            class_3965 blockHit = (class_3965)target;
            this.onBlock(blockHit, hand);
        }
    }

    private class_1511 findNearestCrystal() {
        if (this.mc.field_1687 == null || this.mc.field_1724 == null) {
            return null;
        }
        class_1511 nearest = null;
        double nearestDistance = Double.MAX_VALUE;
        for (class_1297 entity : this.mc.field_1687.method_18112()) {
            double distance;
            class_1511 crystal;
            if (!(entity instanceof class_1511) || (crystal = (class_1511)entity).method_31481() || !((distance = this.mc.field_1724.method_5858((class_1297)crystal)) <= 25.0) || !(distance < nearestDistance)) continue;
            nearest = crystal;
            nearestDistance = distance;
        }
        return nearest;
    }

    private void tickCounters() {
        if (this.breakDelayCounter > 0) {
            --this.breakDelayCounter;
        }
        if (this.cooldownCounter > 0) {
            --this.cooldownCounter;
        }
    }

    private void onBlock(class_3965 blockHit, class_1268 crystalHand) {
        boolean solidEnough;
        if (blockHit.method_17783() != class_239.class_240.field_1332) {
            return;
        }
        class_2338 pos = blockHit.method_17777();
        class_2680 state = this.mc.field_1687.method_8320(pos);
        boolean bl = solidEnough = state.method_27852(class_2246.field_10540) || state.method_27852(class_2246.field_9987);
        if (!solidEnough) {
            if (((Boolean)this.placeObsidian.get()).booleanValue() && this.cooldownCounter <= 0) {
                this.startAndFinishObsidian(blockHit, crystalHand);
            }
            return;
        }
        if (!this.canPlaceCrystal(pos)) {
            return;
        }
        if (this.lootNearby(pos.method_10084())) {
            return;
        }
        this.mc.field_1761.method_2896(this.mc.field_1724, crystalHand, blockHit);
        this.mc.field_1724.method_6104(crystalHand);
    }

    private void startAndFinishObsidian(class_3965 blockHit, class_1268 crystalHand) {
        class_2338 obbyPos;
        int crystal;
        if (this.mc.field_1724 == null || this.mc.field_1687 == null) {
            return;
        }
        int slot = this.hotbarSlot(class_1802.field_8281);
        if (slot == -1) {
            return;
        }
        InvUtils.swap((int)slot, (boolean)false);
        this.mc.field_1761.method_2896(this.mc.field_1724, class_1268.field_5808, blockHit);
        this.mc.field_1724.method_6104(class_1268.field_5808);
        if (crystalHand == class_1268.field_5808 && (crystal = this.hotbarSlot(class_1802.field_8301)) != -1) {
            InvUtils.swap((int)crystal, (boolean)false);
        }
        if (this.canPlaceCrystal(obbyPos = blockHit.method_17777().method_10093(blockHit.method_17780())) && !this.lootNearby(obbyPos.method_10084())) {
            class_3965 crystalHit = new class_3965(new class_243((double)obbyPos.method_10263() + 0.5, (double)obbyPos.method_10264() + 1.0, (double)obbyPos.method_10260() + 0.5), class_2350.field_11036, obbyPos, false);
            this.mc.field_1761.method_2896(this.mc.field_1724, crystalHand, crystalHit);
            this.mc.field_1724.method_6104(crystalHand);
        }
        this.cooldownCounter = 6;
    }

    private boolean onEntity(class_1297 entity) {
        if (this.breakDelayCounter > 0) {
            return false;
        }
        if (this.mc.field_1724 == null || this.mc.field_1761 == null) {
            return false;
        }
        if (entity == null || entity.method_31481() || !entity.method_5805()) {
            return false;
        }
        if (!(entity instanceof class_1511) && !(entity instanceof class_1621)) {
            return false;
        }
        if (this.lootNearby(entity.method_24515())) {
            return false;
        }
        this.mc.field_1761.method_2918((class_1657)this.mc.field_1724, entity);
        this.mc.field_1724.method_6104(class_1268.field_5808);
        this.breakDelayCounter = this.nextBreakDelay;
        this.rollBreakDelay();
        return true;
    }

    private boolean canPlaceCrystal(class_2338 pos) {
        if (this.mc.field_1687 == null) {
            return false;
        }
        class_2338 above = pos.method_10084();
        if (!this.mc.field_1687.method_22347(above)) {
            return false;
        }
        if (!((Boolean)this.sync.get()).booleanValue()) {
            return true;
        }
        int x = above.method_10263();
        int y = above.method_10264();
        int z = above.method_10260();
        return this.mc.field_1687.method_8335(null, new class_238((double)x, (double)y, (double)z, (double)x + 1.0, (double)y + 2.0, (double)z + 1.0)).isEmpty();
    }

    private boolean lootNearby(class_2338 pos) {
        if (this.mc.field_1687 == null || pos == null) {
            return false;
        }
        class_238 area = new class_238((double)pos.method_10263() - 10.0, (double)pos.method_10264() - 10.0, (double)pos.method_10260() - 10.0, (double)pos.method_10263() + 10.0, (double)pos.method_10264() + 10.0, (double)pos.method_10260() + 10.0);
        for (class_1297 entity : this.mc.field_1687.method_8335(null, area)) {
            class_1542 item;
            class_1799 stack;
            if (!(entity instanceof class_1542) || (stack = (item = (class_1542)entity).method_6983()).method_7960()) continue;
            if (stack.method_31574(class_1802.field_8833)) {
                return true;
            }
            if (stack.method_31573(class_3489.field_42611)) {
                return true;
            }
            if (!stack.method_31573(class_3489.field_48297) && !stack.method_31573(class_3489.field_48296) && !stack.method_31573(class_3489.field_48295) && !stack.method_31573(class_3489.field_48294)) continue;
            return true;
        }
        return false;
    }

    private int hotbarSlot(class_1792 item) {
        if (this.mc.field_1724 == null) {
            return -1;
        }
        for (int i = 0; i < 9; ++i) {
            if (!this.mc.field_1724.method_31548().method_5438(i).method_31574(item)) continue;
            return i;
        }
        return -1;
    }
}


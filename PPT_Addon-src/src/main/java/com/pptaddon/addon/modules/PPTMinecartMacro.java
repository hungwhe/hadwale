/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  meteordevelopment.meteorclient.events.entity.player.PlayerTickMovementEvent
 *  meteordevelopment.meteorclient.events.entity.player.SendMovementPacketsEvent$Post
 *  meteordevelopment.meteorclient.events.packets.PacketEvent$Sent
 *  meteordevelopment.meteorclient.events.world.TickEvent$Pre
 *  meteordevelopment.meteorclient.settings.BoolSetting$Builder
 *  meteordevelopment.meteorclient.settings.DoubleSetting$Builder
 *  meteordevelopment.meteorclient.settings.IntSetting$Builder
 *  meteordevelopment.meteorclient.settings.Setting
 *  meteordevelopment.meteorclient.settings.SettingGroup
 *  meteordevelopment.meteorclient.utils.player.FindItemResult
 *  meteordevelopment.meteorclient.utils.player.InvUtils
 *  net.minecraft.class_1268
 *  net.minecraft.class_1297
 *  net.minecraft.class_1667
 *  net.minecraft.class_1792
 *  net.minecraft.class_1802
 *  net.minecraft.class_2338
 *  net.minecraft.class_2350
 *  net.minecraft.class_238
 *  net.minecraft.class_239$class_240
 *  net.minecraft.class_243
 *  net.minecraft.class_2596
 *  net.minecraft.class_2846
 *  net.minecraft.class_2846$class_2847
 *  net.minecraft.class_2885
 *  net.minecraft.class_3532
 *  net.minecraft.class_3959
 *  net.minecraft.class_3959$class_242
 *  net.minecraft.class_3959$class_3960
 *  net.minecraft.class_3965
 *  net.minecraft.class_636
 *  net.minecraft.class_638
 *  net.minecraft.class_7204
 */
package com.pptaddon.addon.modules;

import com.pptaddon.addon.PPTAddon;
import com.pptaddon.addon.modules.GrimHotbarRefill;
import com.pptaddon.addon.modules.PPTHandler;
import com.pptaddon.addon.modules.PPTModule;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.reflect.Method;
import meteordevelopment.meteorclient.events.entity.player.PlayerTickMovementEvent;
import meteordevelopment.meteorclient.events.entity.player.SendMovementPacketsEvent;
import meteordevelopment.meteorclient.events.packets.PacketEvent;
import meteordevelopment.meteorclient.events.world.TickEvent;
import meteordevelopment.meteorclient.settings.BoolSetting;
import meteordevelopment.meteorclient.settings.DoubleSetting;
import meteordevelopment.meteorclient.settings.IntSetting;
import meteordevelopment.meteorclient.settings.Setting;
import meteordevelopment.meteorclient.settings.SettingGroup;
import meteordevelopment.meteorclient.utils.player.FindItemResult;
import meteordevelopment.meteorclient.utils.player.InvUtils;
import net.minecraft.class_1268;
import net.minecraft.class_1297;
import net.minecraft.class_1667;
import net.minecraft.class_1792;
import net.minecraft.class_1802;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_238;
import net.minecraft.class_239;
import net.minecraft.class_243;
import net.minecraft.class_2596;
import net.minecraft.class_2846;
import net.minecraft.class_2885;
import net.minecraft.class_3532;
import net.minecraft.class_3959;
import net.minecraft.class_3965;
import net.minecraft.class_636;
import net.minecraft.class_638;
import net.minecraft.class_7204;

public class PPTMinecartMacro
extends PPTModule {
    private final SettingGroup sgGeneral;
    public final Setting<Double> maxDistance;
    public final Setting<Boolean> refillSetting;
    public final Setting<Integer> refillSlot;
    private final GrimHotbarRefill refill;
    private int bowCharge;
    private class_2338 pendingCartPos;
    private int pendingCartTick;
    private static final MethodHandle SEQUENCED_PACKET_SENDER = PPTMinecartMacro.findSequencedPacketSender();

    private static MethodHandle findSequencedPacketSender() {
        for (Method method : class_636.class.getDeclaredMethods()) {
            Class<?>[] parameters = method.getParameterTypes();
            if (method.getReturnType() != Void.TYPE || parameters.length != 2 || parameters[0] != class_638.class || parameters[1] != class_7204.class) continue;
            try {
                method.setAccessible(true);
                return MethodHandles.lookup().unreflect(method);
            }
            catch (IllegalAccessException | RuntimeException ignored) {
                return null;
            }
        }
        return null;
    }

    private void sendSequencedPacket(class_3965 hit) {
        if (SEQUENCED_PACKET_SENDER == null) {
            return;
        }
        class_7204 creator = sequence -> new class_2885(class_1268.field_5808, hit, sequence);
        try {
            SEQUENCED_PACKET_SENDER.invoke(this.mc.field_1761, this.mc.field_1687, creator);
        }
        catch (Throwable throwable) {
            // empty catch block
        }
    }

    public PPTMinecartMacro() {
        super(PPTAddon.PPT_COMBAT, "minecart-macro", "Places a rail and TNT minecart where your arrow lands. Skidded from ThunderHack.");
        this.sgGeneral = this.settings.getDefaultGroup();
        this.maxDistance = this.sgGeneral.add((Setting)((DoubleSetting.Builder)((DoubleSetting.Builder)new DoubleSetting.Builder().name("max-distance")).description("Maximum distance from the eyes to place the rail/cart.")).defaultValue(4.0).min(2.0).sliderMax(6.0).build());
        this.refillSetting = this.sgGeneral.add((Setting)((BoolSetting.Builder)((BoolSetting.Builder)((BoolSetting.Builder)new BoolSetting.Builder().name("refill")).description("Refills TNT Minecarts into your hotbar using Grim safe refill.")).defaultValue((Object)true)).build());
        this.refillSlot = this.sgGeneral.add((Setting)((IntSetting.Builder)((IntSetting.Builder)((IntSetting.Builder)((IntSetting.Builder)new IntSetting.Builder().name("refill-slot")).description("The hotbar slot to refill TNT minecarts into (1-9).")).defaultValue((Object)9)).min(1).max(9).sliderMax(9).visible(() -> this.refillSetting.get())).build());
        this.refill = new GrimHotbarRefill((Object)this);
        this.bowCharge = 0;
        this.pendingCartPos = null;
        this.pendingCartTick = 0;
    }

    @Override
    public void onDeactivate() {
        this.refill.cancel();
    }

    @PPTHandler(priority=100)
    private void onPlayerTickMovement(PlayerTickMovementEvent event) {
        this.refill.onPlayerTickMovement();
        if (this.pendingCartPos != null) {
            if (this.pendingCartTick > 0) {
                --this.pendingCartTick;
            } else {
                FindItemResult cartResult = InvUtils.findInHotbar((class_1792[])new class_1792[]{class_1802.field_8069});
                if (cartResult.found()) {
                    InvUtils.swap((int)cartResult.slot(), (boolean)true);
                    class_3965 cartHit = new class_3965(new class_243((double)this.pendingCartPos.method_10263() + 0.5, (double)this.pendingCartPos.method_10084().method_10264() + 0.125, (double)this.pendingCartPos.method_10260() + 0.5), class_2350.field_11036, this.pendingCartPos.method_10084(), false);
                    this.sendSequencedPacket(cartHit);
                    InvUtils.swapBack();
                }
                this.pendingCartPos = null;
            }
        }
    }

    @PPTHandler(priority=-200)
    private void onSendMovementPacketsPost(SendMovementPacketsEvent.Post event) {
        this.refill.onSendMovementPacketsPost();
    }

    @PPTHandler
    private void onTick(TickEvent.Pre event) {
        if (this.mc.field_1724.method_6115() && this.mc.field_1724.method_6047().method_7909() == class_1802.field_8102) {
            this.bowCharge = this.mc.field_1724.method_6048();
        }
        if (!((Boolean)this.refillSetting.get()).booleanValue()) {
            this.refill.cancel();
            return;
        }
        this.refill.requestExact(class_1802.field_8069, (Integer)this.refillSlot.get() - 1);
    }

    @PPTHandler
    private void onPacketSend(PacketEvent.Sent event) {
        double distSq;
        class_2338 bp;
        class_2846 action;
        class_2596 class_25962 = event.packet;
        if (class_25962 instanceof class_2846 && (action = (class_2846)class_25962).method_12363() == class_2846.class_2847.field_12974 && this.mc.field_1724.method_6047().method_7909() == class_1802.field_8102 && (bp = this.calcTrajectory(this.mc.field_1724.method_36454())) != null && (distSq = this.mc.field_1724.method_5707(bp.method_46558())) <= (Double)this.maxDistance.get() * (Double)this.maxDistance.get() && distSq > 3.0) {
            FindItemResult railResult = InvUtils.findInHotbar((class_1792[])new class_1792[]{class_1802.field_8129, class_1802.field_8655, class_1802.field_8211, class_1802.field_8848});
            FindItemResult cartResult = InvUtils.findInHotbar((class_1792[])new class_1792[]{class_1802.field_8069});
            if (railResult.found() && cartResult.found()) {
                InvUtils.swap((int)railResult.slot(), (boolean)true);
                class_3965 railHit = new class_3965(new class_243((double)bp.method_10263() + 0.5, (double)bp.method_10264() + 1.0, (double)bp.method_10260() + 0.5), class_2350.field_11036, bp, false);
                this.sendSequencedPacket(railHit);
                InvUtils.swapBack();
                this.pendingCartPos = bp;
                this.pendingCartTick = 1;
            }
        }
    }

    private class_2338 calcTrajectory(float yaw) {
        double x = this.mc.field_1724.method_23317();
        double y = this.mc.field_1724.method_23318() + (double)this.mc.field_1724.method_18381(this.mc.field_1724.method_18376()) - 0.1000000014901161;
        double z = this.mc.field_1724.method_23321();
        double motionX = -class_3532.method_15374((double)(yaw / 180.0f * (float)Math.PI)) * class_3532.method_15362((double)(this.mc.field_1724.method_36455() / 180.0f * (float)Math.PI));
        double motionY = -class_3532.method_15374((double)(this.mc.field_1724.method_36455() / 180.0f * 3.141593f));
        double motionZ = class_3532.method_15362((double)(yaw / 180.0f * (float)Math.PI)) * class_3532.method_15362((double)(this.mc.field_1724.method_36455() / 180.0f * (float)Math.PI));
        float power = (float)this.bowCharge / 20.0f;
        if ((power = (power * power + power * 2.0f) / 3.0f) > 1.0f) {
            power = 1.0f;
        }
        float distance = class_3532.method_15355((float)((float)(motionX * motionX + motionY * motionY + motionZ * motionZ)));
        motionX /= (double)distance;
        motionY /= (double)distance;
        motionZ /= (double)distance;
        float pow = power * 3.0f;
        motionX *= (double)pow;
        motionY *= (double)pow;
        motionZ *= (double)pow;
        if (!this.mc.field_1724.method_24828()) {
            motionY += this.mc.field_1724.method_18798().method_10214();
        }
        for (int i = 0; i < 300; ++i) {
            class_243 lastPos = new class_243(x, y, z);
            motionX *= 0.99;
            motionY *= 0.99;
            class_243 pos = new class_243(x += motionX, y += (motionY -= (double)0.05f), z += (motionZ *= 0.99));
            for (class_1297 ent : this.mc.field_1687.method_18112()) {
                if (ent instanceof class_1667 || ent.equals((Object)this.mc.field_1724) || !ent.method_5829().method_994(new class_238(x - 0.3, y - 0.3, z - 0.3, x + 0.3, y + 0.3, z + 0.3))) continue;
                return null;
            }
            class_3965 bhr = this.mc.field_1687.method_17742(new class_3959(lastPos, pos, class_3959.class_3960.field_17559, class_3959.class_242.field_1348, (class_1297)this.mc.field_1724));
            if (bhr != null && bhr.method_17783() == class_239.class_240.field_1332) {
                return bhr.method_17777();
            }
            if (y <= -65.0) break;
        }
        return null;
    }
}


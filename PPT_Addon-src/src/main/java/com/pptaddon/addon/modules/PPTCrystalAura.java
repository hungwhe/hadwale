/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  meteordevelopment.meteorclient.events.world.TickEvent$Pre
 *  meteordevelopment.meteorclient.settings.BoolSetting$Builder
 *  meteordevelopment.meteorclient.settings.DoubleSetting$Builder
 *  meteordevelopment.meteorclient.settings.IntSetting$Builder
 *  meteordevelopment.meteorclient.settings.Setting
 *  meteordevelopment.meteorclient.settings.SettingGroup
 *  meteordevelopment.meteorclient.systems.friends.Friends
 *  meteordevelopment.meteorclient.systems.modules.Module
 *  meteordevelopment.meteorclient.systems.modules.Modules
 *  meteordevelopment.meteorclient.systems.modules.combat.CrystalAura
 *  meteordevelopment.meteorclient.utils.entity.DamageUtils
 *  meteordevelopment.meteorclient.utils.player.FindItemResult
 *  meteordevelopment.meteorclient.utils.player.InvUtils
 *  meteordevelopment.meteorclient.utils.world.BlockUtils
 *  meteordevelopment.orbit.EventHandler
 *  net.minecraft.class_1297
 *  net.minecraft.class_1309
 *  net.minecraft.class_1657
 *  net.minecraft.class_1792
 *  net.minecraft.class_2246
 *  net.minecraft.class_2248
 *  net.minecraft.class_2338
 *  net.minecraft.class_238
 *  net.minecraft.class_243
 *  net.minecraft.class_2680
 */
package com.pptaddon.addon.modules;

import com.pptaddon.addon.PPTAddon;
import meteordevelopment.meteorclient.events.world.TickEvent;
import meteordevelopment.meteorclient.settings.BoolSetting;
import meteordevelopment.meteorclient.settings.DoubleSetting;
import meteordevelopment.meteorclient.settings.IntSetting;
import meteordevelopment.meteorclient.settings.Setting;
import meteordevelopment.meteorclient.settings.SettingGroup;
import meteordevelopment.meteorclient.systems.friends.Friends;
import meteordevelopment.meteorclient.systems.modules.Module;
import meteordevelopment.meteorclient.systems.modules.Modules;
import meteordevelopment.meteorclient.systems.modules.combat.CrystalAura;
import meteordevelopment.meteorclient.utils.entity.DamageUtils;
import meteordevelopment.meteorclient.utils.player.FindItemResult;
import meteordevelopment.meteorclient.utils.player.InvUtils;
import meteordevelopment.meteorclient.utils.world.BlockUtils;
import meteordevelopment.orbit.EventHandler;
import net.minecraft.class_1297;
import net.minecraft.class_1309;
import net.minecraft.class_1657;
import net.minecraft.class_1792;
import net.minecraft.class_2246;
import net.minecraft.class_2248;
import net.minecraft.class_2338;
import net.minecraft.class_238;
import net.minecraft.class_243;
import net.minecraft.class_2680;

public final class PPTCrystalAura
extends Module {
    private final SettingGroup sg;
    private final Setting<Boolean> crystalBase;
    private final Setting<Boolean> autoCrystalAura;
    private final Setting<Double> targetRange;
    private final Setting<Double> minDamage;
    private final Setting<Double> maxSelfDamage;
    private final Setting<Double> placeRange;
    private final Setting<Integer> placeDelay;
    private final Setting<Integer> wallsRange;
    private final Setting<Boolean> rotateObsidian;
    private int placeTimer;
    private boolean enabledMeteorCrystalAura;

    public PPTCrystalAura() {
        super(PPTAddon.PPT_COMBAT, "ppt-crystal-aura", "CrystalAura voi CrystalBase Obsidian thong minh.");
        this.sg = this.settings.getDefaultGroup();
        this.crystalBase = this.sg.add((Setting)((BoolSetting.Builder)((BoolSetting.Builder)((BoolSetting.Builder)new BoolSetting.Builder().name("crystal-base")).description("Tu dong tim va dat Obsidian thong minh.")).defaultValue((Object)true)).build());
        this.autoCrystalAura = this.sg.add((Setting)((BoolSetting.Builder)((BoolSetting.Builder)((BoolSetting.Builder)new BoolSetting.Builder().name("auto-crystal-aura")).description("Tu dong bat CrystalAura cua Meteor.")).defaultValue((Object)true)).build());
        this.targetRange = this.sg.add((Setting)((DoubleSetting.Builder)((DoubleSetting.Builder)new DoubleSetting.Builder().name("target-range")).description("Khoang cach tim muc tieu.")).defaultValue(10.0).min(1.0).sliderMax(15.0).build());
        this.minDamage = this.sg.add((Setting)((DoubleSetting.Builder)((DoubleSetting.Builder)new DoubleSetting.Builder().name("min-damage")).description("Damage toi thieu len muc tieu.")).defaultValue(2.0).min(0.0).sliderMax(20.0).build());
        this.maxSelfDamage = this.sg.add((Setting)((DoubleSetting.Builder)((DoubleSetting.Builder)new DoubleSetting.Builder().name("max-self-damage")).description("Damage toi da len ban than.")).defaultValue(20.0).min(0.0).sliderMax(36.0).build());
        this.placeRange = this.sg.add((Setting)((DoubleSetting.Builder)((DoubleSetting.Builder)new DoubleSetting.Builder().name("place-range")).description("Tam tim vi tri dat crystal base.")).defaultValue(5.0).min(1.0).sliderMax(7.0).build());
        this.placeDelay = this.sg.add((Setting)((IntSetting.Builder)((IntSetting.Builder)((IntSetting.Builder)new IntSetting.Builder().name("place-delay")).description("Delay giua cac lan dat Obsidian.")).defaultValue((Object)0)).min(0).sliderMax(10).build());
        this.wallsRange = this.sg.add((Setting)((IntSetting.Builder)((IntSetting.Builder)((IntSetting.Builder)new IntSetting.Builder().name("walls-range")).description("Tam dat va pha crystal qua block.")).defaultValue((Object)6)).min(1).sliderMax(16).build());
        this.rotateObsidian = this.sg.add((Setting)((BoolSetting.Builder)((BoolSetting.Builder)((BoolSetting.Builder)new BoolSetting.Builder().name("rotate-obsidian")).description("Rotate server-side khi dat Obsidian.")).defaultValue((Object)true)).build());
    }

    public void onActivate() {
        this.placeTimer = 0;
        this.enabledMeteorCrystalAura = false;
        CrystalAura aura = (CrystalAura)Modules.get().get(CrystalAura.class);
        if (aura == null) {
            return;
        }
        this.configureMeteorAura(aura);
        if (((Boolean)this.autoCrystalAura.get()).booleanValue() && !aura.isActive()) {
            aura.toggle();
            this.enabledMeteorCrystalAura = true;
        }
    }

    public void onDeactivate() {
        CrystalAura aura;
        if (this.enabledMeteorCrystalAura && (aura = (CrystalAura)Modules.get().get(CrystalAura.class)) != null && aura.isActive()) {
            aura.toggle();
        }
        this.enabledMeteorCrystalAura = false;
    }

    @EventHandler
    private void onTick(TickEvent.Pre event) {
        if (this.mc.field_1724 == null || this.mc.field_1687 == null) {
            return;
        }
        if (this.placeTimer > 0) {
            --this.placeTimer;
        }
        if (!((Boolean)this.crystalBase.get()).booleanValue()) {
            return;
        }
        if (this.placeTimer > 0) {
            return;
        }
        class_1657 target = this.findTarget();
        if (target == null) {
            return;
        }
        FindItemResult obsidian = InvUtils.findInHotbar((class_1792[])new class_1792[]{class_2246.field_10260.method_8389()});
        if (!obsidian.found()) {
            return;
        }
        class_2338 base = this.findBestCrystalBase(target);
        if (base == null) {
            return;
        }
        class_2680 state = this.mc.field_1687.method_8320(base);
        if (state.method_27852(class_2246.field_10260)) {
            return;
        }
        if (!BlockUtils.canPlaceBlock((class_2338)base, (boolean)true, (class_2248)class_2246.field_10260)) {
            return;
        }
        if (!this.hasPlaceSupport(base)) {
            return;
        }
        if (BlockUtils.place((class_2338)base, (FindItemResult)obsidian, (boolean)((Boolean)this.rotateObsidian.get()), (int)100, (boolean)true, (boolean)true, (boolean)true)) {
            this.placeTimer = (Integer)this.placeDelay.get();
        }
    }

    private class_1657 findTarget() {
        class_1657 best = null;
        double maxDistance = (Double)this.targetRange.get() * (Double)this.targetRange.get();
        for (class_1657 player : this.mc.field_1687.method_18456()) {
            double distance;
            if (player == null || player == this.mc.field_1724 || player.method_31481() || player.method_29504() || Friends.get() != null && Friends.get().isFriend(player) || !((distance = this.mc.field_1724.method_5707(player.method_73189())) <= maxDistance)) continue;
            maxDistance = distance;
            best = player;
        }
        return best;
    }

    private class_2338 findBestCrystalBase(class_1657 target) {
        class_2338 feet = target.method_24515();
        int radius = (int)Math.ceil((Double)this.placeRange.get());
        double rangeSquared = (Double)this.placeRange.get() * (Double)this.placeRange.get();
        class_2338 best = null;
        double bestScore = -1.7976931348623157E308;
        for (int x = -radius; x <= radius; ++x) {
            for (int z = -radius; z <= radius; ++z) {
                for (int y = -1; y <= 1; ++y) {
                    class_2680 state;
                    boolean alreadyObsidian;
                    class_2338 pos = feet.method_10069(x, y, z);
                    double distance = this.mc.field_1724.method_5707(pos.method_46558());
                    if (distance > rangeSquared || !(alreadyObsidian = (state = this.mc.field_1687.method_8320(pos)).method_27852(class_2246.field_10260)) && !BlockUtils.canPlaceBlock((class_2338)pos, (boolean)true, (class_2248)class_2246.field_10260) || !alreadyObsidian && !this.hasPlaceSupport(pos)) continue;
                    class_2338 crystalPosition = pos.method_10084();
                    class_2338 crystalTop = crystalPosition.method_10084();
                    if (!this.isAir(crystalPosition) || !this.isAir(crystalTop) || this.isBlockedByEntity(crystalPosition)) continue;
                    class_243 explosionPosition = new class_243((double)crystalPosition.method_10263() + 0.5, (double)crystalPosition.method_10264() + 1.0, (double)crystalPosition.method_10260() + 0.5);
                    double targetDamage = DamageUtils.crystalDamage((class_1309)target, (class_243)explosionPosition);
                    double selfDamage = DamageUtils.crystalDamage((class_1309)this.mc.field_1724, (class_243)explosionPosition);
                    if (targetDamage < (Double)this.minDamage.get() || selfDamage > (Double)this.maxSelfDamage.get()) continue;
                    double score = targetDamage - selfDamage * 0.25 - distance * 0.01;
                    if (alreadyObsidian) {
                        score += 4.0;
                    }
                    if (!((score -= target.method_5707(explosionPosition) * 0.01) > bestScore)) continue;
                    bestScore = score;
                    best = pos;
                }
            }
        }
        return best;
    }

    private boolean hasPlaceSupport(class_2338 pos) {
        class_2338[] supports;
        for (class_2338 support : supports = new class_2338[]{pos.method_10074(), pos.method_10069(0, 0, -1), pos.method_10069(0, 0, 1), pos.method_10069(-1, 0, 0), pos.method_10069(1, 0, 0)}) {
            class_2680 state = this.mc.field_1687.method_8320(support);
            if (BlockUtils.canPlaceBlock((class_2338)support, (boolean)true, (class_2248)class_2246.field_10260) || state.method_27852(class_2246.field_10260)) continue;
            return true;
        }
        return false;
    }

    private boolean isAir(class_2338 pos) {
        return this.mc.field_1687.method_8320(pos).method_27852(class_2246.field_10124);
    }

    private boolean isBlockedByEntity(class_2338 pos) {
        class_243 center = pos.method_46558();
        for (class_1297 entity : this.mc.field_1687.method_18112()) {
            if (entity == null || entity == this.mc.field_1724 || !entity.method_5829().method_994(new class_238(pos).method_1009(0.0, 0.0, 0.0))) continue;
            return true;
        }
        return false;
    }

    private void configureMeteorAura(CrystalAura aura) {
        this.set(aura, "place", "true");
        this.set(aura, "break", "true");
        this.set(aura, "fast-break", "true");
        this.set(aura, "auto-switch", "Silent");
        this.set(aura, "anti-weakness", "Silent");
        this.set(aura, "rotate", "true");
        this.set(aura, "anti-suicide", "true");
        this.set(aura, "face-place", "true");
        this.set(aura, "face-place-health", "12.21");
        this.set(aura, "min-damage", "2.0");
        this.set(aura, "max-self-damage", "20.0");
        this.set(aura, "target-range", "10.0");
        this.set(aura, "place-range", "5.0");
        this.set(aura, "walls-range", String.valueOf(this.wallsRange.get()));
        this.set(aura, "pause-on-use", "false");
        this.set(aura, "pause-on-mine", "false");
        this.set(aura, "pause-on-lag", "false");
        if (((Boolean)this.crystalBase.get()).booleanValue()) {
            this.set(aura, "support", "Disabled");
        } else {
            this.set(aura, "support", "Fast");
        }
    }

    private void set(CrystalAura aura, String name, String value) {
        try {
            Setting setting = aura.settings.get(name);
            if (setting != null) {
                setting.parse(value);
            }
        }
        catch (Throwable throwable) {
            // empty catch block
        }
    }
}


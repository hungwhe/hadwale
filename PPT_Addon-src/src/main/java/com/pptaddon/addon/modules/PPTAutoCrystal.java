/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  meteordevelopment.meteorclient.events.world.TickEvent$Pre
 *  meteordevelopment.meteorclient.settings.BoolSetting$Builder
 *  meteordevelopment.meteorclient.settings.DoubleSetting$Builder
 *  meteordevelopment.meteorclient.settings.EnumSetting$Builder
 *  meteordevelopment.meteorclient.settings.IntSetting$Builder
 *  meteordevelopment.meteorclient.settings.Setting
 *  meteordevelopment.meteorclient.settings.SettingGroup
 *  meteordevelopment.meteorclient.systems.friends.Friends
 *  meteordevelopment.meteorclient.systems.modules.Categories
 *  meteordevelopment.meteorclient.systems.modules.Module
 *  meteordevelopment.meteorclient.utils.entity.DamageUtils
 *  meteordevelopment.meteorclient.utils.player.FindItemResult
 *  meteordevelopment.meteorclient.utils.player.InvUtils
 *  meteordevelopment.meteorclient.utils.player.Rotations
 *  meteordevelopment.orbit.EventHandler
 *  net.minecraft.class_1268
 *  net.minecraft.class_1297
 *  net.minecraft.class_1309
 *  net.minecraft.class_1511
 *  net.minecraft.class_1657
 *  net.minecraft.class_1792
 *  net.minecraft.class_1802
 *  net.minecraft.class_2246
 *  net.minecraft.class_2338
 *  net.minecraft.class_2350
 *  net.minecraft.class_238
 *  net.minecraft.class_2382
 *  net.minecraft.class_243
 *  net.minecraft.class_2680
 *  net.minecraft.class_3965
 */
package com.pptaddon.addon.modules;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import meteordevelopment.meteorclient.events.world.TickEvent;
import meteordevelopment.meteorclient.settings.BoolSetting;
import meteordevelopment.meteorclient.settings.DoubleSetting;
import meteordevelopment.meteorclient.settings.EnumSetting;
import meteordevelopment.meteorclient.settings.IntSetting;
import meteordevelopment.meteorclient.settings.Setting;
import meteordevelopment.meteorclient.settings.SettingGroup;
import meteordevelopment.meteorclient.systems.friends.Friends;
import meteordevelopment.meteorclient.systems.modules.Categories;
import meteordevelopment.meteorclient.systems.modules.Module;
import meteordevelopment.meteorclient.utils.entity.DamageUtils;
import meteordevelopment.meteorclient.utils.player.FindItemResult;
import meteordevelopment.meteorclient.utils.player.InvUtils;
import meteordevelopment.meteorclient.utils.player.Rotations;
import meteordevelopment.orbit.EventHandler;
import net.minecraft.class_1268;
import net.minecraft.class_1297;
import net.minecraft.class_1309;
import net.minecraft.class_1511;
import net.minecraft.class_1657;
import net.minecraft.class_1792;
import net.minecraft.class_1802;
import net.minecraft.class_2246;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_238;
import net.minecraft.class_2382;
import net.minecraft.class_243;
import net.minecraft.class_2680;
import net.minecraft.class_3965;

public final class PPTAutoCrystal
extends Module {
    private final SettingGroup general;
    private final SettingGroup burst;
    private final SettingGroup place;
    private final SettingGroup breakGroup;
    private final SettingGroup rotation;
    private final SettingGroup pause;
    private final SettingGroup render;
    private final Setting<Double> targetRange;
    private final Setting<Integer> maxTargets;
    private final Setting<Double> minDamage;
    private final Setting<Double> facePlaceHealth;
    private final Setting<Double> maxSelfDamage;
    private final Setting<Double> minAdvantage;
    private final Setting<Boolean> antiSuicide;
    private final Setting<SequentialMode> sequential;
    private final Setting<Boolean> predictMovement;
    private final Setting<CombatMode> combatMode;
    private final Setting<TimingMode> timing;
    private final Setting<Boolean> burstEnabled;
    private final Setting<Integer> burstDuration;
    private final Setting<Integer> burstCooldown;
    private final Setting<Boolean> placeEnabled;
    private final Setting<Double> placeRange;
    private final Setting<Integer> minPlaceDelay;
    private final Setting<Integer> maxPlaceDelay;
    private final Setting<Boolean> multiPointPlace;
    private final Setting<Boolean> supportEnabled;
    private final Setting<Integer> supportRange;
    private final Setting<Boolean> silentPlace;
    private final Setting<Boolean> breakEnabled;
    private final Setting<Boolean> ownCrystalsOnly;
    private final Setting<Double> breakRange;
    private final Setting<Integer> minBreakDelay;
    private final Setting<Integer> maxBreakDelay;
    private final Setting<Integer> retryDelay;
    private final Setting<Integer> maxAttempts;
    private final Setting<Boolean> explosionInhibit;
    private final Setting<Boolean> antiWeakness;
    private final Setting<Boolean> soundConfirm;
    private final Setting<Boolean> rotationHold;
    private final Setting<Double> yawStep;
    private final Setting<Double> pitchStep;
    private final Setting<Boolean> pauseOnUse;
    private final Setting<Boolean> pauseOnMine;
    private final Setting<Double> pauseHealth;
    private final Setting<Boolean> renderEnabled;
    private final Setting<Boolean> crystalChams;
    private final Setting<Double> chamsRange;
    private final Setting<Double> chamsScale;
    private final Setting<ShapeMode> chamsShape;
    private final Setting<Boolean> renderPlace;
    private final Setting<Boolean> renderBreak;
    private int placeTimer;
    private int breakTimer;
    private int tick;
    private long burstStarted;
    private long burstEnded;
    private TargetData target;
    private Candidate lastPlace;
    private class_2338 lastSupportBase;
    private final Set<Integer> inhibited;
    private final Set<class_2338> ownBases;
    private final Map<Integer, Integer> attempts;

    public PPTAutoCrystal() {
        super(Categories.Combat, "ppt-auto-crystal", "Crystal Aura voi Support Obsidian va rotation on dinh.");
        this.general = this.settings.getDefaultGroup();
        this.burst = this.settings.createGroup("Burst");
        this.place = this.settings.createGroup("Place");
        this.breakGroup = this.settings.createGroup("Break");
        this.rotation = this.settings.createGroup("Rotation");
        this.pause = this.settings.createGroup("Pause");
        this.render = this.settings.createGroup("Render");
        this.targetRange = this.general.add((Setting)((DoubleSetting.Builder)new DoubleSetting.Builder().name("target-range")).defaultValue(10.0).min(1.0).sliderMax(16.0).build());
        this.maxTargets = this.general.add((Setting)((IntSetting.Builder)((IntSetting.Builder)new IntSetting.Builder().name("max-targets")).defaultValue((Object)1)).min(1).sliderMax(5).build());
        this.minDamage = this.general.add((Setting)((DoubleSetting.Builder)new DoubleSetting.Builder().name("min-damage")).defaultValue(4.0).min(0.0).sliderMax(36.0).build());
        this.facePlaceHealth = this.general.add((Setting)((DoubleSetting.Builder)new DoubleSetting.Builder().name("face-place-health")).defaultValue(9.0).min(0.0).sliderMax(36.0).build());
        this.maxSelfDamage = this.general.add((Setting)((DoubleSetting.Builder)new DoubleSetting.Builder().name("max-self-damage")).defaultValue(20.0).min(0.0).sliderMax(36.0).build());
        this.minAdvantage = this.general.add((Setting)((DoubleSetting.Builder)new DoubleSetting.Builder().name("min-advantage")).defaultValue(1.0).min(0.0).sliderMax(20.0).build());
        this.antiSuicide = this.general.add((Setting)((BoolSetting.Builder)((BoolSetting.Builder)new BoolSetting.Builder().name("anti-suicide")).defaultValue((Object)true)).build());
        this.sequential = this.general.add((Setting)((EnumSetting.Builder)((EnumSetting.Builder)new EnumSetting.Builder().name("sequential-mode")).defaultValue((Object)SequentialMode.STRONG)).build());
        this.predictMovement = this.general.add((Setting)((BoolSetting.Builder)((BoolSetting.Builder)new BoolSetting.Builder().name("predict-movement")).defaultValue((Object)true)).build());
        this.combatMode = this.general.add((Setting)((EnumSetting.Builder)((EnumSetting.Builder)new EnumSetting.Builder().name("combat-mode")).defaultValue((Object)CombatMode.SPEED)).build());
        this.timing = this.general.add((Setting)((EnumSetting.Builder)((EnumSetting.Builder)new EnumSetting.Builder().name("timing")).defaultValue((Object)TimingMode.SEQUENTIAL)).build());
        this.burstEnabled = this.burst.add((Setting)((BoolSetting.Builder)((BoolSetting.Builder)new BoolSetting.Builder().name("enabled")).defaultValue((Object)false)).build());
        this.burstDuration = this.burst.add((Setting)((IntSetting.Builder)((IntSetting.Builder)new IntSetting.Builder().name("duration-ms")).defaultValue((Object)1000)).min(100).sliderMax(5000).build());
        this.burstCooldown = this.burst.add((Setting)((IntSetting.Builder)((IntSetting.Builder)new IntSetting.Builder().name("cooldown-ms")).defaultValue((Object)3000)).min(0).sliderMax(10000).build());
        this.placeEnabled = this.place.add((Setting)((BoolSetting.Builder)((BoolSetting.Builder)new BoolSetting.Builder().name("place")).defaultValue((Object)true)).build());
        this.placeRange = this.place.add((Setting)((DoubleSetting.Builder)new DoubleSetting.Builder().name("place-range")).defaultValue(3.0).min(1.0).sliderMax(6.0).build());
        this.minPlaceDelay = this.place.add((Setting)((IntSetting.Builder)((IntSetting.Builder)new IntSetting.Builder().name("min-place-delay-ms")).defaultValue((Object)25)).min(0).sliderMax(500).build());
        this.maxPlaceDelay = this.place.add((Setting)((IntSetting.Builder)((IntSetting.Builder)new IntSetting.Builder().name("max-place-delay-ms")).defaultValue((Object)50)).min(0).sliderMax(1000).build());
        this.multiPointPlace = this.place.add((Setting)((BoolSetting.Builder)((BoolSetting.Builder)new BoolSetting.Builder().name("multi-point-place")).defaultValue((Object)false)).build());
        this.supportEnabled = this.place.add((Setting)((BoolSetting.Builder)((BoolSetting.Builder)((BoolSetting.Builder)new BoolSetting.Builder().name("support")).description("Dat Obsidian thong minh lam nen cho crystal.")).defaultValue((Object)true)).build());
        this.supportRange = this.place.add((Setting)((IntSetting.Builder)((IntSetting.Builder)new IntSetting.Builder().name("support-range")).defaultValue((Object)7)).min(1).sliderMax(8).build());
        this.silentPlace = this.place.add((Setting)((BoolSetting.Builder)((BoolSetting.Builder)new BoolSetting.Builder().name("silent-place")).defaultValue((Object)true)).build());
        this.breakEnabled = this.breakGroup.add((Setting)((BoolSetting.Builder)((BoolSetting.Builder)new BoolSetting.Builder().name("break")).defaultValue((Object)true)).build());
        this.ownCrystalsOnly = this.breakGroup.add((Setting)((BoolSetting.Builder)((BoolSetting.Builder)new BoolSetting.Builder().name("own-crystals-only")).defaultValue((Object)false)).build());
        this.breakRange = this.breakGroup.add((Setting)((DoubleSetting.Builder)new DoubleSetting.Builder().name("break-range")).defaultValue(3.0).min(1.0).sliderMax(8.0).build());
        this.minBreakDelay = this.breakGroup.add((Setting)((IntSetting.Builder)((IntSetting.Builder)new IntSetting.Builder().name("min-break-delay-ms")).defaultValue((Object)45)).min(0).sliderMax(500).build());
        this.maxBreakDelay = this.breakGroup.add((Setting)((IntSetting.Builder)((IntSetting.Builder)new IntSetting.Builder().name("max-break-delay-ms")).defaultValue((Object)55)).min(0).sliderMax(1000).build());
        this.retryDelay = this.breakGroup.add((Setting)((IntSetting.Builder)((IntSetting.Builder)new IntSetting.Builder().name("retry-delay")).defaultValue((Object)1)).min(0).sliderMax(20).build());
        this.maxAttempts = this.breakGroup.add((Setting)((IntSetting.Builder)((IntSetting.Builder)new IntSetting.Builder().name("max-attempts")).defaultValue((Object)3)).min(1).sliderMax(20).build());
        this.explosionInhibit = this.breakGroup.add((Setting)((BoolSetting.Builder)((BoolSetting.Builder)new BoolSetting.Builder().name("explosion-inhibit")).defaultValue((Object)true)).build());
        this.antiWeakness = this.breakGroup.add((Setting)((BoolSetting.Builder)((BoolSetting.Builder)new BoolSetting.Builder().name("anti-weakness")).defaultValue((Object)true)).build());
        this.soundConfirm = this.breakGroup.add((Setting)((BoolSetting.Builder)((BoolSetting.Builder)new BoolSetting.Builder().name("sound-confirm")).defaultValue((Object)false)).build());
        this.rotationHold = this.rotation.add((Setting)((BoolSetting.Builder)((BoolSetting.Builder)new BoolSetting.Builder().name("rotation-hold")).defaultValue((Object)false)).build());
        this.yawStep = this.rotation.add((Setting)((DoubleSetting.Builder)new DoubleSetting.Builder().name("yaw-step")).defaultValue(180.0).min(1.0).sliderMax(180.0).build());
        this.pitchStep = this.rotation.add((Setting)((DoubleSetting.Builder)new DoubleSetting.Builder().name("pitch-step")).defaultValue(90.0).min(1.0).sliderMax(90.0).build());
        this.pauseOnUse = this.pause.add((Setting)((BoolSetting.Builder)((BoolSetting.Builder)new BoolSetting.Builder().name("pause-on-use")).defaultValue((Object)true)).build());
        this.pauseOnMine = this.pause.add((Setting)((BoolSetting.Builder)((BoolSetting.Builder)new BoolSetting.Builder().name("pause-on-mine")).defaultValue((Object)true)).build());
        this.pauseHealth = this.pause.add((Setting)((DoubleSetting.Builder)new DoubleSetting.Builder().name("pause-health")).defaultValue(0.0).min(0.0).sliderMax(36.0).build());
        this.renderEnabled = this.render.add((Setting)((BoolSetting.Builder)((BoolSetting.Builder)new BoolSetting.Builder().name("render")).defaultValue((Object)true)).build());
        this.crystalChams = this.render.add((Setting)((BoolSetting.Builder)((BoolSetting.Builder)new BoolSetting.Builder().name("crystal-chams")).defaultValue((Object)true)).build());
        this.chamsRange = this.render.add((Setting)((DoubleSetting.Builder)new DoubleSetting.Builder().name("chams-range")).defaultValue(16.0).min(1.0).sliderMax(32.0).build());
        this.chamsScale = this.render.add((Setting)((DoubleSetting.Builder)new DoubleSetting.Builder().name("chams-scale")).defaultValue(1.0).min(0.1).sliderMax(3.0).build());
        this.chamsShape = this.render.add((Setting)((EnumSetting.Builder)((EnumSetting.Builder)new EnumSetting.Builder().name("chams-shape-mode")).defaultValue((Object)ShapeMode.BOTH)).build());
        this.renderPlace = this.render.add((Setting)((BoolSetting.Builder)((BoolSetting.Builder)new BoolSetting.Builder().name("render-place")).defaultValue((Object)true)).build());
        this.renderBreak = this.render.add((Setting)((BoolSetting.Builder)((BoolSetting.Builder)new BoolSetting.Builder().name("render-break")).defaultValue((Object)true)).build());
        this.inhibited = new HashSet<Integer>();
        this.ownBases = new HashSet<class_2338>();
        this.attempts = new HashMap<Integer, Integer>();
    }

    public void onActivate() {
        this.clearState();
    }

    public void onDeactivate() {
        this.clearState();
    }

    private void clearState() {
        this.placeTimer = 0;
        this.breakTimer = 0;
        this.tick = 0;
        this.burstStarted = 0L;
        this.burstEnded = 0L;
        this.target = null;
        this.lastPlace = null;
        this.lastSupportBase = null;
        this.inhibited.clear();
        this.ownBases.clear();
        this.attempts.clear();
    }

    @EventHandler
    private void onTick(TickEvent.Pre event) {
        Candidate supportCandidate;
        class_1511 crystal;
        if (this.mc.field_1724 == null || this.mc.field_1687 == null || this.mc.field_1761 == null) {
            return;
        }
        if (this.isPaused()) {
            return;
        }
        ++this.tick;
        if (this.placeTimer > 0) {
            --this.placeTimer;
        }
        if (this.breakTimer > 0) {
            --this.breakTimer;
        }
        this.target = this.findTarget();
        if (this.target == null) {
            return;
        }
        if (((Boolean)this.burstEnabled.get()).booleanValue() && !this.burstActive()) {
            return;
        }
        if (((Boolean)this.breakEnabled.get()).booleanValue() && this.breakTimer <= 0 && (crystal = this.findBestCrystal(this.target.player())) != null && this.attackCrystal(crystal)) {
            this.breakTimer = this.randomDelay((Integer)this.minBreakDelay.get(), (Integer)this.maxBreakDelay.get());
            if (this.sequential.get() == SequentialMode.STRONG) {
                return;
            }
        }
        if (!((Boolean)this.placeEnabled.get()).booleanValue() || this.placeTimer > 0) {
            return;
        }
        Candidate existing = this.findBestExisting(this.target.player());
        if (((Boolean)this.supportEnabled.get()).booleanValue() && this.shouldPlaceSupport(supportCandidate = this.findBestSupport(this.target.player()), existing)) {
            if (this.placeObsidian(supportCandidate)) {
                this.lastSupportBase = supportCandidate.base();
                this.placeTimer = this.supportCandidatePlaceDelay();
            }
            return;
        }
        if (existing == null) {
            return;
        }
        if (this.placeCrystal(existing)) {
            this.lastPlace = existing;
            this.placeTimer = this.randomDelay((Integer)this.minPlaceDelay.get(), (Integer)this.maxPlaceDelay.get());
        }
    }

    private boolean isPaused() {
        if (this.mc.field_1724 == null) {
            return true;
        }
        double health = this.mc.field_1724.method_6032() + this.mc.field_1724.method_6067();
        return (Double)this.pauseHealth.get() > 0.0 && health <= (Double)this.pauseHealth.get();
    }

    private boolean burstActive() {
        if (!((Boolean)this.burstEnabled.get()).booleanValue()) {
            return true;
        }
        long now = System.currentTimeMillis();
        if (this.burstStarted == 0L) {
            this.burstStarted = now;
            return true;
        }
        if (now - this.burstStarted <= (long)((Integer)this.burstDuration.get()).intValue()) {
            return true;
        }
        if (this.burstEnded == 0L) {
            this.burstEnded = now;
        }
        if (now - this.burstEnded < (long)((Integer)this.burstCooldown.get()).intValue()) {
            return false;
        }
        this.burstStarted = now;
        this.burstEnded = 0L;
        return true;
    }

    private TargetData findTarget() {
        TargetData best = null;
        double bestDistance = (Double)this.targetRange.get() * (Double)this.targetRange.get();
        for (class_1657 player : this.mc.field_1687.method_18456()) {
            double distance;
            if (player == null || player == this.mc.field_1724 || !player.method_5805() || player.method_31481() || player.method_29504() || Friends.get() != null && Friends.get().isFriend(player) || (distance = this.mc.field_1724.method_5707(player.method_73189())) > bestDistance) continue;
            best = new TargetData(player, player.method_6032() + player.method_6067(), distance);
            bestDistance = distance;
        }
        return best;
    }

    private class_1511 findBestCrystal(class_1657 targetPlayer) {
        class_1511 best = null;
        double bestScore = -1.7976931348623157E308;
        for (class_1297 entity : this.mc.field_1687.method_18112()) {
            double score;
            class_243 pos;
            double distance;
            class_1511 crystal;
            if (!(entity instanceof class_1511) || !(crystal = (class_1511)entity).method_5805()) continue;
            int id = crystal.method_5628();
            if (((Boolean)this.explosionInhibit.get()).booleanValue() && this.inhibited.contains(id) || ((Boolean)this.ownCrystalsOnly.get()).booleanValue() && !this.ownBases.contains(crystal.method_24515().method_10074()) || (distance = this.mc.field_1724.method_5707(pos = this.entityPosition((class_1297)crystal))) > (Double)this.breakRange.get() * (Double)this.breakRange.get()) continue;
            double targetDamage = this.damage(targetPlayer, pos);
            double selfDamage = this.damage((class_1657)this.mc.field_1724, pos);
            if (!this.safe(selfDamage) || targetDamage < (Double)this.minDamage.get() && !this.facePlace(targetPlayer, targetDamage) || !((score = targetDamage - selfDamage * 0.25 - distance * 0.01) > bestScore)) continue;
            bestScore = score;
            best = crystal;
        }
        return best;
    }

    private Candidate findBestExisting(class_1657 targetPlayer) {
        class_2338 origin = targetPlayer.method_24515();
        int radius = (int)Math.ceil((Double)this.placeRange.get());
        Candidate best = null;
        for (int x = -radius; x <= radius; ++x) {
            for (int y = -radius; y <= radius; ++y) {
                for (int z = -radius; z <= radius; ++z) {
                    Candidate candidate;
                    class_2338 base = origin.method_10069(x, y, z);
                    if (!this.isCrystalBase(base) || (candidate = this.evaluate(base, targetPlayer, false)) == null || best != null && !(candidate.damage().score() > best.damage().score())) continue;
                    best = candidate;
                }
            }
        }
        return best;
    }

    private Candidate findBestSupport(class_1657 targetPlayer) {
        class_2338 origin = targetPlayer.method_24515();
        int radius = (Integer)this.supportRange.get();
        Candidate best = null;
        for (int x = -radius; x <= radius; ++x) {
            for (int y = -radius; y <= radius; ++y) {
                for (int z = -radius; z <= radius; ++z) {
                    Candidate candidate;
                    class_2338 base = origin.method_10069(x, y, z);
                    if (!this.validSupportPosition(base) || (candidate = this.evaluate(base, targetPlayer, true)) == null || best != null && !(candidate.damage().score() > best.damage().score())) continue;
                    best = candidate;
                }
            }
        }
        return best;
    }

    private Candidate evaluate(class_2338 base, class_1657 targetPlayer, boolean supportCandidate) {
        class_3965 hit;
        boolean lethal;
        class_2338 crystalPos = base.method_10084();
        class_2338 crystalTop = crystalPos.method_10084();
        if (!this.isEmpty(crystalPos) || !this.isEmpty(crystalTop)) {
            return null;
        }
        if (this.blocked(crystalPos)) {
            return null;
        }
        if (supportCandidate && !this.validSupportPosition(base)) {
            return null;
        }
        class_243 explosion = new class_243((double)crystalPos.method_10263() + 0.5, (double)crystalPos.method_10264() + 1.0, (double)crystalPos.method_10260() + 0.5);
        double targetDamage = this.damage(targetPlayer, explosion);
        double selfDamage = this.damage((class_1657)this.mc.field_1724, explosion);
        if (!this.safe(selfDamage)) {
            return null;
        }
        boolean bl = lethal = targetDamage >= (double)(targetPlayer.method_6032() + targetPlayer.method_6067());
        if (targetDamage < (Double)this.minDamage.get() && !this.facePlace(targetPlayer, targetDamage)) {
            return null;
        }
        double score = targetDamage - selfDamage * 0.25;
        if (lethal) {
            score += 8.0;
        }
        if (supportCandidate) {
            score -= 0.25;
        }
        if ((hit = this.createHit(base, supportCandidate)) == null) {
            return null;
        }
        return new Candidate(base, hit, new Damage(targetDamage, selfDamage, score, lethal), supportCandidate);
    }

    private boolean shouldPlaceSupport(Candidate newCandidate, Candidate existingCandidate) {
        if (newCandidate == null) {
            return false;
        }
        Damage newDamage = newCandidate.damage();
        if (newDamage.targetDamage() < (Double)this.minDamage.get()) {
            return false;
        }
        if (!this.safe(newDamage.selfDamage())) {
            return false;
        }
        if (existingCandidate != null) {
            Damage oldDamage = existingCandidate.damage();
            if (newDamage.score() < oldDamage.score() + (Double)this.minAdvantage.get()) {
                return false;
            }
        }
        return this.lastSupportBase == null || this.tick >= 20 || !(this.distanceSquared(this.center(newCandidate.base()), this.center(this.lastSupportBase)) <= 9.0);
    }

    private boolean validSupportPosition(class_2338 base) {
        if (!this.isEmpty(base)) {
            return false;
        }
        if (this.blocked(base)) {
            return false;
        }
        class_2338 crystalPos = base.method_10084();
        class_2338 crystalTop = crystalPos.method_10084();
        if (!this.isEmpty(crystalPos) || !this.isEmpty(crystalTop)) {
            return false;
        }
        return this.supportSide(base) != null;
    }

    private class_2350 supportSide(class_2338 base) {
        for (class_2350 direction : class_2350.values()) {
            class_2338 neighbour = base.method_10093(direction);
            if (this.isEmpty(neighbour) || this.blocked(neighbour)) continue;
            return direction;
        }
        return null;
    }

    private class_3965 createHit(class_2338 base, boolean supportCandidate) {
        class_2338 block;
        class_2350 side;
        if (supportCandidate) {
            side = this.supportSide(base);
            if (side == null) {
                return null;
            }
            block = base.method_10093(side);
            side = side.method_10153();
        } else {
            block = base;
            side = class_2350.field_11036;
        }
        return new class_3965(class_243.method_24953((class_2382)block), side, block, false);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private boolean placeObsidian(Candidate candidate) {
        FindItemResult obsidian = InvUtils.findInHotbar((class_1792[])new class_1792[]{class_2246.field_10260.method_8389()});
        if (!obsidian.found()) {
            return false;
        }
        if (!this.validSupportPosition(candidate.base())) {
            return false;
        }
        int count = this.attempts.getOrDefault(candidate.base().hashCode(), 0);
        if (count >= 3) {
            return false;
        }
        this.attempts.put(candidate.base().hashCode(), count + 1);
        if (((Boolean)this.rotationHold.get()).booleanValue()) {
            this.rotateTo(candidate.hit());
        }
        if (((Boolean)this.silentPlace.get()).booleanValue()) {
            InvUtils.swap((int)obsidian.slot(), (boolean)false);
        }
        try {
            this.mc.field_1761.method_2896(this.mc.field_1724, class_1268.field_5808, candidate.hit());
            this.mc.field_1724.method_6104(class_1268.field_5808);
        }
        finally {
            if (((Boolean)this.silentPlace.get()).booleanValue()) {
                InvUtils.swapBack();
            }
        }
        this.ownBases.add(candidate.base());
        return true;
    }

    private boolean placeCrystal(Candidate candidate) {
        FindItemResult crystal = InvUtils.findInHotbar((class_1792[])new class_1792[]{class_1802.field_8301});
        if (!crystal.found()) {
            return false;
        }
        if (!this.isCrystalBase(candidate.base())) {
            return false;
        }
        if (((Boolean)this.rotationHold.get()).booleanValue()) {
            this.rotateTo(candidate.hit());
        }
        InvUtils.swap((int)crystal.slot(), (boolean)false);
        try {
            this.mc.field_1761.method_2896(this.mc.field_1724, class_1268.field_5808, candidate.hit());
            this.mc.field_1724.method_6104(class_1268.field_5808);
        }
        finally {
            InvUtils.swapBack();
        }
        return true;
    }

    private boolean attackCrystal(class_1511 crystal) {
        if (crystal == null || !crystal.method_5805()) {
            return false;
        }
        int id = crystal.method_5628();
        int tries = this.attempts.getOrDefault(id, 0);
        if (tries >= (Integer)this.maxAttempts.get()) {
            return false;
        }
        this.attempts.put(id, tries + 1);
        if (((Boolean)this.rotationHold.get()).booleanValue()) {
            this.rotateTo(this.entityPosition((class_1297)crystal));
        }
        this.mc.field_1761.method_2918((class_1657)this.mc.field_1724, (class_1297)crystal);
        if (((Boolean)this.explosionInhibit.get()).booleanValue()) {
            this.inhibited.add(id);
        }
        return true;
    }

    private void rotateTo(class_3965 hit) {
        Rotations.rotate((double)Rotations.getYaw((class_243)hit.method_17784()), (double)Rotations.getPitch((class_243)hit.method_17784()), (int)50);
    }

    private void rotateTo(class_243 pos) {
        Rotations.rotate((double)Rotations.getYaw((class_243)pos), (double)Rotations.getPitch((class_243)pos), (int)50);
    }

    private double damage(class_1657 player, class_243 position) {
        try {
            return DamageUtils.crystalDamage((class_1309)player, (class_243)position);
        }
        catch (Throwable ignored) {
            return 0.0;
        }
    }

    private boolean safe(double selfDamage) {
        if (selfDamage > (Double)this.maxSelfDamage.get()) {
            return false;
        }
        if (!((Boolean)this.antiSuicide.get()).booleanValue()) {
            return true;
        }
        double health = this.mc.field_1724.method_6032() + this.mc.field_1724.method_6067();
        return selfDamage + 0.5 < health;
    }

    private boolean facePlace(class_1657 player, double damage) {
        double health = player.method_6032() + player.method_6067();
        return health <= (Double)this.facePlaceHealth.get() || health - damage <= 0.0;
    }

    private boolean isCrystalBase(class_2338 pos) {
        class_2680 state = this.mc.field_1687.method_8320(pos);
        return state.method_27852(class_2246.field_10260) || state.method_27852(class_2246.field_9987);
    }

    private boolean isEmpty(class_2338 pos) {
        return this.mc.field_1687.method_8320(pos).method_26215();
    }

    private boolean blocked(class_2338 pos) {
        class_238 box = new class_238(pos);
        for (class_1297 entity : this.mc.field_1687.method_18112()) {
            if (entity == null || entity == this.mc.field_1724 || !entity.method_5829().method_994(box)) continue;
            return true;
        }
        return false;
    }

    private class_243 entityPosition(class_1297 entity) {
        return new class_243(entity.method_23317(), entity.method_23318(), entity.method_23321());
    }

    private class_243 center(class_2338 pos) {
        return new class_243((double)pos.method_10263() + 0.5, (double)pos.method_10264() + 0.5, (double)pos.method_10260() + 0.5);
    }

    private double distanceSquared(class_243 first, class_243 second) {
        double x = first.field_1352 - second.field_1352;
        double y = first.field_1351 - second.field_1351;
        double z = first.field_1350 - second.field_1350;
        return x * x + y * y + z * z;
    }

    private int randomDelay(int min, int max) {
        if (max <= min) {
            return min;
        }
        return min + (int)(Math.random() * (double)(max - min + 1));
    }

    private int supportCandidatePlaceDelay() {
        return 1;
    }

    private void cleanAttempts() {
        this.attempts.entrySet().removeIf(entry -> (Integer)entry.getValue() > (Integer)this.maxAttempts.get());
        this.ownBases.removeIf(pos -> !this.isCrystalBase((class_2338)pos));
    }

    public String getInfoString() {
        return (Boolean)this.supportEnabled.get() != false ? "Support" : "Crystal";
    }

    private static enum SequentialMode {
        OFF,
        STRICT,
        STRONG;

    }

    private static enum CombatMode {
        SPEED,
        DAMAGE,
        SAFE;

    }

    private static enum TimingMode {
        NORMAL,
        SEQUENTIAL;

    }

    private static enum ShapeMode {
        SIDES,
        LINES,
        BOTH;

    }

    private record TargetData(class_1657 player, double health, double distance) {
    }

    private record Candidate(class_2338 base, class_3965 hit, Damage damage, boolean support) {
    }

    private record Damage(double targetDamage, double selfDamage, double score, boolean lethal) {
    }
}


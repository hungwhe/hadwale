/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  meteordevelopment.meteorclient.events.game.GameJoinedEvent
 *  meteordevelopment.meteorclient.events.game.GameLeftEvent
 *  meteordevelopment.meteorclient.settings.BoolSetting$Builder
 *  meteordevelopment.meteorclient.settings.DoubleSetting$Builder
 *  meteordevelopment.meteorclient.settings.IntSetting$Builder
 *  meteordevelopment.meteorclient.settings.Setting
 *  meteordevelopment.meteorclient.settings.SettingGroup
 *  meteordevelopment.meteorclient.settings.StringSetting$Builder
 *  meteordevelopment.meteorclient.utils.entity.fakeplayer.FakePlayerEntity
 *  meteordevelopment.meteorclient.utils.entity.fakeplayer.FakePlayerManager
 *  net.minecraft.class_243
 */
package com.pptaddon.addon.modules;

import com.pptaddon.addon.PPTAddon;
import com.pptaddon.addon.modules.PPTHandler;
import com.pptaddon.addon.modules.PPTModule;
import meteordevelopment.meteorclient.events.game.GameJoinedEvent;
import meteordevelopment.meteorclient.events.game.GameLeftEvent;
import meteordevelopment.meteorclient.settings.BoolSetting;
import meteordevelopment.meteorclient.settings.DoubleSetting;
import meteordevelopment.meteorclient.settings.IntSetting;
import meteordevelopment.meteorclient.settings.Setting;
import meteordevelopment.meteorclient.settings.SettingGroup;
import meteordevelopment.meteorclient.settings.StringSetting;
import meteordevelopment.meteorclient.utils.entity.fakeplayer.FakePlayerEntity;
import meteordevelopment.meteorclient.utils.entity.fakeplayer.FakePlayerManager;
import net.minecraft.class_243;

public final class PPTFakePlayerPlusPlus
extends PPTModule {
    private static final String DEFAULT_NAME = "PPT_Test";
    private final SettingGroup sgGeneral;
    private final Setting<String> playerName;
    private final Setting<Integer> health;
    private final Setting<Boolean> copyInventory;
    private final Setting<Double> spawnDistance;
    private FakePlayerEntity fakePlayer;
    private String spawnedName;

    public PPTFakePlayerPlusPlus() {
        super(PPTAddon.PPT_COMBAT, "fake-player++", "Spawns a client-side player which every player-targeting aura can use for testing.");
        this.sgGeneral = this.settings.getDefaultGroup();
        this.playerName = this.sgGeneral.add((Setting)((StringSetting.Builder)((StringSetting.Builder)((StringSetting.Builder)new StringSetting.Builder().name("name")).description("ten cua fake player")).defaultValue((Object)DEFAULT_NAME)).build());
        this.health = this.sgGeneral.add((Setting)((IntSetting.Builder)((IntSetting.Builder)((IntSetting.Builder)new IntSetting.Builder().name("health")).description("mau cua fake player")).defaultValue((Object)20)).range(1, 100).sliderRange(1, 100).build());
        this.copyInventory = this.sgGeneral.add((Setting)((BoolSetting.Builder)((BoolSetting.Builder)((BoolSetting.Builder)new BoolSetting.Builder().name("copy-inventory")).description("copy armor va inventory hien tai sang fake player")).defaultValue((Object)true)).build());
        this.spawnDistance = this.sgGeneral.add((Setting)((DoubleSetting.Builder)((DoubleSetting.Builder)new DoubleSetting.Builder().name("spawn-distance")).description("khoang cach spawn phia truoc; 0 la dung tai vi tri hien tai")).defaultValue(0.0).range(0.0, 8.0).sliderRange(0.0, 8.0).build());
    }

    @Override
    public void onActivate() {
        super.onActivate();
        this.spawnOwnedPlayer();
    }

    @Override
    public void onDeactivate() {
        this.removeOwnedPlayer();
        super.onDeactivate();
    }

    @PPTHandler
    private void onGameLeft(GameLeftEvent event) {
        this.removeOwnedPlayer();
    }

    @PPTHandler
    private void onGameJoined(GameJoinedEvent event) {
        this.spawnOwnedPlayer();
    }

    public String getInfoString() {
        return this.fakePlayer == null ? null : this.spawnedName;
    }

    private void spawnOwnedPlayer() {
        this.removeOwnedPlayer();
        if (this.mc.field_1724 == null || this.mc.field_1687 == null) {
            return;
        }
        String availableName = PPTFakePlayerPlusPlus.availableName(PPTFakePlayerPlusPlus.normalizeName((String)this.playerName.get()));
        FakePlayerManager.add((String)availableName, (float)((Integer)this.health.get()).intValue(), (boolean)((Boolean)this.copyInventory.get()));
        FakePlayerEntity spawned = FakePlayerManager.get((String)availableName);
        if (spawned == null) {
            return;
        }
        class_243 position = PPTFakePlayerPlusPlus.spawnPosition(this.mc.field_1724.method_73189(), this.mc.field_1724.method_36454(), (Double)this.spawnDistance.get());
        spawned.method_5814(position.field_1352, position.field_1351, position.field_1350);
        spawned.noHit = false;
        spawned.doNotPush = true;
        spawned.hideWhenInsideCamera = true;
        this.fakePlayer = spawned;
        this.spawnedName = availableName;
    }

    private void removeOwnedPlayer() {
        FakePlayerEntity owned = this.fakePlayer;
        this.fakePlayer = null;
        this.spawnedName = null;
        if (owned == null) {
            return;
        }
        FakePlayerManager.getFakePlayers().removeIf(candidate -> candidate == owned);
        if (this.mc.field_1687 != null && !owned.method_31481()) {
            owned.despawn();
        }
    }

    private static String availableName(String base) {
        if (FakePlayerManager.get((String)base) == null) {
            return base;
        }
        for (int index = 2; index <= 99; ++index) {
            String suffix = "_" + index;
            int prefixLength = Math.min(base.length(), 16 - suffix.length());
            String candidate = base.substring(0, prefixLength) + suffix;
            if (FakePlayerManager.get((String)candidate) != null) continue;
            return candidate;
        }
        return PPTFakePlayerPlusPlus.normalizeName("PPT_" + Long.toUnsignedString(System.nanoTime(), 36));
    }

    static String normalizeName(String configured) {
        if (configured == null || configured.isBlank()) {
            return DEFAULT_NAME;
        }
        StringBuilder normalized = new StringBuilder(16);
        for (int index = 0; index < configured.length() && normalized.length() < 16; ++index) {
            int character = configured.charAt(index);
            normalized.append((char)(character >= 97 && character <= 122 || character >= 65 && character <= 90 || character >= 48 && character <= 57 || character == 95 ? character : 95));
        }
        return normalized.isEmpty() ? DEFAULT_NAME : normalized.toString();
    }

    static class_243 spawnPosition(class_243 origin, float yaw, double distance) {
        double boundedDistance = Math.max(0.0, distance);
        double radians = Math.toRadians(yaw);
        return origin.method_1031(-Math.sin(radians) * boundedDistance, 0.0, Math.cos(radians) * boundedDistance);
    }
}


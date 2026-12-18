/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  meteordevelopment.meteorclient.events.world.TickEvent$Post
 *  meteordevelopment.meteorclient.settings.BoolSetting$Builder
 *  meteordevelopment.meteorclient.settings.Setting
 *  meteordevelopment.meteorclient.settings.SettingGroup
 *  meteordevelopment.meteorclient.settings.StringSetting$Builder
 *  net.minecraft.class_640
 */
package com.pptaddon.addon.modules;

import com.pptaddon.addon.PPTAddon;
import com.pptaddon.addon.bridge.NameProtectionBridge;
import com.pptaddon.addon.modules.NameProtectLogic;
import com.pptaddon.addon.modules.PPTHandler;
import com.pptaddon.addon.modules.PPTModule;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import meteordevelopment.meteorclient.events.world.TickEvent;
import meteordevelopment.meteorclient.settings.BoolSetting;
import meteordevelopment.meteorclient.settings.Setting;
import meteordevelopment.meteorclient.settings.SettingGroup;
import meteordevelopment.meteorclient.settings.StringSetting;
import net.minecraft.class_640;

public class PPTNameProtectV2
extends PPTModule {
    private final SettingGroup sgGeneral;
    private final Setting<Boolean> hideOwnName;
    private final Setting<String> ownAlias;
    private final Setting<Boolean> hideAllNames;
    private final Setting<String> otherAlias;
    private volatile List<Map.Entry<String, String>> replacements;
    private NameSources lastSources;

    public PPTNameProtectV2() {
        super(PPTAddon.PPT_SPAWNER, "nameprotectv2", "an ten nguoi choi trong text cua game va meteor");
        this.sgGeneral = this.settings.getDefaultGroup();
        this.hideOwnName = this.sgGeneral.add((Setting)((BoolSetting.Builder)((BoolSetting.Builder)((BoolSetting.Builder)((BoolSetting.Builder)new BoolSetting.Builder().name("hide-own-name")).description("thay the ten cua ban o moi noi tren man hinh")).defaultValue((Object)true)).onChanged(ignored -> this.rebuildReplacements())).build());
        this.ownAlias = this.sgGeneral.add((Setting)((StringSetting.Builder)((StringSetting.Builder)((StringSetting.Builder)((StringSetting.Builder)((StringSetting.Builder)new StringSetting.Builder().name("own-alias")).description("ten hien thi thay the cho ten cua ban")).defaultValue((Object)"Protected")).visible(() -> this.hideOwnName.get())).onChanged(ignored -> this.rebuildReplacements())).build());
        this.hideAllNames = this.sgGeneral.add((Setting)((BoolSetting.Builder)((BoolSetting.Builder)((BoolSetting.Builder)((BoolSetting.Builder)new BoolSetting.Builder().name("hide-all-names")).description("an ten cua tat ca nguoi choi khac tren HUD, chat, tab, scoreboard, ESP va Nametags")).defaultValue((Object)false)).onChanged(ignored -> this.rebuildReplacements())).build());
        this.otherAlias = this.sgGeneral.add((Setting)((StringSetting.Builder)((StringSetting.Builder)((StringSetting.Builder)((StringSetting.Builder)((StringSetting.Builder)new StringSetting.Builder().name("other-alias")).description("tien to dung cho ten nguoi choi khac da bi an")).defaultValue((Object)"Player")).visible(() -> this.hideAllNames.get())).onChanged(ignored -> this.rebuildReplacements())).build());
        this.replacements = List.of();
    }

    @Override
    public void onActivate() {
        super.onActivate();
        this.rebuildReplacements();
        NameProtectionBridge.install((Object)this, this::protect);
    }

    @Override
    public void onDeactivate() {
        NameProtectionBridge.uninstall((Object)this);
        this.replacements = List.of();
        this.lastSources = null;
        super.onDeactivate();
    }

    @PPTHandler
    private void onTick(TickEvent.Post event) {
        this.rebuildReplacements();
    }

    private void rebuildReplacements() {
        if (!this.isActive()) {
            return;
        }
        NameSources sources = this.currentSources();
        if (sources.equals(this.lastSources)) {
            return;
        }
        LinkedHashMap<String, Object> next = new LinkedHashMap<String, Object>();
        if (sources.hideOwnName() && sources.ownName() != null && !sources.ownName().isBlank()) {
            next.put(sources.ownName(), sources.ownAlias());
        }
        if (sources.hideAllNames()) {
            for (int i = 0; i < sources.otherNames().size(); ++i) {
                next.put(sources.otherNames().get(i), sources.otherAlias() + (i + 1));
            }
        }
        ArrayList snapshot = new ArrayList(next.entrySet());
        snapshot.sort(Comparator.comparingInt(entry -> ((String)entry.getKey()).length()).reversed());
        this.replacements = List.copyOf(snapshot);
        this.lastSources = sources;
    }

    private NameSources currentSources() {
        String ownName = this.mc.method_1548().method_1676();
        List<String> otherNames = List.of();
        if (((Boolean)this.hideAllNames.get()).booleanValue() && this.mc.method_1562() != null) {
            otherNames = this.mc.method_1562().method_2880().stream().map(class_640::method_2966).map(profile -> profile.name()).filter(name -> name != null && !name.isBlank()).filter(name -> !name.equalsIgnoreCase(ownName)).distinct().sorted(String.CASE_INSENSITIVE_ORDER).toList();
        }
        return new NameSources((Boolean)this.hideOwnName.get(), ownName, PPTNameProtectV2.safeAlias((String)this.ownAlias.get(), "Protected"), (Boolean)this.hideAllNames.get(), otherNames, PPTNameProtectV2.safeAlias((String)this.otherAlias.get(), "Player"));
    }

    private String protect(String text) {
        return NameProtectLogic.protect(text, this.replacements);
    }

    private static String safeAlias(String alias, String fallback) {
        return alias == null || alias.isBlank() ? fallback : alias;
    }

    private record NameSources(boolean hideOwnName, String ownName, String ownAlias, boolean hideAllNames, List<String> otherNames, String otherAlias) {
    }
}


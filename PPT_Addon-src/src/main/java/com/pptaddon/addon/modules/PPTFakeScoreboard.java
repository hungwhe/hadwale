/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  meteordevelopment.meteorclient.events.world.TickEvent$Post
 *  meteordevelopment.meteorclient.settings.BoolSetting$Builder
 *  meteordevelopment.meteorclient.settings.Setting
 *  meteordevelopment.meteorclient.settings.SettingGroup
 *  meteordevelopment.meteorclient.settings.StringSetting$Builder
 *  net.minecraft.class_2561
 *  net.minecraft.class_2583
 *  net.minecraft.class_266
 *  net.minecraft.class_268
 *  net.minecraft.class_269
 *  net.minecraft.class_274
 *  net.minecraft.class_274$class_275
 *  net.minecraft.class_5250
 *  net.minecraft.class_5251
 *  net.minecraft.class_8646
 *  net.minecraft.class_9014
 *  net.minecraft.class_9015
 *  net.minecraft.class_9020
 *  net.minecraft.class_9022
 */
package com.pptaddon.addon.modules;

import com.pptaddon.addon.PPTAddon;
import com.pptaddon.addon.modules.PPTHandler;
import com.pptaddon.addon.modules.PPTModule;
import java.util.ArrayList;
import java.util.List;
import meteordevelopment.meteorclient.events.world.TickEvent;
import meteordevelopment.meteorclient.settings.BoolSetting;
import meteordevelopment.meteorclient.settings.Setting;
import meteordevelopment.meteorclient.settings.SettingGroup;
import meteordevelopment.meteorclient.settings.StringSetting;
import net.minecraft.class_2561;
import net.minecraft.class_2583;
import net.minecraft.class_266;
import net.minecraft.class_268;
import net.minecraft.class_269;
import net.minecraft.class_274;
import net.minecraft.class_5250;
import net.minecraft.class_5251;
import net.minecraft.class_8646;
import net.minecraft.class_9014;
import net.minecraft.class_9015;
import net.minecraft.class_9020;
import net.minecraft.class_9022;

public class PPTFakeScoreboard
extends PPTModule {
    private static final String SCOREBOARD_NAME = "ppt_custom";
    private final SettingGroup sgGeneral;
    private final Setting<Boolean> hideScoreboard;
    private final Setting<String> title;
    private final Setting<String> money;
    private final Setting<String> shards;
    private final Setting<String> kills;
    private final Setting<String> deaths;
    private final Setting<String> playtime;
    private final Setting<String> team;
    private final List<String> teamNames;
    private class_266 customObjective;
    private class_266 originalObjective;
    private long keyStartTime;
    private long lastScoreboardUpdate;

    public PPTFakeScoreboard() {
        super(PPTAddon.PPT_ESP, "fake-scoreboard", "hien thi mot sidebar gia hoac an hoan toan");
        this.sgGeneral = this.settings.getDefaultGroup();
        this.hideScoreboard = this.sgGeneral.add((Setting)((BoolSetting.Builder)((BoolSetting.Builder)((BoolSetting.Builder)((BoolSetting.Builder)new BoolSetting.Builder().name("hide-scoreboard")).description("an sidebar thay vi hien thi scoreboard gia")).defaultValue((Object)false)).onChanged(ignored -> this.safeUpdate())).build());
        this.title = this.textSetting("title", "KingSMP");
        this.money = this.textSetting("money", "36");
        this.shards = this.textSetting("shards", "36");
        this.kills = this.textSetting("kills", "36");
        this.deaths = this.textSetting("deaths", "36");
        this.playtime = this.textSetting("playtime", "3d 6h");
        this.team = this.textSetting("team", "PPT");
        this.teamNames = new ArrayList<String>();
    }

    @Override
    public void onActivate() {
        super.onActivate();
        if (this.mc.field_1687 == null || this.mc.field_1724 == null) {
            return;
        }
        this.originalObjective = this.mc.field_1687.method_8428().method_1189(class_8646.field_45157);
        this.keyStartTime = System.currentTimeMillis();
        this.applyMode();
    }

    @Override
    public void onDeactivate() {
        if (this.mc.field_1687 != null) {
            this.restoreOriginal(this.mc.field_1687.method_8428());
        }
        super.onDeactivate();
    }

    @PPTHandler
    private void onTick(TickEvent.Post event) {
        if (this.mc.field_1687 == null || this.mc.field_1724 == null) {
            return;
        }
        long now = System.currentTimeMillis();
        if (now - this.lastScoreboardUpdate >= 1000L) {
            this.applyMode();
            this.lastScoreboardUpdate = now;
        }
    }

    private Setting<String> textSetting(String name, String defaultValue) {
        return this.sgGeneral.add((Setting)((StringSetting.Builder)((StringSetting.Builder)((StringSetting.Builder)new StringSetting.Builder().name(name)).defaultValue((Object)defaultValue)).onChanged(ignored -> this.safeUpdate())).build());
    }

    private void safeUpdate() {
        if (this.isActive() && this.mc.field_1687 != null && this.mc.field_1724 != null) {
            this.applyMode();
        }
    }

    private void applyMode() {
        if (this.mc.field_1687 == null) {
            return;
        }
        class_269 scoreboard = this.mc.field_1687.method_8428();
        if (((Boolean)this.hideScoreboard.get()).booleanValue()) {
            this.removeCustom(scoreboard);
            scoreboard.method_1158(class_8646.field_45157, null);
        } else {
            this.updateScoreboard(scoreboard);
        }
    }

    private void updateScoreboard(class_269 scoreboard) {
        this.removeCustom(scoreboard);
        this.customObjective = scoreboard.method_1168(SCOREBOARD_NAME, class_274.field_1468, (class_2561)this.gradientTitle((String)this.title.get()), class_274.class_275.field_1472, false, (class_9022)class_9020.field_47557);
        scoreboard.method_1158(class_8646.field_45157, this.customObjective);
        List<class_5250> entries = this.generateEntries();
        for (int i = 0; i < entries.size(); ++i) {
            String teamName = "ppt_fake_" + i;
            this.teamNames.add(teamName);
            class_268 existing = scoreboard.method_1153(teamName);
            if (existing != null) {
                scoreboard.method_1191(existing);
            }
            class_268 scoreboardTeam = scoreboard.method_1171(teamName);
            scoreboardTeam.method_1138((class_2561)entries.get(i));
            String holderName = "\u00a7" + Integer.toHexString(i);
            class_9015 holder = class_9015.method_55422((String)holderName);
            scoreboard.method_1155(holder, this.customObjective);
            class_9014 score = scoreboard.method_1180(holder, this.customObjective);
            score.method_55410(entries.size() - i);
            scoreboard.method_1172(holderName, scoreboardTeam);
        }
    }

    private void restoreOriginal(class_269 scoreboard) {
        this.removeCustom(scoreboard);
        try {
            scoreboard.method_1158(class_8646.field_45157, this.originalObjective);
        }
        catch (RuntimeException ignored) {
            scoreboard.method_1158(class_8646.field_45157, null);
        }
        this.originalObjective = null;
    }

    private void removeCustom(class_269 scoreboard) {
        for (String teamName : this.teamNames) {
            class_268 scoreboardTeam = scoreboard.method_1153(teamName);
            if (scoreboardTeam == null) continue;
            scoreboard.method_1191(scoreboardTeam);
        }
        this.teamNames.clear();
        if (this.customObjective != null) {
            try {
                scoreboard.method_1194(this.customObjective);
            }
            catch (RuntimeException runtimeException) {
                // empty catch block
            }
            this.customObjective = null;
        }
    }

    private List<class_5250> generateEntries() {
        return List.of(class_2561.method_43470((String)" "), PPTFakeScoreboard.colored("$ ", 64512).method_10852((class_2561)PPTFakeScoreboard.colored("Money ", 0xFFFFFF)).method_10852((class_2561)PPTFakeScoreboard.colored((String)this.money.get(), 64512)), PPTFakeScoreboard.colored("\u2605 ", 10683385).method_10852((class_2561)PPTFakeScoreboard.colored("Shards ", 0xFFFFFF)).method_10852((class_2561)PPTFakeScoreboard.colored((String)this.shards.get(), 10683385)), PPTFakeScoreboard.colored("\u2694 ", 0xFC0000).method_10852((class_2561)PPTFakeScoreboard.colored("Kills ", 0xFFFFFF)).method_10852((class_2561)PPTFakeScoreboard.colored((String)this.kills.get(), 0xFC0000)), PPTFakeScoreboard.colored("\u2620 ", 16348675).method_10852((class_2561)PPTFakeScoreboard.colored("Deaths ", 0xFFFFFF)).method_10852((class_2561)PPTFakeScoreboard.colored((String)this.deaths.get(), 16348675)), PPTFakeScoreboard.colored("\u231b ", 0xFFCC00).method_10852((class_2561)PPTFakeScoreboard.colored("Key ", 0xFFFFFF)).method_10852((class_2561)PPTFakeScoreboard.colored(this.getKeyTimer(), 0xFFCC00)), PPTFakeScoreboard.colored("\u231a ", 16573184).method_10852((class_2561)PPTFakeScoreboard.colored("Played ", 0xFFFFFF)).method_10852((class_2561)PPTFakeScoreboard.colored((String)this.playtime.get(), 16573184)), PPTFakeScoreboard.colored("\u2691 ", 0xFFFF00).method_10852((class_2561)PPTFakeScoreboard.colored("Team ", 0xFFFFFF)).method_10852((class_2561)PPTFakeScoreboard.colored((String)this.team.get(), 0xFFFF00)), class_2561.method_43470((String)" "), PPTFakeScoreboard.bold("KINGMC.VN", 0xFFFF00));
    }

    private String getKeyTimer() {
        long remaining = Math.max(0L, 3599L - (System.currentTimeMillis() - this.keyStartTime) / 1000L);
        return String.format("%dm %ds", remaining / 60L, remaining % 60L);
    }

    private class_5250 gradientTitle(String value) {
        int[] colors = new int[]{0xFFEE00, 16770816, 0xFFDF00, 16766976, 16763136, 16761088, 16759296};
        class_5250 result = class_2561.method_43473();
        for (int i = 0; i < value.length(); ++i) {
            int color = colors[Math.min(i, colors.length - 1)];
            result.method_10852((class_2561)class_2561.method_43470((String)String.valueOf(value.charAt(i))).method_10862(class_2583.field_24360.method_27703(class_5251.method_27717((int)color)).method_10982(Boolean.valueOf(true))));
        }
        return result;
    }

    private static class_5250 colored(String value, int rgb) {
        return class_2561.method_43470((String)value).method_10862(class_2583.field_24360.method_27703(class_5251.method_27717((int)rgb)));
    }

    private static class_5250 bold(String value, int rgb) {
        return class_2561.method_43470((String)value).method_10862(class_2583.field_24360.method_27703(class_5251.method_27717((int)rgb)).method_10982(Boolean.valueOf(true)));
    }
}


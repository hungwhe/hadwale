/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  meteordevelopment.meteorclient.events.meteor.KeyEvent
 *  meteordevelopment.meteorclient.events.world.TickEvent$Pre
 *  meteordevelopment.meteorclient.settings.BoolSetting$Builder
 *  meteordevelopment.meteorclient.settings.DoubleSetting$Builder
 *  meteordevelopment.meteorclient.settings.EnumSetting$Builder
 *  meteordevelopment.meteorclient.settings.IntSetting$Builder
 *  meteordevelopment.meteorclient.settings.ItemListSetting$Builder
 *  meteordevelopment.meteorclient.settings.Setting
 *  meteordevelopment.meteorclient.settings.SettingGroup
 *  meteordevelopment.meteorclient.settings.StringListSetting$Builder
 *  meteordevelopment.meteorclient.settings.StringSetting$Builder
 *  meteordevelopment.meteorclient.systems.modules.Module
 *  meteordevelopment.meteorclient.systems.modules.Modules
 *  meteordevelopment.meteorclient.utils.misc.input.KeyAction
 *  meteordevelopment.orbit.EventHandler
 *  net.fabricmc.loader.api.FabricLoader
 *  net.minecraft.class_1657
 *  net.minecraft.class_1703
 *  net.minecraft.class_1713
 *  net.minecraft.class_1735
 *  net.minecraft.class_1792
 *  net.minecraft.class_1792$class_9635
 *  net.minecraft.class_1799
 *  net.minecraft.class_1802
 *  net.minecraft.class_1836
 *  net.minecraft.class_1937
 *  net.minecraft.class_2561
 *  net.minecraft.class_2960
 *  net.minecraft.class_465
 *  net.minecraft.class_7923
 *  net.minecraft.class_9290
 *  net.minecraft.class_9334
 */
package com.pptaddon.addon.modules;

import com.pptaddon.addon.PPTAddon;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.attribute.FileAttribute;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.concurrent.ThreadLocalRandom;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import meteordevelopment.meteorclient.events.meteor.KeyEvent;
import meteordevelopment.meteorclient.events.world.TickEvent;
import meteordevelopment.meteorclient.settings.BoolSetting;
import meteordevelopment.meteorclient.settings.DoubleSetting;
import meteordevelopment.meteorclient.settings.EnumSetting;
import meteordevelopment.meteorclient.settings.IntSetting;
import meteordevelopment.meteorclient.settings.ItemListSetting;
import meteordevelopment.meteorclient.settings.Setting;
import meteordevelopment.meteorclient.settings.SettingGroup;
import meteordevelopment.meteorclient.settings.StringListSetting;
import meteordevelopment.meteorclient.settings.StringSetting;
import meteordevelopment.meteorclient.systems.modules.Module;
import meteordevelopment.meteorclient.systems.modules.Modules;
import meteordevelopment.meteorclient.utils.misc.input.KeyAction;
import meteordevelopment.orbit.EventHandler;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.class_1657;
import net.minecraft.class_1703;
import net.minecraft.class_1713;
import net.minecraft.class_1735;
import net.minecraft.class_1792;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_1836;
import net.minecraft.class_1937;
import net.minecraft.class_2561;
import net.minecraft.class_2960;
import net.minecraft.class_465;
import net.minecraft.class_7923;
import net.minecraft.class_9290;
import net.minecraft.class_9334;

public class PPTSpawnerOrderSport
extends Module {
    public static final String GUI_OWNER_NONE = "NONE";
    public static final String GUI_OWNER_ORDER = "ORDER_BOT";
    public static final String GUI_OWNER_SPAWNER = "SPAWNER_DROP";
    private static String z = "NONE";
    private static volatile boolean w = false;
    private final SettingGroup j = this.settings.getDefaultGroup();
    private final SettingGroup ac;
    private final SettingGroup pc;
    private final SettingGroup ic;
    private final Setting<TargetMode> r;
    private final Setting<OrderTargetMode> db;
    private final Setting<String> vb;
    private final Setting<PlayerListSource> sc;
    private final Setting<List<String>> s;
    private final Setting<String> zc;
    private final Setting<Integer> d;
    private final Setting<List<class_1792>> hb;
    private final Setting<String> hc;
    private final Setting<Integer> e;
    private final Setting<Boolean> rb;
    private final Setting<Integer> m;
    private final Setting<String> ec;
    private final Setting<Integer> x;
    public static volatile boolean resumeOrderAfterDrop = false;
    public static volatile boolean nextActivateIsResume = false;
    public static volatile boolean finalOrderBeforeRespawnRequested = false;
    public static volatile boolean finalOrderBeforeRespawnComplete = false;
    private static int nb = 0;
    private final Setting<Double> q;
    private final Setting<Double> lb;
    private final Setting<PriceSelectMode> uc;
    private final Setting<Integer> fb;
    private final Setting<Integer> yb;
    private final Setting<Integer> gc;
    private final Setting<Boolean> y;
    private final Setting<Integer> pb;
    private final Setting<Integer> t;
    private final Setting<Integer> lc;
    private final Setting<Integer> wb;
    private final Setting<Integer> o;
    private final Setting<Integer> qb;
    private final Setting<Boolean> sb;
    private final Setting<Integer> bc;
    private final Setting<Boolean> ob;
    private final Setting<Boolean> v;
    private final Setting<Integer> cc;
    private final Setting<Integer> nc;
    private final Setting<Boolean> oc;
    private State yc;
    private int vc;
    private int n;
    private int cb;
    private int xc;
    private boolean k;
    private int bb;
    private boolean zb;
    private int h;
    private boolean i;
    private int eb;
    private int u;
    private boolean rc;
    private int xb;
    private int l;
    private boolean fc;
    private int kc;
    private int kb;
    private List<String> mb;
    private int dc;
    private int c;
    private boolean tb;
    private String gb;
    private String p;
    private String g;
    private String b;
    private String tc;
    private static final int jc = 1728;
    private static final Pattern f = Pattern.compile("(?i)(?:gi[a\u00e1\u00e0\u1ea3\u00e3\u1ea1]|price|cost|\\$/?(?:item|c\u00e1i|cai)?)\\s*[:\uff1a]?\\s*([\\d.,]+)\\s*\\$?|([\\d.,]+)\\s*\\$");
    private static final Pattern jb = Pattern.compile("(?i)(?:c[o\u00f2\u00f3\u1ecf\u00f5\u1ecd]n\\s*(?:l[a\u1ea1]i|thi[e\u1ebf]u)|remaining|left|need(?:ed)?)\\s*[:\uff1a]?\\s*([\\d.,]+)");
    private static final Pattern ab = Pattern.compile("(?i)(?:[d\u0111][a\u00e3]\\s*giao|[d\u0111][a\u00e3]\\s*fill|delivered|filled|progress)\\s*[:\uff1a]?\\s*([\\d.,]+)");
    private static final Pattern ib = Pattern.compile("(?i)(?:t[o\u1ed5]ng|total|amount|quantity|s[o\u1ed1]\\s*l[u\u01b0\u1ee3]ng)\\s*[:\uff1a]?\\s*([\\d.,]+)");
    private static final Pattern ub = Pattern.compile("([\\d.,]+)\\s*/\\s*([\\d.,]+)");
    private static final Pattern wc = Pattern.compile("(?i)(?:ng\u01b0\u1eddi\\s*order|nguoi\\s*order|order\\s*by|ordered\\s*by|buyer|seller|ch\u1ee7\\s*order|chu\\s*order|ch\u1ee7|player|owner|ng\u01b0\u1eddi\\s*mua|nguoi\\s*mua|ng\u01b0\u1eddi\\s*b\u00e1n|nguoi\\s*ban|t\u1eeb|tu|c\u1ee7a|cua|by)\\s*[:\uff1a]\\s*(.+)");
    private static final Pattern qc = Pattern.compile("^[A-Za-z0-9_]{3,16}$");
    private final Setting<Integer> respawnWaitMinutes = this.j.add((Setting)((IntSetting.Builder)((IntSetting.Builder)((IntSetting.Builder)new IntSetting.Builder().name("respawn-wait-minutes")).description("S\u1ed1 ph\u00fat \u0111\u1ebfm respawn tr\u01b0\u1edbc khi g\u1ecdi l\u1ea1i ppt-cover-drop. M\u1eb7c \u0111\u1ecbnh 3, max 600.")).defaultValue((Object)3)).range(1, 600).sliderRange(1, 60).build());
    private int respawnTicksLeft = 0;
    private boolean respawnCounting = false;

    public static synchronized boolean tryAcquireGuiOwner(String owner) {
        if (owner != null && !owner.isBlank()) {
            if (!GUI_OWNER_NONE.equals(z) && !z.equals(owner)) {
                return false;
            }
            z = owner;
            return true;
        }
        return false;
    }

    public static synchronized boolean isGuiOwner(String owner) {
        return owner != null && z.equals(owner);
    }

    public static synchronized void releaseGuiOwner(String owner) {
        if (owner != null && z.equals(owner)) {
            z = GUI_OWNER_NONE;
        }
    }

    public static synchronized String currentGuiOwner() {
        return z;
    }

    public static boolean shouldPreventMouseLock() {
        if (w) {
            return true;
        }
        try {
            Boolean b;
            Class<?> cl = Class.forName("com.pptaddon.addon.modules.PPTCoverDrop");
            Object value = cl.getMethod("shouldPreventMouseLock", new Class[0]).invoke(null, new Object[0]);
            if (value instanceof Boolean && (b = (Boolean)value).booleanValue()) {
                boolean var10000 = true;
                return var10000;
            }
            boolean var10000 = false;
            return var10000;
        }
        catch (Throwable var3) {
            return false;
        }
    }

    public PPTSpawnerOrderSport() {
        super(PPTAddon.PPT_SPAWNER, "ppt-spawner-order-sport", "EZZZ");
        this.ac = this.settings.createGroup("Order Filter");
        this.pc = this.settings.createGroup("Confirm Slot");
        this.ic = this.settings.createGroup("Debug");
        this.r = this.j.add((Setting)((EnumSetting.Builder)((EnumSetting.Builder)((EnumSetting.Builder)new EnumSetting.Builder().name("target-mode")).description("Item List (chon trong bang) hoac Manual String (go tay).")).defaultValue((Object)TargetMode.Item_List)).build());
        this.db = this.j.add((Setting)((EnumSetting.Builder)((EnumSetting.Builder)((EnumSetting.Builder)new EnumSetting.Builder().name("order-target-mode")).description("Single_Player dung order-player-name. Player_List order tung name trong danh sach.")).defaultValue((Object)OrderTargetMode.Single_Player)).build());
        this.vb = this.j.add((Setting)((StringSetting.Builder)((StringSetting.Builder)((StringSetting.Builder)((StringSetting.Builder)new StringSetting.Builder().name("order-player-name")).description("Ten nguoi choi: /order <ten>. De trong thi /order theo ten item.")).defaultValue((Object)"")).visible(() -> this.db.get() == OrderTargetMode.Single_Player)).build());
        this.sc = this.j.add((Setting)((EnumSetting.Builder)((EnumSetting.Builder)((EnumSetting.Builder)((EnumSetting.Builder)new EnumSetting.Builder().name("player-list-source")).description("Nguon danh sach player: Setting_List hoac Txt_File.")).defaultValue((Object)PlayerListSource.Setting_List)).visible(() -> this.db.get() == OrderTargetMode.Player_List)).build());
        this.s = this.j.add((Setting)((StringListSetting.Builder)((StringListSetting.Builder)((StringListSetting.Builder)((StringListSetting.Builder)new StringListSetting.Builder().name("order-player-list")).description("Danh sach player de /order, moi dong la mot ten.")).defaultValue(List.of())).visible(() -> this.db.get() == OrderTargetMode.Player_List && this.sc.get() == PlayerListSource.Setting_List)).build());
        this.zc = this.j.add((Setting)((StringSetting.Builder)((StringSetting.Builder)((StringSetting.Builder)((StringSetting.Builder)new StringSetting.Builder().name("player-list-file")).description("File txt danh sach player, moi dong la mot name. Duong dan tu thu muc .minecraft neu khong phai absolute.")).defaultValue((Object)"config/ppt-order-player-list.txt")).visible(() -> this.db.get() == OrderTargetMode.Player_List && this.sc.get() == PlayerListSource.Txt_File)).build());
        this.d = this.j.add((Setting)((IntSetting.Builder)((IntSetting.Builder)((IntSetting.Builder)((IntSetting.Builder)new IntSetting.Builder().name("orders-per-player")).description("So order hoan tat cho moi player trong danh sach.")).defaultValue((Object)1)).range(1, 999).sliderRange(1, 20).visible(() -> this.db.get() == OrderTargetMode.Player_List)).build());
        this.hb = this.j.add((Setting)((ItemListSetting.Builder)((ItemListSetting.Builder)((ItemListSetting.Builder)((ItemListSetting.Builder)new ItemListSetting.Builder().name("target-item")).description("Item can ban: loc order trong GUI (so khop ten, bo mau).")).defaultValue(List.of(class_1802.field_8281))).visible(() -> this.r.get() == TargetMode.Item_List)).build());
        this.hc = this.j.add((Setting)((StringSetting.Builder)((StringSetting.Builder)((StringSetting.Builder)((StringSetting.Builder)new StringSetting.Builder().name("manual-order-name")).description("Ten item loc trong GUI (vd: Iron Ingot). Khong phan biet hoa thuong.")).defaultValue((Object)"Iron Ingot")).visible(() -> this.r.get() == TargetMode.Manual_String)).build());
        this.e = this.j.add((Setting)((IntSetting.Builder)((IntSetting.Builder)((IntSetting.Builder)new IntSetting.Builder().name("delay")).description("Delay co ban (tick) + random nhe giua cac thao tac.")).defaultValue((Object)2)).range(1, 60).sliderRange(1, 40).build());
        this.rb = this.j.add((Setting)((BoolSetting.Builder)((BoolSetting.Builder)((BoolSetting.Builder)new BoolSetting.Builder().name("auto-spawner-drop")).description("Khi het item target trong nguoi -> tu kich hoat PPT Cover Drop.")).defaultValue((Object)true)).build());
        SettingGroup var10001 = this.j;
        IntSetting.Builder var10002 = ((IntSetting.Builder)((IntSetting.Builder)((IntSetting.Builder)new IntSetting.Builder().name("loop-count")).description("So vong Order -> Drop. 1 = order roi drop xong dung. 0 = lap mai. Can auto-spawner-drop.")).defaultValue((Object)0)).range(0, 9999).sliderRange(0, 200);
        Setting<Boolean> var10003 = this.rb;
        Objects.requireNonNull(var10003);
        Setting<Boolean> pptV0 = var10003;
        this.m = var10001.add((Setting)((IntSetting.Builder)var10002.visible(() -> (Boolean)pptV0.get())).build());
        var10001 = this.j;
        StringSetting.Builder var8 = (StringSetting.Builder)((StringSetting.Builder)((StringSetting.Builder)new StringSetting.Builder().name("spawner-drop-module")).description("Ten module Spawner Drop (kebab-case). Mac dinh: ppt-cover-drop.")).defaultValue((Object)"ppt-cover-drop");
        var10003 = this.rb;
        Objects.requireNonNull(var10003);
        Setting<Boolean> pptV1 = var10003;
        this.ec = var10001.add((Setting)((StringSetting.Builder)var8.visible(() -> (Boolean)pptV1.get())).build());
        var10001 = this.j;
        IntSetting.Builder var9 = ((IntSetting.Builder)((IntSetting.Builder)((IntSetting.Builder)new IntSetting.Builder().name("esc-before-spawner-drop")).description("So lan ESC de dong GUI cu sau khi het item truoc khi bat SpawnerDrop.")).defaultValue((Object)3)).range(0, 10).sliderRange(0, 5);
        var10003 = this.rb;
        Objects.requireNonNull(var10003);
        Setting<Boolean> pptV2 = var10003;
        this.x = var10001.add((Setting)((IntSetting.Builder)var9.visible(() -> (Boolean)pptV2.get())).build());
        this.q = this.ac.add((Setting)((DoubleSetting.Builder)((DoubleSetting.Builder)new DoubleSetting.Builder().name("price-min")).description("Gia/item thap nhat chap nhan. Order re hon -> bo.")).defaultValue(0.0).min(0.0).sliderRange(0.0, 50000.0).build());
        this.lb = this.ac.add((Setting)((DoubleSetting.Builder)((DoubleSetting.Builder)new DoubleSetting.Builder().name("price-max")).description("Gia/item cao nhat chap nhan. 0 = khong gioi han. Order dat hon -> bo.")).defaultValue(32.0).min(0.0).sliderRange(0.0, 50000.0).build());
        this.uc = this.ac.add((Setting)((EnumSetting.Builder)((EnumSetting.Builder)((EnumSetting.Builder)new EnumSetting.Builder().name("price-select-mode")).description("Trong khoang [price-min, price-max]: Highest / Lowest / Auto_Balanced.")).defaultValue((Object)PriceSelectMode.Auto_Balanced)).build());
        this.fb = this.ac.add((Setting)((IntSetting.Builder)((IntSetting.Builder)((IntSetting.Builder)new IntSetting.Builder().name("min-remaining")).description("Bo order con thieu it hon gia tri nay.")).defaultValue((Object)64)).range(1, 100000).sliderRange(1, 5000).build());
        this.yb = this.j.add((Setting)((IntSetting.Builder)((IntSetting.Builder)((IntSetting.Builder)new IntSetting.Builder().name("gui-wait-timeout")).description("Timeout cho GUI (tick).")).defaultValue((Object)60)).range(20, 400).sliderRange(20, 200).build());
        var10001 = this.j;
        var9 = ((IntSetting.Builder)((IntSetting.Builder)((IntSetting.Builder)new IntSetting.Builder().name("resume-item-wait-timeout")).description("Sau SpawnerDrop, cho toi da tung nay tick de item vao inventory roi moi gui /order.")).defaultValue((Object)60)).range(20, 600).sliderRange(20, 300);
        var10003 = this.rb;
        Objects.requireNonNull(var10003);
        Setting<Boolean> pptV3 = var10003;
        this.gc = var10001.add((Setting)((IntSetting.Builder)var9.visible(() -> (Boolean)pptV3.get())).build());
        this.y = this.j.add((Setting)((BoolSetting.Builder)((BoolSetting.Builder)((BoolSetting.Builder)new BoolSetting.Builder().name("scan-next-pages")).description("Neu trang Order hien tai khong co target item thi bam next page de quet tiep.")).defaultValue((Object)true)).build());
        var10001 = this.j;
        var9 = ((IntSetting.Builder)((IntSetting.Builder)((IntSetting.Builder)new IntSetting.Builder().name("max-order-pages")).description("So trang Order toi da se quet truoc khi dung tim target item.")).defaultValue((Object)5)).range(1, 20).sliderRange(1, 10);
        var10003 = this.y;
        Objects.requireNonNull(var10003);
        Setting<Boolean> pptV4 = var10003;
        this.pb = var10001.add((Setting)((IntSetting.Builder)var9.visible(() -> (Boolean)pptV4.get())).build());
        var10001 = this.j;
        var9 = ((IntSetting.Builder)((IntSetting.Builder)((IntSetting.Builder)new IntSetting.Builder().name("next-page-slot")).description("Slot nut sang trang tiep theo trong GUI Order. Mac dinh 53.")).defaultValue((Object)53)).range(0, 89).sliderRange(0, 60);
        var10003 = this.y;
        Objects.requireNonNull(var10003);
        Setting<Boolean> pptV5 = var10003;
        this.t = var10001.add((Setting)((IntSetting.Builder)var9.visible(() -> (Boolean)pptV5.get())).build());
        this.lc = this.j.add((Setting)((IntSetting.Builder)((IntSetting.Builder)((IntSetting.Builder)new IntSetting.Builder().name("order-search-restarts")).description("Khong tim duoc order phu hop thi dong GUI va gui /order lai toi da tung nay lan.")).defaultValue((Object)3)).range(0, 10).sliderRange(0, 5).build());
        this.wb = this.j.add((Setting)((IntSetting.Builder)((IntSetting.Builder)((IntSetting.Builder)new IntSetting.Builder().name("empty-scan-retries-before-restart")).description("So lan scan GUI khong thay order phu hop truoc khi dong GUI va /order lai.")).defaultValue((Object)1)).range(1, 8).sliderRange(1, 8).build());
        this.o = this.j.add((Setting)((IntSetting.Builder)((IntSetting.Builder)((IntSetting.Builder)new IntSetting.Builder().name("order-search-wait-ticks")).description("So tick cho rieng khi chua tim duoc order phu hop truoc khi quet/gui /order lai.")).defaultValue((Object)3)).range(0, 100).sliderRange(0, 40).build());
        this.qb = this.pc.add((Setting)((IntSetting.Builder)((IntSetting.Builder)((IntSetting.Builder)new IntSetting.Builder().name("confirm-slot")).description("Slot nut Xac nhan (0-based). Mac dinh 17 = hang 2 cot 9.")).defaultValue((Object)17)).range(0, 89).sliderRange(0, 30).build());
        this.sb = this.pc.add((Setting)((BoolSetting.Builder)((BoolSetting.Builder)((BoolSetting.Builder)new BoolSetting.Builder().name("force-confirm-slot")).description("true = uu tien click confirm-slot; van fallback tooltip neu trong/sai.")).defaultValue((Object)true)).build());
        this.bc = this.pc.add((Setting)((IntSetting.Builder)((IntSetting.Builder)((IntSetting.Builder)new IntSetting.Builder().name("post-confirm-gui-wait")).description("Sau confirm, cho toi da tung nay tick de server mo lai GUI order roi ESC thoat.")).defaultValue((Object)10)).range(0, 200).sliderRange(0, 120).build());
        this.ob = this.pc.add((Setting)((BoolSetting.Builder)((BoolSetting.Builder)((BoolSetting.Builder)new BoolSetting.Builder().name("fast-post-confirm-esc")).description("ESC GUI order reopen va tiep tuc ngay tick sau, giam khung sau confirm.")).defaultValue((Object)true)).build());
        this.v = this.pc.add((Setting)((BoolSetting.Builder)((BoolSetting.Builder)((BoolSetting.Builder)new BoolSetting.Builder().name("esc-cancel")).description("Nhan ESC nhieu lan lien tiep de tu tat OrderSport.")).defaultValue((Object)true)).build());
        var10001 = this.pc;
        var9 = ((IntSetting.Builder)((IntSetting.Builder)((IntSetting.Builder)new IntSetting.Builder().name("esc-cancel-presses")).description("So lan ESC can nhan lien tiep de tat module.")).defaultValue((Object)3)).range(2, 10).sliderRange(2, 5);
        var10003 = this.v;
        Objects.requireNonNull(var10003);
        Setting<Boolean> pptV6 = var10003;
        this.cc = var10001.add((Setting)((IntSetting.Builder)var9.visible(() -> (Boolean)pptV6.get())).build());
        var10001 = this.pc;
        var9 = ((IntSetting.Builder)((IntSetting.Builder)((IntSetting.Builder)new IntSetting.Builder().name("esc-cancel-window")).description("Khoang tick toi da giua cac lan ESC de tinh la lien tiep.")).defaultValue((Object)30)).range(5, 120).sliderRange(10, 60);
        var10003 = this.v;
        Objects.requireNonNull(var10003);
        Setting<Boolean> pptV7 = var10003;
        this.nc = var10001.add((Setting)((IntSetting.Builder)var9.visible(() -> (Boolean)pptV7.get())).build());
        this.oc = this.ic.add((Setting)((BoolSetting.Builder)((BoolSetting.Builder)((BoolSetting.Builder)new BoolSetting.Builder().name("chat-feedback")).description("In thong bao chi tiet ra chat.")).defaultValue((Object)false)).build());
        this.yc = State.SEND_ORDER;
        this.vc = 0;
        this.n = 0;
        this.cb = 0;
        this.xc = 0;
        this.k = false;
        this.bb = 0;
        this.zb = false;
        this.h = 0;
        this.i = false;
        this.eb = 0;
        this.u = 0;
        this.rc = false;
        this.xb = 0;
        this.l = 0;
        this.fc = false;
        this.kc = 0;
        this.kb = 0;
        this.mb = List.of();
        this.dc = 0;
        this.c = 0;
        this.tb = false;
        this.gb = null;
        this.p = null;
        this.g = null;
        this.b = "IDLE";
        this.tc = "";
    }

    public boolean startManagedRun(String runId) {
        if (!this.isActive() && runId != null && !runId.isBlank()) {
            this.p = runId;
            this.g = runId;
            this.b = "STARTING";
            this.tc = "";
            this.fb();
            this.toggle();
            if (!this.isActive() && !this.f()) {
                this.b = "FAILED";
                this.tc = "PPTOrder did not activate.";
            }
            return this.isActive() && this.tb && runId.equals(this.gb);
        }
        return false;
    }

    public String getManagedStatus(String runId) {
        return runId != null && runId.equals(this.g) ? this.b : "UNKNOWN";
    }

    public String getManagedFailure(String runId) {
        return runId != null && runId.equals(this.g) ? this.tc : "Unknown managed run.";
    }

    public boolean isManagedRunActive(String runId) {
        return this.isActive() && this.tb && runId != null && runId.equals(this.gb);
    }

    public boolean cancelManagedRun(String runId) {
        if (this.tb && runId != null && runId.equals(this.gb)) {
            this.b = "CANCELLED";
            this.tc = "Cancelled by managed owner.";
            this.fb();
            if (this.w() && this.jb()) {
                this.db();
            }
            PPTSpawnerOrderSport.releaseGuiOwner(GUI_OWNER_ORDER);
            if (this.isActive()) {
                this.toggle();
            }
            return true;
        }
        return false;
    }

    public void onActivate() {
        if (this.p != null) {
            this.tb = true;
            this.g = this.gb = this.p;
            this.b = "RUNNING";
            this.tc = "";
            this.p = null;
            this.fb();
        }
        if (!PPTSpawnerOrderSport.tryAcquireGuiOwner(GUI_OWNER_ORDER)) {
            this.error("GUI \u0111ang \u0111\u01b0\u1ee3c \u0111i\u1ec1u khi\u1ec3n b\u1edfi " + PPTSpawnerOrderSport.currentGuiOwner() + " \u2014 kh\u00f4ng b\u1eadt OrderBot.", new Object[0]);
            this.toggle();
        } else {
            w = true;
            boolean resume = nextActivateIsResume;
            nextActivateIsResume = false;
            if (!resume) {
                nb = 0;
                resumeOrderAfterDrop = false;
                finalOrderBeforeRespawnRequested = false;
                finalOrderBeforeRespawnComplete = false;
            }
            this.c();
            this.i = resume;
            this.mb = this.n();
            String cmdArg = this.bc();
            String filter = this.ab();
            if (this.db.get() == OrderTargetMode.Player_List && this.eb().isEmpty()) {
                this.error("Player_List dang bat nhung order-player-list dang trong.", new Object[0]);
                this.toggle();
            } else if (filter != null && !filter.isBlank()) {
                if (cmdArg != null && !cmdArg.isBlank()) {
                    String loopInfo;
                    class_1792 deposit = this.p();
                    if (deposit == null || deposit == class_1802.field_8162) {
                        this.warning("Kh\u00f4ng resolve \u0111\u01b0\u1ee3c Item \u2014 dump s\u1ebd kh\u1edbp theo t\u00ean hi\u1ec3n th\u1ecb.", new Object[0]);
                    }
                    int max = (Integer)this.m.get();
                    String string = !this.g() ? "loop off" : (loopInfo = max <= 0 ? "loop \u221e" : "v\u00f2ng " + (nb + 1) + "/" + max);
                    if (resume) {
                        this.g("Ti\u1ebfp t\u1ee5c Order sau Drop \u2014 " + loopInfo + " | /order " + cmdArg + " | item=" + filter);
                    } else {
                        this.g("B\u1eadt Auto Order \u2014 " + loopInfo + " | /order " + cmdArg + " | l\u1ecdc item=" + filter);
                    }
                    this.yc = State.SEND_ORDER;
                } else {
                    this.error("Thi\u1ebfu order-player-name ho\u1eb7c target item cho /order.", new Object[0]);
                    this.toggle();
                }
            } else {
                this.error("Ch\u01b0a ch\u1ecdn target-item (item c\u1ea7n b\u00e1n)!", new Object[0]);
                this.toggle();
            }
        }
    }

    public void onDeactivate() {
        this.respawnCounting = false;
        this.respawnTicksLeft = 0;
        if (this.tb && !this.f()) {
            this.b = "FAILED";
            if (this.tc.isBlank()) {
                this.tc = "PPTSpawnerOrderSport deactivated before completing the managed run.";
            }
        }
        if (this.tb) {
            this.fb();
        }
        this.c();
        w = false;
        if (this.mc.field_1724 != null && this.w() && this.jb()) {
            this.mc.field_1724.method_7346();
        }
        PPTSpawnerOrderSport.releaseGuiOwner(GUI_OWNER_ORDER);
        this.tb = false;
        this.gb = null;
    }

    private void c() {
        this.yc = State.SEND_ORDER;
        this.vc = 0;
        this.n = 0;
        this.cb = 0;
        this.xc = 0;
        this.k = false;
        this.bb = 0;
        this.zb = false;
        this.h = 0;
        this.i = false;
        this.eb = 0;
        this.u = 0;
        this.rc = false;
        this.xb = 0;
        this.l = 0;
        this.fc = false;
        this.kc = 0;
        this.kb = 0;
        this.mb = List.of();
        this.dc = 0;
        this.c = 0;
    }

    @EventHandler
    private void b(TickEvent.Pre event) {
        if (this.mc.field_1724 != null && this.mc.field_1687 != null && this.mc.field_1761 != null) {
            if (!this.jb()) {
                if (this.yc == State.DONE && this.isActive()) {
                    if (this.tb && !this.f()) {
                        this.b = "SUCCEEDED";
                    }
                    this.toggle();
                }
            } else {
                if (this.c > 0) {
                    --this.c;
                } else {
                    this.dc = 0;
                }
                if (this.vc > 0) {
                    --this.vc;
                } else {
                    this.tickRespawnCountdown();
                    if (this.respawnCounting) {
                        return;
                    }
                    switch (this.yc.ordinal()) {
                        case 0: {
                            this.hb();
                            break;
                        }
                        case 1: {
                            this.rb();
                            break;
                        }
                        case 2: {
                            this.nb();
                            break;
                        }
                        case 3: {
                            this.i();
                            break;
                        }
                        case 4: {
                            this.b(1);
                            break;
                        }
                        case 5: {
                            this.b(2);
                            break;
                        }
                        case 6: {
                            this.q();
                            break;
                        }
                        case 7: {
                            this.yb();
                            break;
                        }
                        case 8: {
                            this.mb();
                            break;
                        }
                        case 9: {
                            this.ib();
                            break;
                        }
                        case 10: {
                            this.ac();
                            break;
                        }
                        case 11: {
                            this.xb();
                            break;
                        }
                        case 12: {
                            this.sb();
                            break;
                        }
                        case 13: {
                            if (this.tb && !this.f()) {
                                this.b = "SUCCEEDED";
                            }
                            if (!this.isActive()) break;
                            this.toggle();
                        }
                    }
                }
            }
        } else if (this.tb) {
            this.b = "FAILED";
            this.tc = "Player or world became unavailable during managed Order.";
            this.fb();
            PPTSpawnerOrderSport.releaseGuiOwner(GUI_OWNER_ORDER);
            if (this.isActive()) {
                this.toggle();
            }
        } else {
            this.c();
            w = false;
            PPTSpawnerOrderSport.releaseGuiOwner(GUI_OWNER_ORDER);
        }
    }

    @EventHandler
    private void b(KeyEvent event) {
        if (((Boolean)this.v.get()).booleanValue() && this.isActive() && event.action == KeyAction.Press && event.key() == 256) {
            ++this.dc;
            this.c = (Integer)this.nc.get();
            if (this.dc >= (Integer)this.cc.get()) {
                this.g("Nhan ESC " + this.dc + " lan - tu tat OrderSport.");
                this.dc = 0;
                this.c = 0;
                resumeOrderAfterDrop = false;
                nextActivateIsResume = false;
                if (this.tb) {
                    this.b = "CANCELLED";
                    this.tc = "Cancelled with ESC.";
                }
                if (this.w()) {
                    this.db();
                }
                if (this.isActive()) {
                    this.toggle();
                }
            }
        }
    }

    private void hb() {
        String cmdArg = this.bc();
        if (this.db.get() == OrderTargetMode.Player_List && this.eb().isEmpty()) {
            this.error("Player_List dang bat nhung order-player-list dang trong.", new Object[0]);
            this.yc = State.DONE;
        } else if (cmdArg != null && !cmdArg.isBlank()) {
            String filterName = this.ab();
            if (this.vb()) {
                this.zb = false;
                this.h = 0;
                this.i = false;
                if (this.w()) {
                    this.db();
                    this.bb();
                } else {
                    if (this.mc.method_1562() != null) {
                        this.mc.method_1562().method_45730("order " + cmdArg);
                        this.g("\u0110\u00e3 g\u1eedi /order " + cmdArg + " | l\u1ecdc item: " + filterName);
                    } else if (this.mc.field_1724.field_3944 != null) {
                        this.mc.field_1724.field_3944.method_45729("/order " + cmdArg);
                    }
                    this.n = 0;
                    ++this.xc;
                    this.bb = 0;
                    this.eb = 0;
                    this.yc = State.WAIT_ORDER_LIST;
                    this.bb();
                }
            } else if (!this.i && !this.zb) {
                this.h("H\u1ebft " + filterName + " trong t\u00fai.");
            } else {
                this.zb = true;
                ++this.h;
                if (this.h > (Integer)this.gc.get()) {
                    this.error("Resume sau Drop nh\u01b0ng v\u1eabn ch\u01b0a th\u1ea5y " + filterName + " trong inventory \u2014 kh\u00f4ng g\u1eedi /order \u0111\u1ec3 tr\u00e1nh loop sai.", new Object[0]);
                    this.yc = State.DONE;
                } else {
                    if (this.h == 1 || this.h % 40 == 0) {
                        this.g("Resume sau Drop: ch\u1edd item " + filterName + " v\u00e0o inventory (" + this.h + "/" + String.valueOf(this.gc.get()) + " tick).");
                    }
                    this.bb();
                }
            }
        } else {
            this.error("Thi\u1ebfu order-player-name ho\u1eb7c target item.", new Object[0]);
            this.yc = State.DONE;
        }
    }

    private void rb() {
        ++this.n;
        if (this.w()) {
            int need = Math.max((Integer)this.e.get(), 5);
            if (this.n >= need) {
                this.yc = State.SCAN_AND_SELECT;
            }
        } else if (this.n > (Integer)this.yb.get()) {
            if (this.xc < 3) {
                this.warning("Timeout GUI Order \u2014 th\u1eed l\u1ea1i (" + this.xc + "/3).", new Object[0]);
                this.yc = State.SEND_ORDER;
            } else {
                this.error("Kh\u00f4ng m\u1edf \u0111\u01b0\u1ee3c GUI Order sau 3 l\u1ea7n.", new Object[0]);
                if (!this.k("khong mo duoc GUI Order sau 3 lan")) {
                    this.yc = State.DONE;
                }
            }
        }
    }

    private void nb() {
        if (!this.w()) {
            this.yc = State.SEND_ORDER;
        } else {
            List<OrderEntry> orders = this.zb();
            if (orders.isEmpty()) {
                if (!this.z()) {
                    int maxEmptyScans = Math.max(1, (Integer)this.wb.get());
                    ++this.bb;
                    if (this.bb >= maxEmptyScans) {
                        this.g("Kh\u00f4ng c\u00f2n order ph\u00f9 h\u1ee3p sau nhi\u1ec1u l\u1ea7n qu\u00e9t.");
                        this.bb = 0;
                        if (!this.f("kh\u00f4ng th\u1ea5y target/order ph\u00f9 h\u1ee3p")) {
                            this.db();
                            if (!this.k("khong thay target/order phu hop")) {
                                this.yc = State.DONE;
                            }
                        }
                    } else {
                        if (this.bb == 1 || this.bb % 3 == 0) {
                            this.g("Ch\u01b0a qu\u00e9t \u0111\u01b0\u1ee3c order (retry " + this.bb + "/" + maxEmptyScans + ") \u2014 \u0111\u1ee3i lore/slot ho\u1eb7c n\u1edbi price-min/max.");
                        }
                        this.n = 0;
                        this.yc = State.WAIT_ORDER_LIST;
                        this.v();
                    }
                }
            } else {
                this.bb = 0;
                this.eb = 0;
                OrderEntry best = this.d(orders);
                if (best == null) {
                    this.g("C\u00f3 " + orders.size() + " order parse \u0111\u01b0\u1ee3c nh\u01b0ng b\u1ecb l\u1ecdc (price-min/max / min-remaining).");
                    if (!this.f("order b\u1ecb l\u1ecdc h\u1ebft b\u1edfi filter")) {
                        this.db();
                        if (!this.k("order bi loc het boi filter")) {
                            this.yc = State.DONE;
                        }
                    }
                } else {
                    this.u = 0;
                    this.cb = Math.max(1, (int)Math.ceil((double)best.d / 1728.0));
                    String owner = best.e != null && !best.e.isBlank() ? best.e : "?";
                    this.g(String.format(Locale.ROOT, "\u0110\u00e3 ch\u1ecdn order: %s | item=%s | %s$/item | C\u00f2n thi\u1ebfu %d | Score %.2f | S\u1ebd fill %d l\u1ea7n", owner, best.h.isBlank() ? this.ab() : best.h, this.b(best.g), best.d, best.i, this.cb));
                    this.b(best.c, 0, class_1713.field_7790);
                    this.n = 0;
                    this.yc = State.WAIT_FILL_GUI;
                    this.bb();
                }
            }
        }
    }

    private void i() {
        ++this.n;
        if (!this.w()) {
            if (this.n > (Integer)this.yb.get()) {
                this.warning("GUI fill/confirm kh\u00f4ng m\u1edf \u2014 /order l\u1ea1i.", new Object[0]);
                this.yc = State.SEND_ORDER;
            }
        } else if (this.n >= Math.max(2, (Integer)this.e.get() / 2)) {
            this.yc = State.DEPOSIT_SHIFT_1;
        }
    }

    private void b(int which) {
        if (!this.w()) {
            this.yc = State.SEND_ORDER;
        } else {
            int any;
            class_1792 item = this.p();
            if ((item == null || item == class_1802.field_8162) && (any = this.b((class_1792)null)) >= 0) {
                item = ((class_1735)this.mc.field_1724.field_7512.field_7761.get(any)).method_7677().method_7909();
            }
            if (item != null && item != class_1802.field_8162) {
                if (this.d(item)) {
                    this.g("Shift+DoubleClick #" + which + " \u2192 dump all " + this.ab() + ".");
                } else {
                    this.g("Kh\u00f4ng t\u00ecm th\u1ea5y item \u0111\u1ec3 shift #" + which + ".");
                }
            } else {
                this.g("Kh\u00f4ng c\u00f2n item d\u01b0\u1edbi ng\u01b0\u1eddi (shift #" + which + ").");
            }
            this.wb();
            this.bb();
            if (which <= 1) {
                this.yc = State.DEPOSIT_SHIFT_2;
            } else {
                this.g("Dump \u00d72 xong \u2014 ESC r\u1ed3i ch\u1edd GUI confirm.");
                this.yc = State.ESC_AFTER_DEPOSIT;
            }
        }
    }

    private void q() {
        this.wb();
        if (this.w()) {
            this.db();
            this.g("ESC sau dump \u00d72 \u2014 ch\u1edd GUI confirm m\u1edf.");
        }
        this.n = 0;
        this.k = false;
        this.yc = State.WAIT_CONFIRM_GUI;
        this.bb();
    }

    private void yb() {
        ++this.n;
        if (!this.w()) {
            if (this.n > (Integer)this.yb.get()) {
                this.warning("GUI confirm \u0111\u00f3ng/kh\u00f4ng m\u1edf \u2014 /order l\u1ea1i.", new Object[0]);
                this.yc = State.SEND_ORDER;
            }
        } else {
            int found = this.h();
            if (found >= 0) {
                this.g("\u0110\u00e3 th\u1ea5y n\u00fat X\u00e1c nh\u1eadn \u1edf slot " + found + " \u2014 chu\u1ea9n b\u1ecb click.");
                this.yc = State.CONFIRM;
            } else if (this.s() && this.n >= (Integer)this.e.get()) {
                this.g("Title l\u00e0 GUI confirm \u2014 th\u1eed click slot c\u1ea5u h\u00ecnh.");
                this.yc = State.CONFIRM;
            } else if (this.n > (Integer)this.yb.get()) {
                this.warning("Timeout ch\u1edd n\u00fat X\u00e1c nh\u1eadn. Dump slot container:", new Object[0]);
                this.qb();
                this.yc = State.CONFIRM;
            }
        }
    }

    private void mb() {
        if (!this.w()) {
            this.yc = State.AFTER_CONFIRM;
            this.bb();
        } else {
            int slot = this.h();
            if (slot < 0) {
                for (int trySlot : new int[]{(Integer)this.qb.get(), 17, 16, 15, 8, 7}) {
                    class_1799 st;
                    if (trySlot < 0 || trySlot >= this.mc.field_1724.field_7512.field_7761.size() || (st = ((class_1735)this.mc.field_1724.field_7512.field_7761.get(trySlot)).method_7677()).method_7960() || this.e(st)) continue;
                    slot = trySlot;
                    break;
                }
            }
            if (slot >= 0) {
                this.b(slot, 0, class_1713.field_7790);
                this.k = true;
                this.fc = false;
                --this.cb;
                this.g("\u0110\u00e3 click X\u00e1c nh\u1eadn \u2192 slot " + slot + " \u2014 ti\u1ebfp theo ESC.");
                this.n = 0;
                this.yc = State.ESC_AFTER_CONFIRM;
                this.bb();
            } else {
                this.error("Kh\u00f4ng click \u0111\u01b0\u1ee3c X\u00e1c nh\u1eadn. Xem debug, \u0111\u1eb7t confirm-slot = s\u1ed1 << CONFIRM?", new Object[0]);
                this.qb();
                this.db();
                this.yc = State.SEND_ORDER;
                this.bb();
            }
        }
    }

    private void ib() {
        if (this.w()) {
            this.db();
            this.g("ESC sau X\u00e1c nh\u1eadn.");
        }
        this.n = 0;
        this.fc = false;
        this.yc = State.AFTER_CONFIRM;
        this.bb();
    }

    private void ac() {
        ++this.n;
        if (this.w()) {
            this.db();
            this.fc = true;
            this.g("ESC tho\u00e1t GUI order v\u1eeba m\u1edf l\u1ea1i sau confirm.");
            this.n = 0;
            this.bb();
        } else if (!this.vb()) {
            if (this.w()) {
                this.db();
            }
            this.h("H\u1ebft item order trong t\u00fai.");
        } else if (this.cb > 0) {
            this.g("C\u00f2n " + this.cb + " l\u1ea7n fill \u2014 /order l\u1ea1i c\u00f9ng item.");
            this.xc = 0;
            this.yc = State.SEND_ORDER;
        } else if (!this.k()) {
            this.g("Xong order hi\u1ec7n t\u1ea1i \u2014 t\u00ecm order ti\u1ebfp theo.");
            this.xc = 0;
            this.yc = State.SEND_ORDER;
            this.bb();
        }
    }

    private void xb() {
        int maxEscs = Math.max(0, (Integer)this.x.get());
        if (this.l < maxEscs) {
            if (this.w()) {
                this.db();
                int var10001 = this.l + 1;
                this.g("ESC dong GUI cu truoc khi bat SpawnerDrop (" + var10001 + "/" + maxEscs + ").");
            }
            ++this.l;
            this.bb();
        } else {
            this.l = 0;
            this.xb = 0;
            this.yc = State.CLOSE_BEFORE_SPAWNER_DROP;
        }
    }

    private void sb() {
        ++this.xb;
        if (this.w()) {
            this.db();
            if (this.xb == 1 || this.xb % 10 == 0) {
                this.g("Dang dong GUI Order truoc khi bat SpawnerDrop...");
            }
            if (this.xb <= (Integer)this.yb.get()) {
                this.bb();
                return;
            }
            this.warning("Timeout dong GUI Order - van thu bat SpawnerDrop.", new Object[0]);
        }
        this.rc = false;
        this.xb = 0;
        this.y();
        this.yc = State.DONE;
    }

    private OrderEntry d(List<OrderEntry> orders) {
        List<OrderEntry> valid = this.c(orders);
        if (valid.isEmpty()) {
            String var3 = this.b(this.lb());
            this.g("Kh\u00f4ng c\u00f3 order trong kho\u1ea3ng gi\u00e1 [" + var3 + " .. " + (this.gb() < 0.0 ? "\u221e" : this.b(this.gb())) + "].");
            return null;
        }
        if (valid.size() == 1) {
            String var10001 = this.b(valid.get((int)0).g);
            this.g("Trong kho\u1ea3ng ch\u1ec9 c\u00f2n 1 order \u2192 " + var10001 + "$" + PPTSpawnerOrderSport.b(valid.get(0)));
            return valid.get(0);
        }
        return switch (((PriceSelectMode)((Object)this.uc.get())).ordinal()) {
            case 0 -> this.f(valid);
            case 1 -> this.e(valid);
            case 2 -> this.g(valid);
            default -> throw new MatchException(null, null);
        };
    }

    private double lb() {
        double lo = (Double)this.q.get();
        double hi = (Double)this.lb.get();
        return hi > 0.0 && lo > hi ? hi : Math.max(0.0, lo);
    }

    private double gb() {
        double lo = (Double)this.q.get();
        double hi = (Double)this.lb.get();
        if (hi <= 0.0) {
            return -1.0;
        }
        return lo > hi ? lo : hi;
    }

    private List<OrderEntry> c(List<OrderEntry> orders) {
        ArrayList<OrderEntry> valid = new ArrayList<OrderEntry>();
        if (orders != null && !orders.isEmpty()) {
            double lo = this.lb();
            double hi = this.gb();
            for (OrderEntry o : orders) {
                if (o.d < (Integer)this.fb.get() || o.g + 1.0E-9 < lo || hi > 0.0 && o.g > hi + 1.0E-9) continue;
                o.i = o.g * Math.log((double)o.d + 1.0);
                valid.add(o);
            }
            return valid;
        }
        return valid;
    }

    private OrderEntry f(List<OrderEntry> valid) {
        OrderEntry best = null;
        for (OrderEntry o : valid) {
            if (!(best == null || o.g > best.g + 1.0E-9 || Math.abs(o.g - best.g) < 1.0E-9 && o.d > best.d) && (!(Math.abs(o.g - best.g) < 1.0E-9) || o.d != best.d || !(o.i > best.i))) continue;
            best = o;
        }
        if (best != null) {
            String var10001 = this.b(best.g);
            this.g("Trong kho\u1ea3ng \u2192 Highest: " + var10001 + "$/item" + PPTSpawnerOrderSport.b(best));
        }
        return best;
    }

    private OrderEntry e(List<OrderEntry> valid) {
        OrderEntry best = null;
        for (OrderEntry o : valid) {
            if (best != null && !(o.g < best.g - 1.0E-9) && (!(Math.abs(o.g - best.g) < 1.0E-9) || o.d <= best.d)) continue;
            best = o;
        }
        if (best != null) {
            String var10001 = this.b(best.g);
            this.g("Trong kho\u1ea3ng \u2192 Lowest: " + var10001 + "$/item" + PPTSpawnerOrderSport.b(best));
        }
        return best;
    }

    private OrderEntry g(List<OrderEntry> valid) {
        double sum = 0.0;
        double maxPrice = 0.0;
        double minP = Double.POSITIVE_INFINITY;
        for (OrderEntry o : valid) {
            sum += o.g;
            if (o.g > maxPrice) {
                maxPrice = o.g;
            }
            if (!(o.g < minP)) continue;
            minP = o.g;
        }
        double avg = sum / (double)valid.size();
        ArrayList<OrderEntry> midHigh = new ArrayList<OrderEntry>();
        for (OrderEntry orderEntry : valid) {
            if (!(orderEntry.g > avg) || !(orderEntry.g < maxPrice - 1.0E-9)) continue;
            midHigh.add(orderEntry);
        }
        List<Object> pool = midHigh;
        if (midHigh.isEmpty()) {
            pool = new ArrayList();
            for (OrderEntry o : valid) {
                if (!(o.g > avg + 1.0E-9)) continue;
                pool.add(o);
            }
        }
        if (pool.isEmpty()) {
            pool = valid;
        }
        double d = (avg + maxPrice) / 2.0;
        OrderEntry best = null;
        double bestKey = Double.NEGATIVE_INFINITY;
        for (OrderEntry orderEntry : pool) {
            double dist = Math.abs(orderEntry.g - d);
            double key = -dist * 1000.0 + orderEntry.i;
            if (best != null && !(key > bestKey) && (!(Math.abs(key - bestKey) < 1.0E-9) || orderEntry.d <= best.d)) continue;
            best = orderEntry;
            bestKey = key;
        }
        if (best != null) {
            this.g(String.format(Locale.ROOT, "Trong kho\u1ea3ng [%s..%s] \u2192 Auto pick=%s (avg=%s)%s", this.b(minP), this.b(maxPrice), this.b(best.g), this.b(avg), PPTSpawnerOrderSport.b(best)));
        }
        return best;
    }

    private static String b(OrderEntry e) {
        return e != null && e.e != null && !e.e.isBlank() ? " | " + e.e : "";
    }

    private List<OrderEntry> zb() {
        ArrayList<OrderEntry> result = new ArrayList<OrderEntry>();
        class_1703 menu = this.mc.field_1724.field_7512;
        int containerSlots = Math.max(0, menu.field_7761.size() - 36);
        String want = PPTSpawnerOrderSport.m(this.ab());
        for (int i = 0; i < containerSlots; ++i) {
            OrderEntry e;
            String rawName;
            String nameLow;
            class_1799 stack = ((class_1735)menu.field_7761.get(i)).method_7677();
            if (stack.method_7960() || this.c(nameLow = PPTSpawnerOrderSport.m(rawName = stack.method_7964().getString()), "next", "prev", "page", "back", "close", "\u0111\u00f3ng", "trang", "x\u00e1c nh\u1eadn", "xac nhan", "confirm", "store", "steal") || !want.isEmpty() && !this.b(stack, want) || (e = this.b(i, stack)) == null) continue;
            e.h = PPTSpawnerOrderSport.e(rawName).trim();
            result.add(e);
        }
        return result;
    }

    private boolean z() {
        if (((Boolean)this.y.get()).booleanValue() && this.w() && this.mc.field_1724 != null) {
            if (this.eb >= Math.max(1, (Integer)this.pb.get()) - 1) {
                return false;
            }
            int slot = this.d();
            if (slot < 0) {
                return false;
            }
            ++this.eb;
            this.b(slot, 0, class_1713.field_7790);
            this.g("Kh\u00f4ng th\u1ea5y target \u1edf trang hi\u1ec7n t\u1ea1i \u2014 sang trang ti\u1ebfp theo b\u1eb1ng slot " + slot + " (" + (this.eb + 1) + "/" + String.valueOf(this.pb.get()) + ").");
            this.n = 0;
            this.bb = 0;
            this.yc = State.WAIT_ORDER_LIST;
            this.bb();
            return true;
        }
        return false;
    }

    private boolean f(String reason) {
        int max = Math.max(0, (Integer)this.lc.get());
        if (this.u >= max) {
            this.warning("\u0110\u00e3 th\u1eed restart t\u00ecm order " + this.u + "/" + max + " l\u1ea7n nh\u01b0ng v\u1eabn l\u1ed7i: " + reason + ".", new Object[0]);
            return false;
        }
        ++this.u;
        this.db();
        this.n = 0;
        this.xc = 0;
        this.bb = 0;
        this.eb = 0;
        this.yc = State.SEND_ORDER;
        this.v();
        this.warning("Restart t\u00ecm order l\u1ea7n " + this.u + "/" + max + " v\u00ec " + reason + " \u2014 s\u1ebd g\u1eedi /order l\u1ea1i.", new Object[0]);
        return true;
    }

    private int d() {
        class_1799 stack;
        class_1703 menu = this.mc.field_1724.field_7512;
        if (menu == null) {
            return -1;
        }
        int configured = (Integer)this.t.get();
        if (configured >= 0 && configured < menu.field_7761.size() && !(stack = ((class_1735)menu.field_7761.get(configured)).method_7677()).method_7960() && (this.f(stack) || this.c(stack))) {
            return configured;
        }
        int containerSlots = Math.max(0, menu.field_7761.size() - 36);
        for (int i = 0; i < containerSlots; ++i) {
            class_1799 stack2 = ((class_1735)menu.field_7761.get(i)).method_7677();
            if (stack2.method_7960() || !this.f(stack2)) continue;
            return i;
        }
        return -1;
    }

    private boolean f(class_1799 stack) {
        String all = this.b(stack).toLowerCase(Locale.ROOT);
        return this.c(all, "next", "next page", "page next", "trang sau", "sang trang", "trang k\u1ebf", "trang tiep", "trang ti\u1ebfp", "tiep theo", "ti\u1ebfp theo", "forward", ">");
    }

    private boolean c(class_1799 stack) {
        String id = class_7923.field_41178.method_10221((Object)stack.method_7909()).method_12832();
        return id.equals("arrow") || id.equals("spectral_arrow");
    }

    private boolean b(class_1799 stack, String wantNormalized) {
        if (wantNormalized != null && !wantNormalized.isEmpty()) {
            String hover = PPTSpawnerOrderSport.m(stack.method_7964().getString());
            if (PPTSpawnerOrderSport.c(hover, wantNormalized)) {
                return true;
            }
            try {
                String vanilla = PPTSpawnerOrderSport.m(stack.method_7909().method_63680().getString());
                if (PPTSpawnerOrderSport.c(vanilla, wantNormalized)) {
                    return true;
                }
            }
            catch (Throwable vanilla) {
                // empty catch block
            }
            String path = class_7923.field_41178.method_10221((Object)stack.method_7909()).method_12832().replace('_', ' ');
            if (PPTSpawnerOrderSport.c(PPTSpawnerOrderSport.m(path), wantNormalized)) {
                return true;
            }
            class_1792 target = this.p();
            if (target != null && target != class_1802.field_8162 && stack.method_31574(target)) {
                return true;
            }
            for (String line : this.h(stack)) {
                if (!PPTSpawnerOrderSport.b(PPTSpawnerOrderSport.m(line), wantNormalized)) continue;
                return true;
            }
            return false;
        }
        return true;
    }

    private static boolean c(String actualNormalized, String wantNormalized) {
        if (actualNormalized != null && wantNormalized != null) {
            return !actualNormalized.isEmpty() && !wantNormalized.isEmpty() ? actualNormalized.equals(wantNormalized) : false;
        }
        return false;
    }

    private static boolean b(String lineNormalized, String wantNormalized) {
        if (PPTSpawnerOrderSport.c(lineNormalized, wantNormalized)) {
            return true;
        }
        return lineNormalized.endsWith(": " + wantNormalized) || lineNormalized.endsWith("- " + wantNormalized) || lineNormalized.endsWith("| " + wantNormalized);
    }

    private static boolean d(String a, String b) {
        if (a != null && b != null) {
            if (!a.isEmpty() && !b.isEmpty()) {
                return a.equals(b) || a.contains(b) || b.contains(a);
            }
            return false;
        }
        return false;
    }

    private static String m(String s) {
        if (s == null) {
            return "";
        }
        String t = PPTSpawnerOrderSport.e(s).toLowerCase(Locale.ROOT);
        t = t.replace('_', ' ');
        t = t.replaceAll("[\\[\\]\\{\\}\\(\\)]", " ");
        t = t.replaceAll("\\s+", " ").trim();
        return t;
    }

    private OrderEntry b(int slotId, class_1799 stack) {
        List<String> lines = this.h(stack);
        if (lines.isEmpty()) {
            lines = List.of(stack.method_7964().getString());
        }
        String joined = String.join((CharSequence)" | ", lines);
        double price = this.n(joined);
        int delivered = this.b(ab, joined, -1);
        int total = this.b(ib, joined, -1);
        int remaining = this.b(jb, joined, -1);
        String owner = this.b(lines, stack);
        Matcher slash = ub.matcher(joined);
        if (slash.find()) {
            int a = this.i(slash.group(1));
            int b = this.i(slash.group(2));
            if (delivered < 0) {
                delivered = a;
            }
            if (total < 0) {
                total = b;
            }
        }
        if (remaining < 0 && total >= 0 && delivered >= 0) {
            remaining = Math.max(0, total - delivered);
        }
        if (remaining < 0 && total >= 0) {
            remaining = total;
        }
        if (remaining < 0 && stack.method_7947() > 0) {
            remaining = Math.max(stack.method_7947(), (Integer)this.fb.get());
        }
        if (!(price < 0.0) && remaining >= 0) {
            OrderEntry e = new OrderEntry();
            e.c = slotId;
            e.g = price;
            e.d = remaining;
            e.f = total;
            e.b = delivered;
            e.e = owner;
            return e;
        }
        return null;
    }

    private String b(List<String> lines, class_1799 stack) {
        for (String line : lines) {
            Matcher m;
            String clean;
            if (line == null || (clean = PPTSpawnerOrderSport.e(line).trim()).isEmpty() || !(m = wc.matcher(clean)).find()) continue;
            String name = PPTSpawnerOrderSport.e(m.group(1)).trim();
            int cut = PPTSpawnerOrderSport.b(name, " |", " - ", " \u2022 ");
            if (cut > 0) {
                name = name.substring(0, cut).trim();
            }
            if (name.isEmpty() || PPTSpawnerOrderSport.d(name)) continue;
            return name;
        }
        String hover = PPTSpawnerOrderSport.e(stack.method_7964().getString()).trim();
        if (qc.matcher(hover).matches() && !PPTSpawnerOrderSport.d(hover)) {
            return hover;
        }
        for (String line : lines) {
            String clean = PPTSpawnerOrderSport.e(line).trim();
            if (!qc.matcher(clean).matches() || PPTSpawnerOrderSport.d(clean)) continue;
            return clean;
        }
        return "";
    }

    private static String e(String s) {
        return s == null ? "" : s.replaceAll("(?i)[\u00a7&][0-9a-fk-or]", "").trim();
    }

    private static int b(String s, String ... tokens) {
        int best = -1;
        for (String t : tokens) {
            int i = s.indexOf(t);
            if (i < 0 || best >= 0 && i >= best) continue;
            best = i;
        }
        return best;
    }

    private static boolean d(String s) {
        String low = s.toLowerCase(Locale.ROOT);
        return low.equals("order") || low.equals("buyer") || low.equals("seller") || low.contains("x\u00e1c nh\u1eadn") || low.contains("confirm") || low.contains("c\u00f2n") || low.contains("gi\u00e1") || low.contains("price");
    }

    private int h() {
        class_1799 stack;
        class_1703 menu = this.mc.field_1724.field_7512;
        if (menu == null) {
            return -1;
        }
        int byTip = this.ob();
        if (byTip >= 0) {
            return byTip;
        }
        int configured = (Integer)this.qb.get();
        if (((Boolean)this.sb.get()).booleanValue() && configured >= 0 && configured < menu.field_7761.size() && !(stack = ((class_1735)menu.field_7761.get(configured)).method_7677()).method_7960() && !this.e(stack)) {
            return configured;
        }
        int byColor = this.e();
        if (byColor >= 0) {
            return byColor;
        }
        for (int s : new int[]{configured, 17, 16, 15, 8, 7}) {
            class_1799 st;
            if (s < 0 || s >= menu.field_7761.size() || (st = ((class_1735)menu.field_7761.get(s)).method_7677()).method_7960() || this.e(st) || !this.d(st) && !this.g(st)) continue;
            return s;
        }
        return -1;
    }

    private int ob() {
        class_1703 menu = this.mc.field_1724.field_7512;
        int containerSlots = Math.max(0, menu.field_7761.size() - 36);
        for (int i = 0; i < containerSlots; ++i) {
            class_1799 stack = ((class_1735)menu.field_7761.get(i)).method_7677();
            if (stack.method_7960() || !this.d(stack)) continue;
            return i;
        }
        return -1;
    }

    private int e() {
        class_1703 menu = this.mc.field_1724.field_7512;
        int containerSlots = Math.max(0, menu.field_7761.size() - 36);
        for (int i = 0; i < containerSlots; ++i) {
            class_1799 stack = ((class_1735)menu.field_7761.get(i)).method_7677();
            if (stack.method_7960() || this.e(stack) || !this.g(stack)) continue;
            return i;
        }
        return -1;
    }

    private boolean g(class_1799 stack) {
        String id = class_7923.field_41178.method_10221((Object)stack.method_7909()).method_12832();
        return id.contains("lime") || id.contains("green_stained_glass") || id.contains("emerald_block") || id.equals("lime_stained_glass_pane") || id.equals("lime_concrete") || id.equals("lime_wool");
    }

    private boolean d(class_1799 stack) {
        String all = this.b(stack).toLowerCase(Locale.ROOT);
        return this.e(stack) ? false : this.c(all, "x\u00e1c nh\u1eadn", "xac nhan", "confirm", "b\u1ea5m v\u00e0o \u0111\u1ec3 x\u00e1c nh\u1eadn", "ban se nhan");
    }

    private boolean e(class_1799 stack) {
        String all = this.b(stack).toLowerCase(Locale.ROOT);
        return this.c(all, "h\u1ee7y", "huy", "cancel", "deny", "t\u1eeb ch\u1ed1i", "tu choi");
    }

    private boolean s() {
        if (this.mc.field_1755 == null) {
            return false;
        }
        try {
            String t = this.mc.field_1755.method_25440().getString().toLowerCase(Locale.ROOT);
            return t.contains("x\u00e1c nh\u1eadn") || t.contains("xac nhan") || t.contains("giao h\u00e0ng") || t.contains("giao hang") || t.contains("\u0111\u01a1n h\u00e0ng") || t.contains("don hang");
        }
        catch (Throwable var2) {
            return false;
        }
    }

    private void qb() {
        if (((Boolean)this.oc.get()).booleanValue() && this.mc.field_1724 != null) {
            class_1703 menu = this.mc.field_1724.field_7512;
            int containerSlots = Math.max(0, menu.field_7761.size() - 36);
            this.g("--- Container slots (confirm debug), total=" + containerSlots + " ---");
            for (int i = 0; i < containerSlots; ++i) {
                class_1799 st = ((class_1735)menu.field_7761.get(i)).method_7677();
                if (st.method_7960()) continue;
                int row = i / 9 + 1;
                int col = i % 9 + 1;
                boolean mark = this.d(st) || this.g(st);
                this.g(String.format(Locale.ROOT, "  slot %d (H%d C%d) \"%s\"%s", i, row, col, st.method_7964().getString(), mark ? " << CONFIRM?" : ""));
            }
        }
    }

    private boolean d(class_1792 item) {
        if (item != null && this.mc.field_1724 != null && this.mc.field_1761 != null) {
            class_1703 menu = this.mc.field_1724.field_7512;
            int playerStart = Math.max(0, menu.field_7761.size() - 36);
            int clicked = this.b(item);
            if (clicked < 0) {
                return false;
            }
            ArrayList<Integer> sameType = new ArrayList<Integer>();
            for (int i = playerStart; i < menu.field_7761.size(); ++i) {
                class_1799 s = ((class_1735)menu.field_7761.get(i)).method_7677();
                if (s.method_7960() || !s.method_31574(item)) continue;
                sameType.add(i);
            }
            if (sameType.isEmpty()) {
                return false;
            }
            sameType.remove((Object)clicked);
            sameType.add(0, clicked);
            Iterator iterator = sameType.iterator();
            while (iterator.hasNext()) {
                int slotId = (Integer)iterator.next();
                this.wb();
                class_1799 now = ((class_1735)menu.field_7761.get(slotId)).method_7677();
                if (now.method_7960() || !now.method_31574(item)) continue;
                this.b(slotId, 0, class_1713.field_7794);
            }
            this.wb();
            return true;
        }
        return false;
    }

    private int b(class_1792 item) {
        int playerStart;
        if (this.mc.field_1724 == null) {
            return -1;
        }
        class_1703 menu = this.mc.field_1724.field_7512;
        for (int i = playerStart = Math.max(0, menu.field_7761.size() - 36); i < menu.field_7761.size(); ++i) {
            class_1799 s = ((class_1735)menu.field_7761.get(i)).method_7677();
            if (s.method_7960() || item != null && !s.method_31574(item)) continue;
            return i;
        }
        return -1;
    }

    private void wb() {
        class_1703 menu;
        if (this.mc.field_1724 != null && this.mc.field_1761 != null && !(menu = this.mc.field_1724.field_7512).method_34255().method_7960()) {
            int i;
            int playerStart = Math.max(0, menu.field_7761.size() - 36);
            class_1799 cursor = menu.method_34255();
            for (i = playerStart; i < menu.field_7761.size(); ++i) {
                class_1799 s = ((class_1735)menu.field_7761.get(i)).method_7677();
                if (s.method_7960() || !class_1799.method_31577((class_1799)s, (class_1799)cursor) || s.method_7947() >= s.method_7914()) continue;
                this.b(i, 0, class_1713.field_7790);
                if (!menu.method_34255().method_7960()) continue;
                return;
            }
            for (i = playerStart; i < menu.field_7761.size(); ++i) {
                if (!((class_1735)menu.field_7761.get(i)).method_7677().method_7960()) continue;
                this.b(i, 0, class_1713.field_7790);
                if (!menu.method_34255().method_7960()) continue;
                return;
            }
        }
    }

    private String bc() {
        if (this.db.get() == OrderTargetMode.Player_List) {
            String player = this.ub();
            return player != null && !player.isBlank() ? player : "";
        }
        String player = (String)this.vb.get();
        return player != null && !player.isBlank() ? player.trim() : this.ab();
    }

    private List<String> eb() {
        return this.mb == null ? List.of() : this.mb;
    }

    private List<String> n() {
        if (this.db.get() != OrderTargetMode.Player_List) {
            return List.of();
        }
        return this.sc.get() == PlayerListSource.Txt_File ? this.kb() : this.b((List)this.s.get());
    }

    private List<String> kb() {
        Path path = this.pb();
        if (path == null) {
            return List.of();
        }
        try {
            if (!Files.exists(path, new LinkOption[0])) {
                Path parent = path.getParent();
                if (parent != null) {
                    Files.createDirectories(parent, new FileAttribute[0]);
                }
                Files.createFile(path, new FileAttribute[0]);
                this.warning("Da tao file player list trong: " + String.valueOf(path), new Object[0]);
                return List.of();
            }
            return this.b(Files.readAllLines(path));
        }
        catch (IOException e) {
            String var10001 = String.valueOf(path);
            this.error("Khong doc duoc player-list-file: " + var10001 + " (" + e.getMessage() + ")", new Object[0]);
            return List.of();
        }
    }

    private Path pb() {
        String raw = (String)this.zc.get();
        if (raw == null || raw.isBlank()) {
            raw = "config/ppt-order-player-list.txt";
        }
        try {
            Path path = Path.of(raw.trim(), new String[0]);
            if (!path.isAbsolute()) {
                path = FabricLoader.getInstance().getGameDir().resolve(path);
            }
            return path.normalize();
        }
        catch (RuntimeException var3) {
            this.error("player-list-file khong hop le: " + raw, new Object[0]);
            return null;
        }
    }

    private List<String> b(List<String> raw) {
        ArrayList<String> names = new ArrayList<String>();
        if (raw == null) {
            return names;
        }
        for (String entry : raw) {
            String name;
            if (entry == null || (name = entry.trim()).startsWith("#") || name.isBlank()) continue;
            names.add(name);
        }
        return names;
    }

    private String ub() {
        List<String> names = this.eb();
        if (names.isEmpty()) {
            return "";
        }
        if (this.kc < 0) {
            this.kc = 0;
        }
        return this.kc >= names.size() ? "" : names.get(this.kc);
    }

    private void cb() {
        this.n = 0;
        this.xc = 0;
        this.bb = 0;
        this.eb = 0;
        this.u = 0;
    }

    private boolean k(String reason) {
        if (this.db.get() != OrderTargetMode.Player_List) {
            return false;
        }
        String current = this.ub();
        List<String> names = this.eb();
        ++this.kc;
        this.kb = 0;
        this.cb();
        if (this.kc < names.size()) {
            this.g("Player_List: bo qua " + current + " (" + reason + ") -> /order " + names.get(this.kc) + ".");
            this.yc = State.SEND_ORDER;
            this.bb();
            return true;
        }
        String var10001 = current != null && !current.isBlank() ? current : "player hien tai";
        this.g("Player_List: het danh sach sau khi bo qua " + var10001 + " (" + reason + ") - dung OrderBot.");
        this.yc = State.DONE;
        return true;
    }

    private boolean k() {
        if (this.db.get() != OrderTargetMode.Player_List) {
            return false;
        }
        String current = this.ub();
        ++this.kb;
        int max = Math.max(1, (Integer)this.d.get());
        this.cb();
        if (this.kb < max) {
            this.g("Player_List: " + current + " da xong " + this.kb + "/" + max + " order - tiep tuc cung player.");
            this.yc = State.SEND_ORDER;
            this.bb();
            return true;
        }
        List<String> names = this.eb();
        ++this.kc;
        this.kb = 0;
        if (this.kc >= names.size()) {
            int var10001 = names.size();
            this.g("Player_List: da hoan tat danh sach (" + var10001 + " player, " + max + " order/player) - dung OrderBot.");
            this.yc = State.DONE;
            return true;
        }
        this.g("Player_List: hoan tat " + current + " x" + max + " - chuyen sang /order " + names.get(this.kc) + ".");
        this.yc = State.SEND_ORDER;
        this.bb();
        return true;
    }

    private String ab() {
        String raw;
        if (this.r.get() == TargetMode.Manual_String && (raw = (String)this.hc.get()) != null && !raw.isBlank()) {
            return raw.trim();
        }
        return this.b();
    }

    private String b() {
        class_1792 item = this.tb();
        if (item != null && item != class_1802.field_8162) {
            try {
                String display = item.method_63680().getString();
                if (display != null && !display.isBlank()) {
                    return display.trim();
                }
            }
            catch (Throwable throwable) {
                // empty catch block
            }
            return class_7923.field_41178.method_10221((Object)item).method_12832().replace('_', ' ');
        }
        return "";
    }

    private class_1792 p() {
        class_1792 manual;
        if (this.r.get() == TargetMode.Manual_String && (manual = this.c((String)this.hc.get())) != null && manual != class_1802.field_8162) {
            return manual;
        }
        return this.tb();
    }

    private class_1792 tb() {
        List list = (List)this.hb.get();
        return list != null && !list.isEmpty() ? (class_1792)list.get(0) : null;
    }

    private class_1792 c(String raw) {
        if (raw != null && !raw.isBlank()) {
            class_1792 item3;
            String s = raw.trim().toLowerCase(Locale.ROOT);
            if (s.contains(":")) {
                try {
                    class_1792 item2 = (class_1792)class_7923.field_41178.method_63535(class_2960.method_60654((String)s));
                    if (item2 != null && item2 != class_1802.field_8162) {
                        return item2;
                    }
                }
                catch (Exception item2) {
                    // empty catch block
                }
            }
            String path = s.replace(' ', '_');
            try {
                item3 = (class_1792)class_7923.field_41178.method_63535(class_2960.method_60655((String)"minecraft", (String)path));
                if (item3 != null && item3 != class_1802.field_8162) {
                    return item3;
                }
            }
            catch (Exception item3) {
                // empty catch block
            }
            try {
                item3 = (class_1792)class_7923.field_41178.method_63535(class_2960.method_60655((String)"minecraft", (String)s));
                if (item3 != null && item3 != class_1802.field_8162) {
                    return item3;
                }
            }
            catch (Exception exception) {
                // empty catch block
            }
            return null;
        }
        return null;
    }

    private boolean c(class_1792 item) {
        if (item != null && item != class_1802.field_8162 && this.mc.field_1724 != null) {
            class_1799 cursor;
            for (int i = 0; i < 36; ++i) {
                class_1799 s = this.mc.field_1724.method_31548().method_5438(i);
                if (s.method_7960() || !s.method_31574(item)) continue;
                return true;
            }
            class_1799 off = this.mc.field_1724.method_6079();
            if (!off.method_7960() && off.method_31574(item)) {
                return true;
            }
            return this.mc.field_1724.field_7512 != null && !(cursor = this.mc.field_1724.field_7512.method_34255()).method_7960() && cursor.method_31574(item);
        }
        return false;
    }

    private boolean vb() {
        if (this.mc.field_1724 == null) {
            return false;
        }
        if (this.r.get() != TargetMode.Item_List) {
            class_1792 deposit = this.c((String)this.hc.get());
            if (deposit != null && deposit != class_1802.field_8162) {
                return this.c(deposit);
            }
            String want = PPTSpawnerOrderSport.m(this.ab());
            if (want != null && !want.isBlank()) {
                for (int i = 0; i < 36; ++i) {
                    class_1799 s = this.mc.field_1724.method_31548().method_5438(i);
                    if (s.method_7960() || !this.c(s, want)) continue;
                    return true;
                }
                class_1799 off = this.mc.field_1724.method_6079();
                return off != null && !off.method_7960() && this.c(off, want);
            }
            return false;
        }
        List list = (List)this.hb.get();
        if (list != null) {
            for (class_1792 it : list) {
                if (it == null || it == class_1802.field_8162 || !this.c(it)) continue;
                return true;
            }
        }
        return false;
    }

    private boolean c(class_1799 stack, String wantNormalized) {
        if (stack != null && !stack.method_7960() && wantNormalized != null && !wantNormalized.isBlank()) {
            try {
                String display = PPTSpawnerOrderSport.m(stack.method_7964().getString());
                if (PPTSpawnerOrderSport.d(display, wantNormalized) || display.contains(wantNormalized)) {
                    return true;
                }
                String vanilla = PPTSpawnerOrderSport.m(stack.method_7909().method_63680().getString());
                if (PPTSpawnerOrderSport.d(vanilla, wantNormalized) || vanilla.contains(wantNormalized)) {
                    return true;
                }
                String path = class_7923.field_41178.method_10221((Object)stack.method_7909()).method_12832().replace('_', ' ');
                if (PPTSpawnerOrderSport.d(PPTSpawnerOrderSport.m(path), wantNormalized)) {
                    return true;
                }
            }
            catch (Throwable throwable) {
                // empty catch block
            }
            return false;
        }
        return false;
    }

    private void h(String reason) {
        if (this.vb()) {
            int count = this.x();
            this.warning(reason + " nh\u01b0ng v\u1eabn c\u00f2n ~" + count + " item order trong t\u00fai \u2014 KH\u00d4NG b\u1eadt Spawner. Ti\u1ebfp t\u1ee5c order.", new Object[0]);
            this.xc = 0;
            this.yc = State.SEND_ORDER;
            this.bb();
        } else if (finalOrderBeforeRespawnRequested) {
            finalOrderBeforeRespawnRequested = false;
            finalOrderBeforeRespawnComplete = true;
            resumeOrderAfterDrop = false;
            nextActivateIsResume = false;
            this.g(reason + " - hoan tat Order lan cuoi truoc respawn, khong bat Drop lai.");
            this.yc = State.DONE;
        } else {
            boolean moreCycles;
            int max = (Integer)this.m.get();
            boolean shouldDropThisPhase = this.g() && (max <= 0 || ++nb <= max);
            resumeOrderAfterDrop = moreCycles = this.g() && (max <= 0 || nb < max);
            this.g(reason + " \u2014 k\u1ebft th\u00fac phase order #" + nb + (String)(max > 0 ? "/" + max : "") + (shouldDropThisPhase ? (moreCycles ? " \u2192 Drop r\u1ed3i Order l\u1ea1i." : " \u2192 Drop l\u1ea7n cu\u1ed1i, h\u1ebft v\u00f2ng.") : " \u2014 d\u1eebng."));
            if (shouldDropThisPhase) {
                this.rc = true;
                this.xb = 0;
                this.l = 0;
                if (this.w()) {
                    this.db();
                }
                this.yc = State.ESC_BEFORE_SPAWNER_DROP;
                this.bb();
            } else {
                this.yc = State.DONE;
            }
        }
    }

    private int x() {
        if (this.mc.field_1724 == null) {
            return 0;
        }
        int total = 0;
        class_1792 deposit = this.p();
        if (deposit != null && deposit != class_1802.field_8162) {
            for (int i = 0; i < 36; ++i) {
                class_1799 s = this.mc.field_1724.method_31548().method_5438(i);
                if (s.method_7960() || !s.method_31574(deposit)) continue;
                total += s.method_7947();
            }
            class_1799 off = this.mc.field_1724.method_6079();
            if (!off.method_7960() && off.method_31574(deposit)) {
                total += off.method_7947();
            }
            return total;
        }
        String want = PPTSpawnerOrderSport.m(this.ab());
        if (want != null && !want.isBlank()) {
            for (int i = 0; i < 36; ++i) {
                class_1799 s = this.mc.field_1724.method_31548().method_5438(i);
                if (s.method_7960() || !this.c(s, want)) continue;
                total += s.method_7947();
            }
            return total;
        }
        return 0;
    }

    public boolean hasOrderItemsForDropResume() {
        return this.vb();
    }

    private void y() {
        if (!this.g()) {
            return;
        }
        if (this.vb()) {
            int count = this.x();
            this.warning("C\u00f2n ~" + count + " item order trong ng\u01b0\u1eddi \u2014 KH\u00d4NG b\u1eaft \u0111\u1ea7u \u0111\u1ebfm respawn. Ti\u1ebfp t\u1ee5c order.", new Object[0]);
            resumeOrderAfterDrop = false;
            return;
        }
        int mins = (Integer)this.respawnWaitMinutes.get();
        this.respawnTicksLeft = mins * 60 * 20;
        this.respawnCounting = true;
        this.info("[SportOrder] H\u1ebft item \u2014 \u0111\u1ebfm respawn " + mins + " ph\u00fat r\u1ed3i g\u1ecdi ppt-cover-drop.", new Object[0]);
    }

    private void tickRespawnCountdown() {
        Module dropMod;
        String cfg;
        if (!this.respawnCounting) {
            return;
        }
        if (this.respawnTicksLeft > 0) {
            if (this.respawnTicksLeft % 1200 == 0) {
                int minsLeft = this.respawnTicksLeft / 1200;
                if (this.mc.field_1724 != null) {
                    this.info("[SportOrder] C\u00f2n " + minsLeft + " ph\u00fat respawn.", new Object[0]);
                }
            }
            --this.respawnTicksLeft;
            return;
        }
        this.respawnCounting = false;
        this.respawnTicksLeft = 0;
        String dropName = "ppt-cover-drop";
        if (this.ec != null && (cfg = (String)this.ec.get()) != null && !cfg.isBlank()) {
            dropName = cfg.trim();
        }
        if ((dropMod = this.b(dropName)) == null) {
            this.warning("[SportOrder] Kh\u00f4ng t\u00ecm th\u1ea5y \"" + dropName + "\" \u2014 kh\u00f4ng g\u1ecdi \u0111\u01b0\u1ee3c Drop.", new Object[0]);
            this.yc = State.DONE;
            return;
        }
        if (dropMod.isActive()) {
            this.g("[SportOrder] " + dropMod.title + " \u0111\u00e3 b\u1eadt s\u1eb5n.");
            this.yc = State.DONE;
            return;
        }
        PPTSpawnerOrderSport.releaseGuiOwner(GUI_OWNER_ORDER);
        dropMod.toggle();
        if (dropMod.isActive()) {
            this.info("[PPTspawner] success", new Object[0]);
            this.g("[SportOrder] \u0110\u00e3 g\u1ecdi " + dropMod.title + " sau " + String.valueOf(this.respawnWaitMinutes.get()) + " ph\u00fat respawn.");
        } else {
            this.warning("[SportOrder] Kh\u00f4ng b\u1eadt \u0111\u01b0\u1ee3c " + dropName + ".", new Object[0]);
        }
        this.yc = State.DONE;
    }

    private Module b(String name) {
        if (Modules.get() == null) {
            return null;
        }
        try {
            Module m = Modules.get().get(name);
            if (m != null) {
                return m;
            }
        }
        catch (Throwable m) {
            // empty catch block
        }
        String key = name.toLowerCase(Locale.ROOT).replace(' ', '-');
        for (Module m : Modules.get().getAll()) {
            if (m == null) continue;
            if (m.name != null && m.name.equalsIgnoreCase(key)) {
                return m;
            }
            if (m.name != null && m.name.equalsIgnoreCase(name)) {
                return m;
            }
            if (m.title == null || !m.title.equalsIgnoreCase(name)) continue;
            return m;
        }
        return null;
    }

    private void b(int slotId, int button, class_1713 type) {
        class_1703 menu;
        if (this.mc.field_1724 != null && this.mc.field_1761 != null && this.isActive() && this.jb() && (menu = this.mc.field_1724.field_7512) != null && slotId >= 0 && slotId < menu.field_7761.size()) {
            this.mc.field_1761.method_2906(menu.field_7763, slotId, button, type, (class_1657)this.mc.field_1724);
        }
    }

    private boolean jb() {
        return PPTSpawnerOrderSport.isGuiOwner(GUI_OWNER_ORDER);
    }

    private boolean w() {
        if (this.mc.field_1724 == null) {
            return false;
        }
        return this.mc.field_1724.field_7512 != this.mc.field_1724.field_7498 ? true : this.mc.field_1755 instanceof class_465;
    }

    private void db() {
        if (this.mc.field_1724 != null && this.jb()) {
            this.mc.field_1724.method_7346();
        }
    }

    private List<String> h(class_1799 stack) {
        String s;
        ArrayList<String> lines = new ArrayList<String>();
        lines.add(stack.method_7964().getString());
        class_9290 lore = (class_9290)stack.method_58694(class_9334.field_49632);
        if (lore != null) {
            for (class_2561 t : lore.comp_2400()) {
                lines.add(t.getString());
            }
            try {
                for (class_2561 t : lore.comp_2401()) {
                    s = t.getString();
                    if (lines.contains(s)) continue;
                    lines.add(s);
                }
            }
            catch (Throwable throwable) {
                // empty catch block
            }
        }
        try {
            for (class_2561 t : stack.method_7950(class_1792.class_9635.method_59528((class_1937)this.mc.field_1687), (class_1657)this.mc.field_1724, (class_1836)class_1836.field_41070)) {
                s = t.getString();
                if (lines.contains(s)) continue;
                lines.add(s);
            }
        }
        catch (Throwable throwable) {
            // empty catch block
        }
        return lines;
    }

    private String b(class_1799 stack) {
        return String.join((CharSequence)" ", this.h(stack));
    }

    private double n(String text) {
        Matcher m = f.matcher(text);
        if (m.find()) {
            String g = m.group(1) != null ? m.group(1) : m.group(2);
            return this.j(g);
        }
        Matcher any = Pattern.compile("([\\d.,]+)\\s*\\$").matcher(text);
        double best = -1.0;
        while (any.find()) {
            double v = this.j(any.group(1));
            if (!(v > best)) continue;
            best = v;
        }
        return best;
    }

    private int b(Pattern p, String text, int def) {
        Matcher m = p.matcher(text);
        return m.find() ? this.i(m.group(1)) : def;
    }

    private int i(String raw) {
        double v = this.j(raw);
        return v < 0.0 ? 0 : (int)Math.round(v);
    }

    private double j(String raw) {
        if (raw == null) {
            return -1.0;
        }
        String s = raw.trim().replace(" ", "").replace("_", "");
        if (s.isEmpty()) {
            return -1.0;
        }
        double mult = 1.0;
        if (s.toLowerCase(Locale.ROOT).endsWith("k")) {
            mult = 1000.0;
            s = s.substring(0, s.length() - 1);
        }
        if (s.isEmpty()) {
            return -1.0;
        }
        try {
            s = PPTSpawnerOrderSport.l(s);
            return Double.parseDouble(s) * mult;
        }
        catch (NumberFormatException var6) {
            return -1.0;
        }
    }

    private static String l(String s) {
        int lastDot = s.lastIndexOf(46);
        int lastComma = s.lastIndexOf(44);
        if (lastDot >= 0 && lastComma >= 0) {
            return lastComma > lastDot ? s.replace(".", "").replace(',', '.') : s.replace(",", "");
        }
        if (lastComma >= 0) {
            long commas = s.chars().filter(c -> c == 44).count();
            int after = s.length() - lastComma - 1;
            return commas <= 1L && after != 3 ? s.replace(',', '.') : s.replace(",", "");
        }
        if (lastDot >= 0) {
            long dots = s.chars().filter(c -> c == 46).count();
            int after = s.length() - lastDot - 1;
            return dots <= 1L && after != 3 ? s : s.replace(".", "");
        }
        return s;
    }

    private String b(double v) {
        return Math.abs(v - Math.rint(v)) < 1.0E-6 ? String.format(Locale.ROOT, "%.0f", v) : String.format(Locale.ROOT, "%.2f", v);
    }

    private void bb() {
        int base = Math.max(1, (Integer)this.e.get());
        int jitter = ThreadLocalRandom.current().nextInt(0, Math.max(2, base / 3 + 1));
        this.vc = base + jitter + ThreadLocalRandom.current().nextInt(0, 4);
    }

    private void v() {
        this.vc = Math.max(0, (Integer)this.o.get());
    }

    private boolean g() {
        return !this.tb && (Boolean)this.rb.get() != false;
    }

    private void fb() {
        resumeOrderAfterDrop = false;
        nextActivateIsResume = false;
        finalOrderBeforeRespawnRequested = false;
        this.rc = false;
        this.xb = 0;
    }

    private boolean f() {
        return "SUCCEEDED".equals(this.b) || "FAILED".equals(this.b) || "CANCELLED".equals(this.b);
    }

    private boolean c(String text, String ... keys) {
        for (String k : keys) {
            if (!text.contains(k.toLowerCase(Locale.ROOT))) continue;
            return true;
        }
        return false;
    }

    private void g(String msg) {
        if (((Boolean)this.oc.get()).booleanValue()) {
            this.info(msg, new Object[0]);
        }
    }

    public String getInfoString() {
        String p = (String)this.vb.get();
        String item = this.ab();
        if (p != null && !p.isBlank()) {
            String var10000 = p.trim();
            return var10000 + "/" + (item.isBlank() ? "?" : item) + (String)(this.cb > 0 ? " x" + this.cb : "");
        }
        if (item == null || item.isBlank()) {
            item = "?";
        }
        return item + (String)(this.cb > 0 ? " x" + this.cb : "");
    }

    public static enum TargetMode {
        Item_List,
        Manual_String;


        private static TargetMode[] b() {
            return new TargetMode[]{Item_List, Manual_String};
        }
    }

    public static enum OrderTargetMode {
        Single_Player,
        Player_List;


        private static OrderTargetMode[] b() {
            return new OrderTargetMode[]{Single_Player, Player_List};
        }
    }

    public static enum PlayerListSource {
        Setting_List,
        Txt_File;


        private static PlayerListSource[] b() {
            return new PlayerListSource[]{Setting_List, Txt_File};
        }
    }

    public static enum PriceSelectMode {
        Highest,
        Lowest,
        Auto_Balanced;


        private static PriceSelectMode[] b() {
            return new PriceSelectMode[]{Highest, Lowest, Auto_Balanced};
        }
    }

    private static enum State {
        SEND_ORDER,
        WAIT_ORDER_LIST,
        SCAN_AND_SELECT,
        WAIT_FILL_GUI,
        DEPOSIT_SHIFT_1,
        DEPOSIT_SHIFT_2,
        ESC_AFTER_DEPOSIT,
        WAIT_CONFIRM_GUI,
        CONFIRM,
        ESC_AFTER_CONFIRM,
        AFTER_CONFIRM,
        ESC_BEFORE_SPAWNER_DROP,
        CLOSE_BEFORE_SPAWNER_DROP,
        DONE;


        private static State[] b() {
            return new State[]{SEND_ORDER, WAIT_ORDER_LIST, SCAN_AND_SELECT, WAIT_FILL_GUI, DEPOSIT_SHIFT_1, DEPOSIT_SHIFT_2, ESC_AFTER_DEPOSIT, WAIT_CONFIRM_GUI, CONFIRM, ESC_AFTER_CONFIRM, AFTER_CONFIRM, ESC_BEFORE_SPAWNER_DROP, CLOSE_BEFORE_SPAWNER_DROP, DONE};
        }
    }

    private static final class OrderEntry {
        int c;
        double g;
        int d;
        int f;
        int b;
        double i;
        String e = "";
        String h = "";

        private OrderEntry() {
        }
    }
}


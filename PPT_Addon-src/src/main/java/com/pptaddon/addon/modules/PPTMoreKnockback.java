/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  meteordevelopment.meteorclient.events.entity.player.AttackEntityEvent
 *  meteordevelopment.meteorclient.settings.BoolSetting$Builder
 *  meteordevelopment.meteorclient.settings.IntSetting$Builder
 *  meteordevelopment.meteorclient.settings.Setting
 *  meteordevelopment.meteorclient.settings.SettingGroup
 *  meteordevelopment.meteorclient.utils.player.PlayerUtils
 *  net.minecraft.class_1294
 *  net.minecraft.class_1297
 *  net.minecraft.class_1309
 *  net.minecraft.class_2246
 *  net.minecraft.class_2596
 *  net.minecraft.class_2848
 *  net.minecraft.class_2848$class_2849
 */
package com.pptaddon.addon.modules;

import com.pptaddon.addon.PPTAddon;
import com.pptaddon.addon.modules.PPTHandler;
import com.pptaddon.addon.modules.PPTModule;
import meteordevelopment.meteorclient.events.entity.player.AttackEntityEvent;
import meteordevelopment.meteorclient.settings.BoolSetting;
import meteordevelopment.meteorclient.settings.IntSetting;
import meteordevelopment.meteorclient.settings.Setting;
import meteordevelopment.meteorclient.settings.SettingGroup;
import meteordevelopment.meteorclient.utils.player.PlayerUtils;
import net.minecraft.class_1294;
import net.minecraft.class_1297;
import net.minecraft.class_1309;
import net.minecraft.class_2246;
import net.minecraft.class_2596;
import net.minecraft.class_2848;

public class PPTMoreKnockback
extends PPTModule {
    private final SettingGroup sgGeneral;
    public final Setting<Boolean> inMove;
    public final Setting<Integer> hurtTime;
    public final Setting<Integer> chance;
    public final Setting<Boolean> skipOnCrit;

    public PPTMoreKnockback() {
        super(PPTAddon.PPT_COMBAT, "more-knockback", "Increases the knockback dealt to enemies (W-Tap). Skidded from ThunderHack.");
        this.sgGeneral = this.settings.getDefaultGroup();
        this.inMove = this.sgGeneral.add((Setting)((BoolSetting.Builder)((BoolSetting.Builder)((BoolSetting.Builder)new BoolSetting.Builder().name("in-move")).description("Apply even if you are not moving.")).defaultValue((Object)true)).build());
        this.hurtTime = this.sgGeneral.add((Setting)((IntSetting.Builder)((IntSetting.Builder)((IntSetting.Builder)new IntSetting.Builder().name("hurt-time")).description("Maximum hurt time of the entity to apply knockback.")).defaultValue((Object)10)).min(0).sliderMax(10).build());
        this.chance = this.sgGeneral.add((Setting)((IntSetting.Builder)((IntSetting.Builder)((IntSetting.Builder)new IntSetting.Builder().name("chance")).description("Chance to apply more knockback.")).defaultValue((Object)100)).min(0).sliderMax(100).build());
        this.skipOnCrit = this.sgGeneral.add((Setting)((BoolSetting.Builder)((BoolSetting.Builder)((BoolSetting.Builder)new BoolSetting.Builder().name("skip-on-crit")).description("Skip applying more knockback if you are performing a critical hit.")).defaultValue((Object)true)).build());
    }

    @PPTHandler
    private void onAttack(AttackEntityEvent event) {
        class_1297 class_12972 = event.entity;
        if (!(class_12972 instanceof class_1309)) {
            return;
        }
        class_1309 livingEntity = (class_1309)class_12972;
        if (!PlayerUtils.isMoving() && !((Boolean)this.inMove.get()).booleanValue()) {
            return;
        }
        if (livingEntity.field_6235 > (Integer)this.hurtTime.get()) {
            return;
        }
        if (Math.random() * 100.0 > (double)((Integer)this.chance.get()).intValue()) {
            return;
        }
        if (((Boolean)this.skipOnCrit.get()).booleanValue() && this.isPerformingCrit()) {
            return;
        }
        if (this.mc.field_1724.method_5624()) {
            this.mc.method_1562().method_52787((class_2596)new class_2848((class_1297)this.mc.field_1724, class_2848.class_2849.field_12985));
        }
        this.mc.method_1562().method_52787((class_2596)new class_2848((class_1297)this.mc.field_1724, class_2848.class_2849.field_12981));
        this.mc.method_1562().method_52787((class_2596)new class_2848((class_1297)this.mc.field_1724, class_2848.class_2849.field_12985));
        this.mc.method_1562().method_52787((class_2596)new class_2848((class_1297)this.mc.field_1724, class_2848.class_2849.field_12981));
        this.mc.field_1724.method_5728(true);
        this.mc.method_1562().method_52787((class_2596)new class_2848((class_1297)this.mc.field_1724, class_2848.class_2849.field_12981));
    }

    private boolean isPerformingCrit() {
        boolean reasonForSkipCrit;
        if (this.mc.field_1724 == null || this.mc.field_1687 == null) {
            return false;
        }
        boolean bl = reasonForSkipCrit = this.mc.field_1724.method_31549().field_7479 || this.mc.field_1724.method_6128() || this.mc.field_1724.method_6059(class_1294.field_5919) || this.mc.field_1687.method_8320(this.mc.field_1724.method_24515()).method_27852(class_2246.field_10343) || this.mc.field_1724.method_5771() || this.mc.field_1724.method_5869();
        if (this.mc.field_1724.method_7261(0.5f) < 0.9f) {
            return false;
        }
        if (!reasonForSkipCrit) {
            return !this.mc.field_1724.method_24828() && this.mc.field_1724.field_6017 > 0.0;
        }
        return false;
    }
}


/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.logging.LogUtils
 *  meteordevelopment.meteorclient.addons.GithubRepo
 *  meteordevelopment.meteorclient.addons.MeteorAddon
 *  meteordevelopment.meteorclient.systems.modules.Category
 *  meteordevelopment.meteorclient.systems.modules.Module
 *  meteordevelopment.meteorclient.systems.modules.Modules
 *  org.slf4j.Logger
 */
package com.pptaddon.addon;

import com.mojang.logging.LogUtils;
import com.pptaddon.addon.modules.GrimCombatCoordinator;
import com.pptaddon.addon.modules.PPTAnchorActivator;
import com.pptaddon.addon.modules.PPTAnchorMacro;
import com.pptaddon.addon.modules.PPTAntiPhase;
import com.pptaddon.addon.modules.PPTAutoBuyTotem;
import com.pptaddon.addon.modules.PPTAutoCrystal;
import com.pptaddon.addon.modules.PPTAutoExp;
import com.pptaddon.addon.modules.PPTAutoInv;
import com.pptaddon.addon.modules.PPTAutoOrder;
import com.pptaddon.addon.modules.PPTAutoReconnect;
import com.pptaddon.addon.modules.PPTAutoTotem;
import com.pptaddon.addon.modules.PPTAutoTotemV2;
import com.pptaddon.addon.modules.PPTBundlePreview;
import com.pptaddon.addon.modules.PPTCrafterSetup;
import com.pptaddon.addon.modules.PPTCrystal;
import com.pptaddon.addon.modules.PPTCrystalLegit;
import com.pptaddon.addon.modules.PPTCrystalOptimazer;
import com.pptaddon.addon.modules.PPTFakePlayerPlusPlus;
import com.pptaddon.addon.modules.PPTFakeScoreboard;
import com.pptaddon.addon.modules.PPTFreezePlayer;
import com.pptaddon.addon.modules.PPTHiddenModules;
import com.pptaddon.addon.modules.PPTHopperSetup;
import com.pptaddon.addon.modules.PPTKeyPearl;
import com.pptaddon.addon.modules.PPTKillAura;
import com.pptaddon.addon.modules.PPTMinecartMacro;
import com.pptaddon.addon.modules.PPTMoreKnockback;
import com.pptaddon.addon.modules.PPTNameProtectV2;
import com.pptaddon.addon.modules.PPTOrder;
import com.pptaddon.addon.modules.PPTOrderDropper;
import com.pptaddon.addon.modules.PPTPhase;
import com.pptaddon.addon.modules.PPTPhaseESP;
import com.pptaddon.addon.modules.PPTPistonPush;
import com.pptaddon.addon.modules.PPTPlayerESP;
import com.pptaddon.addon.modules.PPTSelfTrap;
import com.pptaddon.addon.modules.PPTShieldDisable;
import com.pptaddon.addon.modules.PPTSpawnerOrderSport;
import com.pptaddon.addon.modules.PPTSpeedMinePlusPlus;
import com.pptaddon.addon.modules.PPTTriggerBot;
import com.pptaddon.addon.modules.PPTVelocity;
import meteordevelopment.meteorclient.addons.GithubRepo;
import meteordevelopment.meteorclient.addons.MeteorAddon;
import meteordevelopment.meteorclient.systems.modules.Category;
import meteordevelopment.meteorclient.systems.modules.Module;
import meteordevelopment.meteorclient.systems.modules.Modules;
import org.slf4j.Logger;

public class PPTAddon
extends MeteorAddon {
    public static final Logger LOG = LogUtils.getLogger();
    public static final Category PPT_SPAWNER = new Category("PPT Spawner");
    public static final Category PPT_COMBAT = new Category("PPT Combat");
    public static final Category PPT_ESP = new Category("PPT ESP");

    public void onInitialize() {
        LOG.info("PPT Addon initialized");
        GrimCombatCoordinator.install();
        PPTHiddenModules.install();
        Modules.get().add((Module)new PPTOrder());
        Modules.get().add((Module)new PPTSpawnerOrderSport());
        Modules.get().add((Module)new PPTAnchorActivator());
        Modules.get().add((Module)new PPTAutoCrystal());
        Modules.get().add((Module)new PPTAutoExp());
        Modules.get().add((Module)new PPTAutoTotem());
        Modules.get().add((Module)new PPTAutoTotemV2());
        Modules.get().add((Module)new PPTKillAura());
        Modules.get().add((Module)new PPTCrystal());
        Modules.get().add((Module)new PPTSelfTrap());
        Modules.get().add((Module)new PPTAutoBuyTotem());
        Modules.get().add((Module)new PPTAutoInv());
        Modules.get().add((Module)new PPTPlayerESP());
        Modules.get().add((Module)new PPTAutoReconnect());
        Modules.get().add((Module)new PPTAnchorMacro());
        Modules.get().add((Module)new PPTAutoOrder());
        Modules.get().add((Module)new PPTBundlePreview());
        Modules.get().add((Module)new PPTCrafterSetup());
        Modules.get().add((Module)new PPTCrystalLegit());
        Modules.get().add((Module)new PPTCrystalOptimazer());
        Modules.get().add((Module)new PPTFakePlayerPlusPlus());
        Modules.get().add((Module)new PPTFakeScoreboard());
        Modules.get().add((Module)new PPTFreezePlayer());
        Modules.get().add((Module)new PPTHopperSetup());
        Modules.get().add((Module)new PPTKeyPearl());
        Modules.get().add((Module)new PPTMinecartMacro());
        Modules.get().add((Module)new PPTMoreKnockback());
        Modules.get().add((Module)new PPTNameProtectV2());
        Modules.get().add((Module)new PPTOrderDropper());
        Modules.get().add((Module)new PPTPistonPush());
        Modules.get().add((Module)new PPTShieldDisable());
        Modules.get().add((Module)new PPTSpeedMinePlusPlus());
        Modules.get().add((Module)new PPTTriggerBot());
        Modules.get().add((Module)new PPTVelocity());
        Modules.get().add((Module)new PPTPhase());
        Modules.get().add((Module)new PPTAntiPhase());
        Modules.get().add((Module)new PPTPhaseESP());
    }

    public void onRegisterCategories() {
        Modules.registerCategory((Category)PPT_SPAWNER);
        Modules.registerCategory((Category)PPT_COMBAT);
        Modules.registerCategory((Category)PPT_ESP);
    }

    public String getPackage() {
        return "com.pptaddon.addon";
    }

    public GithubRepo getRepo() {
        return new GithubRepo("pptaddon", "ppt-addon");
    }
}


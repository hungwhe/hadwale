/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  meteordevelopment.meteorclient.MeteorClient
 *  meteordevelopment.meteorclient.events.game.GameJoinedEvent
 *  meteordevelopment.meteorclient.settings.Setting
 *  meteordevelopment.meteorclient.systems.config.Config
 *  meteordevelopment.meteorclient.systems.modules.Module
 *  meteordevelopment.meteorclient.systems.modules.Modules
 *  meteordevelopment.orbit.listeners.IListener
 */
package com.pptaddon.addon.modules;

import com.pptaddon.addon.modules.PPTAnchorMacro;
import com.pptaddon.addon.modules.PPTBundlePreview;
import com.pptaddon.addon.modules.PPTCrystalOptimazer;
import com.pptaddon.addon.modules.PPTMinecartMacro;
import com.pptaddon.addon.modules.PPTOrder;
import com.pptaddon.addon.modules.PPTOrderDropper;
import com.pptaddon.addon.modules.PPTPistonPush;
import com.pptaddon.addon.modules.PPTSpawnerOrderSport;
import java.util.ArrayList;
import meteordevelopment.meteorclient.MeteorClient;
import meteordevelopment.meteorclient.events.game.GameJoinedEvent;
import meteordevelopment.meteorclient.settings.Setting;
import meteordevelopment.meteorclient.systems.config.Config;
import meteordevelopment.meteorclient.systems.modules.Module;
import meteordevelopment.meteorclient.systems.modules.Modules;
import meteordevelopment.orbit.listeners.IListener;

public final class PPTHiddenModules {
    private static final Class<? extends Module>[] TARGETS = new Class[]{PPTOrder.class, PPTSpawnerOrderSport.class, PPTAnchorMacro.class, PPTBundlePreview.class, PPTCrystalOptimazer.class, PPTMinecartMacro.class, PPTOrderDropper.class, PPTPistonPush.class};

    private PPTHiddenModules() {
    }

    public static void install() {
        MeteorClient.EVENT_BUS.subscribe(new IListener(){

            public void call(Object event) {
                PPTHiddenModules.applyHidden();
            }

            public Class<?> getTarget() {
                return GameJoinedEvent.class;
            }

            public int getPriority() {
                return 0;
            }

            public boolean isStatic() {
                return false;
            }
        });
    }

    private static void applyHidden() {
        Setting hiddenModules = Config.get().hiddenModules;
        ArrayList<Module> current = (ArrayList<Module>)hiddenModules.get();
        if (current == null) {
            current = new ArrayList<Module>();
        }
        boolean changed = false;
        for (Class<? extends Module> klass : TARGETS) {
            Module module = Modules.get().get(klass);
            if (module == null || current.contains(module)) continue;
            current.add(module);
            changed = true;
        }
        if (changed) {
            hiddenModules.set(current);
        }
    }
}


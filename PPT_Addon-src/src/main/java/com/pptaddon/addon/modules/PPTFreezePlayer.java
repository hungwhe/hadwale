/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  meteordevelopment.meteorclient.events.world.TickEvent$Pre
 */
package com.pptaddon.addon.modules;

import com.pptaddon.addon.PPTAddon;
import com.pptaddon.addon.modules.PPTHandler;
import com.pptaddon.addon.modules.PPTModule;
import meteordevelopment.meteorclient.events.world.TickEvent;

public final class PPTFreezePlayer
extends PPTModule {
    private double savedX;
    private double savedY;
    private double savedZ;

    public PPTFreezePlayer() {
        super(PPTAddon.PPT_COMBAT, "Freeze", "Freeze player.");
    }

    @Override
    public void onActivate() {
        if (this.mc.field_1724 != null) {
            this.savedX = this.mc.field_1724.method_23317();
            this.savedY = this.mc.field_1724.method_23318();
            this.savedZ = this.mc.field_1724.method_23321();
        }
        super.onActivate();
    }

    @Override
    public void onDeactivate() {
        if (this.mc.field_1724 != null) {
            this.mc.field_1724.method_18800(0.0, 0.0, 0.0);
        }
        super.onDeactivate();
    }

    @PPTHandler
    private void onTick(TickEvent.Pre event) {
        if (this.mc.field_1724 == null) {
            return;
        }
        this.mc.field_1724.method_18800(0.0, 0.0, 0.0);
        this.mc.field_1724.method_5814(this.savedX, this.savedY, this.savedZ);
    }
}


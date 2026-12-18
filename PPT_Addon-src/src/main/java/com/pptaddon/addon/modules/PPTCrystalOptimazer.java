/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  meteordevelopment.meteorclient.events.entity.player.AttackEntityEvent
 *  meteordevelopment.meteorclient.events.world.TickEvent$Post
 *  net.minecraft.class_1297
 *  net.minecraft.class_1297$class_5529
 *  net.minecraft.class_1511
 */
package com.pptaddon.addon.modules;

import com.pptaddon.addon.PPTAddon;
import com.pptaddon.addon.modules.PPTHandler;
import com.pptaddon.addon.modules.PPTModule;
import java.util.HashSet;
import java.util.Set;
import meteordevelopment.meteorclient.events.entity.player.AttackEntityEvent;
import meteordevelopment.meteorclient.events.world.TickEvent;
import net.minecraft.class_1297;
import net.minecraft.class_1511;

public final class PPTCrystalOptimazer
extends PPTModule {
    private final Set<Integer> pendingCrystalIds = new HashSet<Integer>();

    public PPTCrystalOptimazer() {
        super(PPTAddon.PPT_COMBAT, "Crystal Optimazer", "Removes attacked End Crystals client-side without waiting for the server destroy packet.");
    }

    @Override
    public void onDeactivate() {
        this.pendingCrystalIds.clear();
        super.onDeactivate();
    }

    @PPTHandler(priority=100)
    private void onAttack(AttackEntityEvent event) {
        class_1297 class_12972 = event.entity;
        if (class_12972 instanceof class_1511) {
            class_1511 crystal = (class_1511)class_12972;
            this.pendingCrystalIds.add(crystal.method_5628());
        }
    }

    @PPTHandler(priority=-100)
    private void onTick(TickEvent.Post event) {
        if (this.pendingCrystalIds.isEmpty()) {
            return;
        }
        if (this.mc.field_1687 == null) {
            this.pendingCrystalIds.clear();
            return;
        }
        for (int entityId : this.pendingCrystalIds) {
            class_1297 entity = this.mc.field_1687.method_8469(entityId);
            if (!(entity instanceof class_1511) || entity.method_31481()) continue;
            this.mc.field_1687.method_2945(entityId, class_1297.class_5529.field_26998);
        }
        this.pendingCrystalIds.clear();
    }
}


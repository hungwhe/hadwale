/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_2338
 *  net.minecraft.class_2350
 *  net.minecraft.class_3965
 */
package com.pptaddon.addon.modules;

import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_3965;

final class GrimLookGate {
    private long movementEpoch;
    private Target armedTarget;
    private long armedEpoch;

    GrimLookGate() {
    }

    void onMovementPacketsPost() {
        ++this.movementEpoch;
    }

    boolean readyFor(class_3965 hit) {
        if (hit == null) {
            this.invalidate();
            return false;
        }
        return this.readyFor(new BlockTarget(hit.method_17777().method_10062(), hit.method_17780()));
    }

    boolean readyForEntity(int entityId) {
        return this.readyFor(new EntityTarget(entityId));
    }

    void invalidate() {
        this.armedTarget = null;
    }

    private boolean readyFor(Target target) {
        if (!target.equals(this.armedTarget)) {
            this.armedTarget = target;
            this.armedEpoch = this.movementEpoch;
            return false;
        }
        if (this.movementEpoch <= this.armedEpoch) {
            return false;
        }
        this.armedTarget = null;
        return true;
    }

    private record BlockTarget(class_2338 pos, class_2350 side) implements Target
    {
    }

    private static sealed interface Target
    permits BlockTarget, EntityTarget {
    }

    private record EntityTarget(int entityId) implements Target
    {
    }
}


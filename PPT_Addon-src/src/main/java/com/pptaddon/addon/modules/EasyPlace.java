/*
 * Decompiled with CFR 0.152.
 */
package com.pptaddon.addon.modules;

final class EasyPlace {
    private EasyPlace() {
    }

    static ExternalInventoryWindowState requestExternalInventoryWindow(Object owner) {
        return ExternalInventoryWindowState.Unavailable;
    }

    static void releaseExternalInventoryWindow(Object owner) {
    }

    static enum ExternalInventoryWindowState {
        Ready,
        Waiting,
        Unavailable;

    }
}


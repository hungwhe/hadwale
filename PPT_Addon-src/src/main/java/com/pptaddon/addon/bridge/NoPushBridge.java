/*
 * Decompiled with CFR 0.152.
 */
package com.pptaddon.addon.bridge;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.BooleanSupplier;

public final class NoPushBridge {
    private static final Map<Object, BooleanSupplier> SUPPRESSORS = new ConcurrentHashMap<Object, BooleanSupplier>();

    private NoPushBridge() {
    }

    public static void install(Object owner, BooleanSupplier shouldSuppressPush) {
        SUPPRESSORS.put(owner, shouldSuppressPush);
    }

    public static void uninstall(Object owner) {
        SUPPRESSORS.remove(owner);
    }

    public static boolean isSuppressed() {
        for (BooleanSupplier supplier : SUPPRESSORS.values()) {
            try {
                if (!supplier.getAsBoolean()) continue;
                return true;
            }
            catch (Exception exception) {
            }
        }
        return false;
    }
}


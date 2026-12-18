/*
 * Decompiled with CFR 0.152.
 */
package com.pptaddon.addon.bridge;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.BooleanSupplier;

public final class VelocityPlusPlusBridge {
    private static final Map<Object, Handle> HANDLES = new ConcurrentHashMap<Object, Handle>();

    private VelocityPlusPlusBridge() {
    }

    public static void install(Object owner, BooleanSupplier push, BooleanSupplier liquids, BooleanSupplier shouldCancelExplosion, BooleanSupplier shouldScaleVelocity) {
        HANDLES.put(owner, new Handle(push, liquids, shouldCancelExplosion, shouldScaleVelocity));
    }

    public static void uninstall(Object owner) {
        HANDLES.remove(owner);
    }

    public static Handle active() {
        return HANDLES.values().stream().findFirst().orElse(null);
    }

    public record Handle(BooleanSupplier push, BooleanSupplier liquids, BooleanSupplier shouldCancelExplosion, BooleanSupplier shouldScaleVelocity) {
    }
}


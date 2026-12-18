/*
 * Decompiled with CFR 0.152.
 */
package com.pptaddon.addon.bridge;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.UnaryOperator;

public final class NameProtectionBridge {
    private static final Map<Object, UnaryOperator<String>> TRANSFORMERS = new ConcurrentHashMap<Object, UnaryOperator<String>>();

    private NameProtectionBridge() {
    }

    public static void install(Object owner, UnaryOperator<String> transformer) {
        TRANSFORMERS.put(owner, transformer);
    }

    public static void uninstall(Object owner) {
        TRANSFORMERS.remove(owner);
    }

    public static String apply(String text) {
        String result = text;
        for (UnaryOperator<String> transformer : TRANSFORMERS.values()) {
            try {
                result = (String)transformer.apply(result);
            }
            catch (Exception exception) {}
        }
        return result;
    }
}


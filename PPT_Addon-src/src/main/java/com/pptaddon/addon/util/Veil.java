/*
 * Decompiled with CFR 0.152.
 */
package com.pptaddon.addon.util;

import java.nio.charset.StandardCharsets;

public final class Veil {
    private Veil() {
    }

    public static String d(int[] data, int key, int mult) {
        byte[] out = new byte[data.length];
        int k = key;
        for (int i = 0; i < data.length; ++i) {
            out[i] = (byte)(data[i] ^ k & 0xFF);
            k += mult;
        }
        return new String(out, StandardCharsets.UTF_8);
    }
}


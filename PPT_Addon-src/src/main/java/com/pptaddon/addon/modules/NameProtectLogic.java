/*
 * Decompiled with CFR 0.152.
 */
package com.pptaddon.addon.modules;

import java.util.List;
import java.util.Map;

final class NameProtectLogic {
    private NameProtectLogic() {
    }

    static String protect(String text, List<Map.Entry<String, String>> replacements) {
        int i;
        if (text == null || text.isEmpty() || replacements.isEmpty()) {
            return text;
        }
        String protectedText = text;
        for (i = 0; i < replacements.size(); ++i) {
            protectedText = NameProtectLogic.replaceIgnoreCase(protectedText, replacements.get(i).getKey(), NameProtectLogic.placeholder(i));
        }
        for (i = 0; i < replacements.size(); ++i) {
            protectedText = protectedText.replace(NameProtectLogic.placeholder(i), replacements.get(i).getValue());
        }
        return protectedText;
    }

    private static String replaceIgnoreCase(String text, String target, String replacement) {
        if (target.isEmpty() || target.length() > text.length()) {
            return text;
        }
        StringBuilder result = null;
        int copiedUntil = 0;
        int index = 0;
        while (index <= text.length() - target.length()) {
            if (!text.regionMatches(true, index, target, 0, target.length())) {
                ++index;
                continue;
            }
            if (result == null) {
                result = new StringBuilder(text.length());
            }
            result.append(text, copiedUntil, index);
            result.append(replacement);
            copiedUntil = index += target.length();
        }
        if (result == null) {
            return text;
        }
        return result.append(text, copiedUntil, text.length()).toString();
    }

    private static String placeholder(int index) {
        return new String(new char[]{'\u0000', '\ue000', (char)(index >>> 16), (char)index, '\ue001', '\u0000'});
    }
}


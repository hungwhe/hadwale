/*
 * Decompiled with CFR 0.152.
 */
package com.pptaddon.addon.modules;

import java.text.Normalizer;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.function.IntPredicate;
import java.util.regex.Pattern;

final class OrderDropperLogic {
    static final int ITEMS_PER_STACK = 64;
    private static final Pattern OUT_OF_STOCK_PATTERN = Pattern.compile("\\bkhong\\s+co\\s+vat\\s+pham(?:\\s+nao)?\\s+de\\s+nhan\\b");

    private OrderDropperLogic() {
    }

    static boolean isOutOfStockMessage(String message) {
        if (message == null || message.isBlank()) {
            return false;
        }
        String normalized = Normalizer.normalize(message.toLowerCase(Locale.ROOT), Normalizer.Form.NFD).replaceAll("\\p{M}+", "").replace('\u0111', 'd');
        return OUT_OF_STOCK_PATTERN.matcher(normalized).find();
    }

    static BatchTotals totalsForBatch(boolean fortyFiveStacks) {
        long stacks = fortyFiveStacks ? 45L : 1L;
        return new BatchTotals(stacks, stacks * 64L);
    }

    static boolean isWithinDropRadius(double squaredDistance) {
        return squaredDistance <= 4.0;
    }

    static double progressPercent(long current, long target) {
        if (target <= 0L) {
            return 100.0;
        }
        return Math.min(100.0, Math.max(0.0, (double)current * 100.0 / (double)target));
    }

    static int findFirstAvailableSlot(int firstSlot, int lastSlot, Set<Integer> exhaustedSlots, IntPredicate matches) {
        for (int slot = firstSlot; slot <= lastSlot; ++slot) {
            if (exhaustedSlots.contains(slot) || !matches.test(slot)) continue;
            return slot;
        }
        return -1;
    }

    static boolean hasEntityDelta(Map<Integer, Integer> baseline, Map<Integer, Integer> current) {
        for (Map.Entry<Integer, Integer> entry : current.entrySet()) {
            Integer previousCount = baseline.get(entry.getKey());
            if (previousCount != null && entry.getValue() <= previousCount) continue;
            return true;
        }
        return false;
    }

    record BatchTotals(long stacks, long items) {
    }

    static final class ConfirmationGate {
        private boolean awaiting;

        ConfirmationGate() {
        }

        void open() {
            this.awaiting = true;
        }

        void clear() {
            this.awaiting = false;
        }

        boolean confirm(boolean matchingItem, boolean withinRadius) {
            if (!(this.awaiting && matchingItem && withinRadius)) {
                return false;
            }
            this.awaiting = false;
            return true;
        }

        boolean isAwaiting() {
            return this.awaiting;
        }
    }

    static final class TickDelay {
        private int remaining;

        TickDelay() {
        }

        void arm(int ticks) {
            this.remaining = Math.max(0, ticks);
        }

        void clear() {
            this.remaining = 0;
        }

        boolean tick() {
            if (this.remaining <= 0) {
                return true;
            }
            --this.remaining;
            return false;
        }
    }
}


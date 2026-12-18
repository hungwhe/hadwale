/*
 * Decompiled with CFR 0.152.
 */
package com.pptaddon.addon.modules;

import java.text.Normalizer;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

final class AutoOrderLogic {
    private static final Pattern PROGRESS_PATTERN = Pattern.compile("(\\d+)\\s*/\\s*(\\d+)");
    private static final Pattern MONEY_PATTERN = Pattern.compile("(?i)\\$\\s*([0-9]+(?:\\.[0-9]+)?)\\s*([KMB]?)");
    private static final Pattern DELIVERY_PATTERN = Pattern.compile("(?i)ban da giao\\s+(\\d+)\\b.*?nhan duoc\\s*:?\\s*\\+\\s*\\$\\s*([0-9]+(?:\\.[0-9]+)?)\\s*([KMB]?)");

    private AutoOrderLogic() {
    }

    static String commandName(String registryPath) {
        if (registryPath == null) {
            return "";
        }
        int namespaceSeparator = registryPath.indexOf(58);
        String path = namespaceSeparator >= 0 ? registryPath.substring(namespaceSeparator + 1) : registryPath;
        return path.replace('_', ' ').trim();
    }

    static int remaining(List<String> loreLines) {
        if (loreLines == null) {
            return -1;
        }
        for (String line : loreLines) {
            Matcher matcher = PROGRESS_PATTERN.matcher(line);
            if (!matcher.find()) continue;
            try {
                int done = Integer.parseInt(matcher.group(1));
                int total = Integer.parseInt(matcher.group(2));
                return Math.max(0, total - done);
            }
            catch (NumberFormatException ignored) {
                return -1;
            }
        }
        return -1;
    }

    static double pricePerItem(List<String> loreLines) {
        if (loreLines == null) {
            return 0.0;
        }
        for (String line : loreLines) {
            Matcher matcher = MONEY_PATTERN.matcher(line);
            if (!matcher.find()) continue;
            return AutoOrderLogic.compactNumber(matcher.group(1), matcher.group(2));
        }
        return 0.0;
    }

    static int bestSlot(List<Candidate> candidates) {
        int bestSlot = -1;
        double bestPrice = -1.0;
        for (Candidate candidate : candidates) {
            if (candidate.remaining() < 64 || candidate.pricePerItem() <= bestPrice) continue;
            bestSlot = candidate.slot();
            bestPrice = candidate.pricePerItem();
        }
        return bestSlot;
    }

    static Optional<Delivery> parseDelivery(String message) {
        if (message == null || message.isBlank()) {
            return Optional.empty();
        }
        String normalized = Normalizer.normalize(message, Normalizer.Form.NFD).replaceAll("\\p{M}+", "").replace('\u0110', 'D').replace('\u0111', 'd').toLowerCase(Locale.ROOT);
        Matcher matcher = DELIVERY_PATTERN.matcher(normalized);
        if (!matcher.find()) {
            return Optional.empty();
        }
        try {
            int items = Integer.parseInt(matcher.group(1));
            double money = AutoOrderLogic.compactNumber(matcher.group(2), matcher.group(3));
            return Optional.of(new Delivery(items, money));
        }
        catch (NumberFormatException ignored) {
            return Optional.empty();
        }
    }

    static double compactNumber(String number, String suffix) {
        double value = Double.parseDouble(number);
        return switch (suffix == null ? "" : suffix.toUpperCase(Locale.ROOT)) {
            case "K" -> value * 1000.0;
            case "M" -> value * 1000000.0;
            case "B" -> value * 1.0E9;
            default -> value;
        };
    }

    record Candidate(int slot, int remaining, double pricePerItem) {
    }

    record Delivery(int items, double money) {
    }

    static final class ConfirmedTransfer {
        private final Map<Integer, Integer> beforeBySlot;
        private final Map<Integer, Integer> countedBySlot = new HashMap<Integer, Integer>();
        private final Set<Integer> observedSlots = new HashSet<Integer>();

        ConfirmedTransfer(Map<Integer, Integer> beforeBySlot) {
            this.beforeBySlot = new HashMap<Integer, Integer>(beforeBySlot);
        }

        int reconcileSlot(int slot, int currentCount) {
            Integer before = this.beforeBySlot.get(slot);
            if (before == null) {
                return 0;
            }
            this.observedSlots.add(slot);
            int confirmedDecrease = Math.max(0, Math.min(before, before - Math.max(0, currentCount)));
            int counted = this.countedBySlot.getOrDefault(slot, 0);
            if (confirmedDecrease <= counted) {
                return 0;
            }
            this.countedBySlot.put(slot, confirmedDecrease);
            return confirmedDecrease - counted;
        }

        int reconcileAll(Map<Integer, Integer> currentBySlot) {
            int confirmed = 0;
            for (int slot : this.beforeBySlot.keySet()) {
                confirmed += this.reconcileSlot(slot, currentBySlot.getOrDefault(slot, 0));
            }
            return confirmed;
        }

        boolean hasSlot(int slot) {
            return this.beforeBySlot.containsKey(slot);
        }

        Set<Integer> slots() {
            return Set.copyOf(this.beforeBySlot.keySet());
        }

        boolean allObserved() {
            return this.observedSlots.containsAll(this.beforeBySlot.keySet());
        }
    }

    static final class MinuteSchedule {
        private long nextAtMs;

        MinuteSchedule() {
        }

        void reset(long nowMs, int minutes) {
            this.nextAtMs = nowMs + (long)Math.max(1, minutes) * 60000L;
        }

        boolean takeIfDue(long nowMs, int minutes) {
            if (this.nextAtMs <= 0L) {
                this.reset(nowMs, minutes);
            }
            if (nowMs < this.nextAtMs) {
                return false;
            }
            this.reset(nowMs, minutes);
            return true;
        }
    }

    static final class StackCounter {
        private long stacks;
        private int remainder;

        StackCounter() {
        }

        void addConfirmedItems(int items) {
            if (items <= 0) {
                return;
            }
            long combined = (long)this.remainder + (long)items;
            this.stacks += combined / 64L;
            this.remainder = (int)(combined % 64L);
        }

        long stacks() {
            return this.stacks;
        }

        int remainder() {
            return this.remainder;
        }

        void reset() {
            this.stacks = 0L;
            this.remainder = 0;
        }
    }
}


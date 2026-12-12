package com.deadx.sscquickpractice.engine;

import com.deadx.sscquickpractice.util.AnswerChecker;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;

public final class OptionGenerator {

    private OptionGenerator() {
    }

    public static List<String> build(String correct, Collection<String> candidates) {
        LinkedHashSet<String> unique = new LinkedHashSet<>();
        addUnique(unique, correct);

        List<String> pool = new ArrayList<>(candidates);
        Collections.shuffle(pool);
        for (String candidate : pool) {
            if (unique.size() >= 4) {
                break;
            }
            addUnique(unique, candidate);
        }

        addFallbacks(unique, correct);

        List<String> options = new ArrayList<>(unique);
        Collections.shuffle(options);
        return options;
    }

    private static void addUnique(LinkedHashSet<String> values, String candidate) {
        if (candidate == null) {
            return;
        }
        String trimmed = candidate.trim();
        if (trimmed.isEmpty()) {
            return;
        }
        for (String existing : values) {
            if (existing.equalsIgnoreCase(trimmed)) {
                return;
            }
        }
        values.add(trimmed);
    }

    private static void addFallbacks(LinkedHashSet<String> options, String correct) {
        if (correct != null && correct.contains("/")) {
            String clean = correct.trim();
            if (clean.matches("^1/\\d+$")) {
                try {
                    int den = Integer.parseInt(clean.substring(2));
                    int[] offsets = {1, -1, 2, -2, 3, -3, 4, -4, 5, -5};
                    for (int off : offsets) {
                        if (options.size() >= 4) {
                            return;
                        }
                        int nextDen = den + off;
                        if (nextDen >= 1 && nextDen <= 20) {
                            addUnique(options, "1/" + nextDen);
                        }
                    }
                    for (int d = 1; d <= 20; d++) {
                        if (options.size() >= 4) {
                            return;
                        }
                        if (d != den) {
                            addUnique(options, "1/" + d);
                        }
                    }
                    return;
                } catch (NumberFormatException ignored) {
                }
            }
        }

        Double numeric = AnswerChecker.parseNumber(correct);
        if (numeric != null) {
            int[] offsets = {1, -1, 2, -2, 3, -3, 4, -4, 5, -5, 10, -10};
            for (int offset : offsets) {
                if (options.size() >= 4) {
                    return;
                }
                addUnique(options, formatNumber(numeric + offset));
            }
            int step = 7;
            while (options.size() < 4) {
                addUnique(options, formatNumber(numeric + step));
                step += 7;
            }
            return;
        }

        String[] generic = {"None of these", "Cannot be determined", "All of the above"};
        for (String fallback : generic) {
            if (options.size() >= 4) {
                return;
            }
            addUnique(options, fallback);
        }
    }

    private static String formatNumber(double value) {
        if (Math.abs(value - Math.rint(value)) < 0.0001) {
            return String.valueOf((long) Math.rint(value));
        }
        String text = String.format(Locale.ROOT, "%.3f", value);
        text = text.replaceAll("0+$", "");
        text = text.replaceAll("\\.$", "");
        return text;
    }
}

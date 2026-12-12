package com.deadx.sscquickpractice.util;

import java.util.Locale;

public final class AnswerChecker {

    private AnswerChecker() {
    }

    public static String normalize(String value) {
        if (value == null) {
            return "";
        }
        return value.trim()
                .toLowerCase(Locale.ROOT)
                .replace("...", "")
                .replace("…", "")
                .replace("%", "")
                .replace(",", "")
                .replace(" ", "");
    }

    public static boolean textEquals(String input, String expected) {
        return !normalize(input).isEmpty() && normalize(input).equals(normalize(expected));
    }

    public static Double parseNumber(String value) {
        if (value == null) {
            return null;
        }
        String text = value.trim()
                .replace("%", "")
                .replace(",", "")
                .replace("+", "")
                .replace("...", "")
                .replace("…", "")
                .trim();
        if (text.isEmpty()) {
            return null;
        }

        // Map common vulgar fractions to " whole numerator/denominator"
        text = text.replace("⅓", " 1/3")
                .replace("⅔", " 2/3")
                .replace("½", " 1/2")
                .replace("¼", " 1/4")
                .replace("¾", " 3/4")
                .replace("⅕", " 1/5")
                .replace("⅙", " 1/6")
                .replace("⅐", " 1/7")
                .replace("⅛", " 1/8")
                .replace("⅑", " 1/9")
                .trim();

        try {
            // Check for mixed fraction like "33 1/3" or "14 2/7"
            if (text.contains(" ") && text.contains("/")) {
                String[] spaceParts = text.split("\\s+");
                if (spaceParts.length == 2 && spaceParts[1].contains("/")) {
                    double whole = Double.parseDouble(spaceParts[0]);
                    String[] fracParts = spaceParts[1].split("/");
                    if (fracParts.length == 2) {
                        double num = Double.parseDouble(fracParts[0]);
                        double den = Double.parseDouble(fracParts[1]);
                        if (den != 0) {
                            return whole + (num / den);
                        }
                    }
                }
            }

            if (text.contains("/")) {
                String[] parts = text.split("/");
                if (parts.length != 2) {
                    return null;
                }
                double numerator = Double.parseDouble(parts[0].trim());
                double denominator = Double.parseDouble(parts[1].trim());
                if (denominator == 0) {
                    return null;
                }
                return numerator / denominator;
            }

            return Double.parseDouble(text.replace(" ", ""));
        } catch (NumberFormatException exception) {
            return null;
        }
    }

    public static boolean numericEquals(String input, String expected) {
        Double left = parseNumber(input);
        Double right = parseNumber(expected);
        if (left == null || right == null) {
            return false;
        }
        return numericValuesEqual(left, right);
    }

    public static boolean numericEquals(String input, double expected) {
        Double left = parseNumber(input);
        if (left == null) {
            return false;
        }
        return numericValuesEqual(left, expected);
    }

    public static boolean numericEquals(String input, double expected, double tolerance) {
        Double left = parseNumber(input);
        if (left == null) {
            return false;
        }
        return Math.abs(left - expected) <= tolerance;
    }

    private static boolean numericValuesEqual(double left, double right) {
        double tolerance = Math.abs(right) < 1.0
                ? Math.max(0.0005, Math.abs(right) * 0.002)
                : Math.max(0.015, Math.abs(right) * 0.002);
        return Math.abs(left - right) <= tolerance;
    }
}

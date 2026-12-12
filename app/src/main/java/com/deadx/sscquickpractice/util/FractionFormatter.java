package com.deadx.sscquickpractice.util;

import android.text.Spannable;
import android.text.SpannableStringBuilder;

import com.deadx.sscquickpractice.ui.view.FractionSpan;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Utility to parse and format mathematical fractions and mixed numbers into
 * visually stacked SpannableStrings with a horizontal vinculum.
 */
public final class FractionFormatter {

    // Matches mixed fractions like "4 1/2", "14 2/7" as well as unit/simple fractions like "1/3", "1/20"
    private static final Pattern FRACTION_PATTERN = Pattern.compile(
            "\\b(?:(\\d{1,3})\\s+)?(\\d{1,3})/(\\d{1,3})\\b"
    );

    private FractionFormatter() {
    }

    /**
     * Formats any occurrences of fractions or mixed numbers in the text into visual stacked fractions.
     *
     * @param text Original text (e.g. "What is 1/13 as a percentage?" or "14 2/7% (14.29%)")
     * @return Spannable containing FractionSpan objects for visual rendering
     */
    public static CharSequence format(CharSequence text) {
        return format(text, 1.0f, 0.62f);
    }

    /**
     * Formats fractions with a custom scaling factor.
     */
    public static CharSequence format(CharSequence text, float scale) {
        return format(text, scale, 0.62f);
    }

    /**
     * Formats fractions with a custom scaling factor and numerator/denominator ratio.
     */
    public static CharSequence format(CharSequence text, float scale, float subRatio) {
        if (text == null || text.length() == 0) {
            return text;
        }

        String str = text.toString();
        Matcher matcher = FRACTION_PATTERN.matcher(str);
        if (!matcher.find()) {
            return text;
        }

        SpannableStringBuilder builder = new SpannableStringBuilder(text);
        // Reset matcher to find all occurrences
        matcher.reset();
        while (matcher.find()) {
            String whole = matcher.group(1);
            String numerator = matcher.group(2);
            String denominator = matcher.group(3);

            // Avoid division by zero
            if ("0".equals(denominator)) {
                continue;
            }

            int start = matcher.start();
            int end = matcher.end();

            FractionSpan span = new FractionSpan(whole, numerator, denominator, scale, subRatio);
            builder.setSpan(span, start, end, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
        }

        return builder;
    }
}

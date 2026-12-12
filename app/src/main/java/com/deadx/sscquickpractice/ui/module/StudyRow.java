package com.deadx.sscquickpractice.ui.module;

import androidx.annotation.Nullable;

public class StudyRow {
    @Nullable
    public final String fraction;      // e.g. "1/7" (if non-null, rendered via FractionView)
    @Nullable
    public final String primaryText;   // e.g. "M", "17²" (if fraction is null)
    public final String secondaryText; // e.g. "14 2/7% (14.29%)"
    public final String detailText;    // e.g. "Decimal: 0.14285..."
    public final String badge;         // e.g. "#7"

    public StudyRow(@Nullable String fraction, @Nullable String primaryText,
                    String secondaryText, String detailText, String badge) {
        this.fraction = fraction;
        this.primaryText = primaryText;
        this.secondaryText = secondaryText;
        this.detailText = detailText;
        this.badge = badge;
    }
}

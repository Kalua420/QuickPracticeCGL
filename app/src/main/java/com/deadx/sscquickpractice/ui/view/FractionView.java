package com.deadx.sscquickpractice.ui.view;

import android.content.Context;
import android.content.res.TypedArray;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.text.TextPaint;
import android.util.AttributeSet;
import android.util.TypedValue;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.google.android.material.color.MaterialColors;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Dedicated visual view for rendering fractions and mixed numbers with a bold horizontal
 * vinculum line and vertically stacked numerator & denominator.
 * Sized and styled for hero flashcard presentations.
 */
public class FractionView extends View {

    private static final Pattern PATTERN = Pattern.compile(
            "^(?:(\\d{1,3})\\s+)?(\\d{1,3})/(\\d{1,3})(\\s*%.*)?$"
    );

    private String whole = null;
    private String numerator = "1";
    private String denominator = "2";
    private String suffix = null;

    private final TextPaint mainTextPaint = new TextPaint(Paint.ANTI_ALIAS_FLAG);
    private final TextPaint subTextPaint = new TextPaint(Paint.ANTI_ALIAS_FLAG);
    private final Paint linePaint = new Paint(Paint.ANTI_ALIAS_FLAG);

    private float baseTextSize;
    private boolean hasCustomColor;

    public FractionView(Context context) {
        this(context, null);
    }

    public FractionView(Context context, @Nullable AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public FractionView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init(context);
    }

    private void init(Context context) {
        baseTextSize = TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_SP, 56, context.getResources().getDisplayMetrics());

        int defaultColor = MaterialColors.getColor(this,
                com.google.android.material.R.attr.colorOnSurface, 0xFF111827);

        mainTextPaint.setColor(defaultColor);
        mainTextPaint.setTextSize(baseTextSize);
        mainTextPaint.setTypeface(Typeface.create("sans-serif-black", Typeface.BOLD));

        subTextPaint.setColor(defaultColor);
        subTextPaint.setTextSize(baseTextSize * 0.70f);
        subTextPaint.setTypeface(Typeface.create("sans-serif-black", Typeface.BOLD));

        linePaint.setColor(defaultColor);
        linePaint.setStyle(Paint.Style.STROKE);
        linePaint.setStrokeCap(Paint.Cap.ROUND);
        linePaint.setStrokeWidth(TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, 4.5f, context.getResources().getDisplayMetrics()));
    }

    public void setFromText(String text) {
        if (text == null || text.trim().isEmpty()) {
            return;
        }
        String clean = text.trim();
        Matcher matcher = PATTERN.matcher(clean);
        if (matcher.matches()) {
            whole = matcher.group(1);
            numerator = matcher.group(2);
            denominator = matcher.group(3);
            suffix = matcher.group(4);
        } else if (clean.contains("/")) {
            String[] parts = clean.split("/");
            if (parts.length == 2) {
                whole = null;
                numerator = parts[0].replaceAll("[^0-9]", "");
                denominator = parts[1].replaceAll("[^0-9]", "");
                suffix = null;
            }
        }
        requestLayout();
        invalidate();
    }

    public void setFraction(@Nullable String whole, @NonNull String numerator,
                            @NonNull String denominator, @Nullable String suffix) {
        this.whole = whole;
        this.numerator = numerator;
        this.denominator = denominator;
        this.suffix = suffix;
        requestLayout();
        invalidate();
    }

    public void setTextSizeSp(float sp) {
        baseTextSize = TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_SP, sp, getResources().getDisplayMetrics());
        mainTextPaint.setTextSize(baseTextSize);
        subTextPaint.setTextSize(baseTextSize * 0.70f);
        linePaint.setStrokeWidth(Math.max(3f, baseTextSize * 0.08f));
        requestLayout();
        invalidate();
    }

    public void setTextColor(int color) {
        hasCustomColor = true;
        mainTextPaint.setColor(color);
        subTextPaint.setColor(color);
        linePaint.setColor(color);
        invalidate();
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        if (!hasCustomColor) {
            int color = MaterialColors.getColor(this,
                    com.google.android.material.R.attr.colorOnSurface, 0xFF111827);
            mainTextPaint.setColor(color);
            subTextPaint.setColor(color);
            linePaint.setColor(color);
        }

        float subRatio = (whole != null) ? 0.65f : 0.85f;
        subTextPaint.setTextSize(baseTextSize * subRatio);
        linePaint.setStrokeWidth(Math.max(3.5f, baseTextSize * (whole != null ? 0.07f : 0.09f)));

        float wholeWidth = (whole != null) ? mainTextPaint.measureText(whole) : 0;
        float wholeSpace = (whole != null) ? baseTextSize * 0.22f : 0;

        float numW = subTextPaint.measureText(numerator);
        float denW = subTextPaint.measureText(denominator);
        float fracW = Math.max(numW, denW) + (baseTextSize * 0.38f);

        float suffixW = (suffix != null && !suffix.isEmpty()) ? mainTextPaint.measureText(suffix) : 0;
        float suffixSpace = (suffixW > 0) ? baseTextSize * 0.12f : 0;

        int totalWidth = (int) Math.ceil(wholeWidth + wholeSpace + fracW + suffixSpace + suffixW
                + getPaddingLeft() + getPaddingRight());
        int totalHeight = (int) Math.ceil((baseTextSize * (whole != null ? 2.1f : 2.3f))
                + getPaddingTop() + getPaddingBottom());

        setMeasuredDimension(
                resolveSize(totalWidth, widthMeasureSpec),
                resolveSize(totalHeight, heightMeasureSpec)
        );
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        int availWidth = getWidth() - getPaddingLeft() - getPaddingRight();
        int availHeight = getHeight() - getPaddingTop() - getPaddingBottom();

        float subRatio = (whole != null) ? 0.65f : 0.85f;
        subTextPaint.setTextSize(baseTextSize * subRatio);
        linePaint.setStrokeWidth(Math.max(3.5f, baseTextSize * (whole != null ? 0.07f : 0.09f)));

        float wholeWidth = (whole != null) ? mainTextPaint.measureText(whole) : 0;
        float wholeSpace = (whole != null) ? baseTextSize * 0.22f : 0;

        float numW = subTextPaint.measureText(numerator);
        float denW = subTextPaint.measureText(denominator);
        float fracW = Math.max(numW, denW) + (baseTextSize * 0.38f);

        float suffixW = (suffix != null && !suffix.isEmpty()) ? mainTextPaint.measureText(suffix) : 0;
        float suffixSpace = (suffixW > 0) ? baseTextSize * 0.12f : 0;

        float contentWidth = wholeWidth + wholeSpace + fracW + suffixSpace + suffixW;
        float startX = getPaddingLeft() + Math.max(0, (availWidth - contentWidth) / 2f);
        float centerY = getPaddingTop() + (availHeight / 2f);

        // 1. Draw whole number if present
        if (whole != null) {
            Paint.FontMetrics mainFm = mainTextPaint.getFontMetrics();
            float wholeBaseline = centerY - ((mainFm.descent + mainFm.ascent) / 2f);
            canvas.drawText(whole, startX, wholeBaseline, mainTextPaint);
            startX += wholeWidth + wholeSpace;
        }

        // 2. Draw horizontal fraction bar (vinculum)
        float lineY = centerY;
        float linePadding = baseTextSize * 0.04f;
        canvas.drawLine(startX + linePadding, lineY, startX + fracW - linePadding, lineY, linePaint);

        // 3. Draw numerator above the line
        Paint.FontMetrics subFm = subTextPaint.getFontMetrics();
        float numX = startX + (fracW - numW) / 2f;
        float gap = Math.max(4f, baseTextSize * 0.08f);
        float numY = lineY - gap - subFm.descent;
        canvas.drawText(numerator, numX, numY, subTextPaint);

        // 4. Draw denominator below the line
        float denX = startX + (fracW - denW) / 2f;
        float denY = lineY + gap - subFm.ascent;
        canvas.drawText(denominator, denX, denY, subTextPaint);
        startX += fracW;

        // 5. Draw suffix if present (e.g. "%")
        if (suffix != null && !suffix.isEmpty()) {
            startX += suffixSpace;
            Paint.FontMetrics mainFm = mainTextPaint.getFontMetrics();
            float suffixBaseline = centerY - ((mainFm.descent + mainFm.ascent) / 2f);
            canvas.drawText(suffix, startX, suffixBaseline, mainTextPaint);
        }
    }
}

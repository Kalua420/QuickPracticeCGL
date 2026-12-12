package com.deadx.sscquickpractice.ui.view;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.text.TextPaint;
import android.text.style.ReplacementSpan;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

/**
 * Custom ReplacementSpan that renders fractions and mixed numbers in standard
 * mathematical typography (horizontal bar/vinculum with vertically stacked numerator and denominator).
 * Example: "1/3" -> stacked 1 over 3 with horizontal line
 *          "4 1/2" -> whole number 4, followed by stacked 1 over 2
 */
public class FractionSpan extends ReplacementSpan {

    private static final float DEFAULT_SUB_RATIO = 0.62f;

    private final String whole;
    private final String numerator;
    private final String denominator;
    private final float scale;
    private final float subRatio;

    public FractionSpan(String whole, String numerator, String denominator) {
        this(whole, numerator, denominator, 1.0f, DEFAULT_SUB_RATIO);
    }

    public FractionSpan(String whole, String numerator, String denominator, float scale) {
        this(whole, numerator, denominator, scale, DEFAULT_SUB_RATIO);
    }

    public FractionSpan(String whole, String numerator, String denominator, float scale, float subRatio) {
        this.whole = (whole != null && !whole.trim().isEmpty()) ? whole.trim() : null;
        this.numerator = (numerator != null) ? numerator.trim() : "1";
        this.denominator = (denominator != null) ? denominator.trim() : "1";
        this.scale = Math.max(0.5f, scale);
        this.subRatio = Math.max(0.45f, Math.min(1.0f, subRatio));
    }

    @Override
    public int getSize(@NonNull Paint paint, CharSequence text, int start, int end,
                       @Nullable Paint.FontMetricsInt fm) {
        float baseTextSize = paint.getTextSize() * scale;
        float subTextSize = baseTextSize * subRatio;

        TextPaint subPaint = new TextPaint(paint);
        subPaint.setTextSize(subTextSize);

        float numWidth = subPaint.measureText(numerator);
        float denWidth = subPaint.measureText(denominator);
        float fracWidth = Math.max(numWidth, denWidth) + (baseTextSize * 0.22f);

        float wholeWidth = 0;
        float space = 0;
        if (whole != null) {
            TextPaint wholePaint = new TextPaint(paint);
            wholePaint.setTextSize(baseTextSize);
            wholeWidth = wholePaint.measureText(whole);
            space = baseTextSize * 0.16f;
        }

        if (fm != null) {
            Paint.FontMetrics origFm = paint.getFontMetrics();
            float heightFactor = subRatio / DEFAULT_SUB_RATIO;
            int extraAscent = (int) (baseTextSize * 0.38f * heightFactor);
            int extraDescent = (int) (baseTextSize * 0.26f * heightFactor);
            fm.ascent = (int) Math.min(fm.ascent, origFm.ascent - extraAscent);
            fm.top = Math.min(fm.top, fm.ascent);
            fm.descent = (int) Math.max(fm.descent, origFm.descent + extraDescent);
            fm.bottom = Math.max(fm.bottom, fm.descent);
        }

        return (int) Math.ceil(wholeWidth + space + fracWidth + (baseTextSize * 0.08f));
    }

    @Override
    public void draw(@NonNull Canvas canvas, CharSequence text, int start, int end,
                     float x, int top, int y, int bottom, @NonNull Paint paint) {
        float baseTextSize = paint.getTextSize() * scale;
        float subTextSize = baseTextSize * subRatio;

        TextPaint mainPaint = new TextPaint(paint);
        mainPaint.setTextSize(baseTextSize);

        TextPaint subPaint = new TextPaint(paint);
        subPaint.setTextSize(subTextSize);

        float wholeWidth = 0;
        float space = 0;
        if (whole != null) {
            wholeWidth = mainPaint.measureText(whole);
            space = baseTextSize * 0.16f;
            canvas.drawText(whole, x, y, mainPaint);
        }

        float fracStartX = x + (whole != null ? wholeWidth + space : 0);
        float numWidth = subPaint.measureText(numerator);
        float denWidth = subPaint.measureText(denominator);
        float fracWidth = Math.max(numWidth, denWidth) + (baseTextSize * 0.22f);

        // Center line (vinculum) vertically aligned with the middle of the cap/number height
        Paint.FontMetrics fm = mainPaint.getFontMetrics();
        float capHeight = -fm.ascent * 0.72f;
        float midY = y - (capHeight / 2f);

        // Draw horizontal fraction line
        Paint linePaint = new Paint(paint);
        linePaint.setStyle(Paint.Style.STROKE);
        float strokeWidth = Math.max(2.5f, baseTextSize * 0.065f);
        linePaint.setStrokeWidth(strokeWidth);
        linePaint.setStrokeCap(Paint.Cap.ROUND);

        float linePadding = baseTextSize * 0.03f;
        canvas.drawLine(fracStartX + linePadding, midY,
                fracStartX + fracWidth - linePadding, midY, linePaint);

        // Numerator sits above midY
        Paint.FontMetrics subFm = subPaint.getFontMetrics();
        float margin = Math.max(3f, baseTextSize * 0.08f);
        float numX = fracStartX + (fracWidth - numWidth) / 2f;
        float numY = midY - margin - subFm.descent;
        canvas.drawText(numerator, numX, numY, subPaint);

        // Denominator sits below midY
        float denX = fracStartX + (fracWidth - denWidth) / 2f;
        float denY = midY + margin - subFm.ascent;
        canvas.drawText(denominator, denX, denY, subPaint);
    }
}

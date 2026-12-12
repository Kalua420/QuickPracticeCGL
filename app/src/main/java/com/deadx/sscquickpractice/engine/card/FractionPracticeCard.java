package com.deadx.sscquickpractice.engine.card;

import com.deadx.sscquickpractice.data.model.FractionCard;
import com.deadx.sscquickpractice.engine.OptionGenerator;
import com.deadx.sscquickpractice.engine.PracticeCard;
import com.deadx.sscquickpractice.util.AnswerChecker;
import com.deadx.sscquickpractice.util.Modules;

import java.util.ArrayList;
import java.util.List;

public class FractionPracticeCard implements PracticeCard {

    public enum Task {
        GENERAL, DECIMAL, PERCENT, REVERSE
    }

    private final FractionCard card;
    private final Task task;

    public FractionPracticeCard(FractionCard card, Task task) {
        this.card = card;
        this.task = task;
    }

    private String fractionText() {
        return card.numerator + "/" + card.denominator;
    }

    private double value() {
        return (double) card.numerator / card.denominator;
    }

    @Override
    public String getModule() {
        return Modules.FRACTION;
    }

    @Override
    public String getCardKey() {
        return "fraction:" + card.numerator + "/" + card.denominator;
    }

    @Override
    public String getTaskLabel() {
        switch (task) {
            case DECIMAL:
                return "Fraction to decimal";
            case PERCENT:
                return "Fraction to percentage";
            case REVERSE:
                return "Percentage to fraction";
            default:
                return "Fraction";
        }
    }

    @Override
    public String getFrontTitle() {
        return fractionText();
    }

    @Override
    public String getFrontSubtitle() {
        return "Recall the decimal and percentage";
    }

    @Override
    public String getQuestion() {
        switch (task) {
            case DECIMAL:
                return "What is " + fractionText() + " as a decimal?";
            case PERCENT:
                return "What is " + fractionText() + " as a percentage?";
            case REVERSE:
                return "Which fraction equals " + card.percentageDisplay + "?";
            default:
                return fractionText() + " — recall decimal and percentage";
        }
    }

    @Override
    public String getAnswerText() {
        switch (task) {
            case PERCENT:
                return card.percentageDisplay;
            case REVERSE:
                return fractionText();
            default:
                return card.decimalDisplay;
        }
    }

    @Override
    public String getHint() {
        if (card.hint != null && !card.hint.isEmpty()) {
            return card.hint;
        }
        switch (task) {
            case PERCENT:
                return "1/" + card.denominator + " = " + card.percentageDisplay;
            case DECIMAL:
                return "Divide 1 by " + card.denominator + ".";
            case REVERSE:
                return fractionText() + " = " + card.decimalDisplay + " = "
                        + card.percentageDisplay;
            default:
                return "Memorise unit fractions 1/1 to 1/20.";
        }
    }

    @Override
    public List<String> getDetailLines() {
        List<String> lines = new ArrayList<>();
        lines.add("Fraction: " + fractionText());
        lines.add("Percentage: " + card.percentageDisplay);
        lines.add("Decimal: " + card.decimalDisplay);
        if (card.repeating) {
            lines.add("Repeating decimal pattern");
        }
        if (card.hint != null && !card.hint.isEmpty()) {
            lines.add("Tip: " + card.hint);
        }
        return lines;
    }

    @Override
    public boolean isCorrect(String input) {
        switch (task) {
            case DECIMAL:
                return AnswerChecker.numericEquals(input, value())
                        || AnswerChecker.textEquals(input, card.decimalDisplay);
            case PERCENT:
                if (AnswerChecker.numericEquals(input, value() * 100)
                        || AnswerChecker.textEquals(input, card.percentageDisplay)) {
                    return true;
                }
                if (card.percentageDisplay != null && card.percentageDisplay.contains("(")) {
                    String primary = card.percentageDisplay.substring(0, card.percentageDisplay.indexOf('(')).trim();
                    String secondary = card.percentageDisplay.substring(card.percentageDisplay.indexOf('(') + 1)
                            .replace(")", "").trim();
                    if (AnswerChecker.textEquals(input, primary)
                            || AnswerChecker.textEquals(input, secondary)
                            || AnswerChecker.numericEquals(input, primary)
                            || AnswerChecker.numericEquals(input, secondary)) {
                        return true;
                    }
                }
                return false;
            case REVERSE:
                return AnswerChecker.textEquals(input, fractionText())
                        || AnswerChecker.numericEquals(input, value(), 1e-4);
            default:
                return AnswerChecker.textEquals(input, card.decimalDisplay);
        }
    }

    @Override
    public boolean isNumericInput() {
        return task != Task.REVERSE;
    }

    @Override
    public List<String> generateOptions(List<PracticeCard> pool) {
        List<String> candidates = new ArrayList<>();
        for (PracticeCard other : pool) {
            if (other != this && other.getTaskLabel().equals(getTaskLabel())) {
                candidates.add(other.getAnswerText());
            }
        }
        return OptionGenerator.build(getAnswerText(), candidates);
    }
}

package com.deadx.sscquickpractice.engine.card;

import com.deadx.sscquickpractice.engine.OptionGenerator;
import com.deadx.sscquickpractice.engine.PracticeCard;
import com.deadx.sscquickpractice.util.AnswerChecker;
import com.deadx.sscquickpractice.util.Modules;

import java.util.ArrayList;
import java.util.List;

public class TablePracticeCard implements PracticeCard {

    private final int base;
    private final int multiplier;
    private final int product;

    public TablePracticeCard(int base, int multiplier) {
        this.base = base;
        this.multiplier = multiplier;
        this.product = base * multiplier;
    }

    @Override
    public String getModule() {
        return Modules.TABLES;
    }

    @Override
    public String getCardKey() {
        return "table:" + base + "x" + multiplier;
    }

    @Override
    public String getTaskLabel() {
        return "Multiplication";
    }

    @Override
    public String getFrontTitle() {
        return base + " × " + multiplier;
    }

    @Override
    public String getFrontSubtitle() {
        return "Table of " + base;
    }

    @Override
    public String getQuestion() {
        return "What is " + base + " × " + multiplier + " ?";
    }

    @Override
    public String getAnswerText() {
        return String.valueOf(product);
    }

    @Override
    public String getHint() {
        int tens = (base / 10) * 10;
        int ones = base % 10;
        if (tens > 0 && ones > 0) {
            return "(" + tens + " × " + multiplier + ") + (" + ones + " × " + multiplier
                    + ") = " + (tens * multiplier) + " + " + (ones * multiplier) + " = " + product;
        }
        return base + " × " + multiplier + " = " + product;
    }

    @Override
    public List<String> getDetailLines() {
        List<String> lines = new ArrayList<>();
        lines.add(base + " × " + multiplier + " = " + product);
        lines.add("Shortcut: " + getHint());
        return lines;
    }

    @Override
    public boolean isCorrect(String input) {
        return AnswerChecker.numericEquals(input, product);
    }

    @Override
    public boolean isNumericInput() {
        return true;
    }

    @Override
    public List<String> generateOptions(List<PracticeCard> pool) {
        List<String> candidates = new ArrayList<>();
        if (multiplier > 1) {
            candidates.add(String.valueOf(base * (multiplier - 1)));
        }
        candidates.add(String.valueOf(base * (multiplier + 1)));
        if (base > 2) {
            candidates.add(String.valueOf((base - 1) * multiplier));
        }
        candidates.add(String.valueOf((base + 1) * multiplier));
        if (product > 10) {
            candidates.add(String.valueOf(product - 10));
        }
        candidates.add(String.valueOf(product + 10));
        return OptionGenerator.build(getAnswerText(), candidates);
    }
}

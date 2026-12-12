package com.deadx.sscquickpractice.engine.card;

import com.deadx.sscquickpractice.data.model.PowerCard;
import com.deadx.sscquickpractice.engine.OptionGenerator;
import com.deadx.sscquickpractice.engine.PracticeCard;
import com.deadx.sscquickpractice.util.AnswerChecker;
import com.deadx.sscquickpractice.util.Modules;

import java.util.ArrayList;
import java.util.List;

public class PowerPracticeCard implements PracticeCard {

    public enum Task {
        GENERAL, SQUARE, CUBE, ROOT
    }

    private final PowerCard card;
    private final Task task;

    public PowerPracticeCard(PowerCard card, Task task) {
        this.card = card;
        this.task = task;
    }

    @Override
    public String getModule() {
        return Modules.POWER;
    }

    @Override
    public String getCardKey() {
        return "power:" + card.base;
    }

    @Override
    public String getTaskLabel() {
        switch (task) {
            case SQUARE:
                return "Square";
            case CUBE:
                return "Cube";
            case ROOT:
                return "Square root";
            default:
                return "Powers";
        }
    }

    @Override
    public String getFrontTitle() {
        return String.valueOf(card.base);
    }

    @Override
    public String getFrontSubtitle() {
        return "Recall the square and cube";
    }

    @Override
    public String getQuestion() {
        switch (task) {
            case SQUARE:
                return "What is " + card.base + "² ?";
            case CUBE:
                return "What is " + card.base + "³ ?";
            case ROOT:
                return "What is √" + card.square + " ?";
            default:
                return card.base + " — recall square and cube";
        }
    }

    @Override
    public String getAnswerText() {
        switch (task) {
            case CUBE:
                return String.valueOf(card.cube);
            case ROOT:
                return String.valueOf(card.base);
            default:
                return String.valueOf(card.square);
        }
    }

    @Override
    public String getHint() {
        if (card.trick != null && !card.trick.isEmpty()) {
            return card.trick;
        }
        return "Use (a + b)² = a² + 2ab + b² to build the square.";
    }

    @Override
    public List<String> getDetailLines() {
        List<String> lines = new ArrayList<>();
        lines.add("Base: " + card.base);
        lines.add("Square: " + card.base + "² = " + card.square);
        if (card.cube > 0) {
            lines.add("Cube: " + card.base + "³ = " + card.cube);
        } else {
            lines.add("Cube: outside the 1–30 cube table");
        }
        if (card.trick != null && !card.trick.isEmpty()) {
            lines.add("Trick: " + card.trick);
        }
        return lines;
    }

    @Override
    public boolean isCorrect(String input) {
        switch (task) {
            case CUBE:
                return AnswerChecker.numericEquals(input, card.cube);
            case ROOT:
                return AnswerChecker.numericEquals(input, card.base);
            default:
                return AnswerChecker.numericEquals(input, card.square);
        }
    }

    @Override
    public boolean isNumericInput() {
        return true;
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

package com.deadx.sscquickpractice.engine.card;

import com.deadx.sscquickpractice.data.model.AlphabetCard;
import com.deadx.sscquickpractice.engine.OptionGenerator;
import com.deadx.sscquickpractice.engine.PracticeCard;
import com.deadx.sscquickpractice.util.AnswerChecker;
import com.deadx.sscquickpractice.util.Modules;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class AlphabetPracticeCard implements PracticeCard {

    public enum Task {
        GENERAL, FORWARD, REVERSE, OPPOSITE
    }

    private final AlphabetCard card;
    private final Task task;

    public AlphabetPracticeCard(AlphabetCard card, Task task) {
        this.card = card;
        this.task = task;
    }

    @Override
    public String getModule() {
        return Modules.ALPHABET;
    }

    @Override
    public String getCardKey() {
        return "alphabet:" + card.letter;
    }

    @Override
    public String getTaskLabel() {
        switch (task) {
            case FORWARD:
                return "Forward value";
            case REVERSE:
                return "Reverse value";
            case OPPOSITE:
                return "Opposite letter";
            default:
                return "Alphabet";
        }
    }

    @Override
    public String getFrontTitle() {
        return card.letter;
    }

    @Override
    public String getFrontSubtitle() {
        return "Recall forward, reverse and opposite values";
    }

    @Override
    public String getQuestion() {
        switch (task) {
            case FORWARD:
                return "What is the forward value of " + card.letter + "?";
            case REVERSE:
                return "What is the reverse value of " + card.letter + "?";
            case OPPOSITE:
                return "Which letter is opposite to " + card.letter + "?";
            default:
                return card.letter + " — recall all values";
        }
    }

    @Override
    public String getAnswerText() {
        switch (task) {
            case FORWARD:
                return String.valueOf(card.forwardValue);
            case REVERSE:
                return String.valueOf(card.reverseValue);
            case OPPOSITE:
                return card.opposite;
            default:
                return card.letter + " = " + card.forwardValue;
        }
    }

    @Override
    public String getHint() {
        switch (task) {
            case FORWARD:
                return card.letter + " is the " + card.forwardValue
                        + "th letter. EJOTY: E=5, J=10, O=15, T=20, Y=25.";
            case REVERSE:
                return "Reverse value = 27 − forward value = 27 − "
                        + card.forwardValue + " = " + card.reverseValue + ".";
            case OPPOSITE:
                return "Opposite pairs add up to 27. " + card.letter
                        + " pairs with " + card.opposite + ".";
            default:
                return "Forward + reverse = 27 for every letter.";
        }
    }

    @Override
    public List<String> getDetailLines() {
        List<String> lines = new ArrayList<>();
        lines.add("Forward value: " + card.forwardValue);
        lines.add("Reverse value: " + card.reverseValue);
        lines.add("Opposite letter: " + card.opposite);
        lines.add("Tip: " + getHint());
        return lines;
    }

    @Override
    public boolean isCorrect(String input) {
        if (task == Task.OPPOSITE) {
            return AnswerChecker.textEquals(input, card.opposite);
        }
        if (task == Task.FORWARD) {
            return AnswerChecker.numericEquals(input, card.forwardValue);
        }
        if (task == Task.REVERSE) {
            return AnswerChecker.numericEquals(input, card.reverseValue);
        }
        return AnswerChecker.textEquals(input, getAnswerText());
    }

    @Override
    public boolean isNumericInput() {
        return task == Task.FORWARD || task == Task.REVERSE || task == Task.GENERAL;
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

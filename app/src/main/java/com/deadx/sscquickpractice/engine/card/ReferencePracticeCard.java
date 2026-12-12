package com.deadx.sscquickpractice.engine.card;

import com.deadx.sscquickpractice.engine.OptionGenerator;
import com.deadx.sscquickpractice.engine.PracticeCard;
import com.deadx.sscquickpractice.util.AnswerChecker;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** A multiple-choice practice card backed by a bundled reference entry. */
public class ReferencePracticeCard implements PracticeCard {

    private final String module;
    private final String cardKey;
    private final String taskLabel;
    private final String question;
    private final String answer;
    private final List<String> acceptedAnswers;
    private final List<String> fixedOptions;
    private final String hint;

    public ReferencePracticeCard(String module, String cardKey, String taskLabel,
                                 String question, String answer, List<String> acceptedAnswers,
                                 String hint) {
        this(module, cardKey, taskLabel, question, answer, acceptedAnswers, null, hint);
    }

    public ReferencePracticeCard(String module, String cardKey, String taskLabel,
                                 String question, String answer, List<String> acceptedAnswers,
                                 List<String> fixedOptions, String hint) {
        this.module = module;
        this.cardKey = cardKey;
        this.taskLabel = taskLabel;
        this.question = question;
        this.answer = answer;
        this.acceptedAnswers = acceptedAnswers == null
                ? new ArrayList<>() : new ArrayList<>(acceptedAnswers);
        this.fixedOptions = fixedOptions == null
                ? new ArrayList<>() : new ArrayList<>(fixedOptions);
        this.hint = hint == null ? "" : hint;
    }

    @Override
    public String getModule() {
        return module;
    }

    @Override
    public String getCardKey() {
        return cardKey;
    }

    @Override
    public String getTaskLabel() {
        return taskLabel;
    }

    @Override
    public String getFrontTitle() {
        return question;
    }

    @Override
    public String getFrontSubtitle() {
        return taskLabel;
    }

    @Override
    public String getQuestion() {
        return question;
    }

    @Override
    public String getAnswerText() {
        return answer;
    }

    @Override
    public String getHint() {
        return hint;
    }

    @Override
    public List<String> getDetailLines() {
        List<String> lines = new ArrayList<>();
        lines.add(answer);
        if (!acceptedAnswers.isEmpty()) {
            lines.add("Also accepted: " + joinAcceptedAnswers());
        }
        return lines;
    }

    @Override
    public boolean isCorrect(String input) {
        if (input != null && answer != null
                && input.trim().equalsIgnoreCase(answer.trim())) {
            return true;
        }
        if (fixedOptions.size() >= 2) {
            return false;
        }
        if (AnswerChecker.textEquals(input, answer)) {
            return true;
        }
        for (String accepted : acceptedAnswers) {
            if (AnswerChecker.textEquals(input, accepted)) {
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean isNumericInput() {
        return false;
    }

    @Override
    public List<String> generateOptions(List<PracticeCard> pool) {
        if (fixedOptions.size() >= 2) {
            List<String> shuffled = new ArrayList<>(fixedOptions);
            Collections.shuffle(shuffled);
            return shuffled;
        }
        List<String> candidates = new ArrayList<>();
        for (PracticeCard other : pool) {
            if (other != this && taskLabel.equals(other.getTaskLabel())) {
                candidates.add(other.getAnswerText());
            }
        }
        return OptionGenerator.build(answer, candidates);
    }

    private String joinAcceptedAnswers() {
        StringBuilder builder = new StringBuilder();
        for (int i = 0; i < acceptedAnswers.size(); i++) {
            if (i > 0) {
                builder.append(", ");
            }
            builder.append(acceptedAnswers.get(i));
        }
        return builder.toString();
    }
}

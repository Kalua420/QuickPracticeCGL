package com.deadx.sscquickpractice.engine;

import java.util.List;

public interface PracticeCard {

    String getModule();

    String getCardKey();

    String getTaskLabel();

    String getFrontTitle();

    String getFrontSubtitle();

    String getQuestion();

    String getAnswerText();

    String getHint();

    List<String> getDetailLines();

    boolean isCorrect(String input);

    boolean isNumericInput();

    List<String> generateOptions(List<PracticeCard> pool);
}

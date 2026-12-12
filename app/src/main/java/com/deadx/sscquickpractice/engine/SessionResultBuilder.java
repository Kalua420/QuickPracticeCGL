package com.deadx.sscquickpractice.engine;

import java.util.List;

public final class SessionResultBuilder {

    private SessionResultBuilder() {
    }

    public static SessionResult build(String module, String mode, String focus,
                                      String difficulty, long elapsedSeconds,
                                      QuizEngine engine) {
        SessionResult result = new SessionResult();
        result.module = module;
        result.mode = mode;
        result.focus = focus;
        result.difficulty = difficulty;
        result.elapsedSeconds = elapsedSeconds;
        result.total = engine.getAnswered();
        result.correct = engine.getScore();

        List<PracticeCard> wrongCards = engine.getWrongCards();
        for (PracticeCard card : wrongCards) {
            result.wrongKeys.add(card.getCardKey());
            result.wrongQuestions.add(card.getQuestion());
            result.wrongAnswers.add(card.getAnswerText());
        }
        return result;
    }
}

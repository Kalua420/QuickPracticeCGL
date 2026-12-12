package com.deadx.sscquickpractice.engine;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class QuizEngine {

    private final List<PracticeCard> deck;
    private final List<PracticeCard> wrongCards = new ArrayList<>();
    private int index = 0;
    private int score = 0;
    private int answered = 0;

    public QuizEngine(List<PracticeCard> allCards, int sessionSize) {
        List<PracticeCard> shuffled = new ArrayList<>(allCards);
        Collections.shuffle(shuffled);
        if (sessionSize > 0 && sessionSize < shuffled.size()) {
            shuffled = new ArrayList<>(shuffled.subList(0, sessionSize));
        }
        deck = shuffled;
    }

    public PracticeCard current() {
        return deck.get(index);
    }

    public boolean submitAnswer(String input) {
        if (!hasCurrent()) {
            return false;
        }
        boolean correct = deck.get(index).isCorrect(input);
        record(correct);
        return correct;
    }

    public void submitSelfAssessment(boolean gotIt) {
        record(gotIt);
    }

    private void record(boolean correct) {
        answered++;
        if (correct) {
            score++;
        } else {
            wrongCards.add(deck.get(index));
        }
    }

    public boolean advance() {
        index++;
        return index < deck.size();
    }

    public boolean hasCurrent() {
        return index < deck.size();
    }

    public int getIndex() {
        return index;
    }

    public int getDeckSize() {
        return deck.size();
    }

    public int getScore() {
        return score;
    }

    public int getAnswered() {
        return answered;
    }

    public List<PracticeCard> getWrongCards() {
        return wrongCards;
    }

    public List<PracticeCard> getDeck() {
        return deck;
    }
}

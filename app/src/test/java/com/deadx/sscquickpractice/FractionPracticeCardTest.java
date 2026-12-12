package com.deadx.sscquickpractice;

import com.deadx.sscquickpractice.data.model.FractionCard;
import com.deadx.sscquickpractice.engine.card.FractionPracticeCard;
import com.deadx.sscquickpractice.util.AnswerChecker;

import org.junit.Test;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

public class FractionPracticeCardTest {

    private List<FractionCard> loadFractionCards() throws IOException {
        Path assetPath = Paths.get("src", "main", "assets", "fraction_data.json");
        if (!Files.exists(assetPath)) {
            assetPath = Paths.get("app", "src", "main", "assets", "fraction_data.json");
        }
        String json = Files.readString(assetPath, StandardCharsets.UTF_8);
        Pattern entryPattern = Pattern.compile(
                "\\{\\s*\"numerator\":\\s*(\\d+),\\s*\"denominator\":\\s*(\\d+),\\s*"
                        + "\"decimal\":\\s*\"([^\"]+)\",\\s*\"percent\":\\s*\"([^\"]+)\"",
                Pattern.DOTALL
        );
        Matcher matcher = entryPattern.matcher(json);
        List<FractionCard> cards = new ArrayList<>();
        while (matcher.find()) {
            FractionCard card = new FractionCard();
            card.numerator = Integer.parseInt(matcher.group(1));
            card.denominator = Integer.parseInt(matcher.group(2));
            card.decimalDisplay = matcher.group(3);
            card.percentageDisplay = matcher.group(4);
            cards.add(card);
        }
        return cards;
    }

    @Test
    public void reverseFractionQuestionFor1Over15Rejects1Over13AndNeighbors() throws IOException {
        List<FractionCard> cards = loadFractionCards();
        FractionCard oneOverFifteen = null;
        for (FractionCard card : cards) {
            if (card.numerator == 1 && card.denominator == 15) {
                oneOverFifteen = card;
                break;
            }
        }
        assertNotNull(oneOverFifteen);

        FractionPracticeCard practiceCard = new FractionPracticeCard(
                oneOverFifteen, FractionPracticeCard.Task.REVERSE);

        assertTrue(practiceCard.isCorrect("1/15"));
        assertTrue(practiceCard.isCorrect("2/30"));
        assertFalse(practiceCard.isCorrect("1/13"));
        assertFalse(practiceCard.isCorrect("1/14"));
        assertFalse(practiceCard.isCorrect("1/16"));
        assertFalse(practiceCard.isCorrect("1/17"));
        assertFalse(practiceCard.isCorrect("1/18"));
        assertFalse(practiceCard.isCorrect("1/19"));
        assertFalse(practiceCard.isCorrect("1/20"));
    }

    @Test
    public void everyFractionCardMatchesOnlyItsOwnAnswerAcrossAllTasks() throws IOException {
        List<FractionCard> cards = loadFractionCards();
        assertEquals(20, cards.size());

        FractionPracticeCard.Task[] tasks = {
                FractionPracticeCard.Task.REVERSE,
                FractionPracticeCard.Task.DECIMAL,
                FractionPracticeCard.Task.PERCENT
        };

        for (FractionPracticeCard.Task task : tasks) {
            List<FractionPracticeCard> practiceCards = new ArrayList<>();
            for (FractionCard card : cards) {
                practiceCards.add(new FractionPracticeCard(card, task));
            }
            for (int i = 0; i < practiceCards.size(); i++) {
                FractionPracticeCard target = practiceCards.get(i);
                assertTrue("Expected own answer to pass for " + target.getCardKey() + " (" + task + ")",
                        target.isCorrect(target.getAnswerText()));

                for (int j = 0; j < practiceCards.size(); j++) {
                    if (i == j) {
                        continue;
                    }
                    String otherAnswer = practiceCards.get(j).getAnswerText();
                    assertFalse("Expected " + otherAnswer + " NOT to match " + target.getCardKey()
                                    + " (" + task + ")",
                            target.isCorrect(otherAnswer));
                }
            }
        }
    }

    @Test
    public void answerCheckerHandlesSmallDecimalsAndPercentagesAccurately() {
        assertFalse(AnswerChecker.numericEquals("1/13", 1.0 / 15));
        assertFalse(AnswerChecker.numericEquals("0.05263", 0.05));
        assertTrue(AnswerChecker.numericEquals("0.067", 1.0 / 15));
        assertTrue(AnswerChecker.numericEquals("0.0667", 1.0 / 15));
        assertTrue(AnswerChecker.numericEquals("6.67%", 100.0 / 15));
        assertTrue(AnswerChecker.numericEquals("14.28", 100.0 / 7));
        assertTrue(AnswerChecker.numericEquals("14.29", 100.0 / 7));
    }
}

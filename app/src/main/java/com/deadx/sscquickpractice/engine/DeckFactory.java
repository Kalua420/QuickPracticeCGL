package com.deadx.sscquickpractice.engine;

import com.deadx.sscquickpractice.data.model.AlphabetCard;
import com.deadx.sscquickpractice.data.model.FractionCard;
import com.deadx.sscquickpractice.data.model.PowerCard;
import com.deadx.sscquickpractice.engine.card.AlphabetPracticeCard;
import com.deadx.sscquickpractice.engine.card.FractionPracticeCard;
import com.deadx.sscquickpractice.engine.card.PowerPracticeCard;
import com.deadx.sscquickpractice.engine.card.TablePracticeCard;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

public final class DeckFactory {

    private static final Random RANDOM = new Random();

    private DeckFactory() {
    }

    public static List<PracticeCard> alphabet(List<AlphabetCard> cards, String focus) {
        AlphabetPracticeCard.Task task;
        if ("forward".equals(focus)) {
            task = AlphabetPracticeCard.Task.FORWARD;
        } else if ("reverse".equals(focus)) {
            task = AlphabetPracticeCard.Task.REVERSE;
        } else if ("opposite".equals(focus)) {
            task = AlphabetPracticeCard.Task.OPPOSITE;
        } else {
            AlphabetPracticeCard.Task[] options = {
                    AlphabetPracticeCard.Task.FORWARD,
                    AlphabetPracticeCard.Task.REVERSE,
                    AlphabetPracticeCard.Task.OPPOSITE
            };
            task = options[RANDOM.nextInt(options.length)];
        }
        List<PracticeCard> deck = new ArrayList<>();
        for (AlphabetCard card : cards) {
            deck.add(new AlphabetPracticeCard(card, task));
        }
        return deck;
    }

    public static List<PracticeCard> fractions(List<FractionCard> cards, String focus) {
        FractionPracticeCard.Task task;
        if ("decimal".equals(focus)) {
            task = FractionPracticeCard.Task.DECIMAL;
        } else if ("percent".equals(focus)) {
            task = FractionPracticeCard.Task.PERCENT;
        } else if ("reverse".equals(focus)) {
            task = FractionPracticeCard.Task.REVERSE;
        } else {
            FractionPracticeCard.Task[] options = {
                    FractionPracticeCard.Task.DECIMAL,
                    FractionPracticeCard.Task.PERCENT,
                    FractionPracticeCard.Task.REVERSE
            };
            task = options[RANDOM.nextInt(options.length)];
        }
        List<PracticeCard> deck = new ArrayList<>();
        for (FractionCard card : cards) {
            deck.add(new FractionPracticeCard(card, task));
        }
        return deck;
    }

    public static List<PracticeCard> powers(List<PowerCard> cards, String focus) {
        PowerPracticeCard.Task task;
        if ("square".equals(focus)) {
            task = PowerPracticeCard.Task.SQUARE;
        } else if ("cube".equals(focus)) {
            task = PowerPracticeCard.Task.CUBE;
        } else if ("root".equals(focus)) {
            task = PowerPracticeCard.Task.ROOT;
        } else {
            PowerPracticeCard.Task[] options = {
                    PowerPracticeCard.Task.SQUARE,
                    PowerPracticeCard.Task.CUBE,
                    PowerPracticeCard.Task.ROOT
            };
            task = options[RANDOM.nextInt(options.length)];
        }
        List<PracticeCard> deck = new ArrayList<>();
        for (PowerCard card : cards) {
            if (task == PowerPracticeCard.Task.CUBE && card.cube <= 0) {
                continue;
            }
            deck.add(new PowerPracticeCard(card, task));
        }
        return deck;
    }

    public static List<PracticeCard> tables() {
        List<PracticeCard> deck = new ArrayList<>();
        for (int base = 2; base <= 40; base++) {
            for (int mult = 2; mult <= 10; mult++) {
                deck.add(new TablePracticeCard(base, mult));
            }
        }
        return deck;
    }

    public static List<PracticeCard> filterByKeys(List<PracticeCard> deck, List<String> keys) {
        if (keys == null || keys.isEmpty()) {
            return deck;
        }
        Set<String> allowed = new HashSet<>(keys);
        List<PracticeCard> filtered = new ArrayList<>();
        for (PracticeCard card : deck) {
            if (allowed.contains(card.getCardKey())) {
                filtered.add(card);
            }
        }
        return filtered.isEmpty() ? deck : filtered;
    }
}

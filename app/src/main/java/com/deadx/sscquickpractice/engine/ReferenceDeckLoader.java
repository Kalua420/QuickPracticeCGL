package com.deadx.sscquickpractice.engine;

import android.content.Context;

import com.deadx.sscquickpractice.data.model.AnalogyCategory;
import com.deadx.sscquickpractice.data.model.AnalogyExample;
import com.deadx.sscquickpractice.data.model.AnalogyPyqQuestion;
import com.deadx.sscquickpractice.data.repository.AlphabetRepository;
import com.deadx.sscquickpractice.data.repository.AnalogyRepository;
import com.deadx.sscquickpractice.data.repository.FractionRepository;
import com.deadx.sscquickpractice.data.repository.PowerRepository;
import com.deadx.sscquickpractice.engine.card.ReferencePracticeCard;
import com.deadx.sscquickpractice.util.JsonLoader;
import com.deadx.sscquickpractice.util.LoadCallback;
import com.deadx.sscquickpractice.util.Modules;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Shared deck builder for MCQ and Rapid Fire practice modes. */
public final class ReferenceDeckLoader {

    private ReferenceDeckLoader() {
    }

    public static void load(Context context, String module, String focus,
                            String categoryId, LoadCallback<List<PracticeCard>> callback) {
        if (module == null) {
            callback.onLoaded(Collections.emptyList());
            return;
        }
        switch (module) {
            case Modules.ALPHABET:
                AlphabetRepository.get(context).loadAll(cards ->
                        callback.onLoaded(DeckFactory.alphabet(cards, focus)));
                break;
            case Modules.FRACTION:
                FractionRepository.get(context).loadAll(cards ->
                        callback.onLoaded(DeckFactory.fractions(cards, focus)));
                break;
            case Modules.POWER:
                PowerRepository.get(context).loadAll(cards ->
                        callback.onLoaded(DeckFactory.powers(cards, focus)));
                break;
            case Modules.TABLES:
                callback.onLoaded(DeckFactory.tables());
                break;
            case Modules.MAMMALS:
                callback.onLoaded(loadMammalDeck(context, module));
                break;
            case Modules.MAMMAL_GENDERS:
                callback.onLoaded(loadGenderDeck(context, module));
                break;
            case Modules.ANIMAL_GROUPS:
                callback.onLoaded(loadGroupDeck(context, module));
                break;
            case Modules.PYTHAGOREAN:
                callback.onLoaded(loadPythagoreanDeck(context, module));
                break;
            case Modules.ANALOGY:
                callback.onLoaded(loadAnalogyDeck(context, module, categoryId));
                break;
            default:
                callback.onLoaded(Collections.emptyList());
                break;
        }
    }

    private static List<PracticeCard> loadAnalogyDeck(Context context, String module, String categoryId) {
        AnalogyRepository repo = AnalogyRepository.get(context);
        List<AnalogyCategory> categories = repo.getCategories();
        List<PracticeCard> deck = new ArrayList<>();
        for (AnalogyCategory cat : categories) {
            if (categoryId != null && !categoryId.isEmpty() && !categoryId.equals(cat.id)) {
                continue;
            }
            if (cat.isPyqSet) {
                List<AnalogyPyqQuestion> pyqs = repo.getPyqQuestions(cat.id);
                for (AnalogyPyqQuestion q : pyqs) {
                    String label = q.examTag.isEmpty() ? cat.title : cat.title + " · " + q.examTag;
                    deck.add(new ReferencePracticeCard(
                            module,
                            "analogy_pyq:" + cat.id + ":" + q.id,
                            label,
                            q.question,
                            q.answer,
                            Collections.emptyList(),
                            q.options,
                            q.explanation));
                }
                continue;
            }
            List<AnalogyExample> examples = cat.examples;
            for (int i = 0; i < examples.size(); i++) {
                AnalogyExample ex = examples.get(i);
                AnalogyExample sample = examples.get((i + 1) % examples.size());
                if (sample.termA.equals(ex.termA) && examples.size() > 2) {
                    sample = examples.get((i + 2) % examples.size());
                }
                List<String> accepted = new ArrayList<>();
                for (AnalogyExample other : examples) {
                    if (other.termA.equals(ex.termA) && !other.termB.equals(ex.termB)) {
                        accepted.add(other.termB);
                    }
                }
                String question = sample.termA + " : " + sample.termB + " :: " + ex.termA + " : ?";
                deck.add(new ReferencePracticeCard(
                        module,
                        "analogy:" + cat.id + ":" + i,
                        cat.title,
                        question,
                        ex.termB,
                        accepted,
                        cat.keyConcept));
            }
        }
        return deck;
    }

    private static List<PracticeCard> loadMammalDeck(Context context, String module) {
        List<PracticeCard> deck = new ArrayList<>();
        try {
            JSONArray rows = JsonLoader.readArray(context, "mammals_data.json");
            for (int i = 0; i < rows.length(); i++) {
                JSONObject row = rows.getJSONObject(i);
                String animal = row.optString("animal");
                String answer = row.optString("young_one");
                List<String> accepted = jsonStrings(row.optJSONArray("also_accepted"));
                deck.add(new ReferencePracticeCard(module, "mammal:" + animal,
                        "Young one", "What is the young one of a " + animal + "?",
                        answer, accepted, "Remember this high-yield SSC animal term."));
            }
        } catch (Exception ignored) {
            return Collections.emptyList();
        }
        return deck;
    }

    private static List<PracticeCard> loadGenderDeck(Context context, String module) {
        List<PracticeCard> deck = new ArrayList<>();
        try {
            JSONArray rows = JsonLoader.readArray(context, "male_female_mammals_data.json");
            for (int i = 0; i < rows.length(); i++) {
                JSONObject row = rows.getJSONObject(i);
                String animal = row.optString("animal");
                addGenderCard(deck, module, animal, "male", row.optString("male"));
                addGenderCard(deck, module, animal, "female", row.optString("female"));
            }
        } catch (Exception ignored) {
            return Collections.emptyList();
        }
        return deck;
    }

    private static void addGenderCard(List<PracticeCard> deck, String module, String animal,
                                      String gender, String answer) {
        String label = gender.equals("male") ? "Male name" : "Female name";
        deck.add(new ReferencePracticeCard(module, "gender:" + animal + ":" + gender,
                label, "What is the " + gender + " of a " + animal + "?",
                answer, Collections.emptyList(), "Learn the male and female terms together."));
    }

    private static List<PracticeCard> loadGroupDeck(Context context, String module) {
        List<PracticeCard> deck = new ArrayList<>();
        try {
            JSONArray rows = JsonLoader.readArray(context, "animal_groups_data.json");
            for (int i = 0; i < rows.length(); i++) {
                JSONObject row = rows.getJSONObject(i);
                String animal = row.optString("animal");
                String answer = row.optString("group_name");
                deck.add(new ReferencePracticeCard(module, "group:" + animal,
                        "Group name", "What is a group of " + animal + " called?",
                        answer, Collections.emptyList(), "This collective noun is commonly tested in SSC exams."));
            }
        } catch (Exception ignored) {
            return Collections.emptyList();
        }
        return deck;
    }

    private static List<PracticeCard> loadPythagoreanDeck(Context context, String module) {
        List<PracticeCard> deck = new ArrayList<>();
        try {
            JSONArray rows = JsonLoader.readArray(context, "pythagorean_triplets_data.json");
            for (int i = 0; i < rows.length(); i++) {
                JSONObject row = rows.getJSONObject(i);
                int a = row.optInt("a");
                int b = row.optInt("b");
                int c = row.optInt("c");
                String note = row.optString("note", "");

                deck.add(new ReferencePracticeCard(
                        module,
                        "pyth:" + a + ":" + b + ":" + c + ":hyp",
                        "Hypotenuse",
                        "What is the hypotenuse for the right triangle with legs " + a + " and " + b + "?",
                        String.valueOf(c),
                        Collections.emptyList(),
                        a + "² + " + b + "² = " + (a * a) + " + " + (b * b) + " = " + (c * c) + " = " + c + "² (" + note + ")"));

                deck.add(new ReferencePracticeCard(
                        module,
                        "pyth:" + a + ":" + b + ":" + c + ":leg",
                        "Missing Side",
                        "Complete the Pythagorean triplet: (" + a + ", ___, " + c + ")",
                        String.valueOf(b),
                        Collections.emptyList(),
                        c + "² − " + a + "² = " + (c * c) + " − " + (a * a) + " = " + (b * b) + " = " + b + "² (" + note + ")"));
            }
        } catch (Exception ignored) {
            return Collections.emptyList();
        }
        return deck;
    }

    private static List<String> jsonStrings(JSONArray values) {
        List<String> result = new ArrayList<>();
        if (values == null) {
            return result;
        }
        for (int i = 0; i < values.length(); i++) {
            String value = values.optString(i, "").trim();
            if (!value.isEmpty()) {
                result.add(value);
            }
        }
        return result;
    }
}

package com.deadx.sscquickpractice.data.repository;

import android.content.Context;

import com.deadx.sscquickpractice.data.model.AnalogyCategory;
import com.deadx.sscquickpractice.data.model.AnalogyExample;
import com.deadx.sscquickpractice.data.model.StudyTopic;
import com.deadx.sscquickpractice.util.JsonLoader;
import com.deadx.sscquickpractice.util.Modules;
import com.deadx.sscquickpractice.util.PrefsManager;
import com.deadx.sscquickpractice.util.SubjectCategory;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

public final class TopicCatalog {

    public static class GlobalSearchHit {
        public final StudyTopic topic;
        public final String primaryText;
        public final String secondaryText;

        public GlobalSearchHit(StudyTopic topic, String primaryText, String secondaryText) {
            this.topic = topic;
            this.primaryText = primaryText;
            this.secondaryText = secondaryText;
        }
    }

    private TopicCatalog() {
    }

    public static List<StudyTopic> getAllTopics(Context context) {
        AnalogyRepository analogyRepo = AnalogyRepository.get(context);
        List<AnalogyCategory> analogyCategories = analogyRepo.getCategories();

        List<StudyTopic> topics = new ArrayList<>();

        // 1. Quantitative Aptitude
        topics.add(new StudyTopic(
                "module:" + Modules.FRACTION,
                SubjectCategory.QUANT,
                Modules.FRACTION,
                null,
                Modules.title(Modules.FRACTION),
                "20 key fractions, % & decimals",
                Modules.emoji(Modules.FRACTION),
                20,
                true,
                false
        ));
        topics.add(new StudyTopic(
                "module:" + Modules.POWER,
                SubjectCategory.QUANT,
                Modules.POWER,
                null,
                Modules.title(Modules.POWER),
                "Squares 1–40 & cubes 1–20",
                Modules.emoji(Modules.POWER),
                40,
                true,
                false
        ));
        topics.add(new StudyTopic(
                "module:" + Modules.TABLES,
                SubjectCategory.QUANT,
                Modules.TABLES,
                null,
                Modules.title(Modules.TABLES),
                "Multiplication tables 2 to 40",
                Modules.emoji(Modules.TABLES),
                39,
                true,
                false
        ));
        topics.add(new StudyTopic(
                "module:" + Modules.PYTHAGOREAN,
                SubjectCategory.QUANT,
                Modules.PYTHAGOREAN,
                null,
                Modules.title(Modules.PYTHAGOREAN),
                "28 high-yield right-triangle triplets",
                Modules.emoji(Modules.PYTHAGOREAN),
                28,
                false,
                false
        ));

        // 2. Reasoning
        topics.add(new StudyTopic(
                "module:" + Modules.ALPHABET,
                SubjectCategory.REASONING,
                Modules.ALPHABET,
                null,
                Modules.title(Modules.ALPHABET),
                "Forward, reverse (27−n) & opposite pairs",
                Modules.emoji(Modules.ALPHABET),
                26,
                true,
                false
        ));
        int studyChartCount = analogyRepo.getStudyChartCategories().size();
        int pyqSetCount = analogyRepo.getPyqSetCategories().size();
        topics.add(new StudyTopic(
                "module:" + Modules.ANALOGY,
                SubjectCategory.REASONING,
                Modules.ANALOGY,
                null,
                "All Analogy Charts & PYQs",
                studyChartCount + " charts · " + pyqSetCount + " SSC PYQ sets",
                Modules.emoji(Modules.ANALOGY),
                analogyRepo.getTotalExampleCount(),
                false,
                false
        ));

        for (AnalogyCategory category : analogyCategories) {
            SubjectCategory subject = SubjectCategory.forAnalogyCategory(category.id);
            String subtitle = category.isPyqSet
                    ? "SSC PYQ Set · " + category.examples.size() + " questions"
                    : "Analogy Chart · " + category.examples.size() + " exam pairs";
            topics.add(new StudyTopic(
                    "analogy:" + category.id,
                    subject,
                    Modules.ANALOGY,
                    category.id,
                    category.title,
                    subtitle,
                    category.icon,
                    category.examples.size(),
                    false,
                    true
            ));
        }

        // 3. General Awareness (Reference Tables)
        topics.add(new StudyTopic(
                "module:" + Modules.MAMMALS,
                SubjectCategory.GK,
                Modules.MAMMALS,
                null,
                Modules.title(Modules.MAMMALS),
                "High-yield SSC animal young-one pairs",
                Modules.emoji(Modules.MAMMALS),
                35,
                false,
                false
        ));
        topics.add(new StudyTopic(
                "module:" + Modules.MAMMAL_GENDERS,
                SubjectCategory.GK,
                Modules.MAMMAL_GENDERS,
                null,
                Modules.title(Modules.MAMMAL_GENDERS),
                "Male & female mammal terminology",
                Modules.emoji(Modules.MAMMAL_GENDERS),
                25,
                false,
                false
        ));
        topics.add(new StudyTopic(
                "module:" + Modules.ANIMAL_GROUPS,
                SubjectCategory.GK,
                Modules.ANIMAL_GROUPS,
                null,
                Modules.title(Modules.ANIMAL_GROUPS),
                "Collective nouns & group names",
                Modules.emoji(Modules.ANIMAL_GROUPS),
                30,
                false,
                false
        ));

        return topics;
    }

    public static List<StudyTopic> getTopicsForSubject(Context context, SubjectCategory subject) {
        List<StudyTopic> all = getAllTopics(context);
        if (subject == null) {
            return all;
        }
        List<StudyTopic> filtered = new ArrayList<>();
        for (StudyTopic topic : all) {
            if (topic.subject == subject) {
                filtered.add(topic);
            }
        }
        return filtered;
    }

    public static StudyTopic findTopic(Context context, String module, String categoryId) {
        for (StudyTopic topic : getAllTopics(context)) {
            if (topic.module.equals(module)) {
                if (categoryId == null && topic.categoryId == null) {
                    return topic;
                }
                if (categoryId != null && categoryId.equals(topic.categoryId)) {
                    return topic;
                }
            }
        }
        return null;
    }

    public static boolean isTopicCompleted(Context context, StudyTopic topic) {
        if (topic == null) {
            return false;
        }
        if (topic.isAnalogyCategory && topic.categoryId != null) {
            return PrefsManager.isAnalogyCategoryCompleted(context, topic.categoryId);
        }
        if (Modules.ANALOGY.equals(topic.module)) {
            int total = AnalogyRepository.get(context).getCategories().size();
            return total > 0 && PrefsManager.getCompletedAnalogyCount(context) >= total;
        }
        return PrefsManager.isModuleCompleted(context, topic.module);
    }

    public static List<GlobalSearchHit> searchAll(Context context, String rawQuery, SubjectCategory subjectFilter) {
        String query = rawQuery == null ? "" : rawQuery.trim().toLowerCase(Locale.ROOT);
        if (query.isEmpty()) {
            return Collections.emptyList();
        }
        List<GlobalSearchHit> hits = new ArrayList<>();
        List<StudyTopic> topics = getTopicsForSubject(context, subjectFilter);

        // First match topic titles themselves
        for (StudyTopic topic : topics) {
            if (topic.title.toLowerCase(Locale.ROOT).contains(query)
                    || topic.subtitle.toLowerCase(Locale.ROOT).contains(query)) {
                hits.add(new GlobalSearchHit(topic, topic.title, topic.subtitle));
            }
        }

        // Match Analogy pairs
        for (AnalogyCategory category : AnalogyRepository.get(context).getCategories()) {
            SubjectCategory subject = SubjectCategory.forAnalogyCategory(category.id);
            if (subjectFilter != null && subject != subjectFilter) {
                continue;
            }
            StudyTopic topic = findTopic(context, Modules.ANALOGY, category.id);
            if (topic == null) {
                continue;
            }
            for (AnalogyExample ex : category.examples) {
                if (ex.termA.toLowerCase(Locale.ROOT).contains(query)
                        || ex.termB.toLowerCase(Locale.ROOT).contains(query)) {
                    hits.add(new GlobalSearchHit(topic, ex.termA, ex.termB));
                }
            }
        }

        // Match GK & Pythagorean reference JSONs
        searchJsonTwoCol(context, hits, subjectFilter, SubjectCategory.GK, Modules.MAMMALS,
                "mammals_data.json", "animal", "young_one", query);
        searchJsonTwoCol(context, hits, subjectFilter, SubjectCategory.GK, Modules.ANIMAL_GROUPS,
                "animal_groups_data.json", "animal", "group_name", query);
        searchJsonGenders(context, hits, subjectFilter, query);
        searchJsonPythagorean(context, hits, subjectFilter, query);

        return hits;
    }

    private static void searchJsonTwoCol(Context context, List<GlobalSearchHit> hits,
                                         SubjectCategory filter, SubjectCategory expected,
                                         String module, String asset, String k1, String k2,
                                         String query) {
        if (filter != null && filter != expected) {
            return;
        }
        StudyTopic topic = findTopic(context, module, null);
        if (topic == null) {
            return;
        }
        try {
            JSONArray array = JsonLoader.readArray(context, asset);
            for (int i = 0; i < array.length(); i++) {
                JSONObject obj = array.getJSONObject(i);
                String left = obj.optString(k1);
                String right = obj.optString(k2);
                if (left.toLowerCase(Locale.ROOT).contains(query)
                        || right.toLowerCase(Locale.ROOT).contains(query)) {
                    hits.add(new GlobalSearchHit(topic, left, right));
                }
            }
        } catch (Exception ignored) {
        }
    }

    private static void searchJsonGenders(Context context, List<GlobalSearchHit> hits,
                                          SubjectCategory filter, String query) {
        if (filter != null && filter != SubjectCategory.GK) {
            return;
        }
        StudyTopic topic = findTopic(context, Modules.MAMMAL_GENDERS, null);
        if (topic == null) {
            return;
        }
        try {
            JSONArray array = JsonLoader.readArray(context, "male_female_mammals_data.json");
            for (int i = 0; i < array.length(); i++) {
                JSONObject obj = array.getJSONObject(i);
                String animal = obj.optString("animal");
                String male = obj.optString("male");
                String female = obj.optString("female");
                if (animal.toLowerCase(Locale.ROOT).contains(query)
                        || male.toLowerCase(Locale.ROOT).contains(query)
                        || female.toLowerCase(Locale.ROOT).contains(query)) {
                    hits.add(new GlobalSearchHit(topic, animal, "♂ " + male + " · ♀ " + female));
                }
            }
        } catch (Exception ignored) {
        }
    }

    private static void searchJsonPythagorean(Context context, List<GlobalSearchHit> hits,
                                              SubjectCategory filter, String query) {
        if (filter != null && filter != SubjectCategory.QUANT) {
            return;
        }
        StudyTopic topic = findTopic(context, Modules.PYTHAGOREAN, null);
        if (topic == null) {
            return;
        }
        try {
            JSONArray array = JsonLoader.readArray(context, "pythagorean_triplets_data.json");
            for (int i = 0; i < array.length(); i++) {
                JSONObject obj = array.getJSONObject(i);
                String triplet = "(" + obj.optInt("a") + ", " + obj.optInt("b") + ", " + obj.optInt("c") + ")";
                String note = obj.optString("note", "");
                if (triplet.toLowerCase(Locale.ROOT).contains(query)
                        || note.toLowerCase(Locale.ROOT).contains(query)) {
                    hits.add(new GlobalSearchHit(topic, triplet, note));
                }
            }
        } catch (Exception ignored) {
        }
    }
}

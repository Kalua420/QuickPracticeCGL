package com.deadx.sscquickpractice.data.repository;

import android.content.Context;

import com.deadx.sscquickpractice.data.model.AnalogyCategory;
import com.deadx.sscquickpractice.data.model.AnalogyExample;
import com.deadx.sscquickpractice.data.model.AnalogyPyqQuestion;
import com.deadx.sscquickpractice.util.JsonLoader;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class AnalogyRepository {

    public static class SearchHit {
        public final AnalogyCategory category;
        public final int categoryIndex;
        public final AnalogyExample example;

        public SearchHit(AnalogyCategory category, int categoryIndex, AnalogyExample example) {
            this.category = category;
            this.categoryIndex = categoryIndex;
            this.example = example;
        }
    }

    private static final String CORE_CHARTS_ASSET = "analogy_charts_data.json";
    private static final String PDF_CHARTS_ASSET = "analogy_pdf_charts_data.json";
    private static final String PYQ_QUESTIONS_ASSET = "analogy_pyq_questions.json";
    private static volatile AnalogyRepository instance;

    private final Context appContext;
    private List<AnalogyCategory> cachedCategories;
    private List<AnalogyCategory> cachedStudyCharts;
    private List<AnalogyCategory> cachedPyqSets;
    private Map<String, List<AnalogyPyqQuestion>> pyqQuestionsBySet;
    private List<AnalogyPyqQuestion> allPyqQuestions;

    private AnalogyRepository(Context context) {
        this.appContext = context.getApplicationContext();
    }

    public static AnalogyRepository get(Context context) {
        if (instance == null) {
            synchronized (AnalogyRepository.class) {
                if (instance == null) {
                    instance = new AnalogyRepository(context);
                }
            }
        }
        return instance;
    }

    private synchronized void ensureLoaded() {
        if (cachedCategories != null) {
            return;
        }
        List<AnalogyCategory> all = new ArrayList<>();
        List<AnalogyCategory> studyCharts = new ArrayList<>();
        List<AnalogyCategory> pyqSets = new ArrayList<>();
        Map<String, List<AnalogyPyqQuestion>> pyqMap = new LinkedHashMap<>();
        List<AnalogyPyqQuestion> flatPyqs = new ArrayList<>();

        loadChartsAsset(CORE_CHARTS_ASSET, studyCharts);
        loadChartsAsset(PDF_CHARTS_ASSET, studyCharts);
        all.addAll(studyCharts);

        loadPyqAsset(pyqSets, pyqMap, flatPyqs);
        all.addAll(pyqSets);

        cachedStudyCharts = Collections.unmodifiableList(studyCharts);
        cachedPyqSets = Collections.unmodifiableList(pyqSets);
        pyqQuestionsBySet = Collections.unmodifiableMap(pyqMap);
        allPyqQuestions = Collections.unmodifiableList(flatPyqs);
        cachedCategories = Collections.unmodifiableList(all);
    }

    private void loadChartsAsset(String assetName, List<AnalogyCategory> target) {
        try {
            JSONArray array = JsonLoader.readArray(appContext, assetName);
            for (int i = 0; i < array.length(); i++) {
                JSONObject obj = array.getJSONObject(i);
                JSONArray examplesArray = obj.optJSONArray("examples");
                List<AnalogyExample> examples = new ArrayList<>();
                if (examplesArray != null) {
                    for (int j = 0; j < examplesArray.length(); j++) {
                        JSONObject ex = examplesArray.getJSONObject(j);
                        examples.add(new AnalogyExample(
                                ex.optString("termA", ""),
                                ex.optString("termB", "")
                        ));
                    }
                }
                target.add(new AnalogyCategory(
                        obj.optString("id", ""),
                        obj.optString("title", ""),
                        obj.optString("badge", ""),
                        obj.optString("icon", "📖"),
                        obj.optString("keyConcept", ""),
                        examples,
                        obj.optString("examNote", ""),
                        false
                ));
            }
        } catch (IOException | JSONException ignored) {
            // Skip missing or malformed asset gracefully.
        }
    }

    private void loadPyqAsset(List<AnalogyCategory> pyqSets,
                              Map<String, List<AnalogyPyqQuestion>> pyqMap,
                              List<AnalogyPyqQuestion> flatPyqs) {
        try {
            JSONArray array = JsonLoader.readArray(appContext, PYQ_QUESTIONS_ASSET);
            for (int i = 0; i < array.length(); i++) {
                JSONObject setObj = array.getJSONObject(i);
                String setId = setObj.optString("id", "");
                JSONArray questionsArray = setObj.optJSONArray("questions");

                List<AnalogyPyqQuestion> setQuestions = new ArrayList<>();
                List<AnalogyExample> solvedRows = new ArrayList<>();
                if (questionsArray != null) {
                    for (int j = 0; j < questionsArray.length(); j++) {
                        JSONObject qObj = questionsArray.getJSONObject(j);
                        String qId = qObj.optString("id", setId + "_" + j);
                        String examTag = qObj.optString("examTag", "");
                        String question = qObj.optString("question", "");
                        String answer = qObj.optString("answer", "");
                        String explanation = qObj.optString("explanation", "");

                        List<String> options = new ArrayList<>();
                        JSONArray optsArr = qObj.optJSONArray("options");
                        if (optsArr != null) {
                            for (int k = 0; k < optsArr.length(); k++) {
                                String opt = optsArr.optString(k, "").trim();
                                if (!opt.isEmpty()) {
                                    options.add(opt);
                                }
                            }
                        }

                        AnalogyPyqQuestion pyq = new AnalogyPyqQuestion(
                                qId, setId, examTag, question, answer, options, explanation);
                        setQuestions.add(pyq);
                        flatPyqs.add(pyq);

                        String termA = examTag.isEmpty() ? question : question + "\n(" + examTag + ")";
                        String termB = explanation.isEmpty() ? answer : answer + " — " + explanation;
                        solvedRows.add(new AnalogyExample(termA, termB));
                    }
                }

                pyqMap.put(setId, Collections.unmodifiableList(setQuestions));
                pyqSets.add(new AnalogyCategory(
                        setId,
                        setObj.optString("title", ""),
                        setObj.optString("badge", "SSC PYQ Set"),
                        setObj.optString("icon", "📝"),
                        setObj.optString("keyConcept", ""),
                        solvedRows,
                        setObj.optString("examNote", ""),
                        true
                ));
            }
        } catch (IOException | JSONException ignored) {
            // Skip missing or malformed asset gracefully.
        }
    }

    public List<AnalogyCategory> getCategories() {
        ensureLoaded();
        return cachedCategories;
    }

    public List<AnalogyCategory> getStudyChartCategories() {
        ensureLoaded();
        return cachedStudyCharts;
    }

    public List<AnalogyCategory> getPyqSetCategories() {
        ensureLoaded();
        return cachedPyqSets;
    }

    public List<AnalogyPyqQuestion> getPyqQuestions(String setId) {
        ensureLoaded();
        if (setId == null || pyqQuestionsBySet == null) {
            return Collections.emptyList();
        }
        List<AnalogyPyqQuestion> list = pyqQuestionsBySet.get(setId);
        return list == null ? Collections.emptyList() : list;
    }

    public List<AnalogyPyqQuestion> getAllPyqQuestions() {
        ensureLoaded();
        return allPyqQuestions == null ? Collections.emptyList() : allPyqQuestions;
    }

    public AnalogyCategory getCategoryById(String id) {
        if (id == null) {
            return null;
        }
        for (AnalogyCategory category : getCategories()) {
            if (id.equals(category.id)) {
                return category;
            }
        }
        return null;
    }

    public int getCategoryIndex(String id) {
        if (id == null) {
            return -1;
        }
        List<AnalogyCategory> categories = getCategories();
        for (int i = 0; i < categories.size(); i++) {
            if (id.equals(categories.get(i).id)) {
                return i;
            }
        }
        return -1;
    }

    public int getTotalExampleCount() {
        int total = 0;
        for (AnalogyCategory category : getCategories()) {
            total += category.examples.size();
        }
        return total;
    }

    public int getStudyPairCount() {
        int total = 0;
        for (AnalogyCategory category : getStudyChartCategories()) {
            total += category.examples.size();
        }
        return total;
    }

    public int getPyqQuestionCount() {
        return getAllPyqQuestions().size();
    }

    public List<SearchHit> searchExamples(String rawQuery, String categoryIdFilter) {
        String query = rawQuery == null ? "" : rawQuery.trim().toLowerCase(Locale.ROOT);
        if (query.isEmpty()) {
            return Collections.emptyList();
        }
        List<SearchHit> hits = new ArrayList<>();
        List<AnalogyCategory> categories = getCategories();
        for (int i = 0; i < categories.size(); i++) {
            AnalogyCategory category = categories.get(i);
            if (categoryIdFilter != null && !categoryIdFilter.isEmpty()
                    && !categoryIdFilter.equals(category.id)) {
                continue;
            }
            for (AnalogyExample example : category.examples) {
                if (example.termA.toLowerCase(Locale.ROOT).contains(query)
                        || example.termB.toLowerCase(Locale.ROOT).contains(query)) {
                    hits.add(new SearchHit(category, i, example));
                }
            }
        }
        return hits;
    }
}

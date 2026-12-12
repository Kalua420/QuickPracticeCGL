package com.deadx.sscquickpractice.data.repository;

import android.content.Context;

import com.deadx.sscquickpractice.data.db.PracticeDatabase;
import com.deadx.sscquickpractice.data.model.DailyStats;
import com.deadx.sscquickpractice.data.model.ModuleAccuracy;
import com.deadx.sscquickpractice.data.model.ProgressData;
import com.deadx.sscquickpractice.data.model.QuizResult;
import com.deadx.sscquickpractice.data.model.WeakCardRow;
import com.deadx.sscquickpractice.util.AppExecutors;
import com.deadx.sscquickpractice.util.DateUtils;
import com.deadx.sscquickpractice.util.LoadCallback;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class StatsRepository {

    private static final long WEAK_WINDOW_MS = 7L * 24 * 60 * 60 * 1000;
    private static volatile StatsRepository instance;

    private final Context appContext;
    private final PracticeDatabase database;

    private StatsRepository(Context context) {
        appContext = context.getApplicationContext();
        database = PracticeDatabase.getInstance(appContext);
    }

    public static StatsRepository get(Context context) {
        if (instance == null) {
            synchronized (StatsRepository.class) {
                if (instance == null) {
                    instance = new StatsRepository(context);
                }
            }
        }
        return instance;
    }

    public void logAnswer(String module, String cardKey, String question, String answer,
                          boolean correct) {
        AppExecutors.disk(() -> {
            QuizResult result = new QuizResult();
            result.module = module;
            result.cardKey = cardKey;
            result.question = question;
            result.answer = answer;
            result.correct = correct;
            result.timestamp = System.currentTimeMillis();
            database.quizDao().insert(result);

            String today = DateUtils.today();
            DailyStats stats = database.statsDao().find(today);
            if (stats == null) {
                stats = new DailyStats();
                stats.date = today;
            }
            stats.totalAttempted += 1;
            if (correct) {
                stats.correct += 1;
            }
            database.statsDao().upsert(stats);
        });
    }

    public void loadProgress(LoadCallback<ProgressData> callback) {
        AppExecutors.disk(() -> {
            ProgressData data = new ProgressData();
            data.totalAttempted = database.quizDao().totalCount();
            data.totalCorrect = database.quizDao().correctCount();
            data.distinctCards = database.quizDao().distinctCardsPracticed();

            for (ModuleAccuracy accuracy : database.quizDao().accuracyByModule()) {
                data.accuracyByModule.put(accuracy.module, accuracy);
            }

            data.weakCards = database.quizDao().weakCards(
                    System.currentTimeMillis() - WEAK_WINDOW_MS);

            List<DailyStats> allStats = database.statsDao().getAll();
            Map<String, DailyStats> byDate = new HashMap<>();
            Set<String> activeDates = new HashSet<>();
            for (DailyStats stats : allStats) {
                byDate.put(stats.date, stats);
                if (stats.totalAttempted > 0) {
                    activeDates.add(stats.date);
                }
            }

            LocalDate[] days = DateUtils.last7Days();
            data.last7Days = new ArrayList<>();
            for (LocalDate day : days) {
                String key = day.format(DateUtils.ISO);
                DailyStats stats = byDate.get(key);
                if (stats == null) {
                    stats = new DailyStats();
                    stats.date = key;
                }
                data.last7Days.add(stats);
            }

            DailyStats today = byDate.get(DateUtils.today());
            data.todayAttempted = today == null ? 0 : today.totalAttempted;
            data.streakDays = computeStreak(activeDates);

            AppExecutors.main(() -> callback.onLoaded(data));
        });
    }

    private int computeStreak(Set<String> activeDates) {
        LocalDate today = LocalDate.now();
        LocalDate cursor = activeDates.contains(today.format(DateUtils.ISO))
                ? today
                : today.minusDays(1);
        int streak = 0;
        while (activeDates.contains(cursor.format(DateUtils.ISO))) {
            streak++;
            cursor = cursor.minusDays(1);
        }
        return streak;
    }

    public void loadWeakKeys(String module, LoadCallback<List<String>> callback) {
        AppExecutors.disk(() -> {
            List<String> keys = database.quizDao().weakKeysForModule(
                    module, System.currentTimeMillis() - WEAK_WINDOW_MS);
            AppExecutors.main(() -> callback.onLoaded(keys));
        });
    }

    public void resetAll() {
        com.deadx.sscquickpractice.util.PrefsManager.clearAllStudyProgress(appContext);
        AppExecutors.disk(() -> {
            database.quizDao().clear();
            database.statsDao().clear();
        });
    }

    public List<WeakCardRow> groupWeakCards(List<WeakCardRow> rows) {
        return rows;
    }
}

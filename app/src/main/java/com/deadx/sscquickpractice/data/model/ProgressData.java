package com.deadx.sscquickpractice.data.model;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ProgressData {

    public int totalAttempted;
    public int totalCorrect;
    public int distinctCards;
    public int streakDays;
    public int todayAttempted;
    public final Map<String, ModuleAccuracy> accuracyByModule = new HashMap<>();
    public List<WeakCardRow> weakCards = new ArrayList<>();
    public List<DailyStats> last7Days = new ArrayList<>();

    public int overallPercent() {
        if (totalAttempted <= 0) {
            return 0;
        }
        return Math.round((totalCorrect * 100f) / totalAttempted);
    }

    public int accuracyFor(String module) {
        ModuleAccuracy accuracy = accuracyByModule.get(module);
        return accuracy == null ? -1 : accuracy.percent();
    }
}

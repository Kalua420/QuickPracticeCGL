package com.deadx.sscquickpractice.engine;

import java.util.ArrayList;
import java.util.List;

public class SessionResult {

    public String module;
    public String mode;
    public String focus;
    public String difficulty;
    public int total;
    public int correct;
    public long elapsedSeconds;
    public final List<String> wrongKeys = new ArrayList<>();
    public final List<String> wrongQuestions = new ArrayList<>();
    public final List<String> wrongAnswers = new ArrayList<>();

    public int accuracyPercent() {
        if (total <= 0) {
            return 0;
        }
        return Math.round(correct * 100f / total);
    }
}

package com.deadx.sscquickpractice.ui.progress;

import android.content.res.ColorStateList;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.deadx.sscquickpractice.R;
import com.deadx.sscquickpractice.data.model.DailyStats;
import com.deadx.sscquickpractice.data.model.ModuleAccuracy;
import com.deadx.sscquickpractice.data.model.ProgressData;
import com.deadx.sscquickpractice.data.model.StudyTopic;
import com.deadx.sscquickpractice.data.model.WeakCardRow;
import com.deadx.sscquickpractice.data.repository.AnalogyRepository;
import com.deadx.sscquickpractice.data.repository.StatsRepository;
import com.deadx.sscquickpractice.data.repository.TopicCatalog;
import com.deadx.sscquickpractice.ui.practice.PracticeActivity;
import com.deadx.sscquickpractice.ui.settings.SettingsActivity;
import com.deadx.sscquickpractice.util.DateUtils;
import com.deadx.sscquickpractice.util.Modules;
import com.deadx.sscquickpractice.util.PracticeMode;
import com.deadx.sscquickpractice.util.PrefsManager;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.progressindicator.LinearProgressIndicator;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ProgressFragment extends Fragment {

    private TextView summaryAccuracy;
    private TextView summaryStreak;
    private TextView summaryAttempts;
    private TextView coverageAnalogyValue;
    private LinearProgressIndicator coverageAnalogyBar;
    private TextView coverageTopicsValue;
    private LinearProgressIndicator coverageTopicsBar;
    private LinearLayout accuracyContainer;
    private LinearLayout weekContainer;
    private TextView weakCount;
    private TextView weakEmpty;
    private ChipGroup weakChips;
    private RecyclerView weakList;
    private WeakCardAdapter weakAdapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_progress, container, false);

        summaryAccuracy = view.findViewById(R.id.summary_accuracy);
        summaryStreak = view.findViewById(R.id.summary_streak);
        summaryAttempts = view.findViewById(R.id.summary_attempts);
        coverageAnalogyValue = view.findViewById(R.id.coverage_analogy_value);
        coverageAnalogyBar = view.findViewById(R.id.coverage_analogy_bar);
        coverageTopicsValue = view.findViewById(R.id.coverage_topics_value);
        coverageTopicsBar = view.findViewById(R.id.coverage_topics_bar);
        accuracyContainer = view.findViewById(R.id.accuracy_container);
        weekContainer = view.findViewById(R.id.week_container);
        weakCount = view.findViewById(R.id.weak_count);
        weakEmpty = view.findViewById(R.id.weak_empty);
        weakChips = view.findViewById(R.id.weak_module_chips);
        weakList = view.findViewById(R.id.weak_list);

        weakList.setLayoutManager(new LinearLayoutManager(requireContext()));
        weakAdapter = new WeakCardAdapter(this::openSingleWeakCard);
        weakList.setAdapter(weakAdapter);

        View settingsBtn = view.findViewById(R.id.btn_progress_settings);
        if (settingsBtn != null) {
            settingsBtn.setOnClickListener(v ->
                    startActivity(SettingsActivity.newIntent(requireContext())));
        }

        View resetBtn = view.findViewById(R.id.btn_reset_progress);
        if (resetBtn != null) {
            resetBtn.setOnClickListener(v -> confirmReset());
        }

        return view;
    }

    private void confirmReset() {
        new androidx.appcompat.app.AlertDialog.Builder(requireContext())
                .setTitle("Reset practice progress?")
                .setMessage("This clears accuracy, streak, weak cards and session history. The question bank stays untouched.")
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Reset", (dialog, which) -> {
                    StatsRepository.get(requireContext()).resetAll();
                    android.widget.Toast.makeText(requireContext(), "Progress reset", android.widget.Toast.LENGTH_SHORT).show();
                    refreshProgress();
                })
                .show();
    }

    private void refreshProgress() {
        bindCoverage();
        StatsRepository.get(requireContext()).loadProgress(data -> {
            if (!isAdded() || getView() == null) {
                return;
            }
            bind(data);
        });
    }

    @Override
    public void onResume() {
        super.onResume();
        refreshProgress();
    }

    private void bindCoverage() {
        int totalAnalogy = AnalogyRepository.get(requireContext()).getCategories().size();
        int doneAnalogy = PrefsManager.getCompletedAnalogyCount(requireContext());
        coverageAnalogyValue.setText(doneAnalogy + " / " + totalAnalogy);
        coverageAnalogyBar.setMax(Math.max(1, totalAnalogy));
        coverageAnalogyBar.setProgressCompat(doneAnalogy, true);

        List<StudyTopic> topics = TopicCatalog.getAllTopics(requireContext());
        int totalTopics = topics.size();
        int doneTopics = 0;
        for (StudyTopic topic : topics) {
            if (TopicCatalog.isTopicCompleted(requireContext(), topic)) {
                doneTopics++;
            }
        }
        coverageTopicsValue.setText(doneTopics + " / " + totalTopics);
        coverageTopicsBar.setMax(Math.max(1, totalTopics));
        coverageTopicsBar.setProgressCompat(doneTopics, true);
    }

    private void bind(ProgressData data) {
        summaryAccuracy.setText(data.overallPercent() + "%");
        summaryStreak.setText(String.valueOf(data.streakDays));
        summaryAttempts.setText(String.valueOf(data.totalAttempted));

        bindAccuracy(data);
        bindWeek(data);
        bindWeakCards(data);
    }

    private void bindAccuracy(ProgressData data) {
        accuracyContainer.removeAllViews();
        LayoutInflater inflater = LayoutInflater.from(requireContext());
        for (String module : Modules.all()) {
            View row = inflater.inflate(R.layout.item_module_progress, accuracyContainer, false);
            TextView name = row.findViewById(R.id.accuracy_name);
            TextView percent = row.findViewById(R.id.accuracy_percent);
            ProgressBar bar = row.findViewById(R.id.accuracy_bar);

            ModuleAccuracy accuracy = data.accuracyByModule.get(module);
            name.setText(Modules.title(module));
            if (accuracy == null || accuracy.totalCount == 0) {
                percent.setText("—");
                bar.setProgress(0);
            } else {
                percent.setText(accuracy.percent() + "%");
                bar.setProgress(accuracy.percent());
            }
            accuracyContainer.addView(row);
        }
    }

    private void bindWeek(ProgressData data) {
        weekContainer.removeAllViews();
        LayoutInflater inflater = LayoutInflater.from(requireContext());
        LocalDate[] days = DateUtils.last7Days();
        for (int i = 0; i < days.length; i++) {
            View row = inflater.inflate(R.layout.item_week_day, weekContainer, false);
            TextView day = row.findViewById(R.id.week_day);
            TextView count = row.findViewById(R.id.week_count);

            day.setText(DateUtils.shortDay(days[i]));
            DailyStats stats = i < data.last7Days.size() ? data.last7Days.get(i) : null;
            int attempted = stats == null ? 0 : stats.totalAttempted;
            count.setText(String.valueOf(attempted));

            int background = attempted > 0
                    ? ContextCompat.getColor(requireContext(), R.color.amber)
                    : ContextCompat.getColor(requireContext(), R.color.divider);
            int textColor = attempted > 0
                    ? ContextCompat.getColor(requireContext(), R.color.navy_dark)
                    : ContextCompat.getColor(requireContext(), R.color.text_muted);
            count.setBackgroundTintList(ColorStateList.valueOf(background));
            count.setTextColor(textColor);

            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            weekContainer.addView(row, params);
        }
    }

    private void bindWeakCards(ProgressData data) {
        List<WeakCardRow> rows = data.weakCards == null ? new ArrayList<>() : data.weakCards;
        weakCount.setText(String.valueOf(rows.size()));
        weakAdapter.setItems(rows);
        weakChips.removeAllViews();

        if (rows.isEmpty()) {
            weakEmpty.setVisibility(View.VISIBLE);
            weakChips.setVisibility(View.GONE);
            weakList.setVisibility(View.GONE);
            return;
        }

        weakEmpty.setVisibility(View.GONE);
        weakChips.setVisibility(View.VISIBLE);
        weakList.setVisibility(View.VISIBLE);

        Map<String, Integer> counts = new LinkedHashMap<>();
        for (WeakCardRow row : rows) {
            Integer existing = counts.get(row.module);
            counts.put(row.module, existing == null ? 1 : existing + 1);
        }

        for (Map.Entry<String, Integer> entry : counts.entrySet()) {
            Chip chip = new Chip(requireContext());
            chip.setText(Modules.title(entry.getKey()) + " (" + entry.getValue() + ")");
            chip.setCheckable(false);
            chip.setClickable(true);
            chip.setOnClickListener(v -> openWeakDrill(entry.getKey()));
            weakChips.addView(chip);
        }
    }

    private void openWeakDrill(String module) {
        StatsRepository.get(requireContext()).loadWeakKeys(module, keys -> {
            if (!isAdded() || getView() == null || keys == null || keys.isEmpty()) {
                return;
            }
            startActivity(PracticeActivity.newIntent(
                    requireContext(), module, PracticeMode.MCQ,
                    "mix", "mix", 0, keys));
        });
    }

    private void openSingleWeakCard(WeakCardRow row) {
        startActivity(PracticeActivity.newIntent(
                requireContext(), row.module, PracticeMode.MCQ,
                "mix", "mix", 0, Collections.singletonList(row.cardKey)));
    }
}

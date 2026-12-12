package com.deadx.sscquickpractice.ui.home;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.deadx.sscquickpractice.MainActivity;
import com.deadx.sscquickpractice.R;
import com.deadx.sscquickpractice.data.model.ModuleAccuracy;
import com.deadx.sscquickpractice.data.model.ProgressData;
import com.deadx.sscquickpractice.data.model.StudyTopic;
import com.deadx.sscquickpractice.data.model.WeakCardRow;
import com.deadx.sscquickpractice.data.repository.StatsRepository;
import com.deadx.sscquickpractice.data.repository.TopicCatalog;
import com.deadx.sscquickpractice.ui.module.ModuleActivity;
import com.deadx.sscquickpractice.ui.practice.PracticeActivity;
import com.deadx.sscquickpractice.ui.settings.SettingsActivity;
import com.deadx.sscquickpractice.util.Modules;
import com.deadx.sscquickpractice.util.PracticeMode;
import com.deadx.sscquickpractice.util.PrefsManager;
import com.deadx.sscquickpractice.util.SubjectCategory;
import com.google.android.material.progressindicator.LinearProgressIndicator;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

public class HomeFragment extends Fragment {

    private static final int DAILY_GOAL_TARGET = 20;

    private static final String[] TIPS = {
            "35² → 3 × 4 = 12, append 25 → 1225",
            "1/7 → 14 2/7% (0.142857 repeating cycle)",
            "1/16 → 6 1/4% (0.0625, half of 1/8)",
            "EJOTY: E=5, J=10, O=15, T=20, Y=25",
            "Reverse position value = 27 − forward value",
            "48² = 2500 − 200 + 4 = 2304",
            "1/3 = 33 1/3%, 1/6 = 16 2/3% (half of 1/3)",
            "12³ = 1728 — a dozen cubed",
            "Opposite letters always add up to 27: A↔Z, M↔N"
    };

    private TextView streakValue;
    private TextView todayValue;
    private TextView dailyGoalCount;
    private LinearProgressIndicator dailyGoalBar;
    private TextView dailyGoalHint;

    private TextView continueIcon;
    private TextView continueBadge;
    private TextView continueTitle;
    private TextView continueSubtitle;
    private String continueModule = Modules.ANALOGY;
    private String continueCategoryId = null;

    private TextView quickWeakSub;
    private TextView quickRapidTitle;
    private List<WeakCardRow> latestWeakCards = new ArrayList<>();

    private LinearLayout subjectsRow1;
    private LinearLayout subjectsRow2;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_home, container, false);

        streakValue = view.findViewById(R.id.streak_value);
        todayValue = view.findViewById(R.id.today_value);
        dailyGoalCount = view.findViewById(R.id.daily_goal_count);
        dailyGoalBar = view.findViewById(R.id.daily_goal_bar);
        dailyGoalHint = view.findViewById(R.id.daily_goal_hint);

        continueIcon = view.findViewById(R.id.continue_icon);
        continueBadge = view.findViewById(R.id.continue_badge);
        continueTitle = view.findViewById(R.id.continue_title);
        continueSubtitle = view.findViewById(R.id.continue_subtitle);

        quickWeakSub = view.findViewById(R.id.quick_weak_sub);
        quickRapidTitle = view.findViewById(R.id.quick_rapid_title);
        subjectsRow1 = view.findViewById(R.id.subjects_row_1);
        subjectsRow2 = view.findViewById(R.id.subjects_row_2);

        TextView tipText = view.findViewById(R.id.tip_text);
        int dayOfYear = Calendar.getInstance().get(Calendar.DAY_OF_YEAR);
        tipText.setText(TIPS[dayOfYear % TIPS.length]);

        view.findViewById(R.id.btn_home_settings).setOnClickListener(v ->
                startActivity(SettingsActivity.newIntent(requireContext())));

        view.findViewById(R.id.card_continue_learning).setOnClickListener(v ->
                startActivity(ModuleActivity.newIntent(requireContext(), continueModule, continueCategoryId)));

        view.findViewById(R.id.card_quick_weak).setOnClickListener(v -> onQuickWeakClicked());

        view.findViewById(R.id.card_quick_rapid).setOnClickListener(v ->
                startActivity(PracticeActivity.newIntent(
                        requireContext(), Modules.TABLES, PracticeMode.RAPID_FIRE,
                        "mix", "mix", 0, null)));

        view.findViewById(R.id.btn_home_view_all_study).setOnClickListener(v -> {
            if (getActivity() instanceof MainActivity) {
                ((MainActivity) getActivity()).openStudySubject(null);
            }
        });

        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        bindContinueCard();
        quickRapidTitle.setText("⚡ " + PrefsManager.getRapidFireSeconds(requireContext()) + "s Rapid Fire");
        loadProgress();
    }

    private void bindContinueCard() {
        String savedModule = PrefsManager.getLastStudiedModule(requireContext());
        String savedCat = PrefsManager.getLastStudiedCategoryId(requireContext());
        String savedTitle = PrefsManager.getLastStudiedTitle(requireContext());

        if (savedModule.isEmpty()) {
            com.deadx.sscquickpractice.data.repository.AnalogyRepository analogyRepo =
                    com.deadx.sscquickpractice.data.repository.AnalogyRepository.get(requireContext());
            continueModule = Modules.ANALOGY;
            continueCategoryId = null;
            continueIcon.setText(Modules.emoji(Modules.ANALOGY));
            continueBadge.setText("START HERE");
            continueTitle.setText(Modules.title(Modules.ANALOGY));
            continueSubtitle.setText(analogyRepo.getStudyChartCategories().size()
                    + " study charts · " + analogyRepo.getPyqSetCategories().size() + " SSC PYQ sets");
            return;
        }

        continueModule = savedModule;
        continueCategoryId = savedCat.isEmpty() ? null : savedCat;
        StudyTopic topic = TopicCatalog.findTopic(requireContext(), continueModule, continueCategoryId);
        continueBadge.setText("CONTINUE STUDYING");
        if (topic != null) {
            continueIcon.setText(topic.icon);
            continueTitle.setText(topic.title);
            continueSubtitle.setText(topic.subject.title + " · " + topic.subtitle);
        } else {
            continueIcon.setText(Modules.emoji(continueModule));
            continueTitle.setText(savedTitle.isEmpty() ? Modules.title(continueModule) : savedTitle);
            continueSubtitle.setText(Modules.subtitle(continueModule));
        }
    }

    private void loadProgress() {
        StatsRepository.get(requireContext()).loadProgress(data -> {
            if (!isAdded() || getView() == null) {
                return;
            }
            bind(data);
        });
    }

    private void bind(ProgressData data) {
        streakValue.setText(data.streakDays + "d streak");
        todayValue.setText(getString(R.string.today_cards, data.todayAttempted));

        int today = data.todayAttempted;
        dailyGoalCount.setText(today + " / " + DAILY_GOAL_TARGET + " cards");
        dailyGoalBar.setProgressCompat(Math.min(today, DAILY_GOAL_TARGET), true);
        if (today >= DAILY_GOAL_TARGET) {
            dailyGoalHint.setText("Daily goal complete! Great consistency.");
        } else {
            int remaining = DAILY_GOAL_TARGET - today;
            dailyGoalHint.setText(remaining + " more cards to hit today's SSC goal");
        }

        latestWeakCards = data.weakCards != null ? data.weakCards : new ArrayList<>();
        if (latestWeakCards.isEmpty()) {
            quickWeakSub.setText("All caught up · Start quiz");
        } else {
            quickWeakSub.setText(latestWeakCards.size() + " weak cards to revise");
        }

        bindSubjectCards(data);
    }

    private void bindSubjectCards(ProgressData data) {
        subjectsRow1.removeAllViews();
        subjectsRow2.removeAllViews();
        LayoutInflater inflater = LayoutInflater.from(requireContext());

        SubjectCategory[] categories = SubjectCategory.values();
        for (int i = 0; i < categories.length; i++) {
            SubjectCategory subject = categories[i];
            LinearLayout parent = i < 2 ? subjectsRow1 : subjectsRow2;
            View card = inflater.inflate(R.layout.item_subject_card, parent, false);

            TextView icon = card.findViewById(R.id.subject_icon);
            TextView count = card.findViewById(R.id.subject_count);
            TextView title = card.findViewById(R.id.subject_title);
            TextView subtitle = card.findViewById(R.id.subject_subtitle);
            LinearProgressIndicator bar = card.findViewById(R.id.subject_progress_bar);
            TextView mastery = card.findViewById(R.id.subject_mastery);

            List<StudyTopic> topics = TopicCatalog.getTopicsForSubject(requireContext(), subject);
            int completed = 0;
            int totalAccuracyPct = 0;
            int attemptedTopics = 0;
            for (StudyTopic topic : topics) {
                if (TopicCatalog.isTopicCompleted(requireContext(), topic)) {
                    completed++;
                }
                ModuleAccuracy acc = data.accuracyByModule.get(topic.module);
                if (acc != null && acc.totalCount > 0) {
                    totalAccuracyPct += acc.percent();
                    attemptedTopics++;
                }
            }

            int totalTopics = topics.size();
            int studiedPct = totalTopics > 0 ? Math.round((completed * 100f) / totalTopics) : 0;

            icon.setText(subject.emoji);
            count.setText(totalTopics + (totalTopics == 1 ? " topic" : " topics"));
            title.setText(subject.shortTitle);
            subtitle.setText(subject.description);
            bar.setProgress(studiedPct);

            if (attemptedTopics > 0) {
                int avgAcc = Math.round(totalAccuracyPct / (float) attemptedTopics);
                mastery.setText(completed + "/" + totalTopics + " studied · " + avgAcc + "% acc");
            } else {
                mastery.setText(completed + "/" + totalTopics + " studied");
            }

            card.setOnClickListener(v -> {
                if (getActivity() instanceof MainActivity) {
                    ((MainActivity) getActivity()).openStudySubject(subject);
                }
            });

            parent.addView(card);
        }
    }

    private void onQuickWeakClicked() {
        if (latestWeakCards.isEmpty()) {
            if (getActivity() instanceof MainActivity) {
                ((MainActivity) getActivity()).openPracticeTab(null, null, PracticeMode.MCQ);
            }
            return;
        }
        String targetModule = latestWeakCards.get(0).module;
        StatsRepository.get(requireContext()).loadWeakKeys(targetModule, keys -> {
            if (!isAdded() || getView() == null) {
                return;
            }
            if (keys == null || keys.isEmpty()) {
                return;
            }
            startActivity(PracticeActivity.newIntent(
                    requireContext(), targetModule, PracticeMode.MCQ,
                    "mix", "mix", 0, keys));
        });
    }
}

package com.deadx.sscquickpractice.ui.practice;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.deadx.sscquickpractice.R;
import com.deadx.sscquickpractice.data.model.StudyTopic;
import com.deadx.sscquickpractice.data.repository.StatsRepository;
import com.deadx.sscquickpractice.data.repository.TopicCatalog;
import com.deadx.sscquickpractice.ui.module.ModuleActivity;
import com.deadx.sscquickpractice.ui.settings.SettingsActivity;
import com.deadx.sscquickpractice.util.Modules;
import com.deadx.sscquickpractice.util.PracticeMode;
import com.deadx.sscquickpractice.util.PrefsManager;
import com.deadx.sscquickpractice.util.SubjectCategory;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.textfield.MaterialAutoCompleteTextView;

import java.util.ArrayList;
import java.util.List;

public class PracticeHubFragment extends Fragment {

    private static final String ARG_MODULE = "arg_module";
    private static final String ARG_CATEGORY_ID = "arg_category_id";
    private static final String ARG_MODE = "arg_mode";

    private SubjectCategory selectedSubject = null;
    private List<StudyTopic> availableTopics = new ArrayList<>();
    private StudyTopic selectedTopic;
    private String selectedMode = PracticeMode.MCQ;
    private String selectedFocus = "mix";
    private int selectedSize = 20;
    private List<String> weakKeysForSelected = new ArrayList<>();

    private ChipGroup subjectChips;
    private MaterialAutoCompleteTextView topicDropdown;
    private TextView topicIcon;
    private TextView topicTitle;
    private TextView topicMeta;
    private MaterialCardView cardMcq;
    private MaterialCardView cardRapid;
    private TextView rapidSubText;
    private TextView rapidHint;
    private ChipGroup sizeChips;
    private View focusSection;
    private ChipGroup focusChips;
    private View timerSection;
    private ChipGroup timerChips;
    private MaterialButton weakButton;
    private MaterialButton startButton;

    public static PracticeHubFragment newInstance(@Nullable String module,
                                                  @Nullable String categoryId,
                                                  @Nullable String mode) {
        PracticeHubFragment fragment = new PracticeHubFragment();
        Bundle args = new Bundle();
        if (module != null) {
            args.putString(ARG_MODULE, module);
        }
        if (categoryId != null) {
            args.putString(ARG_CATEGORY_ID, categoryId);
        }
        if (mode != null) {
            args.putString(ARG_MODE, mode);
        }
        fragment.setArguments(args);
        return fragment;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_practice_hub, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        subjectChips = view.findViewById(R.id.practice_subject_chips);
        topicDropdown = view.findViewById(R.id.practice_topic_dropdown);
        topicIcon = view.findViewById(R.id.practice_topic_icon);
        topicTitle = view.findViewById(R.id.practice_topic_title);
        topicMeta = view.findViewById(R.id.practice_topic_meta);
        cardMcq = view.findViewById(R.id.card_mode_mcq);
        cardRapid = view.findViewById(R.id.card_mode_rapid);
        rapidSubText = view.findViewById(R.id.text_rapid_mode_sub);
        rapidHint = view.findViewById(R.id.practice_rapid_hint);
        sizeChips = view.findViewById(R.id.practice_size_chips);
        focusSection = view.findViewById(R.id.practice_focus_section);
        focusChips = view.findViewById(R.id.practice_focus_chips);
        timerSection = view.findViewById(R.id.practice_timer_section);
        timerChips = view.findViewById(R.id.practice_timer_chips);
        weakButton = view.findViewById(R.id.btn_practice_weak);
        startButton = view.findViewById(R.id.btn_start_practice);

        view.findViewById(R.id.btn_practice_settings).setOnClickListener(v ->
                startActivity(SettingsActivity.newIntent(requireContext())));

        view.findViewById(R.id.btn_practice_view_chart).setOnClickListener(v -> {
            if (selectedTopic != null) {
                startActivity(ModuleActivity.newIntent(
                        requireContext(), selectedTopic.module, selectedTopic.categoryId));
            }
        });

        applyInitialArgs();
        setupSubjectChips();
        setupTopicDropdown();
        setupModeCards();
        setupSizeChips();
        setupTimerChips();

        weakButton.setOnClickListener(v -> {
            if (selectedTopic == null || weakKeysForSelected.isEmpty()) {
                return;
            }
            startActivity(PracticeActivity.newIntent(
                    requireContext(), selectedTopic.module, PracticeMode.MCQ,
                    "mix", "mix", 0, weakKeysForSelected, selectedTopic.categoryId));
        });

        startButton.setOnClickListener(v -> {
            if (selectedTopic == null) {
                return;
            }
            startActivity(PracticeActivity.newIntent(
                    requireContext(), selectedTopic.module, selectedMode,
                    selectedFocus, "mix", selectedSize, null, selectedTopic.categoryId));
        });

        reloadTopicsAndSelect(selectedTopic != null ? selectedTopic.module : null,
                selectedTopic != null ? selectedTopic.categoryId : null);
    }

    @Override
    public void onResume() {
        super.onResume();
        refreshWeakCount();
        syncTimerChips();
    }

    public void applySelection(@Nullable String module,
                               @Nullable String categoryId,
                               @Nullable String mode) {
        if (mode != null) {
            selectedMode = PracticeMode.RAPID_FIRE.equals(mode)
                    ? PracticeMode.RAPID_FIRE : PracticeMode.MCQ;
        }
        selectedSubject = null;
        if (subjectChips != null) {
            subjectChips.check(R.id.pchip_sub_all);
            reloadTopicsAndSelect(module, categoryId);
        }
    }

    private void applyInitialArgs() {
        Bundle args = getArguments();
        if (args == null) {
            String lastMod = PrefsManager.getLastStudiedModule(requireContext());
            String lastCat = PrefsManager.getLastStudiedCategoryId(requireContext());
            if (!lastMod.isEmpty()) {
                selectedTopic = TopicCatalog.findTopic(
                        requireContext(), lastMod, lastCat.isEmpty() ? null : lastCat);
            }
            return;
        }
        String module = args.getString(ARG_MODULE);
        String catId = args.getString(ARG_CATEGORY_ID);
        String mode = args.getString(ARG_MODE);
        if (mode != null) {
            selectedMode = PracticeMode.RAPID_FIRE.equals(mode)
                    ? PracticeMode.RAPID_FIRE : PracticeMode.MCQ;
        }
        if (module != null) {
            selectedTopic = TopicCatalog.findTopic(requireContext(), module, catId);
        }
    }

    private void setupSubjectChips() {
        subjectChips.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (checkedIds.isEmpty()) {
                return;
            }
            int id = checkedIds.get(0);
            if (id == R.id.pchip_sub_quant) {
                selectedSubject = SubjectCategory.QUANT;
            } else if (id == R.id.pchip_sub_reasoning) {
                selectedSubject = SubjectCategory.REASONING;
            } else if (id == R.id.pchip_sub_science) {
                selectedSubject = SubjectCategory.SCIENCE;
            } else if (id == R.id.pchip_sub_gk) {
                selectedSubject = SubjectCategory.GK;
            } else {
                selectedSubject = null;
            }
            reloadTopicsAndSelect(null, null);
        });
    }

    private void setupTopicDropdown() {
        topicDropdown.setOnItemClickListener((parent, view, position, id) -> {
            if (position >= 0 && position < availableTopics.size()) {
                onTopicSelected(availableTopics.get(position));
            }
        });
    }

    private void reloadTopicsAndSelect(@Nullable String targetModule, @Nullable String targetCategoryId) {
        availableTopics = TopicCatalog.getTopicsForSubject(requireContext(), selectedSubject);
        List<String> labels = new ArrayList<>();
        for (StudyTopic topic : availableTopics) {
            labels.add(topic.icon + "  " + topic.title);
        }
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                requireContext(), android.R.layout.simple_dropdown_item_1line, labels);
        topicDropdown.setAdapter(adapter);

        StudyTopic match = null;
        if (targetModule != null) {
            for (StudyTopic topic : availableTopics) {
                if (topic.module.equals(targetModule)
                        && ((targetCategoryId == null && topic.categoryId == null)
                        || (targetCategoryId != null && targetCategoryId.equals(topic.categoryId)))) {
                    match = topic;
                    break;
                }
            }
        }
        if (match == null && !availableTopics.isEmpty()) {
            match = availableTopics.get(0);
        }
        if (match != null) {
            onTopicSelected(match);
        }
    }

    private void onTopicSelected(StudyTopic topic) {
        selectedTopic = topic;
        topicDropdown.setText(topic.icon + "  " + topic.title, false);
        topicIcon.setText(topic.icon);
        topicTitle.setText(topic.title);
        topicMeta.setText(topic.subject.title + " · " + topic.subtitle);

        if (!topic.supportsRapidFire && PracticeMode.RAPID_FIRE.equals(selectedMode)) {
            selectedMode = PracticeMode.MCQ;
        }
        updateModeCardStates();
        updateFocusChips();
        refreshWeakCount();
    }

    private void setupModeCards() {
        cardMcq.setOnClickListener(v -> {
            selectedMode = PracticeMode.MCQ;
            updateModeCardStates();
        });
        cardRapid.setOnClickListener(v -> {
            if (selectedTopic != null && selectedTopic.supportsRapidFire) {
                selectedMode = PracticeMode.RAPID_FIRE;
                updateModeCardStates();
            }
        });
    }

    private void updateModeCardStates() {
        int activeStroke = ContextCompat.getColor(requireContext(), R.color.navy);
        int idleStroke = ContextCompat.getColor(requireContext(), R.color.divider);
        int dp1 = Math.round(getResources().getDisplayMetrics().density);
        int dp2 = dp1 * 2;

        boolean rapidAllowed = selectedTopic != null && selectedTopic.supportsRapidFire;
        cardRapid.setEnabled(rapidAllowed);
        cardRapid.setAlpha(rapidAllowed ? 1f : 0.45f);
        rapidSubText.setText(rapidAllowed ? "Timed drill" : "Quant / Alpha");
        rapidHint.setVisibility(rapidAllowed ? View.GONE : View.VISIBLE);

        cardMcq.setStrokeColor(PracticeMode.MCQ.equals(selectedMode) ? activeStroke : idleStroke);
        cardMcq.setStrokeWidth(PracticeMode.MCQ.equals(selectedMode) ? dp2 : dp1);

        boolean rapidSelected = rapidAllowed && PracticeMode.RAPID_FIRE.equals(selectedMode);
        cardRapid.setStrokeColor(rapidSelected ? activeStroke : idleStroke);
        cardRapid.setStrokeWidth(rapidSelected ? dp2 : dp1);

        timerSection.setVisibility(rapidSelected ? View.VISIBLE : View.GONE);
        updateFocusChips();
    }

    private void setupSizeChips() {
        sizeChips.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (checkedIds.isEmpty()) {
                return;
            }
            int id = checkedIds.get(0);
            if (id == R.id.chip_size_10) {
                selectedSize = 10;
            } else if (id == R.id.chip_size_30) {
                selectedSize = 30;
            } else if (id == R.id.chip_size_all) {
                selectedSize = 0;
            } else {
                selectedSize = 20;
            }
        });
    }

    private void setupTimerChips() {
        syncTimerChips();
        timerChips.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (checkedIds.isEmpty()) {
                return;
            }
            int id = checkedIds.get(0);
            int secs = 60;
            if (id == R.id.pchip_timer_45) {
                secs = 45;
            } else if (id == R.id.pchip_timer_90) {
                secs = 90;
            }
            PrefsManager.setRapidFireSeconds(requireContext(), secs);
        });
    }

    private void syncTimerChips() {
        if (timerChips == null) {
            return;
        }
        int secs = PrefsManager.getRapidFireSeconds(requireContext());
        if (secs == 45) {
            timerChips.check(R.id.pchip_timer_45);
        } else if (secs == 90) {
            timerChips.check(R.id.pchip_timer_90);
        } else {
            timerChips.check(R.id.pchip_timer_60);
        }
    }

    private void updateFocusChips() {
        if (selectedTopic == null) {
            focusSection.setVisibility(View.GONE);
            selectedFocus = "mix";
            return;
        }
        String module = selectedTopic.module;
        String[][] options;
        if (Modules.ALPHABET.equals(module)) {
            options = new String[][]{
                    {"mix", "Mix"},
                    {"forward", "Forward (A→1)"},
                    {"reverse", "Reverse (27−n)"},
                    {"opposite", "Opposites"}
            };
        } else if (Modules.FRACTION.equals(module)) {
            options = new String[][]{
                    {"mix", "Mix"},
                    {"percent", "Percentage"},
                    {"decimal", "Decimal"},
                    {"reverse", "% → Fraction"}
            };
        } else if (Modules.POWER.equals(module)) {
            options = new String[][]{
                    {"mix", "Mix"},
                    {"square", "Squares"},
                    {"cube", "Cubes"},
                    {"root", "Square Roots"}
            };
        } else {
            focusSection.setVisibility(View.GONE);
            selectedFocus = "mix";
            return;
        }

        focusSection.setVisibility(View.VISIBLE);
        focusChips.setOnCheckedStateChangeListener(null);
        focusChips.removeAllViews();
        selectedFocus = "mix";

        for (int i = 0; i < options.length; i++) {
            String key = options[i][0];
            String label = options[i][1];
            Chip chip = new Chip(requireContext());
            chip.setId(View.generateViewId());
            chip.setText(label);
            chip.setCheckable(true);
            chip.setChecked(i == 0);
            chip.setTag(key);
            focusChips.addView(chip);
        }

        focusChips.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (checkedIds.isEmpty()) {
                return;
            }
            View checked = group.findViewById(checkedIds.get(0));
            if (checked != null && checked.getTag() instanceof String) {
                selectedFocus = (String) checked.getTag();
            }
        });
    }

    private void refreshWeakCount() {
        if (selectedTopic == null || weakButton == null) {
            return;
        }
        String module = selectedTopic.module;
        StatsRepository.get(requireContext()).loadWeakKeys(module, keys -> {
            if (!isAdded() || getView() == null) {
                return;
            }
            weakKeysForSelected = keys == null ? new ArrayList<>() : keys;
            if (weakKeysForSelected.isEmpty()) {
                weakButton.setVisibility(View.GONE);
            } else {
                weakButton.setVisibility(View.VISIBLE);
                weakButton.setText(getString(R.string.revise_weak, weakKeysForSelected.size()));
            }
        });
    }
}

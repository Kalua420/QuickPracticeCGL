package com.deadx.sscquickpractice.ui.study;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.deadx.sscquickpractice.R;
import com.deadx.sscquickpractice.data.model.ModuleAccuracy;
import com.deadx.sscquickpractice.data.model.StudyTopic;
import com.deadx.sscquickpractice.data.repository.StatsRepository;
import com.deadx.sscquickpractice.data.repository.TopicCatalog;
import com.deadx.sscquickpractice.ui.module.ModuleActivity;
import com.deadx.sscquickpractice.ui.practice.PracticeActivity;
import com.deadx.sscquickpractice.util.Modules;
import com.deadx.sscquickpractice.util.PracticeMode;
import com.deadx.sscquickpractice.util.SubjectCategory;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.textfield.TextInputEditText;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class StudyLibraryFragment extends Fragment {

    private static final String ARG_SUBJECT_ID = "arg_subject_id";
    private static final String KEY_SUBJECT_ID = "key_subject_id";
    private static final String KEY_FILTER_MODE = "key_filter_mode";
    private static final String KEY_SEARCH_QUERY = "key_search_query";

    private static final int FILTER_ALL = 0;
    private static final int FILTER_ANALOGY = 1;
    private static final int FILTER_TODO = 2;
    private static final int FILTER_DONE = 3;

    private SubjectCategory selectedSubject = null;
    private int filterMode = FILTER_ALL;
    private String searchQuery = "";
    private Map<String, ModuleAccuracy> accuracyMap = new LinkedHashMap<>();

    private ChipGroup subjectChips;
    private ChipGroup filterChips;
    private TextInputEditText searchInput;
    private TextView searchStatus;
    private RecyclerView topicsRecycler;
    private RecyclerView searchRecycler;
    private View emptyCard;

    private StudyLibraryAdapter libraryAdapter;
    private GlobalSearchAdapter searchAdapter;

    public static StudyLibraryFragment newInstance(@Nullable SubjectCategory subject) {
        StudyLibraryFragment fragment = new StudyLibraryFragment();
        if (subject != null) {
            Bundle args = new Bundle();
            args.putString(ARG_SUBJECT_ID, subject.id);
            fragment.setArguments(args);
        }
        return fragment;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_study_library, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        if (savedInstanceState != null) {
            selectedSubject = SubjectCategory.fromId(savedInstanceState.getString(KEY_SUBJECT_ID));
            filterMode = savedInstanceState.getInt(KEY_FILTER_MODE, FILTER_ALL);
            searchQuery = savedInstanceState.getString(KEY_SEARCH_QUERY, "");
        } else if (getArguments() != null) {
            selectedSubject = SubjectCategory.fromId(getArguments().getString(ARG_SUBJECT_ID));
        }

        subjectChips = view.findViewById(R.id.study_subject_chips);
        filterChips = view.findViewById(R.id.study_filter_chips);
        searchInput = view.findViewById(R.id.study_global_search);
        searchStatus = view.findViewById(R.id.study_search_status);
        topicsRecycler = view.findViewById(R.id.study_topics_recycler);
        searchRecycler = view.findViewById(R.id.study_search_recycler);
        emptyCard = view.findViewById(R.id.study_empty_card);

        topicsRecycler.setLayoutManager(new LinearLayoutManager(requireContext()));
        libraryAdapter = new StudyLibraryAdapter(new StudyLibraryAdapter.TopicActionListener() {
            @Override
            public void onStudyTopic(StudyTopic topic) {
                openStudy(topic);
            }

            @Override
            public void onQuizTopic(StudyTopic topic) {
                openQuiz(topic);
            }
        });
        topicsRecycler.setAdapter(libraryAdapter);

        searchRecycler.setLayoutManager(new LinearLayoutManager(requireContext()));
        searchAdapter = new GlobalSearchAdapter(hit -> openStudy(hit.topic));
        searchRecycler.setAdapter(searchAdapter);

        View settingsBtn = view.findViewById(R.id.btn_study_settings);
        if (settingsBtn != null) {
            settingsBtn.setOnClickListener(v ->
                    startActivity(com.deadx.sscquickpractice.ui.settings.SettingsActivity.newIntent(requireContext())));
        }

        setupSubjectChips();
        setupFilterChips();
        setupSearch(view);
        refreshContent();
    }

    @Override
    public void onResume() {
        super.onResume();
        StatsRepository.get(requireContext()).loadProgress(data -> {
            if (!isAdded() || getView() == null) {
                return;
            }
            accuracyMap = data.accuracyByModule != null ? data.accuracyByModule : new LinkedHashMap<>();
            refreshContent();
        });
    }

    @Override
    public void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putString(KEY_SUBJECT_ID, selectedSubject == null ? null : selectedSubject.id);
        outState.putInt(KEY_FILTER_MODE, filterMode);
        outState.putString(KEY_SEARCH_QUERY, searchQuery);
    }

    public void applySubjectFilter(@Nullable SubjectCategory subject) {
        selectedSubject = subject;
        if (subjectChips != null) {
            syncSubjectChipSelection();
        }
        refreshContent();
    }

    private void setupSubjectChips() {
        syncSubjectChipSelection();
        subjectChips.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (checkedIds.isEmpty()) {
                return;
            }
            int id = checkedIds.get(0);
            if (id == R.id.chip_sub_quant) {
                selectedSubject = SubjectCategory.QUANT;
            } else if (id == R.id.chip_sub_reasoning) {
                selectedSubject = SubjectCategory.REASONING;
            } else if (id == R.id.chip_sub_science) {
                selectedSubject = SubjectCategory.SCIENCE;
            } else if (id == R.id.chip_sub_gk) {
                selectedSubject = SubjectCategory.GK;
            } else {
                selectedSubject = null;
            }
            refreshContent();
        });
    }

    private void syncSubjectChipSelection() {
        if (selectedSubject == null) {
            subjectChips.check(R.id.chip_sub_all);
        } else {
            switch (selectedSubject) {
                case QUANT:
                    subjectChips.check(R.id.chip_sub_quant);
                    break;
                case REASONING:
                    subjectChips.check(R.id.chip_sub_reasoning);
                    break;
                case SCIENCE:
                    subjectChips.check(R.id.chip_sub_science);
                    break;
                case GK:
                    subjectChips.check(R.id.chip_sub_gk);
                    break;
            }
        }
    }

    private void setupFilterChips() {
        com.google.android.material.chip.Chip analogyChip =
                filterChips.findViewById(R.id.chip_filter_analogy);
        if (analogyChip != null) {
            int count = com.deadx.sscquickpractice.data.repository.AnalogyRepository
                    .get(requireContext()).getCategories().size();
            analogyChip.setText("Analogy (" + count + ")");
        }
        if (filterMode == FILTER_ANALOGY) {
            filterChips.check(R.id.chip_filter_analogy);
        } else if (filterMode == FILTER_TODO) {
            filterChips.check(R.id.chip_filter_todo);
        } else if (filterMode == FILTER_DONE) {
            filterChips.check(R.id.chip_filter_done);
        } else {
            filterChips.check(R.id.chip_filter_all);
        }

        filterChips.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (checkedIds.isEmpty()) {
                return;
            }
            int id = checkedIds.get(0);
            if (id == R.id.chip_filter_analogy) {
                filterMode = FILTER_ANALOGY;
            } else if (id == R.id.chip_filter_todo) {
                filterMode = FILTER_TODO;
            } else if (id == R.id.chip_filter_done) {
                filterMode = FILTER_DONE;
            } else {
                filterMode = FILTER_ALL;
            }
            refreshContent();
        });
    }

    private void setupSearch(View root) {
        if (!searchQuery.isEmpty()) {
            searchInput.setText(searchQuery);
        }
        searchInput.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                searchQuery = s == null ? "" : s.toString();
                refreshContent();
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });

        root.findViewById(R.id.btn_study_reset_filters).setOnClickListener(v -> {
            searchQuery = "";
            searchInput.setText("");
            selectedSubject = null;
            filterMode = FILTER_ALL;
            syncSubjectChipSelection();
            filterChips.check(R.id.chip_filter_all);
            refreshContent();
        });
    }

    private void refreshContent() {
        if (topicsRecycler == null) {
            return;
        }
        String trimmed = searchQuery == null ? "" : searchQuery.trim();
        if (!trimmed.isEmpty()) {
            topicsRecycler.setVisibility(View.GONE);
            List<TopicCatalog.GlobalSearchHit> hits =
                    TopicCatalog.searchAll(requireContext(), trimmed, selectedSubject);
            searchStatus.setVisibility(View.VISIBLE);
            searchStatus.setText(hits.size() + (hits.size() == 1 ? " matching entry" : " matching entries"));
            if (hits.isEmpty()) {
                searchRecycler.setVisibility(View.GONE);
                emptyCard.setVisibility(View.VISIBLE);
            } else {
                emptyCard.setVisibility(View.GONE);
                searchRecycler.setVisibility(View.VISIBLE);
                searchAdapter.submitHits(hits);
            }
            return;
        }

        searchStatus.setVisibility(View.GONE);
        searchRecycler.setVisibility(View.GONE);

        List<StudyTopic> filtered = new ArrayList<>();
        for (StudyTopic topic : TopicCatalog.getTopicsForSubject(requireContext(), selectedSubject)) {
            if (filterMode == FILTER_ANALOGY && !topic.isAnalogyCategory) {
                continue;
            }
            boolean done = TopicCatalog.isTopicCompleted(requireContext(), topic);
            if (filterMode == FILTER_TODO && done) {
                continue;
            }
            if (filterMode == FILTER_DONE && !done) {
                continue;
            }
            filtered.add(topic);
        }

        if (filtered.isEmpty()) {
            topicsRecycler.setVisibility(View.GONE);
            emptyCard.setVisibility(View.VISIBLE);
            return;
        }

        emptyCard.setVisibility(View.GONE);
        topicsRecycler.setVisibility(View.VISIBLE);

        Map<SubjectCategory, List<StudyTopic>> grouped = new LinkedHashMap<>();
        for (SubjectCategory cat : SubjectCategory.values()) {
            grouped.put(cat, new ArrayList<>());
        }
        for (StudyTopic topic : filtered) {
            List<StudyTopic> bucket = grouped.get(topic.subject);
            if (bucket != null) {
                bucket.add(topic);
            }
        }

        List<StudyLibraryAdapter.RowItem> rows = new ArrayList<>();
        for (Map.Entry<SubjectCategory, List<StudyTopic>> entry : grouped.entrySet()) {
            List<StudyTopic> list = entry.getValue();
            if (!list.isEmpty()) {
                rows.add(StudyLibraryAdapter.RowItem.header(entry.getKey(), list.size()));
                for (StudyTopic topic : list) {
                    rows.add(StudyLibraryAdapter.RowItem.topic(topic));
                }
            }
        }
        libraryAdapter.submitItems(rows, accuracyMap);
    }

    private void openStudy(StudyTopic topic) {
        startActivity(ModuleActivity.newIntent(requireContext(), topic.module, topic.categoryId));
    }

    private void openQuiz(StudyTopic topic) {
        int size = Modules.ALPHABET.equals(topic.module) ? 26 : 20;
        startActivity(PracticeActivity.newIntent(
                requireContext(), topic.module, PracticeMode.MCQ,
                "mix", "mix", size, null, topic.categoryId));
    }
}

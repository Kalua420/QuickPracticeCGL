package com.deadx.sscquickpractice.ui.module;

import android.content.res.ColorStateList;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.core.widget.NestedScrollView;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.deadx.sscquickpractice.R;
import com.deadx.sscquickpractice.data.model.AnalogyCategory;
import com.deadx.sscquickpractice.data.model.AnalogyExample;
import com.deadx.sscquickpractice.data.repository.AnalogyRepository;
import com.deadx.sscquickpractice.util.PrefsManager;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class AnalogyDetailFragment extends Fragment {

    private static final String ARG_CATEGORY_ID = "arg_category_id";
    private static final String KEY_CURRENT_CATEGORY_ID = "key_current_category_id";
    private static final String KEY_SEARCH_QUERY = "key_detail_search_query";
    private static final String KEY_STACKED_MODE = "key_stacked_mode";

    private AnalogyRepository repository;
    private List<AnalogyCategory> allCategories = new ArrayList<>();
    private int currentIndex = 0;
    private String currentQuery = "";
    private boolean stackedMode = false;
    private boolean updatingSearchProgrammatically = false;

    private NestedScrollView scrollView;
    private MaterialButton btnMarkCompleted;
    private TextView categoryBadge;
    private TextView categoryTitle;
    private TextView keyConceptText;
    private View examNoteCard;
    private TextView examNoteText;
    private TextInputEditText searchInput;
    private TextView exampleCountText;
    private MaterialButton btnToggleViewMode;
    private MaterialButton btnQuizCategory;
    private TextView colAHeader;
    private TextView colBHeader;
    private View tableCard;
    private RecyclerView tableRecycler;
    private RecyclerView stackedRecycler;
    private View emptyCard;
    private MaterialButton btnPrev;
    private TextView navIndicator;
    private MaterialButton btnNext;

    private com.google.android.material.chip.ChipGroup categoryChipsGroup;
    private android.widget.HorizontalScrollView categoryChipsScroll;
    private final List<com.google.android.material.chip.Chip> categoryChips = new ArrayList<>();
    private AnalogyExampleAdapter tableAdapter;
    private AnalogyExampleAdapter stackedAdapter;

    public static AnalogyDetailFragment newInstance(String categoryId) {
        Bundle args = new Bundle();
        args.putString(ARG_CATEGORY_ID, categoryId);
        AnalogyDetailFragment fragment = new AnalogyDetailFragment();
        fragment.setArguments(args);
        return fragment;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_analogy_detail, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        repository = AnalogyRepository.get(requireContext());
        allCategories = repository.getCategories();

        String initialId = requireArguments().getString(ARG_CATEGORY_ID, "");
        if (savedInstanceState != null) {
            initialId = savedInstanceState.getString(KEY_CURRENT_CATEGORY_ID, initialId);
            currentQuery = savedInstanceState.getString(KEY_SEARCH_QUERY, "");
            stackedMode = savedInstanceState.getBoolean(KEY_STACKED_MODE, false);
        } else {
            stackedMode = getResources().getConfiguration().screenWidthDp < 340;
        }

        int resolvedIndex = repository.getCategoryIndex(initialId);
        currentIndex = resolvedIndex >= 0 ? resolvedIndex : 0;

        scrollView = view.findViewById(R.id.analogy_detail_scroll);
        btnMarkCompleted = view.findViewById(R.id.btn_mark_completed);
        categoryBadge = view.findViewById(R.id.detail_category_badge);
        categoryTitle = view.findViewById(R.id.detail_category_title);
        keyConceptText = view.findViewById(R.id.detail_key_concept);
        examNoteCard = view.findViewById(R.id.detail_exam_note_card);
        examNoteText = view.findViewById(R.id.detail_exam_note);
        searchInput = view.findViewById(R.id.analogy_detail_search_input);
        exampleCountText = view.findViewById(R.id.detail_example_count);
        btnToggleViewMode = view.findViewById(R.id.btn_toggle_view_mode);
        btnQuizCategory = view.findViewById(R.id.btn_detail_quiz_category);
        colAHeader = view.findViewById(R.id.detail_col_a_header);
        colBHeader = view.findViewById(R.id.detail_col_b_header);
        tableCard = view.findViewById(R.id.detail_table_card);
        tableRecycler = view.findViewById(R.id.detail_table_recycler);
        stackedRecycler = view.findViewById(R.id.detail_stacked_recycler);
        emptyCard = view.findViewById(R.id.analogy_detail_empty);
        btnPrev = view.findViewById(R.id.btn_prev_category);
        navIndicator = view.findViewById(R.id.detail_nav_indicator);
        btnNext = view.findViewById(R.id.btn_next_category);
        categoryChipsGroup = view.findViewById(R.id.detail_category_chips);
        categoryChipsScroll = view.findViewById(R.id.detail_category_chips_scroll);

        tableRecycler.setLayoutManager(new LinearLayoutManager(requireContext()));
        tableAdapter = new AnalogyExampleAdapter(AnalogyExampleAdapter.MODE_TABLE);
        tableRecycler.setAdapter(tableAdapter);

        stackedRecycler.setLayoutManager(new LinearLayoutManager(requireContext()));
        stackedAdapter = new AnalogyExampleAdapter(AnalogyExampleAdapter.MODE_STACKED);
        stackedRecycler.setAdapter(stackedAdapter);

        setupCategoryChips();

        view.findViewById(R.id.btn_back_to_categories).setOnClickListener(v -> {
            if (getActivity() instanceof ModuleActivity) {
                ((ModuleActivity) getActivity()).returnToAnalogyDashboard();
            }
        });

        btnMarkCompleted.setOnClickListener(v -> toggleCompleted());

        btnQuizCategory.setOnClickListener(v -> launchCategoryPractice());

        btnToggleViewMode.setOnClickListener(v -> {
            stackedMode = !stackedMode;
            renderExamples();
        });

        if (!currentQuery.isEmpty()) {
            updatingSearchProgrammatically = true;
            searchInput.setText(currentQuery);
            updatingSearchProgrammatically = false;
        }

        searchInput.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (updatingSearchProgrammatically) {
                    return;
                }
                currentQuery = s == null ? "" : s.toString();
                renderExamples();
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });

        view.findViewById(R.id.btn_detail_empty_clear).setOnClickListener(v -> clearSearch());

        btnPrev.setOnClickListener(v -> {
            if (currentIndex > 0) {
                switchToCategory(currentIndex - 1);
            }
        });

        btnNext.setOnClickListener(v -> {
            if (currentIndex < allCategories.size() - 1) {
                switchToCategory(currentIndex + 1);
            }
        });

        bindCurrentCategory();
    }

    private void setupCategoryChips() {
        if (categoryChipsGroup == null) {
            return;
        }
        categoryChipsGroup.removeAllViews();
        categoryChips.clear();
        for (int i = 0; i < allCategories.size(); i++) {
            AnalogyCategory cat = allCategories.get(i);
            com.google.android.material.chip.Chip chip =
                    new com.google.android.material.chip.Chip(requireContext());
            chip.setCheckable(true);
            String shortTitle = cat.title;
            if (shortTitle.startsWith("SSC PYQs: ")) {
                shortTitle = "PYQ " + shortTitle.substring("SSC PYQs: ".length());
            } else if (shortTitle.startsWith("CGL Mains: ")) {
                shortTitle = shortTitle.substring("CGL Mains: ".length());
            }
            int paren = shortTitle.indexOf('(');
            if (paren > 6) {
                shortTitle = shortTitle.substring(0, paren).trim();
            }
            int amp = shortTitle.indexOf('&');
            if (amp > 0 && !cat.isPyqSet) {
                shortTitle = shortTitle.substring(0, amp).trim();
            }
            int slash = shortTitle.indexOf('/');
            if (slash > 0 && !cat.isPyqSet) {
                shortTitle = shortTitle.substring(0, slash).trim();
            }
            chip.setText((i + 1) + ". " + shortTitle);
            chip.setTextSize(12f);
            final int targetIndex = i;
            chip.setOnClickListener(v -> {
                if (targetIndex != currentIndex) {
                    switchToCategory(targetIndex);
                }
            });
            categoryChipsGroup.addView(chip);
            categoryChips.add(chip);
        }
    }

    private void launchCategoryPractice() {
        if (allCategories.isEmpty() || currentIndex >= allCategories.size()) {
            return;
        }
        AnalogyCategory category = allCategories.get(currentIndex);
        if (getActivity() instanceof ModuleActivity) {
            ((ModuleActivity) getActivity()).launchPractice(
                    com.deadx.sscquickpractice.util.PracticeMode.MCQ, category.id);
        }
    }

    @Override
    public void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        if (!allCategories.isEmpty() && currentIndex < allCategories.size()) {
            outState.putString(KEY_CURRENT_CATEGORY_ID, allCategories.get(currentIndex).id);
        }
        outState.putString(KEY_SEARCH_QUERY, currentQuery);
        outState.putBoolean(KEY_STACKED_MODE, stackedMode);
    }

    private void switchToCategory(int newIndex) {
        currentIndex = newIndex;
        clearSearchSilently();
        bindCurrentCategory();
        if (scrollView != null) {
            scrollView.scrollTo(0, 0);
        }
    }

    private void clearSearch() {
        currentQuery = "";
        updatingSearchProgrammatically = true;
        searchInput.setText("");
        updatingSearchProgrammatically = false;
        renderExamples();
    }

    private void clearSearchSilently() {
        currentQuery = "";
        updatingSearchProgrammatically = true;
        if (searchInput != null) {
            searchInput.setText("");
        }
        updatingSearchProgrammatically = false;
    }

    private void bindCurrentCategory() {
        if (allCategories.isEmpty()) {
            return;
        }
        AnalogyCategory category = allCategories.get(currentIndex);
        int total = allCategories.size();
        int number = currentIndex + 1;

        categoryBadge.setText(String.format(Locale.ROOT, "%s %d OF %d · %s",
                category.isPyqSet ? "PYQ SET" : "CATEGORY",
                number, total, category.badge.toUpperCase(Locale.ROOT)));
        categoryTitle.setText(category.icon + " " + category.title);
        keyConceptText.setText(category.keyConcept);

        if (colAHeader != null && colBHeader != null) {
            colAHeader.setText(category.isPyqSet ? "SSC PYQ" : "TERM A");
            colBHeader.setText(category.isPyqSet ? "ANSWER & LOGIC" : "TERM B");
        }
        if (btnQuizCategory != null) {
            btnQuizCategory.setText(category.isPyqSet ? "Practice PYQs (4 Options)" : "Quiz This Category");
        }

        if (category.hasExamNote()) {
            examNoteCard.setVisibility(View.VISIBLE);
            examNoteText.setText(category.examNote);
        } else {
            examNoteCard.setVisibility(View.GONE);
        }

        if (getActivity() instanceof ModuleActivity) {
            ((ModuleActivity) getActivity()).updateAnalogyDetailSubtitle(
                    (category.isPyqSet ? "PYQ Set " : "Category ") + number + " of " + total
                            + " · " + category.examples.size()
                            + (category.isPyqSet ? " questions" : " pairs"));
        }
        PrefsManager.saveLastStudied(
                requireContext(),
                com.deadx.sscquickpractice.util.Modules.ANALOGY,
                category.id,
                category.title);

        if (currentIndex < categoryChips.size()) {
            com.google.android.material.chip.Chip activeChip = categoryChips.get(currentIndex);
            activeChip.setChecked(true);
            if (categoryChipsScroll != null) {
                activeChip.post(() -> {
                    if (categoryChipsScroll != null) {
                        int scrollX = Math.max(0, activeChip.getLeft() - 32);
                        categoryChipsScroll.smoothScrollTo(scrollX, 0);
                    }
                });
            }
        }

        navIndicator.setText(number + " / " + total);
        btnPrev.setEnabled(currentIndex > 0);
        btnPrev.setAlpha(currentIndex > 0 ? 1f : 0.45f);
        btnNext.setEnabled(currentIndex < total - 1);
        btnNext.setAlpha(currentIndex < total - 1 ? 1f : 0.45f);

        updateCompletedButton(category);
        renderExamples();
    }

    private void toggleCompleted() {
        if (allCategories.isEmpty()) {
            return;
        }
        AnalogyCategory category = allCategories.get(currentIndex);
        boolean currentlyCompleted = PrefsManager.isAnalogyCategoryCompleted(
                requireContext(), category.id);
        PrefsManager.setAnalogyCategoryCompleted(requireContext(), category.id, !currentlyCompleted);
        updateCompletedButton(category);
    }

    private void updateCompletedButton(AnalogyCategory category) {
        boolean completed = PrefsManager.isAnalogyCategoryCompleted(
                requireContext(), category.id);
        if (completed) {
            btnMarkCompleted.setText("Completed ✓");
            btnMarkCompleted.setTextColor(
                    ContextCompat.getColor(requireContext(), R.color.correct_green));
            btnMarkCompleted.setBackgroundTintList(ColorStateList.valueOf(
                    ContextCompat.getColor(requireContext(), R.color.correct_bg)));
        } else {
            btnMarkCompleted.setText("Mark as Completed");
            btnMarkCompleted.setTextColor(
                    ContextCompat.getColor(requireContext(), R.color.navy_dark));
            btnMarkCompleted.setBackgroundTintList(ColorStateList.valueOf(
                    ContextCompat.getColor(requireContext(), R.color.icon_background)));
        }
    }

    private void renderExamples() {
        if (allCategories.isEmpty()) {
            return;
        }
        AnalogyCategory category = allCategories.get(currentIndex);
        String query = currentQuery == null ? "" : currentQuery.trim().toLowerCase(Locale.ROOT);

        List<AnalogyExample> filtered = new ArrayList<>();
        for (AnalogyExample example : category.examples) {
            if (query.isEmpty()
                    || example.termA.toLowerCase(Locale.ROOT).contains(query)
                    || example.termB.toLowerCase(Locale.ROOT).contains(query)) {
                filtered.add(example);
            }
        }

        int total = category.examples.size();
        String unit = category.isPyqSet ? "questions" : "pairs";
        if (query.isEmpty()) {
            exampleCountText.setText("Showing " + total + " of " + total + " " + unit);
        } else {
            exampleCountText.setText("Showing " + filtered.size() + " of " + total + " matching " + unit);
        }

        btnToggleViewMode.setText(stackedMode ? "Table view" : "Stacked cards");

        if (filtered.isEmpty()) {
            tableCard.setVisibility(View.GONE);
            stackedRecycler.setVisibility(View.GONE);
            emptyCard.setVisibility(View.VISIBLE);
        } else {
            emptyCard.setVisibility(View.GONE);
            if (stackedMode) {
                tableCard.setVisibility(View.GONE);
                stackedRecycler.setVisibility(View.VISIBLE);
                stackedAdapter.submitList(filtered);
            } else {
                stackedRecycler.setVisibility(View.GONE);
                tableCard.setVisibility(View.VISIBLE);
                tableAdapter.submitList(filtered);
            }
        }
    }
}

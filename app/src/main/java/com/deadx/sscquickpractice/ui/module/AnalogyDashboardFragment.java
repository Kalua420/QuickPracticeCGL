package com.deadx.sscquickpractice.ui.module;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.deadx.sscquickpractice.R;
import com.deadx.sscquickpractice.data.model.AnalogyCategory;
import com.deadx.sscquickpractice.data.repository.AnalogyRepository;
import com.deadx.sscquickpractice.util.PrefsManager;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.progressindicator.LinearProgressIndicator;
import com.google.android.material.textfield.TextInputEditText;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public class AnalogyDashboardFragment extends Fragment {

    private static final String KEY_SELECTED_CATEGORY_ID = "key_selected_category_id";
    private static final String KEY_SEARCH_QUERY = "key_search_query";
    private static final String KEY_TYPE_FILTER = "key_type_filter";

    private static final int TYPE_ALL = 0;
    private static final int TYPE_CHARTS = 1;
    private static final int TYPE_PYQS = 2;

    private AnalogyRepository repository;
    private List<AnalogyCategory> allCategories = new ArrayList<>();
    private List<AnalogyCategory> dropdownCategories = new ArrayList<>();
    private String selectedCategoryId = "";
    private String currentQuery = "";
    private int currentTypeFilter = TYPE_ALL;

    private TextView summarySubtitle;
    private TextView progressBadge;
    private LinearProgressIndicator overallProgress;
    private TextInputEditText searchInput;
    private ChipGroup typeChips;
    private Chip chipAll;
    private Chip chipCharts;
    private Chip chipPyqs;
    private AutoCompleteTextView categoryDropdown;
    private View searchResultsHeader;
    private TextView searchCount;
    private RecyclerView categoriesRecycler;
    private RecyclerView searchRecycler;
    private View emptyCard;

    private AnalogyCategoryAdapter categoryAdapter;
    private AnalogySearchAdapter searchAdapter;

    public static AnalogyDashboardFragment newInstance() {
        return new AnalogyDashboardFragment();
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_analogy_dashboard, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        if (savedInstanceState != null) {
            selectedCategoryId = savedInstanceState.getString(KEY_SELECTED_CATEGORY_ID, "");
            currentQuery = savedInstanceState.getString(KEY_SEARCH_QUERY, "");
            currentTypeFilter = savedInstanceState.getInt(KEY_TYPE_FILTER, TYPE_ALL);
        }

        repository = AnalogyRepository.get(requireContext());
        allCategories = repository.getCategories();

        summarySubtitle = view.findViewById(R.id.analogy_summary_subtitle);
        progressBadge = view.findViewById(R.id.analogy_progress_badge);
        overallProgress = view.findViewById(R.id.analogy_overall_progress);
        searchInput = view.findViewById(R.id.analogy_search_input);
        typeChips = view.findViewById(R.id.analogy_type_chips);
        chipAll = view.findViewById(R.id.chip_analogy_all);
        chipCharts = view.findViewById(R.id.chip_analogy_charts);
        chipPyqs = view.findViewById(R.id.chip_analogy_pyqs);
        categoryDropdown = view.findViewById(R.id.analogy_category_dropdown);
        searchResultsHeader = view.findViewById(R.id.analogy_search_results_header);
        searchCount = view.findViewById(R.id.analogy_search_count);
        categoriesRecycler = view.findViewById(R.id.analogy_categories_recycler);
        searchRecycler = view.findViewById(R.id.analogy_search_recycler);
        emptyCard = view.findViewById(R.id.analogy_dashboard_empty);

        int spanCount = getResources().getConfiguration().screenWidthDp >= 600 ? 2 : 1;
        categoriesRecycler.setLayoutManager(new GridLayoutManager(requireContext(), spanCount));
        categoryAdapter = new AnalogyCategoryAdapter(category -> openCategory(category.id));
        categoryAdapter.setAllCategories(allCategories);
        categoriesRecycler.setAdapter(categoryAdapter);

        searchRecycler.setLayoutManager(new LinearLayoutManager(requireContext()));
        searchAdapter = new AnalogySearchAdapter(hit -> openCategory(hit.category.id));
        searchRecycler.setAdapter(searchAdapter);

        setupTypeChips();
        setupDropdown();
        setupSearch(view);
        refreshUi();
    }

    @Override
    public void onResume() {
        super.onResume();
        setupDropdown();
        refreshUi();
    }

    @Override
    public void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putString(KEY_SELECTED_CATEGORY_ID, selectedCategoryId);
        outState.putString(KEY_SEARCH_QUERY, currentQuery);
        outState.putInt(KEY_TYPE_FILTER, currentTypeFilter);
    }

    private void setupTypeChips() {
        int chartCount = repository.getStudyChartCategories().size();
        int pyqCount = repository.getPyqSetCategories().size();
        chipAll.setText("All (" + allCategories.size() + ")");
        chipCharts.setText("Study Charts (" + chartCount + ")");
        chipPyqs.setText("SSC PYQs (" + pyqCount + ")");

        if (currentTypeFilter == TYPE_CHARTS) {
            typeChips.check(R.id.chip_analogy_charts);
        } else if (currentTypeFilter == TYPE_PYQS) {
            typeChips.check(R.id.chip_analogy_pyqs);
        } else {
            typeChips.check(R.id.chip_analogy_all);
        }

        typeChips.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (checkedIds.isEmpty()) {
                return;
            }
            int id = checkedIds.get(0);
            if (id == R.id.chip_analogy_charts) {
                currentTypeFilter = TYPE_CHARTS;
            } else if (id == R.id.chip_analogy_pyqs) {
                currentTypeFilter = TYPE_PYQS;
            } else {
                currentTypeFilter = TYPE_ALL;
            }
            selectedCategoryId = "";
            setupDropdown();
            refreshContent();
        });
    }

    private List<AnalogyCategory> getCategoriesForType() {
        if (currentTypeFilter == TYPE_CHARTS) {
            return repository.getStudyChartCategories();
        } else if (currentTypeFilter == TYPE_PYQS) {
            return repository.getPyqSetCategories();
        }
        return allCategories;
    }

    private void setupDropdown() {
        dropdownCategories = getCategoriesForType();
        List<String> options = new ArrayList<>();
        options.add("All Categories (" + dropdownCategories.size() + ")");
        for (int i = 0; i < dropdownCategories.size(); i++) {
            options.add((i + 1) + ". " + dropdownCategories.get(i).title);
        }

        ArrayAdapter<String> dropdownAdapter = new ArrayAdapter<>(
                requireContext(), android.R.layout.simple_dropdown_item_1line, options);
        categoryDropdown.setAdapter(dropdownAdapter);

        int selectedPosition = 0;
        if (!selectedCategoryId.isEmpty()) {
            for (int i = 0; i < dropdownCategories.size(); i++) {
                if (selectedCategoryId.equals(dropdownCategories.get(i).id)) {
                    selectedPosition = i + 1;
                    break;
                }
            }
            if (selectedPosition == 0) {
                selectedCategoryId = "";
            }
        }
        categoryDropdown.setText(options.get(selectedPosition), false);
        categoryDropdown.setOnItemClickListener((parent, v, position, id) -> {
            if (position == 0) {
                selectedCategoryId = "";
            } else if (position - 1 < dropdownCategories.size()) {
                selectedCategoryId = dropdownCategories.get(position - 1).id;
            }
            refreshContent();
        });
    }

    private void setupSearch(View root) {
        if (!currentQuery.isEmpty()) {
            searchInput.setText(currentQuery);
        }
        searchInput.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                currentQuery = s == null ? "" : s.toString();
                refreshContent();
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });

        View.OnClickListener clearAction = v -> {
            searchInput.setText("");
            currentQuery = "";
            refreshContent();
        };
        root.findViewById(R.id.btn_dashboard_clear_search).setOnClickListener(clearAction);
        root.findViewById(R.id.btn_dashboard_empty_clear).setOnClickListener(clearAction);
    }

    private void refreshUi() {
        int chartCount = repository.getStudyChartCategories().size();
        int pyqCount = repository.getPyqSetCategories().size();
        int studyPairs = repository.getStudyPairCount();
        int pyqQuestions = repository.getPyqQuestionCount();
        int totalCategories = allCategories.size();
        Set<String> completedIds = PrefsManager.getCompletedAnalogyIds(requireContext());
        int completedCount = completedIds.size();

        summarySubtitle.setText(chartCount + " charts (" + studyPairs + " pairs) · "
                + pyqCount + " PYQ sets (" + pyqQuestions + " Qs)");
        progressBadge.setText(completedCount + "/" + totalCategories + " done");
        overallProgress.setMax(Math.max(1, totalCategories));
        overallProgress.setProgressCompat(completedCount, true);

        refreshContent();
    }

    private void refreshContent() {
        String trimmed = currentQuery == null ? "" : currentQuery.trim();
        if (trimmed.isEmpty()) {
            searchResultsHeader.setVisibility(View.GONE);
            searchRecycler.setVisibility(View.GONE);
            emptyCard.setVisibility(View.GONE);
            categoriesRecycler.setVisibility(View.VISIBLE);

            List<AnalogyCategory> filtered = new ArrayList<>();
            for (AnalogyCategory category : getCategoriesForType()) {
                if (selectedCategoryId.isEmpty() || selectedCategoryId.equals(category.id)) {
                    filtered.add(category);
                }
            }
            categoryAdapter.submitList(filtered, PrefsManager.getCompletedAnalogyIds(requireContext()));
        } else {
            categoriesRecycler.setVisibility(View.GONE);
            searchResultsHeader.setVisibility(View.VISIBLE);

            List<AnalogyRepository.SearchHit> rawHits =
                    repository.searchExamples(trimmed, selectedCategoryId);
            List<AnalogyRepository.SearchHit> hits = new ArrayList<>();
            for (AnalogyRepository.SearchHit hit : rawHits) {
                if (currentTypeFilter == TYPE_CHARTS && hit.category.isPyqSet) {
                    continue;
                }
                if (currentTypeFilter == TYPE_PYQS && !hit.category.isPyqSet) {
                    continue;
                }
                hits.add(hit);
            }
            searchCount.setText(hits.size() + (hits.size() == 1 ? " matching item" : " matching items"));

            if (hits.isEmpty()) {
                searchRecycler.setVisibility(View.GONE);
                emptyCard.setVisibility(View.VISIBLE);
            } else {
                emptyCard.setVisibility(View.GONE);
                searchRecycler.setVisibility(View.VISIBLE);
                searchAdapter.submitHits(hits);
            }
        }
    }

    private void openCategory(String categoryId) {
        if (getActivity() instanceof ModuleActivity) {
            ((ModuleActivity) getActivity()).openAnalogyCategory(categoryId);
        }
    }
}

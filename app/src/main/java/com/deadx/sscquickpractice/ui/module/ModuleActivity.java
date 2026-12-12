package com.deadx.sscquickpractice.ui.module;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;

import com.deadx.sscquickpractice.R;
import com.deadx.sscquickpractice.data.model.AnalogyCategory;
import com.deadx.sscquickpractice.data.repository.AnalogyRepository;
import com.deadx.sscquickpractice.ui.practice.PracticeActivity;
import com.deadx.sscquickpractice.util.Modules;
import com.deadx.sscquickpractice.util.PracticeMode;
import com.deadx.sscquickpractice.util.PrefsManager;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;

public class ModuleActivity extends AppCompatActivity
        implements AlphabetStudyFragment.OnTabChangedListener {

    private static final String EXTRA_MODULE = "extra_module";
    private static final String EXTRA_CATEGORY_ID = "extra_category_id";

    private String module;
    private String initialCategoryId;
    private MaterialToolbar toolbar;
    private View bottomActionBar;

    public static Intent newIntent(Context context, String module) {
        return newIntent(context, module, null);
    }

    public static Intent newIntent(Context context, String module, String categoryId) {
        Intent intent = new Intent(context, ModuleActivity.class)
                .putExtra(EXTRA_MODULE, module);
        if (categoryId != null && !categoryId.isEmpty()) {
            intent.putExtra(EXTRA_CATEGORY_ID, categoryId);
        }
        return intent;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_module);

        View root = findViewById(R.id.module_root);
        ViewCompat.setOnApplyWindowInsetsListener(root, (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });

        module = getIntent().getStringExtra(EXTRA_MODULE);
        initialCategoryId = getIntent().getStringExtra(EXTRA_CATEGORY_ID);
        if (module == null) {
            finish();
            return;
        }

        toolbar = findViewById(R.id.toolbar_module);
        toolbar.setTitle(Modules.title(module));
        toolbar.setSubtitle(formatSubtitle());
        toolbar.setNavigationOnClickListener(v -> getOnBackPressedDispatcher().onBackPressed());

        bottomActionBar = findViewById(R.id.bottom_action_bar);
        MaterialButton rapidButton = findViewById(R.id.btn_start_rapid);
        MaterialButton quizButton = findViewById(R.id.btn_start_test);

        quizButton.setOnClickListener(v -> launchPractice(PracticeMode.MCQ, null));
        rapidButton.setOnClickListener(v -> launchPractice(PracticeMode.RAPID_FIRE, null));

        if (Modules.ALPHABET.equals(module)
                || Modules.FRACTION.equals(module)
                || Modules.POWER.equals(module)
                || Modules.TABLES.equals(module)) {
            rapidButton.setVisibility(View.VISIBLE);
        } else {
            rapidButton.setVisibility(View.GONE);
        }

        getSupportFragmentManager().addOnBackStackChangedListener(this::syncBottomBarAndSubtitle);

        if (savedInstanceState == null) {
            if (Modules.ANALOGY.equals(module) && initialCategoryId != null && !initialCategoryId.isEmpty()) {
                AnalogyCategory cat = AnalogyRepository.get(this).getCategoryById(initialCategoryId);
                String title = cat != null ? cat.title : Modules.title(module);
                PrefsManager.saveLastStudied(this, module, initialCategoryId, title);
                getSupportFragmentManager()
                        .beginTransaction()
                        .replace(R.id.study_container, AnalogyDetailFragment.newInstance(initialCategoryId))
                        .commit();
            } else {
                PrefsManager.saveLastStudied(this, module, null, Modules.title(module));
                getSupportFragmentManager()
                        .beginTransaction()
                        .replace(R.id.study_container, createStudyFragment(module))
                        .commit();
            }
        }
        syncBottomBarAndSubtitle();
    }

    private void syncBottomBarAndSubtitle() {
        Fragment current = getSupportFragmentManager().findFragmentById(R.id.study_container);
        boolean showingAnalogyDetail = Modules.ANALOGY.equals(module)
                && (current instanceof AnalogyDetailFragment
                || (initialCategoryId != null && !initialCategoryId.isEmpty()
                && getSupportFragmentManager().getBackStackEntryCount() == 0));

        if (Modules.ANALOGY.equals(module) && bottomActionBar != null) {
            bottomActionBar.setVisibility(showingAnalogyDetail ? View.GONE : View.VISIBLE);
            if (!showingAnalogyDetail && toolbar != null) {
                toolbar.setSubtitle(formatSubtitle());
            }
        }
    }

    private Fragment createStudyFragment(String module) {
        switch (module) {
            case Modules.FRACTION:
                return FractionStudyFragment.newInstance();
            case Modules.ALPHABET:
                return AlphabetStudyFragment.newInstance();
            case Modules.POWER:
                return PowerStudyFragment.newInstance();
            case Modules.TABLES:
                return TablesStudyFragment.newInstance();
            case Modules.ANALOGY:
                return AnalogyDashboardFragment.newInstance();
            default:
                return ReferenceTableFragment.newInstance(module);
        }
    }

    private String formatSubtitle() {
        switch (module) {
            case Modules.FRACTION:
                return "20 quick reference cards";
            case Modules.ALPHABET:
                return "26 quick reference cards";
            case Modules.MAMMALS:
                return "High-yield SSC exam pairs";
            case Modules.MAMMAL_GENDERS:
                return "High-yield SSC terminology";
            case Modules.ANIMAL_GROUPS:
                return "High-yield SSC group names";
            case Modules.PYTHAGOREAN:
                return "28 high-yield SSC triplets";
            case Modules.POWER:
                return "Squares & cubes";
            case Modules.TABLES:
                return "Tables 2 to 40 · ×1 to ×10";
            case Modules.ANALOGY: {
                AnalogyRepository repo = AnalogyRepository.get(this);
                return repo.getStudyChartCategories().size() + " study charts · "
                        + repo.getPyqSetCategories().size() + " SSC PYQ sets";
            }
            default:
                return Modules.subtitle(module);
        }
    }

    public void openAnalogyCategory(String categoryId) {
        AnalogyCategory cat = AnalogyRepository.get(this).getCategoryById(categoryId);
        if (cat != null) {
            PrefsManager.saveLastStudied(this, Modules.ANALOGY, categoryId, cat.title);
        }
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.study_container, AnalogyDetailFragment.newInstance(categoryId))
                .addToBackStack("analogy_detail")
                .commit();
        if (bottomActionBar != null) {
            bottomActionBar.setVisibility(View.GONE);
        }
    }

    public void returnToAnalogyDashboard() {
        if (getSupportFragmentManager().getBackStackEntryCount() > 0) {
            getSupportFragmentManager().popBackStack();
        } else {
            initialCategoryId = null;
            getSupportFragmentManager()
                    .beginTransaction()
                    .replace(R.id.study_container, AnalogyDashboardFragment.newInstance())
                    .commit();
            if (bottomActionBar != null) {
                bottomActionBar.setVisibility(View.VISIBLE);
            }
            if (toolbar != null) {
                toolbar.setSubtitle(formatSubtitle());
            }
        }
    }

    public void updateAnalogyDetailSubtitle(String subtitle) {
        if (toolbar != null) {
            toolbar.setSubtitle(subtitle);
        }
    }

    @Override
    public void onAlphabetTabChanged(String subtitle) {
        if (toolbar != null) {
            toolbar.setSubtitle(subtitle);
        }
    }

    public void launchPractice(String mode, String categoryId) {
        int size = 20;
        String focus = "mix";
        if (Modules.ALPHABET.equals(module)) {
            size = 26;
            Fragment current = getSupportFragmentManager().findFragmentById(R.id.study_container);
            if (current instanceof AlphabetStudyFragment) {
                focus = ((AlphabetStudyFragment) current).getPracticeFocus();
            } else {
                focus = "forward";
            }
        }
        startActivity(PracticeActivity.newIntent(this, module, mode, focus, "mix", size, null, categoryId));
    }
}

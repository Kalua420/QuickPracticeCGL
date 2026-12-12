package com.deadx.sscquickpractice.ui.practice;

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
import com.deadx.sscquickpractice.engine.SessionResult;
import com.deadx.sscquickpractice.ui.result.ResultActivity;
import com.deadx.sscquickpractice.util.Modules;
import com.deadx.sscquickpractice.util.PracticeMode;
import com.google.android.material.appbar.MaterialToolbar;

import java.util.ArrayList;
import java.util.List;

public class PracticeActivity extends AppCompatActivity {

    public static final String EXTRA_MODULE = "extra_module";
    public static final String EXTRA_MODE = "extra_mode";
    public static final String EXTRA_FOCUS = "extra_focus";
    public static final String EXTRA_DIFFICULTY = "extra_difficulty";
    public static final String EXTRA_SIZE = "extra_size";
    public static final String EXTRA_ONLY_KEYS = "extra_only_keys";
    public static final String EXTRA_CATEGORY_ID = "extra_category_id";

    private boolean finished;

    public static Intent newIntent(Context context, String module, String mode, String focus,
                                   String difficulty, int size, List<String> onlyKeys) {
        return newIntent(context, module, mode, focus, difficulty, size, onlyKeys, null);
    }

    public static Intent newIntent(Context context, String module, String mode, String focus,
                                   String difficulty, int size, List<String> onlyKeys,
                                   String categoryId) {
        Intent intent = new Intent(context, PracticeActivity.class);
        intent.putExtra(EXTRA_MODULE, module);
        intent.putExtra(EXTRA_MODE, mode);
        intent.putExtra(EXTRA_FOCUS, focus);
        intent.putExtra(EXTRA_DIFFICULTY, difficulty);
        intent.putExtra(EXTRA_SIZE, size);
        if (categoryId != null && !categoryId.isEmpty()) {
            intent.putExtra(EXTRA_CATEGORY_ID, categoryId);
        }
        if (onlyKeys != null) {
            intent.putStringArrayListExtra(EXTRA_ONLY_KEYS, new ArrayList<>(onlyKeys));
        }
        return intent;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_practice);

        View root = findViewById(R.id.practice_root);
        ViewCompat.setOnApplyWindowInsetsListener(root, (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });

        String module = getIntent().getStringExtra(EXTRA_MODULE);
        String rawMode = getIntent().getStringExtra(EXTRA_MODE);
        String categoryId = getIntent().getStringExtra(EXTRA_CATEGORY_ID);
        if (module == null || rawMode == null) {
            finish();
            return;
        }
        String mode = PracticeMode.RAPID_FIRE.equals(rawMode)
                ? PracticeMode.RAPID_FIRE
                : PracticeMode.MCQ;

        String title = Modules.title(module);
        if (Modules.ANALOGY.equals(module) && categoryId != null && !categoryId.isEmpty()) {
            com.deadx.sscquickpractice.data.model.AnalogyCategory cat =
                    com.deadx.sscquickpractice.data.repository.AnalogyRepository
                            .get(this).getCategoryById(categoryId);
            if (cat != null) {
                title = cat.title;
            }
        }

        MaterialToolbar toolbar = findViewById(R.id.toolbar_practice);
        toolbar.setTitle(title + " · " + PracticeMode.label(mode));
        toolbar.setNavigationOnClickListener(v -> getOnBackPressedDispatcher().onBackPressed());

        if (savedInstanceState == null) {
            Fragment fragment = PracticeMode.RAPID_FIRE.equals(mode)
                    ? new RapidFireFragment()
                    : new MCQFragment();
            fragment.setArguments(buildArgs(mode));
            getSupportFragmentManager()
                    .beginTransaction()
                    .replace(R.id.practice_container, fragment)
                    .commit();
        }
    }

    private Bundle buildArgs(String mode) {
        Bundle args = new Bundle();
        args.putString(EXTRA_MODULE, getIntent().getStringExtra(EXTRA_MODULE));
        args.putString(EXTRA_MODE, mode);
        args.putString(EXTRA_FOCUS, getIntent().getStringExtra(EXTRA_FOCUS));
        args.putString(EXTRA_DIFFICULTY, getIntent().getStringExtra(EXTRA_DIFFICULTY));
        args.putInt(EXTRA_SIZE, getIntent().getIntExtra(EXTRA_SIZE, 20));
        String categoryId = getIntent().getStringExtra(EXTRA_CATEGORY_ID);
        if (categoryId != null) {
            args.putString(EXTRA_CATEGORY_ID, categoryId);
        }
        ArrayList<String> onlyKeys = getIntent().getStringArrayListExtra(EXTRA_ONLY_KEYS);
        if (onlyKeys != null) {
            args.putStringArrayList(EXTRA_ONLY_KEYS, onlyKeys);
        }
        return args;
    }

    public void finishSession(SessionResult result) {
        if (finished) {
            return;
        }
        finished = true;
        startActivity(ResultActivity.newIntent(this, result, getIntent().getStringExtra(EXTRA_CATEGORY_ID)));
        finish();
    }
}

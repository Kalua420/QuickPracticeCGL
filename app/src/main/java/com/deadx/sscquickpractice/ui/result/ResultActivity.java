package com.deadx.sscquickpractice.ui.result;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.deadx.sscquickpractice.R;
import com.deadx.sscquickpractice.engine.SessionResult;
import com.deadx.sscquickpractice.ui.practice.PracticeActivity;
import com.deadx.sscquickpractice.util.TimeUtils;
import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;

public class ResultActivity extends AppCompatActivity {

    private static final String EXTRA_MODULE = "extra_module";
    private static final String EXTRA_MODE = "extra_mode";
    private static final String EXTRA_FOCUS = "extra_focus";
    private static final String EXTRA_DIFFICULTY = "extra_difficulty";
    private static final String EXTRA_TOTAL = "extra_total";
    private static final String EXTRA_CORRECT = "extra_correct";
    private static final String EXTRA_ELAPSED = "extra_elapsed";
    private static final String EXTRA_WRONG_KEYS = "extra_wrong_keys";
    private static final String EXTRA_WRONG_QUESTIONS = "extra_wrong_questions";
    private static final String EXTRA_WRONG_ANSWERS = "extra_wrong_answers";
    private static final String EXTRA_CATEGORY_ID = "extra_category_id";

    private String module;
    private String mode;
    private String focus;
    private String difficulty;
    private String categoryId;
    private ArrayList<String> wrongKeys;

    public static Intent newIntent(Context context, SessionResult result) {
        return newIntent(context, result, null);
    }

    public static Intent newIntent(Context context, SessionResult result, String categoryId) {
        Intent intent = new Intent(context, ResultActivity.class);
        intent.putExtra(EXTRA_MODULE, result.module);
        intent.putExtra(EXTRA_MODE, result.mode);
        intent.putExtra(EXTRA_FOCUS, result.focus);
        intent.putExtra(EXTRA_DIFFICULTY, result.difficulty);
        if (categoryId != null && !categoryId.isEmpty()) {
            intent.putExtra(EXTRA_CATEGORY_ID, categoryId);
        }
        intent.putExtra(EXTRA_TOTAL, result.total);
        intent.putExtra(EXTRA_CORRECT, result.correct);
        intent.putExtra(EXTRA_ELAPSED, result.elapsedSeconds);
        intent.putStringArrayListExtra(EXTRA_WRONG_KEYS, new ArrayList<>(result.wrongKeys));
        intent.putStringArrayListExtra(EXTRA_WRONG_QUESTIONS, new ArrayList<>(result.wrongQuestions));
        intent.putStringArrayListExtra(EXTRA_WRONG_ANSWERS, new ArrayList<>(result.wrongAnswers));
        return intent;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_result);

        View root = findViewById(R.id.result_root);
        ViewCompat.setOnApplyWindowInsetsListener(root, (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });

        module = getIntent().getStringExtra(EXTRA_MODULE);
        mode = getIntent().getStringExtra(EXTRA_MODE);
        focus = getIntent().getStringExtra(EXTRA_FOCUS);
        difficulty = getIntent().getStringExtra(EXTRA_DIFFICULTY);
        categoryId = getIntent().getStringExtra(EXTRA_CATEGORY_ID);
        wrongKeys = getIntent().getStringArrayListExtra(EXTRA_WRONG_KEYS);
        ArrayList<String> wrongQuestions = getIntent().getStringArrayListExtra(EXTRA_WRONG_QUESTIONS);
        ArrayList<String> wrongAnswers = getIntent().getStringArrayListExtra(EXTRA_WRONG_ANSWERS);

        int total = getIntent().getIntExtra(EXTRA_TOTAL, 0);
        int correct = getIntent().getIntExtra(EXTRA_CORRECT, 0);
        int elapsed = getIntent().getIntExtra(EXTRA_ELAPSED, 0);

        TextView score = findViewById(R.id.result_score);
        TextView accuracy = findViewById(R.id.result_accuracy);
        TextView time = findViewById(R.id.result_time);
        score.setText(correct + " / " + total);
        accuracy.setText((total == 0 ? 0 : Math.round(correct * 100f / total)) + "% accuracy");
        time.setText("Time: " + TimeUtils.duration(elapsed));

        LinearLayout container = findViewById(R.id.wrong_container);
        TextView label = findViewById(R.id.wrong_label);
        MaterialButton retry = findViewById(R.id.btn_retry_result);

        LayoutInflater inflater = LayoutInflater.from(this);
        if (wrongQuestions == null || wrongQuestions.isEmpty()) {
            label.setText(R.string.no_mistakes);
            container.setVisibility(View.GONE);
            retry.setVisibility(View.GONE);
        } else {
            for (int i = 0; i < wrongQuestions.size(); i++) {
                View row = inflater.inflate(R.layout.item_result_row, container, false);
                ((TextView) row.findViewById(R.id.result_question)).setText(wrongQuestions.get(i));
                String answer = wrongAnswers != null && i < wrongAnswers.size()
                        ? wrongAnswers.get(i) : "";
                ((TextView) row.findViewById(R.id.result_answer)).setText("Answer: " + answer);
                container.addView(row);
            }
        }

        retry.setOnClickListener(v -> {
            startActivity(PracticeActivity.newIntent(
                    this, module, mode, focus, difficulty, 0, wrongKeys, categoryId));
            finish();
        });

        MaterialButton studyTopic = findViewById(R.id.btn_study_topic_result);
        studyTopic.setOnClickListener(v -> {
            startActivity(com.deadx.sscquickpractice.ui.module.ModuleActivity
                    .newIntent(this, module, categoryId));
            finish();
        });

        MaterialButton done = findViewById(R.id.btn_done_result);
        done.setText("Done");
        done.setOnClickListener(v -> finish());
    }
}

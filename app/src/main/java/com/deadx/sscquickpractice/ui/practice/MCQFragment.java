package com.deadx.sscquickpractice.ui.practice;

import android.content.res.ColorStateList;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.deadx.sscquickpractice.R;
import com.deadx.sscquickpractice.data.repository.AlphabetRepository;
import com.deadx.sscquickpractice.data.repository.FractionRepository;
import com.deadx.sscquickpractice.data.repository.PowerRepository;
import com.deadx.sscquickpractice.data.repository.StatsRepository;
import com.deadx.sscquickpractice.engine.DeckFactory;
import com.deadx.sscquickpractice.engine.PracticeCard;
import com.deadx.sscquickpractice.engine.QuizEngine;
import com.deadx.sscquickpractice.engine.SessionResult;
import com.deadx.sscquickpractice.engine.SessionResultBuilder;
import com.deadx.sscquickpractice.util.FractionFormatter;
import com.deadx.sscquickpractice.util.Modules;
import com.deadx.sscquickpractice.util.PracticeMode;
import com.deadx.sscquickpractice.util.TimeUtils;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.color.MaterialColors;
import com.google.android.material.progressindicator.LinearProgressIndicator;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import org.json.JSONArray;
import org.json.JSONObject;

public class MCQFragment extends Fragment {

    private QuizEngine engine;
    private List<PracticeCard> optionPool;
    private long startMs;
    private boolean answered;
    private boolean finished;

    private final List<MaterialCardView> optionCards = new ArrayList<>();
    private final List<TextView> optionTexts = new ArrayList<>();
    private final Handler handler = new Handler(Looper.getMainLooper());
    private Runnable ticker;

    private TextView progressText;
    private TextView timerText;
    private TextView questionText;
    private TextView hintText;
    private MaterialButton nextButton;
    private LinearProgressIndicator progressBar;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_mcq, container, false);

        progressText = view.findViewById(R.id.mcq_progress);
        timerText = view.findViewById(R.id.mcq_timer);
        questionText = view.findViewById(R.id.mcq_question);
        hintText = view.findViewById(R.id.mcq_hint);
        nextButton = view.findViewById(R.id.btn_mcq_next);
        progressBar = view.findViewById(R.id.mcq_bar);

        LinearLayout options = view.findViewById(R.id.options_container);
        for (int i = 0; i < 4; i++) {
            View option = inflater.inflate(R.layout.item_mcq_option, options, false);
            MaterialCardView card = (MaterialCardView) option;
            TextView text = option.findViewById(R.id.option_text);
            final int index = i;
            card.setOnClickListener(v -> selectOption(index));
            options.addView(option);
            optionCards.add(card);
            optionTexts.add(text);
        }

        nextButton.setOnClickListener(v -> {
            if (!answered || engine == null) {
                return;
            }
            if (engine.advance()) {
                showQuestion();
            } else {
                finishQuiz();
            }
        });

        return view;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        loadDeck();
    }

    private void loadDeck() {
        Bundle args = requireArguments();
        String module = args.getString(PracticeActivity.EXTRA_MODULE);
        String focus = args.getString(PracticeActivity.EXTRA_FOCUS, "mix");
        String categoryId = args.getString(PracticeActivity.EXTRA_CATEGORY_ID);
        if (module == null) {
            return;
        }
        com.deadx.sscquickpractice.engine.ReferenceDeckLoader.load(
                requireContext(), module, focus, categoryId, this::onDeckLoaded);
    }

    private void onDeckLoaded(List<PracticeCard> typedDeck) {
        if (!isAdded() || getView() == null) {
            return;
        }
        ArrayList<String> onlyKeys = requireArguments()
                .getStringArrayList(PracticeActivity.EXTRA_ONLY_KEYS);
        List<PracticeCard> sessionCards = DeckFactory.filterByKeys(typedDeck, onlyKeys);
        int size = onlyKeys != null && !onlyKeys.isEmpty()
                ? 0
                : requireArguments().getInt(PracticeActivity.EXTRA_SIZE, 20);
        optionPool = typedDeck;
        engine = new QuizEngine(sessionCards, size);
        startMs = System.currentTimeMillis();
        if (engine.getDeckSize() == 0) {
            Toast.makeText(requireContext(), "No cards available", Toast.LENGTH_SHORT).show();
            requireActivity().finish();
            return;
        }
        startTicker();
        showQuestion();
    }

    private void startTicker() {
        if (ticker != null) {
            handler.removeCallbacks(ticker);
        }
        ticker = new Runnable() {
            @Override
            public void run() {
                if (!isAdded() || timerText == null) {
                    return;
                }
                timerText.setText(TimeUtils.clock(
                        (int) ((System.currentTimeMillis() - startMs) / 1000)));
                handler.postDelayed(this, 1000);
            }
        };
        handler.post(ticker);
    }

    private void showQuestion() {
        if (engine == null || !engine.hasCurrent()) {
            finishQuiz();
            return;
        }
        answered = false;
        PracticeCard card = engine.current();

        progressText.setText((engine.getIndex() + 1) + " / " + engine.getDeckSize()
                + "   ✓ " + engine.getScore());
        progressBar.setMax(engine.getDeckSize());
        progressBar.setProgressCompat(engine.getIndex() + 1, true);

        String qText = card.getQuestion();
        int qLen = qText == null ? 0 : qText.length();
        if (qLen > 90) {
            questionText.setTextSize(16f);
        } else if (qLen > 55) {
            questionText.setTextSize(18f);
        } else {
            questionText.setTextSize(22f);
        }
        questionText.setText(FractionFormatter.format(qText));
        hintText.setVisibility(View.GONE);
        hintText.setText("");
        nextButton.setEnabled(false);
        nextButton.setText(engine.getIndex() + 1 >= engine.getDeckSize() ? "FINISH" : "NEXT");

        List<String> options = card.generateOptions(optionPool);
        int neutralColor = MaterialColors.getColor(questionText,
                com.google.android.material.R.attr.colorOnSurface);
        for (int i = 0; i < optionCards.size(); i++) {
            MaterialCardView optionCard = optionCards.get(i);
            TextView optionText = optionTexts.get(i);
            String value = i < options.size() ? options.get(i) : "";
            optionText.setText(FractionFormatter.format(value));
            optionText.setTextColor(neutralColor);
            optionText.setAlpha(1f);
            optionCard.setCardBackgroundColor(
                    ContextCompat.getColor(requireContext(), R.color.option_neutral));
            optionCard.setStrokeColor(
                    ContextCompat.getColor(requireContext(), R.color.divider));
            optionCard.setStrokeWidth(dp(1));
            optionCard.setClickable(true);
        }
    }

    private void selectOption(int index) {
        if (answered || engine == null || !engine.hasCurrent()) {
            return;
        }
        answered = true;
        PracticeCard card = engine.current();
        String chosen = optionTexts.get(index).getText().toString();
        String correctAnswer = card.getAnswerText();
        boolean correct = engine.submitAnswer(chosen);

        StatsRepository.get(requireContext()).logAnswer(
                card.getModule(), card.getCardKey(), card.getQuestion(),
                correctAnswer, correct);

        int correctIndex = -1;
        for (int i = 0; i < optionTexts.size(); i++) {
            String optStr = optionTexts.get(i).getText().toString();
            if (optStr.trim().equalsIgnoreCase(correctAnswer.trim())) {
                correctIndex = i;
                break;
            }
        }
        if (correctIndex == -1) {
            for (int i = 0; i < optionTexts.size(); i++) {
                String optStr = optionTexts.get(i).getText().toString();
                if (card.isCorrect(optStr)) {
                    correctIndex = i;
                    break;
                }
            }
        }

        for (int i = 0; i < optionCards.size(); i++) {
            MaterialCardView optionCard = optionCards.get(i);
            TextView optionText = optionTexts.get(i);
            optionCard.setClickable(false);
            if (i == correctIndex) {
                optionCard.setCardBackgroundColor(
                        ContextCompat.getColor(requireContext(), R.color.correct_bg));
                optionCard.setStrokeColor(
                        ContextCompat.getColor(requireContext(), R.color.correct_green));
                optionText.setTextColor(
                        ContextCompat.getColor(requireContext(), R.color.correct_green));
            } else if (i == index) {
                optionCard.setCardBackgroundColor(
                        ContextCompat.getColor(requireContext(), R.color.wrong_bg));
                optionCard.setStrokeColor(
                        ContextCompat.getColor(requireContext(), R.color.wrong_red));
                optionText.setTextColor(
                        ContextCompat.getColor(requireContext(), R.color.wrong_red));
            } else {
                optionText.setAlpha(0.6f);
            }
        }

        String hint = card.getHint();
        if (correct) {
            hintText.setText(FractionFormatter.format("Correct! " + hint));
            hintText.setTextColor(ContextCompat.getColor(requireContext(), R.color.correct_green));
        } else {
            hintText.setText(FractionFormatter.format("Answer: " + correctAnswer + (hint.isEmpty() ? "" : " — " + hint)));
            hintText.setTextColor(ContextCompat.getColor(requireContext(), R.color.wrong_red));
        }
        hintText.setVisibility(View.VISIBLE);

        progressText.setText((engine.getIndex() + 1) + " / " + engine.getDeckSize()
                + "   ✓ " + engine.getScore());
        nextButton.setEnabled(true);
        nextButton.setText(engine.getIndex() + 1 >= engine.getDeckSize() ? "FINISH" : "NEXT");
    }

    private void finishQuiz() {
        if (finished || engine == null) {
            return;
        }
        finished = true;
        handler.removeCallbacksAndMessages(null);
        SessionResult result = SessionResultBuilder.build(
                requireArguments().getString(PracticeActivity.EXTRA_MODULE),
                PracticeMode.MCQ,
                requireArguments().getString(PracticeActivity.EXTRA_FOCUS, "mix"),
                requireArguments().getString(PracticeActivity.EXTRA_DIFFICULTY, "mix"),
                (System.currentTimeMillis() - startMs) / 1000,
                engine);
        ((PracticeActivity) requireActivity()).finishSession(result);
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }

    @Override
    public void onDestroyView() {
        handler.removeCallbacksAndMessages(null);
        super.onDestroyView();
    }
}

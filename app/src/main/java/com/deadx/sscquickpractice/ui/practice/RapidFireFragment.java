package com.deadx.sscquickpractice.ui.practice;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.InputType;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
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
import com.deadx.sscquickpractice.util.PrefsManager;
import com.deadx.sscquickpractice.util.TimeUtils;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.progressindicator.LinearProgressIndicator;
import com.google.android.material.textfield.TextInputEditText;

import java.util.ArrayList;
import java.util.List;

public class RapidFireFragment extends Fragment {

    private QuizEngine engine;
    private long startMs;
    private int secondsLeft;
    private boolean running;
    private boolean finished;
    private boolean awaitingAdvance;
    private boolean keyboardShown;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private Runnable ticker;

    private TextView timerText;
    private TextView scoreText;
    private TextView questionText;
    private TextView feedbackText;
    private LinearProgressIndicator timerBar;
    private TextInputEditText input;
    private MaterialButton submitButton;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_rapid_fire, container, false);

        timerText = view.findViewById(R.id.rapid_timer);
        scoreText = view.findViewById(R.id.rapid_score);
        questionText = view.findViewById(R.id.rapid_question);
        feedbackText = view.findViewById(R.id.rapid_feedback);
        timerBar = view.findViewById(R.id.rapid_bar);
        input = view.findViewById(R.id.input_answer);
        submitButton = view.findViewById(R.id.btn_submit_rapid);

        submitButton.setOnClickListener(v -> submit());
        input.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                submit();
                return true;
            }
            return false;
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
        if (module == null) {
            return;
        }
        switch (module) {
            case Modules.ALPHABET:
                AlphabetRepository.get(requireContext())
                        .loadAll(cards -> onDeckLoaded(DeckFactory.alphabet(cards, focus)));
                break;
            case Modules.FRACTION:
                FractionRepository.get(requireContext())
                        .loadAll(cards -> onDeckLoaded(DeckFactory.fractions(cards, focus)));
                break;
            case Modules.POWER:
                PowerRepository.get(requireContext())
                        .loadAll(cards -> onDeckLoaded(DeckFactory.powers(cards, focus)));
                break;
            case Modules.TABLES:
                onDeckLoaded(DeckFactory.tables());
                break;
            default:
                break;
        }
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
        engine = new QuizEngine(sessionCards, size);
        startMs = System.currentTimeMillis();
        if (engine.getDeckSize() == 0) {
            Toast.makeText(requireContext(), "No cards available", Toast.LENGTH_SHORT).show();
            requireActivity().finish();
            return;
        }
        startTimer();
        showQuestion();
    }

    private void startTimer() {
        secondsLeft = PrefsManager.getRapidFireSeconds(requireContext());
        timerBar.setMax(secondsLeft);
        timerBar.setProgressCompat(secondsLeft, false);
        timerText.setText(TimeUtils.clock(secondsLeft));
        running = true;
        ticker = new Runnable() {
            @Override
            public void run() {
                if (!running || !isAdded()) {
                    return;
                }
                secondsLeft--;
                timerText.setText(TimeUtils.clock(Math.max(0, secondsLeft)));
                timerBar.setProgressCompat(Math.max(0, secondsLeft), true);
                if (secondsLeft <= 0) {
                    finishQuiz();
                    return;
                }
                handler.postDelayed(this, 1000);
            }
        };
        handler.postDelayed(ticker, 1000);
    }

    private void showQuestion() {
        if (engine == null || !engine.hasCurrent()) {
            finishQuiz();
            return;
        }
        awaitingAdvance = false;
        PracticeCard card = engine.current();

        questionText.setText(FractionFormatter.format(card.getQuestion()));
        scoreText.setText("Score: " + engine.getScore());
        feedbackText.setText("");
        input.setText("");
        input.setEnabled(true);
        submitButton.setEnabled(true);

        if (card.isNumericInput()) {
            input.setInputType(InputType.TYPE_CLASS_NUMBER
                    | InputType.TYPE_NUMBER_FLAG_DECIMAL
                    | InputType.TYPE_NUMBER_FLAG_SIGNED);
        } else {
            input.setInputType(InputType.TYPE_CLASS_TEXT
                    | InputType.TYPE_TEXT_FLAG_CAP_CHARACTERS);
        }
        input.requestFocus();

        if (!keyboardShown) {
            keyboardShown = true;
            input.postDelayed(() -> {
                if (!isAdded() || input == null) {
                    return;
                }
                InputMethodManager manager = (InputMethodManager) requireContext()
                        .getSystemService(android.content.Context.INPUT_METHOD_SERVICE);
                if (manager != null) {
                    manager.showSoftInput(input, InputMethodManager.SHOW_IMPLICIT);
                }
            }, 250);
        }
    }

    private void submit() {
        if (!running || awaitingAdvance || finished || engine == null || !engine.hasCurrent()) {
            return;
        }
        String answer = input.getText() == null ? "" : input.getText().toString().trim();
        if (answer.isEmpty()) {
            return;
        }
        awaitingAdvance = true;
        PracticeCard card = engine.current();
        boolean correct = engine.submitAnswer(answer);
        StatsRepository.get(requireContext()).logAnswer(
                card.getModule(), card.getCardKey(), card.getQuestion(),
                card.getAnswerText(), correct);

        input.setEnabled(false);
        submitButton.setEnabled(false);
        scoreText.setText("Score: " + engine.getScore());
        if (correct) {
            feedbackText.setText("✓ Correct");
            feedbackText.setTextColor(
                    ContextCompat.getColor(requireContext(), R.color.correct_green));
        } else {
            feedbackText.setText(FractionFormatter.format("✗ Answer: " + card.getAnswerText()));
            feedbackText.setTextColor(
                    ContextCompat.getColor(requireContext(), R.color.wrong_red));
        }

        handler.postDelayed(() -> {
            if (!isAdded() || finished || !running) {
                return;
            }
            if (engine.advance()) {
                showQuestion();
            } else {
                finishQuiz();
            }
        }, correct ? 500 : 900);
    }

    private void finishQuiz() {
        if (finished || engine == null) {
            return;
        }
        finished = true;
        running = false;
        handler.removeCallbacksAndMessages(null);
        SessionResult result = SessionResultBuilder.build(
                requireArguments().getString(PracticeActivity.EXTRA_MODULE),
                PracticeMode.RAPID_FIRE,
                requireArguments().getString(PracticeActivity.EXTRA_FOCUS, "mix"),
                requireArguments().getString(PracticeActivity.EXTRA_DIFFICULTY, "mix"),
                (System.currentTimeMillis() - startMs) / 1000,
                engine);
        ((PracticeActivity) requireActivity()).finishSession(result);
    }

    @Override
    public void onDestroyView() {
        running = false;
        handler.removeCallbacksAndMessages(null);
        super.onDestroyView();
    }
}

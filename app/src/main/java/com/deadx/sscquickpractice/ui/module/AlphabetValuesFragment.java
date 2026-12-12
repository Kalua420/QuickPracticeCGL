package com.deadx.sscquickpractice.ui.module;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.deadx.sscquickpractice.R;
import com.deadx.sscquickpractice.data.model.AlphabetCard;
import com.deadx.sscquickpractice.data.repository.AlphabetRepository;

import java.util.List;

public class AlphabetValuesFragment extends Fragment {

    public static AlphabetValuesFragment newInstance() {
        return new AlphabetValuesFragment();
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_alphabet_values, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        AlphabetRepository.get(requireContext()).loadAll(cards -> {
            if (!isAdded()) return;
            populateTable(view, cards);
        });
    }

    private void populateTable(View rootView, List<AlphabetCard> cards) {
        LinearLayout container = rootView.findViewById(R.id.alphabet_rows_container);
        if (container == null || cards == null || cards.isEmpty()) return;
        container.removeAllViews();

        int neutralBg = ContextCompat.getColor(requireContext(), R.color.option_neutral);
        LayoutInflater inflater = LayoutInflater.from(requireContext());

        // 13 rows: Left column (0..12, A..M), Right column (13..25, N..Z)
        for (int i = 0; i < 13; i++) {
            AlphabetCard leftCard = (i < cards.size()) ? cards.get(i) : null;
            AlphabetCard rightCard = (i + 13 < cards.size()) ? cards.get(i + 13) : null;

            View row = inflater.inflate(R.layout.item_alphabet_value_row, container, false);
            if (i % 2 == 1) {
                row.setBackgroundColor(neutralBg);
            }
            if (i == 12) {
                View divider = row.findViewById(R.id.row_divider);
                if (divider != null) divider.setVisibility(View.GONE);
            }

            if (leftCard != null) {
                TextView ltr = row.findViewById(R.id.left_letter);
                TextView val = row.findViewById(R.id.left_value);
                ltr.setText(leftCard.letter);
                val.setText(String.valueOf(leftCard.forwardValue));
            }

            if (rightCard != null) {
                TextView ltr = row.findViewById(R.id.right_letter);
                TextView val = row.findViewById(R.id.right_value);
                ltr.setText(rightCard.letter);
                val.setText(String.valueOf(rightCard.forwardValue));
            }

            container.addView(row);
        }
    }
}

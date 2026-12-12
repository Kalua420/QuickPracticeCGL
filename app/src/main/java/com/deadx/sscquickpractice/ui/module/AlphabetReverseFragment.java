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

public class AlphabetReverseFragment extends Fragment {

    public static AlphabetReverseFragment newInstance() {
        return new AlphabetReverseFragment();
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_alphabet_reverse, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        AlphabetRepository.get(requireContext()).loadAll(cards -> {
            if (!isAdded()) return;
            populatePairs(view, cards);
        });
    }

    private void populatePairs(View rootView, List<AlphabetCard> cards) {
        LinearLayout container = rootView.findViewById(R.id.reverse_rows_container);
        if (container == null || cards == null || cards.isEmpty()) return;
        container.removeAllViews();

        int neutralBg = ContextCompat.getColor(requireContext(), R.color.option_neutral);
        LayoutInflater inflater = LayoutInflater.from(requireContext());

        // 13 rows:
        // Left column: cards 0..12 (A..M) -> e.g. "A ⟷ Z"
        // Right column: cards 13..25 (N..Z) -> e.g. "N ⟷ M"
        for (int i = 0; i < 13; i++) {
            AlphabetCard leftCard = (i < cards.size()) ? cards.get(i) : null;
            AlphabetCard rightCard = (i + 13 < cards.size()) ? cards.get(i + 13) : null;

            View row = inflater.inflate(R.layout.item_alphabet_reverse_row, container, false);
            if (i % 2 == 1) {
                row.setBackgroundColor(neutralBg);
            }
            if (i == 12) {
                View divider = row.findViewById(R.id.row_divider);
                if (divider != null) divider.setVisibility(View.GONE);
            }

            if (leftCard != null) {
                TextView ltr1 = row.findViewById(R.id.left_letter_1);
                TextView ltr2 = row.findViewById(R.id.left_letter_2);
                ltr1.setText(leftCard.letter);
                ltr2.setText(leftCard.opposite);
            }

            if (rightCard != null) {
                TextView ltr1 = row.findViewById(R.id.right_letter_1);
                TextView ltr2 = row.findViewById(R.id.right_letter_2);
                ltr1.setText(rightCard.letter);
                ltr2.setText(rightCard.opposite);
            }

            container.addView(row);
        }
    }
}

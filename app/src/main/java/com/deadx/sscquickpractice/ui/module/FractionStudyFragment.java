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
import com.deadx.sscquickpractice.data.model.FractionCard;
import com.deadx.sscquickpractice.data.repository.FractionRepository;
import com.deadx.sscquickpractice.ui.view.FractionView;
import com.deadx.sscquickpractice.util.FractionFormatter;

import java.util.List;

public class FractionStudyFragment extends Fragment {

    public static FractionStudyFragment newInstance() {
        return new FractionStudyFragment();
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_study_fraction, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        FractionRepository.get(requireContext()).loadAll(cards -> {
            if (!isAdded() || getView() == null) return;
            populateTable(view, cards);
        });
    }

    private void populateTable(View rootView, List<FractionCard> cards) {
        LinearLayout rowsContainer = rootView.findViewById(R.id.fraction_rows_container);
        if (rowsContainer == null || cards == null) return;
        rowsContainer.removeAllViews();

        int neutralBg = ContextCompat.getColor(requireContext(), R.color.option_neutral);
        int fractionColor = ContextCompat.getColor(requireContext(), R.color.navy);
        LayoutInflater inflater = LayoutInflater.from(requireContext());

        for (int i = 0; i < 10; i++) {
            FractionCard leftCard = (i < cards.size()) ? cards.get(i) : null;
            FractionCard rightCard = (i + 10 < cards.size()) ? cards.get(i + 10) : null;

            View rowView = inflater.inflate(R.layout.item_fraction_table_row, rowsContainer, false);
            if (i % 2 == 1) {
                rowView.setBackgroundColor(neutralBg);
            }
            if (i == 9) {
                View divider = rowView.findViewById(R.id.row_divider);
                if (divider != null) divider.setVisibility(View.GONE);
            }

            if (leftCard != null) {
                FractionView leftFrac = rowView.findViewById(R.id.left_fraction_view);
                TextView leftPercent = rowView.findViewById(R.id.left_percentage_text);
                TextView leftDecimal = rowView.findViewById(R.id.left_decimal_text);
                leftFrac.setTextColor(fractionColor);
                leftFrac.setTextSizeSp(15.5f);
                leftFrac.setFromText(leftCard.numerator + "/" + leftCard.denominator);
                bindPercentageText(leftCard, leftPercent, leftDecimal);
            }

            if (rightCard != null) {
                FractionView rightFrac = rowView.findViewById(R.id.right_fraction_view);
                TextView rightPercent = rowView.findViewById(R.id.right_percentage_text);
                TextView rightDecimal = rowView.findViewById(R.id.right_decimal_text);
                rightFrac.setTextColor(fractionColor);
                rightFrac.setTextSizeSp(15.5f);
                rightFrac.setFromText(rightCard.numerator + "/" + rightCard.denominator);
                bindPercentageText(rightCard, rightPercent, rightDecimal);
            }

            rowsContainer.addView(rowView);
        }
    }

    private void bindPercentageText(FractionCard card, TextView percentText, TextView decimalText) {
        String disp = card.percentageDisplay;
        if (disp != null && disp.contains("(")) {
            int openIdx = disp.indexOf('(');
            String primary = disp.substring(0, openIdx).trim();
            String secondary = disp.substring(openIdx).trim();
            percentText.setText(FractionFormatter.format(primary, 1.0f, 0.82f));
            decimalText.setText(secondary);
        } else {
            percentText.setText(FractionFormatter.format(disp, 1.0f, 0.82f));
            decimalText.setText(card.decimalDisplay != null ? card.decimalDisplay : "");
        }
    }
}

package com.deadx.sscquickpractice.ui.module;

import android.graphics.Typeface;
import android.os.Bundle;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.deadx.sscquickpractice.R;
import com.google.android.material.chip.Chip;
import com.google.android.material.color.MaterialColors;

public class TablesStudyFragment extends Fragment {

    private static final int MIN_TABLE = 2;
    private static final int MAX_TABLE = 40;
    private static final int COL_WIDTH_DP = 54;

    private static final int[] COL_COLORS = {
            R.color.table_row_1,
            R.color.table_row_2,
            R.color.table_row_3,
            R.color.table_row_4,
            R.color.table_row_5,
            R.color.table_row_6,
            R.color.table_row_7,
            R.color.table_row_8,
            R.color.table_row_9,
            R.color.table_row_10
    };

    private HorizontalScrollView horizontalScroll;
    private boolean scrollingFromChip;

    public static TablesStudyFragment newInstance() {
        return new TablesStudyFragment();
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_study_tables, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        horizontalScroll = view.findViewById(R.id.table_hscroll);
        LinearLayout pinnedContainer = view.findViewById(R.id.pinned_rows_container);
        LinearLayout rowsContainer = view.findViewById(R.id.table_rows_container);

        buildTable(pinnedContainer, rowsContainer);
        setupRangeChips(view);
    }

    private void buildTable(LinearLayout pinnedContainer, LinearLayout rowsContainer) {
        float density = getResources().getDisplayMetrics().density;
        int colWidthPx = Math.round(COL_WIDTH_DP * density);
        int dividerPx = Math.max(1, Math.round(density));

        int dividerColor = ContextCompat.getColor(requireContext(), R.color.divider);
        int neutralBg = ContextCompat.getColor(requireContext(), R.color.option_neutral);
        int navyColor = ContextCompat.getColor(requireContext(), R.color.navy);
        int mutedColor = ContextCompat.getColor(requireContext(), R.color.text_muted);
        int onSurfaceColor = MaterialColors.getColor(
                requireView(), com.google.android.material.R.attr.colorOnSurface);

        pinnedContainer.removeAllViews();
        rowsContainer.removeAllViews();

        // 10 rows (×1 .. ×10), each column colored differently
        for (int i = 0; i < 10; i++) {
            int multiplier = i + 1;
            boolean isFirstRow = i == 0;

            // Left pinned multiplier cell
            TextView pinnedCell = new TextView(requireContext());
            pinnedCell.setLayoutParams(new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
            pinnedCell.setGravity(Gravity.CENTER);
            pinnedCell.setBackgroundColor(neutralBg);
            pinnedCell.setText("×" + multiplier);
            pinnedCell.setTextColor(isFirstRow ? navyColor : mutedColor);
            pinnedCell.setTextSize(12f);
            pinnedCell.setTypeface(null, Typeface.BOLD);
            pinnedContainer.addView(pinnedCell);

            // Scrollable data row across tables 2..40
            LinearLayout rowLayout = new LinearLayout(requireContext());
            rowLayout.setLayoutParams(new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, 0, 1f));
            rowLayout.setOrientation(LinearLayout.HORIZONTAL);

            for (int base = MIN_TABLE; base <= MAX_TABLE; base++) {
                int colBg = ContextCompat.getColor(
                        requireContext(), COL_COLORS[(base - MIN_TABLE) % COL_COLORS.length]);
                TextView cell = new TextView(requireContext());
                cell.setLayoutParams(new LinearLayout.LayoutParams(
                        colWidthPx, ViewGroup.LayoutParams.MATCH_PARENT));
                cell.setGravity(Gravity.CENTER);
                cell.setBackgroundColor(colBg);
                cell.setText(String.valueOf(base * multiplier));
                cell.setTextColor(isFirstRow ? navyColor : onSurfaceColor);
                cell.setTextSize(14.5f);
                cell.setTypeface(null, Typeface.BOLD);
                rowLayout.addView(cell);

                if (base < MAX_TABLE) {
                    rowLayout.addView(createVerticalDivider(dividerPx, dividerColor));
                }
            }
            rowsContainer.addView(rowLayout);

            if (i < 9) {
                pinnedContainer.addView(createHorizontalDivider(dividerPx, dividerColor));
                rowsContainer.addView(createHorizontalDivider(dividerPx, dividerColor));
            }
        }
    }

    private void setupRangeChips(View root) {
        Chip chip2 = root.findViewById(R.id.chip_range_2_10);
        Chip chip11 = root.findViewById(R.id.chip_range_11_20);
        Chip chip21 = root.findViewById(R.id.chip_range_21_30);
        Chip chip31 = root.findViewById(R.id.chip_range_31_40);

        float density = getResources().getDisplayMetrics().density;
        int colStepPx = Math.round(COL_WIDTH_DP * density) + Math.max(1, Math.round(density));

        chip2.setOnClickListener(v -> scrollToTable(2, colStepPx));
        chip11.setOnClickListener(v -> scrollToTable(11, colStepPx));
        chip21.setOnClickListener(v -> scrollToTable(21, colStepPx));
        chip31.setOnClickListener(v -> scrollToTable(31, colStepPx));

        horizontalScroll.setOnScrollChangeListener((v, scrollX, scrollY, oldScrollX, oldScrollY) -> {
            if (scrollingFromChip) {
                return;
            }
            int firstVisibleTable = MIN_TABLE + Math.round(scrollX / (float) colStepPx);
            if (firstVisibleTable >= 31) {
                chip31.setChecked(true);
            } else if (firstVisibleTable >= 21) {
                chip21.setChecked(true);
            } else if (firstVisibleTable >= 11) {
                chip11.setChecked(true);
            } else {
                chip2.setChecked(true);
            }
        });
    }

    private void scrollToTable(int startTable, int colStepPx) {
        if (horizontalScroll == null) {
            return;
        }
        int targetX = Math.max(0, (startTable - MIN_TABLE) * colStepPx);
        scrollingFromChip = true;
        horizontalScroll.smoothScrollTo(targetX, 0);
        horizontalScroll.postDelayed(() -> scrollingFromChip = false, 350);
    }

    private View createVerticalDivider(int widthPx, int color) {
        View divider = new View(requireContext());
        divider.setLayoutParams(new LinearLayout.LayoutParams(
                widthPx, ViewGroup.LayoutParams.MATCH_PARENT));
        divider.setBackgroundColor(color);
        return divider;
    }

    private View createHorizontalDivider(int heightPx, int color) {
        View divider = new View(requireContext());
        divider.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, heightPx));
        divider.setBackgroundColor(color);
        return divider;
    }
}

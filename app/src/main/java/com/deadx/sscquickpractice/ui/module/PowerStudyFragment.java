package com.deadx.sscquickpractice.ui.module;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.deadx.sscquickpractice.R;
import com.deadx.sscquickpractice.data.model.PowerCard;
import com.deadx.sscquickpractice.data.repository.PowerRepository;
import com.google.android.material.tabs.TabLayout;

import java.util.ArrayList;
import java.util.List;

public class PowerStudyFragment extends Fragment {

    private List<PowerCard> powerCards = new ArrayList<>();
    private TabLayout tabLayout;
    private float swipeDownX;
    private float swipeDownY;

    public static PowerStudyFragment newInstance() {
        return new PowerStudyFragment();
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_study_power, container, false);
    }

    @SuppressLint("ClickableViewAccessibility")
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        tabLayout = view.findViewById(R.id.tab_layout_power);
        tabLayout.addTab(tabLayout.newTab().setText("Squares"));
        tabLayout.addTab(tabLayout.newTab().setText("Cubes"));

        View powerTableScroll = view.findViewById(R.id.power_table_scroll);
        powerTableScroll.setOnTouchListener((v, event) -> {
            switch (event.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    swipeDownX = event.getX();
                    swipeDownY = event.getY();
                    break;
                case MotionEvent.ACTION_UP:
                    float deltaX = event.getX() - swipeDownX;
                    float deltaY = event.getY() - swipeDownY;
                    float threshold = 72 * getResources().getDisplayMetrics().density;
                    if (Math.abs(deltaX) > threshold && Math.abs(deltaX) > Math.abs(deltaY) * 1.2f) {
                        int current = tabLayout.getSelectedTabPosition();
                        int next = deltaX < 0 ? current + 1 : current - 1;
                        if (next >= 0 && next < tabLayout.getTabCount()) {
                            tabLayout.selectTab(tabLayout.getTabAt(next));
                        }
                    }
                    break;
                default:
                    break;
            }
            return false;
        });

        tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                populateTable(view, tab.getPosition() == 1);
            }

            @Override
            public void onTabUnselected(TabLayout.Tab tab) {
            }

            @Override
            public void onTabReselected(TabLayout.Tab tab) {
            }
        });

        PowerRepository.get(requireContext()).loadAll(cards -> {
            if (!isAdded() || getView() == null) return;
            powerCards = cards == null ? new ArrayList<>() : cards;
            populateTable(view, tabLayout.getSelectedTabPosition() == 1);
        });
    }

    private void populateTable(View rootView, boolean cubes) {
        LinearLayout rows = rootView.findViewById(R.id.power_rows_container);
        if (rows == null) return;

        TextView leftHeader = rootView.findViewById(R.id.power_left_value_header);
        TextView rightHeader = rootView.findViewById(R.id.power_right_value_header);
        if (leftHeader != null) leftHeader.setText(cubes ? "CUBE" : "SQUARE");
        if (rightHeader != null) rightHeader.setText(cubes ? "CUBE" : "SQUARE");

        rows.removeAllViews();
        LayoutInflater inflater = LayoutInflater.from(requireContext());
        int neutralBg = ContextCompat.getColor(requireContext(), R.color.option_neutral);
        int leftRangeSize = Math.min(20, powerCards.size());

        for (int i = 0; i < leftRangeSize; i++) {
            View row = inflater.inflate(R.layout.item_power_table_row, rows, false);
            bindCell(row, R.id.left_base, R.id.left_value, powerCards.get(i), cubes);
            if (i + 20 < powerCards.size()) {
                bindCell(row, R.id.right_base, R.id.right_value, powerCards.get(i + 20), cubes);
            }
            if (i % 2 == 1) {
                row.setBackgroundColor(neutralBg);
            }
            rows.addView(row);
        }
    }

    private void bindCell(View row, int baseId, int valueId, PowerCard card, boolean cubes) {
        TextView base = row.findViewById(baseId);
        TextView value = row.findViewById(valueId);
        base.setText(String.valueOf(card.base));
        value.setText(String.valueOf(cubes ? card.cube : card.square));
    }
}

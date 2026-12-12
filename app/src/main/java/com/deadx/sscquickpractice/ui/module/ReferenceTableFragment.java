package com.deadx.sscquickpractice.ui.module;

import android.content.res.ColorStateList;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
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
import com.deadx.sscquickpractice.util.JsonLoader;
import com.deadx.sscquickpractice.util.Modules;
import com.deadx.sscquickpractice.util.PrefsManager;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.util.Locale;

public class ReferenceTableFragment extends Fragment {

    private static final String ARG_MODULE = "arg_module";

    private String module;
    private String currentQuery = "";
    private LinearLayout rows;
    private TextView countText;
    private MaterialButton btnMarkStudied;

    public static ReferenceTableFragment newInstance(String module) {
        Bundle args = new Bundle();
        args.putString(ARG_MODULE, module);
        ReferenceTableFragment fragment = new ReferenceTableFragment();
        fragment.setArguments(args);
        return fragment;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_study_reference, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        module = requireArguments().getString(ARG_MODULE, "");
        rows = view.findViewById(R.id.reference_rows_container);
        countText = view.findViewById(R.id.ref_count_text);
        btnMarkStudied = view.findViewById(R.id.btn_ref_mark_studied);
        TextInputEditText searchInput = view.findViewById(R.id.ref_search_input);

        TextView col1 = view.findViewById(R.id.ref_col_1);
        TextView col2 = view.findViewById(R.id.ref_col_2);
        TextView col3 = view.findViewById(R.id.ref_col_3);

        switch (module) {
            case Modules.MAMMALS:
                col1.setText("MAMMAL");
                col3.setText("YOUNG ONE");
                break;
            case Modules.ANIMAL_GROUPS:
                col1.setText("ANIMAL");
                col3.setText("GROUP NAME");
                break;
            case Modules.MAMMAL_GENDERS:
                setupThreeColumns(view, col1, col2, col3,
                        "ANIMAL", "MALE", "FEMALE", 1.1f, 1.0f, 1.0f, 12, 10);
                break;
            case Modules.PYTHAGOREAN:
                setupThreeColumns(view, col1, col2, col3,
                        "TRIPLET (a, b, c)", "HYP (c)", "NOTE / MULTIPLIER", 1.2f, 0.8f, 1.2f, 16, 11);
                break;
            default:
                break;
        }

        btnMarkStudied.setOnClickListener(v -> {
            boolean next = !PrefsManager.isModuleCompleted(requireContext(), module);
            PrefsManager.setModuleCompleted(requireContext(), module, next);
            updateStudiedButton();
        });
        updateStudiedButton();

        searchInput.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                currentQuery = s == null ? "" : s.toString().trim().toLowerCase(Locale.ROOT);
                renderRows();
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });

        renderRows();
    }

    private void updateStudiedButton() {
        boolean studied = PrefsManager.isModuleCompleted(requireContext(), module);
        if (studied) {
            btnMarkStudied.setText("Studied ✓");
            btnMarkStudied.setTextColor(
                    ContextCompat.getColor(requireContext(), R.color.correct_green));
            btnMarkStudied.setBackgroundTintList(ColorStateList.valueOf(
                    ContextCompat.getColor(requireContext(), R.color.correct_bg)));
        } else {
            btnMarkStudied.setText("Mark as Studied");
            btnMarkStudied.setTextColor(
                    ContextCompat.getColor(requireContext(), R.color.navy_dark));
            btnMarkStudied.setBackgroundTintList(ColorStateList.valueOf(
                    ContextCompat.getColor(requireContext(), R.color.icon_background)));
        }
    }

    private void renderRows() {
        switch (module) {
            case Modules.MAMMALS:
                populateTwoColumn(rows, "mammals_data.json", R.layout.item_mammal_row,
                        R.id.mammal_animal, R.id.mammal_young_one, "animal", "young_one");
                break;
            case Modules.ANIMAL_GROUPS:
                populateTwoColumn(rows, "animal_groups_data.json", R.layout.item_animal_group_row,
                        R.id.group_animal, R.id.group_name, "animal", "group_name");
                break;
            case Modules.MAMMAL_GENDERS:
                populateMaleFemale(rows);
                break;
            case Modules.PYTHAGOREAN:
                populatePythagorean(rows);
                break;
            default:
                break;
        }
    }

    private void setupThreeColumns(View root, TextView col1, TextView col2, TextView col3,
                                   String t1, String t2, String t3,
                                   float w1, float w2, float w3, int horizontalDp, int textSizeSp) {
        col1.setText(t1);
        col2.setText(t2);
        col3.setText(t3);
        col2.setVisibility(View.VISIBLE);

        setWeight(col1, w1);
        setWeight(col2, w2);
        setWeight(col3, w3);

        col1.setTextSize(textSizeSp);
        col2.setTextSize(textSizeSp);
        col3.setTextSize(textSizeSp);

        int pad = Math.round(horizontalDp * getResources().getDisplayMetrics().density);
        View header = root.findViewById(R.id.reference_header_row);
        header.setPadding(pad, header.getPaddingTop(), pad, header.getPaddingBottom());
    }

    private void setWeight(TextView view, float weight) {
        LinearLayout.LayoutParams params = (LinearLayout.LayoutParams) view.getLayoutParams();
        params.weight = weight;
        view.setLayoutParams(params);
    }

    private void populateTwoColumn(LinearLayout rows, String assetName, int rowLayoutId,
                                   int leftId, int rightId, String leftKey, String rightKey) {
        try {
            JSONArray data = JsonLoader.readArray(requireContext(), assetName);
            rows.removeAllViews();
            LayoutInflater inflater = LayoutInflater.from(requireContext());
            int altBg = ContextCompat.getColor(requireContext(), R.color.table_row_alt);
            int shown = 0;
            for (int i = 0; i < data.length(); i++) {
                JSONObject obj = data.getJSONObject(i);
                String leftVal = obj.optString(leftKey);
                String rightVal = obj.optString(rightKey);
                if (!currentQuery.isEmpty()
                        && !leftVal.toLowerCase(Locale.ROOT).contains(currentQuery)
                        && !rightVal.toLowerCase(Locale.ROOT).contains(currentQuery)) {
                    continue;
                }
                View row = inflater.inflate(rowLayoutId, rows, false);
                TextView left = row.findViewById(leftId);
                TextView right = row.findViewById(rightId);
                left.setText(leftVal);
                right.setText(rightVal);
                if (shown % 2 == 1) row.setBackgroundColor(altBg);
                rows.addView(row);
                shown++;
            }
            updateCountText(shown, data.length());
        } catch (IOException | JSONException ignored) {
            rows.removeAllViews();
        }
    }

    private void populateMaleFemale(LinearLayout rows) {
        try {
            JSONArray data = JsonLoader.readArray(requireContext(), "male_female_mammals_data.json");
            rows.removeAllViews();
            LayoutInflater inflater = LayoutInflater.from(requireContext());
            int altBg = ContextCompat.getColor(requireContext(), R.color.table_row_alt);
            int shown = 0;
            for (int i = 0; i < data.length(); i++) {
                JSONObject obj = data.getJSONObject(i);
                String animalVal = obj.optString("animal");
                String maleVal = obj.optString("male");
                String femaleVal = obj.optString("female").trim();
                if (!currentQuery.isEmpty()
                        && !animalVal.toLowerCase(Locale.ROOT).contains(currentQuery)
                        && !maleVal.toLowerCase(Locale.ROOT).contains(currentQuery)
                        && !femaleVal.toLowerCase(Locale.ROOT).contains(currentQuery)) {
                    continue;
                }
                View row = inflater.inflate(R.layout.item_male_female_row, rows, false);
                TextView animal = row.findViewById(R.id.mf_animal);
                TextView male = row.findViewById(R.id.mf_male);
                TextView female = row.findViewById(R.id.mf_female);
                animal.setText(animalVal);
                male.setText(maleVal);
                female.setText(femaleVal);
                if (shown % 2 == 1) row.setBackgroundColor(altBg);
                rows.addView(row);
                shown++;
            }
            updateCountText(shown, data.length());
        } catch (IOException | JSONException ignored) {
            rows.removeAllViews();
        }
    }

    private void populatePythagorean(LinearLayout rows) {
        try {
            JSONArray data = JsonLoader.readArray(requireContext(), "pythagorean_triplets_data.json");
            rows.removeAllViews();
            LayoutInflater inflater = LayoutInflater.from(requireContext());
            int altBg = ContextCompat.getColor(requireContext(), R.color.table_row_alt);
            int shown = 0;
            for (int i = 0; i < data.length(); i++) {
                JSONObject obj = data.getJSONObject(i);
                int a = obj.optInt("a");
                int b = obj.optInt("b");
                int c = obj.optInt("c");
                String note = obj.optString("note", "");
                String tripletStr = "(" + a + ", " + b + ", " + c + ")";
                String hypStr = "c = " + c;
                if (!currentQuery.isEmpty()
                        && !tripletStr.toLowerCase(Locale.ROOT).contains(currentQuery)
                        && !hypStr.toLowerCase(Locale.ROOT).contains(currentQuery)
                        && !note.toLowerCase(Locale.ROOT).contains(currentQuery)) {
                    continue;
                }

                View row = inflater.inflate(R.layout.item_pythagorean_row, rows, false);
                TextView triplet = row.findViewById(R.id.pyth_triplet);
                TextView hyp = row.findViewById(R.id.pyth_hypotenuse);
                TextView noteView = row.findViewById(R.id.pyth_note);

                triplet.setText(tripletStr);
                hyp.setText(hypStr);
                noteView.setText(note);

                if (shown % 2 == 1) row.setBackgroundColor(altBg);
                rows.addView(row);
                shown++;
            }
            updateCountText(shown, data.length());
        } catch (IOException | JSONException ignored) {
            rows.removeAllViews();
        }
    }

    private void updateCountText(int shown, int total) {
        if (countText == null) {
            return;
        }
        if (currentQuery.isEmpty()) {
            countText.setText("Showing " + total + " entries");
        } else {
            countText.setText("Showing " + shown + " of " + total + " matching entries");
        }
    }
}

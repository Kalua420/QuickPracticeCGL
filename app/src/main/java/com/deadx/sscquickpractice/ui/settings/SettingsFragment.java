package com.deadx.sscquickpractice.ui.settings;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.fragment.app.Fragment;

import com.deadx.sscquickpractice.R;
import com.deadx.sscquickpractice.data.repository.StatsRepository;
import com.deadx.sscquickpractice.util.PrefsManager;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;

public class SettingsFragment extends Fragment {

    private ChipGroup themeGroup;
    private ChipGroup timerGroup;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_settings, container, false);

        themeGroup = view.findViewById(R.id.chip_group_theme);
        timerGroup = view.findViewById(R.id.chip_group_timer);

        setupThemeChips();
        setupTimerChips();

        view.findViewById(R.id.btn_reset).setOnClickListener(v -> confirmReset());

        return view;
    }

    private void setupThemeChips() {
        int currentMode = PrefsManager.getNightMode(requireContext());
        Chip chipSystem = themeGroup.findViewById(R.id.chip_theme_system);
        Chip chipLight = themeGroup.findViewById(R.id.chip_theme_light);
        Chip chipDark = themeGroup.findViewById(R.id.chip_theme_dark);

        if (currentMode == AppCompatDelegate.MODE_NIGHT_NO) {
            chipLight.setChecked(true);
        } else if (currentMode == AppCompatDelegate.MODE_NIGHT_YES) {
            chipDark.setChecked(true);
        } else {
            chipSystem.setChecked(true);
        }

        View.OnClickListener listener = v -> {
            int chosen = AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM;
            if (v.getId() == R.id.chip_theme_light) {
                chosen = AppCompatDelegate.MODE_NIGHT_NO;
            } else if (v.getId() == R.id.chip_theme_dark) {
                chosen = AppCompatDelegate.MODE_NIGHT_YES;
            }
            if (chosen != PrefsManager.getNightMode(requireContext())) {
                PrefsManager.setNightMode(requireContext(), chosen);
                AppCompatDelegate.setDefaultNightMode(chosen);
            }
        };
        chipSystem.setOnClickListener(listener);
        chipLight.setOnClickListener(listener);
        chipDark.setOnClickListener(listener);
    }

    private void setupTimerChips() {
        int seconds = PrefsManager.getRapidFireSeconds(requireContext());
        Chip chip45 = timerGroup.findViewById(R.id.chip_timer_45);
        Chip chip60 = timerGroup.findViewById(R.id.chip_timer_60);
        Chip chip90 = timerGroup.findViewById(R.id.chip_timer_90);

        if (seconds == 45) {
            chip45.setChecked(true);
        } else if (seconds == 90) {
            chip90.setChecked(true);
        } else {
            chip60.setChecked(true);
        }

        View.OnClickListener listener = v -> {
            int chosen = 60;
            if (v.getId() == R.id.chip_timer_45) {
                chosen = 45;
            } else if (v.getId() == R.id.chip_timer_90) {
                chosen = 90;
            }
            PrefsManager.setRapidFireSeconds(requireContext(), chosen);
        };
        chip45.setOnClickListener(listener);
        chip60.setOnClickListener(listener);
        chip90.setOnClickListener(listener);
    }

    private void confirmReset() {
        new AlertDialog.Builder(requireContext())
                .setTitle("Reset all progress?")
                .setMessage("This clears accuracy, streak, weak cards and session history. "
                        + "The question bank stays untouched.")
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Reset", (dialog, which) -> {
                    StatsRepository.get(requireContext()).resetAll();
                    Toast.makeText(requireContext(), "Progress reset", Toast.LENGTH_SHORT).show();
                })
                .show();
    }
}

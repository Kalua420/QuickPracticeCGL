package com.deadx.sscquickpractice.ui.module;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.viewpager2.adapter.FragmentStateAdapter;
import androidx.viewpager2.widget.ViewPager2;

import com.deadx.sscquickpractice.R;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;

public class AlphabetStudyFragment extends Fragment {

    public interface OnTabChangedListener {
        void onAlphabetTabChanged(String subtitle);
    }

    private ViewPager2 viewPager;

    public static AlphabetStudyFragment newInstance() {
        return new AlphabetStudyFragment();
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_study_alphabet, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        TabLayout tabLayout = view.findViewById(R.id.tab_layout_alphabet);
        viewPager = view.findViewById(R.id.alphabet_view_pager);

        viewPager.setAdapter(new FragmentStateAdapter(this) {
            @NonNull
            @Override
            public Fragment createFragment(int position) {
                return position == 1
                        ? AlphabetReverseFragment.newInstance()
                        : AlphabetValuesFragment.newInstance();
            }

            @Override
            public int getItemCount() {
                return 2;
            }
        });

        new TabLayoutMediator(tabLayout, viewPager, (tab, position) ->
                tab.setText(position == 0 ? "Values" : "Opposites")).attach();

        viewPager.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                super.onPageSelected(position);
                if (getActivity() instanceof OnTabChangedListener) {
                    ((OnTabChangedListener) getActivity()).onAlphabetTabChanged(
                            position == 1 ? "Opposite pairs" : "26 quick reference cards");
                }
            }
        });
    }

    public String getPracticeFocus() {
        return (viewPager != null && viewPager.getCurrentItem() == 1) ? "opposite" : "forward";
    }
}

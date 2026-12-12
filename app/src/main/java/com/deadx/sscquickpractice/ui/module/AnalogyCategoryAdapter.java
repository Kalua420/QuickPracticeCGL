package com.deadx.sscquickpractice.ui.module;

import android.content.res.ColorStateList;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.deadx.sscquickpractice.R;
import com.deadx.sscquickpractice.data.model.AnalogyCategory;
import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public class AnalogyCategoryAdapter extends RecyclerView.Adapter<AnalogyCategoryAdapter.ViewHolder> {

    public interface OnCategoryClickListener {
        void onCategoryClick(AnalogyCategory category);
    }

    private final List<AnalogyCategory> items = new ArrayList<>();
    private final Set<String> completedIds = new HashSet<>();
    private final OnCategoryClickListener listener;
    private List<AnalogyCategory> allCategories = new ArrayList<>();

    public AnalogyCategoryAdapter(OnCategoryClickListener listener) {
        this.listener = listener;
    }

    public void setAllCategories(List<AnalogyCategory> all) {
        this.allCategories = all == null ? new ArrayList<>() : new ArrayList<>(all);
    }

    public void submitList(List<AnalogyCategory> categories, Set<String> completed) {
        items.clear();
        if (categories != null) {
            items.addAll(categories);
        }
        completedIds.clear();
        if (completed != null) {
            completedIds.addAll(completed);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_analogy_category, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        AnalogyCategory category = items.get(position);
        int displayNum = findCategoryNumber(category.id, position + 1);

        holder.icon.setText(category.icon);
        String prefix = category.isPyqSet ? "PYQ SET" : "CATEGORY";
        String badgeText = String.format(Locale.ROOT, "%s %02d · %s",
                prefix, displayNum, category.badge.toUpperCase(Locale.ROOT));
        holder.badge.setText(badgeText);
        holder.title.setText(category.title);
        holder.keyConcept.setText(category.keyConcept);
        holder.exampleCount.setText(category.examples.size()
                + (category.isPyqSet ? " questions" : " examples"));
        holder.viewChartButton.setText(category.isPyqSet ? "View PYQs" : "View Chart");

        boolean completed = completedIds.contains(category.id);
        if (completed) {
            holder.statusBadge.setText("Completed ✓");
            holder.statusBadge.setTextColor(
                    ContextCompat.getColor(holder.itemView.getContext(), R.color.correct_green));
            holder.statusBadge.setBackgroundTintList(ColorStateList.valueOf(
                    ContextCompat.getColor(holder.itemView.getContext(), R.color.correct_bg)));
        } else {
            holder.statusBadge.setText("Not studied");
            holder.statusBadge.setTextColor(
                    ContextCompat.getColor(holder.itemView.getContext(), R.color.text_muted));
            holder.statusBadge.setBackgroundTintList(ColorStateList.valueOf(
                    ContextCompat.getColor(holder.itemView.getContext(), R.color.icon_background)));
        }

        View.OnClickListener open = v -> listener.onCategoryClick(category);
        holder.itemView.setOnClickListener(open);
        holder.viewChartButton.setOnClickListener(open);
    }

    private int findCategoryNumber(String id, int fallback) {
        for (int i = 0; i < allCategories.size(); i++) {
            if (id.equals(allCategories.get(i).id)) {
                return i + 1;
            }
        }
        return fallback;
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final TextView icon;
        final TextView badge;
        final TextView title;
        final TextView keyConcept;
        final TextView exampleCount;
        final TextView statusBadge;
        final MaterialButton viewChartButton;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            icon = itemView.findViewById(R.id.cat_icon);
            badge = itemView.findViewById(R.id.cat_badge);
            title = itemView.findViewById(R.id.cat_title);
            keyConcept = itemView.findViewById(R.id.cat_key_concept);
            exampleCount = itemView.findViewById(R.id.cat_example_count);
            statusBadge = itemView.findViewById(R.id.cat_status_badge);
            viewChartButton = itemView.findViewById(R.id.btn_view_chart);
        }
    }
}

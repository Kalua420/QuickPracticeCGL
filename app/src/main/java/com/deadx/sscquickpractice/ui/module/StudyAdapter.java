package com.deadx.sscquickpractice.ui.module;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.deadx.sscquickpractice.R;
import com.deadx.sscquickpractice.ui.view.FractionView;
import com.deadx.sscquickpractice.util.FractionFormatter;

import java.util.ArrayList;
import java.util.List;

public class StudyAdapter extends RecyclerView.Adapter<StudyAdapter.StudyViewHolder> {

    private final List<StudyRow> items = new ArrayList<>();

    public void setItems(List<StudyRow> newItems) {
        items.clear();
        if (newItems != null) {
            items.addAll(newItems);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public StudyViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_study_row, parent, false);
        return new StudyViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull StudyViewHolder holder, int position) {
        StudyRow row = items.get(position);
        if (row.fraction != null) {
            holder.fractionView.setVisibility(View.VISIBLE);
            holder.primaryText.setVisibility(View.GONE);
            holder.fractionView.setTextSizeSp(30f);
            holder.fractionView.setFromText(row.fraction);
        } else {
            holder.fractionView.setVisibility(View.GONE);
            holder.primaryText.setVisibility(View.VISIBLE);
            holder.primaryText.setText(FractionFormatter.format(row.primaryText));
        }

        holder.secondaryText.setText(FractionFormatter.format(row.secondaryText));
        if (row.detailText != null && !row.detailText.isEmpty()) {
            holder.detailText.setVisibility(View.VISIBLE);
            holder.detailText.setText(FractionFormatter.format(row.detailText));
        } else {
            holder.detailText.setVisibility(View.GONE);
        }
        holder.badge.setText(row.badge);
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class StudyViewHolder extends RecyclerView.ViewHolder {
        final FractionView fractionView;
        final TextView primaryText;
        final TextView secondaryText;
        final TextView detailText;
        final TextView badge;

        StudyViewHolder(@NonNull View itemView) {
            super(itemView);
            fractionView = itemView.findViewById(R.id.study_fraction_view);
            primaryText = itemView.findViewById(R.id.study_primary_text);
            secondaryText = itemView.findViewById(R.id.study_secondary_text);
            detailText = itemView.findViewById(R.id.study_detail_text);
            badge = itemView.findViewById(R.id.study_badge);
        }
    }
}

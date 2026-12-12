package com.deadx.sscquickpractice.ui.module;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.deadx.sscquickpractice.R;
import com.deadx.sscquickpractice.data.model.AnalogyExample;

import java.util.ArrayList;
import java.util.List;

public class AnalogyExampleAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    public static final int MODE_TABLE = 0;
    public static final int MODE_STACKED = 1;

    private final int mode;
    private final List<AnalogyExample> items = new ArrayList<>();

    public AnalogyExampleAdapter(int mode) {
        this.mode = mode;
    }

    public void submitList(List<AnalogyExample> examples) {
        items.clear();
        if (examples != null) {
            items.addAll(examples);
        }
        notifyDataSetChanged();
    }

    @Override
    public int getItemViewType(int position) {
        return mode;
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(parent.getContext());
        if (viewType == MODE_STACKED) {
            View view = inflater.inflate(R.layout.item_analogy_stacked_row, parent, false);
            return new StackedViewHolder(view);
        }
        View view = inflater.inflate(R.layout.item_analogy_table_row, parent, false);
        return new TableViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        AnalogyExample item = items.get(position);
        if (holder instanceof TableViewHolder) {
            TableViewHolder vh = (TableViewHolder) holder;
            vh.termA.setText(item.termA);
            vh.termB.setText(item.termB);
            int bgColor = ContextCompat.getColor(
                    vh.itemView.getContext(),
                    position % 2 == 1 ? R.color.table_row_alt : R.color.surface_card);
            vh.rowContainer.setBackgroundColor(bgColor);
            vh.divider.setVisibility(position == items.size() - 1 ? View.GONE : View.VISIBLE);
        } else if (holder instanceof StackedViewHolder) {
            StackedViewHolder vh = (StackedViewHolder) holder;
            vh.termA.setText(item.termA);
            vh.termB.setText(item.termB);
        }
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class TableViewHolder extends RecyclerView.ViewHolder {
        final View rowContainer;
        final TextView termA;
        final TextView termB;
        final View divider;

        TableViewHolder(@NonNull View itemView) {
            super(itemView);
            rowContainer = itemView.findViewById(R.id.analogy_row_container);
            termA = itemView.findViewById(R.id.analogy_term_a);
            termB = itemView.findViewById(R.id.analogy_term_b);
            divider = itemView.findViewById(R.id.analogy_row_divider);
        }
    }

    static class StackedViewHolder extends RecyclerView.ViewHolder {
        final TextView termA;
        final TextView termB;

        StackedViewHolder(@NonNull View itemView) {
            super(itemView);
            termA = itemView.findViewById(R.id.stacked_term_a);
            termB = itemView.findViewById(R.id.stacked_term_b);
        }
    }
}

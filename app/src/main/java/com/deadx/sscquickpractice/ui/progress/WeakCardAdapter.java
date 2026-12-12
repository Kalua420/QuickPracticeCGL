package com.deadx.sscquickpractice.ui.progress;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.deadx.sscquickpractice.R;
import com.deadx.sscquickpractice.data.model.WeakCardRow;
import com.deadx.sscquickpractice.util.FractionFormatter;
import com.deadx.sscquickpractice.util.Modules;

import java.util.ArrayList;
import java.util.List;

public class WeakCardAdapter extends RecyclerView.Adapter<WeakCardAdapter.WeakViewHolder> {

    public interface OnWeakCardClickListener {
        void onWeakCardClick(WeakCardRow row);
    }

    private final List<WeakCardRow> items = new ArrayList<>();
    private final OnWeakCardClickListener listener;

    public WeakCardAdapter(OnWeakCardClickListener listener) {
        this.listener = listener;
    }

    public void setItems(List<WeakCardRow> values) {
        items.clear();
        if (values != null) {
            items.addAll(values);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public WeakViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_weak_card, parent, false);
        return new WeakViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull WeakViewHolder holder, int position) {
        WeakCardRow row = items.get(position);
        holder.question.setText(FractionFormatter.format(row.question));
        holder.answer.setText(FractionFormatter.format("Answer: " + row.answer));
        String times = row.wrongCount == 1 ? "time" : "times";
        holder.meta.setText(Modules.subtitle(row.module) + " · missed "
                + row.wrongCount + " " + times);
        holder.itemView.setOnClickListener(v -> listener.onWeakCardClick(row));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class WeakViewHolder extends RecyclerView.ViewHolder {

        final TextView question;
        final TextView answer;
        final TextView meta;

        WeakViewHolder(@NonNull View itemView) {
            super(itemView);
            question = itemView.findViewById(R.id.weak_question);
            answer = itemView.findViewById(R.id.weak_answer);
            meta = itemView.findViewById(R.id.weak_meta);
        }
    }
}

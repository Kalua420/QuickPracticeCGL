package com.deadx.sscquickpractice.ui.module;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.deadx.sscquickpractice.R;
import com.deadx.sscquickpractice.data.repository.AnalogyRepository;

import java.util.ArrayList;
import java.util.List;

public class AnalogySearchAdapter extends RecyclerView.Adapter<AnalogySearchAdapter.ViewHolder> {

    public interface OnHitClickListener {
        void onHitClick(AnalogyRepository.SearchHit hit);
    }

    private final List<AnalogyRepository.SearchHit> hits = new ArrayList<>();
    private final OnHitClickListener listener;

    public AnalogySearchAdapter(OnHitClickListener listener) {
        this.listener = listener;
    }

    public void submitHits(List<AnalogyRepository.SearchHit> newHits) {
        hits.clear();
        if (newHits != null) {
            hits.addAll(newHits);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_analogy_search_hit, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        AnalogyRepository.SearchHit hit = hits.get(position);
        holder.categoryLabel.setText(hit.category.icon + " " + hit.category.title);
        holder.termA.setText(hit.example.termA);
        holder.termB.setText(hit.example.termB);
        holder.itemView.setOnClickListener(v -> listener.onHitClick(hit));
    }

    @Override
    public int getItemCount() {
        return hits.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final TextView categoryLabel;
        final TextView termA;
        final TextView termB;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            categoryLabel = itemView.findViewById(R.id.hit_category_label);
            termA = itemView.findViewById(R.id.hit_term_a);
            termB = itemView.findViewById(R.id.hit_term_b);
        }
    }
}

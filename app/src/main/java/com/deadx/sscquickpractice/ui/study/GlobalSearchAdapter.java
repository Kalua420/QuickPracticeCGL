package com.deadx.sscquickpractice.ui.study;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.deadx.sscquickpractice.R;
import com.deadx.sscquickpractice.data.repository.TopicCatalog;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class GlobalSearchAdapter extends RecyclerView.Adapter<GlobalSearchAdapter.HitHolder> {

    public interface OnHitClickListener {
        void onHitClick(TopicCatalog.GlobalSearchHit hit);
    }

    private final List<TopicCatalog.GlobalSearchHit> hits = new ArrayList<>();
    private final OnHitClickListener listener;

    public GlobalSearchAdapter(OnHitClickListener listener) {
        this.listener = listener;
    }

    public void submitHits(List<TopicCatalog.GlobalSearchHit> newHits) {
        hits.clear();
        if (newHits != null) {
            hits.addAll(newHits);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public HitHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_global_search_hit, parent, false);
        return new HitHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull HitHolder holder, int position) {
        TopicCatalog.GlobalSearchHit hit = hits.get(position);
        holder.badge.setText((hit.topic.subject.shortTitle + " · " + hit.topic.title)
                .toUpperCase(Locale.ROOT));
        holder.primary.setText(hit.primaryText);
        holder.secondary.setText(hit.secondaryText);
        holder.itemView.setOnClickListener(v -> listener.onHitClick(hit));
    }

    @Override
    public int getItemCount() {
        return hits.size();
    }

    static class HitHolder extends RecyclerView.ViewHolder {
        final TextView badge;
        final TextView primary;
        final TextView secondary;

        HitHolder(@NonNull View itemView) {
            super(itemView);
            badge = itemView.findViewById(R.id.global_hit_badge);
            primary = itemView.findViewById(R.id.global_hit_primary);
            secondary = itemView.findViewById(R.id.global_hit_secondary);
        }
    }
}

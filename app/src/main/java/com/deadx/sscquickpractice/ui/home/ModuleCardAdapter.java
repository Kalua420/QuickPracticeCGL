package com.deadx.sscquickpractice.ui.home;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.deadx.sscquickpractice.R;
import com.deadx.sscquickpractice.data.model.ModuleAccuracy;
import com.deadx.sscquickpractice.util.Modules;
import com.google.android.material.progressindicator.LinearProgressIndicator;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ModuleCardAdapter extends RecyclerView.Adapter<ModuleCardAdapter.ModuleViewHolder> {

    public interface OnModuleClickListener {
        void onModuleClick(String module);
    }

    private final List<String> modules = new ArrayList<>(Modules.all());
    private final Map<String, ModuleAccuracy> accuracy = new HashMap<>();
    private final OnModuleClickListener listener;

    public ModuleCardAdapter(OnModuleClickListener listener) {
        this.listener = listener;
    }

    public void setAccuracy(Map<String, ModuleAccuracy> values) {
        accuracy.clear();
        if (values != null) {
            accuracy.putAll(values);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ModuleViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_module_card, parent, false);
        return new ModuleViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ModuleViewHolder holder, int position) {
        String module = modules.get(position);
        holder.icon.setText(Modules.emoji(module));
        holder.title.setText(Modules.title(module));
        holder.subtitle.setText(Modules.subtitle(module));

        ModuleAccuracy value = accuracy.get(module);
        if (Modules.ANALOGY.equals(module)) {
            int completed = com.deadx.sscquickpractice.util.PrefsManager
                    .getCompletedAnalogyCount(holder.itemView.getContext());
            int totalCats = 10;
            if (value == null || value.totalCount == 0) {
                holder.accuracy.setText("Charts: " + completed + "/" + totalCats + " studied");
                holder.progressBar.setProgressCompat((completed * 100) / totalCats, true);
            } else {
                int pct = value.percent();
                holder.accuracy.setText(completed + "/" + totalCats + " charts · " + pct + "% quiz");
                holder.progressBar.setProgressCompat(pct, true);
            }
        } else if (value == null || value.totalCount == 0) {
            holder.accuracy.setText("Not attempted yet");
            holder.progressBar.setProgressCompat(0, false);
        } else {
            int pct = value.percent();
            holder.accuracy.setText("Accuracy: " + pct + "%");
            holder.progressBar.setProgressCompat(pct, true);
        }

        holder.itemView.setOnClickListener(view -> listener.onModuleClick(module));
    }

    @Override
    public int getItemCount() {
        return modules.size();
    }

    static class ModuleViewHolder extends RecyclerView.ViewHolder {

        final TextView icon;
        final TextView title;
        final TextView subtitle;
        final TextView accuracy;
        final LinearProgressIndicator progressBar;

        ModuleViewHolder(@NonNull View itemView) {
            super(itemView);
            icon = itemView.findViewById(R.id.module_icon);
            title = itemView.findViewById(R.id.module_title);
            subtitle = itemView.findViewById(R.id.module_subtitle);
            accuracy = itemView.findViewById(R.id.module_accuracy);
            progressBar = itemView.findViewById(R.id.module_progress_bar);
            progressBar.setMax(100);
        }
    }
}

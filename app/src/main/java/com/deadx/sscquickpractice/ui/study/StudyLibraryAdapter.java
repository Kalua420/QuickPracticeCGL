package com.deadx.sscquickpractice.ui.study;

import android.content.res.ColorStateList;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.deadx.sscquickpractice.R;
import com.deadx.sscquickpractice.data.model.ModuleAccuracy;
import com.deadx.sscquickpractice.data.model.StudyTopic;
import com.deadx.sscquickpractice.data.repository.AnalogyRepository;
import com.deadx.sscquickpractice.data.repository.TopicCatalog;
import com.deadx.sscquickpractice.util.Modules;
import com.deadx.sscquickpractice.util.PrefsManager;
import com.deadx.sscquickpractice.util.SubjectCategory;
import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class StudyLibraryAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    public interface TopicActionListener {
        void onStudyTopic(StudyTopic topic);

        void onQuizTopic(StudyTopic topic);
    }

    public static class RowItem {
        final boolean isHeader;
        final SubjectCategory subject;
        final int topicCount;
        final StudyTopic topic;

        private RowItem(SubjectCategory subject, int topicCount) {
            this.isHeader = true;
            this.subject = subject;
            this.topicCount = topicCount;
            this.topic = null;
        }

        private RowItem(StudyTopic topic) {
            this.isHeader = false;
            this.subject = topic.subject;
            this.topicCount = 0;
            this.topic = topic;
        }

        public static RowItem header(SubjectCategory subject, int topicCount) {
            return new RowItem(subject, topicCount);
        }

        public static RowItem topic(StudyTopic topic) {
            return new RowItem(topic);
        }
    }

    private static final int TYPE_HEADER = 0;
    private static final int TYPE_TOPIC = 1;

    private final List<RowItem> items = new ArrayList<>();
    private final Map<String, ModuleAccuracy> accuracyMap = new HashMap<>();
    private final TopicActionListener listener;

    public StudyLibraryAdapter(TopicActionListener listener) {
        this.listener = listener;
    }

    public void submitItems(List<RowItem> rows, Map<String, ModuleAccuracy> accuracy) {
        items.clear();
        if (rows != null) {
            items.addAll(rows);
        }
        accuracyMap.clear();
        if (accuracy != null) {
            accuracyMap.putAll(accuracy);
        }
        notifyDataSetChanged();
    }

    @Override
    public int getItemViewType(int position) {
        return items.get(position).isHeader ? TYPE_HEADER : TYPE_TOPIC;
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(parent.getContext());
        if (viewType == TYPE_HEADER) {
            View v = inflater.inflate(R.layout.item_study_subject_header, parent, false);
            return new HeaderHolder(v);
        }
        View v = inflater.inflate(R.layout.item_study_topic_card, parent, false);
        return new TopicHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        RowItem item = items.get(position);
        if (holder instanceof HeaderHolder) {
            HeaderHolder hh = (HeaderHolder) holder;
            hh.icon.setText(item.subject.emoji);
            hh.title.setText(item.subject.title);
            hh.count.setText(item.topicCount + (item.topicCount == 1 ? " topic" : " topics"));
            return;
        }

        TopicHolder th = (TopicHolder) holder;
        StudyTopic topic = item.topic;
        th.icon.setText(topic.icon);
        th.title.setText(topic.title);
        th.subtitle.setText(topic.subtitle);

        boolean completed = TopicCatalog.isTopicCompleted(th.itemView.getContext(), topic);
        ModuleAccuracy acc = accuracyMap.get(topic.module);

        if (topic.isAnalogyCategory) {
            bindBadge(th.statusBadge, completed,
                    completed ? "Completed ✓" : "Not studied");
        } else if (Modules.ANALOGY.equals(topic.module)) {
            int done = PrefsManager.getCompletedAnalogyCount(th.itemView.getContext());
            int total = AnalogyRepository.get(th.itemView.getContext()).getCategories().size();
            bindBadge(th.statusBadge, done >= total && total > 0,
                    done + "/" + total + " charts studied");
        } else if (completed) {
            String label = (acc != null && acc.totalCount > 0)
                    ? "Studied ✓ · " + acc.percent() + "% quiz"
                    : "Studied ✓";
            bindBadge(th.statusBadge, true, label);
        } else if (acc != null && acc.totalCount > 0) {
            bindBadge(th.statusBadge, false, "Quiz accuracy: " + acc.percent() + "%");
        } else {
            bindBadge(th.statusBadge, false, "Not studied");
        }

        th.itemView.setOnClickListener(v -> listener.onStudyTopic(topic));
        th.quizButton.setOnClickListener(v -> listener.onQuizTopic(topic));
    }

    private void bindBadge(TextView badge, boolean positive, String text) {
        badge.setText(text);
        if (positive) {
            badge.setTextColor(ContextCompat.getColor(badge.getContext(), R.color.correct_green));
            badge.setBackgroundTintList(ColorStateList.valueOf(
                    ContextCompat.getColor(badge.getContext(), R.color.correct_bg)));
        } else {
            badge.setTextColor(ContextCompat.getColor(badge.getContext(), R.color.navy_dark));
            badge.setBackgroundTintList(ColorStateList.valueOf(
                    ContextCompat.getColor(badge.getContext(), R.color.icon_background)));
        }
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class HeaderHolder extends RecyclerView.ViewHolder {
        final TextView icon;
        final TextView title;
        final TextView count;

        HeaderHolder(@NonNull View itemView) {
            super(itemView);
            icon = itemView.findViewById(R.id.header_subject_icon);
            title = itemView.findViewById(R.id.header_subject_title);
            count = itemView.findViewById(R.id.header_subject_count);
        }
    }

    static class TopicHolder extends RecyclerView.ViewHolder {
        final TextView icon;
        final TextView title;
        final TextView subtitle;
        final TextView statusBadge;
        final MaterialButton quizButton;

        TopicHolder(@NonNull View itemView) {
            super(itemView);
            icon = itemView.findViewById(R.id.topic_icon);
            title = itemView.findViewById(R.id.topic_title);
            subtitle = itemView.findViewById(R.id.topic_subtitle);
            statusBadge = itemView.findViewById(R.id.topic_status_badge);
            quizButton = itemView.findViewById(R.id.btn_topic_quiz);
        }
    }
}

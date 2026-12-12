package com.deadx.sscquickpractice.data.model;

import java.util.Collections;
import java.util.List;

public class AnalogyCategory {

    public final String id;
    public final String title;
    public final String badge;
    public final String icon;
    public final String keyConcept;
    public final List<AnalogyExample> examples;
    public final String examNote;
    public final boolean isPyqSet;

    public AnalogyCategory(String id, String title, String badge, String icon,
                           String keyConcept, List<AnalogyExample> examples, String examNote) {
        this(id, title, badge, icon, keyConcept, examples, examNote, false);
    }

    public AnalogyCategory(String id, String title, String badge, String icon,
                           String keyConcept, List<AnalogyExample> examples, String examNote,
                           boolean isPyqSet) {
        this.id = id;
        this.title = title;
        this.badge = badge;
        this.icon = icon;
        this.keyConcept = keyConcept;
        this.examples = examples == null
                ? Collections.emptyList()
                : Collections.unmodifiableList(examples);
        this.examNote = examNote == null ? "" : examNote;
        this.isPyqSet = isPyqSet;
    }

    public boolean hasExamNote() {
        return !examNote.trim().isEmpty();
    }
}

package com.deadx.sscquickpractice.data.model;

import com.deadx.sscquickpractice.util.SubjectCategory;

public class StudyTopic {

    public final String id;
    public final SubjectCategory subject;
    public final String module;
    public final String categoryId;
    public final String title;
    public final String subtitle;
    public final String icon;
    public final int itemCount;
    public final boolean supportsRapidFire;
    public final boolean isAnalogyCategory;

    public StudyTopic(String id,
                      SubjectCategory subject,
                      String module,
                      String categoryId,
                      String title,
                      String subtitle,
                      String icon,
                      int itemCount,
                      boolean supportsRapidFire,
                      boolean isAnalogyCategory) {
        this.id = id;
        this.subject = subject;
        this.module = module;
        this.categoryId = categoryId;
        this.title = title;
        this.subtitle = subtitle;
        this.icon = icon;
        this.itemCount = itemCount;
        this.supportsRapidFire = supportsRapidFire;
        this.isAnalogyCategory = isAnalogyCategory;
    }
}

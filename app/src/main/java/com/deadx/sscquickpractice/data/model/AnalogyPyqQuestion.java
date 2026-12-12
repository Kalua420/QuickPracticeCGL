package com.deadx.sscquickpractice.data.model;

import java.util.Collections;
import java.util.List;

public class AnalogyPyqQuestion {

    public final String id;
    public final String pyqSetId;
    public final String examTag;
    public final String question;
    public final String answer;
    public final List<String> options;
    public final String explanation;

    public AnalogyPyqQuestion(String id, String pyqSetId, String examTag,
                              String question, String answer, List<String> options,
                              String explanation) {
        this.id = id == null ? "" : id;
        this.pyqSetId = pyqSetId == null ? "" : pyqSetId;
        this.examTag = examTag == null ? "" : examTag;
        this.question = question == null ? "" : question;
        this.answer = answer == null ? "" : answer;
        this.options = options == null
                ? Collections.emptyList()
                : Collections.unmodifiableList(options);
        this.explanation = explanation == null ? "" : explanation;
    }
}

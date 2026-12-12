package com.deadx.sscquickpractice.data.model;

public class ModuleAccuracy {

    public String module;
    public int correctCount;
    public int totalCount;

    public int percent() {
        if (totalCount <= 0) {
            return 0;
        }
        return Math.round((correctCount * 100f) / totalCount);
    }
}

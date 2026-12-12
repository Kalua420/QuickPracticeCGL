package com.deadx.sscquickpractice.data.model;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "daily_stats")
public class DailyStats {

    @PrimaryKey
    @NonNull
    public String date = "";

    public int totalAttempted;
    public int correct;
}

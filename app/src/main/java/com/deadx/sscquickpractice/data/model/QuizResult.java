package com.deadx.sscquickpractice.data.model;

import androidx.room.Entity;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(tableName = "quiz_results", indices = {
        @Index("module"),
        @Index("cardKey"),
        @Index("timestamp")
})
public class QuizResult {

    @PrimaryKey(autoGenerate = true)
    public long id;

    public String module;
    public String cardKey;
    public String question;
    public String answer;
    public boolean correct;
    public long timestamp;
}

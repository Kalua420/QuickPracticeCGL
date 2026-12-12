package com.deadx.sscquickpractice.data.db;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import com.deadx.sscquickpractice.data.model.ModuleAccuracy;
import com.deadx.sscquickpractice.data.model.QuizResult;
import com.deadx.sscquickpractice.data.model.WeakCardRow;

import java.util.List;

@Dao
public interface QuizDao {

    @Insert
    void insert(QuizResult result);

    @Query("SELECT COUNT(*) FROM quiz_results")
    int totalCount();

    @Query("SELECT COUNT(*) FROM quiz_results WHERE correct = 1")
    int correctCount();

    @Query("SELECT COUNT(DISTINCT module || ':' || cardKey) FROM quiz_results")
    int distinctCardsPracticed();

    @Query("SELECT module, " +
            "SUM(CASE WHEN correct = 1 THEN 1 ELSE 0 END) AS correctCount, " +
            "COUNT(*) AS totalCount " +
            "FROM quiz_results GROUP BY module")
    List<ModuleAccuracy> accuracyByModule();

    @Query("SELECT module, cardKey, MAX(question) AS question, MAX(answer) AS answer, " +
            "COUNT(*) AS wrongCount, MAX(timestamp) AS lastWrong " +
            "FROM quiz_results WHERE correct = 0 AND timestamp >= :since " +
            "GROUP BY module, cardKey ORDER BY lastWrong DESC")
    List<WeakCardRow> weakCards(long since);

    @Query("SELECT DISTINCT cardKey FROM quiz_results " +
            "WHERE module = :module AND correct = 0 AND timestamp >= :since")
    List<String> weakKeysForModule(String module, long since);

    @Query("DELETE FROM quiz_results")
    void clear();
}

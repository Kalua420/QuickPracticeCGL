package com.deadx.sscquickpractice.data.db;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.deadx.sscquickpractice.data.model.DailyStats;

import java.util.List;

@Dao
public interface StatsDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void upsert(DailyStats stats);

    @Query("SELECT * FROM daily_stats WHERE date = :date")
    DailyStats find(String date);

    @Query("SELECT * FROM daily_stats ORDER BY date")
    List<DailyStats> getAll();

    @Query("DELETE FROM daily_stats")
    void clear();
}

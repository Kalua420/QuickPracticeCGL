package com.deadx.sscquickpractice.data.db;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.deadx.sscquickpractice.data.model.PowerCard;

import java.util.List;

@Dao
public interface PowerDao {

    @Query("SELECT * FROM power_cards ORDER BY base")
    List<PowerCard> getAll();

    @Query("SELECT COUNT(*) FROM power_cards")
    int count();

    @Query("SELECT COUNT(*) FROM power_cards WHERE base BETWEEN 31 AND 40 AND cube = 0")
    int countZeroCubes31To40();

    @Query("DELETE FROM power_cards")
    void deleteAll();

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertAll(List<PowerCard> cards);
}

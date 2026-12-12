package com.deadx.sscquickpractice.data.db;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.deadx.sscquickpractice.data.model.FractionCard;

import java.util.List;

@Dao
public interface FractionDao {

    @Query("SELECT * FROM fraction_cards WHERE numerator = 1 AND denominator BETWEEN 1 AND 20 ORDER BY denominator ASC")
    List<FractionCard> getAll();

    @Query("SELECT COUNT(*) FROM fraction_cards")
    int count();

    @Query("DELETE FROM fraction_cards")
    void deleteAll();

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertAll(List<FractionCard> cards);
}

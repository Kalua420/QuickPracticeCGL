package com.deadx.sscquickpractice.data.db;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.deadx.sscquickpractice.data.model.AlphabetCard;

import java.util.List;

@Dao
public interface AlphabetDao {

    @Query("SELECT * FROM alphabet_cards ORDER BY letter")
    List<AlphabetCard> getAll();

    @Query("SELECT COUNT(*) FROM alphabet_cards")
    int count();

    @Query("DELETE FROM alphabet_cards")
    void deleteAll();

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertAll(List<AlphabetCard> cards);
}

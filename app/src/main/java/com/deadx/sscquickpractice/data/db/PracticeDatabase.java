package com.deadx.sscquickpractice.data.db;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

import com.deadx.sscquickpractice.data.model.AlphabetCard;
import com.deadx.sscquickpractice.data.model.DailyStats;
import com.deadx.sscquickpractice.data.model.FractionCard;
import com.deadx.sscquickpractice.data.model.PowerCard;
import com.deadx.sscquickpractice.data.model.QuizResult;

@Database(
        entities = {
                AlphabetCard.class,
                FractionCard.class,
                PowerCard.class,
                QuizResult.class,
                DailyStats.class
        },
        version = 3,
        exportSchema = false
)
public abstract class PracticeDatabase extends RoomDatabase {

    private static volatile PracticeDatabase instance;

    public abstract AlphabetDao alphabetDao();

    public abstract FractionDao fractionDao();

    public abstract PowerDao powerDao();

    public abstract QuizDao quizDao();

    public abstract StatsDao statsDao();

    public static PracticeDatabase getInstance(Context context) {
        if (instance == null) {
            synchronized (PracticeDatabase.class) {
                if (instance == null) {
                    instance = Room.databaseBuilder(
                                    context.getApplicationContext(),
                                    PracticeDatabase.class,
                                    "ssc_quick_practice.db")
                            .fallbackToDestructiveMigration()
                            .build();
                }
            }
        }
        return instance;
    }
}

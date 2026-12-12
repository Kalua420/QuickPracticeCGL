package com.deadx.sscquickpractice.data.repository;

import android.content.Context;

import com.deadx.sscquickpractice.data.db.PracticeDatabase;
import com.deadx.sscquickpractice.data.model.AlphabetCard;
import com.deadx.sscquickpractice.util.AppExecutors;
import com.deadx.sscquickpractice.util.DataInitializer;
import com.deadx.sscquickpractice.util.LoadCallback;

import java.util.Collections;
import java.util.List;

public class AlphabetRepository {

    private static volatile AlphabetRepository instance;

    private final Context appContext;
    private final PracticeDatabase database;

    private AlphabetRepository(Context context) {
        appContext = context.getApplicationContext();
        database = PracticeDatabase.getInstance(appContext);
    }

    public static AlphabetRepository get(Context context) {
        if (instance == null) {
            synchronized (AlphabetRepository.class) {
                if (instance == null) {
                    instance = new AlphabetRepository(context);
                }
            }
        }
        return instance;
    }

    public void loadAll(LoadCallback<List<AlphabetCard>> callback) {
        AppExecutors.disk(() -> {
            DataInitializer.ensureSeeded(appContext);
            List<AlphabetCard> cards = database.alphabetDao().getAll();
            AppExecutors.main(() -> callback.onLoaded(
                    cards == null ? Collections.emptyList() : cards));
        });
    }
}

package com.deadx.sscquickpractice.data.repository;

import android.content.Context;

import com.deadx.sscquickpractice.data.db.PracticeDatabase;
import com.deadx.sscquickpractice.data.model.FractionCard;
import com.deadx.sscquickpractice.util.AppExecutors;
import com.deadx.sscquickpractice.util.DataInitializer;
import com.deadx.sscquickpractice.util.LoadCallback;

import java.util.Collections;
import java.util.List;

public class FractionRepository {

    private static volatile FractionRepository instance;

    private final Context appContext;
    private final PracticeDatabase database;

    private FractionRepository(Context context) {
        appContext = context.getApplicationContext();
        database = PracticeDatabase.getInstance(appContext);
    }

    public static FractionRepository get(Context context) {
        if (instance == null) {
            synchronized (FractionRepository.class) {
                if (instance == null) {
                    instance = new FractionRepository(context);
                }
            }
        }
        return instance;
    }

    public void loadAll(LoadCallback<List<FractionCard>> callback) {
        AppExecutors.disk(() -> {
            DataInitializer.ensureSeeded(appContext);
            List<FractionCard> cards = database.fractionDao().getAll();
            AppExecutors.main(() -> callback.onLoaded(
                    cards == null ? Collections.emptyList() : cards));
        });
    }
}

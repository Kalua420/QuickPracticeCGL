package com.deadx.sscquickpractice.data.repository;

import android.content.Context;

import com.deadx.sscquickpractice.data.db.PracticeDatabase;
import com.deadx.sscquickpractice.data.model.PowerCard;
import com.deadx.sscquickpractice.util.AppExecutors;
import com.deadx.sscquickpractice.util.DataInitializer;
import com.deadx.sscquickpractice.util.LoadCallback;

import java.util.Collections;
import java.util.List;

public class PowerRepository {

    private static volatile PowerRepository instance;

    private final Context appContext;
    private final PracticeDatabase database;

    private PowerRepository(Context context) {
        appContext = context.getApplicationContext();
        database = PracticeDatabase.getInstance(appContext);
    }

    public static PowerRepository get(Context context) {
        if (instance == null) {
            synchronized (PowerRepository.class) {
                if (instance == null) {
                    instance = new PowerRepository(context);
                }
            }
        }
        return instance;
    }

    public void loadAll(LoadCallback<List<PowerCard>> callback) {
        AppExecutors.disk(() -> {
            DataInitializer.ensureSeeded(appContext);
            List<PowerCard> cards = database.powerDao().getAll();
            AppExecutors.main(() -> callback.onLoaded(
                    cards == null ? Collections.emptyList() : cards));
        });
    }
}

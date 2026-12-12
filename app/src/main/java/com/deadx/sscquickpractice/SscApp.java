package com.deadx.sscquickpractice;

import android.app.Application;

import androidx.appcompat.app.AppCompatDelegate;

import com.deadx.sscquickpractice.util.AppExecutors;
import com.deadx.sscquickpractice.util.DataInitializer;
import com.deadx.sscquickpractice.util.PrefsManager;

public class SscApp extends Application {

    @Override
    public void onCreate() {
        super.onCreate();
        AppCompatDelegate.setDefaultNightMode(PrefsManager.getNightMode(this));
        AppExecutors.disk(() -> DataInitializer.ensureSeeded(this));
    }
}

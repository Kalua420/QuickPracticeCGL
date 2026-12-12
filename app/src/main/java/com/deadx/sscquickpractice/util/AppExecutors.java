package com.deadx.sscquickpractice.util;

import android.os.Handler;
import android.os.Looper;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public final class AppExecutors {

    private static final ExecutorService DISK = Executors.newSingleThreadExecutor();
    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    private AppExecutors() {
    }

    public static void disk(Runnable runnable) {
        DISK.execute(runnable);
    }

    public static void main(Runnable runnable) {
        MAIN.post(runnable);
    }
}

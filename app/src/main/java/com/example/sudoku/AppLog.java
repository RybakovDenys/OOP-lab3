package com.example.sudoku;

import android.util.Log;
import java.util.Locale;

public final class AppLog {
    private static final String TAG = "Sudoku";

    private AppLog() {
    }

    public static void d(String message, Object... args) {
        if (BuildConfig.DEBUG) {
            Log.d(TAG, format(message, args));
        }
    }

    public static void i(String message, Object... args) {
        Log.i(TAG, format(message, args));
    }

    public static void w(String message, Object... args) {
        Log.w(TAG, format(message, args));
    }

    public static void e(String message, Throwable error) {
        Log.e(TAG, message, error);
    }

    private static String format(String message, Object[] args) {
        return args.length == 0 ? message : String.format(Locale.ROOT, message, args);
    }
}

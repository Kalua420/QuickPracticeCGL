package com.deadx.sscquickpractice.util;

import android.content.Context;
import android.util.Log;

import com.deadx.sscquickpractice.data.db.PracticeDatabase;
import com.deadx.sscquickpractice.data.model.AlphabetCard;
import com.deadx.sscquickpractice.data.model.FractionCard;
import com.deadx.sscquickpractice.data.model.PowerCard;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public final class DataInitializer {

    private static final String TAG = "DataInitializer";
    private static final Object LOCK = new Object();
    private static boolean seededInMemory;

    private DataInitializer() {
    }

    public static void ensureSeeded(Context context) {
        if (seededInMemory) {
            return;
        }
        synchronized (LOCK) {
            if (seededInMemory) {
                return;
            }
            Context app = context.getApplicationContext();
            if (PrefsManager.isSeeded(app)) {
                PracticeDatabase db = PracticeDatabase.getInstance(app);
                if (db.fractionDao().count() != 20) {
                    try {
                        seedFractions(app, db);
                    } catch (IOException | JSONException exception) {
                        Log.e(TAG, "Failed to re-seed fraction data", exception);
                    }
                }
                if (db.powerDao().count() != 40 || db.powerDao().countZeroCubes31To40() > 0) {
                    try {
                        seedPowers(app, db);
                    } catch (IOException | JSONException exception) {
                        Log.e(TAG, "Failed to refresh power data", exception);
                    }
                }
                try {
                    refreshAlphabetIfNeeded(app, db);
                } catch (IOException | JSONException exception) {
                    Log.e(TAG, "Failed to refresh alphabet data", exception);
                }
                seededInMemory = true;
                return;
            }
            try {
                PracticeDatabase db = PracticeDatabase.getInstance(app);
                seedAlphabet(app, db);
                seedFractions(app, db);
                seedPowers(app, db);
                PrefsManager.setSeeded(app, true);
                seededInMemory = true;
            } catch (IOException | JSONException exception) {
                Log.e(TAG, "Failed to seed practice data", exception);
            }
        }
    }

    private static void seedAlphabet(Context context, PracticeDatabase db)
            throws IOException, JSONException {
        if (db.alphabetDao().count() > 0) {
            return;
        }
        JSONArray array = JsonLoader.readArray(context, "alphabet_data.json");
        List<AlphabetCard> cards = new ArrayList<>();
        for (int i = 0; i < array.length(); i++) {
            JSONObject object = array.getJSONObject(i);
            AlphabetCard card = new AlphabetCard();
            card.letter = object.getString("letter");
            card.forwardValue = object.getInt("forwardValue");
            card.reverseValue = object.getInt("reverseValue");
            card.opposite = object.getString("opposite");
            cards.add(card);
        }
        db.alphabetDao().insertAll(cards);
    }

    private static void refreshAlphabetIfNeeded(Context context, PracticeDatabase db)
            throws IOException, JSONException {
        JSONArray array = JsonLoader.readArray(context, "alphabet_data.json");
        if (db.alphabetDao().count() < array.length()) {
            db.alphabetDao().deleteAll();
            seedAlphabet(context, db);
        }
    }

    private static void seedFractions(Context context, PracticeDatabase db)
            throws IOException, JSONException {
        db.fractionDao().deleteAll();
        JSONArray array = JsonLoader.readArray(context, "fraction_data.json");
        List<FractionCard> cards = new ArrayList<>();
        for (int i = 0; i < array.length(); i++) {
            JSONObject object = array.getJSONObject(i);
            int numerator = object.getInt("numerator");
            int denominator = object.getInt("denominator");
            if (numerator != 1 || denominator < 1 || denominator > 20) {
                continue;
            }
            FractionCard card = new FractionCard();
            card.numerator = numerator;
            card.denominator = denominator;
            card.decimalDisplay = object.getString("decimal");
            card.percentageDisplay = object.getString("percent");
            card.repeating = object.optBoolean("repeating", false);
            card.hint = object.optString("hint", "");
            cards.add(card);
        }
        db.fractionDao().insertAll(cards);
    }

    private static void seedPowers(Context context, PracticeDatabase db)
            throws IOException, JSONException {
        db.powerDao().deleteAll();
        JSONArray array = JsonLoader.readArray(context, "power_data.json");
        List<PowerCard> cards = new ArrayList<>();
        for (int i = 0; i < array.length(); i++) {
            JSONObject object = array.getJSONObject(i);
            PowerCard card = new PowerCard();
            card.base = object.getInt("base");
            card.square = object.getLong("square");
            card.cube = object.getLong("cube");
            card.trick = object.optString("trick", "");
            cards.add(card);
        }
        db.powerDao().insertAll(cards);
    }
}

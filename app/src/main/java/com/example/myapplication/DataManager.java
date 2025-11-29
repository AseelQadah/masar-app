package com.example.myapplication;

import android.content.Context;
import android.content.SharedPreferences;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import java.lang.reflect.Type;
import java.util.ArrayList;

public class DataManager {
    private static final String PREF_NAME = "TripAppPrefs";
    private static final String KEY_TRIPS = "SavedTrips";

    public static void saveTrips(Context context, ArrayList<Trip> trips) {
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();
        Gson gson = new Gson();
        String json = gson.toJson(trips);
        editor.putString(KEY_TRIPS, json);
        editor.apply();
    }

    public static ArrayList<Trip> getTrips(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        String json = prefs.getString(KEY_TRIPS, null);
        if (json == null) {
            return new ArrayList<>();
        } else {
            Gson gson = new Gson();
            Type type = new TypeToken<ArrayList<Trip>>() {}.getType();
            return gson.fromJson(json, type);
        }
    }

    public static void addTrip(Context context, Trip newTrip) {
        ArrayList<Trip> trips = getTrips(context);
        trips.add(newTrip);
        saveTrips(context, trips);
    }

    public static void updateTrip(Context context, Trip updatedTrip) {
        ArrayList<Trip> trips = getTrips(context);
        for (int i = 0; i < trips.size(); i++) {
            if (trips.get(i).getId() == updatedTrip.getId()) {
                trips.set(i, updatedTrip);
                saveTrips(context, trips);
                return;
            }
        }
    }
}

package com.example.myapplication;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.CalendarView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.card.MaterialCardView;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private TextView tvStats;
    private CalendarView calendarView;
    private MaterialCardView cardScheduledTrips;
    private TextView tvScheduledTrips;
    private long selectedDate = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Bind Views
        Button btnCreate = findViewById(R.id.btnGoCreate);
        Button btnView = findViewById(R.id.btnGoView);
        tvStats = findViewById(R.id.tvStats);
        calendarView = findViewById(R.id.calendarView);
        cardScheduledTrips = findViewById(R.id.cardScheduledTrips);
        tvScheduledTrips = findViewById(R.id.tvScheduledTrips);

        selectedDate = System.currentTimeMillis(); // Default to today

        calendarView.setOnDateChangeListener((view, year, month, dayOfMonth) -> {
            Calendar c = Calendar.getInstance();
            c.set(year, month, dayOfMonth);
            selectedDate = c.getTimeInMillis();
            showTripsForSelectedDate();
        });

        btnCreate.setOnClickListener(v -> {
            Intent intent = new Intent(this, CreateTripActivity.class);
            intent.putExtra("TRIP_START_DATE", selectedDate);
            startActivity(intent);
        });

        btnView.setOnClickListener(v -> {
            startActivity(new Intent(this, TripListActivity.class));
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateDashboard();
        showTripsForSelectedDate();
    }

    private void showTripsForSelectedDate() {
        ArrayList<Trip> allTrips = DataManager.getTrips(this);
        List<String> scheduledTripNames = new ArrayList<>();

        Calendar selectedCal = Calendar.getInstance();
        selectedCal.setTimeInMillis(selectedDate);

        for (Trip trip : allTrips) {
            Calendar tripCal = Calendar.getInstance();
            tripCal.setTimeInMillis(trip.getStartDate());

            if (selectedCal.get(Calendar.YEAR) == tripCal.get(Calendar.YEAR) &&
                selectedCal.get(Calendar.DAY_OF_YEAR) == tripCal.get(Calendar.DAY_OF_YEAR)) {
                scheduledTripNames.add(trip.getName());
            }
        }

        if (scheduledTripNames.isEmpty()) {
            cardScheduledTrips.setVisibility(View.GONE);
        } else {
            StringBuilder sb = new StringBuilder();
            sb.append("Trips starting this day:\n");
            for (String name : scheduledTripNames) {
                sb.append("- ").append(name).append("\n");
            }
            tvScheduledTrips.setText(sb.toString().trim());
            cardScheduledTrips.setVisibility(View.VISIBLE);
        }
    }

    private void updateDashboard() {
        ArrayList<Trip> trips = DataManager.getTrips(this);

        if (trips.isEmpty()) {
            tvStats.setText("You have no saved trips.\nCreate one using the button below!");
            return;
        }

        int totalTrips = trips.size();
        double totalDistance = 0;
        double longestTripDistance = 0;

        for (Trip trip : trips) {
            double currentTripDistance = 0;
            ArrayList<TripItem> route = trip.getRoute();
            if (route.size() > 1) {
                for (int i = 0; i < route.size() - 1; i++) {
                    TripItem start = route.get(i);
                    TripItem end = route.get(i + 1);
                    currentTripDistance += calculateDistance(start.getLatitude(), start.getLongitude(), end.getLatitude(), end.getLongitude());
                }
            }
            totalDistance += currentTripDistance;
            if (currentTripDistance > longestTripDistance) {
                longestTripDistance = currentTripDistance;
            }
        }

        String stats = "Total Trips: " + totalTrips + "\n"
                     + String.format("Total Distance Covered: %,.0f km", totalDistance) + "\n"
                     + String.format("Longest Trip: %,.0f km", longestTripDistance);

        tvStats.setText(stats);
    }

    private double calculateDistance(double lat1, double lon1, double lat2, double lon2) {
        double R = 6371; // Radius of the Earth in km
        double latDistance = Math.toRadians(lat2 - lat1);
        double lonDistance = Math.toRadians(lon2 - lon1);
        double a = Math.sin(latDistance / 2) * Math.sin(latDistance / 2)
                 + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                 * Math.sin(lonDistance / 2) * Math.sin(lonDistance / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        return R * c;
    }
}

package com.example.myapplication;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.text.InputType;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Toast;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import java.util.ArrayList;

public class CreateTripActivity extends AppCompatActivity {

    private ArrayList<TripItem> selectedRoute = new ArrayList<>();
    private ArrayAdapter<TripItem> adapter;
    private long tripStartDate;

    private final ActivityResultLauncher<Intent> mapResultLauncher = registerForActivityResult(
        new ActivityResultContracts.StartActivityForResult(),
        result -> {
            if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
                Intent data = result.getData();
                String countryName = data.getStringExtra("selectedCountry");
                double latitude = data.getDoubleExtra("latitude", 0);
                double longitude = data.getDoubleExtra("longitude", 0);
                if (countryName != null) {
                    showDurationDialog(countryName, latitude, longitude);
                }
            }
        });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_create_trip);

        tripStartDate = getIntent().getLongExtra("TRIP_START_DATE", 0);

        ListView selectedCountriesListView = findViewById(R.id.selectedCountriesListView);
        Button btnAddFromMap = findViewById(R.id.btnAddFromMap);
        Button btnConfirm = findViewById(R.id.btnConfirmRoute);

        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, selectedRoute);
        selectedCountriesListView.setAdapter(adapter);

        btnAddFromMap.setOnClickListener(v -> {
            Intent intent = new Intent(CreateTripActivity.this, MapSelectionActivity.class);
            mapResultLauncher.launch(intent);
        });

        btnConfirm.setOnClickListener(v -> {
            if (selectedRoute.isEmpty()) {
                Toast.makeText(this, "Please add at least one destination to the route", Toast.LENGTH_SHORT).show();
                return;
            }
            showTripNameDialog();
        });
    }

    private void showDurationDialog(String countryName, double latitude, double longitude) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Set Duration for " + countryName);

        final EditText input = new EditText(this);
        input.setInputType(InputType.TYPE_CLASS_NUMBER);
        input.setHint("Number of days");
        builder.setView(input);

        builder.setPositiveButton("Confirm", (dialog, which) -> {
            String durationStr = input.getText().toString();
            int duration = durationStr.isEmpty() ? 0 : Integer.parseInt(durationStr);
            selectedRoute.add(new TripItem(countryName, duration, latitude, longitude));
            adapter.notifyDataSetChanged();
        });
        builder.setNegativeButton("Cancel", (dialog, which) -> dialog.cancel());

        builder.show();
    }

    private void showTripNameDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Name Your Trip");

        final EditText input = new EditText(this);
        input.setInputType(InputType.TYPE_CLASS_TEXT);
        input.setHint("e.g., Summer Trip to Europe");
        builder.setView(input);

        builder.setPositiveButton("Save Trip", (dialog, which) -> {
            String tripName = input.getText().toString();
            if (tripName.isEmpty()) {
                Toast.makeText(this, "Trip name cannot be empty", Toast.LENGTH_SHORT).show();
                return;
            }
            Trip newTrip = new Trip(tripName, tripStartDate, selectedRoute);
            DataManager.addTrip(this, newTrip);
            Toast.makeText(this, "Trip '" + tripName + "' saved!", Toast.LENGTH_LONG).show();
            finish();
        });
        builder.setNegativeButton("Cancel", (dialog, which) -> dialog.cancel());

        builder.show();
    }
}

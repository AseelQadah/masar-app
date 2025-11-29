package com.example.myapplication;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.RadioGroup;
import android.widget.RatingBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import com.bumptech.glide.Glide;
import java.util.ArrayList;

public class CountryDetailActivity extends AppCompatActivity {

    private long tripId;
    private int destinationIndex;
    private Trip currentTrip;
    private TripItem currentItem;
    private Uri selectedImageUri;

    // UI Elements
    private TextView tvCountryNameDetail;
    private ImageView ivCountryImage;
    private RatingBar ratingBar;
    private EditText etNotes;
    private RadioGroup rgVisaStatus;
    private CheckBox cbVisited;

    private final ActivityResultLauncher<Intent> imagePickerLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
                    selectedImageUri = result.getData().getData();
                    Glide.with(this).load(selectedImageUri).into(ivCountryImage);
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_country_detail);

        // Bind views
        tvCountryNameDetail = findViewById(R.id.tvCountryNameDetail);
        ivCountryImage = findViewById(R.id.ivCountryImage);
        ratingBar = findViewById(R.id.ratingBar);
        etNotes = findViewById(R.id.etNotes);
        rgVisaStatus = findViewById(R.id.rgVisaStatus);
        cbVisited = findViewById(R.id.cbVisited);
        Button btnAddImage = findViewById(R.id.btnAddImage);
        Button btnSaveChanges = findViewById(R.id.btnSaveChanges);

        // Get data from Intent
        tripId = getIntent().getLongExtra("TRIP_ID", -1);
        destinationIndex = getIntent().getIntExtra("DESTINATION_INDEX", -1);

        if (tripId == -1 || destinationIndex == -1) {
            Toast.makeText(this, "Error: Could not load destination details.", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        // Find the correct trip and item
        ArrayList<Trip> allTrips = DataManager.getTrips(this);
        for (Trip trip : allTrips) {
            if (trip.getId() == tripId) {
                currentTrip = trip;
                currentItem = currentTrip.getRoute().get(destinationIndex);
                break;
            }
        }

        loadDataToViews();

        btnAddImage.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            intent.addCategory(Intent.CATEGORY_OPENABLE);
            intent.setType("image/*");
            imagePickerLauncher.launch(intent);
        });

        btnSaveChanges.setOnClickListener(v -> saveChanges());
    }

    private void loadDataToViews() {
        if (currentItem == null) return;

        tvCountryNameDetail.setText(currentItem.getCountryName());
        etNotes.setText(currentItem.getNotes());
        cbVisited.setChecked(currentItem.isVisited());
        ratingBar.setRating(currentItem.getRating());

        if (currentItem.getImageUri() != null) {
            selectedImageUri = Uri.parse(currentItem.getImageUri());
            Glide.with(this).load(selectedImageUri).into(ivCountryImage);
        }

        switch (currentItem.getVisaStatus()) {
            case "Applied":
                rgVisaStatus.check(R.id.rbVisaApplied);
                break;
            case "Approved":
                rgVisaStatus.check(R.id.rbVisaApproved);
                break;
            default:
                rgVisaStatus.check(R.id.rbVisaNone);
                break;
        }
    }

    private void saveChanges() {
        if (currentItem == null || currentTrip == null) return;

        currentItem.setNotes(etNotes.getText().toString());
        currentItem.setVisited(cbVisited.isChecked());
        currentItem.setRating(ratingBar.getRating());

        int selectedId = rgVisaStatus.getCheckedRadioButtonId();
        if (selectedId == R.id.rbVisaApplied) {
            currentItem.setVisaStatus("Applied");
        } else if (selectedId == R.id.rbVisaApproved) {
            currentItem.setVisaStatus("Approved");
        } else {
            currentItem.setVisaStatus("None");
        }

        if (selectedImageUri != null) {
            currentItem.setImageUri(selectedImageUri.toString());
        }

        // Update the item in the trip's route
        currentTrip.getRoute().set(destinationIndex, currentItem);

        // Save the entire updated trip
        DataManager.updateTrip(this, currentTrip);

        Toast.makeText(this, "Details Saved!", Toast.LENGTH_SHORT).show();
        finish(); // Go back to the trip detail screen
    }
}

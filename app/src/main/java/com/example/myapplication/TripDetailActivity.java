package com.example.myapplication;

import android.graphics.Color;
import android.os.Bundle;
import android.preference.PreferenceManager;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import org.osmdroid.config.Configuration;
import org.osmdroid.tileprovider.tilesource.TileSourceFactory;
import org.osmdroid.util.BoundingBox;
import org.osmdroid.util.GeoPoint;
import org.osmdroid.views.MapView;
import org.osmdroid.views.overlay.Marker;
import org.osmdroid.views.overlay.Polyline;

import java.util.ArrayList;
import java.util.List;

public class TripDetailActivity extends AppCompatActivity {

    private MapView map;
    private Trip selectedTrip;
    private RecyclerView recyclerViewDestinations;
    private DestinationAdapter destinationAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_trip_detail);

        Configuration.getInstance().load(getApplicationContext(),
                PreferenceManager.getDefaultSharedPreferences(getApplicationContext()));

        // Bind Views
        TextView tvTripName = findViewById(R.id.tvTripNameDetail);
        map = findViewById(R.id.mapViewTrip);
        recyclerViewDestinations = findViewById(R.id.recyclerViewDestinations);

        map.setTileSource(TileSourceFactory.MAPNIK);
        map.setMultiTouchControls(true);

        // Get Trip Data
        selectedTrip = (Trip) getIntent().getSerializableExtra("SELECTED_TRIP");

        if (selectedTrip != null) {
            tvTripName.setText(selectedTrip.getName());
            drawRouteOnMap(selectedTrip.getRoute());
            setupDestinationsList();
        } else {
            tvTripName.setText("Error: Trip not found");
        }
    }

    private void setupDestinationsList() {
        recyclerViewDestinations.setLayoutManager(new LinearLayoutManager(this));
        destinationAdapter = new DestinationAdapter(this, selectedTrip.getId(), selectedTrip.getRoute());
        recyclerViewDestinations.setAdapter(destinationAdapter);
    }

    private void drawRouteOnMap(ArrayList<TripItem> route) {
        if (route == null || route.isEmpty()) return;

        List<GeoPoint> geoPoints = new ArrayList<>();
        for (TripItem item : route) {
            geoPoints.add(new GeoPoint(item.getLatitude(), item.getLongitude()));
        }

        if (geoPoints.isEmpty()) return;

        // Create and add the route Polyline
        Polyline routePolyline = new Polyline();
        routePolyline.setPoints(geoPoints);
        routePolyline.setColor(Color.parseColor("#006494"));
        routePolyline.setWidth(8f);
        map.getOverlays().add(routePolyline);

        // Add markers for each point
        for (int i = 0; i < route.size(); i++) {
            TripItem item = route.get(i);
            Marker marker = new Marker(map);
            marker.setPosition(geoPoints.get(i));
            marker.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM);
            marker.setTitle(item.getCountryName());
            map.getOverlays().add(marker);
        }

        // Zoom the map to show the entire route
        map.post(() -> {
            BoundingBox boundingBox = BoundingBox.fromGeoPoints(geoPoints);
            map.zoomToBoundingBox(boundingBox, true, 100); // 100px padding
        });

        map.invalidate();
    }

    @Override
    protected void onResume() {
        super.onResume();
        map.onResume();
        // Refresh the list in case details were changed
        if (selectedTrip != null) {
            // Re-fetch the trip data in case it was modified
            ArrayList<Trip> allTrips = DataManager.getTrips(this);
            for (Trip trip : allTrips) {
                if (trip.getId() == selectedTrip.getId()) {
                    selectedTrip = trip;
                    break;
                }
            }
            setupDestinationsList();
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        map.onPause();
    }
}

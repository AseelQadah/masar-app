package com.example.myapplication;

import android.content.Intent;
import android.os.Bundle;
import android.preference.PreferenceManager;
import android.util.Log;
import androidx.appcompat.app.AppCompatActivity;
import org.osmdroid.config.Configuration;
import org.osmdroid.tileprovider.tilesource.TileSourceFactory;
import org.osmdroid.util.GeoPoint;
import org.osmdroid.views.MapView;
import org.osmdroid.views.overlay.Marker;

import java.util.List;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MapSelectionActivity extends AppCompatActivity {

    private MapView mMap;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        Configuration.getInstance().load(getApplicationContext(),
                PreferenceManager.getDefaultSharedPreferences(getApplicationContext()));

        setContentView(R.layout.activity_map_selection);

        mMap = findViewById(R.id.map);
        mMap.setTileSource(TileSourceFactory.MAPNIK);
        mMap.getController().setZoom(2.5);
        mMap.getController().setCenter(new GeoPoint(20.0, 0.0));
        mMap.setMultiTouchControls(true);

        fetchCountries();
    }

    private void fetchCountries() {
        RestCountriesApi apiService = ApiClient.getClient().create(RestCountriesApi.class);
        Call<List<Country>> call = apiService.getAllCountries();
        call.enqueue(new Callback<List<Country>>() {
            @Override
            public void onResponse(Call<List<Country>> call, Response<List<Country>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    for (Country country : response.body()) {
                        if (country.getLatlng() != null && country.getLatlng().size() == 2) {
                            String countryName = country.getName().getCommon();
                            GeoPoint countryLocation = new GeoPoint(country.getLatlng().get(0), country.getLatlng().get(1));

                            Marker countryMarker = new Marker(mMap);
                            countryMarker.setPosition(countryLocation);
                            countryMarker.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM);
                            countryMarker.setTitle(countryName);

                            countryMarker.setOnMarkerClickListener((marker, mapView) -> {
                                Intent resultIntent = new Intent();
                                resultIntent.putExtra("selectedCountry", marker.getTitle());
                                resultIntent.putExtra("latitude", marker.getPosition().getLatitude());
                                resultIntent.putExtra("longitude", marker.getPosition().getLongitude());
                                setResult(RESULT_OK, resultIntent);
                                finish();
                                return true;
                            });

                            mMap.getOverlays().add(countryMarker);
                        }
                    }
                    mMap.invalidate();
                }
            }

            @Override
            public void onFailure(Call<List<Country>> call, Throwable t) {
                Log.e("MapSelectionActivity", "Error fetching countries", t);
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        mMap.onResume();
    }

    @Override
    protected void onPause() {
        super.onPause();
        mMap.onPause();
    }
}

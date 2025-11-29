package com.example.myapplication;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;

public class RouteListActivity extends AppCompatActivity {
    RecyclerView recyclerView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_route_list);

        recyclerView = findViewById(R.id.recyclerViewRoute);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
    }

    @Override
    protected void onResume() {
        super.onResume();
        // This Activity is deprecated as the app now supports multiple trips.
        // The new Activity to show all trips is TripListActivity.
        // The following code is commented out to resolve build errors as DataManager.getRoute() no longer exists.
        /*
        // تحميل ال بيانات دائماً عند العودة لهذه الشاشة للتحديث
        ArrayList<TripItem> list = DataManager.getRoute(this);
        RouteAdapter adapter = new RouteAdapter(this, list);
        recyclerView.setAdapter(adapter);
        */
    }
}

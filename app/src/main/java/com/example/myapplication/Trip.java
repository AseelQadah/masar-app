package com.example.myapplication;

import java.io.Serializable;
import java.util.ArrayList;

public class Trip implements Serializable {

    private long id;
    private String name;
    private long startDate;
    private ArrayList<TripItem> route;

    public Trip(String name, long startDate, ArrayList<TripItem> route) {
        this.id = System.currentTimeMillis(); // Use timestamp for a simple unique ID
        this.name = name;
        this.startDate = startDate;
        this.route = route;
    }

    // Getters
    public long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public long getStartDate() {
        return startDate;
    }

    public ArrayList<TripItem> getRoute() {
        return route;
    }

    // Setters can be added if needed
}

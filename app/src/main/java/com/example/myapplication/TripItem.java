package com.example.myapplication;

import java.io.Serializable;

public class TripItem implements Serializable {
    private String countryName;
    private int duration;
    private float rating;
    private String notes;
    private String imageUri;
    private boolean isVisited;
    private String visaStatus;
    private double latitude;
    private double longitude;

    public TripItem(String countryName, int duration, double latitude, double longitude) {
        this.countryName = countryName;
        this.duration = duration;
        this.latitude = latitude;
        this.longitude = longitude;
        this.rating = 0.0f;
        this.notes = "";
        this.imageUri = null;
        this.isVisited = false;
        this.visaStatus = "None";
    }

    // Getters
    public String getCountryName() { return countryName; }
    public int getDuration() { return duration; }
    public float getRating() { return rating; }
    public String getNotes() { return notes; }
    public String getImageUri() { return imageUri; }
    public boolean isVisited() { return isVisited; }
    public String getVisaStatus() { return visaStatus; }
    public double getLatitude() { return latitude; }
    public double getLongitude() { return longitude; }

    // Setters
    public void setDuration(int duration) { this.duration = duration; }
    public void setRating(float rating) { this.rating = rating; }
    public void setNotes(String notes) { this.notes = notes; }
    public void setImageUri(String imageUri) { this.imageUri = imageUri; }
    public void setVisited(boolean visited) { this.isVisited = visited; }
    public void setVisaStatus(String visaStatus) { this.visaStatus = visaStatus; }

    @Override
    public String toString() {
        return countryName + " (" + duration + " days)";
    }
}

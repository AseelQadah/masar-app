package com.example.myapplication;

import com.google.gson.annotations.SerializedName;

import java.util.List;

public class Country {
    @SerializedName("name")
    private CountryName name;

    @SerializedName("latlng")
    private List<Double> latlng;

    public CountryName getName() {
        return name;
    }

    public List<Double> getLatlng() {
        return latlng;
    }
}

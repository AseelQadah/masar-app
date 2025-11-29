package com.example.myapplication;

import com.google.gson.annotations.SerializedName;

public class CountryName {
    @SerializedName("common")
    private String common;

    public String getCommon() {
        return common;
    }
}

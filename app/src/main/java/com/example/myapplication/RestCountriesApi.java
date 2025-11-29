package com.example.myapplication;

import java.util.List;
import retrofit2.Call;
import retrofit2.http.GET;

public interface RestCountriesApi {
    @GET("all?fields=name,latlng")
    Call<List<Country>> getAllCountries();
}

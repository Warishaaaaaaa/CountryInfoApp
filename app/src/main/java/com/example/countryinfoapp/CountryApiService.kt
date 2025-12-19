package com.example.countryinfoapp

// Make sure you import your model
import com.example.countryinfoapp.models.CountryResponse
import retrofit2.Call
import retrofit2.http.GET
import retrofit2.http.Path

interface CountryApiService {

    // FIX: Remove "v3.1/" because it is already in RetrofitInstance BASE_URL
    @GET("name/{country}")
    fun getCountryByName(
        @Path("country") countryName: String
    ): Call<List<CountryResponse>>
}

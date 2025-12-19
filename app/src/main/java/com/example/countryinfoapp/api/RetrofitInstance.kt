package com.example.countryinfoapp.api

import com.example.countryinfoapp.CountryApiService
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitInstance {

    // FIX 1: Added "v3.1/" to the end. Important!
    private const val BASE_URL = "https://restcountries.com/v3.1/"

    // FIX 2: Ensure this matches your Interface file name (e.g., CountryApi or CountryApiService)
    val api: CountryApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(CountryApiService::class.java)
    }
}
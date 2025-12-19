package com.example.countryinfoapp

import android.content.Context
import android.os.Bundle
import android.view.View
import android.view.inputmethod.InputMethodManager
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.countryinfoapp.api.RetrofitInstance
import com.example.countryinfoapp.models.CountryResponse
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class MainActivity : AppCompatActivity() {

    private lateinit var etCountryName: EditText
    private lateinit var btnSearch: Button
    private lateinit var progressBar: ProgressBar

    private lateinit var tvCountryName: TextView
    private lateinit var tvCapital: TextView
    private lateinit var tvPopulation: TextView
    private lateinit var tvRegion: TextView
    private lateinit var tvCurrency: TextView
    private lateinit var tvArea: TextView
    private lateinit var tvLanguages: TextView
    private lateinit var tvOffline: TextView

    private lateinit var imgFlag: ImageView
    private lateinit var resultCard: View

    // Recent History
    private lateinit var tvRecentTitle: TextView
    private lateinit var recyclerRecent: RecyclerView

    private var historyList = ArrayList<RecentItem>()
    private lateinit var historyAdapter: HistoryAdapter

    // NEW: Gson for saving/loading data
    private val gson = Gson()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Initialize Views
        etCountryName = findViewById(R.id.etCountryName)
        btnSearch = findViewById(R.id.btnSearch)
        progressBar = findViewById(R.id.progressBar)

        tvCountryName = findViewById(R.id.tvCountryName)
        tvCapital = findViewById(R.id.tvCapital)
        tvPopulation = findViewById(R.id.tvPopulation)
        tvRegion = findViewById(R.id.tvRegion)
        tvCurrency = findViewById(R.id.tvCurrency)
        tvArea = findViewById(R.id.tvArea)
        tvLanguages = findViewById(R.id.tvLanguages)
        tvOffline = findViewById(R.id.tvOffline)

        imgFlag = findViewById(R.id.imgFlag)
        resultCard = findViewById(R.id.resultCard)

        tvRecentTitle = findViewById(R.id.tvRecentTitle)
        recyclerRecent = findViewById(R.id.recyclerRecent)

        // NEW: Load the saved history list immediately when app starts
        loadHistoryFromStorage()

        historyAdapter = HistoryAdapter(historyList) { selectedCountryName ->
            etCountryName.setText(selectedCountryName)
            fetchCountryData(selectedCountryName)
        }

        recyclerRecent.layoutManager = LinearLayoutManager(this)
        recyclerRecent.adapter = historyAdapter

        // NEW: If history exists, show the list immediately
        if (historyList.isNotEmpty()) {
            tvRecentTitle.visibility = View.VISIBLE
            recyclerRecent.visibility = View.VISIBLE
        }

        btnSearch.setOnClickListener {
            val country = etCountryName.text.toString().trim()
            hideKeyboard()

            if (country.isEmpty()) {
                etCountryName.error = "Enter a country name"
                return@setOnClickListener
            }

            fetchCountryData(country)
        }
    }

    private fun fetchCountryData(countryName: String) {
        progressBar.visibility = View.VISIBLE
        resultCard.visibility = View.GONE
        tvOffline.visibility = View.GONE

        RetrofitInstance.api.getCountryByName(countryName)
            .enqueue(object : Callback<List<CountryResponse>> {

                override fun onResponse(
                    call: Call<List<CountryResponse>>,
                    response: Response<List<CountryResponse>>
                ) {
                    progressBar.visibility = View.GONE

                    if (response.isSuccessful && response.body()?.isNotEmpty() == true) {
                        val countryList = response.body()!!

// FIRST try exact match
                        val exactMatch = countryList.find {
                            it.name.common.equals(countryName, ignoreCase = true)
                        }

// If exact match found → use it
                        val country = exactMatch ?: countryList[0]

                        // NEW: Save this specific country data for offline use
                        saveCountryToStorage(country)

                        // Update UI
                        updateUI(country)

                        // Add to history and Save history list
                        addToHistory(country.name.common, country.flags.png)

                    } else {
                        Toast.makeText(this@MainActivity, "Country not found", Toast.LENGTH_SHORT).show()
                    }
                }

                override fun onFailure(call: Call<List<CountryResponse>>, t: Throwable) {
                    progressBar.visibility = View.GONE

                    // NEW: OFFLINE LOGIC
                    // The API failed (no internet). Let's check if we have this country saved.
                    val offlineCountry = loadCountryFromStorage(countryName)

                    if (offlineCountry != null) {
                        // We found it! Show the saved data.
                        tvOffline.text = "You are offline. Showing cached data."
                        tvOffline.visibility = View.VISIBLE
                        updateUI(offlineCountry)
                        resultCard.visibility = View.VISIBLE
                    } else {
                        // We don't have it saved.
                        tvOffline.text = "No internet and no offline data available."
                        tvOffline.visibility = View.VISIBLE
                        Toast.makeText(this@MainActivity, "Check connection", Toast.LENGTH_SHORT).show()
                    }
                }
            })
    }

    // NEW: Extracted UI logic so we can use it for both Online and Offline modes
    private fun updateUI(country: CountryResponse) {
        resultCard.visibility = View.VISIBLE

        tvCountryName.text = country.name.common
        tvCapital.text = "Capital: ${country.capital?.getOrNull(0) ?: "N/A"}"
        tvPopulation.text = "Population: ${country.population}"
        tvRegion.text = "Region: ${country.region}"
        tvArea.text = "Area: ${country.area} km²"

        val currencyKey = country.currencies?.keys?.firstOrNull()
        val currencyObj = currencyKey?.let { country.currencies[it] }
        tvCurrency.text = "Currency: ${currencyKey} (${currencyObj?.symbol ?: "-"})"

        val languages = country.languages?.values?.joinToString(", ") ?: "N/A"
        tvLanguages.text = "Languages: $languages"

        Glide.with(this@MainActivity)
            .load(country.flags.png)
            .into(imgFlag)
    }

    private fun addToHistory(name: String, flagUrl: String) {
        val iterator = historyList.iterator()
        while (iterator.hasNext()) {
            if (iterator.next().countryName == name) {
                iterator.remove()
            }
        }

        historyList.add(0, RecentItem(name, flagUrl))

        if (historyList.size > 10) historyList.removeAt(historyList.size - 1)

        tvRecentTitle.visibility = View.VISIBLE
        recyclerRecent.visibility = View.VISIBLE
        historyAdapter.notifyDataSetChanged()

        // NEW: Save the updated list to storage
        saveHistoryToStorage()
    }

    // ---------------------------------------------------------
    // NEW: HELPER FUNCTIONS FOR STORAGE (SHARED PREFERENCES)
    // ---------------------------------------------------------

    private fun saveHistoryToStorage() {
        val sharedPref = getSharedPreferences("app_data", Context.MODE_PRIVATE)
        val editor = sharedPref.edit()
        val json = gson.toJson(historyList)
        editor.putString("history_list", json)
        editor.apply()
    }

    private fun loadHistoryFromStorage() {
        val sharedPref = getSharedPreferences("app_data", Context.MODE_PRIVATE)
        val json = sharedPref.getString("history_list", null)

        if (json != null) {
            val type = object : TypeToken<ArrayList<RecentItem>>() {}.type
            val savedList: ArrayList<RecentItem> = gson.fromJson(json, type)
            historyList.clear()
            historyList.addAll(savedList)
        }
    }

    // Save full country details (so we can view them offline later)
    private fun saveCountryToStorage(country: CountryResponse) {
        val sharedPref = getSharedPreferences("country_cache", Context.MODE_PRIVATE)
        val editor = sharedPref.edit()
        val json = gson.toJson(country)
        // Save using the country name (lowercase for consistency) as key
        editor.putString(country.name.common.lowercase(), json)
        editor.apply()
    }

    // Load full country details
    private fun loadCountryFromStorage(countryName: String): CountryResponse? {
        val sharedPref = getSharedPreferences("country_cache", Context.MODE_PRIVATE)
        // Try to find data using the name
        val json = sharedPref.getString(countryName.lowercase(), null)
        return if (json != null) {
            gson.fromJson(json, CountryResponse::class.java)
        } else {
            null
        }
    }

    private fun hideKeyboard() {
        val view = this.currentFocus
        if (view != null) {
            val imm = getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager
            imm.hideSoftInputFromWindow(view.windowToken, 0)
        }
    }
}

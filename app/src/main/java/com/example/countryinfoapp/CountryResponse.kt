package com.example.countryinfoapp.models

// 1. Main Response Object
data class CountryResponse(
    val name: Name,            // <--- This matches 'country.name'
    val tld: List<String>?,
    val cca2: String,
    val ccn3: String?,
    val cca3: String,
    val independent: Boolean?,
    val status: String,
    val unMember: Boolean,
    val currencies: Map<String, Currency>?, // <--- Matches 'country.currencies'
    val capital: List<String>?, // <--- Matches 'country.capital'
    val region: String,
    val subregion: String?,
    val languages: Map<String, String>?, // <--- Matches 'country.languages'
    val area: Double,
    val population: Long,
    val flags: Flags,           // <--- Matches 'country.flags'
    val coatsOfArms: CoatsOfArms?
)

// 2. Nested Class for Name
data class Name(
    val common: String,      // <--- This matches '.common'
    val official: String,
    val nativeName: Map<String, NativeName>?
)

data class NativeName(
    val official: String,
    val common: String
)

// 3. Nested Class for Currencies
data class Currency(
    val name: String,
    val symbol: String?
)

// 4. Nested Class for Flags
data class Flags(
    val png: String,        // <--- Matches '.png'
    val svg: String?,
    val alt: String?
)

data class CoatsOfArms(
    val png: String?,
    val svg: String?
)

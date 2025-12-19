# 🌍 Country Info App

Country Info App is an Android application developed using **Kotlin**.  
This app allows users to search any country and view detailed information such as capital, population, region, currency, languages, area, and national flag.

The app also supports **offline handling** and **recent search history** to enhance user experience.

---

## 📱 Features

- Search country by name
- Display country flag using Glide
- Shows:
    - Country name
    - Capital
    - Population
    - Region
    - Currency
    - Area
    - Languages
- Recent search history (RecyclerView)
- Offline detection message
- Clean and simple Material UI
- Error handling for invalid country names

---

## 🖼️ Screenshots

> All screenshots are placed inside the **Screenshots/** folder in the root directory.

### Home Screen
![Home Screen](Screenshots/home.jpeg)

### Country Details Screen
![Country Details](Screenshots/country_details.jpeg)

### Recent Searches
![Recent Searches](Screenshots/recent_searches.jpeg)

### Offline Access
![Offline Mode](Screenshots/offline.jpeg)

---

## ⚙️ How the App Works

1. User enters a country name
2. App calls REST Countries API using Retrofit
3. Country data is displayed on screen
4. Flag image is loaded using Glide
5. Search is saved in recent history
6. If internet is unavailable, offline message is shown

---

## 🛠️ Tools & Technologies Used

- Android Studio
- Kotlin
- XML (UI Design)
- Retrofit (API calls)
- Glide (Image loading)
- RecyclerView
- REST Countries API

---

## ▶️ How to Run the Project

1. Clone or download the repository
2. Open project in Android Studio
3. Sync Gradle files
4. Run the app on emulator or physical device

---

## 👩‍💻 Project Details

- **Project Name:** Country Info App
- **Platform:** Android
- **Language:** Kotlin
- **Purpose:** Educational / Academic Project

---

## 👩‍🎓 Author

Warisha Amjad  



---

## 📌 Note

This project is developed for **learning and academic purposes only**.

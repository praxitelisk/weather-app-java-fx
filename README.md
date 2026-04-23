# WeatherFX 🌦

A **JavaFX Weather Application** built with a clean **MVC architecture**.

---

## Architecture

```
src/main/java/com/weatherapp/
├── WeatherApp.java              ← Entry point, wires MVC together
├── model/
│   ├── WeatherModel.java        ← Observable state (JavaFX properties)
│   ├── WeatherData.java         ← Current weather DTO
│   └── ForecastDay.java         ← Forecast DTO
├── view/
│   └── WeatherView.java         ← All JavaFX UI, pure Java (no FXML)
├── controller/
│   └── WeatherController.java   ← Event wiring, async data flow
└── service/
    └── WeatherService.java      ← OpenWeatherMap API client
```

### MVC Data Flow

```
User types city → WeatherView fires callback
  → WeatherController calls WeatherService (async)
    → WeatherService fetches JSON from OpenWeatherMap
      → WeatherController updates WeatherModel
        → WeatherView auto-updates via JavaFX property bindings
```

---

## Setup

### 1. Get a Free API Key

1. Sign up at [openweathermap.org](https://openweathermap.org/api)
2. Go to **API keys** in your account dashboard
3. Copy your key

### 2. Configure the API Key

**Option A — Environment variable (recommended):**
```bash
export OPENWEATHER_API_KEY=your_api_key_here
```

**Option B — Edit source:**  
Open `WeatherService.java` and replace:
```java
private static final String DEFAULT_API_KEY = "YOUR_API_KEY_HERE";
```

### 3. Build & Run

**Prerequisites:** Java 17+, Maven 3.8+

```bash
cd WeatherApp

# Build
mvn clean package

# Run
mvn javafx:run
```

Or with environment variable:
```bash
OPENWEATHER_API_KEY=your_key mvn javafx:run
```

---

## Features

- 🌡 **Current weather** — temperature, feels like, min/max
- 💨 **Wind** — speed + compass direction
- 💧 **Humidity**, pressure, visibility
- 🌅 **Sunrise & Sunset** times
- 📅 **5-day forecast** strip with rain probability
- 🔄 **Unit toggle** — Celsius ↔ Fahrenheit
- ⚡ **Async loading** — non-blocking UI
- 🎨 **Dark atmospheric theme** with smooth fade transitions

---

## Tech Stack

| Layer       | Technology                    |
|-------------|-------------------------------|
| Language    | Java 17                       |
| UI          | JavaFX 21 (programmatic, no FXML) |
| HTTP        | `java.net.http.HttpClient`    |
| JSON        | Gson 2.10                     |
| Build       | Maven                         |
| Data Source | OpenWeatherMap API (free tier)|

---

## Screenshots

> Launch the app and search for any city to see the dark atmospheric UI with live weather data.

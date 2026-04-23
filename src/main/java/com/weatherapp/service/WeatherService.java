package com.weatherapp.service;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.weatherapp.model.ForecastDay;
import com.weatherapp.model.WeatherData;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.CompletableFuture;

/**
 * Service layer responsible for communicating with the OpenWeatherMap API.
 *
 * <p>Set your API key via the {@code OPENWEATHER_API_KEY} environment variable,
 * or replace the DEFAULT_API_KEY constant below with your own key.</p>
 *
 * <p>Free-tier endpoint used: api.openweathermap.org/data/2.5/weather (current)
 * and api.openweathermap.org/data/2.5/forecast (5-day / 3-hour).</p>
 */
public class WeatherService {

    // ── Configuration ─────────────────────────────────────────────────────────

    /**
     * Replace this with your own OpenWeatherMap API key, or set the
     * OPENWEATHER_API_KEY environment variable.
     * Get a free key at: https://openweathermap.org/api
     */
    private static final String DEFAULT_API_KEY = "e5c52d249a65e6c0d53747313881f356";

    private static final String BASE_URL      = "https://api.openweathermap.org/data/2.5";
    private static final String CURRENT_EP    = BASE_URL + "/weather";
    private static final String FORECAST_EP   = BASE_URL + "/forecast";

    // ── Fields ────────────────────────────────────────────────────────────────

    private final HttpClient httpClient;
    private final String apiKey;

    // ── Constructor ───────────────────────────────────────────────────────────

    public WeatherService() {
        this.httpClient = HttpClient.newHttpClient();
        String envKey = System.getenv("OPENWEATHER_API_KEY");
        this.apiKey = (envKey != null && !envKey.isBlank()) ? envKey : DEFAULT_API_KEY;
    }

    // ── Public API ────────────────────────────────────────────────────────────

    /**
     * Fetches current weather + 5-day forecast asynchronously.
     *
     * @param city  city name (e.g. "London" or "New York,US")
     * @param units "metric" or "imperial"
     * @return CompletableFuture resolving to a populated {@link WeatherData}
     */
    public CompletableFuture<WeatherData> fetchWeather(String city, String units) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                String encodedCity = city.trim().replace(" ", "%20");
                WeatherData data = fetchCurrentWeather(encodedCity, units);
                List<ForecastDay> forecast = fetchForecast(encodedCity, units);
                data.setForecast(forecast);
                return data;
            } catch (Exception e) {
                throw new RuntimeException(buildErrorMessage(e), e);
            }
        });
    }

    // ── Private Helpers ───────────────────────────────────────────────────────

    private WeatherData fetchCurrentWeather(String city, String units) throws IOException, InterruptedException {
        String url = String.format("%s?q=%s&appid=%s&units=%s", CURRENT_EP, city, apiKey, units);
        String json = get(url);
        return parseCurrentWeather(json);
    }

    private List<ForecastDay> fetchForecast(String city, String units) throws IOException, InterruptedException {
        String url = String.format("%s?q=%s&appid=%s&units=%s&cnt=40", FORECAST_EP, city, apiKey, units);
        String json = get(url);
        return parseForecast(json);
    }

    private String get(String url) throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header("Accept", "application/json")
                .GET()
                .build();
        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() == 401) {
            throw new RuntimeException("Invalid API key. Get a free key at openweathermap.org");
        }
        if (response.statusCode() == 404) {
            throw new RuntimeException("City not found. Please check the city name.");
        }
        if (response.statusCode() != 200) {
            throw new RuntimeException("API error: HTTP " + response.statusCode());
        }
        return response.body();
    }

    // ── JSON Parsers ──────────────────────────────────────────────────────────

    private WeatherData parseCurrentWeather(String json) {
        JsonObject root = JsonParser.parseString(json).getAsJsonObject();
        WeatherData data = new WeatherData();

        data.setCityName(root.get("name").getAsString());
        data.setCountryCode(root.getAsJsonObject("sys").get("country").getAsString());
        data.setSunrise(root.getAsJsonObject("sys").get("sunrise").getAsLong());
        data.setSunset(root.getAsJsonObject("sys").get("sunset").getAsLong());

        JsonObject main = root.getAsJsonObject("main");
        data.setTemperature(main.get("temp").getAsDouble());
        data.setFeelsLike(main.get("feels_like").getAsDouble());
        data.setTempMin(main.get("temp_min").getAsDouble());
        data.setTempMax(main.get("temp_max").getAsDouble());
        data.setHumidity(main.get("humidity").getAsInt());
        data.setPressure(main.get("pressure").getAsInt());

        JsonObject wind = root.getAsJsonObject("wind");
        data.setWindSpeed(wind.get("speed").getAsDouble());
        data.setWindDegrees(wind.has("deg") ? wind.get("deg").getAsInt() : 0);

        if (root.has("visibility")) {
            data.setVisibility(root.get("visibility").getAsInt());
        }

        JsonArray weatherArr = root.getAsJsonArray("weather");
        if (weatherArr != null && weatherArr.size() > 0) {
            JsonObject weather = weatherArr.get(0).getAsJsonObject();
            data.setWeatherMain(weather.get("main").getAsString());
            data.setWeatherDescription(capitalize(weather.get("description").getAsString()));
            data.setWeatherIcon(weather.get("icon").getAsString());
        }

        return data;
    }

    private List<ForecastDay> parseForecast(String json) {
        JsonObject root = JsonParser.parseString(json).getAsJsonObject();
        JsonArray list = root.getAsJsonArray("list");

        // Group 3-hour slots by date, take one representative slot per day
        Map<String, List<JsonObject>> byDate = new LinkedHashMap<>();
        DateTimeFormatter dateFmt = DateTimeFormatter.ofPattern("yyyy-MM-dd");

        for (int i = 0; i < list.size(); i++) {
            JsonObject slot = list.get(i).getAsJsonObject();
            long dt = slot.get("dt").getAsLong();
            String date = Instant.ofEpochSecond(dt)
                    .atZone(ZoneId.systemDefault())
                    .toLocalDate()
                    .format(dateFmt);
            byDate.computeIfAbsent(date, k -> new ArrayList<>()).add(slot);
        }

        List<ForecastDay> result = new ArrayList<>();
        String today = LocalDate.now().format(dateFmt);
        DateTimeFormatter dayFmt = DateTimeFormatter.ofPattern("EEE");

        for (Map.Entry<String, List<JsonObject>> entry : byDate.entrySet()) {
            if (entry.getKey().equals(today)) continue; // skip today
            if (result.size() >= 5) break;

            List<JsonObject> slots = entry.getValue();
            // Pick midday slot (12:00) or first available
            JsonObject rep = slots.stream()
                    .filter(s -> s.get("dt_txt").getAsString().contains("12:00"))
                    .findFirst()
                    .orElse(slots.get(0));

            double minT = slots.stream().mapToDouble(s -> s.getAsJsonObject("main").get("temp_min").getAsDouble()).min().orElse(0);
            double maxT = slots.stream().mapToDouble(s -> s.getAsJsonObject("main").get("temp_max").getAsDouble()).max().orElse(0);

            JsonObject weather = rep.getAsJsonArray("weather").get(0).getAsJsonObject();

            LocalDate date = LocalDate.parse(entry.getKey(), dateFmt);
            String dayName = date.getDayOfWeek().getDisplayName(java.time.format.TextStyle.SHORT, Locale.ENGLISH);

            ForecastDay fd = new ForecastDay(
                    dayName,
                    entry.getKey(),
                    minT, maxT,
                    capitalize(weather.get("description").getAsString()),
                    weather.get("main").getAsString(),
                    weather.get("icon").getAsString(),
                    rep.getAsJsonObject("main").get("humidity").getAsInt(),
                    rep.getAsJsonObject("wind").get("speed").getAsDouble(),
                    rep.has("pop") ? rep.get("pop").getAsDouble() * 100 : 0
            );
            result.add(fd);
        }
        return result;
    }

    private String capitalize(String s) {
        if (s == null || s.isEmpty()) return s;
        return Character.toUpperCase(s.charAt(0)) + s.substring(1);
    }

    private String buildErrorMessage(Exception e) {
        String msg = e.getMessage();
        if (msg != null && (msg.contains("City not found") || msg.contains("Invalid API key") || msg.contains("API error"))) {
            return msg;
        }
        return "Network error: " + (msg != null ? msg : "Unknown error");
    }
}

package com.weatherapp.model;

import java.util.List;

/**
 * Data Transfer Object holding all weather information for a location.
 */
public class WeatherData {

    private String cityName;
    private String countryCode;
    private double temperature;
    private double feelsLike;
    private double tempMin;
    private double tempMax;
    private int humidity;
    private int pressure;
    private double windSpeed;
    private int windDegrees;
    private String weatherMain;
    private String weatherDescription;
    private String weatherIcon;
    private long sunrise;
    private long sunset;
    private int visibility;
    private double uvIndex;
    private List<ForecastDay> forecast;

    // ── Constructors ──────────────────────────────────────────────────────────

    public WeatherData() {}

    // ── Getters & Setters ─────────────────────────────────────────────────────

    public String getCityName() { return cityName; }
    public void setCityName(String cityName) { this.cityName = cityName; }

    public String getCountryCode() { return countryCode; }
    public void setCountryCode(String countryCode) { this.countryCode = countryCode; }

    public double getTemperature() { return temperature; }
    public void setTemperature(double temperature) { this.temperature = temperature; }

    public double getFeelsLike() { return feelsLike; }
    public void setFeelsLike(double feelsLike) { this.feelsLike = feelsLike; }

    public double getTempMin() { return tempMin; }
    public void setTempMin(double tempMin) { this.tempMin = tempMin; }

    public double getTempMax() { return tempMax; }
    public void setTempMax(double tempMax) { this.tempMax = tempMax; }

    public int getHumidity() { return humidity; }
    public void setHumidity(int humidity) { this.humidity = humidity; }

    public int getPressure() { return pressure; }
    public void setPressure(int pressure) { this.pressure = pressure; }

    public double getWindSpeed() { return windSpeed; }
    public void setWindSpeed(double windSpeed) { this.windSpeed = windSpeed; }

    public int getWindDegrees() { return windDegrees; }
    public void setWindDegrees(int windDegrees) { this.windDegrees = windDegrees; }

    public String getWeatherMain() { return weatherMain; }
    public void setWeatherMain(String weatherMain) { this.weatherMain = weatherMain; }

    public String getWeatherDescription() { return weatherDescription; }
    public void setWeatherDescription(String weatherDescription) { this.weatherDescription = weatherDescription; }

    public String getWeatherIcon() { return weatherIcon; }
    public void setWeatherIcon(String weatherIcon) { this.weatherIcon = weatherIcon; }

    public long getSunrise() { return sunrise; }
    public void setSunrise(long sunrise) { this.sunrise = sunrise; }

    public long getSunset() { return sunset; }
    public void setSunset(long sunset) { this.sunset = sunset; }

    public int getVisibility() { return visibility; }
    public void setVisibility(int visibility) { this.visibility = visibility; }

    public double getUvIndex() { return uvIndex; }
    public void setUvIndex(double uvIndex) { this.uvIndex = uvIndex; }

    public List<ForecastDay> getForecast() { return forecast; }
    public void setForecast(List<ForecastDay> forecast) { this.forecast = forecast; }

    // ── Helper ────────────────────────────────────────────────────────────────

    /** Returns a unicode weather emoji based on the condition. */
    public String getWeatherEmoji() {
        if (weatherMain == null) return "🌡";
        return switch (weatherMain.toLowerCase()) {
            case "clear"        -> "☀️";
            case "clouds"       -> "☁️";
            case "rain"         -> "🌧️";
            case "drizzle"      -> "🌦️";
            case "thunderstorm" -> "⛈️";
            case "snow"         -> "❄️";
            case "mist", "fog", "haze" -> "🌫️";
            case "smoke"        -> "💨";
            case "tornado"      -> "🌪️";
            default             -> "🌡";
        };
    }

    /** Returns wind direction as compass string. */
    public String getWindDirection() {
        String[] dirs = {"N","NNE","NE","ENE","E","ESE","SE","SSE",
                         "S","SSW","SW","WSW","W","WNW","NW","NNW"};
        int idx = (int) Math.round(windDegrees / 22.5) % 16;
        return dirs[idx];
    }

    @Override
    public String toString() {
        return String.format("WeatherData{city='%s', temp=%.1f°, condition='%s'}",
                cityName, temperature, weatherDescription);
    }
}

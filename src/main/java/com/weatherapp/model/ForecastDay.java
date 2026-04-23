package com.weatherapp.model;

/**
 * Represents a single day in the weather forecast.
 */
public class ForecastDay {

    private String dayName;
    private String date;
    private double tempMin;
    private double tempMax;
    private String condition;
    private String conditionMain;
    private String icon;
    private int humidity;
    private double windSpeed;
    private double precipitationChance;

    public ForecastDay() {}

    public ForecastDay(String dayName, String date, double tempMin, double tempMax,
                       String condition, String conditionMain, String icon,
                       int humidity, double windSpeed, double precipitationChance) {
        this.dayName = dayName;
        this.date = date;
        this.tempMin = tempMin;
        this.tempMax = tempMax;
        this.condition = condition;
        this.conditionMain = conditionMain;
        this.icon = icon;
        this.humidity = humidity;
        this.windSpeed = windSpeed;
        this.precipitationChance = precipitationChance;
    }

    // ── Getters & Setters ─────────────────────────────────────────────────────

    public String getDayName() { return dayName; }
    public void setDayName(String dayName) { this.dayName = dayName; }

    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }

    public double getTempMin() { return tempMin; }
    public void setTempMin(double tempMin) { this.tempMin = tempMin; }

    public double getTempMax() { return tempMax; }
    public void setTempMax(double tempMax) { this.tempMax = tempMax; }

    public String getCondition() { return condition; }
    public void setCondition(String condition) { this.condition = condition; }

    public String getConditionMain() { return conditionMain; }
    public void setConditionMain(String conditionMain) { this.conditionMain = conditionMain; }

    public String getIcon() { return icon; }
    public void setIcon(String icon) { this.icon = icon; }

    public int getHumidity() { return humidity; }
    public void setHumidity(int humidity) { this.humidity = humidity; }

    public double getWindSpeed() { return windSpeed; }
    public void setWindSpeed(double windSpeed) { this.windSpeed = windSpeed; }

    public double getPrecipitationChance() { return precipitationChance; }
    public void setPrecipitationChance(double precipitationChance) {
        this.precipitationChance = precipitationChance;
    }

    /** Returns a unicode weather emoji based on the condition. */
    public String getWeatherEmoji() {
        if (conditionMain == null) return "🌡";
        return switch (conditionMain.toLowerCase()) {
            case "clear"        -> "☀️";
            case "clouds"       -> "☁️";
            case "rain"         -> "🌧️";
            case "drizzle"      -> "🌦️";
            case "thunderstorm" -> "⛈️";
            case "snow"         -> "❄️";
            case "mist", "fog", "haze" -> "🌫️";
            default             -> "🌡";
        };
    }
}

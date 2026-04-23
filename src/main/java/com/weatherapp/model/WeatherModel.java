package com.weatherapp.model;

import javafx.beans.property.*;

/**
 * Model layer for the Weather Application.
 * Holds application state as JavaFX observable properties so the
 * View/Controller can react to changes via bindings or listeners.
 */
public class WeatherModel {

    // ── Observable Properties ─────────────────────────────────────────────────

    private final StringProperty cityName        = new SimpleStringProperty("");
    private final StringProperty countryCode     = new SimpleStringProperty("");
    private final DoubleProperty temperature     = new SimpleDoubleProperty(0);
    private final DoubleProperty feelsLike       = new SimpleDoubleProperty(0);
    private final DoubleProperty tempMin         = new SimpleDoubleProperty(0);
    private final DoubleProperty tempMax         = new SimpleDoubleProperty(0);
    private final IntegerProperty humidity       = new SimpleIntegerProperty(0);
    private final IntegerProperty pressure       = new SimpleIntegerProperty(0);
    private final DoubleProperty windSpeed       = new SimpleDoubleProperty(0);
    private final StringProperty windDirection   = new SimpleStringProperty("N");
    private final StringProperty weatherMain     = new SimpleStringProperty("");
    private final StringProperty weatherDesc     = new SimpleStringProperty("");
    private final StringProperty weatherEmoji    = new SimpleStringProperty("🌡");
    private final StringProperty sunrise         = new SimpleStringProperty("--:--");
    private final StringProperty sunset          = new SimpleStringProperty("--:--");
    private final IntegerProperty visibility     = new SimpleIntegerProperty(0);
    private final BooleanProperty loading        = new SimpleBooleanProperty(false);
    private final StringProperty errorMessage    = new SimpleStringProperty("");
    private final BooleanProperty hasError       = new SimpleBooleanProperty(false);
    private final StringProperty unit            = new SimpleStringProperty("metric"); // metric | imperial
    private final StringProperty lastUpdated     = new SimpleStringProperty("");

    /** The full weather data snapshot (raw model). */
    private WeatherData currentWeatherData;

    // ── Update from WeatherData ───────────────────────────────────────────────

    /**
     * Populates all observable properties from a freshly fetched WeatherData.
     */
    public void updateFromWeatherData(WeatherData data) {
        this.currentWeatherData = data;
        cityName.set(data.getCityName());
        countryCode.set(data.getCountryCode());
        temperature.set(data.getTemperature());
        feelsLike.set(data.getFeelsLike());
        tempMin.set(data.getTempMin());
        tempMax.set(data.getTempMax());
        humidity.set(data.getHumidity());
        pressure.set(data.getPressure());
        windSpeed.set(data.getWindSpeed());
        windDirection.set(data.getWindDirection());
        weatherMain.set(data.getWeatherMain());
        weatherDesc.set(data.getWeatherDescription());
        weatherEmoji.set(data.getWeatherEmoji());
        sunrise.set(formatEpochTime(data.getSunrise()));
        sunset.set(formatEpochTime(data.getSunset()));
        visibility.set(data.getVisibility());
        hasError.set(false);
        errorMessage.set("");
    }

    public void setError(String message) {
        hasError.set(true);
        errorMessage.set(message);
        loading.set(false);
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private String formatEpochTime(long epoch) {
        if (epoch == 0) return "--:--";
        java.time.Instant instant = java.time.Instant.ofEpochSecond(epoch);
        java.time.LocalTime time = java.time.LocalTime.ofInstant(instant, java.time.ZoneId.systemDefault());
        return String.format("%02d:%02d", time.getHour(), time.getMinute());
    }

    // ── Property Accessors ────────────────────────────────────────────────────

    public StringProperty cityNameProperty()      { return cityName; }
    public StringProperty countryCodeProperty()   { return countryCode; }
    public DoubleProperty temperatureProperty()   { return temperature; }
    public DoubleProperty feelsLikeProperty()     { return feelsLike; }
    public DoubleProperty tempMinProperty()       { return tempMin; }
    public DoubleProperty tempMaxProperty()       { return tempMax; }
    public IntegerProperty humidityProperty()     { return humidity; }
    public IntegerProperty pressureProperty()     { return pressure; }
    public DoubleProperty windSpeedProperty()     { return windSpeed; }
    public StringProperty windDirectionProperty() { return windDirection; }
    public StringProperty weatherMainProperty()   { return weatherMain; }
    public StringProperty weatherDescProperty()   { return weatherDesc; }
    public StringProperty weatherEmojiProperty()  { return weatherEmoji; }
    public StringProperty sunriseProperty()       { return sunrise; }
    public StringProperty sunsetProperty()        { return sunset; }
    public IntegerProperty visibilityProperty()   { return visibility; }
    public BooleanProperty loadingProperty()      { return loading; }
    public StringProperty errorMessageProperty()  { return errorMessage; }
    public BooleanProperty hasErrorProperty()     { return hasError; }
    public StringProperty unitProperty()          { return unit; }
    public StringProperty lastUpdatedProperty()   { return lastUpdated; }

    // ── Plain Getters ─────────────────────────────────────────────────────────

    public String getCityName()      { return cityName.get(); }
    public double getTemperature()   { return temperature.get(); }
    public String getUnit()          { return unit.get(); }
    public boolean isLoading()       { return loading.get(); }
    public boolean hasError()        { return hasError.get(); }
    public String getErrorMessage()  { return errorMessage.get(); }
    public WeatherData getCurrentWeatherData() { return currentWeatherData; }

    // ── Plain Setters ─────────────────────────────────────────────────────────

    public void setLoading(boolean val)       { loading.set(val); }
    public void setUnit(String val)           { unit.set(val); }
    public void setLastUpdated(String val)    { lastUpdated.set(val); }
}

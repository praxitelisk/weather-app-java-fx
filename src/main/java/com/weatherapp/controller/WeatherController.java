package com.weatherapp.controller;

import com.weatherapp.model.WeatherData;
import com.weatherapp.model.WeatherModel;
import com.weatherapp.service.WeatherService;
import com.weatherapp.view.WeatherView;
import javafx.application.Platform;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Controller layer — wires user events from the View to the Model
 * and triggers View updates when data changes.
 */
public class WeatherController {

    // ── Fields ────────────────────────────────────────────────────────────────

    private final WeatherModel  model;
    private final WeatherView   view;
    private final WeatherService service;

    private static final DateTimeFormatter TIME_FMT =
            DateTimeFormatter.ofPattern("HH:mm, d MMM yyyy");

    // ── Constructor ───────────────────────────────────────────────────────────

    public WeatherController(WeatherModel model, WeatherView view) {
        this.model   = model;
        this.view    = view;
        this.service = new WeatherService();

        bindViewToModel();
        attachEventHandlers();
    }

    // ── Public API ────────────────────────────────────────────────────────────

    /**
     * Fetches weather for the given city and updates model + view.
     *
     * @param city city name string, e.g. "Paris" or "New York,US"
     */
    public void loadWeather(String city) {
        if (city == null || city.isBlank()) {
            view.showError("Please enter a city name.");
            return;
        }

        model.setLoading(true);
        view.showLoading(true);
        view.clearError();

        service.fetchWeather(city.trim(), model.getUnit())
               .thenAccept(data -> Platform.runLater(() -> onSuccess(data)))
               .exceptionally(ex -> {
                   Platform.runLater(() -> onError(getRootCause(ex)));
                   return null;
               });
    }

    // ── Event Handler Wiring ──────────────────────────────────────────────────

    private void attachEventHandlers() {
        // Search button / Enter key
        view.setOnSearchRequested(city -> loadWeather(city));

        // Unit toggle (°C / °F)
        view.setOnUnitToggled(isImperial -> {
            model.setUnit(isImperial ? "imperial" : "metric");
            String currentCity = model.getCityName();
            if (!currentCity.isBlank()) {
                loadWeather(currentCity);
            }
        });

        // Refresh button
        view.setOnRefreshRequested(() -> {
            String currentCity = model.getCityName();
            if (!currentCity.isBlank()) {
                loadWeather(currentCity);
            }
        });
    }

    // ── Model → View Bindings ─────────────────────────────────────────────────

    /**
     * Binds view labels to model observable properties so the UI
     * automatically reflects any property changes.
     */
    private void bindViewToModel() {
        view.bindModel(model);
    }

    // ── Callbacks ─────────────────────────────────────────────────────────────

    private void onSuccess(WeatherData data) {
        model.updateFromWeatherData(data);
        model.setLoading(false);
        model.setLastUpdated("Updated " + LocalDateTime.now().format(TIME_FMT));

        view.showLoading(false);
        view.updateForecast(data.getForecast());
        view.animateWeatherTransition();
    }

    private void onError(String message) {
        model.setLoading(false);
        model.setError(message);
        view.showLoading(false);
        view.showError(message);
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private String getRootCause(Throwable t) {
        Throwable cause = t;
        while (cause.getCause() != null) cause = cause.getCause();
        String msg = cause.getMessage();
        return (msg != null) ? msg : "An unexpected error occurred.";
    }
}

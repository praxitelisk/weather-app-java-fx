package com.weatherapp.view;

import com.weatherapp.model.ForecastDay;
import com.weatherapp.model.WeatherModel;
import javafx.animation.*;
import javafx.beans.binding.Bindings;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Text;
import javafx.util.Duration;

import java.util.List;
import java.util.function.Consumer;

/**
 * View layer — builds the entire JavaFX scene graph programmatically.
 * No FXML: pure Java for full MVC clarity.
 */
public class WeatherView {

    // ── Root ──────────────────────────────────────────────────────────────────
    private final BorderPane root;

    // ── Search Bar ────────────────────────────────────────────────────────────
    private final TextField  searchField;
    private final Button     searchBtn;
    private final Button     refreshBtn;
    private final ToggleButton unitToggle;
    private final Label      lastUpdatedLabel;

    // ── Hero Section ──────────────────────────────────────────────────────────
    private final Label  cityLabel;
    private final Label  countryLabel;
    private final Label  tempLabel;
    private final Label  descLabel;
    private final Label  feelsLikeLabel;
    private final Label  emojiLabel;

    // ── Detail Cards ─────────────────────────────────────────────────────────
    private final Label humidityVal;
    private final Label pressureVal;
    private final Label windVal;
    private final Label visibilityVal;
    private final Label sunriseVal;
    private final Label sunsetVal;

    // ── Forecast Strip ────────────────────────────────────────────────────────
    private final HBox forecastBox;

    // ── Overlays ─────────────────────────────────────────────────────────────
    private final StackPane loadingOverlay;
    private final Label     errorBanner;

    // ── Callbacks ─────────────────────────────────────────────────────────────
    private Consumer<String>  onSearchRequested;
    private Consumer<Boolean> onUnitToggled;
    private Runnable          onRefreshRequested;

    // ── Constructor ───────────────────────────────────────────────────────────

    public WeatherView() {
        // -- Search Bar -------------------------------------------------------
        searchField = new TextField();
        searchField.setPromptText("Search city…");
        searchField.getStyleClass().add("search-field");
        HBox.setHgrow(searchField, Priority.ALWAYS);

        searchBtn = new Button("Search");
        searchBtn.getStyleClass().add("search-btn");

        refreshBtn = new Button("↻");
        refreshBtn.getStyleClass().add("icon-btn");
        refreshBtn.setTooltip(new Tooltip("Refresh"));

        unitToggle = new ToggleButton("°F");
        unitToggle.getStyleClass().add("unit-toggle");

        lastUpdatedLabel = new Label("");
        lastUpdatedLabel.getStyleClass().add("last-updated");

        HBox searchBar = new HBox(8, searchField, searchBtn, refreshBtn, unitToggle);
        searchBar.setAlignment(Pos.CENTER_LEFT);
        searchBar.setPadding(new Insets(16, 20, 12, 20));
        searchBar.getStyleClass().add("search-bar");

        HBox topBar = new HBox(searchBar);
        HBox.setHgrow(searchBar, Priority.ALWAYS);
        topBar.setAlignment(Pos.CENTER_LEFT);

        // -- Hero Section -----------------------------------------------------
        emojiLabel = new Label("🌡");
        emojiLabel.getStyleClass().add("weather-emoji");

        cityLabel = new Label("—");
        cityLabel.getStyleClass().add("city-label");

        countryLabel = new Label("");
        countryLabel.getStyleClass().add("country-label");

        tempLabel = new Label("—");
        tempLabel.getStyleClass().add("temp-label");

        descLabel = new Label("");
        descLabel.getStyleClass().add("desc-label");

        feelsLikeLabel = new Label("");
        feelsLikeLabel.getStyleClass().add("feels-like-label");

        VBox cityBlock = new VBox(2, cityLabel, countryLabel);
        cityBlock.setAlignment(Pos.CENTER_LEFT);

        VBox tempBlock = new VBox(0, tempLabel, descLabel, feelsLikeLabel);
        tempBlock.setAlignment(Pos.CENTER_LEFT);

        VBox heroText = new VBox(10, cityBlock, tempBlock);
        heroText.setAlignment(Pos.CENTER_LEFT);

        HBox heroSection = new HBox(24, emojiLabel, heroText);
        heroSection.setAlignment(Pos.CENTER_LEFT);
        heroSection.setPadding(new Insets(20, 24, 20, 24));
        heroSection.getStyleClass().add("hero-section");

        // -- Detail Cards -----------------------------------------------------
        humidityVal   = new Label("—");
        pressureVal   = new Label("—");
        windVal       = new Label("—");
        visibilityVal = new Label("—");
        sunriseVal    = new Label("—");
        sunsetVal     = new Label("—");

        HBox detailRow = new HBox(12,
                detailCard("💧", "Humidity",   humidityVal),
                detailCard("🌡", "Pressure",   pressureVal),
                detailCard("💨", "Wind",        windVal),
                detailCard("👁", "Visibility",  visibilityVal),
                detailCard("🌅", "Sunrise",     sunriseVal),
                detailCard("🌇", "Sunset",      sunsetVal)
        );
        detailRow.setPadding(new Insets(0, 20, 16, 20));
        for (javafx.scene.Node n : detailRow.getChildren()) {
            HBox.setHgrow(n, Priority.ALWAYS);
        }

        // -- Forecast Strip ---------------------------------------------------
        forecastBox = new HBox(10);
        forecastBox.setPadding(new Insets(0, 20, 20, 20));
        forecastBox.setAlignment(Pos.CENTER_LEFT);

        ScrollPane forecastScroll = new ScrollPane(forecastBox);
        forecastScroll.setFitToHeight(true);
        forecastScroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        forecastScroll.setVbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        forecastScroll.getStyleClass().add("forecast-scroll");

        Label forecastTitle = new Label("5-Day Forecast");
        forecastTitle.getStyleClass().add("section-title");
        forecastTitle.setPadding(new Insets(16, 20, 8, 20));

        // -- Error Banner -----------------------------------------------------
        errorBanner = new Label("");
        errorBanner.getStyleClass().add("error-banner");
        errorBanner.setVisible(false);
        errorBanner.setManaged(false);
        errorBanner.setMaxWidth(Double.MAX_VALUE);
        errorBanner.setPadding(new Insets(10, 20, 10, 20));

        // -- Loading Overlay --------------------------------------------------
        ProgressIndicator spinner = new ProgressIndicator();
        spinner.setMaxSize(48, 48);
        spinner.getStyleClass().add("spinner");
        Label loadingLbl = new Label("Fetching weather…");
        loadingLbl.getStyleClass().add("loading-label");
        VBox loadingContent = new VBox(12, spinner, loadingLbl);
        loadingContent.setAlignment(Pos.CENTER);
        loadingContent.getStyleClass().add("loading-box");

        loadingOverlay = new StackPane(loadingContent);
        loadingOverlay.getStyleClass().add("loading-overlay");
        loadingOverlay.setVisible(false);
        loadingOverlay.setManaged(false);

        // -- Last Updated + Attribution ----------------------------------------
        HBox footer = new HBox(lastUpdatedLabel);
        footer.setPadding(new Insets(4, 20, 8, 20));
        footer.setAlignment(Pos.CENTER_RIGHT);
        footer.getStyleClass().add("footer");

        // -- Assembly ---------------------------------------------------------
        VBox mainContent = new VBox(
                searchBar,
                errorBanner,
                heroSection,
                detailRow,
                forecastTitle,
                forecastScroll,
                footer
        );
        mainContent.getStyleClass().add("main-content");

        root = new BorderPane();
        root.setCenter(new StackPane(mainContent, loadingOverlay));
        root.getStyleClass().add("root-pane");

        // -- Wire interactions ------------------------------------------------
        searchBtn.setOnAction(e -> fireSearch());
        searchField.setOnAction(e -> fireSearch());
        refreshBtn.setOnAction(e -> { if (onRefreshRequested != null) onRefreshRequested.run(); });
        unitToggle.setOnAction(e -> { if (onUnitToggled != null) onUnitToggled.accept(unitToggle.isSelected()); });
    }

    // ── Public Interface ──────────────────────────────────────────────────────

    public BorderPane getRoot() { return root; }

    /**
     * Binds all displayed labels to model observable properties.
     */
    public void bindModel(WeatherModel model) {
        cityLabel.textProperty().bind(model.cityNameProperty());
        countryLabel.textProperty().bind(model.countryCodeProperty());
        emojiLabel.textProperty().bind(model.weatherEmojiProperty());
        descLabel.textProperty().bind(model.weatherDescProperty());
        lastUpdatedLabel.textProperty().bind(model.lastUpdatedProperty());

        tempLabel.textProperty().bind(Bindings.createStringBinding(
                () -> formatTemp(model.temperatureProperty().get(), model.getUnit()),
                model.temperatureProperty(), model.unitProperty()));

        feelsLikeLabel.textProperty().bind(Bindings.createStringBinding(
                () -> "Feels like " + formatTemp(model.feelsLikeProperty().get(), model.getUnit())
                    + "  ↓" + formatTemp(model.tempMinProperty().get(), model.getUnit())
                    + "  ↑" + formatTemp(model.tempMaxProperty().get(), model.getUnit()),
                model.feelsLikeProperty(), model.tempMinProperty(), model.tempMaxProperty(), model.unitProperty()));

        humidityVal.textProperty().bind(
                Bindings.concat(model.humidityProperty().asString(), "%"));

        pressureVal.textProperty().bind(
                Bindings.concat(model.pressureProperty().asString(), " hPa"));

        windVal.textProperty().bind(Bindings.createStringBinding(
                () -> String.format("%.1f %s %s",
                        model.windSpeedProperty().get(),
                        model.getUnit().equals("imperial") ? "mph" : "m/s",
                        model.windDirectionProperty().get()),
                model.windSpeedProperty(), model.windDirectionProperty(), model.unitProperty()));

        visibilityVal.textProperty().bind(Bindings.createStringBinding(
                () -> model.visibilityProperty().get() > 0
                        ? (model.visibilityProperty().get() / 1000.0) + " km" : "—",
                model.visibilityProperty()));

        sunriseVal.textProperty().bind(model.sunriseProperty());
        sunsetVal.textProperty().bind(model.sunsetProperty());
    }

    public void showLoading(boolean show) {
        loadingOverlay.setVisible(show);
        loadingOverlay.setManaged(show);
    }

    public void showError(String message) {
        errorBanner.setText("⚠  " + message);
        errorBanner.setVisible(true);
        errorBanner.setManaged(true);
    }

    public void clearError() {
        errorBanner.setVisible(false);
        errorBanner.setManaged(false);
    }

    public void updateForecast(List<ForecastDay> forecast) {
        forecastBox.getChildren().clear();
        if (forecast == null || forecast.isEmpty()) return;
        for (ForecastDay day : forecast) {
            forecastBox.getChildren().add(buildForecastCard(day));
        }
    }

    /** Fade + slide animation when new weather data arrives. */
    public void animateWeatherTransition() {
        FadeTransition ft = new FadeTransition(Duration.millis(400), root);
        ft.setFromValue(0.5);
        ft.setToValue(1.0);
        ft.play();
    }

    // ── Callback Setters ─────────────────────────────────────────────────────

    public void setOnSearchRequested(Consumer<String> handler)  { this.onSearchRequested  = handler; }
    public void setOnUnitToggled(Consumer<Boolean> handler)     { this.onUnitToggled       = handler; }
    public void setOnRefreshRequested(Runnable handler)         { this.onRefreshRequested  = handler; }

    // ── Private Builders ──────────────────────────────────────────────────────

    private VBox detailCard(String icon, String title, Label valueLabel) {
        Label iconLbl  = new Label(icon);  iconLbl.getStyleClass().add("card-icon");
        Label titleLbl = new Label(title); titleLbl.getStyleClass().add("card-title");
        valueLabel.getStyleClass().add("card-value");

        VBox card = new VBox(4, iconLbl, titleLbl, valueLabel);
        card.setAlignment(Pos.CENTER);
        card.getStyleClass().add("detail-card");
        card.setPadding(new Insets(12, 8, 12, 8));
        return card;
    }

    private VBox buildForecastCard(ForecastDay day) {
        Label dayLbl   = new Label(day.getDayName());  dayLbl.getStyleClass().add("fc-day");
        Label emoji    = new Label(day.getWeatherEmoji()); emoji.getStyleClass().add("fc-emoji");
        Label desc     = new Label(day.getCondition()); desc.getStyleClass().add("fc-desc");
        desc.setWrapText(true);
        desc.setMaxWidth(100);

        Label hi = new Label(String.format("%.0f°", day.getTempMax())); hi.getStyleClass().add("fc-hi");
        Label lo = new Label(String.format("%.0f°", day.getTempMin())); lo.getStyleClass().add("fc-lo");
        HBox temps = new HBox(6, hi, lo);
        temps.setAlignment(Pos.CENTER);

        Label rainLbl = new Label(String.format("💧 %.0f%%", day.getPrecipitationChance()));
        rainLbl.getStyleClass().add("fc-rain");

        VBox card = new VBox(6, dayLbl, emoji, desc, temps, rainLbl);
        card.setAlignment(Pos.CENTER);
        card.getStyleClass().add("forecast-card");
        card.setPadding(new Insets(12, 14, 12, 14));
        card.setPrefWidth(110);
        return card;
    }

    private void fireSearch() {
        if (onSearchRequested != null) {
            onSearchRequested.accept(searchField.getText());
        }
    }

    private String formatTemp(double t, String unit) {
        return String.format("%.0f°%s", t, unit.equals("imperial") ? "F" : "C");
    }
}

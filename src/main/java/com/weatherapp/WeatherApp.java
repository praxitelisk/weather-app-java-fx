package com.weatherapp;

import com.weatherapp.controller.WeatherController;
import com.weatherapp.model.WeatherModel;
import com.weatherapp.view.WeatherView;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.stage.StageStyle;

/**
 * Main entry point for the Weather Application.
 * Wires together the MVC components.
 */
public class WeatherApp extends Application {

    @Override
    public void start(Stage primaryStage) {
        // Create MVC components
        WeatherModel model = new WeatherModel();
        WeatherView view = new WeatherView();
        WeatherController controller = new WeatherController(model, view);

        // Build the scene
        Scene scene = new Scene(view.getRoot(), 900, 650);
        scene.getStylesheets().add(
            getClass().getResource("/com/weatherapp/css/weather.css").toExternalForm()
        );

        // Configure and show the stage
        primaryStage.setTitle("WeatherFX");
        primaryStage.setScene(scene);
        primaryStage.setMinWidth(750);
        primaryStage.setMinHeight(550);
        primaryStage.initStyle(StageStyle.DECORATED);
        primaryStage.show();

        // Load default city on startup
        controller.loadWeather("London");
    }

    public static void main(String[] args) {
        launch(args);
    }
}

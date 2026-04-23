module com.weatherapp {
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.graphics;
    requires com.google.gson;
    requires java.net.http;

    opens com.weatherapp to javafx.fxml;
    opens com.weatherapp.model to com.google.gson;
    opens com.weatherapp.controller to javafx.fxml;
    opens com.weatherapp.view to javafx.fxml;

    exports com.weatherapp;
    exports com.weatherapp.model;
    exports com.weatherapp.view;
    exports com.weatherapp.controller;
    exports com.weatherapp.service;
}

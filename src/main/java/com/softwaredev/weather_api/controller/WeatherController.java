package com.softwaredev.weather_api.controller;

import com.softwaredev.weather_api.model.WeatherData;
import com.softwaredev.weather_api.service.WeatherAPIClient;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * Controller for displaying the weather data returned from API in the weather-view FXML
 */

public class WeatherController  {

    @FXML
    private Label welcomeText;
    @FXML
    private TextField searchCityTextField;
    @FXML
    private Button clearButton;
    @FXML
    private Button searchButton;
    @FXML
    private Button exitButton;

    private Stage stage;
    @FXML
    private Label region;
    @FXML
    private Label country;

    @FXML
    private Label todayForecastLabel;

    /**
     * Controllers for hourly temp display using HourlyForecastCard FXML
     */
    @FXML private ForecastController hourlyCard1Controller;
    @FXML private ForecastController hourlyCard2Controller;
    @FXML private ForecastController hourlyCard3Controller;
    @FXML private ForecastController hourlyCard4Controller;
    @FXML private ForecastController hourlyCard5Controller;
    @FXML private ForecastController hourlyCard6Controller;


    @FXML

    private static final String INVALID_NARRATION_ERROR =
            "Search must contain a location name and use letters, spaces, apostrophes, hyphens or periods only";

    // Singleton Instance API Client
    private final WeatherAPIClient client = WeatherAPIClient.getInstance();
    @FXML
    public void initialize() {
        country.setWrapText(true);
        region.setWrapText(true);
        searchCityTextField.setFocusTraversable(false);
    }

    public void setState(Stage stage) {
        this.stage = stage;
    }


    public void searchCity() {
        processQuery();
    }

    /**
     * Method to populate the controls in the Weather View - List of ForecastControllers used for the
     * dynamic data displayed in GUI
     * @param weatherData Data object returned from API
     */
    @FXML
    private void displayWeather(WeatherData weatherData) {
        List<ForecastController> hourlyControllers = List.of(
                hourlyCard1Controller, hourlyCard2Controller, hourlyCard3Controller,
                hourlyCard4Controller, hourlyCard5Controller, hourlyCard6Controller
        );

        // populate labels
        if (weatherData.getForecastDate() != null) {
            todayForecastLabel.setText("Forecast Date: " + weatherData.getForecastDate().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")));
        } else {
            todayForecastLabel.setText("Forecast Date: 404");
        }

        if (country != null) country.setText(weatherData.getCountry());
        if (region != null) region.setText(weatherData.getRegion());


        List<WeatherData.HourlyForecast> hours = weatherData.getHourlyForecasts();
        for (int i = 0; i < hourlyControllers.size(); i++) {
            ForecastController card = hourlyControllers.get(i);

            if (hours != null && i < hours.size() && hours.get(i) != null) {
                WeatherData.HourlyForecast h = hours.get(i);

                Image icon = (h.getIconUrl() != null && !h.getIconUrl().isBlank())
                        ? new Image(h.getIconUrl(), true)
                        : null;

                String timeText = h.getTime() == null || h.getTime().isBlank()
                        ? ""
                        : h.getTime();

                String tempText = h.getTemp() + "C";

                card.setInfo(timeText, icon, tempText);
            } else {
                card.setInfo("", null, "");
            }

        }

    }




    @FXML
    protected void onClearButtonClick() {
        searchCityTextField.clear();
    }



    @FXML
    public void onSearchButtonClick() {
        processQuery();
    }

    private void processQuery() {
        String input = searchCityTextField.getText().trim();
        if (validInput(input)) {
            invokeSearch(input);
        }
    }


    private boolean validInput(String value) {
        if (value.isBlank() || !isLocationName(value)) {
            createDialog(INVALID_NARRATION_ERROR);
            return false;
        }
        return true;
    }

    private void invokeSearch(String search) {
        searchButton.setDisable(true);

        client.fetchWeather(search)
                .thenAccept(data -> Platform.runLater(() -> {
                    displayWeather(data);
                    searchButton.setDisable(false);
                }))
                .exceptionally(error -> {
                    Platform.runLater(() -> {
                        searchButton.setDisable(false);
                        createDialog("Unable to retrieve weather data. Please check the location and try again.");
                    });
                    return null;
                });
    }

    public static boolean isLocationName(String input) {
        return input.matches("^[\\p{L}][\\p{L} .'-]*$");
    }



    @FXML
    public void onExitButtonClick() {
        Platform.exit();
    }

    public static void createDialog(String text) {

        Stage stage = new Stage();
        stage.initModality(Modality.APPLICATION_MODAL);

        Label label = new Label(text);

        VBox layout = new VBox(label);
        layout.setAlignment(Pos.CENTER);

        Scene scene = new Scene(layout, 400, 100);

        stage.setTitle("Dialog");
        stage.setScene(scene);
        stage.show();
    }
}

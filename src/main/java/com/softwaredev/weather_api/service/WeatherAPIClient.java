package com.softwaredev.weather_api.service;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.softwaredev.weather_api.model.WeatherData;
import io.github.cdimascio.dotenv.Dotenv;



/**
 * Creates asynchronous requests to WeatherAPI.com and converts successful
 * responses into the application's weather model.
 */

public class WeatherAPIClient {

    private static final HttpClient HTTP_CLIENT = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .build();


    /**
     * Private constructor to enforce Initialization-on-Demand Holder Idiom -
     * Thread-safe way to lazily initialize a singleton using a static inner class
     *
     */
    private WeatherAPIClient() {}

    /**
     * The holder class is loaded only when getInstance() is called.
     * Lazy initialization. The internal implementation of the JVM guarantees
     * that the initialization of the SingletonHolder class is done synchronously.
     * After the initialization, no synchronization is needed because the instance variable
     * is static final
     */
    private static class Holder {
        private static final WeatherAPIClient INSTANCE = new WeatherAPIClient();
    }

    /**
     * Gets the instance of the WeatherAPI Client as a Singleton
     * @return WeatherAPIClient singleton instance
     */
    public static WeatherAPIClient getInstance() {
            return Holder.INSTANCE;
    }


    /**
     * Fetches and parses forecast data without blocking the calling thread.
     * @param search location supplied by the user
     * @return future containing parsed weather data
     */
    public CompletableFuture<WeatherData> fetchWeather(String search) {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(buildApiUri(search))
                .timeout(Duration.ofSeconds(20))
                .GET()
                .build();

        return HTTP_CLIENT
                .sendAsync(request, HttpResponse.BodyHandlers.ofString())
                .thenApply(response -> {
                    if (response.statusCode() < 200 || response.statusCode() >= 300) {
                        throw new IllegalStateException("Weather API returned HTTP " + response.statusCode());
                    }
                    return parseWeatherJson(response.body());
                });
    }

    private static URI buildApiUri(String search) {
        Dotenv dotenv = Dotenv.configure()
                .filename(".env.local")
                .ignoreIfMissing()
                .load();

        String weatherUri = requireConfig(dotenv, "WEATHER_URI");
        String apiKey = requireConfig(dotenv, "WEATHER_API_KEY");
        String apiParams = requireConfig(dotenv, "WEATHER_API_PARAMS");
        String encodedSearch = URLEncoder.encode(search, StandardCharsets.UTF_8);

        return URI.create(weatherUri + apiKey + "&q=" + encodedSearch + apiParams);
    }

    private static String requireConfig(Dotenv dotenv, String key) {
        String value = dotenv.get(key);
        if (value == null || value.isBlank()) {
            throw new IllegalStateException(key + " is not configured");
        }
        return value;
    }

    static WeatherData parseWeatherJson(String json) {
        JsonObject root = JsonParser.parseString(json).getAsJsonObject();
        JsonObject location = root.getAsJsonObject("location");
        JsonObject forecast = root.getAsJsonObject("forecast");

        String country = location.get("country").getAsString();
        String region = location.get("region").getAsString();

        JsonObject forecastDay = forecast.getAsJsonArray("forecastday").get(0).getAsJsonObject();
        String dateStr = forecastDay.get("date").getAsString();
        LocalDate forecastDate = LocalDate.parse(dateStr);

        JsonArray hours = forecastDay.getAsJsonArray("hour");
        List<WeatherData.HourlyForecast> hourlyForecastList = new ArrayList<>();

        for (int i = 0; i < Math.min(6, hours.size()); i++) {
            JsonObject hourObj = hours.get(i).getAsJsonObject();
            String time = hourObj.get("time").getAsString().split(" ")[1];
            double temp = hourObj.get("temp_c").getAsDouble();
            String icon = hourObj.getAsJsonObject("condition").get("icon").getAsString();
            if (icon.startsWith("//")) {
                icon = "https:" + icon;
            }
            hourlyForecastList.add(new WeatherData.HourlyForecast(time, temp, icon));
        }

        return new WeatherData(country, region, forecastDate, hourlyForecastList);
    }

}

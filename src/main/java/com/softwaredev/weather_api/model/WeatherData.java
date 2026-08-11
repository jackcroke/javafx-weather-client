package com.softwaredev.weather_api.model;

import java.time.LocalDate;
import java.util.List;

public class WeatherData {
    private final String country;
    private final String region;
    private final LocalDate forecastDate;
    private final List<HourlyForecast> hourlyForecasts;

    public static class HourlyForecast {
        private final String time;
        private final double temp;
        private final String iconUrl;

        public HourlyForecast(String time, double temp, String iconUrl) {
            this.time = time;
            this.temp = temp;
            this.iconUrl = iconUrl;
        }

        public String getTime() {
            return time;
        }

        public double getTemp() {
            return temp;
        }

        public String getIconUrl() {
            return iconUrl;
        }
    }

    public WeatherData(String country, String region, LocalDate forecastDate, List<HourlyForecast> hourlyForecasts) {
        this.country = country;
        this.region = region;
        this.forecastDate = forecastDate;
        this.hourlyForecasts = hourlyForecasts;
    }

    public String getCountry() {
        return country;
    }

    public String getRegion() {
        return region;
    }

    public LocalDate getForecastDate() {
        return forecastDate;
    }

    public List<HourlyForecast> getHourlyForecasts() {
        return hourlyForecasts;
    }
}

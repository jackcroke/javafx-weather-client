package com.softwaredev.weather_api.service;

import com.softwaredev.weather_api.model.WeatherData;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class WeatherAPIClientParsingTest {

    @Test
    public void parsesLocationDateAndHourlyForecasts() {
        String json = """
                {
                  "location": {"country": "Australia", "region": "Queensland"},
                  "forecast": {
                    "forecastday": [{
                      "date": "2026-08-11",
                      "hour": [
                        {"time": "2026-08-11 09:00", "temp_c": 21.5, "condition": {"icon": "//cdn.example/one.png"}},
                        {"time": "2026-08-11 10:00", "temp_c": 22.0, "condition": {"icon": "https://cdn.example/two.png"}}
                      ]
                    }]
                  }
                }
                """;

        WeatherData result = WeatherAPIClient.parseWeatherJson(json);

        assertEquals("Australia", result.getCountry());
        assertEquals("Queensland", result.getRegion());
        assertEquals(LocalDate.of(2026, 8, 11), result.getForecastDate());
        assertEquals(2, result.getHourlyForecasts().size());
        assertEquals("09:00", result.getHourlyForecasts().getFirst().getTime());
        assertEquals(21.5, result.getHourlyForecasts().getFirst().getTemp());
        assertEquals("https://cdn.example/one.png", result.getHourlyForecasts().getFirst().getIconUrl());
    }
}

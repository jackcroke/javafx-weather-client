package com.softwaredev.weather_api.service;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static org.junit.jupiter.api.Assertions.assertSame;

public class TestSingletonInstance {

    @Test
    public void testSingletonInstance() throws Exception {
        ExecutorService executor = Executors.newFixedThreadPool(8);
        try {
            Callable<WeatherAPIClient> getInstance = WeatherAPIClient::getInstance;
            List<Future<WeatherAPIClient>> futures = executor.invokeAll(
                    java.util.Collections.nCopies(16, getInstance)
            );

            WeatherAPIClient expected = futures.getFirst().get();
            for (Future<WeatherAPIClient> future : futures) {
                assertSame(expected, future.get());
            }
        } finally {
            executor.shutdownNow();
        }
    }
}

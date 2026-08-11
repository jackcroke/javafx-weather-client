# Weather API Desktop Client

This project is a small JavaFX desktop application that aims to retrieve a location-based forecast from [WeatherAPI.com](https://www.weatherapi.com/) and present the result through a lightweight FXML interface. The project primarily served as a practical exercise in connecting a desktop UI to an external API rather than attempting to act as a full weather platform.

## Features

- location-based weather search;
- non-blocking HTTP requests using `CompletableFuture`;
- JSON parsing with Gson;
- six-hour forecast display using WeatherAPI-provided condition icons;
- JavaFX controllers, FXML views, and CSS styling;
- Maven build and GitHub Actions configuration.

## Technology

- Java 21
- JavaFX 21
- Maven
- Gson
- dotenv-java
- JUnit 5

## Configuration

Create a WeatherAPI.com key, copy `.env.example` to `.env.local`, and replace the placeholder key:

```bash
cp .env.example .env.local
```

The application expects the following variables:

- `WEATHER_URI`
- `WEATHER_API_KEY`
- `WEATHER_API_PARAMS`

`.env.local` is ignored by Git and must not be committed.

## Run

On Linux or macOS:

```bash
./mvnw clean javafx:run
```

On Windows:

```powershell
.\mvnw.cmd clean javafx:run
```

## Test

```bash
./mvnw test
```

The tests cover thread-safe singleton behaviour and representative API-response parsing. Controller and live API integration tests remain future improvements.

## Background

This project was developed as a Java/JavaFX practical while studying software development at QUT. It is presented here as a preserved portfolio artefact rather than a production weather service, given its scope is intentionally focused on API access, asynchronous handling and basic desktop presentation.

Real local environment files and API credentials were deliberately excluded in order to keep the repository safe to publish. Unverified local weather images from the original project were also removed; the interface uses the condition icons returned by WeatherAPI.com.

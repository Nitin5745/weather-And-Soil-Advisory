package com.farm.advisory.controller;

import com.farm.advisory.model.SoilAdvice;
import com.farm.advisory.model.SoilAdviceRequest;
import com.farm.advisory.model.WeatherDay;
import com.farm.advisory.service.SoilAdvisoryService;
import com.farm.advisory.service.WeatherService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class ApiController {

    private final WeatherService weatherService;
    private final SoilAdvisoryService soilAdvisoryService;

    // simple allowed crops list for validation
    private static final List<String> VALID_CROPS = List.of(
            "Paddy", "Wheat", "Maize", "Ragi", "Sugarcane",
            "Cotton", "Tomato", "Potato", "Onion"
    );

    // NEW: allowed locations list (you can add more)
    private static final List<String> VALID_LOCATIONS = List.of(
            "Mandya",
            "Mandya, Karnataka",
            "Mysuru",
            "Mysuru, Karnataka",
            "Bengaluru",
            "Bengaluru, Karnataka",
            "Kurnool",
            "Kurnool, Andhra Pradesh"
    );

    public ApiController(WeatherService weatherService, SoilAdvisoryService soilAdvisoryService) {
        this.weatherService = weatherService;
        this.soilAdvisoryService = soilAdvisoryService;
    }

    // ---------- WEATHER ENDPOINT WITH STRICT VALIDATION ----------
    @GetMapping("/weather")
    public ResponseEntity<?> getWeather(@RequestParam String location) {

        String trimmed = location == null ? "" : location.trim();

        // check against known valid locations (case insensitive)
        boolean valid = VALID_LOCATIONS.stream()
                .anyMatch(loc -> loc.equalsIgnoreCase(trimmed));

        if (!valid) {
            Map<String, String> errorBody = new HashMap<>();
            errorBody.put("error", "Please enter a valid location.");
            return ResponseEntity.badRequest().body(errorBody);
        }

        List<WeatherDay> forecast = weatherService.getMockForecast(trimmed);
        Map<String, Object> response = new HashMap<>();
        response.put("location", trimmed);
        response.put("forecast", forecast);

        return ResponseEntity.ok(response);
    }

    // ---------- SOIL ADVISORY ENDPOINT WITH CROP VALIDATION ----------
    @PostMapping("/soil-advice")
    public ResponseEntity<?> getSoilAdvice(@RequestBody SoilAdviceRequest request) {

        String crop = request.getCrop();
        // crop is optional, but if user sends something, it must be in our allowed list
        if (crop != null && !crop.isBlank()) {
            String trimmedCrop = crop.trim();

            boolean isValid = VALID_CROPS.stream()
                    .anyMatch(c -> c.equalsIgnoreCase(trimmedCrop));

            if (!isValid) {
                Map<String, String> errorBody = new HashMap<>();
                errorBody.put("error", "Please enter a valid crop.");
                return ResponseEntity.badRequest().body(errorBody);
            }
        }

        SoilAdvice advice = soilAdvisoryService.buildAdvice(
                request.getSoilType(),
                request.getMoisture(),
                request.getCrop(),
                request.getDaysSinceRain()
        );

        return ResponseEntity.ok(advice);
    }
}

package com.farm.advisory.service;

import com.farm.advisory.model.WeatherDay;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

@Service
public class WeatherService {

    public List<WeatherDay> getMockForecast(String location) {
        List<WeatherDay> days = new ArrayList<>();
        LocalDate today = LocalDate.now();
        int base = Math.abs(location.hashCode() % 10);
        Random random = new Random(location.hashCode());

        for (int i = 0; i < 5; i++) {
            LocalDate date = today.plusDays(i);
            double minTemp = 18 + base + i + random.nextDouble() * 2;
            double maxTemp = minTemp + 6 + random.nextDouble() * 3;
            int rainChance = 20 + random.nextInt(70);

            String condition;
            if (rainChance > 70) {
                condition = "Heavy rain possible";
            } else if (rainChance > 40) {
                condition = "Scattered showers";
            } else if (maxTemp > 32) {
                condition = "Hot and dry";
            } else {
                condition = "Partly cloudy";
            }

            days.add(new WeatherDay(
                    date.toString(),
                    Math.round(minTemp * 10.0) / 10.0,
                    Math.round(maxTemp * 10.0) / 10.0,
                    condition,
                    rainChance
            ));
        }
        return days;
    }
}

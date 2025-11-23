package com.Hospital.Management.System.controller;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import com.Hospital.Management.System.repository.AppointmentRepository;
@RestController
@RequestMapping("/api/ai")
@CrossOrigin(origins = "http://localhost:4200")
public class AIForecastController {

    @Autowired
    private AppointmentRepository appointmentRepo;

    @GetMapping("/forecast")
    public Map<String, Object> getForecast() {
        Map<String, Object> forecast = new HashMap<>();

        // Get appointment counts for last and current week
        LocalDate today = LocalDate.now();
        LocalDate startOfCurrentWeek = today.minusDays(today.getDayOfWeek().getValue() - 1);
        LocalDate startOfLastWeek = startOfCurrentWeek.minusWeeks(1);
        LocalDate endOfLastWeek = startOfCurrentWeek.minusDays(1);

        long lastWeekCount = appointmentRepo.countByDateBetween(startOfLastWeek, endOfLastWeek);
        long thisWeekCount = appointmentRepo.countByDateBetween(startOfCurrentWeek, today);

        // Basic AI logic: predict based on average change
        double trendPercent = 0;
        if (lastWeekCount > 0) {
            trendPercent = ((double) (thisWeekCount - lastWeekCount) / lastWeekCount) * 100;
        }

        // Simple naive prediction for next week
        long predicted = (long) (thisWeekCount * (1 + (trendPercent / 100)));

        forecast.put("total", predicted);
        forecast.put("trend", Math.round(trendPercent));

        return forecast;
    }
}
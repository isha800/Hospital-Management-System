package com.Hospital.Management.System.controller;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.Hospital.Management.System.service.DoctorAnalyticsService;
@RestController
@RequestMapping("/api/doctor")
@CrossOrigin(origins = "http://localhost:4200")
public class DoctorAnalyticsController {

    @Autowired
    private DoctorAnalyticsService doctorAnalyticsService;

    //  Get full analytics for dashboard charts
    @GetMapping("/analytics")
    public ResponseEntity<?> getDoctorAnalytics(@RequestParam String email) {
        Map<String, Object> analytics = doctorAnalyticsService.getDoctorAnalytics(email);
        return ResponseEntity.ok(analytics);
    }

    //  Get AI forecast (expected next-week appointments)
    @GetMapping("/forecast")
    public ResponseEntity<?> getDoctorForecast(@RequestParam String email) {
        Map<String, Object> forecast = doctorAnalyticsService.getAIForecast(email);
        return ResponseEntity.ok(forecast);
    }
}
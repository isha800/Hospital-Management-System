package com.Hospital.Management.System.controller;

import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.Hospital.Management.System.dto.DoctorStatsDTO;
import com.Hospital.Management.System.service.DoctorDashboardService;

@RestController
@RequestMapping("/api/doctor")
@CrossOrigin(origins = "http://localhost:4200") //  Allow Angular
public class DoctorDashboardController {

    @Autowired
    private DoctorDashboardService doctorDashboardService;

    //  GET /api/doctor/dashboard/{email}
    @GetMapping("/dashboard/{email}")
    public ResponseEntity<?> getDoctorDashboard(@PathVariable String email) {
        DoctorStatsDTO stats = doctorDashboardService.getDoctorStats(email);

        if (stats == null) {
            return ResponseEntity.status(404).body("Doctor not found for email: " + email);
        }

        return ResponseEntity.ok().body(Map.of("stats", stats));
    }
}
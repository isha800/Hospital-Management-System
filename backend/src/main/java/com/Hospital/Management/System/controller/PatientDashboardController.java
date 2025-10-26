package com.Hospital.Management.System.controller;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.Hospital.Management.System.dto.PatientDashboardResponse;
import com.Hospital.Management.System.service.PatientDashboardService;

@RestController
@RequestMapping("/api/patient")
@CrossOrigin(origins = "http://localhost:4200")
public class PatientDashboardController {

    @Autowired
    private PatientDashboardService dashboardService;

    @GetMapping("/summary/{email}")
    public ResponseEntity<PatientDashboardResponse> getDashboardSummary(@PathVariable String email) {
        PatientDashboardResponse response = dashboardService.getDashboardSummary(email);
        return ResponseEntity.ok(response);
    }
}

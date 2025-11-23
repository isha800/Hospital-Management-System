package com.Hospital.Management.System.controller;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.Hospital.Management.System.entity.Patient;
import com.Hospital.Management.System.entity.User;
import com.Hospital.Management.System.repository.PatientRepository;
import com.Hospital.Management.System.repository.UserRepository;


@RestController
@RequestMapping("/api/patients")
@CrossOrigin(origins = "http://localhost:4200")
public class PatientController {

    @Autowired
    private PatientRepository patientRepository;

    @Autowired
    private UserRepository userRepo; // FIXED

    // Fetch only patient names (for dropdowns, etc.)
    @GetMapping("/names")
    public List<String> getPatientNames() {
        return patientRepository.findAll()
                .stream()
                .map(Patient::getName)
                .collect(Collectors.toList());
    }
    //  Get all patients
    @GetMapping
    public List<Patient> getAllPatients() {
        return patientRepository.findAll();
    }

    // Create or Update patient by unique email
    @PostMapping
    public ResponseEntity<?> createPatient(@RequestBody Patient patient) {
        Optional<Patient> existingPatient = patientRepository.findByEmail(patient.getEmail());

        if (existingPatient.isPresent()) {
            // Update existing record
            Patient existing = existingPatient.get();
            existing.setName(patient.getName());
            existing.setAge(patient.getAge());
            existing.setGender(patient.getGender());
            existing.setContact(patient.getContact());
            existing.setEmail(patient.getEmail());
            existing.setDoctor(patient.getDoctor()); //  keep doctor linked

            Patient updated = patientRepository.save(existing);
            return ResponseEntity.ok(updated);

        } else {
            // Fetch existing User using email
            User user = userRepo.findByEmail(patient.getEmail())
                    .orElseThrow(() -> new RuntimeException("User not found for email: " + patient.getEmail()));

            // Link the User object to this Patient
            patient.setUser(user);

            // (Optional) link a doctor if coming from frontend
            if (patient.getDoctor() != null) {
                patient.setDoctor(patient.getDoctor());
            }

            // Save patient safely
            Patient saved = patientRepository.save(patient);
            return ResponseEntity.ok(saved);
        }
    }

    // Update patient by ID
    @PutMapping("/{id}")
    public ResponseEntity<?> updatePatient(@PathVariable Long id, @RequestBody Patient patientDetails) {
        Patient patient = patientRepository.findById(id).orElseThrow(() -> 
            new RuntimeException("Patient not found with id " + id)
        );

        patient.setName(patientDetails.getName());
        patient.setAge(patientDetails.getAge());
        patient.setGender(patientDetails.getGender());
        patient.setContact(patientDetails.getContact());

        //  Add this line to update email too
        patient.setEmail(patientDetails.getEmail());

        Patient updated = patientRepository.save(patient);
        return ResponseEntity.ok(updated);
    }

    // Delete patient
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deletePatient(@PathVariable Long id) {
        if (!patientRepository.existsById(id)) {
            return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(Map.of("message", "Patient not found"));
        }

        patientRepository.deleteById(id);
        return ResponseEntity.ok(Map.of("message", "Patient deleted successfully"));
    }
}
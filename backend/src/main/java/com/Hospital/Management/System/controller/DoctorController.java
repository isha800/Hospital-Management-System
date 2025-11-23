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
import com.Hospital.Management.System.entity.MedDoctor;
import com.Hospital.Management.System.entity.User;
import com.Hospital.Management.System.repository.DoctorRepository;
import com.Hospital.Management.System.repository.UserRepository;
@CrossOrigin(origins = "http://localhost:4200")
@RestController
@RequestMapping("/api/doctors")
public class DoctorController {

    @Autowired
    private DoctorRepository doctorRepo;

    @Autowired
    private UserRepository userRepo;
    @GetMapping("/names")
    public List<Object> getDoctorNames() {
        return doctorRepo.findAll()
                .stream()
                .map(doctor -> Map.of(
                        "id", doctor.getId(),
                        "name", doctor.getName(),
                        "email", doctor.getEmail()))
                .collect(Collectors.toList());
    }
    @GetMapping
    public List<MedDoctor> getAllDoctors() {
        return doctorRepo.findAll();
    }
    @PostMapping
    public ResponseEntity<?> addDoctor(@RequestBody MedDoctor doctor) {
        try {
            //  Check user field
            if (doctor.getUser() == null || doctor.getUser().getEmail() == null) {
                return ResponseEntity.badRequest()
                        .body(Map.of("message", "User information is required for doctor."));
            }

            //  Find existing user by email
            Optional<User> userOpt = userRepo.findByEmail(doctor.getUser().getEmail());
            if (userOpt.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(Map.of("message", "User not found for this doctor."));
            }

            //  Link user with doctor
            doctor.setUser(userOpt.get());

            MedDoctor savedDoctor = doctorRepo.save(doctor);
            return ResponseEntity.ok(savedDoctor);

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("message", "Error creating doctor: " + e.getMessage()));
        }
    }
    @PutMapping("/{id}")
    public ResponseEntity<?> updateDoctor(@PathVariable Long id, @RequestBody MedDoctor doctor) {
        try {
            MedDoctor existing = doctorRepo.findById(id)
                    .orElseThrow(() -> new RuntimeException("Doctor not found with ID: " + id));

            //  Update all editable fields
            existing.setName(doctor.getName());
            existing.setSpecialization(doctor.getSpecialization());
            existing.setEmail(doctor.getEmail());
            existing.setContact(doctor.getContact()); 

            //  Update linked user if provided
            if (doctor.getUser() != null && doctor.getUser().getEmail() != null) {
                Optional<User> userOpt = userRepo.findByEmail(doctor.getUser().getEmail());
                userOpt.ifPresent(existing::setUser);
            }

            MedDoctor updated = doctorRepo.save(existing);
            return ResponseEntity.ok(updated);

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("message", "Error updating doctor: " + e.getMessage()));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteDoctor(@PathVariable Long id) {
        try {
            doctorRepo.deleteById(id);
            return ResponseEntity.ok(Map.of("message", "Doctor deleted successfully."));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("message", "Error deleting doctor: " + e.getMessage()));
        }
    }
    @GetMapping("/{id}")
    public ResponseEntity<?> getDoctorById(@PathVariable Long id) {
        try {
            MedDoctor doctor = doctorRepo.findById(id)
                    .orElseThrow(() -> new RuntimeException("Doctor not found with ID: " + id));
            return ResponseEntity.ok(doctor);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("message", e.getMessage()));
        }
    }
}
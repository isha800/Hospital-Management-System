package com.Hospital.Management.System.controller;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.Hospital.Management.System.entity.Appointment;
import com.Hospital.Management.System.entity.MedDoctor;
import com.Hospital.Management.System.entity.Notification;
import com.Hospital.Management.System.repository.AppointmentRepository;
import com.Hospital.Management.System.repository.DoctorRepository;
import com.Hospital.Management.System.repository.NotificationRepository;
import com.Hospital.Management.System.repository.PatientRepository;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/appointments")
@CrossOrigin(origins = "http://localhost:4200")
public class AppointmentController {

    @Autowired
    private AppointmentRepository appointmentRepo;

    @Autowired
    private NotificationRepository notificationRepo;
    @Autowired
    private DoctorRepository medDoctorRepo;
    @Autowired
    private PatientRepository patientRepo;
    
    @PostMapping
    public ResponseEntity<?> createAppointment(@RequestBody Appointment appt) {
        try {
            // Lookup doctor by email to ensure correct doctor name is stored
        	if (appt.getDoctorEmail() != null) {
        	    System.out.println(" Looking up doctor for email: " + appt.getDoctorEmail());
        	    MedDoctor doctor = medDoctorRepo.findByEmail(appt.getDoctorEmail())
        	            .orElse(null);

        	    if (doctor != null) {
        	        System.out.println("✅ Doctor found: " + doctor.getName() + " (ID: " + doctor.getId() + ")");
        	        appt.setDoctorId(doctor.getId());
        	        appt.setDoctorName(doctor.getName());
        	    } else {
        	        System.out.println(" No doctor found for email: " + appt.getDoctorEmail());
        	    }
        	}


            // Set default status and createdBy
            appt.setStatus("PENDING");
            appt.setCreatedBy("PATIENT");

            // Save appointment first
            Appointment savedAppt = appointmentRepo.save(appt);

            //  Send Notification (after saving)
            Notification note = new Notification(
                    appt.getDoctorEmail(),
                    "DOCTOR",
                    " New appointment request from " + appt.getPatientEmail() +
                            " for " + appt.getDate() + " at " + appt.getTime()
            );
            notificationRepo.save(note);

            // Return the saved appointment as JSON
            return ResponseEntity.ok(savedAppt);

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError()
                    .body(Map.of(
                            "message", "Error booking appointment",
                            "error", e.getMessage()
                    ));
        }
    }

    //  Get all appointments (Admin or Doctor)
    @GetMapping
    public List<Appointment> getAll() {
        return appointmentRepo.findAll();
    }

    // Add new appointment (Patient request)
    @PostMapping("/admin/add")
    public Appointment adminAddAppointment(@RequestBody Appointment appointment) {
        appointment.setStatus("APPROVED"); // Admin-created appointments are directly approved
        appointment.setCreatedBy("ADMIN"); // Track who created this
        return appointmentRepo.save(appointment);
    }

    //  Update existing appointment (Admin/Doctor Edit)
    @PutMapping("/{id}")
    public ResponseEntity<Appointment> updateAppointment(@PathVariable Long id, @RequestBody Appointment updated) {
        return appointmentRepo.findById(id).map(existing -> {
            existing.setPatientName(updated.getPatientName());
            existing.setDoctorName(updated.getDoctorName());
            existing.setDate(updated.getDate());
            existing.setTime(updated.getTime());
            existing.setStatus(updated.getStatus());
            return ResponseEntity.ok(appointmentRepo.save(existing));
        }).orElse(ResponseEntity.notFound().build());
    }

    // Delete appointment (Admin)
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAppointment(@PathVariable Long id) {
        if (!appointmentRepo.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        appointmentRepo.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{id}/approve")
    public ResponseEntity<?> approveAppointment(
            @PathVariable Long id,
            @RequestBody Map<String, Object> payload) {
        try {
            System.out.println(" Approve API called for appointment ID: " + id);
            System.out.println("Payload received: " + payload);

            // Find appointment
            Appointment appt = appointmentRepo.findById(id)
                    .orElseThrow(() -> new RuntimeException("Appointment not found"));

            // Extract and validate fields
            Object doctorIdObj = payload.get("doctorId");
            Object dateObj = payload.get("appointmentDate");
            Object timeObj = payload.get("appointmentTime");

            if (doctorIdObj == null || dateObj == null || timeObj == null) {
                throw new IllegalArgumentException("Missing required fields in payload");
            }

            Long doctorId = Long.parseLong(doctorIdObj.toString());
            LocalDate appointmentDate = LocalDate.parse(dateObj.toString());
            LocalTime appointmentTime = LocalTime.parse(timeObj.toString());

            //  Fetch doctor safely
            MedDoctor selectedDoctor = medDoctorRepo.findById(doctorId)
                    .orElseThrow(() -> new RuntimeException("Doctor not found with ID: " + doctorId));

            //  Update appointment details
            appt.setStatus("APPROVED");
            appt.setDoctorId(doctorId);
            appt.setDoctorName(selectedDoctor.getName());
            appt.setDate(appointmentDate);
            appt.setTime(appointmentTime);
            appt.setApprovedBy("ADMIN");

            Appointment savedAppt = appointmentRepo.save(appt);

            // Assign doctor to the patient (so dashboard shows doctor info)
            if (appt.getPatientEmail() != null && appt.getDoctorId() != null) {
                com.Hospital.Management.System.entity.Patient patient =
                        patientRepo.findByEmail(appt.getPatientEmail()).orElse(null);

                if (patient != null) {
                    //  Use selectedDoctor instead of redefining
                    patient.setDoctor(selectedDoctor);
                    patientRepo.save(patient);
                    System.out.println("Doctor assigned to patient: " + patient.getEmail());
                } else {
                    System.out.println(" Patient record not found for email: " + appt.getPatientEmail());
                }
            }

            // Create and send notification
            Notification note = new Notification(
                    appt.getPatientEmail(),
                    "PATIENT",
                    "Your appointment with Dr. " + selectedDoctor.getName() +
                            " on " + appointmentDate + " at " + appointmentTime + " has been approved."
            );
            notificationRepo.save(note);

            //  Return response
            return ResponseEntity.ok(Map.of(
                    "message", "Appointment approved successfully!",
                    "appointment", savedAppt
            ));

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError().body(Map.of(
                    "message", "Error approving appointment",
                    "error", e.getMessage()
            ));
        }
    } 
    //  Decline appointment (Admin)
    @PutMapping("/{id}/decline")
    public ResponseEntity<Appointment> declineAppointment(
            @PathVariable Long id,
            @RequestBody Map<String, String> body) {

        //  Find appointment or throw error if not found
        Appointment appt = appointmentRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Appointment not found"));

        //  Extract reason from request body safely
        String reason = body.getOrDefault("reason", "Not specified");

        //  Update appointment status and reason
        appt.setStatus("DECLINED");
        appt.setDeclineReason(reason);  // <-- Only if you have this field in entity

        //  Save updated appointment
        Appointment savedAppt = appointmentRepo.save(appt);

        

        // Notify patient
        Notification note = new Notification(
                appt.getPatientEmail(),
                appt.getDoctorEmail() != null ? "DOCTOR" : "ADMIN",
                " Your appointment request has been declined. Reason: " + reason
        );
        notificationRepo.save(note);

        return ResponseEntity.ok(savedAppt);
    }

    //  Get all appointments by patient email (Patient Dashboard)
    @GetMapping("/patient/{email}")
    public List<Appointment> getAppointmentsByPatient(@PathVariable String email) {
        return appointmentRepo.findByPatientEmail(email);
    }

    //  Get upcoming (next) appointment for patient
    @GetMapping("/upcoming/{email}")
    public ResponseEntity<Appointment> getUpcoming(@PathVariable String email) {
        Appointment next = appointmentRepo.findFirstByPatientEmailAndStatusAndDateAfterOrderByDateAsc(
                email, "APPROVED", LocalDate.now()
        );
        return next != null ? ResponseEntity.ok(next) : ResponseEntity.noContent().build();
    }

    //  Get appointment count for patient dashboard
    @GetMapping("/count/{email}")
    public long getCount(@PathVariable String email) {
        return appointmentRepo.countByPatientEmail(email);
    }
    @PutMapping("/{id}/complete")
    public ResponseEntity<?> markAppointmentAsCompleted(@PathVariable Long id) {
        Appointment appt = appointmentRepo.findById(id).orElse(null);
        if (appt == null) {
            return ResponseEntity.status(404).body("Appointment not found with id: " + id);
        }

        appt.setStatus("COMPLETED");
        appointmentRepo.save(appt);
        return ResponseEntity.ok("Appointment marked as completed");
    }
    @GetMapping("/next-appointment/{doctorEmail}")
    public ResponseEntity<?> getNextAppointment(@PathVariable String doctorEmail) {
        try {
            LocalDate today = LocalDate.now();
            LocalTime now = LocalTime.now();

            // Step 1: Try to find any appointment scheduled later today
            Optional<Appointment> nextToday = appointmentRepo
                    .findAll()
                    .stream()
                    .filter(a -> a.getDoctorEmail().equalsIgnoreCase(doctorEmail))
                    .filter(a -> a.getStatus().equalsIgnoreCase("APPROVED"))
                    .filter(a -> a.getDate().isAfter(today) ||
                            (a.getDate().isEqual(today) && a.getTime().isAfter(now)))
                    .sorted((a, b) -> {
                        int dateCompare = a.getDate().compareTo(b.getDate());
                        return (dateCompare == 0)
                                ? a.getTime().compareTo(b.getTime())
                                : dateCompare;
                    })
                    .findFirst();

            if (nextToday.isPresent()) {
                return ResponseEntity.ok(nextToday.get());
            } else {
                return ResponseEntity.ok().body(null); // No upcoming appointment found
            }

        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body("Error fetching upcoming appointment: " + e.getMessage());
        }
    }
}


   



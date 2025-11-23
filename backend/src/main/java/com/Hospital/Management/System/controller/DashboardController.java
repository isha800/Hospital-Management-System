package com.Hospital.Management.System.controller;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.Hospital.Management.System.entity.Appointment;
import com.Hospital.Management.System.entity.Notification;
import com.Hospital.Management.System.repository.AppointmentRepository;
import com.Hospital.Management.System.repository.DoctorRepository;
import com.Hospital.Management.System.repository.DonorRepository;
import com.Hospital.Management.System.repository.NotificationRepository;
import com.Hospital.Management.System.repository.PatientRepository;

@CrossOrigin(origins = "http://localhost:4200")
@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

	 @Autowired 
	    private DoctorRepository doctorRepo;

	    @Autowired 
	    private PatientRepository patientRepo;

	    @Autowired 
	    private AppointmentRepository appointmentRepo;

	    @Autowired(required = false)
	    private DonorRepository donorRepo; //  Added for blood don

	    @Autowired(required = false)
	    private NotificationRepository notificationRepo; // Added for notifications


	    //  Get total counts (Doctors, Patients, Appointments, Don)
	    @GetMapping("/counts")
	    public Map<String, Long> getDashboardCounts() {
	        Map<String, Long> counts = new HashMap<>();
	        counts.put("doctors", doctorRepo.count());
	        counts.put("patients", patientRepo.count());
	        counts.put("appointments", appointmentRepo.count());

	        // Check don re if exists
	        if (donorRepo != null) {
	            counts.put("donors", donorRepo.count());
	        } else {
	            counts.put("donors", 0L);
	        }

	        return counts;
	    }


	    // Get only doctor count (backward compatibility)
	    @GetMapping("/doctors/count")
	    public long getDoctorCount() {
	        return doctorRepo.count();
	    }

	    //  Get only patient count
	    @GetMapping("/patients/count")
	    public long getPatientCount() {
	        return patientRepo.count();
	    }

	    // Get only appointment count
	    @GetMapping("/appointments/count")
	    public long getAppointmentCount() {
	        return appointmentRepo.count();
	    }

	    //  Get only donor count (new)
	    @GetMapping("/donors/count")
	    public long getDonorCount() {
	        if (donorRepo != null) {
	            return donorRepo.count();
	        }
	        return 0L;
	    }

	    //  Get upcoming appointments (next 5)
	    @GetMapping("/upcoming")
	    public List<Appointment> getUpcomingAppointments() {
	        LocalDate today = LocalDate.now();
	        return appointmentRepo.findTop5ByDateAfterOrderByDateAsc(today);
	    }

	    // Get latest notifications (for Admin)
	    @GetMapping("/notifications")
	    public List<Notification> getLatestNotifications() {
	        if (notificationRepo != null) {
	            return notificationRepo.findTop5ByTargetRoleOrderByCreatedAtDesc("ADMIN");
	        }
	        return List.of();
	    }
	    
	}


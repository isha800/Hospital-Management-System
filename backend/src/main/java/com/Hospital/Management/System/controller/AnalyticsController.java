package com.Hospital.Management.System.controller;
import java.time.LocalDate;
import java.util.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import com.Hospital.Management.System.entity.Appointment;
import com.Hospital.Management.System.repository.AppointmentRepository;
import com.Hospital.Management.System.repository.DoctorRepository;
import com.Hospital.Management.System.repository.DonorRepository;
import com.Hospital.Management.System.repository.PatientRepository;
@RestController
@RequestMapping("/api/analytics")
@CrossOrigin(origins = "http://localhost:4200")
public class AnalyticsController {

	  @Autowired
	    private AppointmentRepository appointmentRepo;

	    @Autowired
	    private DoctorRepository doctorRepo;

	    @Autowired
	    private PatientRepository patientRepo;

	    @Autowired(required = false)
	    private DonorRepository donorRepo;

	    // ADMIN DASHBOARD ANALYTICS 
	    @GetMapping
	    public Map<String, Object> getAdminAnalytics() {
	        Map<String, Object> analytics = new HashMap<>();

	        //  Doctors vs Patients (Pie Chart) 
	        long doctorCount = doctorRepo.count();
	        long patientCount = patientRepo.count();
	        Map<String, Long> userDistribution = Map.of(
	                "doctors", doctorCount,
	                "patients", patientCount
	        );
	        analytics.put("userDistribution", userDistribution);

	        // Appointments Per Day (Bar Chart) 
	        LocalDate today = LocalDate.now();
	        LocalDate weekAgo = today.minusDays(6);
	        List<Appointment> lastWeekAppointments = appointmentRepo.findByDateBetween(weekAgo, today);

	        Map<String, Long> appointmentsPerDay = new LinkedHashMap<>();
	        for (LocalDate date = weekAgo; !date.isAfter(today); date = date.plusDays(1)) {
	            LocalDate currentDate = date;
	            long count = lastWeekAppointments.stream()
	                    .filter(appt -> appt.getDate().equals(currentDate))
	                    .count();
	            appointmentsPerDay.put(currentDate.getDayOfWeek().toString().substring(0, 3), count);
	        }
	        analytics.put("appointmentsPerDay", appointmentsPerDay);

	        // Weekly Appointment Trends (Line Chart) 
	        Map<String, Long> weeklyAppointments = new LinkedHashMap<>();
	        for (int i = 0; i < 4; i++) {
	            LocalDate startOfWeek = today.minusWeeks(3 - i).with(java.time.DayOfWeek.MONDAY);
	            LocalDate endOfWeek = startOfWeek.plusDays(6);
	            long count = appointmentRepo.findByDateBetween(startOfWeek, endOfWeek).size();
	            weeklyAppointments.put("Week " + (i + 1), count);
	        }
	        analytics.put("weeklyAppointments", weeklyAppointments);

	        //  Totals (for summary cards) 
	        Map<String, Long> totals = new HashMap<>();
	        totals.put("doctors", doctorCount);
	        totals.put("patients", patientCount);
	        totals.put("appointments", appointmentRepo.count());
	        totals.put("donors", donorRepo != null ? donorRepo.count() : 0L);
	        analytics.put("totals", totals);

	        return analytics;
	    }
	}
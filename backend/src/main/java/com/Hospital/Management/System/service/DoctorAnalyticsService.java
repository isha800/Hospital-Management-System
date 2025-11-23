package com.Hospital.Management.System.service;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.time.Month;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

import com.Hospital.Management.System.entity.Appointment;
import com.Hospital.Management.System.entity.MedDoctor;
import com.Hospital.Management.System.repository.AppointmentRepository;
import com.Hospital.Management.System.repository.DoctorRepository;


@Service
public class DoctorAnalyticsService {

    @Autowired
    private DoctorRepository doctorRepo;

    @Autowired
    private AppointmentRepository appointmentRepo;

   
    /**
     *  Get analytics data for a specific doctor
     */
    public Map<String, Object> getDoctorAnalytics(String email) {
        Map<String, Object> analytics = new LinkedHashMap<>();

        MedDoctor doctor = doctorRepo.findByEmail(email).orElse(null);
        if (doctor == null) {
            analytics.put("error", "Doctor not found");
            return analytics;
        }

        Long doctorId = doctor.getId();
        LocalDate today = LocalDate.now();
        LocalDate weekAgo = today.minusDays(6);
        List<Appointment> lastWeekAppointments = appointmentRepo.findByDateBetween(weekAgo, today);

        Map<String, Long> weeklyTrends = new LinkedHashMap<>();
        for (LocalDate date = weekAgo; !date.isAfter(today); date = date.plusDays(1)) {
            final LocalDate currentDate = date;
            long count = lastWeekAppointments.stream()
                    .filter(a -> a.getDoctorId().equals(doctorId))
                    .filter(a -> a.getDate().equals(currentDate))
                    .count();
            weeklyTrends.put(currentDate.getDayOfWeek().toString().substring(0, 3), count);
        }
        analytics.put("weeklyAppointments", weeklyTrends);
        long completedCount = appointmentRepo.countByDoctorIdAndStatus(doctorId, "Completed");
        long pendingCount = appointmentRepo.countByDoctorIdAndStatus(doctorId, "Pending");

        Map<String, Long> statusDistribution = new LinkedHashMap<>();
        statusDistribution.put("completed", completedCount);
        statusDistribution.put("pending", pendingCount);
        analytics.put("statusDistribution", statusDistribution);

        Map<String, Long> patientGrowth = new LinkedHashMap<>();
        for (int i = 1; i <= 6; i++) {
            Month month = today.minusMonths(6 - i).getMonth();
            long count = appointmentRepo.countUniquePatientsByDoctorAndMonth(doctorId, month.getValue());
            patientGrowth.put(month.toString().substring(0, 3), count);
        }
        analytics.put("patientGrowth", patientGrowth);

        return analytics;
    }

    public Map<String, Object> getAIForecast(String email) {
        MedDoctor doctor = doctorRepo.findByEmail(email).orElse(null);
        if (doctor == null) return Map.of("error", "Doctor not found");

        Long doctorId = doctor.getId();

        LocalDate today = LocalDate.now();
        LocalDate weekAgo = today.minusDays(7);

        long lastWeekCount = appointmentRepo.findByDoctorIdAndDateBetween(doctorId, weekAgo, today).size();

        // Mock AI Logic: trend ±10%
        int trend = new Random().nextInt(21) - 10; // -10% to +10%
        long predicted = Math.round(lastWeekCount * (1 + (trend / 100.0)));

        return Map.of(
                "total", predicted,
                "trend", trend
        );
    }
}
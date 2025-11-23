package com.Hospital.Management.System.service;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.util.*;

import com.Hospital.Management.System.entity.Appointment;
import com.Hospital.Management.System.repository.AppointmentRepository;
import com.Hospital.Management.System.repository.DoctorRepository;
import com.Hospital.Management.System.repository.DonorRepository;
import com.Hospital.Management.System.repository.PatientRepository;

@Service
public class AdminAnalyticsService {

    @Autowired
    private AppointmentRepository appointmentRepo;

    @Autowired
    private DoctorRepository doctorRepo;

    @Autowired
    private PatientRepository patientRepo;

    @Autowired(required = false)
    private DonorRepository donorRepo;
    public Map<String, Object> getAdminAnalytics() {
        Map<String, Object> analytics = new LinkedHashMap<>();
        long doctorCount = doctorRepo.count();
        long patientCount = patientRepo.count();
        Map<String, Long> userDistribution = new LinkedHashMap<>();
        userDistribution.put("Doctors", doctorCount);
        userDistribution.put("Patients", patientCount);
        analytics.put("userDistribution", userDistribution);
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
        Map<String, Long> weeklyAppointments = new LinkedHashMap<>();
        for (int i = 0; i < 4; i++) {
            LocalDate startOfWeek = today.minusWeeks(3 - i).with(java.time.DayOfWeek.MONDAY);
            LocalDate endOfWeek = startOfWeek.plusDays(6);
            long count = appointmentRepo.countByDateBetween(startOfWeek, endOfWeek);
            weeklyAppointments.put("Week " + (i + 1), count);
        }
        analytics.put("weeklyAppointments", weeklyAppointments);
        Map<String, Long> totals = new LinkedHashMap<>();
        totals.put("totalDoctors", doctorCount);
        totals.put("totalPatients", patientCount);
        totals.put("totalAppointments", appointmentRepo.count());
        totals.put("totalDonors", donorRepo != null ? donorRepo.count() : 0L);
        analytics.put("totals", totals);

        return analytics;
    }
}

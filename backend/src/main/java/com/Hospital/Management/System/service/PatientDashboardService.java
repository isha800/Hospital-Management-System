package com.Hospital.Management.System.service;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.Hospital.Management.System.dto.PatientDashboardResponse;
import com.Hospital.Management.System.entity.Appointment;
import com.Hospital.Management.System.entity.Notification;
import com.Hospital.Management.System.entity.User;
import com.Hospital.Management.System.repository.AppointmentRepository;
import com.Hospital.Management.System.repository.NotificationRepository;
import com.Hospital.Management.System.repository.UserRepository;

import java.util.*;

@Service
public class PatientDashboardService {

    @Autowired
    private UserRepository userRepo;

    @Autowired
    private AppointmentRepository appointmentRepo;

    @Autowired
    private NotificationRepository notificationRepo;

    public PatientDashboardResponse getDashboardSummary(String email) {
        PatientDashboardResponse response = new PatientDashboardResponse();

        //  Step 1: Find patient safely
        Optional<User> patientOpt = userRepo.findByEmail(email);
        if (patientOpt.isEmpty()) {
            // Return empty summary instead of exception
            response.setNextAppointment(null);
            response.setAssignedDoctor(null);
            response.setTotalAppointments(0);
            response.setNotifications(Collections.emptyList());
            response.setUnreadCount(0);
            return response;
        }

        User patient = patientOpt.get();

        // Step 2: All appointments of this patient
        List<Appointment> appointments = appointmentRepo.findByPatientEmail(patient.getEmail());
        response.setTotalAppointments(appointments.size());

        // Step 3: Find next upcoming appointment
        Appointment nextAppointment = appointments.stream()
                .filter(a -> a.getDate() != null && a.getDate().isAfter(java.time.LocalDate.now()))
                .sorted(Comparator.comparing(Appointment::getDate))
                .findFirst()
                .orElse(null);

        if (nextAppointment != null) {
            response.setNextAppointment(Map.of(
                    "doctorName", Optional.ofNullable(nextAppointment.getDoctorName()).orElse("Not Assigned"),
                    "date", nextAppointment.getDate().toString(),
                    "time", nextAppointment.getTime() != null ? nextAppointment.getTime().toString() : "N/A"
            ));
        } else {
            response.setNextAppointment(null);
        }

        //  Step 4: Assigned doctor (if exists)
        if (patient.getPatientProfile() != null && patient.getPatientProfile().getDoctor() != null) {
            var assignedDoctor = patient.getPatientProfile().getDoctor();
            response.setAssignedDoctor(Map.of(
                    "name", assignedDoctor.getName(),
                    "specialization", assignedDoctor.getSpecialization()
            ));
        } else {
            response.setAssignedDoctor(null);
        }

        // Step 5: Notifications (latest 5)
        List<Notification> notifications = notificationRepo.findByTargetEmailOrderByCreatedAtDesc(email);
        List<Map<String, Object>> notifList = new ArrayList<>();

        for (Notification n : notifications) {
            notifList.add(Map.of(
                    "id", n.getId(),
                    "message", n.getMessage(),
                    "readFlag", n.isReadFlag(),
                    "createdAt", n.getCreatedAt()
            ));
        }

        response.setNotifications(notifList);
        response.setUnreadCount((int) notifications.stream().filter(n -> !n.isReadFlag()).count());

        return response;
    }
    
}
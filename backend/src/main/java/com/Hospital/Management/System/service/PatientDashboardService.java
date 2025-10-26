package com.Hospital.Management.System.service;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.Hospital.Management.System.dto.PatientDashboardResponse;
import com.Hospital.Management.System.entity.Appointment;
import com.Hospital.Management.System.entity.MedDoctor;
import com.Hospital.Management.System.entity.Notification;
import com.Hospital.Management.System.entity.User;
import com.Hospital.Management.System.repository.AppointmentRepository;
import com.Hospital.Management.System.repository.DoctorRepository;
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
    private DoctorRepository doctorRepo;
    @Autowired
    private NotificationRepository notificationRepo;

    public PatientDashboardResponse getDashboardSummary(String email) {
        // ✅ Find patient by email
        User patient = userRepo.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Patient not found"));

        // ✅ All appointments of this patient
        List<Appointment> appointments = appointmentRepo.findByPatientId(patient.getId());

        // ✅ Next upcoming appointment
        Appointment nextAppointment = appointments.stream()
                .filter(a -> a.getDate().isAfter(java.time.LocalDate.now()))
                .sorted(Comparator.comparing(Appointment::getDate))
                .findFirst()
                .orElse(null);

        // ✅ Assigned doctor
        MedDoctor assignedDoctor = null;
        if (patient.getDoctorId() != null) {
            assignedDoctor = doctorRepo.findById(patient.getDoctorId()).orElse(null);
        }

        // ✅ Latest 5 notifications
        List<Notification> notifications = notificationRepo.findTop5ByTargetEmailOrderByDateDesc(email);

        // ✅ Prepare response
        PatientDashboardResponse response = new PatientDashboardResponse();

        if (nextAppointment != null) {
            response.setNextAppointment(Map.of(
                    "doctorName", nextAppointment.getDoctorName(),
                    "date", nextAppointment.getDate().toString(),
                    "time", nextAppointment.getTime()
            ));
        } else {
            response.setNextAppointment(null);
        }

        response.setTotalAppointments(appointments.size());

        if (assignedDoctor != null) {
            response.setAssignedDoctor(Map.of(
                    "name", assignedDoctor.getName(),
                    "specialization", assignedDoctor.getSpecialization()
            ));
        } else {
            response.setAssignedDoctor(null);
        }

        List<Map<String, String>> notifList = new ArrayList<>();
        for (Notification n : notifications) {
            notifList.add(Map.of("message", n.getMessage()));
        }
        response.setNotifications(notifList);

        return response;
    }
}
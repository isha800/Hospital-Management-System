package com.Hospital.Management.System.service;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.Hospital.Management.System.dto.DoctorStatsDTO;
import com.Hospital.Management.System.entity.MedDoctor;
import com.Hospital.Management.System.repository.DoctorRepository;
import com.Hospital.Management.System.repository.PatientRepository;
import com.Hospital.Management.System.repository.AppointmentRepository;

import java.time.LocalDate;
@Service
public class DoctorDashboardService {

    @Autowired
    private DoctorRepository doctorRepo;

    @Autowired
    private AppointmentRepository appointmentRepo;

    @Autowired
    private PatientRepository patientRepo;

    public DoctorStatsDTO getDoctorStats(String email) {
        // Find doctor by email
        MedDoctor doctor = doctorRepo.findByEmail(email).orElse(null);
        if (doctor == null) {
            return null;
        }

        Long doctorId = doctor.getId();

        //  Build dashboard stats
        DoctorStatsDTO stats = new DoctorStatsDTO();
        stats.setTotalPatients(patientRepo.countByDoctorId(doctorId));
        stats.setTodayAppointments(appointmentRepo.countByDoctorIdAndDate(doctorId, LocalDate.now()));
        stats.setCompletedAppointments(appointmentRepo.countByDoctorIdAndStatus(doctorId, "COMPLETED"));
        stats.setPendingPrescriptions(appointmentRepo.countByDoctorIdAndStatus(doctorId, "PENDING"));

        return stats;
    }
}

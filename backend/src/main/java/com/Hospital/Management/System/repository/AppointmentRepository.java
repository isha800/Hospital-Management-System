package com.Hospital.Management.System.repository;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

import com.Hospital.Management.System.entity.Appointment;
public interface AppointmentRepository extends JpaRepository<Appointment, Integer> {
    // Get appointments after today's date, sorted ascending
    List<Appointment> findByDateAfterOrderByDateAsc(LocalDate date);
    List<Appointment> findByDateBetween(LocalDate startDate, LocalDate endDate);
    List<Appointment> findTop5ByDateAfterOrderByDateAsc(LocalDate date);
    List<Appointment> findByPatientId(Long patientId);
}
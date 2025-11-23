package com.Hospital.Management.System.repository;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.Hospital.Management.System.entity.Patient;
public interface PatientRepository extends JpaRepository<Patient, Long>{
	  // Find patient by email
    Optional<Patient> findByEmail(String email);

    //  Count total patients assigned to a specific doctor
    long countByDoctorId(Long doctorId);

    //  Get all patients assigned to a specific doctor
    List<Patient> findByDoctorId(Long doctorId);

    //  Count patients registered for a doctor during a given month
    @Query("SELECT COUNT(p) FROM Patient p WHERE p.doctor.id = :doctorId AND MONTH(p.registrationDate) = :month")
    long countByDoctorIdAndMonth(@Param("doctorId") Long doctorId, @Param("month") int month);
}

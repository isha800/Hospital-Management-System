package com.Hospital.Management.System.repository;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.Hospital.Management.System.entity.Prescription;
public interface PrescriptionRepository extends JpaRepository<Prescription, Long> {
	//  Count prescriptions by doctor and status (Pending / Completed)
    long countByDoctorIdAndStatus(Long doctorId, String status);
    
	   //  Fetch all prescriptions for a specific doctor
	    List<Prescription> findByDoctorId(Long doctorId);

	    //  Fetch prescriptions by patient name (for doctor search)
	    List<Prescription> findByPatientNameContainingIgnoreCase(String patientName);

	    //  Fetch prescriptions issued between 2 dates (for reports)
	    List<Prescription> findByDateIssuedBetween(LocalDate startDate, LocalDate endDate);

	    //  Fetch prescriptions for a specific patient under a specific doctor
	    List<Prescription> findByDoctorIdAndPatientId(Long doctorId, Long patientId);
}

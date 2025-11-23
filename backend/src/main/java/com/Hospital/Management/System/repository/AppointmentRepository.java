package com.Hospital.Management.System.repository;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.Hospital.Management.System.entity.Appointment;
public interface AppointmentRepository extends JpaRepository<Appointment, Long> {
	 
    // Get upcoming appointments after current date 
    List<Appointment> findByDateAfterOrderByDateAsc(LocalDate date);

    /**  Get appointments between 2 dates */
    List<Appointment> findByDateBetween(LocalDate startDate, LocalDate endDate);

    /**  Get top 5 upcoming appointments */
    List<Appointment> findTop5ByDateAfterOrderByDateAsc(LocalDate date);

    /** Find appointments by patient email */
    List<Appointment> findByPatientEmail(String email);

    /** Count total appointments for a patient */
    long countByPatientEmail(String email);

    /**  Find next upcoming approved appointment for patient */
    Appointment findFirstByPatientEmailAndStatusAndDateAfterOrderByDateAsc(
            String email, String status, LocalDate date);

    /** Get appointments by status (PENDING/APPROVED/DECLINED) */
    List<Appointment> findByStatus(String status);



    //  DOCTOR-RELATED QUERIES

    /**  Count total appointments for a doctor */
    long countByDoctorId(Long doctorId);

    /**  Count doctor’s appointments by date */
    long countByDoctorIdAndDate(Long doctorId, LocalDate date);

    /**  Count doctor’s appointments by status */
    long countByDoctorIdAndStatus(Long doctorId, String status);

    /**  Find doctor’s next approved upcoming appointment */
    Optional<Appointment> findFirstByDoctorEmailAndDateGreaterThanEqualAndStatusOrderByDateAscTimeAsc(
            String doctorEmail, LocalDate currentDate, String status);

    /**  Fetch doctor’s appointments between dates (for weekly analytics) */
    List<Appointment> findByDoctorIdAndDateBetween(Long doctorId, LocalDate startDate, LocalDate endDate);



    // GLOBAL ANALYTICS QUERIES 

    /**  Count appointments by exact date */
    @Query("SELECT COUNT(a) FROM Appointment a WHERE a.date = :date")
    Long countByDate(LocalDate date);

    /**  Count appointments between two dates (for trends) */
    @Query("""
    		  SELECT COUNT(DISTINCT a.patientEmail)
    		  FROM Appointment a
    		  WHERE a.doctorId = :doctorId AND FUNCTION('MONTH', a.date) = :month
    		""")
    		long countUniquePatientsByDoctorAndMonth(Long doctorId, int month);
    
            Long countByDateBetween(LocalDate startDate, LocalDate endDate);
    
}
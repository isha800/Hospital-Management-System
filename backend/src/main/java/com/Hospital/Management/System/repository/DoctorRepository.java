package com.Hospital.Management.System.repository;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import com.Hospital.Management.System.entity.MedDoctor;
public interface DoctorRepository extends JpaRepository<MedDoctor, Long> {
	
	 Optional<MedDoctor> findByEmail(String email);
}


package com.Hospital.Management.System.repository;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.Hospital.Management.System.entity.Donor;

import java.util.List;

public interface DonorRepository extends JpaRepository<Donor, Long> {

    List<Donor> findByBloodGroup(String bloodGroup);

    @Query("SELECT d FROM Donor d WHERE LOWER(d.name) LIKE LOWER(CONCAT('%', :term, '%')) " +
           "OR LOWER(d.city) LIKE LOWER(CONCAT('%', :term, '%'))")
    List<Donor> searchByNameOrCity(@Param("term") String term);
}

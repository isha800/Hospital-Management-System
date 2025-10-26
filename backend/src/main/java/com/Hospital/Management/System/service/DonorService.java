package com.Hospital.Management.System.service;
import java.util.List;
import com.Hospital.Management.System.entity.Donor;
public interface DonorService {
    Donor save(Donor donor);
    List<Donor> findAll();
    List<Donor> findByGroup(String group);
    List<Donor> searchByNameOrCity(String term);
    void deleteById(Long id);
}
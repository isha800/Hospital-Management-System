package com.Hospital.Management.System.service.impl;
import org.springframework.stereotype.Service;

import com.Hospital.Management.System.entity.Donor;
import com.Hospital.Management.System.repository.DonorRepository;
import com.Hospital.Management.System.service.DonorService;

import java.util.List;

@Service
public class DonorServiceImpl implements DonorService {

    private final DonorRepository donorRepository;

    public DonorServiceImpl(DonorRepository donorRepository) {
        this.donorRepository = donorRepository;
    }

    @Override
    public Donor save(Donor donor) {
        return donorRepository.save(donor);
    }

    @Override
    public List<Donor> findAll() {
        return donorRepository.findAll();
    }

    @Override
    public List<Donor> findByGroup(String group) {
        return donorRepository.findByBloodGroup(group);
    }

    @Override
    public List<Donor> searchByNameOrCity(String term) {
        return donorRepository.searchByNameOrCity(term);
    }

    @Override
    public void deleteById(Long id) {
        donorRepository.deleteById(id);
    }
}

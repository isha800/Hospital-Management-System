package com.Hospital.Management.System.controller;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.Hospital.Management.System.entity.Donor;
import com.Hospital.Management.System.service.DonorService;

import java.util.List;

@RestController
@RequestMapping("/api/admin/donors")
@CrossOrigin(origins = "http://localhost:4200")
public class DonorController {

    private final DonorService donorService;

    public DonorController(DonorService donorService) {
        this.donorService = donorService;
    }

    @PostMapping
    public ResponseEntity<Donor> createDonor(@RequestBody Donor donor) {
        return ResponseEntity.ok(donorService.save(donor));
    }

    @GetMapping
    public ResponseEntity<List<Donor>> getDonors(@RequestParam(value = "group", required = false) String group) {
        List<Donor> donors = (group == null || group.isBlank())
                ? donorService.findAll()
                : donorService.findByGroup(group);
        return ResponseEntity.ok(donors);
    }

    @GetMapping("/search")
    public ResponseEntity<List<Donor>> searchDonors(@RequestParam("q") String query) {
        return ResponseEntity.ok(donorService.searchByNameOrCity(query));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteDonor(@PathVariable Long id) {
        donorService.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
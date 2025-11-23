package com.Hospital.Management.System.entity;
import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "prescriptions")
public class Prescription {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long doctorId;   // Foreign key to MedDoctor
    private Long patientId;  // Foreign key to Patient

    private String doctorName;
    private String patientName;

    private String medicine;
    private String dosage;
    private String duration;

    private String notes;

    private String status; // Pending / Completed

    private LocalDate dateIssued;

    //  Constructors 
    public Prescription() {}

    public Prescription(Long id, Long doctorId, Long patientId, String doctorName, String patientName,
                        String medicine, String dosage, String duration, String notes,
                        String status, LocalDate dateIssued) {
        this.id = id;
        this.doctorId = doctorId;
        this.patientId = patientId;
        this.doctorName = doctorName;
        this.patientName = patientName;
        this.medicine = medicine;
        this.dosage = dosage;
        this.duration = duration;
        this.notes = notes;
        this.status = status;
        this.dateIssued = dateIssued;
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getDoctorId() { return doctorId; }
    public void setDoctorId(Long doctorId) { this.doctorId = doctorId; }

    public Long getPatientId() { return patientId; }
    public void setPatientId(Long patientId) { this.patientId = patientId; }

    public String getDoctorName() { return doctorName; }
    public void setDoctorName(String doctorName) { this.doctorName = doctorName; }

    public String getPatientName() { return patientName; }
    public void setPatientName(String patientName) { this.patientName = patientName; }

    public String getMedicine() { return medicine; }
    public void setMedicine(String medicine) { this.medicine = medicine; }

    public String getDosage() { return dosage; }
    public void setDosage(String dosage) { this.dosage = dosage; }

    public String getDuration() { return duration; }
    public void setDuration(String duration) { this.duration = duration; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public LocalDate getDateIssued() { return dateIssued; }
    public void setDateIssued(LocalDate dateIssued) { this.dateIssued = dateIssued; }
}

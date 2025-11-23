package com.Hospital.Management.System.entity;
import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.LocalDateTime;

@Entity
@Table(name = "appointments")
public class Appointment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    //  Patient Info
    private String patientName;
    private String patientEmail;

    //  Doctor Info
    private Long doctorId;
    private String doctorName;
    private String doctorEmail;

    //  Appointment Details
    private LocalDate date;
    private LocalTime time;

    //  Appointment Status (PENDING / APPROVED / DECLINED)
    private String status;

    //  Decline Reason (new field)
    @Column(name = "decline_reason")
    private String declineReason;

    //  Approved By (optional for tracking)
    @Column(name = "approved_by")
    private String approvedBy;

    //  Created By (ADMIN or PATIENT)
    @Column(name = "created_by")
    private String createdBy;

    //  When appointment was created
    @Column(name = "created_at")
    private LocalDateTime createdAt = LocalDateTime.now();

    // ===== Constructors =====
    public Appointment() {}

    public Appointment(String patientEmail, String doctorEmail, LocalDate date, LocalTime time, String status) {
        this.patientEmail = patientEmail;
        this.doctorEmail = doctorEmail;
        this.date = date;
        this.time = time;
        this.status = status;
        this.createdBy = "PATIENT";
        this.createdAt = LocalDateTime.now();
    }

    // Getters & Setters 

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getPatientName() { return patientName; }
    public void setPatientName(String patientName) { this.patientName = patientName; }

    public String getPatientEmail() { return patientEmail; }
    public void setPatientEmail(String patientEmail) { this.patientEmail = patientEmail; }

    public Long getDoctorId() { return doctorId; }
    public void setDoctorId(Long doctorId) { this.doctorId = doctorId; }

    public String getDoctorName() { return doctorName; }
    public void setDoctorName(String doctorName) { this.doctorName = doctorName; }

    public String getDoctorEmail() { return doctorEmail; }
    public void setDoctorEmail(String doctorEmail) { this.doctorEmail = doctorEmail; }

    public LocalDate getDate() { return date; }
    public void setDate(LocalDate date) { this.date = date; }

    public LocalTime getTime() { return time; }
    public void setTime(LocalTime time) { this.time = time; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getDeclineReason() { return declineReason; }
    public void setDeclineReason(String declineReason) { this.declineReason = declineReason; }

    public String getApprovedBy() { return approvedBy; }
    public void setApprovedBy(String approvedBy) { this.approvedBy = approvedBy; }

    public String getCreatedBy() { return createdBy; }
    public void setCreatedBy(String createdBy) { this.createdBy = createdBy; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    // ===== Lifecycle Hook =====
    @PrePersist
    public void onCreate() {
        if (this.createdAt == null) {
            this.createdAt = LocalDateTime.now();
        }
    }
}

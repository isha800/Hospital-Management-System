package com.Hospital.Management.System.entity;
import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.time.LocalDateTime;

@Entity
@Table(name = "users")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class User {

    //  Primary Key 
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Core Details 
    @Column(unique = true, nullable = false)
    private String email;

    private String name;

    @Column(nullable = false)
    private String password;

    @Column(nullable = false)
    private String role; //  ADMIN / DOCTOR / PATIENT

    //  Optional Details 
    private String phone;
    private String gender;
    private String address;

    // Password Reset Feature 
    @Column(name = "reset_token")
    private String resetToken;

    // Timestamps 
    @CreationTimestamp
    private LocalDateTime createdAt;

    // Relationships 
    
    @OneToOne(mappedBy = "user", fetch = FetchType.LAZY)
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler", "user"})
    private MedDoctor doctorProfile;

    @OneToOne(mappedBy = "user", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private Patient patientProfile;

    //  Constructors 
    public User() {}

    public User(Long id, String email, String name, String password, String role,
                String phone, String gender, String address,
                LocalDateTime createdAt, String resetToken) {
        this.id = id;
        this.email = email;
        this.name = name;
        this.password = password;
        this.role = role;
        this.phone = phone;
        this.gender = gender;
        this.address = address;
        this.createdAt = createdAt;
        this.resetToken = resetToken;
    }

    //  Getters and Setters 
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getGender() { return gender; }
    public void setGender(String gender) { this.gender = gender; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public String getResetToken() { return resetToken; }
    public void setResetToken(String resetToken) { this.resetToken = resetToken; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    // Getters and Setters for Relationships
    public MedDoctor getDoctorProfile() { return doctorProfile; }
    public void setDoctorProfile(MedDoctor doctorProfile) {
        this.doctorProfile = doctorProfile;
    }

    public Patient getPatientProfile() { return patientProfile; }
    public void setPatientProfile(Patient patientProfile) {
        this.patientProfile = patientProfile;
    }
}
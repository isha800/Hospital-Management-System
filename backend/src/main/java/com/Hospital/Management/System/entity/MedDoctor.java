package com.Hospital.Management.System.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import jakarta.persistence.*;

@Entity
@Table(name = "med_doctor")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"}) // prevents serialization issues
public class MedDoctor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    private String specialization;

    private String contact;

    @Column(unique = true, nullable = false)
    private String email;

    // Link to users table
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler", "doctorProfile", "password"})
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", referencedColumnName = "id", nullable = false)
    private User user;

    // Getters and Setters 
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getSpecialization() { return specialization; }
    public void setSpecialization(String specialization) { this.specialization = specialization; }

    public String getContact() { return contact; }
    public void setContact(String contact) { this.contact = contact; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    //  Getter & Setter for User (IMPORTANT)
    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }

    // toString() for debugging
    @Override
    public String toString() {
        return "MedDoctor{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", specialization='" + specialization + '\'' +
                ", contact='" + contact + '\'' +
                ", email='" + email + '\'' +
                ", user=" + (user != null ? user.getEmail() : "null") +
                '}';
    }
}
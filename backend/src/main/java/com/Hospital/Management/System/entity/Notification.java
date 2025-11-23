package com.Hospital.Management.System.entity;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "notifications")
public class Notification {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    //  Role who will see this notification (e.g., ADMIN, DOCTOR, PATIENT)
    @Column(name = "target_role", nullable = false)
    private String targetRole;

    // Email of the receiver (used for filtering)
    @Column(name = "target_email", nullable = false)
    private String targetEmail;

    //  Notification message content
    @Column(nullable = false, columnDefinition = "TEXT")
    private String message;

    // When the notification was created
    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    // Whether the user has read the notification
    @Column(name = "is_read", nullable = false)
    private boolean readFlag = false;

    //  Constructors 
    public Notification() {
        this.createdAt = LocalDateTime.now();
    }

    public Notification(String targetEmail, String message) {
        this.targetEmail = targetEmail;
        this.message = message;
        this.createdAt = LocalDateTime.now();
        this.targetRole = "PATIENT";
    }

    public Notification(String targetEmail, String targetRole, String message) {
        this.targetEmail = targetEmail;
        this.targetRole = targetRole;
        this.message = message;
        this.createdAt = LocalDateTime.now();
    }

    //  Getters & Setters 
    public Long getId() {
        return id;
    }
    public void setId(Long id) {
        this.id = id;
    }

    public String getTargetRole() {
        return targetRole;
    }
    public void setTargetRole(String targetRole) {
        this.targetRole = targetRole;
    }

    public String getTargetEmail() {
        return targetEmail;
    }
    public void setTargetEmail(String targetEmail) {
        this.targetEmail = targetEmail;
    }

    public String getMessage() {
        return message;
    }
    public void setMessage(String message) {
        this.message = message;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public boolean isReadFlag() {
        return readFlag;
    }
    public void setReadFlag(boolean readFlag) {
        this.readFlag = readFlag;
    }

    //  Utility Method 
    @PrePersist
    public void prePersist() {
        if (this.createdAt == null) {
            this.createdAt = LocalDateTime.now();
        }
    }
}
package com.Hospital.Management.System.controller;
import org.springframework.web.bind.annotation.*;
import com.Hospital.Management.System.entity.Notification;
import com.Hospital.Management.System.repository.NotificationRepository;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/notifications")
@CrossOrigin(origins = "http://localhost:4200")
public class NotificationController {

    private final NotificationRepository notificationRepo;

    public NotificationController(NotificationRepository notificationRepo) {
        this.notificationRepo = notificationRepo;
    }

    // Get all notifications for a specific user (sorted by newest first)
    @GetMapping("/{email}")
    public List<Notification> getNotifications(@PathVariable String email) {
        return notificationRepo.findByTargetEmailOrderByCreatedAtDesc(email);
    }
    @PostMapping("/send")
    public Notification sendNotification(@RequestBody Notification notification) {
        notification.setCreatedAt(LocalDateTime.now());  // fixed
        notification.setReadFlag(false);                 // unread by default
        return notificationRepo.save(notification);
    }

    // Get only unread notifications for a user
    @GetMapping("/{email}/unread")
    public List<Notification> getUnreadNotifications(@PathVariable String email) {
        return notificationRepo.findByTargetEmailAndReadFlagFalseOrderByCreatedAtDesc(email);
    }

    //  Mark a specific notification as read
    @PutMapping("/mark-read/{id}")
    public String markAsRead(@PathVariable Long id) {
        Notification notif = notificationRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Notification not found"));
        notif.setReadFlag(true);
        notificationRepo.save(notif);
        return "Notification marked as read";
    }

    // Optional: Clear all notifications for a specific user
    @DeleteMapping("/clear/{email}")
    public String clearAll(@PathVariable String email) {
        List<Notification> notifications = notificationRepo.findByTargetEmailOrderByCreatedAtDesc(email);
        notificationRepo.deleteAll(notifications);
        return "All notifications cleared for " + email;
    }
}
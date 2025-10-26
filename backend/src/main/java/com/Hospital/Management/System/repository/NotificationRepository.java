package com.Hospital.Management.System.repository;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import com.Hospital.Management.System.entity.Notification;

public interface NotificationRepository extends JpaRepository<Notification, Long> {
    List<Notification> findTop5ByTargetRoleOrderByDateDesc(String role);
    List<Notification> findTop5ByTargetEmailOrderByDateDesc(String targetEmail);
}

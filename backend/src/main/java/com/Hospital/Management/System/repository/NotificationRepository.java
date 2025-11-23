package com.Hospital.Management.System.repository;
import com.Hospital.Management.System.entity.Notification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, Long> {

	List<Notification> findByTargetEmailOrderByCreatedAtDesc(String targetEmail);
    List<Notification> findByTargetEmailAndReadFlagFalseOrderByCreatedAtDesc(String targetEmail);
    List<Notification> findTop5ByTargetEmailOrderByCreatedAtDesc(String targetEmail);
    List<Notification> findTop5ByTargetRoleOrderByCreatedAtDesc(String targetRole);
}
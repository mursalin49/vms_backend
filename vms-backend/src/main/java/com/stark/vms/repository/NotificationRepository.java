package com.stark.vms.repository;

import com.stark.vms.entity.AppNotification;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface NotificationRepository extends JpaRepository<AppNotification, Long> {
    List<AppNotification> findTop50ByOrderByCreatedAtDesc();
    long countByReadFalse();
}

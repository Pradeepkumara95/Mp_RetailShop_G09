package com.luxeretail.notification.repository;

import com.luxeretail.notification.model.NotificationRecord;
import org.springframework.data.jpa.repository.JpaRepository;

public interface NotificationRepository extends JpaRepository<NotificationRecord, String> {
}

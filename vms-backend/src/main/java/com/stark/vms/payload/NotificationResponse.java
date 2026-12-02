package com.stark.vms.payload;

import com.stark.vms.entity.AppNotification;
import java.time.LocalDateTime;

public record NotificationResponse(Long id, String type, String title, String message,
                                   String resourcePath, boolean read, LocalDateTime createdAt) {
    public static NotificationResponse from(AppNotification notification) {
        return new NotificationResponse(notification.getId(), notification.getType(),
                notification.getTitle(), notification.getMessage(), notification.getResourcePath(),
                notification.isRead(), notification.getCreatedAt());
    }
}

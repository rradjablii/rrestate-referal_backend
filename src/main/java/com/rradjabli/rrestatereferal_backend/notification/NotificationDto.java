package com.rradjabli.rrestatereferal_backend.notification;

import java.time.Instant;

public record NotificationDto(
        String id,
        String userId,
        NotificationType type,
        String message,
        String link,
        boolean isRead,
        Instant createdAt
) {
    public static NotificationDto from(Notification notification) {
        return new NotificationDto(
                notification.getId().toString(),
                notification.getUserId().toString(),
                notification.getType(),
                notification.getMessage(),
                notification.getLink(),
                notification.isRead(),
                notification.getCreatedAt()
        );
    }
}

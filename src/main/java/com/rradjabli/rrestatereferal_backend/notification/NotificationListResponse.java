package com.rradjabli.rrestatereferal_backend.notification;

import java.util.List;

public record NotificationListResponse(List<NotificationDto> items, long unreadCount) {
}

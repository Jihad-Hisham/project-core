package com.hisn.notifications.dto;

import com.hisn.notifications.model.Notification;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * Notification Response DTO - نموذج استجابة الإشعار
 * 
 * This DTO is used for notification data responses.
 * 
 * @author Hisn Platform Team
 * @version 1.0
 */
@Data
public class NotificationResponseDto {

    private Long id;
    private Long userId;
    private String title;
    private String message;
    private String type;
    private String priority;
    private String status;
    private String deliveryMethod;
    private String relatedEntityType;
    private Long relatedEntityId;
    private String actionUrl;
    private String imageUrl;
    private String icon;
    private String color;
    private LocalDateTime scheduledAt;
    private LocalDateTime sentAt;
    private LocalDateTime readAt;
    private LocalDateTime failedAt;
    private String failureReason;
    private Integer retryCount;
    private Integer maxRetries;
    private LocalDateTime expiresAt;
    private String metadata;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    /**
     * Convert Notification entity to NotificationResponseDto
     * تحويل كيان الإشعار إلى نموذج الاستجابة
     * 
     * @param notification Notification entity
     * @return NotificationResponseDto
     */
    public static NotificationResponseDto fromNotification(Notification notification) {
        NotificationResponseDto dto = new NotificationResponseDto();
        dto.setId(notification.getId());
        dto.setUserId(notification.getUser().getId());
        dto.setTitle(notification.getTitle());
        dto.setMessage(notification.getMessage());
        dto.setType(notification.getType().name());
        dto.setPriority(notification.getPriority().name());
        dto.setStatus(notification.getStatus().name());
        dto.setDeliveryMethod(notification.getDeliveryMethod().name());
        dto.setRelatedEntityType(notification.getRelatedEntityType());
        dto.setRelatedEntityId(notification.getRelatedEntityId());
        dto.setActionUrl(notification.getActionUrl());
        dto.setImageUrl(notification.getImageUrl());
        dto.setIcon(notification.getIcon());
        dto.setColor(notification.getColor());
        dto.setScheduledAt(notification.getScheduledAt());
        dto.setSentAt(notification.getSentAt());
        dto.setReadAt(notification.getReadAt());
        dto.setFailedAt(notification.getFailedAt());
        dto.setFailureReason(notification.getFailureReason());
        dto.setRetryCount(notification.getRetryCount());
        dto.setMaxRetries(notification.getMaxRetries());
        dto.setExpiresAt(notification.getExpiresAt());
        dto.setMetadata(notification.getMetadata());
        dto.setCreatedAt(notification.getCreatedAt());
        dto.setUpdatedAt(notification.getUpdatedAt());
        return dto;
    }
}

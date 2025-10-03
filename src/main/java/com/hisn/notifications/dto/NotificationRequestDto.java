package com.hisn.notifications.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * Notification Request DTO - نموذج طلب الإشعار
 * 
 * This DTO is used for creating new notification requests.
 * Contains validation annotations for data integrity.
 * 
 * @author Hisn Platform Team
 * @version 1.0
 */
@Data
public class NotificationRequestDto {

    @NotNull(message = "معرف المستخدم مطلوب")
    private Long userId;

    @NotBlank(message = "عنوان الإشعار مطلوب")
    private String title;

    @NotBlank(message = "رسالة الإشعار مطلوبة")
    private String message;

    @NotNull(message = "نوع الإشعار مطلوب")
    private String type; // BOOKING_CREATED, PAYMENT_SUCCESSFUL, etc.

    private String priority = "MEDIUM"; // LOW, MEDIUM, HIGH, URGENT
    private String deliveryMethod = "IN_APP"; // IN_APP, EMAIL, SMS, PUSH, WHATSAPP, TELEGRAM
    private String relatedEntityType; // BOOKING, PAYMENT, ZOOM_MEETING, etc.
    private Long relatedEntityId;
    private String actionUrl;
    private String imageUrl;
    private String icon;
    private String color;
    private LocalDateTime scheduledAt;
    private LocalDateTime expiresAt;
    private String metadata; // JSON string for additional data
}

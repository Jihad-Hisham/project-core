package com.hisn.notifications.model;

import com.hisn.users.model.User;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

/**
 * Notification Entity - نموذج الإشعار
 * 
 * This entity represents notifications sent to users.
 * Includes various notification types and delivery methods.
 * 
 * @author Hisn Platform Team
 * @version 1.0
 */
@Entity
@Table(name = "notifications")
@Data
@NoArgsConstructor
@AllArgsConstructor
@EntityListeners(AuditingEntityListener.class)
public class Notification {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    @NotNull(message = "المستخدم مطلوب")
    private User user;

    @Column(name = "title", nullable = false)
    private String title;

    @Column(name = "message", nullable = false, length = 1000)
    private String message;

    @Column(name = "type", nullable = false)
    @Enumerated(EnumType.STRING)
    private NotificationType type;

    @Column(name = "priority", nullable = false)
    @Enumerated(EnumType.STRING)
    private NotificationPriority priority = NotificationPriority.MEDIUM;

    @Column(name = "status", nullable = false)
    @Enumerated(EnumType.STRING)
    private NotificationStatus status = NotificationStatus.PENDING;

    @Column(name = "delivery_method", nullable = false)
    @Enumerated(EnumType.STRING)
    private DeliveryMethod deliveryMethod = DeliveryMethod.IN_APP;

    @Column(name = "related_entity_type")
    private String relatedEntityType; // BOOKING, PAYMENT, ZOOM_MEETING, etc.

    @Column(name = "related_entity_id")
    private Long relatedEntityId;

    @Column(name = "action_url")
    private String actionUrl;

    @Column(name = "image_url")
    private String imageUrl;

    @Column(name = "icon")
    private String icon;

    @Column(name = "color")
    private String color;

    @Column(name = "scheduled_at")
    private LocalDateTime scheduledAt;

    @Column(name = "sent_at")
    private LocalDateTime sentAt;

    @Column(name = "read_at")
    private LocalDateTime readAt;

    @Column(name = "failed_at")
    private LocalDateTime failedAt;

    @Column(name = "failure_reason", length = 500)
    private String failureReason;

    @Column(name = "retry_count")
    private Integer retryCount = 0;

    @Column(name = "max_retries")
    private Integer maxRetries = 3;

    @Column(name = "expires_at")
    private LocalDateTime expiresAt;

    @Column(name = "metadata", length = 2000)
    private String metadata; // JSON string for additional data

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    /**
     * Check if notification is pending
     * التحقق من أن الإشعار في الانتظار
     * 
     * @return true if notification is pending
     */
    public boolean isPending() {
        return status == NotificationStatus.PENDING;
    }

    /**
     * Check if notification is sent
     * التحقق من أن الإشعار تم إرساله
     * 
     * @return true if notification is sent
     */
    public boolean isSent() {
        return status == NotificationStatus.SENT;
    }

    /**
     * Check if notification is read
     * التحقق من أن الإشعار تم قراءته
     * 
     * @return true if notification is read
     */
    public boolean isRead() {
        return status == NotificationStatus.READ;
    }

    /**
     * Check if notification is failed
     * التحقق من فشل الإشعار
     * 
     * @return true if notification is failed
     */
    public boolean isFailed() {
        return status == NotificationStatus.FAILED;
    }

    /**
     * Check if notification is expired
     * التحقق من انتهاء صلاحية الإشعار
     * 
     * @return true if notification is expired
     */
    public boolean isExpired() {
        return expiresAt != null && LocalDateTime.now().isAfter(expiresAt);
    }

    /**
     * Check if notification can be retried
     * التحقق من إمكانية إعادة المحاولة
     * 
     * @return true if notification can be retried
     */
    public boolean canBeRetried() {
        return isFailed() && retryCount < maxRetries;
    }

    /**
     * Check if notification is high priority
     * التحقق من أن الإشعار عالي الأولوية
     * 
     * @return true if notification is high priority
     */
    public boolean isHighPriority() {
        return priority == NotificationPriority.HIGH || priority == NotificationPriority.URGENT;
    }

    /**
     * Check if notification should be sent now
     * التحقق من أن الإشعار يجب إرساله الآن
     * 
     * @return true if notification should be sent now
     */
    public boolean shouldBeSentNow() {
        return isPending() && 
               (scheduledAt == null || scheduledAt.isBefore(LocalDateTime.now()) || scheduledAt.isEqual(LocalDateTime.now()));
    }
}

/**
 * Notification Type Enum - أنواع الإشعارات
 */
enum NotificationType {
    BOOKING_CREATED,         // تم إنشاء حجز
    BOOKING_CONFIRMED,       // تم تأكيد الحجز
    BOOKING_CANCELLED,       // تم إلغاء الحجز
    BOOKING_REMINDER,        // تذكير بالحجز
    BOOKING_STARTING,        // الحجز على وشك البدء
    BOOKING_COMPLETED,       // تم إكمال الحجز
    PAYMENT_SUCCESSFUL,      // تم الدفع بنجاح
    PAYMENT_FAILED,          // فشل الدفع
    PAYMENT_REFUNDED,        // تم استرداد الدفع
    ZOOM_MEETING_CREATED,    // تم إنشاء اجتماع Zoom
    ZOOM_MEETING_STARTING,   // اجتماع Zoom على وشك البدء
    ZOOM_MEETING_ENDED,      // انتهى اجتماع Zoom
    EXPERT_APPROVED,         // تم الموافقة على المختص
    EXPERT_REJECTED,         // تم رفض المختص
    PROFILE_UPDATED,         // تم تحديث الملف الشخصي
    PASSWORD_CHANGED,        // تم تغيير كلمة المرور
    EMAIL_VERIFIED,          // تم التحقق من البريد الإلكتروني
    SYSTEM_MAINTENANCE,      // صيانة النظام
    GENERAL_ANNOUNCEMENT,    // إعلان عام
    SECURITY_ALERT,          // تنبيه أمني
    FEATURE_UPDATE,          // تحديث ميزة
    PROMOTION,               // عرض ترويجي
    RATING_REQUEST,          // طلب تقييم
    SUPPORT_TICKET,          // تذكرة دعم
    WELCOME                  // ترحيب
}

/**
 * Notification Priority Enum - أولويات الإشعارات
 */
enum NotificationPriority {
    LOW,        // منخفض
    MEDIUM,     // متوسط
    HIGH,       // عالي
    URGENT      // عاجل
}

/**
 * Notification Status Enum - حالات الإشعارات
 */
enum NotificationStatus {
    PENDING,    // في الانتظار
    SENT,       // تم الإرسال
    READ,       // تم القراءة
    FAILED,     // فشل
    EXPIRED,    // منتهي الصلاحية
    CANCELLED   // ملغي
}

/**
 * Delivery Method Enum - طرق التسليم
 */
enum DeliveryMethod {
    IN_APP,     // داخل التطبيق
    EMAIL,      // بريد إلكتروني
    SMS,        // رسالة نصية
    PUSH,       // إشعار دفع
    WHATSAPP,   // واتساب
    TELEGRAM    // تليجرام
}

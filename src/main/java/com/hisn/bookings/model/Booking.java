package com.hisn.bookings.model;

import com.hisn.users.model.User;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Booking Entity - نموذج الحجز
 * 
 * This entity represents booking sessions between users and experts.
 * Includes scheduling, payment status, and session details.
 * 
 * @author Hisn Platform Team
 * @version 1.0
 */
@Entity
@Table(name = "bookings")
@Data
@NoArgsConstructor
@AllArgsConstructor
@EntityListeners(AuditingEntityListener.class)
public class Booking {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    @NotNull(message = "المستخدم مطلوب")
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "expert_id", nullable = false)
    @NotNull(message = "المختص مطلوب")
    private User expert;

    @Column(name = "session_type", nullable = false)
    @Enumerated(EnumType.STRING)
    private SessionType sessionType = SessionType.VIDEO_CALL;

    @Column(name = "session_duration", nullable = false)
    private Integer sessionDuration; // in minutes

    @Column(name = "session_date", nullable = false)
    private LocalDateTime sessionDate;

    @Column(name = "session_end_date")
    private LocalDateTime sessionEndDate;

    @Column(name = "price", nullable = false, precision = 10, scale = 2)
    private BigDecimal price;

    @Column(name = "status", nullable = false)
    @Enumerated(EnumType.STRING)
    private BookingStatus status = BookingStatus.PENDING;

    @Column(name = "notes", length = 1000)
    private String notes;

    @Column(name = "expert_notes", length = 1000)
    private String expertNotes;

    @Column(name = "rating")
    private Double rating;

    @Column(name = "review", length = 1000)
    private String review;

    @Column(name = "zoom_meeting_id")
    private String zoomMeetingId;

    @Column(name = "zoom_meeting_url")
    private String zoomMeetingUrl;

    @Column(name = "zoom_meeting_password")
    private String zoomMeetingPassword;

    @Column(name = "cancellation_reason", length = 500)
    private String cancellationReason;

    @Column(name = "cancelled_at")
    private LocalDateTime cancelledAt;

    @Column(name = "completed_at")
    private LocalDateTime completedAt;

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    // Relationships
    @OneToOne(mappedBy = "booking", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private com.hisn.payments.model.Payment payment;

    /**
     * Calculate session end date based on duration
     * حساب وقت انتهاء الجلسة بناءً على المدة
     */
    @PrePersist
    @PreUpdate
    public void calculateSessionEndDate() {
        if (sessionDate != null && sessionDuration != null) {
            this.sessionEndDate = sessionDate.plusMinutes(sessionDuration);
        }
    }

    /**
     * Check if booking is active
     * التحقق من أن الحجز نشط
     * 
     * @return true if booking is active
     */
    public boolean isActive() {
        return status == BookingStatus.CONFIRMED || status == BookingStatus.IN_PROGRESS;
    }

    /**
     * Check if booking is completed
     * التحقق من أن الحجز مكتمل
     * 
     * @return true if booking is completed
     */
    public boolean isCompleted() {
        return status == BookingStatus.COMPLETED;
    }

    /**
     * Check if booking is cancelled
     * التحقق من أن الحجز ملغي
     * 
     * @return true if booking is cancelled
     */
    public boolean isCancelled() {
        return status == BookingStatus.CANCELLED;
    }

    /**
     * Check if booking can be cancelled
     * التحقق من إمكانية إلغاء الحجز
     * 
     * @return true if booking can be cancelled
     */
    public boolean canBeCancelled() {
        return (status == BookingStatus.PENDING || status == BookingStatus.CONFIRMED) 
               && sessionDate.isAfter(LocalDateTime.now().plusHours(2)); // Can cancel up to 2 hours before session
    }

    /**
     * Check if booking can be rated
     * التحقق من إمكانية تقييم الحجز
     * 
     * @return true if booking can be rated
     */
    public boolean canBeRated() {
        return status == BookingStatus.COMPLETED && rating == null;
    }
}

/**
 * Session Type Enum - أنواع الجلسات
 */
enum SessionType {
    VIDEO_CALL,     // مكالمة فيديو
    AUDIO_CALL,     // مكالمة صوتية
    CHAT,           // محادثة نصية
    IN_PERSON       // لقاء شخصي
}

/**
 * Booking Status Enum - حالات الحجز
 */
enum BookingStatus {
    PENDING,        // في الانتظار
    CONFIRMED,      // مؤكد
    IN_PROGRESS,    // قيد التنفيذ
    COMPLETED,      // مكتمل
    CANCELLED,      // ملغي
    NO_SHOW,        // لم يحضر
    REFUNDED        // مسترد
}

package com.hisn.ai.model;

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
 * Recommendation Entity - نموذج التوصية
 * 
 * This entity represents AI-powered recommendations for users.
 * Includes recommendation types, scores, and metadata.
 * 
 * @author Hisn Platform Team
 * @version 1.0
 */
@Entity
@Table(name = "recommendations")
@Data
@NoArgsConstructor
@AllArgsConstructor
@EntityListeners(AuditingEntityListener.class)
public class Recommendation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    @NotNull(message = "المستخدم مطلوب")
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "recommended_expert_id", nullable = false)
    @NotNull(message = "المختص الموصى به مطلوب")
    private User recommendedExpert;

    @Column(name = "recommendation_type", nullable = false)
    @Enumerated(EnumType.STRING)
    private RecommendationType type;

    @Column(name = "score", nullable = false)
    private Double score; // 0.0 to 1.0

    @Column(name = "confidence", nullable = false)
    private Double confidence; // 0.0 to 1.0

    @Column(name = "reason", length = 1000)
    private String reason;

    @Column(name = "status", nullable = false)
    @Enumerated(EnumType.STRING)
    private RecommendationStatus status = RecommendationStatus.ACTIVE;

    @Column(name = "is_viewed")
    private Boolean isViewed = false;

    @Column(name = "is_clicked")
    private Boolean isClicked = false;

    @Column(name = "is_booked")
    private Boolean isBooked = false;

    @Column(name = "is_rated")
    private Boolean isRated = false;

    @Column(name = "rating")
    private Double rating;

    @Column(name = "feedback")
    private String feedback;

    @Column(name = "metadata", length = 2000)
    private String metadata; // JSON string for additional data

    @Column(name = "algorithm_version")
    private String algorithmVersion;

    @Column(name = "model_name")
    private String modelName;

    @Column(name = "feature_vector", length = 5000)
    private String featureVector; // Serialized feature vector

    @Column(name = "expires_at")
    private LocalDateTime expiresAt;

    @Column(name = "viewed_at")
    private LocalDateTime viewedAt;

    @Column(name = "clicked_at")
    private LocalDateTime clickedAt;

    @Column(name = "booked_at")
    private LocalDateTime bookedAt;

    @Column(name = "rated_at")
    private LocalDateTime ratedAt;

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    /**
     * Check if recommendation is active
     * التحقق من أن التوصية نشطة
     * 
     * @return true if recommendation is active
     */
    public boolean isActive() {
        return status == RecommendationStatus.ACTIVE;
    }

    /**
     * Check if recommendation is expired
     * التحقق من انتهاء صلاحية التوصية
     * 
     * @return true if recommendation is expired
     */
    public boolean isExpired() {
        return expiresAt != null && LocalDateTime.now().isAfter(expiresAt);
    }

    /**
     * Check if recommendation is high quality
     * التحقق من جودة التوصية العالية
     * 
     * @return true if recommendation is high quality
     */
    public boolean isHighQuality() {
        return score >= 0.8 && confidence >= 0.7;
    }

    /**
     * Check if recommendation is medium quality
     * التحقق من جودة التوصية المتوسطة
     * 
     * @return true if recommendation is medium quality
     */
    public boolean isMediumQuality() {
        return score >= 0.6 && score < 0.8 && confidence >= 0.5;
    }

    /**
     * Check if recommendation is low quality
     * التحقق من جودة التوصية المنخفضة
     * 
     * @return true if recommendation is low quality
     */
    public boolean isLowQuality() {
        return score < 0.6 || confidence < 0.5;
    }

    /**
     * Check if recommendation was successful
     * التحقق من نجاح التوصية
     * 
     * @return true if recommendation was successful
     */
    public boolean isSuccessful() {
        return isBooked && isRated && rating != null && rating >= 4.0;
    }

    /**
     * Check if recommendation was unsuccessful
     * التحقق من فشل التوصية
     * 
     * @return true if recommendation was unsuccessful
     */
    public boolean isUnsuccessful() {
        return isRated && rating != null && rating < 3.0;
    }

    /**
     * Get recommendation quality level
     * الحصول على مستوى جودة التوصية
     * 
     * @return Quality level string
     */
    public String getQualityLevel() {
        if (isHighQuality()) {
            return "HIGH";
        } else if (isMediumQuality()) {
            return "MEDIUM";
        } else {
            return "LOW";
        }
    }
}

/**
 * Recommendation Type Enum - أنواع التوصيات
 */
enum RecommendationType {
    SIMILAR_EXPERTS,         // مختصون مشابهون
    POPULAR_EXPERTS,         // مختصون مشهورون
    TRENDING_EXPERTS,        // مختصون رائجون
    NEARBY_EXPERTS,          // مختصون قريبون
    SPECIALIZED_EXPERTS,     // مختصون متخصصون
    RATED_EXPERTS,           // مختصون مقيمون
    AVAILABLE_EXPERTS,       // مختصون متاحون
    AFFORDABLE_EXPERTS,      // مختصون بأسعار معقولة
    EXPERIENCED_EXPERTS,     // مختصون ذوو خبرة
    NEW_EXPERTS,             // مختصون جدد
    RECOMMENDED_BY_FRIENDS,  // موصى به من الأصدقاء
    CROSS_DOMAIN,            // عبر المجالات
    SEASONAL,                // موسمي
    PERSONALIZED             // شخصي
}

/**
 * Recommendation Status Enum - حالات التوصية
 */
enum RecommendationStatus {
    ACTIVE,      // نشط
    INACTIVE,    // غير نشط
    EXPIRED,     // منتهي الصلاحية
    HIDDEN,      // مخفي
    DELETED      // محذوف
}

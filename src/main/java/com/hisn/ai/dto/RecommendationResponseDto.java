package com.hisn.ai.dto;

import com.hisn.ai.model.Recommendation;
import com.hisn.users.dto.UserResponseDto;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * Recommendation Response DTO - نموذج استجابة التوصية
 * 
 * This DTO is used for recommendation data responses.
 * Includes expert information and recommendation details.
 * 
 * @author Hisn Platform Team
 * @version 1.0
 */
@Data
public class RecommendationResponseDto {

    private Long id;
    private Long userId;
    private UserResponseDto recommendedExpert;
    private String type;
    private Double score;
    private Double confidence;
    private String reason;
    private String status;
    private Boolean isViewed;
    private Boolean isClicked;
    private Boolean isBooked;
    private Boolean isRated;
    private Double rating;
    private String feedback;
    private String metadata;
    private String algorithmVersion;
    private String modelName;
    private LocalDateTime expiresAt;
    private LocalDateTime viewedAt;
    private LocalDateTime clickedAt;
    private LocalDateTime bookedAt;
    private LocalDateTime ratedAt;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private String qualityLevel;

    /**
     * Convert Recommendation entity to RecommendationResponseDto
     * تحويل كيان التوصية إلى نموذج الاستجابة
     * 
     * @param recommendation Recommendation entity
     * @return RecommendationResponseDto
     */
    public static RecommendationResponseDto fromRecommendation(Recommendation recommendation) {
        RecommendationResponseDto dto = new RecommendationResponseDto();
        dto.setId(recommendation.getId());
        dto.setUserId(recommendation.getUser().getId());
        dto.setRecommendedExpert(UserResponseDto.fromUser(recommendation.getRecommendedExpert()));
        dto.setType(recommendation.getType().name());
        dto.setScore(recommendation.getScore());
        dto.setConfidence(recommendation.getConfidence());
        dto.setReason(recommendation.getReason());
        dto.setStatus(recommendation.getStatus().name());
        dto.setIsViewed(recommendation.getIsViewed());
        dto.setIsClicked(recommendation.getIsClicked());
        dto.setIsBooked(recommendation.getIsBooked());
        dto.setIsRated(recommendation.getIsRated());
        dto.setRating(recommendation.getRating());
        dto.setFeedback(recommendation.getFeedback());
        dto.setMetadata(recommendation.getMetadata());
        dto.setAlgorithmVersion(recommendation.getAlgorithmVersion());
        dto.setModelName(recommendation.getModelName());
        dto.setExpiresAt(recommendation.getExpiresAt());
        dto.setViewedAt(recommendation.getViewedAt());
        dto.setClickedAt(recommendation.getClickedAt());
        dto.setBookedAt(recommendation.getBookedAt());
        dto.setRatedAt(recommendation.getRatedAt());
        dto.setCreatedAt(recommendation.getCreatedAt());
        dto.setUpdatedAt(recommendation.getUpdatedAt());
        dto.setQualityLevel(recommendation.getQualityLevel());
        return dto;
    }
}

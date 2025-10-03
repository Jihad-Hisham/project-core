package com.hisn.ai.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;
import java.util.Map;

/**
 * Recommendation Request DTO - نموذج طلب التوصية
 * 
 * This DTO is used for generating new recommendations.
 * Contains user preferences and context information.
 * 
 * @author Hisn Platform Team
 * @version 1.0
 */
@Data
public class RecommendationRequestDto {

    @NotNull(message = "معرف المستخدم مطلوب")
    private Long userId;

    private String recommendationType; // SIMILAR_EXPERTS, POPULAR_EXPERTS, etc.
    private Integer limit = 10; // Number of recommendations to return
    private Double minScore = 0.0; // Minimum score threshold
    private Double minConfidence = 0.0; // Minimum confidence threshold
    private String specialization; // Expert specialization filter
    private String location; // Location filter
    private Double maxPrice; // Maximum price filter
    private Double minRating; // Minimum rating filter
    private Integer minExperience; // Minimum experience years
    private Boolean availableOnly = true; // Only available experts
    private String algorithmVersion; // Specific algorithm version
    private String modelName; // Specific model name
    private Map<String, Object> context; // Additional context data
    private List<String> excludeExpertIds; // Expert IDs to exclude
    private List<String> preferredExpertIds; // Preferred expert IDs
    private String userPreferences; // JSON string of user preferences
    private String sessionId; // Session ID for tracking
    private String deviceType; // Device type (mobile, web, etc.)
    private String userAgent; // User agent string
    private String ipAddress; // User IP address
    private String timezone; // User timezone
    private String language; // User language preference
}

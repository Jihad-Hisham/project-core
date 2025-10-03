package com.hisn.ai.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * Recommendation Feedback DTO - نموذج تقييم التوصية
 * 
 * This DTO is used for providing feedback on recommendations.
 * 
 * @author Hisn Platform Team
 * @version 1.0
 */
@Data
public class RecommendationFeedbackDto {

    @NotNull(message = "معرف التوصية مطلوب")
    private Long recommendationId;

    @NotNull(message = "نوع التفاعل مطلوب")
    private String interactionType; // VIEW, CLICK, BOOK, RATE, HIDE, REPORT

    private Double rating; // 1.0 to 5.0
    private String feedback; // Text feedback
    private String reason; // Reason for hiding or reporting
    private String context; // Additional context
    private String deviceType; // Device type
    private String sessionId; // Session ID
}

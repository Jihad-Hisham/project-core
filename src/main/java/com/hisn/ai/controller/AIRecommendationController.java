package com.hisn.ai.controller;

import com.hisn.ai.dto.RecommendationFeedbackDto;
import com.hisn.ai.dto.RecommendationRequestDto;
import com.hisn.ai.dto.RecommendationResponseDto;
import com.hisn.ai.service.AIRecommendationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * AI Recommendation Controller - متحكم التوصيات بالذكاء الاصطناعي
 * 
 * This controller handles all HTTP requests related to AI-powered recommendations
 * including generation, feedback, and statistics.
 * 
 * @author Hisn Platform Team
 * @version 1.0
 */
@RestController
@RequestMapping("/ai/recommendations")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = "*")
public class AIRecommendationController {

    private final AIRecommendationService aiRecommendationService;

    /**
     * Generate recommendations for user
     * توليد التوصيات للمستخدم
     * 
     * @param requestDto Recommendation request data
     * @return ResponseEntity with generated recommendations
     */
    @PostMapping("/generate")
    public ResponseEntity<ApiResponse<List<RecommendationResponseDto>>> generateRecommendations(
            @Valid @RequestBody RecommendationRequestDto requestDto) {
        
        log.info("Received recommendation generation request for user: {} with type: {}", 
                requestDto.getUserId(), requestDto.getRecommendationType());
        
        try {
            List<RecommendationResponseDto> recommendations = aiRecommendationService.generateRecommendations(requestDto);
            return ResponseEntity.ok(new ApiResponse<>(true, "تم توليد التوصيات بنجاح", recommendations));
        } catch (Exception e) {
            log.error("Error generating recommendations: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new ApiResponse<>(false, e.getMessage(), null));
        }
    }

    /**
     * Get user's recommendations
     * الحصول على توصيات المستخدم
     * 
     * @param userId User ID
     * @return ResponseEntity with list of user's recommendations
     */
    @GetMapping("/user/{userId}")
    public ResponseEntity<ApiResponse<List<RecommendationResponseDto>>> getUserRecommendations(@PathVariable Long userId) {
        log.info("Getting recommendations for user: {}", userId);
        
        try {
            List<RecommendationResponseDto> recommendations = aiRecommendationService.getUserRecommendations(userId);
            return ResponseEntity.ok(new ApiResponse<>(true, "تم الحصول على توصيات المستخدم", recommendations));
        } catch (Exception e) {
            log.error("Error getting user recommendations for ID {}: {}", userId, e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse<>(false, "حدث خطأ في الحصول على التوصيات", null));
        }
    }

    /**
     * Get high quality recommendations for user
     * الحصول على التوصيات عالية الجودة للمستخدم
     * 
     * @param userId User ID
     * @return ResponseEntity with list of high quality recommendations
     */
    @GetMapping("/user/{userId}/high-quality")
    public ResponseEntity<ApiResponse<List<RecommendationResponseDto>>> getHighQualityRecommendations(@PathVariable Long userId) {
        log.info("Getting high quality recommendations for user: {}", userId);
        
        try {
            List<RecommendationResponseDto> recommendations = aiRecommendationService.getHighQualityRecommendations(userId);
            return ResponseEntity.ok(new ApiResponse<>(true, "تم الحصول على التوصيات عالية الجودة", recommendations));
        } catch (Exception e) {
            log.error("Error getting high quality recommendations for ID {}: {}", userId, e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse<>(false, "حدث خطأ في الحصول على التوصيات عالية الجودة", null));
        }
    }

    /**
     * Record recommendation feedback
     * تسجيل تقييم التوصية
     * 
     * @param feedbackDto Feedback data
     * @return ResponseEntity with updated recommendation data
     */
    @PostMapping("/feedback")
    public ResponseEntity<ApiResponse<RecommendationResponseDto>> recordRecommendationFeedback(
            @Valid @RequestBody RecommendationFeedbackDto feedbackDto) {
        
        log.info("Recording feedback for recommendation: {} with interaction: {}", 
                feedbackDto.getRecommendationId(), feedbackDto.getInteractionType());
        
        try {
            RecommendationResponseDto recommendation = aiRecommendationService.recordRecommendationFeedback(feedbackDto);
            return ResponseEntity.ok(new ApiResponse<>(true, "تم تسجيل التقييم بنجاح", recommendation));
        } catch (Exception e) {
            log.error("Error recording recommendation feedback: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new ApiResponse<>(false, e.getMessage(), null));
        }
    }

    /**
     * Get recommendation statistics
     * الحصول على إحصائيات التوصيات
     * 
     * @return ResponseEntity with recommendation statistics
     */
    @GetMapping("/statistics")
    public ResponseEntity<ApiResponse<AIRecommendationService.RecommendationStatisticsDto>> getRecommendationStatistics() {
        log.info("Getting recommendation statistics");
        
        try {
            AIRecommendationService.RecommendationStatisticsDto statistics = aiRecommendationService.getRecommendationStatistics();
            return ResponseEntity.ok(new ApiResponse<>(true, "تم الحصول على إحصائيات التوصيات", statistics));
        } catch (Exception e) {
            log.error("Error getting recommendation statistics: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse<>(false, "حدث خطأ في الحصول على الإحصائيات", null));
        }
    }

    /**
     * Get user recommendation statistics
     * الحصول على إحصائيات توصيات المستخدم
     * 
     * @param userId User ID
     * @return ResponseEntity with user recommendation statistics
     */
    @GetMapping("/user/{userId}/statistics")
    public ResponseEntity<ApiResponse<AIRecommendationService.UserRecommendationStatisticsDto>> getUserRecommendationStatistics(@PathVariable Long userId) {
        log.info("Getting recommendation statistics for user: {}", userId);
        
        try {
            AIRecommendationService.UserRecommendationStatisticsDto statistics = aiRecommendationService.getUserRecommendationStatistics(userId);
            return ResponseEntity.ok(new ApiResponse<>(true, "تم الحصول على إحصائيات توصيات المستخدم", statistics));
        } catch (Exception e) {
            log.error("Error getting user recommendation statistics: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse<>(false, "حدث خطأ في الحصول على إحصائيات التوصيات", null));
        }
    }

    /**
     * Get recommendation by ID
     * الحصول على توصية بالمعرف
     * 
     * @param id Recommendation ID
     * @return ResponseEntity with recommendation data
     */
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<RecommendationResponseDto>> getRecommendationById(@PathVariable Long id) {
        log.info("Getting recommendation by ID: {}", id);
        
        try {
            // TODO: Implement get recommendation by ID
            return ResponseEntity.ok(new ApiResponse<>(true, "تم الحصول على بيانات التوصية", null));
        } catch (Exception e) {
            log.error("Error getting recommendation by ID {}: {}", id, e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new ApiResponse<>(false, e.getMessage(), null));
        }
    }

    /**
     * Update recommendation status
     * تحديث حالة التوصية
     * 
     * @param id Recommendation ID
     * @param status New status
     * @return ResponseEntity with updated recommendation data
     */
    @PutMapping("/{id}/status")
    public ResponseEntity<ApiResponse<RecommendationResponseDto>> updateRecommendationStatus(
            @PathVariable Long id,
            @RequestParam String status) {
        
        log.info("Updating recommendation status for ID: {} to {}", id, status);
        
        try {
            // TODO: Implement update recommendation status
            return ResponseEntity.ok(new ApiResponse<>(true, "تم تحديث حالة التوصية بنجاح", null));
        } catch (Exception e) {
            log.error("Error updating recommendation status for ID {}: {}", id, e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new ApiResponse<>(false, e.getMessage(), null));
        }
    }

    /**
     * Delete recommendation
     * حذف التوصية
     * 
     * @param id Recommendation ID
     * @return ResponseEntity with deletion result
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<String>> deleteRecommendation(@PathVariable Long id) {
        log.info("Deleting recommendation: {}", id);
        
        try {
            // TODO: Implement delete recommendation
            return ResponseEntity.ok(new ApiResponse<>(true, "تم حذف التوصية بنجاح", "deleted"));
        } catch (Exception e) {
            log.error("Error deleting recommendation {}: {}", id, e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new ApiResponse<>(false, e.getMessage(), null));
        }
    }

    /**
     * Generic API Response Wrapper
     * غلاف استجابة API عام
     */
    public static class ApiResponse<T> {
        private boolean success;
        private String message;
        private T data;

        public ApiResponse(boolean success, String message, T data) {
            this.success = success;
            this.message = message;
            this.data = data;
        }

        // Getters and Setters
        public boolean isSuccess() { return success; }
        public void setSuccess(boolean success) { this.success = success; }
        
        public String getMessage() { return message; }
        public void setMessage(String message) { this.message = message; }
        
        public T getData() { return data; }
        public void setData(T data) { this.data = data; }
    }
}

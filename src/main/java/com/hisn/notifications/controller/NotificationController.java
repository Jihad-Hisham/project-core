package com.hisn.notifications.controller;

import com.hisn.notifications.dto.NotificationRequestDto;
import com.hisn.notifications.dto.NotificationResponseDto;
import com.hisn.notifications.service.NotificationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Notification Controller - متحكم الإشعارات
 * 
 * This controller handles all HTTP requests related to notification management
 * including creation, retrieval, and status updates.
 * 
 * @author Hisn Platform Team
 * @version 1.0
 */
@RestController
@RequestMapping("/notifications")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = "*")
public class NotificationController {

    private final NotificationService notificationService;

    /**
     * Create a new notification
     * إنشاء إشعار جديد
     * 
     * @param requestDto Notification request data
     * @return ResponseEntity with created notification data
     */
    @PostMapping
    public ResponseEntity<ApiResponse<NotificationResponseDto>> createNotification(
            @Valid @RequestBody NotificationRequestDto requestDto) {
        
        log.info("Received notification creation request for user: {} with type: {}", 
                requestDto.getUserId(), requestDto.getType());
        
        try {
            NotificationResponseDto notification = notificationService.createNotification(requestDto);
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(new ApiResponse<>(true, "تم إنشاء الإشعار بنجاح", notification));
        } catch (Exception e) {
            log.error("Error creating notification: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new ApiResponse<>(false, e.getMessage(), null));
        }
    }

    /**
     * Get notification by ID
     * الحصول على إشعار بالمعرف
     * 
     * @param id Notification ID
     * @return ResponseEntity with notification data
     */
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<NotificationResponseDto>> getNotificationById(@PathVariable Long id) {
        log.info("Getting notification by ID: {}", id);
        
        try {
            NotificationResponseDto notification = notificationService.getNotificationById(id);
            return ResponseEntity.ok(new ApiResponse<>(true, "تم الحصول على بيانات الإشعار", notification));
        } catch (Exception e) {
            log.error("Error getting notification by ID {}: {}", id, e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new ApiResponse<>(false, e.getMessage(), null));
        }
    }

    /**
     * Get user's notifications
     * الحصول على إشعارات المستخدم
     * 
     * @param userId User ID
     * @return ResponseEntity with list of user's notifications
     */
    @GetMapping("/user/{userId}")
    public ResponseEntity<ApiResponse<List<NotificationResponseDto>>> getUserNotifications(@PathVariable Long userId) {
        log.info("Getting notifications for user: {}", userId);
        
        try {
            List<NotificationResponseDto> notifications = notificationService.getUserNotifications(userId);
            return ResponseEntity.ok(new ApiResponse<>(true, "تم الحصول على إشعارات المستخدم", notifications));
        } catch (Exception e) {
            log.error("Error getting user notifications for ID {}: {}", userId, e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse<>(false, "حدث خطأ في الحصول على الإشعارات", null));
        }
    }

    /**
     * Get unread notifications for user
     * الحصول على الإشعارات غير المقروءة للمستخدم
     * 
     * @param userId User ID
     * @return ResponseEntity with list of unread notifications
     */
    @GetMapping("/user/{userId}/unread")
    public ResponseEntity<ApiResponse<List<NotificationResponseDto>>> getUnreadUserNotifications(@PathVariable Long userId) {
        log.info("Getting unread notifications for user: {}", userId);
        
        try {
            List<NotificationResponseDto> notifications = notificationService.getUnreadUserNotifications(userId);
            return ResponseEntity.ok(new ApiResponse<>(true, "تم الحصول على الإشعارات غير المقروءة", notifications));
        } catch (Exception e) {
            log.error("Error getting unread user notifications for ID {}: {}", userId, e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse<>(false, "حدث خطأ في الحصول على الإشعارات غير المقروءة", null));
        }
    }

    /**
     * Mark notification as read
     * وضع علامة على الإشعار كمقروء
     * 
     * @param notificationId Notification ID
     * @param userId User ID
     * @return ResponseEntity with updated notification data
     */
    @PutMapping("/{notificationId}/read")
    public ResponseEntity<ApiResponse<NotificationResponseDto>> markNotificationAsRead(
            @PathVariable Long notificationId,
            @RequestHeader("X-User-ID") Long userId) {
        
        log.info("Marking notification {} as read for user {}", notificationId, userId);
        
        try {
            NotificationResponseDto notification = notificationService.markNotificationAsRead(notificationId, userId);
            return ResponseEntity.ok(new ApiResponse<>(true, "تم وضع علامة على الإشعار كمقروء", notification));
        } catch (Exception e) {
            log.error("Error marking notification as read: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new ApiResponse<>(false, e.getMessage(), null));
        }
    }

    /**
     * Mark all notifications as read for user
     * وضع علامة على جميع الإشعارات كمقروءة للمستخدم
     * 
     * @param userId User ID
     * @return ResponseEntity with number of notifications marked as read
     */
    @PutMapping("/user/{userId}/read-all")
    public ResponseEntity<ApiResponse<Integer>> markAllNotificationsAsRead(@PathVariable Long userId) {
        log.info("Marking all notifications as read for user: {}", userId);
        
        try {
            int count = notificationService.markAllNotificationsAsRead(userId);
            return ResponseEntity.ok(new ApiResponse<>(true, "تم وضع علامة على جميع الإشعارات كمقروءة", count));
        } catch (Exception e) {
            log.error("Error marking all notifications as read: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse<>(false, "حدث خطأ في وضع علامة على الإشعارات", null));
        }
    }

    /**
     * Get notification statistics
     * الحصول على إحصائيات الإشعارات
     * 
     * @return ResponseEntity with notification statistics
     */
    @GetMapping("/statistics")
    public ResponseEntity<ApiResponse<NotificationService.NotificationStatisticsDto>> getNotificationStatistics() {
        log.info("Getting notification statistics");
        
        try {
            NotificationService.NotificationStatisticsDto statistics = notificationService.getNotificationStatistics();
            return ResponseEntity.ok(new ApiResponse<>(true, "تم الحصول على إحصائيات الإشعارات", statistics));
        } catch (Exception e) {
            log.error("Error getting notification statistics: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse<>(false, "حدث خطأ في الحصول على الإحصائيات", null));
        }
    }

    /**
     * Get user notification statistics
     * الحصول على إحصائيات إشعارات المستخدم
     * 
     * @param userId User ID
     * @return ResponseEntity with user notification statistics
     */
    @GetMapping("/user/{userId}/statistics")
    public ResponseEntity<ApiResponse<NotificationService.UserNotificationStatisticsDto>> getUserNotificationStatistics(@PathVariable Long userId) {
        log.info("Getting notification statistics for user: {}", userId);
        
        try {
            NotificationService.UserNotificationStatisticsDto statistics = notificationService.getUserNotificationStatistics(userId);
            return ResponseEntity.ok(new ApiResponse<>(true, "تم الحصول على إحصائيات إشعارات المستخدم", statistics));
        } catch (Exception e) {
            log.error("Error getting user notification statistics: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse<>(false, "حدث خطأ في الحصول على إحصائيات الإشعارات", null));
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

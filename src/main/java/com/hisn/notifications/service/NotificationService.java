package com.hisn.notifications.service;

import com.hisn.notifications.dto.NotificationRequestDto;
import com.hisn.notifications.dto.NotificationResponseDto;
import com.hisn.notifications.model.Notification;
import com.hisn.notifications.repository.NotificationRepository;
import com.hisn.users.model.User;
import com.hisn.users.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Notification Service - خدمة الإشعارات
 * 
 * This service handles all business logic related to notification management
 * including creation, sending, and processing.
 * 
 * @author Hisn Platform Team
 * @version 1.0
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final UserRepository userRepository;

    /**
     * Create a new notification
     * إنشاء إشعار جديد
     * 
     * @param requestDto Notification request data
     * @return NotificationResponseDto of created notification
     * @throws RuntimeException if user not found or invalid data
     */
    public NotificationResponseDto createNotification(NotificationRequestDto requestDto) {
        log.info("Creating new notification for user: {} with type: {}", 
                requestDto.getUserId(), requestDto.getType());

        // Validate user exists
        User user = userRepository.findById(requestDto.getUserId())
                .orElseThrow(() -> new RuntimeException("المستخدم غير موجود"));

        // Create notification
        Notification notification = new Notification();
        notification.setUser(user);
        notification.setTitle(requestDto.getTitle());
        notification.setMessage(requestDto.getMessage());
        notification.setType(Notification.NotificationType.valueOf(requestDto.getType()));
        notification.setPriority(Notification.NotificationPriority.valueOf(requestDto.getPriority()));
        notification.setDeliveryMethod(Notification.DeliveryMethod.valueOf(requestDto.getDeliveryMethod()));
        notification.setRelatedEntityType(requestDto.getRelatedEntityType());
        notification.setRelatedEntityId(requestDto.getRelatedEntityId());
        notification.setActionUrl(requestDto.getActionUrl());
        notification.setImageUrl(requestDto.getImageUrl());
        notification.setIcon(requestDto.getIcon());
        notification.setColor(requestDto.getColor());
        notification.setScheduledAt(requestDto.getScheduledAt());
        notification.setExpiresAt(requestDto.getExpiresAt());
        notification.setMetadata(requestDto.getMetadata());
        notification.setStatus(Notification.NotificationStatus.PENDING);
        notification.setCreatedAt(LocalDateTime.now());

        Notification savedNotification = notificationRepository.save(notification);
        log.info("Notification created successfully with ID: {}", savedNotification.getId());

        // Send notification if not scheduled
        if (notification.shouldBeSentNow()) {
            sendNotificationAsync(savedNotification);
        }

        return NotificationResponseDto.fromNotification(savedNotification);
    }

    /**
     * Get notification by ID
     * الحصول على إشعار بالمعرف
     * 
     * @param id Notification ID
     * @return NotificationResponseDto
     * @throws RuntimeException if notification not found
     */
    public NotificationResponseDto getNotificationById(Long id) {
        log.info("Getting notification by ID: {}", id);

        Notification notification = notificationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("الإشعار غير موجود"));

        return NotificationResponseDto.fromNotification(notification);
    }

    /**
     * Get user's notifications
     * الحصول على إشعارات المستخدم
     * 
     * @param userId User ID
     * @return List of user's notifications
     */
    public List<NotificationResponseDto> getUserNotifications(Long userId) {
        log.info("Getting notifications for user: {}", userId);

        List<Notification> notifications = notificationRepository.findByUserIdOrderByCreatedAtDesc(userId);
        return notifications.stream()
                .map(NotificationResponseDto::fromNotification)
                .collect(Collectors.toList());
    }

    /**
     * Get unread notifications for user
     * الحصول على الإشعارات غير المقروءة للمستخدم
     * 
     * @param userId User ID
     * @return List of unread notifications
     */
    public List<NotificationResponseDto> getUnreadUserNotifications(Long userId) {
        log.info("Getting unread notifications for user: {}", userId);

        List<Notification> notifications = notificationRepository.findUnreadNotificationsByUserId(userId);
        return notifications.stream()
                .map(NotificationResponseDto::fromNotification)
                .collect(Collectors.toList());
    }

    /**
     * Mark notification as read
     * وضع علامة على الإشعار كمقروء
     * 
     * @param notificationId Notification ID
     * @param userId User ID
     * @return NotificationResponseDto of updated notification
     * @throws RuntimeException if notification not found or unauthorized
     */
    public NotificationResponseDto markNotificationAsRead(Long notificationId, Long userId) {
        log.info("Marking notification {} as read for user {}", notificationId, userId);

        Notification notification = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new RuntimeException("الإشعار غير موجود"));

        if (!notification.getUser().getId().equals(userId)) {
            throw new RuntimeException("ليس لديك صلاحية للوصول إلى هذا الإشعار");
        }

        if (notification.isRead()) {
            throw new RuntimeException("الإشعار مقروء بالفعل");
        }

        notification.setStatus(Notification.NotificationStatus.READ);
        notification.setReadAt(LocalDateTime.now());
        notification.setUpdatedAt(LocalDateTime.now());

        Notification updatedNotification = notificationRepository.save(notification);
        log.info("Notification marked as read successfully: {}", notificationId);

        return NotificationResponseDto.fromNotification(updatedNotification);
    }

    /**
     * Mark all notifications as read for user
     * وضع علامة على جميع الإشعارات كمقروءة للمستخدم
     * 
     * @param userId User ID
     * @return Number of notifications marked as read
     */
    public int markAllNotificationsAsRead(Long userId) {
        log.info("Marking all notifications as read for user: {}", userId);

        List<Notification> unreadNotifications = notificationRepository.findUnreadNotificationsByUserId(userId);
        
        for (Notification notification : unreadNotifications) {
            notification.setStatus(Notification.NotificationStatus.READ);
            notification.setReadAt(LocalDateTime.now());
            notification.setUpdatedAt(LocalDateTime.now());
        }

        notificationRepository.saveAll(unreadNotifications);
        log.info("Marked {} notifications as read for user: {}", unreadNotifications.size(), userId);

        return unreadNotifications.size();
    }

    /**
     * Get notification statistics
     * الحصول على إحصائيات الإشعارات
     * 
     * @return Notification statistics
     */
    public NotificationStatisticsDto getNotificationStatistics() {
        log.info("Getting notification statistics");

        long totalNotifications = notificationRepository.count();
        long pendingNotifications = notificationRepository.countByStatus(Notification.NotificationStatus.PENDING);
        long sentNotifications = notificationRepository.countByStatus(Notification.NotificationStatus.SENT);
        long readNotifications = notificationRepository.countByStatus(Notification.NotificationStatus.READ);
        long failedNotifications = notificationRepository.countByStatus(Notification.NotificationStatus.FAILED);

        return new NotificationStatisticsDto(totalNotifications, pendingNotifications, sentNotifications, 
                                           readNotifications, failedNotifications);
    }

    /**
     * Get user notification statistics
     * الحصول على إحصائيات إشعارات المستخدم
     * 
     * @param userId User ID
     * @return User notification statistics
     */
    public UserNotificationStatisticsDto getUserNotificationStatistics(Long userId) {
        log.info("Getting notification statistics for user: {}", userId);

        long totalNotifications = notificationRepository.countByUser(userRepository.findById(userId).orElse(null));
        long unreadNotifications = notificationRepository.countUnreadNotificationsByUserId(userId);
        long readNotifications = totalNotifications - unreadNotifications;

        return new UserNotificationStatisticsDto(totalNotifications, unreadNotifications, readNotifications);
    }

    /**
     * Send notification asynchronously
     * إرسال الإشعار بشكل غير متزامن
     * 
     * @param notification Notification entity
     */
    @Async
    public void sendNotificationAsync(Notification notification) {
        log.info("Sending notification asynchronously: {}", notification.getId());

        try {
            // Send notification based on delivery method
            switch (notification.getDeliveryMethod()) {
                case IN_APP:
                    sendInAppNotification(notification);
                    break;
                case EMAIL:
                    sendEmailNotification(notification);
                    break;
                case SMS:
                    sendSmsNotification(notification);
                    break;
                case PUSH:
                    sendPushNotification(notification);
                    break;
                case WHATSAPP:
                    sendWhatsAppNotification(notification);
                    break;
                case TELEGRAM:
                    sendTelegramNotification(notification);
                    break;
                default:
                    throw new RuntimeException("طريقة التسليم غير مدعومة");
            }

            // Update notification status
            notification.setStatus(Notification.NotificationStatus.SENT);
            notification.setSentAt(LocalDateTime.now());
            notification.setUpdatedAt(LocalDateTime.now());
            notificationRepository.save(notification);

            log.info("Notification sent successfully: {}", notification.getId());
        } catch (Exception e) {
            log.error("Error sending notification {}: {}", notification.getId(), e.getMessage());
            
            // Update notification status to failed
            notification.setStatus(Notification.NotificationStatus.FAILED);
            notification.setFailedAt(LocalDateTime.now());
            notification.setFailureReason(e.getMessage());
            notification.setRetryCount(notification.getRetryCount() + 1);
            notification.setUpdatedAt(LocalDateTime.now());
            notificationRepository.save(notification);
        }
    }

    /**
     * Process pending notifications (scheduled task)
     * معالجة الإشعارات المعلقة (مهمة مجدولة)
     */
    @Scheduled(fixedRate = 60000) // Run every minute
    public void processPendingNotifications() {
        log.debug("Processing pending notifications");

        List<Notification> pendingNotifications = notificationRepository.findPendingNotifications(LocalDateTime.now());
        
        for (Notification notification : pendingNotifications) {
            sendNotificationAsync(notification);
        }

        log.debug("Processed {} pending notifications", pendingNotifications.size());
    }

    /**
     * Retry failed notifications (scheduled task)
     * إعادة محاولة الإشعارات الفاشلة (مهمة مجدولة)
     */
    @Scheduled(fixedRate = 300000) // Run every 5 minutes
    public void retryFailedNotifications() {
        log.debug("Retrying failed notifications");

        List<Notification> failedNotifications = notificationRepository.findFailedNotificationsForRetry();
        
        for (Notification notification : failedNotifications) {
            if (notification.canBeRetried()) {
                sendNotificationAsync(notification);
            }
        }

        log.debug("Retried {} failed notifications", failedNotifications.size());
    }

    /**
     * Clean up expired notifications (scheduled task)
     * تنظيف الإشعارات المنتهية الصلاحية (مهمة مجدولة)
     */
    @Scheduled(fixedRate = 3600000) // Run every hour
    public void cleanupExpiredNotifications() {
        log.debug("Cleaning up expired notifications");

        List<Notification> expiredNotifications = notificationRepository.findExpiredNotifications(LocalDateTime.now());
        
        for (Notification notification : expiredNotifications) {
            notification.setStatus(Notification.NotificationStatus.EXPIRED);
            notification.setUpdatedAt(LocalDateTime.now());
        }

        notificationRepository.saveAll(expiredNotifications);
        log.debug("Cleaned up {} expired notifications", expiredNotifications.size());
    }

    // Private methods for different delivery methods

    private void sendInAppNotification(Notification notification) {
        // TODO: Implement in-app notification logic
        log.info("Sending in-app notification: {}", notification.getId());
    }

    private void sendEmailNotification(Notification notification) {
        // TODO: Implement email notification logic
        log.info("Sending email notification: {}", notification.getId());
    }

    private void sendSmsNotification(Notification notification) {
        // TODO: Implement SMS notification logic
        log.info("Sending SMS notification: {}", notification.getId());
    }

    private void sendPushNotification(Notification notification) {
        // TODO: Implement push notification logic
        log.info("Sending push notification: {}", notification.getId());
    }

    private void sendWhatsAppNotification(Notification notification) {
        // TODO: Implement WhatsApp notification logic
        log.info("Sending WhatsApp notification: {}", notification.getId());
    }

    private void sendTelegramNotification(Notification notification) {
        // TODO: Implement Telegram notification logic
        log.info("Sending Telegram notification: {}", notification.getId());
    }

    /**
     * Notification Statistics DTO
     */
    public static class NotificationStatisticsDto {
        private final long totalNotifications;
        private final long pendingNotifications;
        private final long sentNotifications;
        private final long readNotifications;
        private final long failedNotifications;

        public NotificationStatisticsDto(long totalNotifications, long pendingNotifications, 
                                       long sentNotifications, long readNotifications, long failedNotifications) {
            this.totalNotifications = totalNotifications;
            this.pendingNotifications = pendingNotifications;
            this.sentNotifications = sentNotifications;
            this.readNotifications = readNotifications;
            this.failedNotifications = failedNotifications;
        }

        // Getters
        public long getTotalNotifications() { return totalNotifications; }
        public long getPendingNotifications() { return pendingNotifications; }
        public long getSentNotifications() { return sentNotifications; }
        public long getReadNotifications() { return readNotifications; }
        public long getFailedNotifications() { return failedNotifications; }
    }

    /**
     * User Notification Statistics DTO
     */
    public static class UserNotificationStatisticsDto {
        private final long totalNotifications;
        private final long unreadNotifications;
        private final long readNotifications;

        public UserNotificationStatisticsDto(long totalNotifications, long unreadNotifications, long readNotifications) {
            this.totalNotifications = totalNotifications;
            this.unreadNotifications = unreadNotifications;
            this.readNotifications = readNotifications;
        }

        // Getters
        public long getTotalNotifications() { return totalNotifications; }
        public long getUnreadNotifications() { return unreadNotifications; }
        public long getReadNotifications() { return readNotifications; }
    }
}

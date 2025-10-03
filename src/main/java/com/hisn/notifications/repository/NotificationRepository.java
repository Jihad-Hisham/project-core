package com.hisn.notifications.repository;

import com.hisn.notifications.model.Notification;
import com.hisn.users.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Notification Repository Interface - واجهة مستودع الإشعارات
 * 
 * This repository provides data access methods for Notification entities.
 * Includes custom queries for finding notifications by various criteria.
 * 
 * @author Hisn Platform Team
 * @version 1.0
 */
@Repository
public interface NotificationRepository extends JpaRepository<Notification, Long> {

    /**
     * Find notifications by user
     * البحث عن الإشعارات حسب المستخدم
     * 
     * @param user User entity
     * @return List of user's notifications
     */
    List<Notification> findByUserOrderByCreatedAtDesc(User user);

    /**
     * Find notifications by user ID
     * البحث عن الإشعارات حسب معرف المستخدم
     * 
     * @param userId User ID
     * @return List of user's notifications
     */
    @Query("SELECT n FROM Notification n WHERE n.user.id = :userId ORDER BY n.createdAt DESC")
    List<Notification> findByUserIdOrderByCreatedAtDesc(@Param("userId") Long userId);

    /**
     * Find unread notifications by user
     * البحث عن الإشعارات غير المقروءة حسب المستخدم
     * 
     * @param userId User ID
     * @return List of unread notifications
     */
    @Query("SELECT n FROM Notification n WHERE n.user.id = :userId AND n.status = 'SENT' AND n.readAt IS NULL ORDER BY n.createdAt DESC")
    List<Notification> findUnreadNotificationsByUserId(@Param("userId") Long userId);

    /**
     * Find notifications by type
     * البحث عن الإشعارات حسب النوع
     * 
     * @param type Notification type
     * @return List of notifications with specified type
     */
    List<Notification> findByTypeOrderByCreatedAtDesc(Notification.NotificationType type);

    /**
     * Find notifications by status
     * البحث عن الإشعارات حسب الحالة
     * 
     * @param status Notification status
     * @return List of notifications with specified status
     */
    List<Notification> findByStatusOrderByCreatedAtDesc(Notification.NotificationStatus status);

    /**
     * Find notifications by priority
     * البحث عن الإشعارات حسب الأولوية
     * 
     * @param priority Notification priority
     * @return List of notifications with specified priority
     */
    List<Notification> findByPriorityOrderByCreatedAtDesc(Notification.NotificationPriority priority);

    /**
     * Find notifications by delivery method
     * البحث عن الإشعارات حسب طريقة التسليم
     * 
     * @param deliveryMethod Delivery method
     * @return List of notifications with specified delivery method
     */
    List<Notification> findByDeliveryMethodOrderByCreatedAtDesc(Notification.DeliveryMethod deliveryMethod);

    /**
     * Find notifications by user and type
     * البحث عن الإشعارات حسب المستخدم والنوع
     * 
     * @param userId User ID
     * @param type Notification type
     * @return List of user's notifications with specified type
     */
    @Query("SELECT n FROM Notification n WHERE n.user.id = :userId AND n.type = :type ORDER BY n.createdAt DESC")
    List<Notification> findByUserIdAndTypeOrderByCreatedAtDesc(@Param("userId") Long userId, 
                                                              @Param("type") Notification.NotificationType type);

    /**
     * Find notifications by user and status
     * البحث عن الإشعارات حسب المستخدم والحالة
     * 
     * @param userId User ID
     * @param status Notification status
     * @return List of user's notifications with specified status
     */
    @Query("SELECT n FROM Notification n WHERE n.user.id = :userId AND n.status = :status ORDER BY n.createdAt DESC")
    List<Notification> findByUserIdAndStatusOrderByCreatedAtDesc(@Param("userId") Long userId, 
                                                                @Param("status") Notification.NotificationStatus status);

    /**
     * Find high priority notifications by user
     * البحث عن الإشعارات عالية الأولوية حسب المستخدم
     * 
     * @param userId User ID
     * @return List of high priority notifications
     */
    @Query("SELECT n FROM Notification n WHERE n.user.id = :userId AND n.priority IN ('HIGH', 'URGENT') ORDER BY n.createdAt DESC")
    List<Notification> findHighPriorityNotificationsByUserId(@Param("userId") Long userId);

    /**
     * Find notifications by related entity
     * البحث عن الإشعارات حسب الكيان المرتبط
     * 
     * @param entityType Entity type
     * @param entityId Entity ID
     * @return List of notifications for specified entity
     */
    @Query("SELECT n FROM Notification n WHERE n.relatedEntityType = :entityType AND n.relatedEntityId = :entityId ORDER BY n.createdAt DESC")
    List<Notification> findByRelatedEntityOrderByCreatedAtDesc(@Param("entityType") String entityType, 
                                                              @Param("entityId") Long entityId);

    /**
     * Find pending notifications
     * البحث عن الإشعارات المعلقة
     * 
     * @return List of pending notifications
     */
    @Query("SELECT n FROM Notification n WHERE n.status = 'PENDING' AND (n.scheduledAt IS NULL OR n.scheduledAt <= :now) ORDER BY n.priority DESC, n.createdAt ASC")
    List<Notification> findPendingNotifications(@Param("now") LocalDateTime now);

    /**
     * Find failed notifications for retry
     * البحث عن الإشعارات الفاشلة لإعادة المحاولة
     * 
     * @return List of failed notifications that can be retried
     */
    @Query("SELECT n FROM Notification n WHERE n.status = 'FAILED' AND n.retryCount < n.maxRetries ORDER BY n.createdAt ASC")
    List<Notification> findFailedNotificationsForRetry();

    /**
     * Find expired notifications
     * البحث عن الإشعارات المنتهية الصلاحية
     * 
     * @param now Current time
     * @return List of expired notifications
     */
    @Query("SELECT n FROM Notification n WHERE n.expiresAt IS NOT NULL AND n.expiresAt < :now AND n.status IN ('PENDING', 'SENT')")
    List<Notification> findExpiredNotifications(@Param("now") LocalDateTime now);

    /**
     * Find notifications by date range
     * البحث عن الإشعارات حسب نطاق التاريخ
     * 
     * @param startDate Start date
     * @param endDate End date
     * @return List of notifications in date range
     */
    @Query("SELECT n FROM Notification n WHERE n.createdAt BETWEEN :startDate AND :endDate ORDER BY n.createdAt DESC")
    List<Notification> findNotificationsByDateRange(@Param("startDate") LocalDateTime startDate, 
                                                   @Param("endDate") LocalDateTime endDate);

    /**
     * Find notifications by user and date range
     * البحث عن الإشعارات حسب المستخدم ونطاق التاريخ
     * 
     * @param userId User ID
     * @param startDate Start date
     * @param endDate End date
     * @return List of user's notifications in date range
     */
    @Query("SELECT n FROM Notification n WHERE n.user.id = :userId AND n.createdAt BETWEEN :startDate AND :endDate ORDER BY n.createdAt DESC")
    List<Notification> findNotificationsByUserIdAndDateRange(@Param("userId") Long userId, 
                                                            @Param("startDate") LocalDateTime startDate, 
                                                            @Param("endDate") LocalDateTime endDate);

    /**
     * Count unread notifications by user
     * عدد الإشعارات غير المقروءة حسب المستخدم
     * 
     * @param userId User ID
     * @return Number of unread notifications
     */
    @Query("SELECT COUNT(n) FROM Notification n WHERE n.user.id = :userId AND n.status = 'SENT' AND n.readAt IS NULL")
    long countUnreadNotificationsByUserId(@Param("userId") Long userId);

    /**
     * Count notifications by type
     * عدد الإشعارات حسب النوع
     * 
     * @param type Notification type
     * @return Number of notifications with specified type
     */
    long countByType(Notification.NotificationType type);

    /**
     * Count notifications by status
     * عدد الإشعارات حسب الحالة
     * 
     * @param status Notification status
     * @return Number of notifications with specified status
     */
    long countByStatus(Notification.NotificationStatus status);

    /**
     * Count notifications by user
     * عدد الإشعارات حسب المستخدم
     * 
     * @param user User entity
     * @return Number of user's notifications
     */
    long countByUser(User user);

    /**
     * Count notifications by delivery method
     * عدد الإشعارات حسب طريقة التسليم
     * 
     * @param deliveryMethod Delivery method
     * @return Number of notifications with specified delivery method
     */
    long countByDeliveryMethod(Notification.DeliveryMethod deliveryMethod);

    /**
     * Find notifications by title
     * البحث عن الإشعارات حسب العنوان
     * 
     * @param title Notification title
     * @return List of notifications with specified title
     */
    @Query("SELECT n FROM Notification n WHERE LOWER(n.title) LIKE LOWER(CONCAT('%', :title, '%')) ORDER BY n.createdAt DESC")
    List<Notification> findByTitleContaining(@Param("title") String title);

    /**
     * Find notifications by message
     * البحث عن الإشعارات حسب الرسالة
     * 
     * @param message Notification message
     * @return List of notifications with specified message
     */
    @Query("SELECT n FROM Notification n WHERE LOWER(n.message) LIKE LOWER(CONCAT('%', :message, '%')) ORDER BY n.createdAt DESC")
    List<Notification> findByMessageContaining(@Param("message") String message);

    /**
     * Find notifications scheduled for specific time
     * البحث عن الإشعارات المجدولة لوقت محدد
     * 
     * @param scheduledTime Scheduled time
     * @return List of notifications scheduled for specified time
     */
    @Query("SELECT n FROM Notification n WHERE n.scheduledAt = :scheduledTime ORDER BY n.priority DESC, n.createdAt ASC")
    List<Notification> findByScheduledAt(@Param("scheduledTime") LocalDateTime scheduledTime);

    /**
     * Find notifications by metadata
     * البحث عن الإشعارات حسب البيانات الوصفية
     * 
     * @param metadataKey Metadata key
     * @param metadataValue Metadata value
     * @return List of notifications with specified metadata
     */
    @Query("SELECT n FROM Notification n WHERE n.metadata LIKE %:metadataKey% AND n.metadata LIKE %:metadataValue% ORDER BY n.createdAt DESC")
    List<Notification> findByMetadataContaining(@Param("metadataKey") String metadataKey, 
                                               @Param("metadataValue") String metadataValue);
}

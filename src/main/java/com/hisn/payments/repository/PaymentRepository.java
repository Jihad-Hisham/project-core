package com.hisn.payments.repository;

import com.hisn.payments.model.Payment;
import com.hisn.users.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Payment Repository Interface - واجهة مستودع المدفوعات
 * 
 * This repository provides data access methods for Payment entities.
 * Includes custom queries for finding payments by various criteria.
 * 
 * @author Hisn Platform Team
 * @version 1.0
 */
@Repository
public interface PaymentRepository extends JpaRepository<Payment, Long> {

    /**
     * Find payment by booking
     * البحث عن الدفع حسب الحجز
     * 
     * @param bookingId Booking ID
     * @return Optional containing payment if found
     */
    @Query("SELECT p FROM Payment p WHERE p.booking.id = :bookingId")
    Optional<Payment> findByBookingId(@Param("bookingId") Long bookingId);

    /**
     * Find payments by user
     * البحث عن المدفوعات حسب المستخدم
     * 
     * @param user User entity
     * @return List of user's payments
     */
    List<Payment> findByUserOrderByCreatedAtDesc(User user);

    /**
     * Find payments by user ID
     * البحث عن المدفوعات حسب معرف المستخدم
     * 
     * @param userId User ID
     * @return List of user's payments
     */
    @Query("SELECT p FROM Payment p WHERE p.user.id = :userId ORDER BY p.createdAt DESC")
    List<Payment> findByUserIdOrderByCreatedAtDesc(@Param("userId") Long userId);

    /**
     * Find payments by status
     * البحث عن المدفوعات حسب الحالة
     * 
     * @param status Payment status
     * @return List of payments with specified status
     */
    List<Payment> findByStatusOrderByCreatedAtDesc(Payment.PaymentStatus status);

    /**
     * Find payments by payment method
     * البحث عن المدفوعات حسب طريقة الدفع
     * 
     * @param paymentMethod Payment method
     * @return List of payments with specified method
     */
    List<Payment> findByPaymentMethodOrderByCreatedAtDesc(Payment.PaymentMethod paymentMethod);

    /**
     * Find payments by transaction ID
     * البحث عن الدفع حسب معرف المعاملة
     * 
     * @param transactionId Transaction ID
     * @return Optional containing payment if found
     */
    Optional<Payment> findByTransactionId(String transactionId);

    /**
     * Find payments by gateway transaction ID
     * البحث عن الدفع حسب معرف معاملة البوابة
     * 
     * @param gatewayTransactionId Gateway transaction ID
     * @return Optional containing payment if found
     */
    Optional<Payment> findByGatewayTransactionId(String gatewayTransactionId);

    /**
     * Find successful payments by user
     * البحث عن المدفوعات الناجحة حسب المستخدم
     * 
     * @param userId User ID
     * @return List of successful payments
     */
    @Query("SELECT p FROM Payment p WHERE p.user.id = :userId AND p.status = 'COMPLETED' ORDER BY p.createdAt DESC")
    List<Payment> findSuccessfulPaymentsByUserId(@Param("userId") Long userId);

    /**
     * Find failed payments by user
     * البحث عن المدفوعات الفاشلة حسب المستخدم
     * 
     * @param userId User ID
     * @return List of failed payments
     */
    @Query("SELECT p FROM Payment p WHERE p.user.id = :userId AND p.status = 'FAILED' ORDER BY p.createdAt DESC")
    List<Payment> findFailedPaymentsByUserId(@Param("userId") Long userId);

    /**
     * Find pending payments by user
     * البحث عن المدفوعات المعلقة حسب المستخدم
     * 
     * @param userId User ID
     * @return List of pending payments
     */
    @Query("SELECT p FROM Payment p WHERE p.user.id = :userId AND p.status = 'PENDING' ORDER BY p.createdAt DESC")
    List<Payment> findPendingPaymentsByUserId(@Param("userId") Long userId);

    /**
     * Find refunded payments by user
     * البحث عن المدفوعات المستردة حسب المستخدم
     * 
     * @param userId User ID
     * @return List of refunded payments
     */
    @Query("SELECT p FROM Payment p WHERE p.user.id = :userId AND p.status = 'REFUNDED' ORDER BY p.createdAt DESC")
    List<Payment> findRefundedPaymentsByUserId(@Param("userId") Long userId);

    /**
     * Find payments by date range
     * البحث عن المدفوعات حسب نطاق التاريخ
     * 
     * @param startDate Start date
     * @param endDate End date
     * @return List of payments in date range
     */
    @Query("SELECT p FROM Payment p WHERE p.createdAt BETWEEN :startDate AND :endDate ORDER BY p.createdAt DESC")
    List<Payment> findPaymentsByDateRange(@Param("startDate") LocalDateTime startDate, 
                                         @Param("endDate") LocalDateTime endDate);

    /**
     * Find payments by amount range
     * البحث عن المدفوعات حسب نطاق المبلغ
     * 
     * @param minAmount Minimum amount
     * @param maxAmount Maximum amount
     * @return List of payments within amount range
     */
    @Query("SELECT p FROM Payment p WHERE p.amount BETWEEN :minAmount AND :maxAmount ORDER BY p.createdAt DESC")
    List<Payment> findPaymentsByAmountRange(@Param("minAmount") java.math.BigDecimal minAmount, 
                                           @Param("maxAmount") java.math.BigDecimal maxAmount);

    /**
     * Find expired payments
     * البحث عن المدفوعات المنتهية الصلاحية
     * 
     * @param now Current time
     * @return List of expired payments
     */
    @Query("SELECT p FROM Payment p WHERE p.status = 'PENDING' AND p.expiresAt < :now")
    List<Payment> findExpiredPayments(@Param("now") LocalDateTime now);

    /**
     * Find payments that can be refunded
     * البحث عن المدفوعات القابلة للاسترداد
     * 
     * @return List of refundable payments
     */
    @Query("SELECT p FROM Payment p WHERE p.status = 'COMPLETED' AND p.refundAmount IS NULL")
    List<Payment> findRefundablePayments();

    /**
     * Count payments by status
     * عدد المدفوعات حسب الحالة
     * 
     * @param status Payment status
     * @return Number of payments with specified status
     */
    long countByStatus(Payment.PaymentStatus status);

    /**
     * Count payments by user
     * عدد المدفوعات حسب المستخدم
     * 
     * @param user User entity
     * @return Number of user's payments
     */
    long countByUser(User user);

    /**
     * Count payments by payment method
     * عدد المدفوعات حسب طريقة الدفع
     * 
     * @param paymentMethod Payment method
     * @return Number of payments with specified method
     */
    long countByPaymentMethod(Payment.PaymentMethod paymentMethod);

    /**
     * Calculate total amount by user
     * حساب إجمالي المبلغ حسب المستخدم
     * 
     * @param userId User ID
     * @return Total amount of user's payments
     */
    @Query("SELECT COALESCE(SUM(p.amount), 0) FROM Payment p WHERE p.user.id = :userId AND p.status = 'COMPLETED'")
    java.math.BigDecimal calculateTotalAmountByUserId(@Param("userId") Long userId);

    /**
     * Calculate total platform fees
     * حساب إجمالي رسوم المنصة
     * 
     * @return Total platform fees
     */
    @Query("SELECT COALESCE(SUM(p.platformFee), 0) FROM Payment p WHERE p.status = 'COMPLETED'")
    java.math.BigDecimal calculateTotalPlatformFees();

    /**
     * Calculate total expert earnings
     * حساب إجمالي أرباح المختصين
     * 
     * @return Total expert earnings
     */
    @Query("SELECT COALESCE(SUM(p.expertAmount), 0) FROM Payment p WHERE p.status = 'COMPLETED'")
    java.math.BigDecimal calculateTotalExpertEarnings();

    /**
     * Find payments by gateway status
     * البحث عن المدفوعات حسب حالة البوابة
     * 
     * @param gatewayStatus Gateway status
     * @return List of payments with specified gateway status
     */
    List<Payment> findByGatewayStatusOrderByCreatedAtDesc(String gatewayStatus);

    /**
     * Find payments by failure reason
     * البحث عن المدفوعات حسب سبب الفشل
     * 
     * @param failureReason Failure reason
     * @return List of payments with specified failure reason
     */
    @Query("SELECT p FROM Payment p WHERE p.failureReason LIKE %:failureReason% ORDER BY p.createdAt DESC")
    List<Payment> findByFailureReasonContaining(@Param("failureReason") String failureReason);

    /**
     * Find payments for refund processing
     * البحث عن المدفوعات لمعالجة الاسترداد
     * 
     * @return List of payments that need refund processing
     */
    @Query("SELECT p FROM Payment p WHERE p.status = 'COMPLETED' AND p.refundAmount IS NOT NULL AND p.refundTransactionId IS NULL")
    List<Payment> findPaymentsForRefundProcessing();
}

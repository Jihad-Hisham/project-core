package com.hisn.payments.model;

import com.hisn.bookings.model.Booking;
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
 * Payment Entity - نموذج الدفع
 * 
 * This entity represents payment transactions for bookings.
 * Includes payment methods, status, and transaction details.
 * 
 * @author Hisn Platform Team
 * @version 1.0
 */
@Entity
@Table(name = "payments")
@Data
@NoArgsConstructor
@AllArgsConstructor
@EntityListeners(AuditingEntityListener.class)
public class Payment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "booking_id", nullable = false)
    @NotNull(message = "الحجز مطلوب")
    private Booking booking;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    @NotNull(message = "المستخدم مطلوب")
    private User user;

    @Column(name = "amount", nullable = false, precision = 10, scale = 2)
    private BigDecimal amount;

    @Column(name = "currency", nullable = false, length = 3)
    private String currency = "SAR";

    @Column(name = "payment_method", nullable = false)
    @Enumerated(EnumType.STRING)
    private PaymentMethod paymentMethod;

    @Column(name = "status", nullable = false)
    @Enumerated(EnumType.STRING)
    private PaymentStatus status = PaymentStatus.PENDING;

    @Column(name = "transaction_id")
    private String transactionId;

    @Column(name = "gateway_transaction_id")
    private String gatewayTransactionId;

    @Column(name = "gateway_response", length = 2000)
    private String gatewayResponse;

    @Column(name = "gateway_status")
    private String gatewayStatus;

    @Column(name = "failure_reason", length = 500)
    private String failureReason;

    @Column(name = "refund_amount", precision = 10, scale = 2)
    private BigDecimal refundAmount;

    @Column(name = "refund_reason", length = 500)
    private String refundReason;

    @Column(name = "refund_transaction_id")
    private String refundTransactionId;

    @Column(name = "refunded_at")
    private LocalDateTime refundedAt;

    @Column(name = "processed_at")
    private LocalDateTime processedAt;

    @Column(name = "expires_at")
    private LocalDateTime expiresAt;

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    // Payment gateway specific fields
    @Column(name = "gateway_payment_url")
    private String gatewayPaymentUrl;

    @Column(name = "gateway_approval_url")
    private String gatewayApprovalUrl;

    @Column(name = "gateway_token")
    private String gatewayToken;

    @Column(name = "gateway_payer_id")
    private String gatewayPayerId;

    // Commission and fees
    @Column(name = "platform_fee", precision = 10, scale = 2)
    private BigDecimal platformFee;

    @Column(name = "expert_amount", precision = 10, scale = 2)
    private BigDecimal expertAmount;

    @Column(name = "tax_amount", precision = 10, scale = 2)
    private BigDecimal taxAmount;

    /**
     * Calculate platform fee (5% of amount)
     * حساب رسوم المنصة
     */
    @PrePersist
    @PreUpdate
    public void calculateFees() {
        if (amount != null) {
            this.platformFee = amount.multiply(new BigDecimal("0.05")); // 5% platform fee
            this.expertAmount = amount.subtract(platformFee);
            this.taxAmount = amount.multiply(new BigDecimal("0.15")); // 15% VAT
        }
    }

    /**
     * Check if payment is successful
     * التحقق من نجاح الدفع
     * 
     * @return true if payment is successful
     */
    public boolean isSuccessful() {
        return status == PaymentStatus.COMPLETED;
    }

    /**
     * Check if payment is pending
     * التحقق من أن الدفع في الانتظار
     * 
     * @return true if payment is pending
     */
    public boolean isPending() {
        return status == PaymentStatus.PENDING;
    }

    /**
     * Check if payment is failed
     * التحقق من فشل الدفع
     * 
     * @return true if payment is failed
     */
    public boolean isFailed() {
        return status == PaymentStatus.FAILED;
    }

    /**
     * Check if payment is refunded
     * التحقق من استرداد الدفع
     * 
     * @return true if payment is refunded
     */
    public boolean isRefunded() {
        return status == PaymentStatus.REFUNDED;
    }

    /**
     * Check if payment is expired
     * التحقق من انتهاء صلاحية الدفع
     * 
     * @return true if payment is expired
     */
    public boolean isExpired() {
        return expiresAt != null && LocalDateTime.now().isAfter(expiresAt);
    }

    /**
     * Check if payment can be refunded
     * التحقق من إمكانية استرداد الدفع
     * 
     * @return true if payment can be refunded
     */
    public boolean canBeRefunded() {
        return isSuccessful() && !isRefunded() && 
               booking.getStatus() == com.hisn.bookings.model.Booking.BookingStatus.CANCELLED;
    }
}

/**
 * Payment Method Enum - طرق الدفع
 */
enum PaymentMethod {
    CREDIT_CARD,    // بطاقة ائتمان
    DEBIT_CARD,     // بطاقة خصم
    PAYPAL,         // باي بال
    STRIPE,         // سترايب
    BANK_TRANSFER,  // تحويل بنكي
    WALLET,         // محفظة إلكترونية
    CASH           // نقدي
}

/**
 * Payment Status Enum - حالات الدفع
 */
enum PaymentStatus {
    PENDING,        // في الانتظار
    PROCESSING,     // قيد المعالجة
    COMPLETED,      // مكتمل
    FAILED,         // فشل
    CANCELLED,      // ملغي
    REFUNDED,       // مسترد
    EXPIRED,        // منتهي الصلاحية
    PARTIALLY_REFUNDED // مسترد جزئياً
}

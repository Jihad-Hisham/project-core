package com.hisn.payments.dto;

import com.hisn.payments.model.Payment;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Payment Response DTO - نموذج استجابة الدفع
 * 
 * This DTO is used for payment data responses.
 * Excludes sensitive information like gateway tokens.
 * 
 * @author Hisn Platform Team
 * @version 1.0
 */
@Data
public class PaymentResponseDto {

    private Long id;
    private Long bookingId;
    private Long userId;
    private BigDecimal amount;
    private String currency;
    private String paymentMethod;
    private String status;
    private String transactionId;
    private String gatewayTransactionId;
    private String gatewayStatus;
    private String failureReason;
    private BigDecimal refundAmount;
    private String refundReason;
    private LocalDateTime refundedAt;
    private LocalDateTime processedAt;
    private LocalDateTime expiresAt;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private String gatewayPaymentUrl;
    private String gatewayApprovalUrl;
    private BigDecimal platformFee;
    private BigDecimal expertAmount;
    private BigDecimal taxAmount;

    /**
     * Convert Payment entity to PaymentResponseDto
     * تحويل كيان الدفع إلى نموذج الاستجابة
     * 
     * @param payment Payment entity
     * @return PaymentResponseDto
     */
    public static PaymentResponseDto fromPayment(Payment payment) {
        PaymentResponseDto dto = new PaymentResponseDto();
        dto.setId(payment.getId());
        dto.setBookingId(payment.getBooking().getId());
        dto.setUserId(payment.getUser().getId());
        dto.setAmount(payment.getAmount());
        dto.setCurrency(payment.getCurrency());
        dto.setPaymentMethod(payment.getPaymentMethod().name());
        dto.setStatus(payment.getStatus().name());
        dto.setTransactionId(payment.getTransactionId());
        dto.setGatewayTransactionId(payment.getGatewayTransactionId());
        dto.setGatewayStatus(payment.getGatewayStatus());
        dto.setFailureReason(payment.getFailureReason());
        dto.setRefundAmount(payment.getRefundAmount());
        dto.setRefundReason(payment.getRefundReason());
        dto.setRefundedAt(payment.getRefundedAt());
        dto.setProcessedAt(payment.getProcessedAt());
        dto.setExpiresAt(payment.getExpiresAt());
        dto.setCreatedAt(payment.getCreatedAt());
        dto.setUpdatedAt(payment.getUpdatedAt());
        dto.setGatewayPaymentUrl(payment.getGatewayPaymentUrl());
        dto.setGatewayApprovalUrl(payment.getGatewayApprovalUrl());
        dto.setPlatformFee(payment.getPlatformFee());
        dto.setExpertAmount(payment.getExpertAmount());
        dto.setTaxAmount(payment.getTaxAmount());
        return dto;
    }
}

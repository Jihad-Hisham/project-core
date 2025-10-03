package com.hisn.payments.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * Payment Status Update DTO - نموذج تحديث حالة الدفع
 * 
 * This DTO is used for updating payment status.
 * 
 * @author Hisn Platform Team
 * @version 1.0
 */
@Data
public class PaymentStatusUpdateDto {

    @NotBlank(message = "حالة الدفع مطلوبة")
    private String status; // PENDING, PROCESSING, COMPLETED, FAILED, CANCELLED, REFUNDED, EXPIRED

    private String gatewayStatus;
    private String gatewayTransactionId;
    private String gatewayResponse;
    private String failureReason;
}

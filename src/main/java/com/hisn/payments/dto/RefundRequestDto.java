package com.hisn.payments.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

import java.math.BigDecimal;

/**
 * Refund Request DTO - نموذج طلب الاسترداد
 * 
 * This DTO is used for processing refunds.
 * 
 * @author Hisn Platform Team
 * @version 1.0
 */
@Data
public class RefundRequestDto {

    @NotNull(message = "معرف الدفع مطلوب")
    private Long paymentId;

    @NotNull(message = "مبلغ الاسترداد مطلوب")
    @Positive(message = "مبلغ الاسترداد يجب أن يكون أكبر من صفر")
    private BigDecimal refundAmount;

    @NotNull(message = "سبب الاسترداد مطلوب")
    private String refundReason;
}

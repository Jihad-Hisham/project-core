package com.hisn.payments.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

import java.math.BigDecimal;

/**
 * Payment Request DTO - نموذج طلب الدفع
 * 
 * This DTO is used for creating new payment requests.
 * Contains validation annotations for data integrity.
 * 
 * @author Hisn Platform Team
 * @version 1.0
 */
@Data
public class PaymentRequestDto {

    @NotNull(message = "معرف الحجز مطلوب")
    private Long bookingId;

    @NotNull(message = "طريقة الدفع مطلوبة")
    private String paymentMethod; // CREDIT_CARD, DEBIT_CARD, PAYPAL, STRIPE, etc.

    @NotNull(message = "المبلغ مطلوب")
    @Positive(message = "المبلغ يجب أن يكون أكبر من صفر")
    private BigDecimal amount;

    private String currency = "SAR";
    private String description;
    private String returnUrl;
    private String cancelUrl;
}

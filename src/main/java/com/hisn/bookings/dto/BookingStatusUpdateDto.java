package com.hisn.bookings.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * Booking Status Update DTO - نموذج تحديث حالة الحجز
 * 
 * This DTO is used for updating booking status.
 * 
 * @author Hisn Platform Team
 * @version 1.0
 */
@Data
public class BookingStatusUpdateDto {

    @NotBlank(message = "حالة الحجز مطلوبة")
    private String status; // PENDING, CONFIRMED, IN_PROGRESS, COMPLETED, CANCELLED, NO_SHOW, REFUNDED

    private String notes;
    private String cancellationReason;
}

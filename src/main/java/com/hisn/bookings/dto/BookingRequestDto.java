package com.hisn.bookings.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Booking Request DTO - نموذج طلب الحجز
 * 
 * This DTO is used for creating new booking requests.
 * Contains validation annotations for data integrity.
 * 
 * @author Hisn Platform Team
 * @version 1.0
 */
@Data
public class BookingRequestDto {

    @NotNull(message = "معرف المختص مطلوب")
    private Long expertId;

    @NotNull(message = "نوع الجلسة مطلوب")
    private String sessionType; // VIDEO_CALL, AUDIO_CALL, CHAT, IN_PERSON

    @NotNull(message = "مدة الجلسة مطلوبة")
    @Positive(message = "مدة الجلسة يجب أن تكون أكبر من صفر")
    private Integer sessionDuration; // in minutes

    @NotNull(message = "تاريخ الجلسة مطلوب")
    private LocalDateTime sessionDate;

    @NotNull(message = "سعر الجلسة مطلوب")
    @Positive(message = "سعر الجلسة يجب أن يكون أكبر من صفر")
    private BigDecimal price;

    private String notes;
}

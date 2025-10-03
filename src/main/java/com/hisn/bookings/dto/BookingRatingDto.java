package com.hisn.bookings.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * Booking Rating DTO - نموذج تقييم الحجز
 * 
 * This DTO is used for rating and reviewing bookings.
 * 
 * @author Hisn Platform Team
 * @version 1.0
 */
@Data
public class BookingRatingDto {

    @NotNull(message = "التقييم مطلوب")
    @Min(value = 1, message = "التقييم يجب أن يكون 1 على الأقل")
    @Max(value = 5, message = "التقييم يجب أن يكون 5 على الأكثر")
    private Double rating;

    private String review;
}

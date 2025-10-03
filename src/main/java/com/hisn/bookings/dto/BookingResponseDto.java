package com.hisn.bookings.dto;

import com.hisn.bookings.model.Booking;
import com.hisn.users.dto.UserResponseDto;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Booking Response DTO - نموذج استجابة الحجز
 * 
 * This DTO is used for booking data responses.
 * Includes user and expert information.
 * 
 * @author Hisn Platform Team
 * @version 1.0
 */
@Data
public class BookingResponseDto {

    private Long id;
    private UserResponseDto user;
    private UserResponseDto expert;
    private String sessionType;
    private Integer sessionDuration;
    private LocalDateTime sessionDate;
    private LocalDateTime sessionEndDate;
    private BigDecimal price;
    private String status;
    private String notes;
    private String expertNotes;
    private Double rating;
    private String review;
    private String zoomMeetingId;
    private String zoomMeetingUrl;
    private String zoomMeetingPassword;
    private String cancellationReason;
    private LocalDateTime cancelledAt;
    private LocalDateTime completedAt;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    /**
     * Convert Booking entity to BookingResponseDto
     * تحويل كيان الحجز إلى نموذج الاستجابة
     * 
     * @param booking Booking entity
     * @return BookingResponseDto
     */
    public static BookingResponseDto fromBooking(Booking booking) {
        BookingResponseDto dto = new BookingResponseDto();
        dto.setId(booking.getId());
        dto.setUser(UserResponseDto.fromUser(booking.getUser()));
        dto.setExpert(UserResponseDto.fromUser(booking.getExpert()));
        dto.setSessionType(booking.getSessionType().name());
        dto.setSessionDuration(booking.getSessionDuration());
        dto.setSessionDate(booking.getSessionDate());
        dto.setSessionEndDate(booking.getSessionEndDate());
        dto.setPrice(booking.getPrice());
        dto.setStatus(booking.getStatus().name());
        dto.setNotes(booking.getNotes());
        dto.setExpertNotes(booking.getExpertNotes());
        dto.setRating(booking.getRating());
        dto.setReview(booking.getReview());
        dto.setZoomMeetingId(booking.getZoomMeetingId());
        dto.setZoomMeetingUrl(booking.getZoomMeetingUrl());
        dto.setZoomMeetingPassword(booking.getZoomMeetingPassword());
        dto.setCancellationReason(booking.getCancellationReason());
        dto.setCancelledAt(booking.getCancelledAt());
        dto.setCompletedAt(booking.getCompletedAt());
        dto.setCreatedAt(booking.getCreatedAt());
        dto.setUpdatedAt(booking.getUpdatedAt());
        return dto;
    }
}

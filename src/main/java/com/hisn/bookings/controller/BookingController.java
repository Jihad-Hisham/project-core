package com.hisn.bookings.controller;

import com.hisn.bookings.dto.BookingRatingDto;
import com.hisn.bookings.dto.BookingRequestDto;
import com.hisn.bookings.dto.BookingResponseDto;
import com.hisn.bookings.dto.BookingStatusUpdateDto;
import com.hisn.bookings.service.BookingService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Booking Controller - متحكم الحجوزات
 * 
 * This controller handles all HTTP requests related to booking management
 * including creation, status updates, rating, and retrieval.
 * 
 * @author Hisn Platform Team
 * @version 1.0
 */
@RestController
@RequestMapping("/bookings")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = "*")
public class BookingController {

    private final BookingService bookingService;

    /**
     * Create a new booking
     * إنشاء حجز جديد
     * 
     * @param requestDto Booking request data
     * @param userId User ID (from authentication context)
     * @return ResponseEntity with created booking data
     */
    @PostMapping
    public ResponseEntity<ApiResponse<BookingResponseDto>> createBooking(
            @Valid @RequestBody BookingRequestDto requestDto,
            @RequestHeader("X-User-ID") Long userId) {
        
        log.info("Received booking creation request for user: {} with expert: {}", 
                userId, requestDto.getExpertId());
        
        try {
            BookingResponseDto booking = bookingService.createBooking(requestDto, userId);
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(new ApiResponse<>(true, "تم إنشاء الحجز بنجاح", booking));
        } catch (Exception e) {
            log.error("Error creating booking: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new ApiResponse<>(false, e.getMessage(), null));
        }
    }

    /**
     * Get booking by ID
     * الحصول على حجز بالمعرف
     * 
     * @param id Booking ID
     * @return ResponseEntity with booking data
     */
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<BookingResponseDto>> getBookingById(@PathVariable Long id) {
        log.info("Getting booking by ID: {}", id);
        
        try {
            BookingResponseDto booking = bookingService.getBookingById(id);
            return ResponseEntity.ok(new ApiResponse<>(true, "تم الحصول على بيانات الحجز", booking));
        } catch (Exception e) {
            log.error("Error getting booking by ID {}: {}", id, e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new ApiResponse<>(false, e.getMessage(), null));
        }
    }

    /**
     * Update booking status
     * تحديث حالة الحجز
     * 
     * @param id Booking ID
     * @param statusUpdateDto Status update data
     * @return ResponseEntity with updated booking data
     */
    @PutMapping("/{id}/status")
    public ResponseEntity<ApiResponse<BookingResponseDto>> updateBookingStatus(
            @PathVariable Long id,
            @Valid @RequestBody BookingStatusUpdateDto statusUpdateDto) {
        
        log.info("Updating booking status for ID: {} to {}", id, statusUpdateDto.getStatus());
        
        try {
            BookingResponseDto booking = bookingService.updateBookingStatus(id, statusUpdateDto);
            return ResponseEntity.ok(new ApiResponse<>(true, "تم تحديث حالة الحجز بنجاح", booking));
        } catch (Exception e) {
            log.error("Error updating booking status for ID {}: {}", id, e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new ApiResponse<>(false, e.getMessage(), null));
        }
    }

    /**
     * Get user's bookings
     * الحصول على حجوزات المستخدم
     * 
     * @param userId User ID
     * @return ResponseEntity with list of user's bookings
     */
    @GetMapping("/user/{userId}")
    public ResponseEntity<ApiResponse<List<BookingResponseDto>>> getUserBookings(@PathVariable Long userId) {
        log.info("Getting bookings for user: {}", userId);
        
        try {
            List<BookingResponseDto> bookings = bookingService.getUserBookings(userId);
            return ResponseEntity.ok(new ApiResponse<>(true, "تم الحصول على حجوزات المستخدم", bookings));
        } catch (Exception e) {
            log.error("Error getting user bookings for ID {}: {}", userId, e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse<>(false, "حدث خطأ في الحصول على الحجوزات", null));
        }
    }

    /**
     * Get expert's bookings
     * الحصول على حجوزات المختص
     * 
     * @param expertId Expert ID
     * @return ResponseEntity with list of expert's bookings
     */
    @GetMapping("/expert/{expertId}")
    public ResponseEntity<ApiResponse<List<BookingResponseDto>>> getExpertBookings(@PathVariable Long expertId) {
        log.info("Getting bookings for expert: {}", expertId);
        
        try {
            List<BookingResponseDto> bookings = bookingService.getExpertBookings(expertId);
            return ResponseEntity.ok(new ApiResponse<>(true, "تم الحصول على حجوزات المختص", bookings));
        } catch (Exception e) {
            log.error("Error getting expert bookings for ID {}: {}", expertId, e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse<>(false, "حدث خطأ في الحصول على الحجوزات", null));
        }
    }

    /**
     * Get upcoming bookings for user
     * الحصول على الحجوزات القادمة للمستخدم
     * 
     * @param userId User ID
     * @return ResponseEntity with list of upcoming bookings
     */
    @GetMapping("/user/{userId}/upcoming")
    public ResponseEntity<ApiResponse<List<BookingResponseDto>>> getUpcomingUserBookings(@PathVariable Long userId) {
        log.info("Getting upcoming bookings for user: {}", userId);
        
        try {
            List<BookingResponseDto> bookings = bookingService.getUpcomingUserBookings(userId);
            return ResponseEntity.ok(new ApiResponse<>(true, "تم الحصول على الحجوزات القادمة", bookings));
        } catch (Exception e) {
            log.error("Error getting upcoming user bookings for ID {}: {}", userId, e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse<>(false, "حدث خطأ في الحصول على الحجوزات القادمة", null));
        }
    }

    /**
     * Get upcoming bookings for expert
     * الحصول على الحجوزات القادمة للمختص
     * 
     * @param expertId Expert ID
     * @return ResponseEntity with list of upcoming bookings
     */
    @GetMapping("/expert/{expertId}/upcoming")
    public ResponseEntity<ApiResponse<List<BookingResponseDto>>> getUpcomingExpertBookings(@PathVariable Long expertId) {
        log.info("Getting upcoming bookings for expert: {}", expertId);
        
        try {
            List<BookingResponseDto> bookings = bookingService.getUpcomingExpertBookings(expertId);
            return ResponseEntity.ok(new ApiResponse<>(true, "تم الحصول على الحجوزات القادمة", bookings));
        } catch (Exception e) {
            log.error("Error getting upcoming expert bookings for ID {}: {}", expertId, e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse<>(false, "حدث خطأ في الحصول على الحجوزات القادمة", null));
        }
    }

    /**
     * Rate a completed booking
     * تقييم حجز مكتمل
     * 
     * @param bookingId Booking ID
     * @param ratingDto Rating data
     * @return ResponseEntity with updated booking data
     */
    @PostMapping("/{bookingId}/rate")
    public ResponseEntity<ApiResponse<BookingResponseDto>> rateBooking(
            @PathVariable Long bookingId,
            @Valid @RequestBody BookingRatingDto ratingDto) {
        
        log.info("Rating booking: {} with rating: {}", bookingId, ratingDto.getRating());
        
        try {
            BookingResponseDto booking = bookingService.rateBooking(bookingId, ratingDto);
            return ResponseEntity.ok(new ApiResponse<>(true, "تم تقييم الحجز بنجاح", booking));
        } catch (Exception e) {
            log.error("Error rating booking {}: {}", bookingId, e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new ApiResponse<>(false, e.getMessage(), null));
        }
    }

    /**
     * Cancel a booking
     * إلغاء حجز
     * 
     * @param bookingId Booking ID
     * @param cancellationReason Cancellation reason
     * @return ResponseEntity with cancelled booking data
     */
    @PostMapping("/{bookingId}/cancel")
    public ResponseEntity<ApiResponse<BookingResponseDto>> cancelBooking(
            @PathVariable Long bookingId,
            @RequestParam String cancellationReason) {
        
        log.info("Cancelling booking: {} with reason: {}", bookingId, cancellationReason);
        
        try {
            BookingResponseDto booking = bookingService.cancelBooking(bookingId, cancellationReason);
            return ResponseEntity.ok(new ApiResponse<>(true, "تم إلغاء الحجز بنجاح", booking));
        } catch (Exception e) {
            log.error("Error cancelling booking {}: {}", bookingId, e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new ApiResponse<>(false, e.getMessage(), null));
        }
    }

    /**
     * Get booking statistics
     * الحصول على إحصائيات الحجوزات
     * 
     * @return ResponseEntity with booking statistics
     */
    @GetMapping("/statistics")
    public ResponseEntity<ApiResponse<BookingService.BookingStatisticsDto>> getBookingStatistics() {
        log.info("Getting booking statistics");
        
        try {
            BookingService.BookingStatisticsDto statistics = bookingService.getBookingStatistics();
            return ResponseEntity.ok(new ApiResponse<>(true, "تم الحصول على إحصائيات الحجوزات", statistics));
        } catch (Exception e) {
            log.error("Error getting booking statistics: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse<>(false, "حدث خطأ في الحصول على الإحصائيات", null));
        }
    }

    /**
     * Generic API Response Wrapper
     * غلاف استجابة API عام
     */
    public static class ApiResponse<T> {
        private boolean success;
        private String message;
        private T data;

        public ApiResponse(boolean success, String message, T data) {
            this.success = success;
            this.message = message;
            this.data = data;
        }

        // Getters and Setters
        public boolean isSuccess() { return success; }
        public void setSuccess(boolean success) { this.success = success; }
        
        public String getMessage() { return message; }
        public void setMessage(String message) { this.message = message; }
        
        public T getData() { return data; }
        public void setData(T data) { this.data = data; }
    }
}

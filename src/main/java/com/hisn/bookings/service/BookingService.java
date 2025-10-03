package com.hisn.bookings.service;

import com.hisn.bookings.dto.BookingRatingDto;
import com.hisn.bookings.dto.BookingRequestDto;
import com.hisn.bookings.dto.BookingResponseDto;
import com.hisn.bookings.dto.BookingStatusUpdateDto;
import com.hisn.bookings.model.Booking;
import com.hisn.bookings.repository.BookingRepository;
import com.hisn.users.model.User;
import com.hisn.users.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Booking Service - خدمة الحجوزات
 * 
 * This service handles all business logic related to booking management
 * including creation, status updates, rating, and scheduling.
 * 
 * @author Hisn Platform Team
 * @version 1.0
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class BookingService {

    private final BookingRepository bookingRepository;
    private final UserRepository userRepository;

    /**
     * Create a new booking
     * إنشاء حجز جديد
     * 
     * @param requestDto Booking request data
     * @param userId User ID creating the booking
     * @return BookingResponseDto of created booking
     * @throws RuntimeException if expert not found or invalid data
     */
    public BookingResponseDto createBooking(BookingRequestDto requestDto, Long userId) {
        log.info("Creating new booking for user {} with expert {}", userId, requestDto.getExpertId());

        // Validate expert exists and is active
        User expert = userRepository.findById(requestDto.getExpertId())
                .orElseThrow(() -> new RuntimeException("المختص غير موجود"));

        if (!expert.isExpert() || !expert.isActive()) {
            throw new RuntimeException("المختص غير متاح للحجز");
        }

        // Validate user exists
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("المستخدم غير موجود"));

        // Check for time conflicts
        if (hasTimeConflict(requestDto.getExpertId(), requestDto.getSessionDate(), requestDto.getSessionDuration())) {
            throw new RuntimeException("هذا الوقت محجوز بالفعل");
        }

        // Create booking
        Booking booking = new Booking();
        booking.setUser(user);
        booking.setExpert(expert);
        booking.setSessionType(Booking.SessionType.valueOf(requestDto.getSessionType()));
        booking.setSessionDuration(requestDto.getSessionDuration());
        booking.setSessionDate(requestDto.getSessionDate());
        booking.setPrice(requestDto.getPrice());
        booking.setNotes(requestDto.getNotes());
        booking.setStatus(Booking.BookingStatus.PENDING);
        booking.setCreatedAt(LocalDateTime.now());

        Booking savedBooking = bookingRepository.save(booking);
        log.info("Booking created successfully with ID: {}", savedBooking.getId());

        // TODO: Send notification to expert
        sendBookingNotificationToExpert(savedBooking);

        return BookingResponseDto.fromBooking(savedBooking);
    }

    /**
     * Get booking by ID
     * الحصول على حجز بالمعرف
     * 
     * @param id Booking ID
     * @return BookingResponseDto
     * @throws RuntimeException if booking not found
     */
    public BookingResponseDto getBookingById(Long id) {
        log.info("Getting booking by ID: {}", id);

        Booking booking = bookingRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("الحجز غير موجود"));

        return BookingResponseDto.fromBooking(booking);
    }

    /**
     * Update booking status
     * تحديث حالة الحجز
     * 
     * @param id Booking ID
     * @param statusUpdateDto Status update data
     * @return BookingResponseDto of updated booking
     * @throws RuntimeException if booking not found or invalid status change
     */
    public BookingResponseDto updateBookingStatus(Long id, BookingStatusUpdateDto statusUpdateDto) {
        log.info("Updating booking status for ID: {} to {}", id, statusUpdateDto.getStatus());

        Booking booking = bookingRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("الحجز غير موجود"));

        Booking.BookingStatus newStatus = Booking.BookingStatus.valueOf(statusUpdateDto.getStatus());
        
        // Validate status transition
        if (!isValidStatusTransition(booking.getStatus(), newStatus)) {
            throw new RuntimeException("تغيير الحالة غير مسموح");
        }

        // Update status and related fields
        booking.setStatus(newStatus);
        
        if (statusUpdateDto.getNotes() != null) {
            booking.setExpertNotes(statusUpdateDto.getNotes());
        }

        if (newStatus == Booking.BookingStatus.CANCELLED) {
            booking.setCancellationReason(statusUpdateDto.getCancellationReason());
            booking.setCancelledAt(LocalDateTime.now());
        }

        if (newStatus == Booking.BookingStatus.COMPLETED) {
            booking.setCompletedAt(LocalDateTime.now());
        }

        Booking updatedBooking = bookingRepository.save(booking);
        log.info("Booking status updated successfully for ID: {}", id);

        // TODO: Send notification to user
        sendStatusUpdateNotification(updatedBooking);

        return BookingResponseDto.fromBooking(updatedBooking);
    }

    /**
     * Get user's bookings
     * الحصول على حجوزات المستخدم
     * 
     * @param userId User ID
     * @return List of user's bookings
     */
    public List<BookingResponseDto> getUserBookings(Long userId) {
        log.info("Getting bookings for user: {}", userId);

        List<Booking> bookings = bookingRepository.findByUserIdOrderBySessionDateDesc(userId);
        return bookings.stream()
                .map(BookingResponseDto::fromBooking)
                .collect(Collectors.toList());
    }

    /**
     * Get expert's bookings
     * الحصول على حجوزات المختص
     * 
     * @param expertId Expert ID
     * @return List of expert's bookings
     */
    public List<BookingResponseDto> getExpertBookings(Long expertId) {
        log.info("Getting bookings for expert: {}", expertId);

        List<Booking> bookings = bookingRepository.findByExpertIdOrderBySessionDateDesc(expertId);
        return bookings.stream()
                .map(BookingResponseDto::fromBooking)
                .collect(Collectors.toList());
    }

    /**
     * Get upcoming bookings for user
     * الحصول على الحجوزات القادمة للمستخدم
     * 
     * @param userId User ID
     * @return List of upcoming bookings
     */
    public List<BookingResponseDto> getUpcomingUserBookings(Long userId) {
        log.info("Getting upcoming bookings for user: {}", userId);

        List<Booking> bookings = bookingRepository.findUpcomingBookingsByUserId(userId, LocalDateTime.now());
        return bookings.stream()
                .map(BookingResponseDto::fromBooking)
                .collect(Collectors.toList());
    }

    /**
     * Get upcoming bookings for expert
     * الحصول على الحجوزات القادمة للمختص
     * 
     * @param expertId Expert ID
     * @return List of upcoming bookings
     */
    public List<BookingResponseDto> getUpcomingExpertBookings(Long expertId) {
        log.info("Getting upcoming bookings for expert: {}", expertId);

        List<Booking> bookings = bookingRepository.findUpcomingBookingsByExpertId(expertId, LocalDateTime.now());
        return bookings.stream()
                .map(BookingResponseDto::fromBooking)
                .collect(Collectors.toList());
    }

    /**
     * Rate a completed booking
     * تقييم حجز مكتمل
     * 
     * @param bookingId Booking ID
     * @param ratingDto Rating data
     * @return BookingResponseDto of updated booking
     * @throws RuntimeException if booking not found or cannot be rated
     */
    public BookingResponseDto rateBooking(Long bookingId, BookingRatingDto ratingDto) {
        log.info("Rating booking: {} with rating: {}", bookingId, ratingDto.getRating());

        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new RuntimeException("الحجز غير موجود"));

        if (!booking.canBeRated()) {
            throw new RuntimeException("لا يمكن تقييم هذا الحجز");
        }

        booking.setRating(ratingDto.getRating());
        booking.setReview(ratingDto.getReview());
        booking.setUpdatedAt(LocalDateTime.now());

        Booking updatedBooking = bookingRepository.save(booking);
        log.info("Booking rated successfully for ID: {}", bookingId);

        // Update expert's average rating
        updateExpertRating(booking.getExpert().getId());

        return BookingResponseDto.fromBooking(updatedBooking);
    }

    /**
     * Cancel a booking
     * إلغاء حجز
     * 
     * @param bookingId Booking ID
     * @param cancellationReason Cancellation reason
     * @return BookingResponseDto of cancelled booking
     * @throws RuntimeException if booking not found or cannot be cancelled
     */
    public BookingResponseDto cancelBooking(Long bookingId, String cancellationReason) {
        log.info("Cancelling booking: {} with reason: {}", bookingId, cancellationReason);

        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new RuntimeException("الحجز غير موجود"));

        if (!booking.canBeCancelled()) {
            throw new RuntimeException("لا يمكن إلغاء هذا الحجز");
        }

        booking.setStatus(Booking.BookingStatus.CANCELLED);
        booking.setCancellationReason(cancellationReason);
        booking.setCancelledAt(LocalDateTime.now());
        booking.setUpdatedAt(LocalDateTime.now());

        Booking updatedBooking = bookingRepository.save(booking);
        log.info("Booking cancelled successfully for ID: {}", bookingId);

        // TODO: Process refund if payment was made
        processRefund(updatedBooking);

        return BookingResponseDto.fromBooking(updatedBooking);
    }

    /**
     * Get booking statistics
     * الحصول على إحصائيات الحجوزات
     * 
     * @return Booking statistics
     */
    public BookingStatisticsDto getBookingStatistics() {
        log.info("Getting booking statistics");

        long totalBookings = bookingRepository.count();
        long pendingBookings = bookingRepository.countByStatus(Booking.BookingStatus.PENDING);
        long confirmedBookings = bookingRepository.countByStatus(Booking.BookingStatus.CONFIRMED);
        long completedBookings = bookingRepository.countByStatus(Booking.BookingStatus.COMPLETED);
        long cancelledBookings = bookingRepository.countByStatus(Booking.BookingStatus.CANCELLED);

        return new BookingStatisticsDto(totalBookings, pendingBookings, confirmedBookings, 
                                      completedBookings, cancelledBookings);
    }

    /**
     * Check for time conflicts
     * التحقق من تعارض الأوقات
     * 
     * @param expertId Expert ID
     * @param sessionDate Session date
     * @param duration Session duration
     * @return true if there's a conflict
     */
    private boolean hasTimeConflict(Long expertId, LocalDateTime sessionDate, Integer duration) {
        LocalDateTime sessionEnd = sessionDate.plusMinutes(duration);
        
        List<Booking> conflictingBookings = bookingRepository.findBookingsByExpertAndDateRange(
            expertId, sessionDate, sessionEnd);
        
        return !conflictingBookings.isEmpty();
    }

    /**
     * Validate status transition
     * التحقق من صحة تغيير الحالة
     * 
     * @param currentStatus Current status
     * @param newStatus New status
     * @return true if transition is valid
     */
    private boolean isValidStatusTransition(Booking.BookingStatus currentStatus, Booking.BookingStatus newStatus) {
        return switch (currentStatus) {
            case PENDING -> newStatus == Booking.BookingStatus.CONFIRMED || 
                           newStatus == Booking.BookingStatus.CANCELLED;
            case CONFIRMED -> newStatus == Booking.BookingStatus.IN_PROGRESS || 
                             newStatus == Booking.BookingStatus.CANCELLED;
            case IN_PROGRESS -> newStatus == Booking.BookingStatus.COMPLETED || 
                               newStatus == Booking.BookingStatus.CANCELLED;
            case COMPLETED, CANCELLED, NO_SHOW, REFUNDED -> false;
        };
    }

    /**
     * Update expert's average rating
     * تحديث متوسط تقييم المختص
     * 
     * @param expertId Expert ID
     */
    private void updateExpertRating(Long expertId) {
        List<Booking> completedBookings = bookingRepository.findByExpertAndStatusOrderBySessionDateDesc(
            userRepository.findById(expertId).orElse(null), Booking.BookingStatus.COMPLETED);
        
        double averageRating = completedBookings.stream()
                .filter(b -> b.getRating() != null)
                .mapToDouble(Booking::getRating)
                .average()
                .orElse(0.0);

        User expert = userRepository.findById(expertId).orElse(null);
        if (expert != null) {
            expert.setRating(averageRating);
            userRepository.save(expert);
        }
    }

    /**
     * Send booking notification to expert
     * إرسال إشعار الحجز للمختص
     * 
     * @param booking Booking entity
     */
    @Async
    private void sendBookingNotificationToExpert(Booking booking) {
        // TODO: Implement notification service
        log.info("Sending booking notification to expert: {}", booking.getExpert().getEmail());
    }

    /**
     * Send status update notification
     * إرسال إشعار تحديث الحالة
     * 
     * @param booking Booking entity
     */
    @Async
    private void sendStatusUpdateNotification(Booking booking) {
        // TODO: Implement notification service
        log.info("Sending status update notification to user: {}", booking.getUser().getEmail());
    }

    /**
     * Process refund for cancelled booking
     * معالجة استرداد المبلغ للحجز الملغي
     * 
     * @param booking Booking entity
     */
    private void processRefund(Booking booking) {
        // TODO: Implement payment refund logic
        log.info("Processing refund for cancelled booking: {}", booking.getId());
    }

    /**
     * Booking Statistics DTO
     */
    public static class BookingStatisticsDto {
        private final long totalBookings;
        private final long pendingBookings;
        private final long confirmedBookings;
        private final long completedBookings;
        private final long cancelledBookings;

        public BookingStatisticsDto(long totalBookings, long pendingBookings, long confirmedBookings, 
                                  long completedBookings, long cancelledBookings) {
            this.totalBookings = totalBookings;
            this.pendingBookings = pendingBookings;
            this.confirmedBookings = confirmedBookings;
            this.completedBookings = completedBookings;
            this.cancelledBookings = cancelledBookings;
        }

        // Getters
        public long getTotalBookings() { return totalBookings; }
        public long getPendingBookings() { return pendingBookings; }
        public long getConfirmedBookings() { return confirmedBookings; }
        public long getCompletedBookings() { return completedBookings; }
        public long getCancelledBookings() { return cancelledBookings; }
    }
}

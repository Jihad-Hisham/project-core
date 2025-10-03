package com.hisn.payments.service;

import com.hisn.bookings.model.Booking;
import com.hisn.bookings.repository.BookingRepository;
import com.hisn.payments.dto.PaymentRequestDto;
import com.hisn.payments.dto.PaymentResponseDto;
import com.hisn.payments.dto.PaymentStatusUpdateDto;
import com.hisn.payments.dto.RefundRequestDto;
import com.hisn.payments.model.Payment;
import com.hisn.payments.repository.PaymentRepository;
import com.hisn.users.model.User;
import com.hisn.users.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Payment Service - خدمة المدفوعات
 * 
 * This service handles all business logic related to payment processing
 * including creation, status updates, refunds, and gateway integration.
 * 
 * @author Hisn Platform Team
 * @version 1.0
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final BookingRepository bookingRepository;
    private final UserRepository userRepository;

    /**
     * Create a new payment
     * إنشاء دفع جديد
     * 
     * @param requestDto Payment request data
     * @param userId User ID creating the payment
     * @return PaymentResponseDto of created payment
     * @throws RuntimeException if booking not found or invalid data
     */
    public PaymentResponseDto createPayment(PaymentRequestDto requestDto, Long userId) {
        log.info("Creating new payment for user {} with booking {}", userId, requestDto.getBookingId());

        // Validate booking exists and belongs to user
        Booking booking = bookingRepository.findById(requestDto.getBookingId())
                .orElseThrow(() -> new RuntimeException("الحجز غير موجود"));

        if (!booking.getUser().getId().equals(userId)) {
            throw new RuntimeException("ليس لديك صلاحية للدفع لهذا الحجز");
        }

        // Check if payment already exists for this booking
        if (paymentRepository.findByBookingId(requestDto.getBookingId()).isPresent()) {
            throw new RuntimeException("تم إنشاء دفع لهذا الحجز مسبقاً");
        }

        // Validate user exists
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("المستخدم غير موجود"));

        // Create payment
        Payment payment = new Payment();
        payment.setBooking(booking);
        payment.setUser(user);
        payment.setAmount(requestDto.getAmount());
        payment.setCurrency(requestDto.getCurrency());
        payment.setPaymentMethod(Payment.PaymentMethod.valueOf(requestDto.getPaymentMethod()));
        payment.setStatus(Payment.PaymentStatus.PENDING);
        payment.setTransactionId(UUID.randomUUID().toString());
        payment.setExpiresAt(LocalDateTime.now().plusHours(24)); // Payment expires in 24 hours
        payment.setCreatedAt(LocalDateTime.now());

        Payment savedPayment = paymentRepository.save(payment);
        log.info("Payment created successfully with ID: {}", savedPayment.getId());

        // Process payment with gateway
        processPaymentWithGateway(savedPayment, requestDto);

        return PaymentResponseDto.fromPayment(savedPayment);
    }

    /**
     * Get payment by ID
     * الحصول على دفع بالمعرف
     * 
     * @param id Payment ID
     * @return PaymentResponseDto
     * @throws RuntimeException if payment not found
     */
    public PaymentResponseDto getPaymentById(Long id) {
        log.info("Getting payment by ID: {}", id);

        Payment payment = paymentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("الدفع غير موجود"));

        return PaymentResponseDto.fromPayment(payment);
    }

    /**
     * Update payment status
     * تحديث حالة الدفع
     * 
     * @param id Payment ID
     * @param statusUpdateDto Status update data
     * @return PaymentResponseDto of updated payment
     * @throws RuntimeException if payment not found or invalid status change
     */
    public PaymentResponseDto updatePaymentStatus(Long id, PaymentStatusUpdateDto statusUpdateDto) {
        log.info("Updating payment status for ID: {} to {}", id, statusUpdateDto.getStatus());

        Payment payment = paymentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("الدفع غير موجود"));

        Payment.PaymentStatus newStatus = Payment.PaymentStatus.valueOf(statusUpdateDto.getStatus());
        
        // Update status and related fields
        payment.setStatus(newStatus);
        
        if (statusUpdateDto.getGatewayStatus() != null) {
            payment.setGatewayStatus(statusUpdateDto.getGatewayStatus());
        }
        if (statusUpdateDto.getGatewayTransactionId() != null) {
            payment.setGatewayTransactionId(statusUpdateDto.getGatewayTransactionId());
        }
        if (statusUpdateDto.getGatewayResponse() != null) {
            payment.setGatewayResponse(statusUpdateDto.getGatewayResponse());
        }
        if (statusUpdateDto.getFailureReason() != null) {
            payment.setFailureReason(statusUpdateDto.getFailureReason());
        }

        if (newStatus == Payment.PaymentStatus.COMPLETED) {
            payment.setProcessedAt(LocalDateTime.now());
            // Update booking status to confirmed
            updateBookingStatusAfterPayment(payment);
        }

        Payment updatedPayment = paymentRepository.save(payment);
        log.info("Payment status updated successfully for ID: {}", id);

        // TODO: Send notification to user
        sendPaymentStatusNotification(updatedPayment);

        return PaymentResponseDto.fromPayment(updatedPayment);
    }

    /**
     * Get user's payments
     * الحصول على مدفوعات المستخدم
     * 
     * @param userId User ID
     * @return List of user's payments
     */
    public List<PaymentResponseDto> getUserPayments(Long userId) {
        log.info("Getting payments for user: {}", userId);

        List<Payment> payments = paymentRepository.findByUserIdOrderByCreatedAtDesc(userId);
        return payments.stream()
                .map(PaymentResponseDto::fromPayment)
                .collect(Collectors.toList());
    }

    /**
     * Get successful payments by user
     * الحصول على المدفوعات الناجحة للمستخدم
     * 
     * @param userId User ID
     * @return List of successful payments
     */
    public List<PaymentResponseDto> getSuccessfulUserPayments(Long userId) {
        log.info("Getting successful payments for user: {}", userId);

        List<Payment> payments = paymentRepository.findSuccessfulPaymentsByUserId(userId);
        return payments.stream()
                .map(PaymentResponseDto::fromPayment)
                .collect(Collectors.toList());
    }

    /**
     * Process refund
     * معالجة الاسترداد
     * 
     * @param refundRequestDto Refund request data
     * @return PaymentResponseDto of refunded payment
     * @throws RuntimeException if payment not found or cannot be refunded
     */
    public PaymentResponseDto processRefund(RefundRequestDto refundRequestDto) {
        log.info("Processing refund for payment: {} with amount: {}", 
                refundRequestDto.getPaymentId(), refundRequestDto.getRefundAmount());

        Payment payment = paymentRepository.findById(refundRequestDto.getPaymentId())
                .orElseThrow(() -> new RuntimeException("الدفع غير موجود"));

        if (!payment.canBeRefunded()) {
            throw new RuntimeException("لا يمكن استرداد هذا الدفع");
        }

        if (refundRequestDto.getRefundAmount().compareTo(payment.getAmount()) > 0) {
            throw new RuntimeException("مبلغ الاسترداد لا يمكن أن يكون أكبر من مبلغ الدفع");
        }

        // Process refund with gateway
        boolean refundSuccess = processRefundWithGateway(payment, refundRequestDto);

        if (refundSuccess) {
            payment.setRefundAmount(refundRequestDto.getRefundAmount());
            payment.setRefundReason(refundRequestDto.getRefundReason());
            payment.setRefundTransactionId(UUID.randomUUID().toString());
            payment.setRefundedAt(LocalDateTime.now());
            payment.setStatus(Payment.PaymentStatus.REFUNDED);
            payment.setUpdatedAt(LocalDateTime.now());

            Payment updatedPayment = paymentRepository.save(payment);
            log.info("Refund processed successfully for payment ID: {}", payment.getId());

            // TODO: Send refund notification to user
            sendRefundNotification(updatedPayment);

            return PaymentResponseDto.fromPayment(updatedPayment);
        } else {
            throw new RuntimeException("فشل في معالجة الاسترداد");
        }
    }

    /**
     * Get payment statistics
     * الحصول على إحصائيات المدفوعات
     * 
     * @return Payment statistics
     */
    public PaymentStatisticsDto getPaymentStatistics() {
        log.info("Getting payment statistics");

        long totalPayments = paymentRepository.count();
        long pendingPayments = paymentRepository.countByStatus(Payment.PaymentStatus.PENDING);
        long completedPayments = paymentRepository.countByStatus(Payment.PaymentStatus.COMPLETED);
        long failedPayments = paymentRepository.countByStatus(Payment.PaymentStatus.FAILED);
        long refundedPayments = paymentRepository.countByStatus(Payment.PaymentStatus.REFUNDED);

        BigDecimal totalAmount = paymentRepository.calculateTotalAmountByUserId(1L); // This should be calculated differently
        BigDecimal totalPlatformFees = paymentRepository.calculateTotalPlatformFees();
        BigDecimal totalExpertEarnings = paymentRepository.calculateTotalExpertEarnings();

        return new PaymentStatisticsDto(totalPayments, pendingPayments, completedPayments, 
                                      failedPayments, refundedPayments, totalAmount, 
                                      totalPlatformFees, totalExpertEarnings);
    }

    /**
     * Process payment with gateway
     * معالجة الدفع مع البوابة
     * 
     * @param payment Payment entity
     * @param requestDto Payment request data
     */
    @Async
    private void processPaymentWithGateway(Payment payment, PaymentRequestDto requestDto) {
        log.info("Processing payment with gateway for payment ID: {}", payment.getId());

        try {
            // TODO: Implement actual gateway integration (PayPal, Stripe, etc.)
            // This is a placeholder implementation
            
            switch (payment.getPaymentMethod()) {
                case PAYPAL:
                    processPayPalPayment(payment, requestDto);
                    break;
                case STRIPE:
                    processStripePayment(payment, requestDto);
                    break;
                case CREDIT_CARD:
                case DEBIT_CARD:
                    processCardPayment(payment, requestDto);
                    break;
                default:
                    throw new RuntimeException("طريقة الدفع غير مدعومة");
            }
        } catch (Exception e) {
            log.error("Error processing payment with gateway: {}", e.getMessage());
            payment.setStatus(Payment.PaymentStatus.FAILED);
            payment.setFailureReason(e.getMessage());
            paymentRepository.save(payment);
        }
    }

    /**
     * Process PayPal payment
     * معالجة دفع PayPal
     * 
     * @param payment Payment entity
     * @param requestDto Payment request data
     */
    private void processPayPalPayment(Payment payment, PaymentRequestDto requestDto) {
        // TODO: Implement PayPal integration
        log.info("Processing PayPal payment for payment ID: {}", payment.getId());
        
        // Simulate PayPal processing
        payment.setGatewayStatus("APPROVED");
        payment.setGatewayTransactionId("PAYPAL_" + UUID.randomUUID().toString());
        payment.setGatewayPaymentUrl("https://paypal.com/checkout/" + payment.getTransactionId());
        payment.setStatus(Payment.PaymentStatus.COMPLETED);
        payment.setProcessedAt(LocalDateTime.now());
        paymentRepository.save(payment);
    }

    /**
     * Process Stripe payment
     * معالجة دفع Stripe
     * 
     * @param payment Payment entity
     * @param requestDto Payment request data
     */
    private void processStripePayment(Payment payment, PaymentRequestDto requestDto) {
        // TODO: Implement Stripe integration
        log.info("Processing Stripe payment for payment ID: {}", payment.getId());
        
        // Simulate Stripe processing
        payment.setGatewayStatus("SUCCEEDED");
        payment.setGatewayTransactionId("STRIPE_" + UUID.randomUUID().toString());
        payment.setGatewayPaymentUrl("https://checkout.stripe.com/pay/" + payment.getTransactionId());
        payment.setStatus(Payment.PaymentStatus.COMPLETED);
        payment.setProcessedAt(LocalDateTime.now());
        paymentRepository.save(payment);
    }

    /**
     * Process card payment
     * معالجة دفع البطاقة
     * 
     * @param payment Payment entity
     * @param requestDto Payment request data
     */
    private void processCardPayment(Payment payment, PaymentRequestDto requestDto) {
        // TODO: Implement card payment processing
        log.info("Processing card payment for payment ID: {}", payment.getId());
        
        // Simulate card processing
        payment.setGatewayStatus("APPROVED");
        payment.setGatewayTransactionId("CARD_" + UUID.randomUUID().toString());
        payment.setStatus(Payment.PaymentStatus.COMPLETED);
        payment.setProcessedAt(LocalDateTime.now());
        paymentRepository.save(payment);
    }

    /**
     * Process refund with gateway
     * معالجة الاسترداد مع البوابة
     * 
     * @param payment Payment entity
     * @param refundRequestDto Refund request data
     * @return true if refund successful
     */
    private boolean processRefundWithGateway(Payment payment, RefundRequestDto refundRequestDto) {
        log.info("Processing refund with gateway for payment ID: {}", payment.getId());

        try {
            // TODO: Implement actual gateway refund integration
            // This is a placeholder implementation
            return true; // Simulate successful refund
        } catch (Exception e) {
            log.error("Error processing refund with gateway: {}", e.getMessage());
            return false;
        }
    }

    /**
     * Update booking status after successful payment
     * تحديث حالة الحجز بعد الدفع الناجح
     * 
     * @param payment Payment entity
     */
    private void updateBookingStatusAfterPayment(Payment payment) {
        Booking booking = payment.getBooking();
        booking.setStatus(Booking.BookingStatus.CONFIRMED);
        booking.setUpdatedAt(LocalDateTime.now());
        bookingRepository.save(booking);
        
        log.info("Booking status updated to CONFIRMED for booking ID: {}", booking.getId());
    }

    /**
     * Send payment status notification
     * إرسال إشعار حالة الدفع
     * 
     * @param payment Payment entity
     */
    @Async
    private void sendPaymentStatusNotification(Payment payment) {
        // TODO: Implement notification service
        log.info("Sending payment status notification to user: {}", payment.getUser().getEmail());
    }

    /**
     * Send refund notification
     * إرسال إشعار الاسترداد
     * 
     * @param payment Payment entity
     */
    @Async
    private void sendRefundNotification(Payment payment) {
        // TODO: Implement notification service
        log.info("Sending refund notification to user: {}", payment.getUser().getEmail());
    }

    /**
     * Payment Statistics DTO
     */
    public static class PaymentStatisticsDto {
        private final long totalPayments;
        private final long pendingPayments;
        private final long completedPayments;
        private final long failedPayments;
        private final long refundedPayments;
        private final BigDecimal totalAmount;
        private final BigDecimal totalPlatformFees;
        private final BigDecimal totalExpertEarnings;

        public PaymentStatisticsDto(long totalPayments, long pendingPayments, long completedPayments, 
                                  long failedPayments, long refundedPayments, BigDecimal totalAmount, 
                                  BigDecimal totalPlatformFees, BigDecimal totalExpertEarnings) {
            this.totalPayments = totalPayments;
            this.pendingPayments = pendingPayments;
            this.completedPayments = completedPayments;
            this.failedPayments = failedPayments;
            this.refundedPayments = refundedPayments;
            this.totalAmount = totalAmount;
            this.totalPlatformFees = totalPlatformFees;
            this.totalExpertEarnings = totalExpertEarnings;
        }

        // Getters
        public long getTotalPayments() { return totalPayments; }
        public long getPendingPayments() { return pendingPayments; }
        public long getCompletedPayments() { return completedPayments; }
        public long getFailedPayments() { return failedPayments; }
        public long getRefundedPayments() { return refundedPayments; }
        public BigDecimal getTotalAmount() { return totalAmount; }
        public BigDecimal getTotalPlatformFees() { return totalPlatformFees; }
        public BigDecimal getTotalExpertEarnings() { return totalExpertEarnings; }
    }
}

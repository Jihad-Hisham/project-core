package com.hisn.payments.controller;

import com.hisn.payments.dto.PaymentRequestDto;
import com.hisn.payments.dto.PaymentResponseDto;
import com.hisn.payments.dto.PaymentStatusUpdateDto;
import com.hisn.payments.dto.RefundRequestDto;
import com.hisn.payments.service.PaymentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Payment Controller - متحكم المدفوعات
 * 
 * This controller handles all HTTP requests related to payment processing
 * including creation, status updates, refunds, and retrieval.
 * 
 * @author Hisn Platform Team
 * @version 1.0
 */
@RestController
@RequestMapping("/payments")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = "*")
public class PaymentController {

    private final PaymentService paymentService;

    /**
     * Create a new payment
     * إنشاء دفع جديد
     * 
     * @param requestDto Payment request data
     * @param userId User ID (from authentication context)
     * @return ResponseEntity with created payment data
     */
    @PostMapping
    public ResponseEntity<ApiResponse<PaymentResponseDto>> createPayment(
            @Valid @RequestBody PaymentRequestDto requestDto,
            @RequestHeader("X-User-ID") Long userId) {
        
        log.info("Received payment creation request for user: {} with booking: {}", 
                userId, requestDto.getBookingId());
        
        try {
            PaymentResponseDto payment = paymentService.createPayment(requestDto, userId);
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(new ApiResponse<>(true, "تم إنشاء الدفع بنجاح", payment));
        } catch (Exception e) {
            log.error("Error creating payment: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new ApiResponse<>(false, e.getMessage(), null));
        }
    }

    /**
     * Get payment by ID
     * الحصول على دفع بالمعرف
     * 
     * @param id Payment ID
     * @return ResponseEntity with payment data
     */
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<PaymentResponseDto>> getPaymentById(@PathVariable Long id) {
        log.info("Getting payment by ID: {}", id);
        
        try {
            PaymentResponseDto payment = paymentService.getPaymentById(id);
            return ResponseEntity.ok(new ApiResponse<>(true, "تم الحصول على بيانات الدفع", payment));
        } catch (Exception e) {
            log.error("Error getting payment by ID {}: {}", id, e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new ApiResponse<>(false, e.getMessage(), null));
        }
    }

    /**
     * Update payment status
     * تحديث حالة الدفع
     * 
     * @param id Payment ID
     * @param statusUpdateDto Status update data
     * @return ResponseEntity with updated payment data
     */
    @PutMapping("/{id}/status")
    public ResponseEntity<ApiResponse<PaymentResponseDto>> updatePaymentStatus(
            @PathVariable Long id,
            @Valid @RequestBody PaymentStatusUpdateDto statusUpdateDto) {
        
        log.info("Updating payment status for ID: {} to {}", id, statusUpdateDto.getStatus());
        
        try {
            PaymentResponseDto payment = paymentService.updatePaymentStatus(id, statusUpdateDto);
            return ResponseEntity.ok(new ApiResponse<>(true, "تم تحديث حالة الدفع بنجاح", payment));
        } catch (Exception e) {
            log.error("Error updating payment status for ID {}: {}", id, e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new ApiResponse<>(false, e.getMessage(), null));
        }
    }

    /**
     * Get user's payments
     * الحصول على مدفوعات المستخدم
     * 
     * @param userId User ID
     * @return ResponseEntity with list of user's payments
     */
    @GetMapping("/user/{userId}")
    public ResponseEntity<ApiResponse<List<PaymentResponseDto>>> getUserPayments(@PathVariable Long userId) {
        log.info("Getting payments for user: {}", userId);
        
        try {
            List<PaymentResponseDto> payments = paymentService.getUserPayments(userId);
            return ResponseEntity.ok(new ApiResponse<>(true, "تم الحصول على مدفوعات المستخدم", payments));
        } catch (Exception e) {
            log.error("Error getting user payments for ID {}: {}", userId, e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse<>(false, "حدث خطأ في الحصول على المدفوعات", null));
        }
    }

    /**
     * Get successful payments by user
     * الحصول على المدفوعات الناجحة للمستخدم
     * 
     * @param userId User ID
     * @return ResponseEntity with list of successful payments
     */
    @GetMapping("/user/{userId}/successful")
    public ResponseEntity<ApiResponse<List<PaymentResponseDto>>> getSuccessfulUserPayments(@PathVariable Long userId) {
        log.info("Getting successful payments for user: {}", userId);
        
        try {
            List<PaymentResponseDto> payments = paymentService.getSuccessfulUserPayments(userId);
            return ResponseEntity.ok(new ApiResponse<>(true, "تم الحصول على المدفوعات الناجحة", payments));
        } catch (Exception e) {
            log.error("Error getting successful user payments for ID {}: {}", userId, e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse<>(false, "حدث خطأ في الحصول على المدفوعات الناجحة", null));
        }
    }

    /**
     * Process refund
     * معالجة الاسترداد
     * 
     * @param refundRequestDto Refund request data
     * @return ResponseEntity with refunded payment data
     */
    @PostMapping("/refund")
    public ResponseEntity<ApiResponse<PaymentResponseDto>> processRefund(
            @Valid @RequestBody RefundRequestDto refundRequestDto) {
        
        log.info("Processing refund for payment: {} with amount: {}", 
                refundRequestDto.getPaymentId(), refundRequestDto.getRefundAmount());
        
        try {
            PaymentResponseDto payment = paymentService.processRefund(refundRequestDto);
            return ResponseEntity.ok(new ApiResponse<>(true, "تم معالجة الاسترداد بنجاح", payment));
        } catch (Exception e) {
            log.error("Error processing refund: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new ApiResponse<>(false, e.getMessage(), null));
        }
    }

    /**
     * Get payment statistics
     * الحصول على إحصائيات المدفوعات
     * 
     * @return ResponseEntity with payment statistics
     */
    @GetMapping("/statistics")
    public ResponseEntity<ApiResponse<PaymentService.PaymentStatisticsDto>> getPaymentStatistics() {
        log.info("Getting payment statistics");
        
        try {
            PaymentService.PaymentStatisticsDto statistics = paymentService.getPaymentStatistics();
            return ResponseEntity.ok(new ApiResponse<>(true, "تم الحصول على إحصائيات المدفوعات", statistics));
        } catch (Exception e) {
            log.error("Error getting payment statistics: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse<>(false, "حدث خطأ في الحصول على الإحصائيات", null));
        }
    }

    /**
     * Webhook endpoint for payment gateway callbacks
     * نقطة نهاية Webhook لاستدعاءات بوابة الدفع
     * 
     * @param gatewayData Gateway callback data
     * @return ResponseEntity with webhook processing result
     */
    @PostMapping("/webhook")
    public ResponseEntity<ApiResponse<String>> handlePaymentWebhook(@RequestBody String gatewayData) {
        log.info("Received payment webhook: {}", gatewayData);
        
        try {
            // TODO: Implement webhook processing logic
            // Parse gateway data and update payment status accordingly
            return ResponseEntity.ok(new ApiResponse<>(true, "تم معالجة Webhook بنجاح", "processed"));
        } catch (Exception e) {
            log.error("Error processing payment webhook: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new ApiResponse<>(false, "فشل في معالجة Webhook", null));
        }
    }

    /**
     * Get payment by transaction ID
     * الحصول على دفع حسب معرف المعاملة
     * 
     * @param transactionId Transaction ID
     * @return ResponseEntity with payment data
     */
    @GetMapping("/transaction/{transactionId}")
    public ResponseEntity<ApiResponse<PaymentResponseDto>> getPaymentByTransactionId(@PathVariable String transactionId) {
        log.info("Getting payment by transaction ID: {}", transactionId);
        
        try {
            // TODO: Implement getting payment by transaction ID
            return ResponseEntity.ok(new ApiResponse<>(true, "تم الحصول على بيانات الدفع", null));
        } catch (Exception e) {
            log.error("Error getting payment by transaction ID {}: {}", transactionId, e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new ApiResponse<>(false, e.getMessage(), null));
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

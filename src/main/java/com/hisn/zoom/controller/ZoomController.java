package com.hisn.zoom.controller;

import com.hisn.zoom.dto.ZoomMeetingRequestDto;
import com.hisn.zoom.dto.ZoomMeetingResponseDto;
import com.hisn.zoom.dto.ZoomMeetingStatusUpdateDto;
import com.hisn.zoom.service.ZoomService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Zoom Controller - متحكم Zoom
 * 
 * This controller handles all HTTP requests related to Zoom meeting management
 * including creation, status updates, and retrieval.
 * 
 * @author Hisn Platform Team
 * @version 1.0
 */
@RestController
@RequestMapping("/zoom")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = "*")
public class ZoomController {

    private final ZoomService zoomService;

    /**
     * Create a new Zoom meeting
     * إنشاء اجتماع Zoom جديد
     * 
     * @param requestDto Zoom meeting request data
     * @param hostId Host user ID (from authentication context)
     * @return ResponseEntity with created meeting data
     */
    @PostMapping("/meeting")
    public ResponseEntity<ApiResponse<ZoomMeetingResponseDto>> createZoomMeeting(
            @Valid @RequestBody ZoomMeetingRequestDto requestDto,
            @RequestHeader("X-User-ID") Long hostId) {
        
        log.info("Received Zoom meeting creation request for host: {} with booking: {}", 
                hostId, requestDto.getBookingId());
        
        try {
            ZoomMeetingResponseDto meeting = zoomService.createZoomMeeting(requestDto, hostId);
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(new ApiResponse<>(true, "تم إنشاء اجتماع Zoom بنجاح", meeting));
        } catch (Exception e) {
            log.error("Error creating Zoom meeting: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new ApiResponse<>(false, e.getMessage(), null));
        }
    }

    /**
     * Get Zoom meeting by ID
     * الحصول على اجتماع Zoom بالمعرف
     * 
     * @param id Meeting ID
     * @return ResponseEntity with meeting data
     */
    @GetMapping("/meeting/{id}")
    public ResponseEntity<ApiResponse<ZoomMeetingResponseDto>> getZoomMeetingById(@PathVariable Long id) {
        log.info("Getting Zoom meeting by ID: {}", id);
        
        try {
            ZoomMeetingResponseDto meeting = zoomService.getZoomMeetingById(id);
            return ResponseEntity.ok(new ApiResponse<>(true, "تم الحصول على بيانات اجتماع Zoom", meeting));
        } catch (Exception e) {
            log.error("Error getting Zoom meeting by ID {}: {}", id, e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new ApiResponse<>(false, e.getMessage(), null));
        }
    }

    /**
     * Get Zoom meeting by booking ID
     * الحصول على اجتماع Zoom حسب معرف الحجز
     * 
     * @param bookingId Booking ID
     * @return ResponseEntity with meeting data
     */
    @GetMapping("/meeting/booking/{bookingId}")
    public ResponseEntity<ApiResponse<ZoomMeetingResponseDto>> getZoomMeetingByBookingId(@PathVariable Long bookingId) {
        log.info("Getting Zoom meeting by booking ID: {}", bookingId);
        
        try {
            ZoomMeetingResponseDto meeting = zoomService.getZoomMeetingByBookingId(bookingId);
            return ResponseEntity.ok(new ApiResponse<>(true, "تم الحصول على بيانات اجتماع Zoom", meeting));
        } catch (Exception e) {
            log.error("Error getting Zoom meeting by booking ID {}: {}", bookingId, e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new ApiResponse<>(false, e.getMessage(), null));
        }
    }

    /**
     * Update Zoom meeting status
     * تحديث حالة اجتماع Zoom
     * 
     * @param id Meeting ID
     * @param statusUpdateDto Status update data
     * @return ResponseEntity with updated meeting data
     */
    @PutMapping("/meeting/{id}/status")
    public ResponseEntity<ApiResponse<ZoomMeetingResponseDto>> updateZoomMeetingStatus(
            @PathVariable Long id,
            @Valid @RequestBody ZoomMeetingStatusUpdateDto statusUpdateDto) {
        
        log.info("Updating Zoom meeting status for ID: {} to {}", id, statusUpdateDto.getStatus());
        
        try {
            ZoomMeetingResponseDto meeting = zoomService.updateZoomMeetingStatus(id, statusUpdateDto);
            return ResponseEntity.ok(new ApiResponse<>(true, "تم تحديث حالة اجتماع Zoom بنجاح", meeting));
        } catch (Exception e) {
            log.error("Error updating Zoom meeting status for ID {}: {}", id, e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new ApiResponse<>(false, e.getMessage(), null));
        }
    }

    /**
     * Get host's Zoom meetings
     * الحصول على اجتماعات Zoom للمضيف
     * 
     * @param hostId Host ID
     * @return ResponseEntity with list of host's meetings
     */
    @GetMapping("/meetings/host/{hostId}")
    public ResponseEntity<ApiResponse<List<ZoomMeetingResponseDto>>> getHostZoomMeetings(@PathVariable Long hostId) {
        log.info("Getting Zoom meetings for host: {}", hostId);
        
        try {
            List<ZoomMeetingResponseDto> meetings = zoomService.getHostZoomMeetings(hostId);
            return ResponseEntity.ok(new ApiResponse<>(true, "تم الحصول على اجتماعات Zoom للمضيف", meetings));
        } catch (Exception e) {
            log.error("Error getting host Zoom meetings for ID {}: {}", hostId, e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse<>(false, "حدث خطأ في الحصول على اجتماعات Zoom", null));
        }
    }

    /**
     * Get upcoming Zoom meetings for host
     * الحصول على اجتماعات Zoom القادمة للمضيف
     * 
     * @param hostId Host ID
     * @return ResponseEntity with list of upcoming meetings
     */
    @GetMapping("/meetings/host/{hostId}/upcoming")
    public ResponseEntity<ApiResponse<List<ZoomMeetingResponseDto>>> getUpcomingHostMeetings(@PathVariable Long hostId) {
        log.info("Getting upcoming Zoom meetings for host: {}", hostId);
        
        try {
            List<ZoomMeetingResponseDto> meetings = zoomService.getUpcomingHostMeetings(hostId);
            return ResponseEntity.ok(new ApiResponse<>(true, "تم الحصول على الاجتماعات القادمة", meetings));
        } catch (Exception e) {
            log.error("Error getting upcoming host meetings for ID {}: {}", hostId, e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse<>(false, "حدث خطأ في الحصول على الاجتماعات القادمة", null));
        }
    }

    /**
     * Get active Zoom meetings for host
     * الحصول على اجتماعات Zoom النشطة للمضيف
     * 
     * @param hostId Host ID
     * @return ResponseEntity with list of active meetings
     */
    @GetMapping("/meetings/host/{hostId}/active")
    public ResponseEntity<ApiResponse<List<ZoomMeetingResponseDto>>> getActiveHostMeetings(@PathVariable Long hostId) {
        log.info("Getting active Zoom meetings for host: {}", hostId);
        
        try {
            List<ZoomMeetingResponseDto> meetings = zoomService.getActiveHostMeetings(hostId);
            return ResponseEntity.ok(new ApiResponse<>(true, "تم الحصول على الاجتماعات النشطة", meetings));
        } catch (Exception e) {
            log.error("Error getting active host meetings for ID {}: {}", hostId, e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse<>(false, "حدث خطأ في الحصول على الاجتماعات النشطة", null));
        }
    }

    /**
     * Start a Zoom meeting
     * بدء اجتماع Zoom
     * 
     * @param meetingId Meeting ID
     * @return ResponseEntity with started meeting data
     */
    @PostMapping("/meeting/{meetingId}/start")
    public ResponseEntity<ApiResponse<ZoomMeetingResponseDto>> startZoomMeeting(@PathVariable Long meetingId) {
        log.info("Starting Zoom meeting: {}", meetingId);
        
        try {
            ZoomMeetingResponseDto meeting = zoomService.startZoomMeeting(meetingId);
            return ResponseEntity.ok(new ApiResponse<>(true, "تم بدء اجتماع Zoom بنجاح", meeting));
        } catch (Exception e) {
            log.error("Error starting Zoom meeting {}: {}", meetingId, e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new ApiResponse<>(false, e.getMessage(), null));
        }
    }

    /**
     * End a Zoom meeting
     * إنهاء اجتماع Zoom
     * 
     * @param meetingId Meeting ID
     * @return ResponseEntity with ended meeting data
     */
    @PostMapping("/meeting/{meetingId}/end")
    public ResponseEntity<ApiResponse<ZoomMeetingResponseDto>> endZoomMeeting(@PathVariable Long meetingId) {
        log.info("Ending Zoom meeting: {}", meetingId);
        
        try {
            ZoomMeetingResponseDto meeting = zoomService.endZoomMeeting(meetingId);
            return ResponseEntity.ok(new ApiResponse<>(true, "تم إنهاء اجتماع Zoom بنجاح", meeting));
        } catch (Exception e) {
            log.error("Error ending Zoom meeting {}: {}", meetingId, e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new ApiResponse<>(false, e.getMessage(), null));
        }
    }

    /**
     * Get Zoom meeting statistics
     * الحصول على إحصائيات اجتماعات Zoom
     * 
     * @return ResponseEntity with meeting statistics
     */
    @GetMapping("/statistics")
    public ResponseEntity<ApiResponse<ZoomService.ZoomMeetingStatisticsDto>> getZoomMeetingStatistics() {
        log.info("Getting Zoom meeting statistics");
        
        try {
            ZoomService.ZoomMeetingStatisticsDto statistics = zoomService.getZoomMeetingStatistics();
            return ResponseEntity.ok(new ApiResponse<>(true, "تم الحصول على إحصائيات اجتماعات Zoom", statistics));
        } catch (Exception e) {
            log.error("Error getting Zoom meeting statistics: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse<>(false, "حدث خطأ في الحصول على الإحصائيات", null));
        }
    }

    /**
     * Webhook endpoint for Zoom callbacks
     * نقطة نهاية Webhook لاستدعاءات Zoom
     * 
     * @param zoomData Zoom callback data
     * @return ResponseEntity with webhook processing result
     */
    @PostMapping("/webhook")
    public ResponseEntity<ApiResponse<String>> handleZoomWebhook(@RequestBody String zoomData) {
        log.info("Received Zoom webhook: {}", zoomData);
        
        try {
            // TODO: Implement Zoom webhook processing logic
            // Parse Zoom data and update meeting status accordingly
            return ResponseEntity.ok(new ApiResponse<>(true, "تم معالجة Zoom Webhook بنجاح", "processed"));
        } catch (Exception e) {
            log.error("Error processing Zoom webhook: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new ApiResponse<>(false, "فشل في معالجة Zoom Webhook", null));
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

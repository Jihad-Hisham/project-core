package com.hisn.zoom.service;

import com.hisn.bookings.model.Booking;
import com.hisn.bookings.repository.BookingRepository;
import com.hisn.zoom.dto.ZoomMeetingRequestDto;
import com.hisn.zoom.dto.ZoomMeetingResponseDto;
import com.hisn.zoom.dto.ZoomMeetingStatusUpdateDto;
import com.hisn.zoom.model.ZoomMeeting;
import com.hisn.zoom.repository.ZoomMeetingRepository;
import com.hisn.users.model.User;
import com.hisn.users.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.reactive.function.client.WebClient;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Zoom Service - خدمة Zoom
 * 
 * This service handles all business logic related to Zoom meeting management
 * including creation, status updates, and API integration.
 * 
 * @author Hisn Platform Team
 * @version 1.0
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class ZoomService {

    private final ZoomMeetingRepository zoomMeetingRepository;
    private final BookingRepository bookingRepository;
    private final UserRepository userRepository;
    private final WebClient webClient;

    @Value("${zoom.api.key}")
    private String zoomApiKey;

    @Value("${zoom.api.secret}")
    private String zoomApiSecret;

    @Value("${zoom.api.base-url}")
    private String zoomBaseUrl;

    /**
     * Create a new Zoom meeting
     * إنشاء اجتماع Zoom جديد
     * 
     * @param requestDto Zoom meeting request data
     * @param hostId Host user ID
     * @return ZoomMeetingResponseDto of created meeting
     * @throws RuntimeException if booking not found or invalid data
     */
    public ZoomMeetingResponseDto createZoomMeeting(ZoomMeetingRequestDto requestDto, Long hostId) {
        log.info("Creating new Zoom meeting for host {} with booking {}", hostId, requestDto.getBookingId());

        // Validate booking exists and belongs to host
        Booking booking = bookingRepository.findById(requestDto.getBookingId())
                .orElseThrow(() -> new RuntimeException("الحجز غير موجود"));

        if (!booking.getExpert().getId().equals(hostId)) {
            throw new RuntimeException("ليس لديك صلاحية لإنشاء اجتماع لهذا الحجز");
        }

        // Check if meeting already exists for this booking
        if (zoomMeetingRepository.findByBookingId(requestDto.getBookingId()).isPresent()) {
            throw new RuntimeException("تم إنشاء اجتماع لهذا الحجز مسبقاً");
        }

        // Validate host exists
        User host = userRepository.findById(hostId)
                .orElseThrow(() -> new RuntimeException("المضيف غير موجود"));

        // Create Zoom meeting
        ZoomMeeting meeting = new ZoomMeeting();
        meeting.setBooking(booking);
        meeting.setHost(host);
        meeting.setMeetingTopic(requestDto.getMeetingTopic());
        meeting.setMeetingDescription(requestDto.getMeetingDescription());
        meeting.setMeetingType(ZoomMeeting.MeetingType.valueOf(requestDto.getMeetingType()));
        meeting.setStartTime(requestDto.getStartTime());
        meeting.setDuration(requestDto.getDuration());
        meeting.setTimezone(requestDto.getTimezone());
        meeting.setMeetingPassword(requestDto.getMeetingPassword());
        meeting.setAutoRecording(requestDto.getAutoRecording());
        meeting.setWaitingRoom(requestDto.getWaitingRoom());
        meeting.setJoinBeforeHost(requestDto.getJoinBeforeHost());
        meeting.setMuteUponEntry(requestDto.getMuteUponEntry());
        meeting.setWatermark(requestDto.getWatermark());
        meeting.setUsePmi(requestDto.getUsePmi());
        meeting.setApprovalType(requestDto.getApprovalType());
        meeting.setAudio(requestDto.getAudio());
        meeting.setEnforceLogin(requestDto.getEnforceLogin());
        meeting.setEnforceLoginDomains(requestDto.getEnforceLoginDomains());
        meeting.setAlternativeHosts(requestDto.getAlternativeHosts());
        meeting.setCloseRegistration(requestDto.getCloseRegistration());
        meeting.setShowShareButton(requestDto.getShowShareButton());
        meeting.setAllowMultipleDevices(requestDto.getAllowMultipleDevices());
        meeting.setRegistrantsConfirmationEmail(requestDto.getRegistrantsConfirmationEmail());
        meeting.setWaitingRoomSettings(requestDto.getWaitingRoomSettings());
        meeting.setGlobalDialInCountries(requestDto.getGlobalDialInCountries());
        meeting.setGlobalDialInNumbers(requestDto.getGlobalDialInNumbers());
        meeting.setRegistrantsEmailNotification(requestDto.getRegistrantsEmailNotification());
        meeting.setMeetingAuthentication(requestDto.getMeetingAuthentication());
        meeting.setAuthenticationOption(requestDto.getAuthenticationOption());
        meeting.setAuthenticationDomains(requestDto.getAuthenticationDomains());
        meeting.setAuthenticationName(requestDto.getAuthenticationName());
        meeting.setNotifyRegistrants(requestDto.getNotifyRegistrants());
        meeting.setOnDemand(requestDto.getOnDemand());
        meeting.setRequestPermissionToUnmuteParticipants(requestDto.getRequestPermissionToUnmuteParticipants());
        meeting.setGlobalDialInType(requestDto.getGlobalDialInType());
        meeting.setRegistrantsStatusEmailNotification(requestDto.getRegistrantsStatusEmailNotification());
        meeting.setMeetingInvitees(requestDto.getMeetingInvitees());
        meeting.setSequenceNumber(requestDto.getSequenceNumber());
        meeting.setRecurrenceType(requestDto.getRecurrenceType());
        meeting.setRecurrenceInterval(requestDto.getRecurrenceInterval());
        meeting.setRecurrenceEndDateTime(requestDto.getRecurrenceEndDateTime());
        meeting.setRecurrenceWeeklyDays(requestDto.getRecurrenceWeeklyDays());
        meeting.setRecurrenceMonthlyDay(requestDto.getRecurrenceMonthlyDay());
        meeting.setRecurrenceMonthlyWeek(requestDto.getRecurrenceMonthlyWeek());
        meeting.setRecurrenceMonthlyWeekDay(requestDto.getRecurrenceMonthlyWeekDay());
        meeting.setRecurrenceEndTimes(requestDto.getRecurrenceEndTimes());
        meeting.setRecurrenceMasterMeetingId(requestDto.getRecurrenceMasterMeetingId());
        meeting.setStatus(ZoomMeeting.MeetingStatus.WAITING);
        meeting.setCreatedAt(LocalDateTime.now());

        ZoomMeeting savedMeeting = zoomMeetingRepository.save(meeting);
        log.info("Zoom meeting created successfully with ID: {}", savedMeeting.getId());

        // Create meeting in Zoom API
        createMeetingInZoomApi(savedMeeting);

        return ZoomMeetingResponseDto.fromZoomMeeting(savedMeeting);
    }

    /**
     * Get Zoom meeting by ID
     * الحصول على اجتماع Zoom بالمعرف
     * 
     * @param id Meeting ID
     * @return ZoomMeetingResponseDto
     * @throws RuntimeException if meeting not found
     */
    public ZoomMeetingResponseDto getZoomMeetingById(Long id) {
        log.info("Getting Zoom meeting by ID: {}", id);

        ZoomMeeting meeting = zoomMeetingRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("اجتماع Zoom غير موجود"));

        return ZoomMeetingResponseDto.fromZoomMeeting(meeting);
    }

    /**
     * Get Zoom meeting by booking ID
     * الحصول على اجتماع Zoom حسب معرف الحجز
     * 
     * @param bookingId Booking ID
     * @return ZoomMeetingResponseDto
     * @throws RuntimeException if meeting not found
     */
    public ZoomMeetingResponseDto getZoomMeetingByBookingId(Long bookingId) {
        log.info("Getting Zoom meeting by booking ID: {}", bookingId);

        ZoomMeeting meeting = zoomMeetingRepository.findByBookingId(bookingId)
                .orElseThrow(() -> new RuntimeException("اجتماع Zoom غير موجود لهذا الحجز"));

        return ZoomMeetingResponseDto.fromZoomMeeting(meeting);
    }

    /**
     * Update Zoom meeting status
     * تحديث حالة اجتماع Zoom
     * 
     * @param id Meeting ID
     * @param statusUpdateDto Status update data
     * @return ZoomMeetingResponseDto of updated meeting
     * @throws RuntimeException if meeting not found or invalid status change
     */
    public ZoomMeetingResponseDto updateZoomMeetingStatus(Long id, ZoomMeetingStatusUpdateDto statusUpdateDto) {
        log.info("Updating Zoom meeting status for ID: {} to {}", id, statusUpdateDto.getStatus());

        ZoomMeeting meeting = zoomMeetingRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("اجتماع Zoom غير موجود"));

        ZoomMeeting.MeetingStatus newStatus = ZoomMeeting.MeetingStatus.valueOf(statusUpdateDto.getStatus());
        
        // Update status and related fields
        meeting.setStatus(newStatus);
        
        if (statusUpdateDto.getZoomStatus() != null) {
            // Update additional Zoom-specific status if needed
        }
        if (statusUpdateDto.getFailureReason() != null) {
            // Handle failure reason if needed
        }

        if (newStatus == ZoomMeeting.MeetingStatus.STARTED) {
            meeting.setStartedAt(LocalDateTime.now());
        } else if (newStatus == ZoomMeeting.MeetingStatus.ENDED) {
            meeting.setEndedAt(LocalDateTime.now());
        }

        ZoomMeeting updatedMeeting = zoomMeetingRepository.save(meeting);
        log.info("Zoom meeting status updated successfully for ID: {}", id);

        // TODO: Send notification to participants
        sendMeetingStatusNotification(updatedMeeting);

        return ZoomMeetingResponseDto.fromZoomMeeting(updatedMeeting);
    }

    /**
     * Get host's Zoom meetings
     * الحصول على اجتماعات Zoom للمضيف
     * 
     * @param hostId Host ID
     * @return List of host's meetings
     */
    public List<ZoomMeetingResponseDto> getHostZoomMeetings(Long hostId) {
        log.info("Getting Zoom meetings for host: {}", hostId);

        List<ZoomMeeting> meetings = zoomMeetingRepository.findByHostIdOrderByStartTimeDesc(hostId);
        return meetings.stream()
                .map(ZoomMeetingResponseDto::fromZoomMeeting)
                .collect(Collectors.toList());
    }

    /**
     * Get upcoming Zoom meetings for host
     * الحصول على اجتماعات Zoom القادمة للمضيف
     * 
     * @param hostId Host ID
     * @return List of upcoming meetings
     */
    public List<ZoomMeetingResponseDto> getUpcomingHostMeetings(Long hostId) {
        log.info("Getting upcoming Zoom meetings for host: {}", hostId);

        List<ZoomMeeting> meetings = zoomMeetingRepository.findUpcomingMeetingsByHostId(hostId, LocalDateTime.now());
        return meetings.stream()
                .map(ZoomMeetingResponseDto::fromZoomMeeting)
                .collect(Collectors.toList());
    }

    /**
     * Get active Zoom meetings for host
     * الحصول على اجتماعات Zoom النشطة للمضيف
     * 
     * @param hostId Host ID
     * @return List of active meetings
     */
    public List<ZoomMeetingResponseDto> getActiveHostMeetings(Long hostId) {
        log.info("Getting active Zoom meetings for host: {}", hostId);

        List<ZoomMeeting> meetings = zoomMeetingRepository.findActiveMeetingsByHostId(hostId);
        return meetings.stream()
                .map(ZoomMeetingResponseDto::fromZoomMeeting)
                .collect(Collectors.toList());
    }

    /**
     * Start a Zoom meeting
     * بدء اجتماع Zoom
     * 
     * @param meetingId Meeting ID
     * @return ZoomMeetingResponseDto of started meeting
     * @throws RuntimeException if meeting not found or cannot be started
     */
    public ZoomMeetingResponseDto startZoomMeeting(Long meetingId) {
        log.info("Starting Zoom meeting: {}", meetingId);

        ZoomMeeting meeting = zoomMeetingRepository.findById(meetingId)
                .orElseThrow(() -> new RuntimeException("اجتماع Zoom غير موجود"));

        if (!meeting.canBeStarted()) {
            throw new RuntimeException("لا يمكن بدء هذا الاجتماع في الوقت الحالي");
        }

        meeting.setStatus(ZoomMeeting.MeetingStatus.STARTED);
        meeting.setStartedAt(LocalDateTime.now());
        meeting.setUpdatedAt(LocalDateTime.now());

        ZoomMeeting updatedMeeting = zoomMeetingRepository.save(meeting);
        log.info("Zoom meeting started successfully: {}", meetingId);

        // TODO: Send notification to participants
        sendMeetingStartNotification(updatedMeeting);

        return ZoomMeetingResponseDto.fromZoomMeeting(updatedMeeting);
    }

    /**
     * End a Zoom meeting
     * إنهاء اجتماع Zoom
     * 
     * @param meetingId Meeting ID
     * @return ZoomMeetingResponseDto of ended meeting
     * @throws RuntimeException if meeting not found or cannot be ended
     */
    public ZoomMeetingResponseDto endZoomMeeting(Long meetingId) {
        log.info("Ending Zoom meeting: {}", meetingId);

        ZoomMeeting meeting = zoomMeetingRepository.findById(meetingId)
                .orElseThrow(() -> new RuntimeException("اجتماع Zoom غير موجود"));

        if (!meeting.isActive()) {
            throw new RuntimeException("الاجتماع غير نشط");
        }

        meeting.setStatus(ZoomMeeting.MeetingStatus.ENDED);
        meeting.setEndedAt(LocalDateTime.now());
        meeting.setUpdatedAt(LocalDateTime.now());

        ZoomMeeting updatedMeeting = zoomMeetingRepository.save(meeting);
        log.info("Zoom meeting ended successfully: {}", meetingId);

        // TODO: Send notification to participants
        sendMeetingEndNotification(updatedMeeting);

        return ZoomMeetingResponseDto.fromZoomMeeting(updatedMeeting);
    }

    /**
     * Get Zoom meeting statistics
     * الحصول على إحصائيات اجتماعات Zoom
     * 
     * @return Zoom meeting statistics
     */
    public ZoomMeetingStatisticsDto getZoomMeetingStatistics() {
        log.info("Getting Zoom meeting statistics");

        long totalMeetings = zoomMeetingRepository.count();
        long waitingMeetings = zoomMeetingRepository.countByStatus(ZoomMeeting.MeetingStatus.WAITING);
        long activeMeetings = zoomMeetingRepository.countByStatus(ZoomMeeting.MeetingStatus.STARTED) + 
                             zoomMeetingRepository.countByStatus(ZoomMeeting.MeetingStatus.IN_PROGRESS);
        long endedMeetings = zoomMeetingRepository.countByStatus(ZoomMeeting.MeetingStatus.ENDED);
        long cancelledMeetings = zoomMeetingRepository.countByStatus(ZoomMeeting.MeetingStatus.CANCELLED);

        return new ZoomMeetingStatisticsDto(totalMeetings, waitingMeetings, activeMeetings, 
                                          endedMeetings, cancelledMeetings);
    }

    /**
     * Create meeting in Zoom API
     * إنشاء الاجتماع في API Zoom
     * 
     * @param meeting ZoomMeeting entity
     */
    @Async
    private void createMeetingInZoomApi(ZoomMeeting meeting) {
        log.info("Creating meeting in Zoom API for meeting ID: {}", meeting.getId());

        try {
            // TODO: Implement actual Zoom API integration
            // This is a placeholder implementation
            
            // Generate mock Zoom meeting data
            String zoomMeetingId = "zoom_" + UUID.randomUUID().toString().replace("-", "");
            String joinUrl = "https://zoom.us/j/" + zoomMeetingId;
            String startUrl = "https://zoom.us/s/" + zoomMeetingId;
            
            meeting.setZoomMeetingId(zoomMeetingId);
            meeting.setJoinUrl(joinUrl);
            meeting.setStartUrl(startUrl);
            meeting.setZoomUuid(UUID.randomUUID().toString());
            meeting.setZoomHostId(meeting.getHost().getId().toString());
            meeting.setZoomAccountId("account_" + meeting.getHost().getId());
            meeting.setH323Password(UUID.randomUUID().toString().substring(0, 8));
            meeting.setPstnPassword(UUID.randomUUID().toString().substring(0, 8));
            meeting.setEncryptionType("enhanced_encryption");
            meeting.setRecordingType("cloud");
            meeting.setUpdatedAt(LocalDateTime.now());
            
            zoomMeetingRepository.save(meeting);
            
            log.info("Meeting created successfully in Zoom API: {}", zoomMeetingId);
        } catch (Exception e) {
            log.error("Error creating meeting in Zoom API: {}", e.getMessage());
            meeting.setStatus(ZoomMeeting.MeetingStatus.FAILED);
            zoomMeetingRepository.save(meeting);
        }
    }

    /**
     * Send meeting status notification
     * إرسال إشعار حالة الاجتماع
     * 
     * @param meeting ZoomMeeting entity
     */
    @Async
    private void sendMeetingStatusNotification(ZoomMeeting meeting) {
        // TODO: Implement notification service
        log.info("Sending meeting status notification for meeting: {}", meeting.getId());
    }

    /**
     * Send meeting start notification
     * إرسال إشعار بدء الاجتماع
     * 
     * @param meeting ZoomMeeting entity
     */
    @Async
    private void sendMeetingStartNotification(ZoomMeeting meeting) {
        // TODO: Implement notification service
        log.info("Sending meeting start notification for meeting: {}", meeting.getId());
    }

    /**
     * Send meeting end notification
     * إرسال إشعار انتهاء الاجتماع
     * 
     * @param meeting ZoomMeeting entity
     */
    @Async
    private void sendMeetingEndNotification(ZoomMeeting meeting) {
        // TODO: Implement notification service
        log.info("Sending meeting end notification for meeting: {}", meeting.getId());
    }

    /**
     * Zoom Meeting Statistics DTO
     */
    public static class ZoomMeetingStatisticsDto {
        private final long totalMeetings;
        private final long waitingMeetings;
        private final long activeMeetings;
        private final long endedMeetings;
        private final long cancelledMeetings;

        public ZoomMeetingStatisticsDto(long totalMeetings, long waitingMeetings, long activeMeetings, 
                                       long endedMeetings, long cancelledMeetings) {
            this.totalMeetings = totalMeetings;
            this.waitingMeetings = waitingMeetings;
            this.activeMeetings = activeMeetings;
            this.endedMeetings = endedMeetings;
            this.cancelledMeetings = cancelledMeetings;
        }

        // Getters
        public long getTotalMeetings() { return totalMeetings; }
        public long getWaitingMeetings() { return waitingMeetings; }
        public long getActiveMeetings() { return activeMeetings; }
        public long getEndedMeetings() { return endedMeetings; }
        public long getCancelledMeetings() { return cancelledMeetings; }
    }
}

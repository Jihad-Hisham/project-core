package com.hisn.zoom.model;

import com.hisn.bookings.model.Booking;
import com.hisn.users.model.User;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

/**
 * Zoom Meeting Entity - نموذج اجتماع Zoom
 * 
 * This entity represents Zoom meetings created for booking sessions.
 * Includes meeting details, URLs, and status information.
 * 
 * @author Hisn Platform Team
 * @version 1.0
 */
@Entity
@Table(name = "zoom_meetings")
@Data
@NoArgsConstructor
@AllArgsConstructor
@EntityListeners(AuditingEntityListener.class)
public class ZoomMeeting {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "booking_id", nullable = false)
    @NotNull(message = "الحجز مطلوب")
    private Booking booking;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "host_id", nullable = false)
    @NotNull(message = "المضيف مطلوب")
    private User host;

    @Column(name = "zoom_meeting_id", unique = true, nullable = false)
    private String zoomMeetingId;

    @Column(name = "meeting_topic", nullable = false)
    private String meetingTopic;

    @Column(name = "meeting_description", length = 2000)
    private String meetingDescription;

    @Column(name = "meeting_type", nullable = false)
    @Enumerated(EnumType.STRING)
    private MeetingType meetingType = MeetingType.INSTANT;

    @Column(name = "start_time", nullable = false)
    private LocalDateTime startTime;

    @Column(name = "duration", nullable = false)
    private Integer duration; // in minutes

    @Column(name = "timezone", nullable = false)
    private String timezone = "Asia/Riyadh";

    @Column(name = "join_url", nullable = false)
    private String joinUrl;

    @Column(name = "start_url", nullable = false)
    private String startUrl;

    @Column(name = "meeting_password")
    private String meetingPassword;

    @Column(name = "status", nullable = false)
    @Enumerated(EnumType.STRING)
    private MeetingStatus status = MeetingStatus.WAITING;

    @Column(name = "zoom_host_id")
    private String zoomHostId;

    @Column(name = "zoom_account_id")
    private String zoomAccountId;

    @Column(name = "zoom_uuid")
    private String zoomUuid;

    @Column(name = "h323_password")
    private String h323Password;

    @Column(name = "pstn_password")
    private String pstnPassword;

    @Column(name = "encryption_type")
    private String encryptionType;

    @Column(name = "recording_type")
    private String recordingType;

    @Column(name = "auto_recording")
    private String autoRecording = "none";

    @Column(name = "waiting_room")
    private Boolean waitingRoom = true;

    @Column(name = "join_before_host")
    private Boolean joinBeforeHost = false;

    @Column(name = "mute_upon_entry")
    private Boolean muteUponEntry = true;

    @Column(name = "watermark")
    private Boolean watermark = false;

    @Column(name = "use_pmi")
    private Boolean usePmi = false;

    @Column(name = "approval_type")
    private Integer approvalType = 0; // 0: Automatically approve, 1: Manually approve, 2: No registration required

    @Column(name = "audio")
    private String audio = "both"; // both, telephony, voip

    @Column(name = "auto_recording")
    private String autoRecordingType = "none"; // none, local, cloud

    @Column(name = "enforce_login")
    private Boolean enforceLogin = false;

    @Column(name = "enforce_login_domains")
    private String enforceLoginDomains;

    @Column(name = "alternative_hosts")
    private String alternativeHosts;

    @Column(name = "close_registration")
    private Boolean closeRegistration = false;

    @Column(name = "show_share_button")
    private Boolean showShareButton = true;

    @Column(name = "allow_multiple_devices")
    private Boolean allowMultipleDevices = true;

    @Column(name = "registrants_confirmation_email")
    private Boolean registrantsConfirmationEmail = true;

    @Column(name = "waiting_room_settings")
    private String waitingRoomSettings;

    @Column(name = "global_dial_in_countries")
    private String globalDialInCountries;

    @Column(name = "global_dial_in_numbers")
    private String globalDialInNumbers;

    @Column(name = "registrants_email_notification")
    private Boolean registrantsEmailNotification = true;

    @Column(name = "meeting_authentication")
    private Boolean meetingAuthentication = false;

    @Column(name = "authentication_option")
    private String authenticationOption;

    @Column(name = "authentication_domains")
    private String authenticationDomains;

    @Column(name = "authentication_name")
    private String authenticationName;

    @Column(name = "notify_registrants")
    private Boolean notifyRegistrants = true;

    @Column(name = "on_demand")
    private Boolean onDemand = false;

    @Column(name = "request_permission_to_unmute_participants")
    private Boolean requestPermissionToUnmuteParticipants = false;

    @Column(name = "global_dial_in_type")
    private String globalDialInType;

    @Column(name = "registrants_status_email_notification")
    private Boolean registrantsStatusEmailNotification = true;

    @Column(name = "meeting_invitees")
    private String meetingInvitees;

    @Column(name = "sequence_number")
    private Integer sequenceNumber = 0;

    @Column(name = "recurrence_type")
    private Integer recurrenceType = 1; // 1: Daily, 2: Weekly, 3: Monthly

    @Column(name = "recurrence_interval")
    private Integer recurrenceInterval = 1;

    @Column(name = "recurrence_end_date_time")
    private LocalDateTime recurrenceEndDateTime;

    @Column(name = "recurrence_weekly_days")
    private String recurrenceWeeklyDays;

    @Column(name = "recurrence_monthly_day")
    private Integer recurrenceMonthlyDay;

    @Column(name = "recurrence_monthly_week")
    private Integer recurrenceMonthlyWeek;

    @Column(name = "recurrence_monthly_week_day")
    private Integer recurrenceMonthlyWeekDay;

    @Column(name = "recurrence_end_times")
    private Integer recurrenceEndTimes;

    @Column(name = "recurrence_master_meeting_id")
    private String recurrenceMasterMeetingId;

    @Column(name = "created_at", nullable = false, updatable = false)
    @CreatedDate
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    @LastModifiedDate
    private LocalDateTime updatedAt;

    @Column(name = "started_at")
    private LocalDateTime startedAt;

    @Column(name = "ended_at")
    private LocalDateTime endedAt;

    /**
     * Check if meeting is active
     * التحقق من أن الاجتماع نشط
     * 
     * @return true if meeting is active
     */
    public boolean isActive() {
        return status == MeetingStatus.STARTED || status == MeetingStatus.IN_PROGRESS;
    }

    /**
     * Check if meeting is waiting
     * التحقق من أن الاجتماع في الانتظار
     * 
     * @return true if meeting is waiting
     */
    public boolean isWaiting() {
        return status == MeetingStatus.WAITING;
    }

    /**
     * Check if meeting is ended
     * التحقق من أن الاجتماع انتهى
     * 
     * @return true if meeting is ended
     */
    public boolean isEnded() {
        return status == MeetingStatus.ENDED;
    }

    /**
     * Check if meeting can be started
     * التحقق من إمكانية بدء الاجتماع
     * 
     * @return true if meeting can be started
     */
    public boolean canBeStarted() {
        return status == MeetingStatus.WAITING && 
               startTime.isBefore(LocalDateTime.now().plusMinutes(10)); // Can start 10 minutes before scheduled time
    }

    /**
     * Check if meeting should be ended
     * التحقق من أن الاجتماع يجب أن ينتهي
     * 
     * @return true if meeting should be ended
     */
    public boolean shouldBeEnded() {
        return isActive() && 
               startTime.plusMinutes(duration).isBefore(LocalDateTime.now());
    }
}

/**
 * Meeting Type Enum - أنواع الاجتماعات
 */
enum MeetingType {
    INSTANT,    // فوري
    SCHEDULED,  // مجدول
    RECURRING,  // متكرر
    FIXED       // ثابت
}

/**
 * Meeting Status Enum - حالات الاجتماع
 */
enum MeetingStatus {
    WAITING,        // في الانتظار
    STARTED,        // بدأ
    IN_PROGRESS,    // قيد التنفيذ
    ENDED,          // انتهى
    CANCELLED,      // ملغي
    FAILED          // فشل
}

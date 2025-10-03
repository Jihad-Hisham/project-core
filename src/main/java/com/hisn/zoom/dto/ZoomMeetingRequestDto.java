package com.hisn.zoom.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * Zoom Meeting Request DTO - نموذج طلب اجتماع Zoom
 * 
 * This DTO is used for creating new Zoom meeting requests.
 * Contains validation annotations for data integrity.
 * 
 * @author Hisn Platform Team
 * @version 1.0
 */
@Data
public class ZoomMeetingRequestDto {

    @NotNull(message = "معرف الحجز مطلوب")
    private Long bookingId;

    @NotNull(message = "موضوع الاجتماع مطلوب")
    private String meetingTopic;

    private String meetingDescription;

    @NotNull(message = "نوع الاجتماع مطلوب")
    private String meetingType; // INSTANT, SCHEDULED, RECURRING, FIXED

    @NotNull(message = "وقت البداية مطلوب")
    private LocalDateTime startTime;

    @NotNull(message = "مدة الاجتماع مطلوبة")
    @Positive(message = "مدة الاجتماع يجب أن تكون أكبر من صفر")
    private Integer duration; // in minutes

    private String timezone = "Asia/Riyadh";
    private String meetingPassword;
    private String autoRecording = "none"; // none, local, cloud
    private Boolean waitingRoom = true;
    private Boolean joinBeforeHost = false;
    private Boolean muteUponEntry = true;
    private Boolean watermark = false;
    private Boolean usePmi = false;
    private Integer approvalType = 0; // 0: Automatically approve, 1: Manually approve, 2: No registration required
    private String audio = "both"; // both, telephony, voip
    private Boolean enforceLogin = false;
    private String enforceLoginDomains;
    private String alternativeHosts;
    private Boolean closeRegistration = false;
    private Boolean showShareButton = true;
    private Boolean allowMultipleDevices = true;
    private Boolean registrantsConfirmationEmail = true;
    private String waitingRoomSettings;
    private String globalDialInCountries;
    private String globalDialInNumbers;
    private Boolean registrantsEmailNotification = true;
    private Boolean meetingAuthentication = false;
    private String authenticationOption;
    private String authenticationDomains;
    private String authenticationName;
    private Boolean notifyRegistrants = true;
    private Boolean onDemand = false;
    private Boolean requestPermissionToUnmuteParticipants = false;
    private String globalDialInType;
    private Boolean registrantsStatusEmailNotification = true;
    private String meetingInvitees;
    private Integer sequenceNumber = 0;
    private Integer recurrenceType = 1; // 1: Daily, 2: Weekly, 3: Monthly
    private Integer recurrenceInterval = 1;
    private LocalDateTime recurrenceEndDateTime;
    private String recurrenceWeeklyDays;
    private Integer recurrenceMonthlyDay;
    private Integer recurrenceMonthlyWeek;
    private Integer recurrenceMonthlyWeekDay;
    private Integer recurrenceEndTimes;
    private String recurrenceMasterMeetingId;
}

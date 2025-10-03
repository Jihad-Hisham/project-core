package com.hisn.zoom.dto;

import com.hisn.zoom.model.ZoomMeeting;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * Zoom Meeting Response DTO - نموذج استجابة اجتماع Zoom
 * 
 * This DTO is used for Zoom meeting data responses.
 * Includes meeting details and URLs.
 * 
 * @author Hisn Platform Team
 * @version 1.0
 */
@Data
public class ZoomMeetingResponseDto {

    private Long id;
    private Long bookingId;
    private Long hostId;
    private String zoomMeetingId;
    private String meetingTopic;
    private String meetingDescription;
    private String meetingType;
    private LocalDateTime startTime;
    private Integer duration;
    private String timezone;
    private String joinUrl;
    private String startUrl;
    private String meetingPassword;
    private String status;
    private String zoomHostId;
    private String zoomAccountId;
    private String zoomUuid;
    private String h323Password;
    private String pstnPassword;
    private String encryptionType;
    private String recordingType;
    private String autoRecording;
    private Boolean waitingRoom;
    private Boolean joinBeforeHost;
    private Boolean muteUponEntry;
    private Boolean watermark;
    private Boolean usePmi;
    private Integer approvalType;
    private String audio;
    private String autoRecordingType;
    private Boolean enforceLogin;
    private String enforceLoginDomains;
    private String alternativeHosts;
    private Boolean closeRegistration;
    private Boolean showShareButton;
    private Boolean allowMultipleDevices;
    private Boolean registrantsConfirmationEmail;
    private String waitingRoomSettings;
    private String globalDialInCountries;
    private String globalDialInNumbers;
    private Boolean registrantsEmailNotification;
    private Boolean meetingAuthentication;
    private String authenticationOption;
    private String authenticationDomains;
    private String authenticationName;
    private Boolean notifyRegistrants;
    private Boolean onDemand;
    private Boolean requestPermissionToUnmuteParticipants;
    private String globalDialInType;
    private Boolean registrantsStatusEmailNotification;
    private String meetingInvitees;
    private Integer sequenceNumber;
    private Integer recurrenceType;
    private Integer recurrenceInterval;
    private LocalDateTime recurrenceEndDateTime;
    private String recurrenceWeeklyDays;
    private Integer recurrenceMonthlyDay;
    private Integer recurrenceMonthlyWeek;
    private Integer recurrenceMonthlyWeekDay;
    private Integer recurrenceEndTimes;
    private String recurrenceMasterMeetingId;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private LocalDateTime startedAt;
    private LocalDateTime endedAt;

    /**
     * Convert ZoomMeeting entity to ZoomMeetingResponseDto
     * تحويل كيان اجتماع Zoom إلى نموذج الاستجابة
     * 
     * @param meeting ZoomMeeting entity
     * @return ZoomMeetingResponseDto
     */
    public static ZoomMeetingResponseDto fromZoomMeeting(ZoomMeeting meeting) {
        ZoomMeetingResponseDto dto = new ZoomMeetingResponseDto();
        dto.setId(meeting.getId());
        dto.setBookingId(meeting.getBooking().getId());
        dto.setHostId(meeting.getHost().getId());
        dto.setZoomMeetingId(meeting.getZoomMeetingId());
        dto.setMeetingTopic(meeting.getMeetingTopic());
        dto.setMeetingDescription(meeting.getMeetingDescription());
        dto.setMeetingType(meeting.getMeetingType().name());
        dto.setStartTime(meeting.getStartTime());
        dto.setDuration(meeting.getDuration());
        dto.setTimezone(meeting.getTimezone());
        dto.setJoinUrl(meeting.getJoinUrl());
        dto.setStartUrl(meeting.getStartUrl());
        dto.setMeetingPassword(meeting.getMeetingPassword());
        dto.setStatus(meeting.getStatus().name());
        dto.setZoomHostId(meeting.getZoomHostId());
        dto.setZoomAccountId(meeting.getZoomAccountId());
        dto.setZoomUuid(meeting.getZoomUuid());
        dto.setH323Password(meeting.getH323Password());
        dto.setPstnPassword(meeting.getPstnPassword());
        dto.setEncryptionType(meeting.getEncryptionType());
        dto.setRecordingType(meeting.getRecordingType());
        dto.setAutoRecording(meeting.getAutoRecording());
        dto.setWaitingRoom(meeting.getWaitingRoom());
        dto.setJoinBeforeHost(meeting.getJoinBeforeHost());
        dto.setMuteUponEntry(meeting.getMuteUponEntry());
        dto.setWatermark(meeting.getWatermark());
        dto.setUsePmi(meeting.getUsePmi());
        dto.setApprovalType(meeting.getApprovalType());
        dto.setAudio(meeting.getAudio());
        dto.setAutoRecordingType(meeting.getAutoRecordingType());
        dto.setEnforceLogin(meeting.getEnforceLogin());
        dto.setEnforceLoginDomains(meeting.getEnforceLoginDomains());
        dto.setAlternativeHosts(meeting.getAlternativeHosts());
        dto.setCloseRegistration(meeting.getCloseRegistration());
        dto.setShowShareButton(meeting.getShowShareButton());
        dto.setAllowMultipleDevices(meeting.getAllowMultipleDevices());
        dto.setRegistrantsConfirmationEmail(meeting.getRegistrantsConfirmationEmail());
        dto.setWaitingRoomSettings(meeting.getWaitingRoomSettings());
        dto.setGlobalDialInCountries(meeting.getGlobalDialInCountries());
        dto.setGlobalDialInNumbers(meeting.getGlobalDialInNumbers());
        dto.setRegistrantsEmailNotification(meeting.getRegistrantsEmailNotification());
        dto.setMeetingAuthentication(meeting.getMeetingAuthentication());
        dto.setAuthenticationOption(meeting.getAuthenticationOption());
        dto.setAuthenticationDomains(meeting.getAuthenticationDomains());
        dto.setAuthenticationName(meeting.getAuthenticationName());
        dto.setNotifyRegistrants(meeting.getNotifyRegistrants());
        dto.setOnDemand(meeting.getOnDemand());
        dto.setRequestPermissionToUnmuteParticipants(meeting.getRequestPermissionToUnmuteParticipants());
        dto.setGlobalDialInType(meeting.getGlobalDialInType());
        dto.setRegistrantsStatusEmailNotification(meeting.getRegistrantsStatusEmailNotification());
        dto.setMeetingInvitees(meeting.getMeetingInvitees());
        dto.setSequenceNumber(meeting.getSequenceNumber());
        dto.setRecurrenceType(meeting.getRecurrenceType());
        dto.setRecurrenceInterval(meeting.getRecurrenceInterval());
        dto.setRecurrenceEndDateTime(meeting.getRecurrenceEndDateTime());
        dto.setRecurrenceWeeklyDays(meeting.getRecurrenceWeeklyDays());
        dto.setRecurrenceMonthlyDay(meeting.getRecurrenceMonthlyDay());
        dto.setRecurrenceMonthlyWeek(meeting.getRecurrenceMonthlyWeek());
        dto.setRecurrenceMonthlyWeekDay(meeting.getRecurrenceMonthlyWeekDay());
        dto.setRecurrenceEndTimes(meeting.getRecurrenceEndTimes());
        dto.setRecurrenceMasterMeetingId(meeting.getRecurrenceMasterMeetingId());
        dto.setCreatedAt(meeting.getCreatedAt());
        dto.setUpdatedAt(meeting.getUpdatedAt());
        dto.setStartedAt(meeting.getStartedAt());
        dto.setEndedAt(meeting.getEndedAt());
        return dto;
    }
}

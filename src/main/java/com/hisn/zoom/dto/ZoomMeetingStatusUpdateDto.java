package com.hisn.zoom.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * Zoom Meeting Status Update DTO - نموذج تحديث حالة اجتماع Zoom
 * 
 * This DTO is used for updating Zoom meeting status.
 * 
 * @author Hisn Platform Team
 * @version 1.0
 */
@Data
public class ZoomMeetingStatusUpdateDto {

    @NotBlank(message = "حالة الاجتماع مطلوبة")
    private String status; // WAITING, STARTED, IN_PROGRESS, ENDED, CANCELLED, FAILED

    private String zoomStatus;
    private String zoomResponse;
    private String failureReason;
}

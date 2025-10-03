package com.hisn.zoom.repository;

import com.hisn.zoom.model.ZoomMeeting;
import com.hisn.users.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Zoom Meeting Repository Interface - واجهة مستودع اجتماعات Zoom
 * 
 * This repository provides data access methods for ZoomMeeting entities.
 * Includes custom queries for finding meetings by various criteria.
 * 
 * @author Hisn Platform Team
 * @version 1.0
 */
@Repository
public interface ZoomMeetingRepository extends JpaRepository<ZoomMeeting, Long> {

    /**
     * Find meeting by Zoom meeting ID
     * البحث عن الاجتماع حسب معرف اجتماع Zoom
     * 
     * @param zoomMeetingId Zoom meeting ID
     * @return Optional containing meeting if found
     */
    Optional<ZoomMeeting> findByZoomMeetingId(String zoomMeetingId);

    /**
     * Find meeting by booking
     * البحث عن الاجتماع حسب الحجز
     * 
     * @param bookingId Booking ID
     * @return Optional containing meeting if found
     */
    @Query("SELECT z FROM ZoomMeeting z WHERE z.booking.id = :bookingId")
    Optional<ZoomMeeting> findByBookingId(@Param("bookingId") Long bookingId);

    /**
     * Find meetings by host
     * البحث عن الاجتماعات حسب المضيف
     * 
     * @param host Host user entity
     * @return List of host's meetings
     */
    List<ZoomMeeting> findByHostOrderByStartTimeDesc(User host);

    /**
     * Find meetings by host ID
     * البحث عن الاجتماعات حسب معرف المضيف
     * 
     * @param hostId Host ID
     * @return List of host's meetings
     */
    @Query("SELECT z FROM ZoomMeeting z WHERE z.host.id = :hostId ORDER BY z.startTime DESC")
    List<ZoomMeeting> findByHostIdOrderByStartTimeDesc(@Param("hostId") Long hostId);

    /**
     * Find meetings by status
     * البحث عن الاجتماعات حسب الحالة
     * 
     * @param status Meeting status
     * @return List of meetings with specified status
     */
    List<ZoomMeeting> findByStatusOrderByStartTimeDesc(ZoomMeeting.MeetingStatus status);

    /**
     * Find meetings by meeting type
     * البحث عن الاجتماعات حسب نوع الاجتماع
     * 
     * @param meetingType Meeting type
     * @return List of meetings with specified type
     */
    List<ZoomMeeting> findByMeetingTypeOrderByStartTimeDesc(ZoomMeeting.MeetingType meetingType);

    /**
     * Find upcoming meetings for host
     * البحث عن الاجتماعات القادمة للمضيف
     * 
     * @param hostId Host ID
     * @return List of upcoming meetings
     */
    @Query("SELECT z FROM ZoomMeeting z WHERE z.host.id = :hostId AND z.startTime > :now AND z.status = 'WAITING' ORDER BY z.startTime ASC")
    List<ZoomMeeting> findUpcomingMeetingsByHostId(@Param("hostId") Long hostId, @Param("now") LocalDateTime now);

    /**
     * Find active meetings for host
     * البحث عن الاجتماعات النشطة للمضيف
     * 
     * @param hostId Host ID
     * @return List of active meetings
     */
    @Query("SELECT z FROM ZoomMeeting z WHERE z.host.id = :hostId AND z.status IN ('STARTED', 'IN_PROGRESS') ORDER BY z.startTime DESC")
    List<ZoomMeeting> findActiveMeetingsByHostId(@Param("hostId") Long hostId);

    /**
     * Find meetings by date range
     * البحث عن الاجتماعات حسب نطاق التاريخ
     * 
     * @param startDate Start date
     * @param endDate End date
     * @return List of meetings in date range
     */
    @Query("SELECT z FROM ZoomMeeting z WHERE z.startTime BETWEEN :startDate AND :endDate ORDER BY z.startTime ASC")
    List<ZoomMeeting> findMeetingsByDateRange(@Param("startDate") LocalDateTime startDate, 
                                             @Param("endDate") LocalDateTime endDate);

    /**
     * Find meetings by host and date range
     * البحث عن الاجتماعات حسب المضيف ونطاق التاريخ
     * 
     * @param hostId Host ID
     * @param startDate Start date
     * @param endDate End date
     * @return List of host's meetings in date range
     */
    @Query("SELECT z FROM ZoomMeeting z WHERE z.host.id = :hostId AND z.startTime BETWEEN :startDate AND :endDate ORDER BY z.startTime ASC")
    List<ZoomMeeting> findMeetingsByHostAndDateRange(@Param("hostId") Long hostId, 
                                                    @Param("startDate") LocalDateTime startDate, 
                                                    @Param("endDate") LocalDateTime endDate);

    /**
     * Find meetings that need to be started
     * البحث عن الاجتماعات التي تحتاج للبدء
     * 
     * @param now Current time
     * @return List of meetings that should be started
     */
    @Query("SELECT z FROM ZoomMeeting z WHERE z.status = 'WAITING' AND z.startTime <= :now AND z.startTime > :nowMinus10Minutes")
    List<ZoomMeeting> findMeetingsToStart(@Param("now") LocalDateTime now, 
                                         @Param("nowMinus10Minutes") LocalDateTime nowMinus10Minutes);

    /**
     * Find meetings that need to be ended
     * البحث عن الاجتماعات التي تحتاج للانتهاء
     * 
     * @param now Current time
     * @return List of meetings that should be ended
     */
    @Query("SELECT z FROM ZoomMeeting z WHERE z.status IN ('STARTED', 'IN_PROGRESS') AND z.startTime + INTERVAL z.duration MINUTE <= :now")
    List<ZoomMeeting> findMeetingsToEnd(@Param("now") LocalDateTime now);

    /**
     * Find meetings by duration range
     * البحث عن الاجتماعات حسب نطاق المدة
     * 
     * @param minDuration Minimum duration in minutes
     * @param maxDuration Maximum duration in minutes
     * @return List of meetings within duration range
     */
    @Query("SELECT z FROM ZoomMeeting z WHERE z.duration BETWEEN :minDuration AND :maxDuration ORDER BY z.startTime DESC")
    List<ZoomMeeting> findMeetingsByDurationRange(@Param("minDuration") Integer minDuration, 
                                                  @Param("maxDuration") Integer maxDuration);

    /**
     * Find meetings by topic
     * البحث عن الاجتماعات حسب الموضوع
     * 
     * @param topic Meeting topic
     * @return List of meetings with specified topic
     */
    @Query("SELECT z FROM ZoomMeeting z WHERE LOWER(z.meetingTopic) LIKE LOWER(CONCAT('%', :topic, '%')) ORDER BY z.startTime DESC")
    List<ZoomMeeting> findMeetingsByTopic(@Param("topic") String topic);

    /**
     * Find meetings by timezone
     * البحث عن الاجتماعات حسب المنطقة الزمنية
     * 
     * @param timezone Timezone
     * @return List of meetings with specified timezone
     */
    List<ZoomMeeting> findByTimezoneOrderByStartTimeDesc(String timezone);

    /**
     * Find recurring meetings
     * البحث عن الاجتماعات المتكررة
     * 
     * @return List of recurring meetings
     */
    @Query("SELECT z FROM ZoomMeeting z WHERE z.meetingType = 'RECURRING' ORDER BY z.startTime DESC")
    List<ZoomMeeting> findRecurringMeetings();

    /**
     * Find meetings with waiting room enabled
     * البحث عن الاجتماعات مع غرفة الانتظار مفعلة
     * 
     * @return List of meetings with waiting room enabled
     */
    @Query("SELECT z FROM ZoomMeeting z WHERE z.waitingRoom = true ORDER BY z.startTime DESC")
    List<ZoomMeeting> findMeetingsWithWaitingRoom();

    /**
     * Find meetings with recording enabled
     * البحث عن الاجتماعات مع التسجيل مفعل
     * 
     * @return List of meetings with recording enabled
     */
    @Query("SELECT z FROM ZoomMeeting z WHERE z.autoRecording != 'none' ORDER BY z.startTime DESC")
    List<ZoomMeeting> findMeetingsWithRecording();

    /**
     * Count meetings by status
     * عدد الاجتماعات حسب الحالة
     * 
     * @param status Meeting status
     * @return Number of meetings with specified status
     */
    long countByStatus(ZoomMeeting.MeetingStatus status);

    /**
     * Count meetings by host
     * عدد الاجتماعات حسب المضيف
     * 
     * @param host Host user entity
     * @return Number of host's meetings
     */
    long countByHost(User host);

    /**
     * Count meetings by meeting type
     * عدد الاجتماعات حسب نوع الاجتماع
     * 
     * @param meetingType Meeting type
     * @return Number of meetings with specified type
     */
    long countByMeetingType(ZoomMeeting.MeetingType meetingType);

    /**
     * Calculate total meeting duration by host
     * حساب إجمالي مدة الاجتماعات حسب المضيف
     * 
     * @param hostId Host ID
     * @return Total duration of host's meetings
     */
    @Query("SELECT COALESCE(SUM(z.duration), 0) FROM ZoomMeeting z WHERE z.host.id = :hostId AND z.status = 'ENDED'")
    Integer calculateTotalDurationByHostId(@Param("hostId") Long hostId);

    /**
     * Find meetings by UUID
     * البحث عن الاجتماعات حسب UUID
     * 
     * @param uuid Meeting UUID
     * @return Optional containing meeting if found
     */
    Optional<ZoomMeeting> findByZoomUuid(String uuid);

    /**
     * Find meetings by account ID
     * البحث عن الاجتماعات حسب معرف الحساب
     * 
     * @param accountId Account ID
     * @return List of meetings with specified account ID
     */
    List<ZoomMeeting> findByZoomAccountIdOrderByStartTimeDesc(String accountId);

    /**
     * Find meetings that are overdue
     * البحث عن الاجتماعات المتأخرة
     * 
     * @param now Current time
     * @return List of overdue meetings
     */
    @Query("SELECT z FROM ZoomMeeting z WHERE z.status = 'WAITING' AND z.startTime < :now ORDER BY z.startTime ASC")
    List<ZoomMeeting> findOverdueMeetings(@Param("now") LocalDateTime now);

    /**
     * Find meetings by alternative hosts
     * البحث عن الاجتماعات حسب المضيفين البديلين
     * 
     * @param hostId Host ID
     * @return List of meetings where user is alternative host
     */
    @Query("SELECT z FROM ZoomMeeting z WHERE z.alternativeHosts LIKE %:hostId% ORDER BY z.startTime DESC")
    List<ZoomMeeting> findMeetingsByAlternativeHost(@Param("hostId") String hostId);
}

package com.hisn.bookings.repository;

import com.hisn.bookings.model.Booking;
import com.hisn.users.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Booking Repository Interface - واجهة مستودع الحجوزات
 * 
 * This repository provides data access methods for Booking entities.
 * Includes custom queries for finding bookings by various criteria.
 * 
 * @author Hisn Platform Team
 * @version 1.0
 */
@Repository
public interface BookingRepository extends JpaRepository<Booking, Long> {

    /**
     * Find bookings by user
     * البحث عن الحجوزات حسب المستخدم
     * 
     * @param user User entity
     * @return List of user's bookings
     */
    List<Booking> findByUserOrderBySessionDateDesc(User user);

    /**
     * Find bookings by expert
     * البحث عن الحجوزات حسب المختص
     * 
     * @param expert Expert user entity
     * @return List of expert's bookings
     */
    List<Booking> findByExpertOrderBySessionDateDesc(User expert);

    /**
     * Find bookings by user ID
     * البحث عن الحجوزات حسب معرف المستخدم
     * 
     * @param userId User ID
     * @return List of user's bookings
     */
    @Query("SELECT b FROM Booking b WHERE b.user.id = :userId ORDER BY b.sessionDate DESC")
    List<Booking> findByUserIdOrderBySessionDateDesc(@Param("userId") Long userId);

    /**
     * Find bookings by expert ID
     * البحث عن الحجوزات حسب معرف المختص
     * 
     * @param expertId Expert ID
     * @return List of expert's bookings
     */
    @Query("SELECT b FROM Booking b WHERE b.expert.id = :expertId ORDER BY b.sessionDate DESC")
    List<Booking> findByExpertIdOrderBySessionDateDesc(@Param("expertId") Long expertId);

    /**
     * Find bookings by status
     * البحث عن الحجوزات حسب الحالة
     * 
     * @param status Booking status
     * @return List of bookings with specified status
     */
    List<Booking> findByStatusOrderBySessionDateDesc(Booking.BookingStatus status);

    /**
     * Find bookings by user and status
     * البحث عن الحجوزات حسب المستخدم والحالة
     * 
     * @param user User entity
     * @param status Booking status
     * @return List of user's bookings with specified status
     */
    List<Booking> findByUserAndStatusOrderBySessionDateDesc(User user, Booking.BookingStatus status);

    /**
     * Find bookings by expert and status
     * البحث عن الحجوزات حسب المختص والحالة
     * 
     * @param expert Expert user entity
     * @param status Booking status
     * @return List of expert's bookings with specified status
     */
    List<Booking> findByExpertAndStatusOrderBySessionDateDesc(User expert, Booking.BookingStatus status);

    /**
     * Find upcoming bookings for user
     * البحث عن الحجوزات القادمة للمستخدم
     * 
     * @param userId User ID
     * @return List of upcoming bookings
     */
    @Query("SELECT b FROM Booking b WHERE b.user.id = :userId AND b.sessionDate > :now AND b.status IN ('PENDING', 'CONFIRMED') ORDER BY b.sessionDate ASC")
    List<Booking> findUpcomingBookingsByUserId(@Param("userId") Long userId, @Param("now") LocalDateTime now);

    /**
     * Find upcoming bookings for expert
     * البحث عن الحجوزات القادمة للمختص
     * 
     * @param expertId Expert ID
     * @return List of upcoming bookings
     */
    @Query("SELECT b FROM Booking b WHERE b.expert.id = :expertId AND b.sessionDate > :now AND b.status IN ('PENDING', 'CONFIRMED') ORDER BY b.sessionDate ASC")
    List<Booking> findUpcomingBookingsByExpertId(@Param("expertId") Long expertId, @Param("now") LocalDateTime now);

    /**
     * Find bookings by date range
     * البحث عن الحجوزات حسب نطاق التاريخ
     * 
     * @param startDate Start date
     * @param endDate End date
     * @return List of bookings in date range
     */
    @Query("SELECT b FROM Booking b WHERE b.sessionDate BETWEEN :startDate AND :endDate ORDER BY b.sessionDate ASC")
    List<Booking> findBookingsByDateRange(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);

    /**
     * Find bookings by expert and date range
     * البحث عن الحجوزات حسب المختص ونطاق التاريخ
     * 
     * @param expertId Expert ID
     * @param startDate Start date
     * @param endDate End date
     * @return List of expert's bookings in date range
     */
    @Query("SELECT b FROM Booking b WHERE b.expert.id = :expertId AND b.sessionDate BETWEEN :startDate AND :endDate ORDER BY b.sessionDate ASC")
    List<Booking> findBookingsByExpertAndDateRange(@Param("expertId") Long expertId, 
                                                   @Param("startDate") LocalDateTime startDate, 
                                                   @Param("endDate") LocalDateTime endDate);

    /**
     * Find completed bookings for rating
     * البحث عن الحجوزات المكتملة للتقييم
     * 
     * @param userId User ID
     * @return List of completed bookings without rating
     */
    @Query("SELECT b FROM Booking b WHERE b.user.id = :userId AND b.status = 'COMPLETED' AND b.rating IS NULL ORDER BY b.completedAt DESC")
    List<Booking> findCompletedBookingsForRating(@Param("userId") Long userId);

    /**
     * Find bookings by session type
     * البحث عن الحجوزات حسب نوع الجلسة
     * 
     * @param sessionType Session type
     * @return List of bookings with specified session type
     */
    List<Booking> findBySessionTypeOrderBySessionDateDesc(Booking.SessionType sessionType);

    /**
     * Find bookings by price range
     * البحث عن الحجوزات حسب نطاق السعر
     * 
     * @param minPrice Minimum price
     * @param maxPrice Maximum price
     * @return List of bookings within price range
     */
    @Query("SELECT b FROM Booking b WHERE b.price BETWEEN :minPrice AND :maxPrice ORDER BY b.sessionDate DESC")
    List<Booking> findBookingsByPriceRange(@Param("minPrice") java.math.BigDecimal minPrice, 
                                          @Param("maxPrice") java.math.BigDecimal maxPrice);

    /**
     * Count bookings by status
     * عدد الحجوزات حسب الحالة
     * 
     * @param status Booking status
     * @return Number of bookings with specified status
     */
    long countByStatus(Booking.BookingStatus status);

    /**
     * Count bookings by user
     * عدد الحجوزات حسب المستخدم
     * 
     * @param user User entity
     * @return Number of user's bookings
     */
    long countByUser(User user);

    /**
     * Count bookings by expert
     * عدد الحجوزات حسب المختص
     * 
     * @param expert Expert user entity
     * @return Number of expert's bookings
     */
    long countByExpert(User expert);

    /**
     * Find booking by Zoom meeting ID
     * البحث عن الحجز حسب معرف اجتماع Zoom
     * 
     * @param zoomMeetingId Zoom meeting ID
     * @return Optional containing booking if found
     */
    Optional<Booking> findByZoomMeetingId(String zoomMeetingId);

    /**
     * Find bookings that need to be started (status change from CONFIRMED to IN_PROGRESS)
     * البحث عن الحجوزات التي تحتاج للبدء
     * 
     * @param now Current time
     * @return List of bookings that should be started
     */
    @Query("SELECT b FROM Booking b WHERE b.status = 'CONFIRMED' AND b.sessionDate <= :now AND b.sessionEndDate > :now")
    List<Booking> findBookingsToStart(@Param("now") LocalDateTime now);

    /**
     * Find bookings that need to be completed (status change from IN_PROGRESS to COMPLETED)
     * البحث عن الحجوزات التي تحتاج للإكمال
     * 
     * @param now Current time
     * @return List of bookings that should be completed
     */
    @Query("SELECT b FROM Booking b WHERE b.status = 'IN_PROGRESS' AND b.sessionEndDate <= :now")
    List<Booking> findBookingsToComplete(@Param("now") LocalDateTime now);

    /**
     * Find bookings by user and expert
     * البحث عن الحجوزات بين مستخدم ومختص محددين
     * 
     * @param userId User ID
     * @param expertId Expert ID
     * @return List of bookings between specific user and expert
     */
    @Query("SELECT b FROM Booking b WHERE b.user.id = :userId AND b.expert.id = :expertId ORDER BY b.sessionDate DESC")
    List<Booking> findBookingsByUserAndExpert(@Param("userId") Long userId, @Param("expertId") Long expertId);
}

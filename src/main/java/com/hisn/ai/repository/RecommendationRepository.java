package com.hisn.ai.repository;

import com.hisn.ai.model.Recommendation;
import com.hisn.users.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Recommendation Repository Interface - واجهة مستودع التوصيات
 * 
 * This repository provides data access methods for Recommendation entities.
 * Includes custom queries for finding recommendations by various criteria.
 * 
 * @author Hisn Platform Team
 * @version 1.0
 */
@Repository
public interface RecommendationRepository extends JpaRepository<Recommendation, Long> {

    /**
     * Find recommendations by user
     * البحث عن التوصيات حسب المستخدم
     * 
     * @param user User entity
     * @return List of user's recommendations
     */
    List<Recommendation> findByUserOrderByScoreDesc(User user);

    /**
     * Find recommendations by user ID
     * البحث عن التوصيات حسب معرف المستخدم
     * 
     * @param userId User ID
     * @return List of user's recommendations
     */
    @Query("SELECT r FROM Recommendation r WHERE r.user.id = :userId ORDER BY r.score DESC")
    List<Recommendation> findByUserIdOrderByScoreDesc(@Param("userId") Long userId);

    /**
     * Find active recommendations by user
     * البحث عن التوصيات النشطة حسب المستخدم
     * 
     * @param userId User ID
     * @return List of active recommendations
     */
    @Query("SELECT r FROM Recommendation r WHERE r.user.id = :userId AND r.status = 'ACTIVE' AND (r.expiresAt IS NULL OR r.expiresAt > :now) ORDER BY r.score DESC")
    List<Recommendation> findActiveRecommendationsByUserId(@Param("userId") Long userId, @Param("now") LocalDateTime now);

    /**
     * Find recommendations by type
     * البحث عن التوصيات حسب النوع
     * 
     * @param type Recommendation type
     * @return List of recommendations with specified type
     */
    List<Recommendation> findByTypeOrderByScoreDesc(Recommendation.RecommendationType type);

    /**
     * Find recommendations by status
     * البحث عن التوصيات حسب الحالة
     * 
     * @param status Recommendation status
     * @return List of recommendations with specified status
     */
    List<Recommendation> findByStatusOrderByScoreDesc(Recommendation.RecommendationStatus status);

    /**
     * Find recommendations by score range
     * البحث عن التوصيات حسب نطاق النقاط
     * 
     * @param minScore Minimum score
     * @param maxScore Maximum score
     * @return List of recommendations within score range
     */
    @Query("SELECT r FROM Recommendation r WHERE r.score BETWEEN :minScore AND :maxScore ORDER BY r.score DESC")
    List<Recommendation> findByScoreRangeOrderByScoreDesc(@Param("minScore") Double minScore, 
                                                         @Param("maxScore") Double maxScore);

    /**
     * Find high quality recommendations
     * البحث عن التوصيات عالية الجودة
     * 
     * @param userId User ID
     * @return List of high quality recommendations
     */
    @Query("SELECT r FROM Recommendation r WHERE r.user.id = :userId AND r.score >= 0.8 AND r.confidence >= 0.7 AND r.status = 'ACTIVE' ORDER BY r.score DESC")
    List<Recommendation> findHighQualityRecommendationsByUserId(@Param("userId") Long userId);

    /**
     * Find recommendations by expert
     * البحث عن التوصيات حسب المختص
     * 
     * @param expertId Expert ID
     * @return List of recommendations for specified expert
     */
    @Query("SELECT r FROM Recommendation r WHERE r.recommendedExpert.id = :expertId ORDER BY r.score DESC")
    List<Recommendation> findByRecommendedExpertIdOrderByScoreDesc(@Param("expertId") Long expertId);

    /**
     * Find viewed recommendations by user
     * البحث عن التوصيات المقروءة حسب المستخدم
     * 
     * @param userId User ID
     * @return List of viewed recommendations
     */
    @Query("SELECT r FROM Recommendation r WHERE r.user.id = :userId AND r.isViewed = true ORDER BY r.viewedAt DESC")
    List<Recommendation> findViewedRecommendationsByUserId(@Param("userId") Long userId);

    /**
     * Find clicked recommendations by user
     * البحث عن التوصيات المنقرة حسب المستخدم
     * 
     * @param userId User ID
     * @return List of clicked recommendations
     */
    @Query("SELECT r FROM Recommendation r WHERE r.user.id = :userId AND r.isClicked = true ORDER BY r.clickedAt DESC")
    List<Recommendation> findClickedRecommendationsByUserId(@Param("userId") Long userId);

    /**
     * Find booked recommendations by user
     * البحث عن التوصيات المحجوزة حسب المستخدم
     * 
     * @param userId User ID
     * @return List of booked recommendations
     */
    @Query("SELECT r FROM Recommendation r WHERE r.user.id = :userId AND r.isBooked = true ORDER BY r.bookedAt DESC")
    List<Recommendation> findBookedRecommendationsByUserId(@Param("userId") Long userId);

    /**
     * Find rated recommendations by user
     * البحث عن التوصيات المقيمة حسب المستخدم
     * 
     * @param userId User ID
     * @return List of rated recommendations
     */
    @Query("SELECT r FROM Recommendation r WHERE r.user.id = :userId AND r.isRated = true ORDER BY r.ratedAt DESC")
    List<Recommendation> findRatedRecommendationsByUserId(@Param("userId") Long userId);

    /**
     * Find successful recommendations
     * البحث عن التوصيات الناجحة
     * 
     * @return List of successful recommendations
     */
    @Query("SELECT r FROM Recommendation r WHERE r.isBooked = true AND r.isRated = true AND r.rating >= 4.0 ORDER BY r.score DESC")
    List<Recommendation> findSuccessfulRecommendations();

    /**
     * Find unsuccessful recommendations
     * البحث عن التوصيات غير الناجحة
     * 
     * @return List of unsuccessful recommendations
     */
    @Query("SELECT r FROM Recommendation r WHERE r.isRated = true AND r.rating < 3.0 ORDER BY r.score DESC")
    List<Recommendation> findUnsuccessfulRecommendations();

    /**
     * Find recommendations by algorithm version
     * البحث عن التوصيات حسب إصدار الخوارزمية
     * 
     * @param algorithmVersion Algorithm version
     * @return List of recommendations with specified algorithm version
     */
    List<Recommendation> findByAlgorithmVersionOrderByScoreDesc(String algorithmVersion);

    /**
     * Find recommendations by model name
     * البحث عن التوصيات حسب اسم النموذج
     * 
     * @param modelName Model name
     * @return List of recommendations with specified model name
     */
    List<Recommendation> findByModelNameOrderByScoreDesc(String modelName);

    /**
     * Find expired recommendations
     * البحث عن التوصيات المنتهية الصلاحية
     * 
     * @param now Current time
     * @return List of expired recommendations
     */
    @Query("SELECT r FROM Recommendation r WHERE r.expiresAt IS NOT NULL AND r.expiresAt < :now AND r.status = 'ACTIVE'")
    List<Recommendation> findExpiredRecommendations(@Param("now") LocalDateTime now);

    /**
     * Find recommendations by date range
     * البحث عن التوصيات حسب نطاق التاريخ
     * 
     * @param startDate Start date
     * @param endDate End date
     * @return List of recommendations in date range
     */
    @Query("SELECT r FROM Recommendation r WHERE r.createdAt BETWEEN :startDate AND :endDate ORDER BY r.score DESC")
    List<Recommendation> findRecommendationsByDateRange(@Param("startDate") LocalDateTime startDate, 
                                                       @Param("endDate") LocalDateTime endDate);

    /**
     * Find recommendations by user and date range
     * البحث عن التوصيات حسب المستخدم ونطاق التاريخ
     * 
     * @param userId User ID
     * @param startDate Start date
     * @param endDate End date
     * @return List of user's recommendations in date range
     */
    @Query("SELECT r FROM Recommendation r WHERE r.user.id = :userId AND r.createdAt BETWEEN :startDate AND :endDate ORDER BY r.score DESC")
    List<Recommendation> findRecommendationsByUserIdAndDateRange(@Param("userId") Long userId, 
                                                                @Param("startDate") LocalDateTime startDate, 
                                                                @Param("endDate") LocalDateTime endDate);

    /**
     * Count recommendations by user
     * عدد التوصيات حسب المستخدم
     * 
     * @param user User entity
     * @return Number of user's recommendations
     */
    long countByUser(User user);

    /**
     * Count recommendations by type
     * عدد التوصيات حسب النوع
     * 
     * @param type Recommendation type
     * @return Number of recommendations with specified type
     */
    long countByType(Recommendation.RecommendationType type);

    /**
     * Count recommendations by status
     * عدد التوصيات حسب الحالة
     * 
     * @param status Recommendation status
     * @return Number of recommendations with specified status
     */
    long countByStatus(Recommendation.RecommendationStatus status);

    /**
     * Count active recommendations by user
     * عدد التوصيات النشطة حسب المستخدم
     * 
     * @param userId User ID
     * @return Number of active recommendations
     */
    @Query("SELECT COUNT(r) FROM Recommendation r WHERE r.user.id = :userId AND r.status = 'ACTIVE' AND (r.expiresAt IS NULL OR r.expiresAt > :now)")
    long countActiveRecommendationsByUserId(@Param("userId") Long userId, @Param("now") LocalDateTime now);

    /**
     * Count viewed recommendations by user
     * عدد التوصيات المقروءة حسب المستخدم
     * 
     * @param userId User ID
     * @return Number of viewed recommendations
     */
    @Query("SELECT COUNT(r) FROM Recommendation r WHERE r.user.id = :userId AND r.isViewed = true")
    long countViewedRecommendationsByUserId(@Param("userId") Long userId);

    /**
     * Count clicked recommendations by user
     * عدد التوصيات المنقرة حسب المستخدم
     * 
     * @param userId User ID
     * @return Number of clicked recommendations
     */
    @Query("SELECT COUNT(r) FROM Recommendation r WHERE r.user.id = :userId AND r.isClicked = true")
    long countClickedRecommendationsByUserId(@Param("userId") Long userId);

    /**
     * Count booked recommendations by user
     * عدد التوصيات المحجوزة حسب المستخدم
     * 
     * @param userId User ID
     * @return Number of booked recommendations
     */
    @Query("SELECT COUNT(r) FROM Recommendation r WHERE r.user.id = :userId AND r.isBooked = true")
    long countBookedRecommendationsByUserId(@Param("userId") Long userId);

    /**
     * Count successful recommendations
     * عدد التوصيات الناجحة
     * 
     * @return Number of successful recommendations
     */
    @Query("SELECT COUNT(r) FROM Recommendation r WHERE r.isBooked = true AND r.isRated = true AND r.rating >= 4.0")
    long countSuccessfulRecommendations();

    /**
     * Calculate average score by user
     * حساب متوسط النقاط حسب المستخدم
     * 
     * @param userId User ID
     * @return Average score of user's recommendations
     */
    @Query("SELECT AVG(r.score) FROM Recommendation r WHERE r.user.id = :userId")
    Double calculateAverageScoreByUserId(@Param("userId") Long userId);

    /**
     * Calculate average confidence by user
     * حساب متوسط الثقة حسب المستخدم
     * 
     * @param userId User ID
     * @return Average confidence of user's recommendations
     */
    @Query("SELECT AVG(r.confidence) FROM Recommendation r WHERE r.user.id = :userId")
    Double calculateAverageConfidenceByUserId(@Param("userId") Long userId);

    /**
     * Calculate click-through rate by user
     * حساب معدل النقر حسب المستخدم
     * 
     * @param userId User ID
     * @return Click-through rate
     */
    @Query("SELECT CASE WHEN COUNT(r) > 0 THEN (COUNT(CASE WHEN r.isClicked = true THEN 1 END) * 100.0 / COUNT(r)) ELSE 0 END FROM Recommendation r WHERE r.user.id = :userId")
    Double calculateClickThroughRateByUserId(@Param("userId") Long userId);

    /**
     * Calculate conversion rate by user
     * حساب معدل التحويل حسب المستخدم
     * 
     * @param userId User ID
     * @return Conversion rate
     */
    @Query("SELECT CASE WHEN COUNT(r) > 0 THEN (COUNT(CASE WHEN r.isBooked = true THEN 1 END) * 100.0 / COUNT(r)) ELSE 0 END FROM Recommendation r WHERE r.user.id = :userId")
    Double calculateConversionRateByUserId(@Param("userId") Long userId);

    /**
     * Find top performing recommendations
     * البحث عن التوصيات الأفضل أداءً
     * 
     * @param limit Limit number of results
     * @return List of top performing recommendations
     */
    @Query("SELECT r FROM Recommendation r WHERE r.isBooked = true AND r.isRated = true AND r.rating >= 4.0 ORDER BY r.score DESC, r.rating DESC")
    List<Recommendation> findTopPerformingRecommendations(@Param("limit") int limit);

    /**
     * Find recommendations by feature similarity
     * البحث عن التوصيات حسب تشابه الميزات
     * 
     * @param featureVector Feature vector
     * @param threshold Similarity threshold
     * @return List of similar recommendations
     */
    @Query("SELECT r FROM Recommendation r WHERE r.featureVector IS NOT NULL AND SIMILARITY(r.featureVector, :featureVector) >= :threshold ORDER BY SIMILARITY(r.featureVector, :featureVector) DESC")
    List<Recommendation> findByFeatureSimilarity(@Param("featureVector") String featureVector, 
                                                @Param("threshold") Double threshold);
}

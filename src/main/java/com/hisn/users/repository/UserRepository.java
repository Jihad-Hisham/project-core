package com.hisn.users.repository;

import com.hisn.users.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * User Repository Interface - واجهة مستودع المستخدمين
 * 
 * This repository provides data access methods for User entities.
 * Includes custom queries for finding users by various criteria.
 * 
 * @author Hisn Platform Team
 * @version 1.0
 */
@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    /**
     * Find user by email
     * البحث عن مستخدم بالبريد الإلكتروني
     * 
     * @param email User's email address
     * @return Optional containing user if found
     */
    Optional<User> findByEmail(String email);

    /**
     * Check if user exists by email
     * التحقق من وجود مستخدم بالبريد الإلكتروني
     * 
     * @param email User's email address
     * @return true if user exists
     */
    boolean existsByEmail(String email);

    /**
     * Find user by verification token
     * البحث عن مستخدم برمز التحقق
     * 
     * @param token Verification token
     * @return Optional containing user if found
     */
    Optional<User> findByVerificationToken(String token);

    /**
     * Find user by reset password token
     * البحث عن مستخدم برمز إعادة تعيين كلمة المرور
     * 
     * @param token Reset password token
     * @return Optional containing user if found
     */
    Optional<User> findByResetPasswordToken(String token);

    /**
     * Find users by role
     * البحث عن المستخدمين حسب الدور
     * 
     * @param role User role
     * @return List of users with specified role
     */
    List<User> findByRole(User.UserRole role);

    /**
     * Find experts by specialization
     * البحث عن المختصين حسب التخصص
     * 
     * @param specialization Expert specialization
     * @return List of experts with specified specialization
     */
    @Query("SELECT u FROM User u WHERE u.role = 'EXPERT' AND u.specialization = :specialization AND u.status = 'ACTIVE'")
    List<User> findExpertsBySpecialization(@Param("specialization") String specialization);

    /**
     * Find active experts
     * البحث عن المختصين النشطين
     * 
     * @return List of active experts
     */
    @Query("SELECT u FROM User u WHERE u.role = 'EXPERT' AND u.status = 'ACTIVE' ORDER BY u.rating DESC")
    List<User> findActiveExperts();

    /**
     * Find experts by rating range
     * البحث عن المختصين حسب نطاق التقييم
     * 
     * @param minRating Minimum rating
     * @param maxRating Maximum rating
     * @return List of experts within rating range
     */
    @Query("SELECT u FROM User u WHERE u.role = 'EXPERT' AND u.status = 'ACTIVE' AND u.rating BETWEEN :minRating AND :maxRating ORDER BY u.rating DESC")
    List<User> findExpertsByRatingRange(@Param("minRating") Double minRating, @Param("maxRating") Double maxRating);

    /**
     * Find experts by experience years
     * البحث عن المختصين حسب سنوات الخبرة
     * 
     * @param minExperience Minimum experience years
     * @return List of experts with minimum experience
     */
    @Query("SELECT u FROM User u WHERE u.role = 'EXPERT' AND u.status = 'ACTIVE' AND u.experienceYears >= :minExperience ORDER BY u.experienceYears DESC")
    List<User> findExpertsByMinExperience(@Param("minExperience") Integer minExperience);

    /**
     * Search experts by name or specialization
     * البحث عن المختصين بالاسم أو التخصص
     * 
     * @param searchTerm Search term
     * @return List of matching experts
     */
    @Query("SELECT u FROM User u WHERE u.role = 'EXPERT' AND u.status = 'ACTIVE' AND " +
           "(LOWER(u.firstName) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(u.lastName) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(u.specialization) LIKE LOWER(CONCAT('%', :searchTerm, '%')))")
    List<User> searchExperts(@Param("searchTerm") String searchTerm);

    /**
     * Find users by status
     * البحث عن المستخدمين حسب الحالة
     * 
     * @param status User status
     * @return List of users with specified status
     */
    List<User> findByStatus(User.UserStatus status);

    /**
     * Count users by role
     * عدد المستخدمين حسب الدور
     * 
     * @param role User role
     * @return Number of users with specified role
     */
    long countByRole(User.UserRole role);

    /**
     * Count active experts
     * عدد المختصين النشطين
     * 
     * @return Number of active experts
     */
    @Query("SELECT COUNT(u) FROM User u WHERE u.role = 'EXPERT' AND u.status = 'ACTIVE'")
    long countActiveExperts();
}

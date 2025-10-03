package com.hisn.users.service;

import com.hisn.users.dto.UserLoginDto;
import com.hisn.users.dto.UserRegistrationDto;
import com.hisn.users.dto.UserResponseDto;
import com.hisn.users.model.User;
import com.hisn.users.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * User Service - خدمة المستخدمين
 * 
 * This service handles all business logic related to user management
 * including registration, authentication, profile management, and expert search.
 * 
 * @author Hisn Platform Team
 * @version 1.0
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    /**
     * Register a new user
     * تسجيل مستخدم جديد
     * 
     * @param registrationDto User registration data
     * @return UserResponseDto of created user
     * @throws RuntimeException if email already exists
     */
    public UserResponseDto registerUser(UserRegistrationDto registrationDto) {
        log.info("Registering new user with email: {}", registrationDto.getEmail());

        // Check if email already exists
        if (userRepository.existsByEmail(registrationDto.getEmail())) {
            throw new RuntimeException("البريد الإلكتروني مستخدم بالفعل");
        }

        // Create new user
        User user = new User();
        user.setFirstName(registrationDto.getFirstName());
        user.setLastName(registrationDto.getLastName());
        user.setEmail(registrationDto.getEmail());
        user.setPassword(passwordEncoder.encode(registrationDto.getPassword()));
        user.setPhoneNumber(registrationDto.getPhoneNumber());
        user.setSpecialization(registrationDto.getSpecialization());
        user.setExperienceYears(registrationDto.getExperienceYears());
        user.setBio(registrationDto.getBio());
        user.setRole(User.UserRole.USER);
        user.setStatus(User.UserStatus.ACTIVE);
        user.setVerificationToken(UUID.randomUUID().toString());
        user.setCreatedAt(LocalDateTime.now());

        // If specialization is provided, set role as EXPERT
        if (registrationDto.getSpecialization() != null && !registrationDto.getSpecialization().isEmpty()) {
            user.setRole(User.UserRole.EXPERT);
            user.setStatus(User.UserStatus.PENDING); // Experts need approval
        }

        User savedUser = userRepository.save(user);
        log.info("User registered successfully with ID: {}", savedUser.getId());

        return UserResponseDto.fromUser(savedUser);
    }

    /**
     * Authenticate user login
     * مصادقة تسجيل الدخول
     * 
     * @param loginDto User login data
     * @return UserResponseDto if authentication successful
     * @throws RuntimeException if credentials are invalid
     */
    public UserResponseDto authenticateUser(UserLoginDto loginDto) {
        log.info("Authenticating user with email: {}", loginDto.getEmail());

        User user = userRepository.findByEmail(loginDto.getEmail())
                .orElseThrow(() -> new RuntimeException("البريد الإلكتروني أو كلمة المرور غير صحيحة"));

        if (!passwordEncoder.matches(loginDto.getPassword(), user.getPassword())) {
            throw new RuntimeException("البريد الإلكتروني أو كلمة المرور غير صحيحة");
        }

        if (!user.isActive()) {
            throw new RuntimeException("حسابك غير نشط. يرجى التواصل مع الدعم الفني");
        }

        // Update last login
        user.setLastLogin(LocalDateTime.now());
        userRepository.save(user);

        log.info("User authenticated successfully: {}", user.getEmail());
        return UserResponseDto.fromUser(user);
    }

    /**
     * Get user by ID
     * الحصول على مستخدم بالمعرف
     * 
     * @param id User ID
     * @return UserResponseDto
     * @throws RuntimeException if user not found
     */
    public UserResponseDto getUserById(Long id) {
        log.info("Getting user by ID: {}", id);

        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("المستخدم غير موجود"));

        return UserResponseDto.fromUser(user);
    }

    /**
     * Update user profile
     * تحديث ملف المستخدم الشخصي
     * 
     * @param id User ID
     * @param updateDto Updated user data
     * @return UserResponseDto of updated user
     * @throws RuntimeException if user not found
     */
    public UserResponseDto updateUser(Long id, UserRegistrationDto updateDto) {
        log.info("Updating user profile for ID: {}", id);

        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("المستخدم غير موجود"));

        // Update allowed fields
        if (updateDto.getFirstName() != null) {
            user.setFirstName(updateDto.getFirstName());
        }
        if (updateDto.getLastName() != null) {
            user.setLastName(updateDto.getLastName());
        }
        if (updateDto.getPhoneNumber() != null) {
            user.setPhoneNumber(updateDto.getPhoneNumber());
        }
        if (updateDto.getBio() != null) {
            user.setBio(updateDto.getBio());
        }
        if (updateDto.getSpecialization() != null) {
            user.setSpecialization(updateDto.getSpecialization());
        }
        if (updateDto.getExperienceYears() != null) {
            user.setExperienceYears(updateDto.getExperienceYears());
        }

        User updatedUser = userRepository.save(user);
        log.info("User profile updated successfully for ID: {}", id);

        return UserResponseDto.fromUser(updatedUser);
    }

    /**
     * Get all experts
     * الحصول على جميع المختصين
     * 
     * @return List of expert users
     */
    public List<UserResponseDto> getAllExperts() {
        log.info("Getting all experts");

        List<User> experts = userRepository.findActiveExperts();
        return experts.stream()
                .map(UserResponseDto::fromUser)
                .collect(Collectors.toList());
    }

    /**
     * Search experts by criteria
     * البحث عن المختصين حسب المعايير
     * 
     * @param searchTerm Search term
     * @param specialization Specialization filter
     * @param minRating Minimum rating filter
     * @param minExperience Minimum experience filter
     * @return List of matching experts
     */
    public List<UserResponseDto> searchExperts(String searchTerm, String specialization, 
                                             Double minRating, Integer minExperience) {
        log.info("Searching experts with criteria - term: {}, specialization: {}, minRating: {}, minExperience: {}", 
                searchTerm, specialization, minRating, minExperience);

        List<User> experts;

        if (searchTerm != null && !searchTerm.isEmpty()) {
            experts = userRepository.searchExperts(searchTerm);
        } else if (specialization != null && !specialization.isEmpty()) {
            experts = userRepository.findExpertsBySpecialization(specialization);
        } else if (minRating != null && minRating > 0) {
            experts = userRepository.findExpertsByRatingRange(minRating, 5.0);
        } else if (minExperience != null && minExperience > 0) {
            experts = userRepository.findExpertsByMinExperience(minExperience);
        } else {
            experts = userRepository.findActiveExperts();
        }

        return experts.stream()
                .map(UserResponseDto::fromUser)
                .collect(Collectors.toList());
    }

    /**
     * Verify user email
     * التحقق من البريد الإلكتروني
     * 
     * @param token Verification token
     * @return true if verification successful
     * @throws RuntimeException if token is invalid
     */
    public boolean verifyUserEmail(String token) {
        log.info("Verifying user email with token: {}", token);

        User user = userRepository.findByVerificationToken(token)
                .orElseThrow(() -> new RuntimeException("رمز التحقق غير صحيح"));

        user.setIsVerified(true);
        user.setVerificationToken(null);
        userRepository.save(user);

        log.info("User email verified successfully: {}", user.getEmail());
        return true;
    }

    /**
     * Generate password reset token
     * توليد رمز إعادة تعيين كلمة المرور
     * 
     * @param email User email
     * @return Reset token
     * @throws RuntimeException if email not found
     */
    public String generatePasswordResetToken(String email) {
        log.info("Generating password reset token for email: {}", email);

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("البريد الإلكتروني غير موجود"));

        String resetToken = UUID.randomUUID().toString();
        user.setResetPasswordToken(resetToken);
        user.setResetPasswordExpires(LocalDateTime.now().plusHours(1)); // Token expires in 1 hour
        userRepository.save(user);

        log.info("Password reset token generated for email: {}", email);
        return resetToken;
    }

    /**
     * Reset user password
     * إعادة تعيين كلمة المرور
     * 
     * @param token Reset token
     * @param newPassword New password
     * @return true if reset successful
     * @throws RuntimeException if token is invalid or expired
     */
    public boolean resetPassword(String token, String newPassword) {
        log.info("Resetting password with token: {}", token);

        User user = userRepository.findByResetPasswordToken(token)
                .orElseThrow(() -> new RuntimeException("رمز إعادة التعيين غير صحيح"));

        if (user.getResetPasswordExpires().isBefore(LocalDateTime.now())) {
            throw new RuntimeException("رمز إعادة التعيين منتهي الصلاحية");
        }

        user.setPassword(passwordEncoder.encode(newPassword));
        user.setResetPasswordToken(null);
        user.setResetPasswordExpires(null);
        userRepository.save(user);

        log.info("Password reset successfully for user: {}", user.getEmail());
        return true;
    }

    /**
     * Get user statistics
     * الحصول على إحصائيات المستخدمين
     * 
     * @return User statistics
     */
    public UserStatisticsDto getUserStatistics() {
        log.info("Getting user statistics");

        long totalUsers = userRepository.count();
        long totalExperts = userRepository.countByRole(User.UserRole.EXPERT);
        long activeExperts = userRepository.countActiveExperts();

        return new UserStatisticsDto(totalUsers, totalExperts, activeExperts);
    }

    /**
     * User Statistics DTO
     */
    public static class UserStatisticsDto {
        private final long totalUsers;
        private final long totalExperts;
        private final long activeExperts;

        public UserStatisticsDto(long totalUsers, long totalExperts, long activeExperts) {
            this.totalUsers = totalUsers;
            this.totalExperts = totalExperts;
            this.activeExperts = activeExperts;
        }

        // Getters
        public long getTotalUsers() { return totalUsers; }
        public long getTotalExperts() { return totalExperts; }
        public long getActiveExperts() { return activeExperts; }
    }
}

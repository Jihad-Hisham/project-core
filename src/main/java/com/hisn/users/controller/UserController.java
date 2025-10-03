package com.hisn.users.controller;

import com.hisn.users.dto.UserLoginDto;
import com.hisn.users.dto.UserRegistrationDto;
import com.hisn.users.dto.UserResponseDto;
import com.hisn.users.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * User Controller - متحكم المستخدمين
 * 
 * This controller handles all HTTP requests related to user management
 * including registration, authentication, profile management, and expert search.
 * 
 * @author Hisn Platform Team
 * @version 1.0
 */
@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = "*")
public class UserController {

    private final UserService userService;

    /**
     * Register a new user
     * تسجيل مستخدم جديد
     * 
     * @param registrationDto User registration data
     * @return ResponseEntity with created user data
     */
    @PostMapping("/register")
    public ResponseEntity<ApiResponse<UserResponseDto>> registerUser(@Valid @RequestBody UserRegistrationDto registrationDto) {
        log.info("Received user registration request for email: {}", registrationDto.getEmail());
        
        try {
            UserResponseDto user = userService.registerUser(registrationDto);
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(new ApiResponse<>(true, "تم تسجيل المستخدم بنجاح", user));
        } catch (Exception e) {
            log.error("Error registering user: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new ApiResponse<>(false, e.getMessage(), null));
        }
    }

    /**
     * User login
     * تسجيل الدخول
     * 
     * @param loginDto User login data
     * @return ResponseEntity with user data and JWT token
     */
    @PostMapping("/login")
    public ResponseEntity<ApiResponse<Map<String, Object>>> loginUser(@Valid @RequestBody UserLoginDto loginDto) {
        log.info("Received user login request for email: {}", loginDto.getEmail());
        
        try {
            UserResponseDto user = userService.authenticateUser(loginDto);
            
            // TODO: Generate JWT token here
            String jwtToken = "jwt-token-placeholder"; // This will be implemented in JWT service
            
            Map<String, Object> response = Map.of(
                "user", user,
                "token", jwtToken,
                "tokenType", "Bearer"
            );
            
            return ResponseEntity.ok(new ApiResponse<>(true, "تم تسجيل الدخول بنجاح", response));
        } catch (Exception e) {
            log.error("Error during user login: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(new ApiResponse<>(false, e.getMessage(), null));
        }
    }

    /**
     * Get user by ID
     * الحصول على مستخدم بالمعرف
     * 
     * @param id User ID
     * @return ResponseEntity with user data
     */
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<UserResponseDto>> getUserById(@PathVariable Long id) {
        log.info("Getting user by ID: {}", id);
        
        try {
            UserResponseDto user = userService.getUserById(id);
            return ResponseEntity.ok(new ApiResponse<>(true, "تم الحصول على بيانات المستخدم", user));
        } catch (Exception e) {
            log.error("Error getting user by ID {}: {}", id, e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new ApiResponse<>(false, e.getMessage(), null));
        }
    }

    /**
     * Update user profile
     * تحديث ملف المستخدم الشخصي
     * 
     * @param id User ID
     * @param updateDto Updated user data
     * @return ResponseEntity with updated user data
     */
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<UserResponseDto>> updateUser(@PathVariable Long id, 
                                                                  @Valid @RequestBody UserRegistrationDto updateDto) {
        log.info("Updating user profile for ID: {}", id);
        
        try {
            UserResponseDto user = userService.updateUser(id, updateDto);
            return ResponseEntity.ok(new ApiResponse<>(true, "تم تحديث بيانات المستخدم بنجاح", user));
        } catch (Exception e) {
            log.error("Error updating user {}: {}", id, e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new ApiResponse<>(false, e.getMessage(), null));
        }
    }

    /**
     * Get all experts
     * الحصول على جميع المختصين
     * 
     * @return ResponseEntity with list of experts
     */
    @GetMapping("/experts")
    public ResponseEntity<ApiResponse<List<UserResponseDto>>> getAllExperts() {
        log.info("Getting all experts");
        
        try {
            List<UserResponseDto> experts = userService.getAllExperts();
            return ResponseEntity.ok(new ApiResponse<>(true, "تم الحصول على قائمة المختصين", experts));
        } catch (Exception e) {
            log.error("Error getting experts: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse<>(false, "حدث خطأ في الحصول على المختصين", null));
        }
    }

    /**
     * Search experts
     * البحث عن المختصين
     * 
     * @param searchTerm Search term
     * @param specialization Specialization filter
     * @param minRating Minimum rating filter
     * @param minExperience Minimum experience filter
     * @return ResponseEntity with list of matching experts
     */
    @GetMapping("/experts/search")
    public ResponseEntity<ApiResponse<List<UserResponseDto>>> searchExperts(
            @RequestParam(required = false) String searchTerm,
            @RequestParam(required = false) String specialization,
            @RequestParam(required = false) Double minRating,
            @RequestParam(required = false) Integer minExperience) {
        
        log.info("Searching experts with criteria - term: {}, specialization: {}, minRating: {}, minExperience: {}", 
                searchTerm, specialization, minRating, minExperience);
        
        try {
            List<UserResponseDto> experts = userService.searchExperts(searchTerm, specialization, minRating, minExperience);
            return ResponseEntity.ok(new ApiResponse<>(true, "تم البحث عن المختصين بنجاح", experts));
        } catch (Exception e) {
            log.error("Error searching experts: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse<>(false, "حدث خطأ في البحث عن المختصين", null));
        }
    }

    /**
     * Verify user email
     * التحقق من البريد الإلكتروني
     * 
     * @param token Verification token
     * @return ResponseEntity with verification result
     */
    @PostMapping("/verify-email")
    public ResponseEntity<ApiResponse<String>> verifyEmail(@RequestParam String token) {
        log.info("Verifying email with token: {}", token);
        
        try {
            boolean verified = userService.verifyUserEmail(token);
            if (verified) {
                return ResponseEntity.ok(new ApiResponse<>(true, "تم التحقق من البريد الإلكتروني بنجاح", "verified"));
            } else {
                return ResponseEntity.badRequest()
                        .body(new ApiResponse<>(false, "فشل في التحقق من البريد الإلكتروني", null));
            }
        } catch (Exception e) {
            log.error("Error verifying email: {}", e.getMessage());
            return ResponseEntity.badRequest()
                    .body(new ApiResponse<>(false, e.getMessage(), null));
        }
    }

    /**
     * Request password reset
     * طلب إعادة تعيين كلمة المرور
     * 
     * @param email User email
     * @return ResponseEntity with reset token
     */
    @PostMapping("/forgot-password")
    public ResponseEntity<ApiResponse<String>> forgotPassword(@RequestParam String email) {
        log.info("Requesting password reset for email: {}", email);
        
        try {
            String resetToken = userService.generatePasswordResetToken(email);
            return ResponseEntity.ok(new ApiResponse<>(true, "تم إرسال رابط إعادة تعيين كلمة المرور", resetToken));
        } catch (Exception e) {
            log.error("Error requesting password reset: {}", e.getMessage());
            return ResponseEntity.badRequest()
                    .body(new ApiResponse<>(false, e.getMessage(), null));
        }
    }

    /**
     * Reset password
     * إعادة تعيين كلمة المرور
     * 
     * @param token Reset token
     * @param newPassword New password
     * @return ResponseEntity with reset result
     */
    @PostMapping("/reset-password")
    public ResponseEntity<ApiResponse<String>> resetPassword(@RequestParam String token, 
                                                           @RequestParam String newPassword) {
        log.info("Resetting password with token: {}", token);
        
        try {
            boolean reset = userService.resetPassword(token, newPassword);
            if (reset) {
                return ResponseEntity.ok(new ApiResponse<>(true, "تم إعادة تعيين كلمة المرور بنجاح", "reset"));
            } else {
                return ResponseEntity.badRequest()
                        .body(new ApiResponse<>(false, "فشل في إعادة تعيين كلمة المرور", null));
            }
        } catch (Exception e) {
            log.error("Error resetting password: {}", e.getMessage());
            return ResponseEntity.badRequest()
                    .body(new ApiResponse<>(false, e.getMessage(), null));
        }
    }

    /**
     * Get user statistics
     * الحصول على إحصائيات المستخدمين
     * 
     * @return ResponseEntity with user statistics
     */
    @GetMapping("/statistics")
    public ResponseEntity<ApiResponse<UserService.UserStatisticsDto>> getUserStatistics() {
        log.info("Getting user statistics");
        
        try {
            UserService.UserStatisticsDto statistics = userService.getUserStatistics();
            return ResponseEntity.ok(new ApiResponse<>(true, "تم الحصول على الإحصائيات", statistics));
        } catch (Exception e) {
            log.error("Error getting user statistics: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse<>(false, "حدث خطأ في الحصول على الإحصائيات", null));
        }
    }

    /**
     * Generic API Response Wrapper
     * غلاف استجابة API عام
     */
    public static class ApiResponse<T> {
        private boolean success;
        private String message;
        private T data;

        public ApiResponse(boolean success, String message, T data) {
            this.success = success;
            this.message = message;
            this.data = data;
        }

        // Getters and Setters
        public boolean isSuccess() { return success; }
        public void setSuccess(boolean success) { this.success = success; }
        
        public String getMessage() { return message; }
        public void setMessage(String message) { this.message = message; }
        
        public T getData() { return data; }
        public void setData(T data) { this.data = data; }
    }
}

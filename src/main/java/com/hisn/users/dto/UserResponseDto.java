package com.hisn.users.dto;

import com.hisn.users.model.User;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * User Response DTO - نموذج استجابة المستخدم
 * 
 * This DTO is used for user data responses.
 * Excludes sensitive information like password.
 * 
 * @author Hisn Platform Team
 * @version 1.0
 */
@Data
public class UserResponseDto {

    private Long id;
    private String firstName;
    private String lastName;
    private String email;
    private String phoneNumber;
    private String role;
    private String status;
    private String profileImageUrl;
    private String bio;
    private String specialization;
    private Integer experienceYears;
    private Double rating;
    private Integer totalSessions;
    private Boolean isVerified;
    private LocalDateTime createdAt;
    private LocalDateTime lastLogin;

    /**
     * Convert User entity to UserResponseDto
     * تحويل كيان المستخدم إلى نموذج الاستجابة
     * 
     * @param user User entity
     * @return UserResponseDto
     */
    public static UserResponseDto fromUser(User user) {
        UserResponseDto dto = new UserResponseDto();
        dto.setId(user.getId());
        dto.setFirstName(user.getFirstName());
        dto.setLastName(user.getLastName());
        dto.setEmail(user.getEmail());
        dto.setPhoneNumber(user.getPhoneNumber());
        dto.setRole(user.getRole().name());
        dto.setStatus(user.getStatus().name());
        dto.setProfileImageUrl(user.getProfileImageUrl());
        dto.setBio(user.getBio());
        dto.setSpecialization(user.getSpecialization());
        dto.setExperienceYears(user.getExperienceYears());
        dto.setRating(user.getRating());
        dto.setTotalSessions(user.getTotalSessions());
        dto.setIsVerified(user.getIsVerified());
        dto.setCreatedAt(user.getCreatedAt());
        dto.setLastLogin(user.getLastLogin());
        return dto;
    }
}

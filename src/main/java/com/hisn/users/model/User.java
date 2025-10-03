package com.hisn.users.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;
import java.util.List;

/**
 * User Entity - نموذج المستخدم
 * 
 * This entity represents users in the Hisn platform including regular users,
 * experts, and administrators. Each user has specific roles and permissions.
 * 
 * @author Hisn Platform Team
 * @version 1.0
 */
@Entity
@Table(name = "users")
@Data
@NoArgsConstructor
@AllArgsConstructor
@EntityListeners(AuditingEntityListener.class)
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "الاسم الأول مطلوب")
    @Size(min = 2, max = 50, message = "الاسم الأول يجب أن يكون بين 2 و 50 حرف")
    @Column(name = "first_name", nullable = false)
    private String firstName;

    @NotBlank(message = "الاسم الأخير مطلوب")
    @Size(min = 2, max = 50, message = "الاسم الأخير يجب أن يكون بين 2 و 50 حرف")
    @Column(name = "last_name", nullable = false)
    private String lastName;

    @Email(message = "البريد الإلكتروني غير صحيح")
    @NotBlank(message = "البريد الإلكتروني مطلوب")
    @Column(name = "email", unique = true, nullable = false)
    private String email;

    @NotBlank(message = "كلمة المرور مطلوبة")
    @Size(min = 8, message = "كلمة المرور يجب أن تكون 8 أحرف على الأقل")
    @Column(name = "password", nullable = false)
    private String password;

    @Column(name = "phone_number")
    private String phoneNumber;

    @Enumerated(EnumType.STRING)
    @Column(name = "role", nullable = false)
    private UserRole role = UserRole.USER;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private UserStatus status = UserStatus.ACTIVE;

    @Column(name = "profile_image_url")
    private String profileImageUrl;

    @Column(name = "bio", length = 1000)
    private String bio;

    @Column(name = "specialization")
    private String specialization;

    @Column(name = "experience_years")
    private Integer experienceYears;

    @Column(name = "rating")
    private Double rating = 0.0;

    @Column(name = "total_sessions")
    private Integer totalSessions = 0;

    @Column(name = "is_verified")
    private Boolean isVerified = false;

    @Column(name = "verification_token")
    private String verificationToken;

    @Column(name = "reset_password_token")
    private String resetPasswordToken;

    @Column(name = "reset_password_expires")
    private LocalDateTime resetPasswordExpires;

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @Column(name = "last_login")
    private LocalDateTime lastLogin;

    // Relationships
    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<com.hisn.bookings.model.Booking> bookings;

    @OneToMany(mappedBy = "expert", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<com.hisn.bookings.model.Booking> expertBookings;

    /**
     * Get full name of the user
     * @return Full name as string
     */
    public String getFullName() {
        return firstName + " " + lastName;
    }

    /**
     * Check if user is expert
     * @return true if user is expert
     */
    public boolean isExpert() {
        return role == UserRole.EXPERT;
    }

    /**
     * Check if user is admin
     * @return true if user is admin
     */
    public boolean isAdmin() {
        return role == UserRole.ADMIN;
    }

    /**
     * Check if user account is active
     * @return true if user is active
     */
    public boolean isActive() {
        return status == UserStatus.ACTIVE;
    }
}

/**
 * User Roles Enum - أدوار المستخدمين
 */
enum UserRole {
    USER,    // مستخدم عادي
    EXPERT,  // مختص
    ADMIN    // مدير
}

/**
 * User Status Enum - حالة المستخدم
 */
enum UserStatus {
    ACTIVE,     // نشط
    INACTIVE,   // غير نشط
    SUSPENDED,  // معلق
    PENDING     // في انتظار الموافقة
}

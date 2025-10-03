package com.hisn.users.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * User Registration DTO - نموذج تسجيل المستخدم
 * 
 * This DTO is used for user registration requests.
 * Contains validation annotations for data integrity.
 * 
 * @author Hisn Platform Team
 * @version 1.0
 */
@Data
public class UserRegistrationDto {

    @NotBlank(message = "الاسم الأول مطلوب")
    @Size(min = 2, max = 50, message = "الاسم الأول يجب أن يكون بين 2 و 50 حرف")
    private String firstName;

    @NotBlank(message = "الاسم الأخير مطلوب")
    @Size(min = 2, max = 50, message = "الاسم الأخير يجب أن يكون بين 2 و 50 حرف")
    private String lastName;

    @Email(message = "البريد الإلكتروني غير صحيح")
    @NotBlank(message = "البريد الإلكتروني مطلوب")
    private String email;

    @NotBlank(message = "كلمة المرور مطلوبة")
    @Size(min = 8, message = "كلمة المرور يجب أن تكون 8 أحرف على الأقل")
    private String password;

    private String phoneNumber;
    private String specialization;
    private Integer experienceYears;
    private String bio;
}

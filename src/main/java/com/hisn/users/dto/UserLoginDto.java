package com.hisn.users.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * User Login DTO - نموذج تسجيل الدخول
 * 
 * This DTO is used for user login requests.
 * 
 * @author Hisn Platform Team
 * @version 1.0
 */
@Data
public class UserLoginDto {

    @Email(message = "البريد الإلكتروني غير صحيح")
    @NotBlank(message = "البريد الإلكتروني مطلوب")
    private String email;

    @NotBlank(message = "كلمة المرور مطلوبة")
    private String password;
}

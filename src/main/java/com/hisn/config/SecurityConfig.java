package com.hisn.config;

import com.hisn.users.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.Arrays;
import java.util.List;

/**
 * Security Configuration - إعدادات الأمان
 * 
 * This configuration class sets up Spring Security with JWT authentication,
 * CORS configuration, and authorization rules.
 * 
 * @author Hisn Platform Team
 * @version 1.0
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity(prePostEnabled = true)
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;
    private final UserService userService;

    /**
     * Password encoder bean
     * فئة تشفير كلمات المرور
     * 
     * @return PasswordEncoder instance
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /**
     * User details service bean
     * فئة خدمة تفاصيل المستخدم
     * 
     * @return UserDetailsService instance
     */
    @Bean
    public UserDetailsService userDetailsService() {
        return userService::getUserByEmail;
    }

    /**
     * Authentication provider bean
     * فئة مزود المصادقة
     * 
     * @return AuthenticationProvider instance
     */
    @Bean
    public AuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider();
        authProvider.setUserDetailsService(userDetailsService());
        authProvider.setPasswordEncoder(passwordEncoder());
        return authProvider;
    }

    /**
     * Authentication manager bean
     * فئة مدير المصادقة
     * 
     * @param config Authentication configuration
     * @return AuthenticationManager instance
     */
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    /**
     * CORS configuration source
     * مصدر إعدادات CORS
     * 
     * @return CorsConfigurationSource instance
     */
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOriginPatterns(List.of("*"));
        configuration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS", "PATCH"));
        configuration.setAllowedHeaders(Arrays.asList("*"));
        configuration.setAllowCredentials(true);
        configuration.setMaxAge(3600L);
        
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }

    /**
     * Security filter chain
     * سلسلة مرشحات الأمان
     * 
     * @param http HttpSecurity instance
     * @return SecurityFilterChain instance
     */
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .cors(cors -> cors.configurationSource(corsConfigurationSource()))
            .csrf(AbstractHttpConfigurer::disable)
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth -> auth
                // Public endpoints
                .requestMatchers(
                    "/api/users/register",
                    "/api/users/login",
                    "/api/users/verify-email",
                    "/api/users/forgot-password",
                    "/api/users/reset-password",
                    "/api/health",
                    "/api/actuator/**",
                    "/swagger-ui/**",
                    "/v3/api-docs/**",
                    "/api/"
                ).permitAll()
                
                // User endpoints
                .requestMatchers(
                    "/api/users/**"
                ).hasAnyRole("USER", "EXPERT", "ADMIN")
                
                // Booking endpoints
                .requestMatchers(
                    "/api/bookings/**"
                ).hasAnyRole("USER", "EXPERT", "ADMIN")
                
                // Payment endpoints
                .requestMatchers(
                    "/api/payments/**"
                ).hasAnyRole("USER", "EXPERT", "ADMIN")
                
                // Zoom endpoints
                .requestMatchers(
                    "/api/zoom/**"
                ).hasAnyRole("EXPERT", "ADMIN")
                
                // Notification endpoints
                .requestMatchers(
                    "/api/notifications/**"
                ).hasAnyRole("USER", "EXPERT", "ADMIN")
                
                // AI Recommendation endpoints
                .requestMatchers(
                    "/api/ai/recommendations/**"
                ).hasAnyRole("USER", "EXPERT", "ADMIN")
                
                // Admin only endpoints
                .requestMatchers(
                    "/api/admin/**"
                ).hasRole("ADMIN")
                
                // All other requests need authentication
                .anyRequest().authenticated()
            )
            .authenticationProvider(authenticationProvider())
            .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}

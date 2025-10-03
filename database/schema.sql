-- منصة حصن - قاعدة البيانات
-- Hisn Platform Database Schema

-- إنشاء قاعدة البيانات
CREATE DATABASE IF NOT EXISTS hisn_platform CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE hisn_platform;

-- جدول المستخدمين
CREATE TABLE users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    first_name VARCHAR(50) NOT NULL,
    last_name VARCHAR(50) NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    phone_number VARCHAR(20),
    role ENUM('USER', 'EXPERT', 'ADMIN') NOT NULL DEFAULT 'USER',
    status ENUM('ACTIVE', 'INACTIVE', 'SUSPENDED', 'PENDING') NOT NULL DEFAULT 'ACTIVE',
    profile_image_url VARCHAR(500),
    bio TEXT,
    specialization VARCHAR(100),
    experience_years INT,
    rating DECIMAL(3,2) DEFAULT 0.00,
    total_sessions INT DEFAULT 0,
    is_verified BOOLEAN DEFAULT FALSE,
    verification_token VARCHAR(255),
    reset_password_token VARCHAR(255),
    reset_password_expires TIMESTAMP NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    last_login TIMESTAMP NULL,
    
    INDEX idx_email (email),
    INDEX idx_role (role),
    INDEX idx_status (status),
    INDEX idx_specialization (specialization),
    INDEX idx_rating (rating),
    INDEX idx_created_at (created_at)
);

-- جدول الحجوزات
CREATE TABLE bookings (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    expert_id BIGINT NOT NULL,
    session_type ENUM('VIDEO_CALL', 'AUDIO_CALL', 'CHAT', 'IN_PERSON') NOT NULL DEFAULT 'VIDEO_CALL',
    session_duration INT NOT NULL,
    session_date TIMESTAMP NOT NULL,
    session_end_date TIMESTAMP NULL,
    price DECIMAL(10,2) NOT NULL,
    status ENUM('PENDING', 'CONFIRMED', 'IN_PROGRESS', 'COMPLETED', 'CANCELLED', 'NO_SHOW', 'REFUNDED') NOT NULL DEFAULT 'PENDING',
    notes TEXT,
    expert_notes TEXT,
    rating DECIMAL(3,2),
    review TEXT,
    zoom_meeting_id VARCHAR(100),
    zoom_meeting_url VARCHAR(500),
    zoom_meeting_password VARCHAR(50),
    cancellation_reason VARCHAR(500),
    cancelled_at TIMESTAMP NULL,
    completed_at TIMESTAMP NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (expert_id) REFERENCES users(id) ON DELETE CASCADE,
    
    INDEX idx_user_id (user_id),
    INDEX idx_expert_id (expert_id),
    INDEX idx_status (status),
    INDEX idx_session_date (session_date),
    INDEX idx_session_type (session_type),
    INDEX idx_created_at (created_at)
);

-- جدول المدفوعات
CREATE TABLE payments (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    booking_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    amount DECIMAL(10,2) NOT NULL,
    currency VARCHAR(3) NOT NULL DEFAULT 'SAR',
    payment_method ENUM('CREDIT_CARD', 'DEBIT_CARD', 'PAYPAL', 'STRIPE', 'BANK_TRANSFER', 'WALLET', 'CASH') NOT NULL,
    status ENUM('PENDING', 'PROCESSING', 'COMPLETED', 'FAILED', 'CANCELLED', 'REFUNDED', 'EXPIRED', 'PARTIALLY_REFUNDED') NOT NULL DEFAULT 'PENDING',
    transaction_id VARCHAR(100),
    gateway_transaction_id VARCHAR(100),
    gateway_response TEXT,
    gateway_status VARCHAR(50),
    failure_reason VARCHAR(500),
    refund_amount DECIMAL(10,2),
    refund_reason VARCHAR(500),
    refund_transaction_id VARCHAR(100),
    refunded_at TIMESTAMP NULL,
    processed_at TIMESTAMP NULL,
    expires_at TIMESTAMP NULL,
    gateway_payment_url VARCHAR(500),
    gateway_approval_url VARCHAR(500),
    gateway_token VARCHAR(255),
    gateway_payer_id VARCHAR(100),
    platform_fee DECIMAL(10,2),
    expert_amount DECIMAL(10,2),
    tax_amount DECIMAL(10,2),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    FOREIGN KEY (booking_id) REFERENCES bookings(id) ON DELETE CASCADE,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    
    INDEX idx_booking_id (booking_id),
    INDEX idx_user_id (user_id),
    INDEX idx_status (status),
    INDEX idx_payment_method (payment_method),
    INDEX idx_transaction_id (transaction_id),
    INDEX idx_gateway_transaction_id (gateway_transaction_id),
    INDEX idx_created_at (created_at)
);

-- جدول اجتماعات Zoom
CREATE TABLE zoom_meetings (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    booking_id BIGINT NOT NULL,
    host_id BIGINT NOT NULL,
    zoom_meeting_id VARCHAR(100) UNIQUE NOT NULL,
    meeting_topic VARCHAR(255) NOT NULL,
    meeting_description TEXT,
    meeting_type ENUM('INSTANT', 'SCHEDULED', 'RECURRING', 'FIXED') NOT NULL DEFAULT 'INSTANT',
    start_time TIMESTAMP NOT NULL,
    duration INT NOT NULL,
    timezone VARCHAR(50) NOT NULL DEFAULT 'Asia/Riyadh',
    join_url VARCHAR(500) NOT NULL,
    start_url VARCHAR(500) NOT NULL,
    meeting_password VARCHAR(50),
    status ENUM('WAITING', 'STARTED', 'IN_PROGRESS', 'ENDED', 'CANCELLED', 'FAILED') NOT NULL DEFAULT 'WAITING',
    zoom_host_id VARCHAR(100),
    zoom_account_id VARCHAR(100),
    zoom_uuid VARCHAR(100),
    h323_password VARCHAR(50),
    pstn_password VARCHAR(50),
    encryption_type VARCHAR(50),
    recording_type VARCHAR(50),
    auto_recording VARCHAR(20) DEFAULT 'none',
    waiting_room BOOLEAN DEFAULT TRUE,
    join_before_host BOOLEAN DEFAULT FALSE,
    mute_upon_entry BOOLEAN DEFAULT TRUE,
    watermark BOOLEAN DEFAULT FALSE,
    use_pmi BOOLEAN DEFAULT FALSE,
    approval_type INT DEFAULT 0,
    audio VARCHAR(20) DEFAULT 'both',
    auto_recording_type VARCHAR(20) DEFAULT 'none',
    enforce_login BOOLEAN DEFAULT FALSE,
    enforce_login_domains VARCHAR(500),
    alternative_hosts VARCHAR(500),
    close_registration BOOLEAN DEFAULT FALSE,
    show_share_button BOOLEAN DEFAULT TRUE,
    allow_multiple_devices BOOLEAN DEFAULT TRUE,
    registrants_confirmation_email BOOLEAN DEFAULT TRUE,
    waiting_room_settings TEXT,
    global_dial_in_countries VARCHAR(500),
    global_dial_in_numbers TEXT,
    registrants_email_notification BOOLEAN DEFAULT TRUE,
    meeting_authentication BOOLEAN DEFAULT FALSE,
    authentication_option VARCHAR(100),
    authentication_domains VARCHAR(500),
    authentication_name VARCHAR(100),
    notify_registrants BOOLEAN DEFAULT TRUE,
    on_demand BOOLEAN DEFAULT FALSE,
    request_permission_to_unmute_participants BOOLEAN DEFAULT FALSE,
    global_dial_in_type VARCHAR(50),
    registrants_status_email_notification BOOLEAN DEFAULT TRUE,
    meeting_invitees TEXT,
    sequence_number INT DEFAULT 0,
    recurrence_type INT DEFAULT 1,
    recurrence_interval INT DEFAULT 1,
    recurrence_end_date_time TIMESTAMP NULL,
    recurrence_weekly_days VARCHAR(100),
    recurrence_monthly_day INT,
    recurrence_monthly_week INT,
    recurrence_monthly_week_day INT,
    recurrence_end_times INT,
    recurrence_master_meeting_id VARCHAR(100),
    started_at TIMESTAMP NULL,
    ended_at TIMESTAMP NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    FOREIGN KEY (booking_id) REFERENCES bookings(id) ON DELETE CASCADE,
    FOREIGN KEY (host_id) REFERENCES users(id) ON DELETE CASCADE,
    
    INDEX idx_booking_id (booking_id),
    INDEX idx_host_id (host_id),
    INDEX idx_zoom_meeting_id (zoom_meeting_id),
    INDEX idx_status (status),
    INDEX idx_start_time (start_time),
    INDEX idx_meeting_type (meeting_type),
    INDEX idx_created_at (created_at)
);

-- جدول الإشعارات
CREATE TABLE notifications (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    title VARCHAR(255) NOT NULL,
    message TEXT NOT NULL,
    type ENUM('BOOKING_CREATED', 'BOOKING_CONFIRMED', 'BOOKING_CANCELLED', 'BOOKING_REMINDER', 'BOOKING_STARTING', 'BOOKING_COMPLETED', 'PAYMENT_SUCCESSFUL', 'PAYMENT_FAILED', 'PAYMENT_REFUNDED', 'ZOOM_MEETING_CREATED', 'ZOOM_MEETING_STARTING', 'ZOOM_MEETING_ENDED', 'EXPERT_APPROVED', 'EXPERT_REJECTED', 'PROFILE_UPDATED', 'PASSWORD_CHANGED', 'EMAIL_VERIFIED', 'SYSTEM_MAINTENANCE', 'GENERAL_ANNOUNCEMENT', 'SECURITY_ALERT', 'FEATURE_UPDATE', 'PROMOTION', 'RATING_REQUEST', 'SUPPORT_TICKET', 'WELCOME') NOT NULL,
    priority ENUM('LOW', 'MEDIUM', 'HIGH', 'URGENT') NOT NULL DEFAULT 'MEDIUM',
    status ENUM('PENDING', 'SENT', 'READ', 'FAILED', 'EXPIRED', 'CANCELLED') NOT NULL DEFAULT 'PENDING',
    delivery_method ENUM('IN_APP', 'EMAIL', 'SMS', 'PUSH', 'WHATSAPP', 'TELEGRAM') NOT NULL DEFAULT 'IN_APP',
    related_entity_type VARCHAR(50),
    related_entity_id BIGINT,
    action_url VARCHAR(500),
    image_url VARCHAR(500),
    icon VARCHAR(100),
    color VARCHAR(20),
    scheduled_at TIMESTAMP NULL,
    sent_at TIMESTAMP NULL,
    read_at TIMESTAMP NULL,
    failed_at TIMESTAMP NULL,
    failure_reason VARCHAR(500),
    retry_count INT DEFAULT 0,
    max_retries INT DEFAULT 3,
    expires_at TIMESTAMP NULL,
    metadata TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    
    INDEX idx_user_id (user_id),
    INDEX idx_type (type),
    INDEX idx_status (status),
    INDEX idx_priority (priority),
    INDEX idx_delivery_method (delivery_method),
    INDEX idx_created_at (created_at),
    INDEX idx_scheduled_at (scheduled_at)
);

-- جدول التوصيات
CREATE TABLE recommendations (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    recommended_expert_id BIGINT NOT NULL,
    type ENUM('SIMILAR_EXPERTS', 'POPULAR_EXPERTS', 'TRENDING_EXPERTS', 'NEARBY_EXPERTS', 'SPECIALIZED_EXPERTS', 'RATED_EXPERTS', 'AVAILABLE_EXPERTS', 'AFFORDABLE_EXPERTS', 'EXPERIENCED_EXPERTS', 'NEW_EXPERTS', 'RECOMMENDED_BY_FRIENDS', 'CROSS_DOMAIN', 'SEASONAL', 'PERSONALIZED') NOT NULL,
    score DECIMAL(3,2) NOT NULL,
    confidence DECIMAL(3,2) NOT NULL,
    reason TEXT,
    status ENUM('ACTIVE', 'INACTIVE', 'EXPIRED', 'HIDDEN', 'DELETED') NOT NULL DEFAULT 'ACTIVE',
    is_viewed BOOLEAN DEFAULT FALSE,
    is_clicked BOOLEAN DEFAULT FALSE,
    is_booked BOOLEAN DEFAULT FALSE,
    is_rated BOOLEAN DEFAULT FALSE,
    rating DECIMAL(3,2),
    feedback TEXT,
    metadata TEXT,
    algorithm_version VARCHAR(50),
    model_name VARCHAR(100),
    feature_vector TEXT,
    expires_at TIMESTAMP NULL,
    viewed_at TIMESTAMP NULL,
    clicked_at TIMESTAMP NULL,
    booked_at TIMESTAMP NULL,
    rated_at TIMESTAMP NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (recommended_expert_id) REFERENCES users(id) ON DELETE CASCADE,
    
    INDEX idx_user_id (user_id),
    INDEX idx_recommended_expert_id (recommended_expert_id),
    INDEX idx_type (type),
    INDEX idx_status (status),
    INDEX idx_score (score),
    INDEX idx_confidence (confidence),
    INDEX idx_created_at (created_at)
);

-- إنشاء المستخدم الافتراضي (مدير)
INSERT INTO users (first_name, last_name, email, password, role, status, is_verified) 
VALUES ('مدير', 'النظام', 'admin@hisn.com', '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi', 'ADMIN', 'ACTIVE', TRUE);

-- إنشاء مستخدم تجريبي
INSERT INTO users (first_name, last_name, email, password, role, status, is_verified, specialization, experience_years) 
VALUES ('أحمد', 'المختص', 'expert@hisn.com', '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi', 'EXPERT', 'ACTIVE', TRUE, 'الطب النفسي', 5);

-- إنشاء مستخدم عادي
INSERT INTO users (first_name, last_name, email, password, role, status, is_verified) 
VALUES ('محمد', 'المستخدم', 'user@hisn.com', '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi', 'USER', 'ACTIVE', TRUE);

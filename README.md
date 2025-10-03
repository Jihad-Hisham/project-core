# منصة حصن - Hisn Platform Backend

## نظرة عامة
منصة حصن هي نظام شامل لحجز المختصين يوفر تجربة متكاملة للمستخدمين والمختصين مع دعم كامل للدفع الإلكتروني وتكامل Zoom للاجتماعات الافتراضية.

## المميزات الرئيسية

### 🔐 إدارة المستخدمين
- تسجيل المستخدمين والمختصين
- نظام مصادقة JWT آمن
- إدارة الأدوار (USER, EXPERT, ADMIN)
- التحقق من البريد الإلكتروني
- إعادة تعيين كلمة المرور

### 📅 نظام الحجوزات
- إنشاء وإدارة الحجوزات
- أنواع جلسات متعددة (فيديو، صوتي، نصي، شخصي)
- إدارة حالات الحجز
- نظام التقييم والمراجعة
- تذكيرات الحجوزات

### 💳 نظام المدفوعات
- تكامل مع PayPal و Stripe
- دعم بطاقات الائتمان والخصم
- معالجة الاسترداد
- حساب رسوم المنصة
- تقارير مالية شاملة

### 🎥 تكامل Zoom
- إنشاء اجتماعات Zoom تلقائياً
- إدارة الاجتماعات
- روابط المشاركة
- تسجيل الجلسات
- إعدادات متقدمة

### 🔔 نظام الإشعارات
- إشعارات داخل التطبيق
- إشعارات البريد الإلكتروني
- إشعارات SMS
- إشعارات Push
- إشعارات WhatsApp و Telegram

### 🤖 التوصيات بالذكاء الاصطناعي
- خوارزميات توصية متقدمة
- توصيات شخصية
- تحليل سلوك المستخدم
- تعلم آلي مستمر
- إحصائيات الأداء

## التقنيات المستخدمة

### Backend
- **Java 17** - لغة البرمجة الأساسية
- **Spring Boot 3.2.0** - إطار العمل الرئيسي
- **Spring Security** - الأمان والمصادقة
- **Spring Data JPA** - إدارة قواعد البيانات
- **MySQL 8.0** - قاعدة البيانات الرئيسية
- **JWT** - مصادقة الرموز المميزة
- **Maven** - إدارة التبعيات

### APIs و التكامل
- **RESTful APIs** - واجهات برمجة التطبيقات
- **Zoom API** - تكامل الاجتماعات الافتراضية
- **PayPal API** - معالجة المدفوعات
- **Stripe API** - معالجة المدفوعات البديلة
- **WebSocket** - التواصل المباشر

### الأدوات والخدمات
- **Lombok** - تقليل كود Boilerplate
- **Validation** - التحقق من صحة البيانات
- **Async Processing** - المعالجة غير المتزامنة
- **Scheduled Tasks** - المهام المجدولة
- **Exception Handling** - معالجة الأخطاء

## هيكل المشروع

```
src/main/java/com/hisn/
├── HisnPlatformApplication.java          # Main Application Class
├── users/                                # إدارة المستخدمين
│   ├── model/User.java
│   ├── repository/UserRepository.java
│   ├── service/UserService.java
│   ├── controller/UserController.java
│   └── dto/
├── bookings/                             # إدارة الحجوزات
│   ├── model/Booking.java
│   ├── repository/BookingRepository.java
│   ├── service/BookingService.java
│   ├── controller/BookingController.java
│   └── dto/
├── payments/                             # إدارة المدفوعات
│   ├── model/Payment.java
│   ├── repository/PaymentRepository.java
│   ├── service/PaymentService.java
│   ├── controller/PaymentController.java
│   └── dto/
├── zoom/                                 # تكامل Zoom
│   ├── model/ZoomMeeting.java
│   ├── repository/ZoomMeetingRepository.java
│   ├── service/ZoomService.java
│   ├── controller/ZoomController.java
│   └── dto/
├── notifications/                        # نظام الإشعارات
│   ├── model/Notification.java
│   ├── repository/NotificationRepository.java
│   ├── service/NotificationService.java
│   ├── controller/NotificationController.java
│   └── dto/
├── ai/                                   # التوصيات بالذكاء الاصطناعي
│   ├── model/Recommendation.java
│   ├── repository/RecommendationRepository.java
│   ├── service/AIRecommendationService.java
│   ├── controller/AIRecommendationController.java
│   └── dto/
└── config/                              # الإعدادات
    ├── SecurityConfig.java
    ├── JwtUtil.java
    ├── JwtAuthenticationFilter.java
    ├── GlobalExceptionHandler.java
    ├── WebConfig.java
    ├── EnableJpaAuditing.java
    └── AsyncConfig.java
```

## API Endpoints

### المستخدمين (Users)
- `POST /api/users/register` - تسجيل مستخدم جديد
- `POST /api/users/login` - تسجيل الدخول
- `GET /api/users/{id}` - الحصول على بيانات المستخدم
- `PUT /api/users/{id}` - تحديث بيانات المستخدم
- `GET /api/users/experts` - الحصول على قائمة المختصين
- `GET /api/users/experts/search` - البحث عن المختصين
- `POST /api/users/verify-email` - التحقق من البريد الإلكتروني
- `POST /api/users/forgot-password` - طلب إعادة تعيين كلمة المرور
- `POST /api/users/reset-password` - إعادة تعيين كلمة المرور

### الحجوزات (Bookings)
- `POST /api/bookings` - إنشاء حجز جديد
- `GET /api/bookings/{id}` - الحصول على بيانات الحجز
- `PUT /api/bookings/{id}/status` - تحديث حالة الحجز
- `GET /api/bookings/user/{userId}` - حجوزات المستخدم
- `GET /api/bookings/expert/{expertId}` - حجوزات المختص
- `POST /api/bookings/{id}/rate` - تقييم الحجز
- `POST /api/bookings/{id}/cancel` - إلغاء الحجز

### المدفوعات (Payments)
- `POST /api/payments` - إنشاء دفع جديد
- `GET /api/payments/{id}` - الحصول على بيانات الدفع
- `PUT /api/payments/{id}/status` - تحديث حالة الدفع
- `GET /api/payments/user/{userId}` - مدفوعات المستخدم
- `POST /api/payments/refund` - معالجة الاسترداد
- `POST /api/payments/webhook` - Webhook للمدفوعات

### Zoom (الاجتماعات)
- `POST /api/zoom/meeting` - إنشاء اجتماع Zoom
- `GET /api/zoom/meeting/{id}` - الحصول على بيانات الاجتماع
- `PUT /api/zoom/meeting/{id}/status` - تحديث حالة الاجتماع
- `GET /api/zoom/meetings/host/{hostId}` - اجتماعات المضيف
- `POST /api/zoom/meeting/{id}/start` - بدء الاجتماع
- `POST /api/zoom/meeting/{id}/end` - إنهاء الاجتماع

### الإشعارات (Notifications)
- `POST /api/notifications` - إنشاء إشعار جديد
- `GET /api/notifications/user/{userId}` - إشعارات المستخدم
- `GET /api/notifications/user/{userId}/unread` - الإشعارات غير المقروءة
- `PUT /api/notifications/{id}/read` - وضع علامة كمقروء
- `PUT /api/notifications/user/{userId}/read-all` - وضع علامة على جميع الإشعارات كمقروءة

### التوصيات بالذكاء الاصطناعي (AI Recommendations)
- `POST /api/ai/recommendations/generate` - توليد توصيات
- `GET /api/ai/recommendations/user/{userId}` - توصيات المستخدم
- `GET /api/ai/recommendations/user/{userId}/high-quality` - التوصيات عالية الجودة
- `POST /api/ai/recommendations/feedback` - تسجيل تقييم التوصية
- `GET /api/ai/recommendations/statistics` - إحصائيات التوصيات

## التثبيت والتشغيل

### المتطلبات
- Java 17 أو أحدث
- Maven 3.6 أو أحدث
- MySQL 8.0 أو أحدث
- Git

### خطوات التثبيت

1. **استنساخ المشروع**
```bash
git clone <repository-url>
cd hisn-platform
```

2. **تثبيت التبعيات**
```bash
mvn clean install
```

3. **إعداد قاعدة البيانات**
```sql
CREATE DATABASE hisn_platform;
CREATE USER 'hisn_user'@'localhost' IDENTIFIED BY 'your_password';
GRANT ALL PRIVILEGES ON hisn_platform.* TO 'hisn_user'@'localhost';
FLUSH PRIVILEGES;
```

4. **تكوين الإعدادات**
قم بتحديث ملف `src/main/resources/application.yml`:
```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/hisn_platform
    username: hisn_user
    password: your_password

jwt:
  secret: your-jwt-secret-key
  expiration: 86400000

zoom:
  api:
    key: your-zoom-api-key
    secret: your-zoom-api-secret

payment:
  paypal:
    client-id: your-paypal-client-id
    client-secret: your-paypal-client-secret
  stripe:
    secret-key: your-stripe-secret-key
```

5. **تشغيل التطبيق**
```bash
mvn spring-boot:run
```

## متغيرات البيئة

| المتغير | الوصف | القيمة الافتراضية |
|---------|--------|------------------|
| `JWT_SECRET` | مفتاح JWT السري | hisn-platform-secret-key |
| `ZOOM_API_KEY` | مفتاح Zoom API | - |
| `ZOOM_API_SECRET` | سر Zoom API | - |
| `PAYPAL_CLIENT_ID` | معرف عميل PayPal | - |
| `PAYPAL_CLIENT_SECRET` | سر عميل PayPal | - |
| `STRIPE_SECRET_KEY` | مفتاح Stripe السري | - |
| `MAIL_USERNAME` | اسم مستخدم البريد الإلكتروني | - |
| `MAIL_PASSWORD` | كلمة مرور البريد الإلكتروني | - |

## الأمان

### JWT Authentication
- رموز JWT آمنة مع انتهاء صلاحية
- تحديث تلقائي للرموز
- حماية من CSRF

### Authorization
- نظام أدوار متقدم
- حماية endpoints
- صلاحيات دقيقة

### Data Protection
- تشفير كلمات المرور
- حماية البيانات الحساسة
- تسجيل العمليات

## الأداء

### Caching
- تخزين مؤقت للبيانات المتكررة
- تحسين استعلامات قاعدة البيانات

### Async Processing
- معالجة غير متزامنة للمهام الثقيلة
- إرسال الإشعارات في الخلفية

### Database Optimization
- فهارس محسنة
- استعلامات فعالة
- اتصالات محسنة

## المراقبة والصيانة

### Logging
- تسجيل شامل للعمليات
- مستويات تسجيل مختلفة
- تتبع الأخطاء

### Health Checks
- فحص صحة التطبيق
- مراقبة الأداء
- تنبيهات النظام

### Metrics
- إحصائيات الاستخدام
- مقاييس الأداء
- تقارير مفصلة

## التطوير

### Code Style
- اتباع معايير Java
- تعليقات باللغة العربية
- توثيق شامل

### Testing
- اختبارات الوحدة
- اختبارات التكامل
- اختبارات الأداء

### Documentation
- توثيق API شامل
- دليل المطور
- أمثلة الاستخدام

## المساهمة

نرحب بمساهماتكم في تطوير منصة حصن. يرجى اتباع الخطوات التالية:

1. Fork المشروع
2. إنشاء branch للميزة الجديدة
3. Commit التغييرات
4. Push إلى branch
5. إنشاء Pull Request

## الترخيص

هذا المشروع مرخص تحت رخصة MIT. راجع ملف LICENSE للتفاصيل.

## الدعم

للحصول على الدعم أو الإبلاغ عن مشاكل:
- إنشاء Issue في GitHub
- التواصل عبر البريد الإلكتروني
- مراجعة الوثائق

## التحديثات المستقبلية

### الميزات المخططة
- تطبيق جوال React Native
- واجهة ويب React
- تحليلات متقدمة
- تكامل مع منصات أخرى
- دعم اللغات المتعددة

### التحسينات
- تحسين الأداء
- أمان محسن
- تجربة مستخدم أفضل
- ميزات جديدة

---

**منصة حصن - نظام حجز المختصين المتكامل** 🏥✨

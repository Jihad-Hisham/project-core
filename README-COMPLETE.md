# منصة حصن - نظام إدارة الاستشارات النفسية
# Hisn Platform - Mental Health Consultation Management System

## نظرة عامة
منصة حصن هي نظام شامل لإدارة الاستشارات النفسية عبر الإنترنت، يوفر خدمات الحجز والدفع والاجتماعات الافتراضية مع المختصين النفسيين.

## المميزات الرئيسية

### 🔐 إدارة المستخدمين
- تسجيل دخول وتسجيل مستخدمين
- نظام أدوار (USER, EXPERT, ADMIN)
- إدارة الملفات الشخصية
- نظام التحقق من الهوية

### 📅 إدارة الحجوزات
- حجز مواعيد مع المختصين
- إدارة حالة الحجوزات
- نظام التقييمات والمراجعات
- إشعارات تلقائية

### 💳 نظام الدفع
- تكامل مع PayPal و Stripe
- دعم عملات متعددة
- نظام المبالغ المستردة
- تقارير مالية

### 🎥 اجتماعات Zoom
- إنشاء اجتماعات تلقائية
- إدارة روابط الاجتماعات
- تسجيل الاجتماعات
- غرف الانتظار

### 🤖 الذكاء الاصطناعي
- ترشيح المختصين المناسبين
- تحليل سلوك المستخدمين
- تحسين تجربة المستخدم

### 📱 إشعارات متعددة القنوات
- إشعارات داخل التطبيق
- بريد إلكتروني
- رسائل SMS
- إشعارات Push

## التقنيات المستخدمة

### Backend
- **Java 17** - لغة البرمجة الأساسية
- **Spring Boot 3.x** - إطار العمل
- **Spring Security** - الأمان والمصادقة
- **Spring Data JPA** - إدارة قاعدة البيانات
- **PostgreSQL** - قاعدة البيانات الرئيسية
- **Redis** - التخزين المؤقت
- **JWT** - المصادقة
- **Maven** - إدارة التبعيات

### Frontend
- **ReactJS** - واجهة المستخدم
- **React Native** - تطبيق الهاتف المحمول
- **Nginx** - خادم الويب

### DevOps
- **Docker** - الحاويات
- **Kubernetes** - إدارة الحاويات
- **Helm** - إدارة Charts
- **Docker Compose** - التطوير المحلي

## هيكل المشروع

```
hisn-platform/
├── src/main/java/com/hisn/
│   ├── users/                 # إدارة المستخدمين
│   ├── bookings/              # إدارة الحجوزات
│   ├── payments/              # إدارة المدفوعات
│   ├── zoom/                  # تكامل Zoom
│   ├── notifications/         # الإشعارات
│   ├── ai/                    # الذكاء الاصطناعي
│   └── config/                # الإعدادات
├── database/                  # قاعدة البيانات
├── docker/                    # ملفات Docker
├── helm/                      # Helm Charts
├── k8s/                       # ملفات Kubernetes
├── scripts/                   # سكريبتات النشر
└── docs/                      # الوثائق
```

## التثبيت والتشغيل

### المتطلبات الأساسية
- Java 17+
- Maven 3.8+
- Docker & Docker Compose
- PostgreSQL 15+
- Redis 7+
- Node.js 18+ (للفرونت إند)

### 1. استنساخ المشروع
```bash
git clone https://github.com/hisn-platform/hisn-platform.git
cd hisn-platform
```

### 2. إعداد متغيرات البيئة
```bash
cp env.example .env
# قم بتعديل القيم حسب احتياجاتك
```

### 3. تشغيل قاعدة البيانات
```bash
# باستخدام Docker Compose
docker-compose up -d hisn-database hisn-redis

# أو باستخدام Kubernetes
kubectl apply -f k8s/database-deployment.yaml
kubectl apply -f k8s/redis-deployment.yaml
```

### 4. تشغيل Backend
```bash
# محلياً
mvn spring-boot:run

# باستخدام Docker
docker-compose up -d hisn-backend

# باستخدام Kubernetes
kubectl apply -f k8s/backend-deployment.yaml
```

### 5. تشغيل Frontend
```bash
# محلياً
cd frontend
npm install
npm start

# باستخدام Docker
docker-compose up -d hisn-frontend

# باستخدام Kubernetes
kubectl apply -f k8s/frontend-deployment.yaml
```

## API Documentation

### المستخدمين
- `POST /api/users/register` - تسجيل مستخدم جديد
- `POST /api/users/login` - تسجيل الدخول
- `GET /api/users/{id}` - الحصول على بيانات مستخدم
- `PUT /api/users/{id}` - تحديث بيانات مستخدم

### الحجوزات
- `POST /api/bookings` - إنشاء حجز جديد
- `GET /api/bookings/{id}` - الحصول على بيانات حجز
- `PUT /api/bookings/{id}/status` - تحديث حالة الحجز
- `GET /api/bookings/user/{userId}` - حجوزات مستخدم

### المدفوعات
- `POST /api/payments` - إنشاء دفعة
- `GET /api/payments/{id}` - الحصول على بيانات دفعة
- `PUT /api/payments/{id}/status` - تحديث حالة الدفعة

### اجتماعات Zoom
- `POST /api/zoom/meeting` - إنشاء اجتماع
- `GET /api/zoom/meeting/{id}` - الحصول على بيانات اجتماع

## النشر

### النشر المحلي
```bash
# باستخدام Docker Compose
make deploy-docker

# باستخدام Kubernetes
make deploy
```

### النشر للإنتاج
```bash
# بناء الصور
make build

# رفع الصور
make push

# النشر
make deploy-helm
```

## المراقبة والصيانة

### عرض السجلات
```bash
# سجلات Backend
make logs

# سجلات Frontend
make logs-frontend

# سجلات Database
make logs-database
```

### مراقبة الأداء
```bash
# عرض استخدام الموارد
make monitor

# فحص صحة التطبيق
make health
```

### النسخ الاحتياطي
```bash
# إنشاء نسخة احتياطية
make backup

# استعادة نسخة احتياطية
make restore
```

## الأمان

### إعدادات JWT
- مدة انتهاء صلاحية: 24 ساعة
- خوارزمية التوقيع: HS256
- مفتاح سري قابل للتكوين

### إعدادات قاعدة البيانات
- تشفير كلمات المرور باستخدام BCrypt
- فهرسة محسنة للبحث السريع
- نسخ احتياطية تلقائية

### إعدادات الشبكة
- HTTPS إجباري في الإنتاج
- CORS محدد بدقة
- Rate Limiting مفعل

## التطوير

### إضافة ميزة جديدة
1. إنشاء Model في الحزمة المناسبة
2. إضافة Repository interface
3. إنشاء Service class
4. إضافة Controller
5. كتابة الاختبارات
6. تحديث الوثائق

### إرشادات الكود
- استخدام Java 17 features
- اتباع Spring Boot best practices
- كتابة تعليقات باللغة العربية
- استخدام meaningful names
- كتابة unit tests

## المساهمة

1. Fork المشروع
2. إنشاء feature branch
3. Commit التغييرات
4. Push إلى Branch
5. إنشاء Pull Request

## الترخيص

هذا المشروع مرخص تحت رخصة MIT. راجع ملف [LICENSE](LICENSE) للتفاصيل.

## الدعم

للحصول على الدعم أو الإبلاغ عن مشاكل:
- البريد الإلكتروني: team@hisn-platform.com
- GitHub Issues: https://github.com/hisn-platform/issues
- الوثائق: https://docs.hisn-platform.com

## الفريق

- **أحمد محمد** - Lead Developer
- **فاطمة علي** - Frontend Developer
- **محمد حسن** - DevOps Engineer
- **نور الدين** - UI/UX Designer

## الإصدارات

### v1.0.0 (2024-01-01)
- إصدار أولي مع جميع الميزات الأساسية
- دعم المستخدمين والحجوزات
- تكامل الدفع والاجتماعات
- واجهة مستخدم متجاوبة

### v1.1.0 (مخطط)
- تحسينات الأداء
- ميزات إضافية للذكاء الاصطناعي
- تحسينات واجهة المستخدم
- دعم المزيد من طرق الدفع

---

**منصة حصن - نحو صحة نفسية أفضل** 🧠💚

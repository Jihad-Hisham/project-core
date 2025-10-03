# منصة حصن - نظام إدارة الاستشارات النفسية الشامل
# Hisn Platform - Complete Mental Health Consultation Management System

## نظرة عامة
منصة حصن هي نظام شامل لإدارة الاستشارات النفسية عبر الإنترنت، يوفر خدمات الحجز والدفع والاجتماعات الافتراضية مع المختصين النفسيين، مع دعم تطبيقات الويب والهاتف المحمول وتكامل الذكاء الاصطناعي.

## المميزات الرئيسية

### 🔐 إدارة المستخدمين
- تسجيل دخول وتسجيل مستخدمين
- نظام أدوار (USER, EXPERT, ADMIN)
- إدارة الملفات الشخصية
- نظام التحقق من الهوية
- دعم اللغتين العربية والإنجليزية

### 📅 إدارة الحجوزات
- حجز مواعيد مع المختصين
- إدارة حالة الحجوزات
- نظام التقييمات والمراجعات
- إشعارات تلقائية
- دعم أنواع خدمات متعددة

### 💳 نظام الدفع
- تكامل مع PayPal و Stripe
- دعم عملات متعددة
- نظام المبالغ المستردة
- تقارير مالية
- حماية البيانات المالية

### 🎥 اجتماعات Zoom
- إنشاء اجتماعات تلقائية
- إدارة روابط الاجتماعات
- تسجيل الاجتماعات
- غرف الانتظار
- تكامل مع Zoom API

### 🤖 الذكاء الاصطناعي
- ترشيح المختصين المناسبين
- تحليل سلوك المستخدمين
- تحسين تجربة المستخدم
- تعلم من التقييمات
- خوارزميات توصية متقدمة

### 📱 تطبيقات متعددة المنصات
- تطبيق ويب (ReactJS)
- تطبيق هاتف محمول (React Native)
- واجهة إدارة (Admin Dashboard)
- دعم RTL و LTR

### 🔔 إشعارات متعددة القنوات
- إشعارات داخل التطبيق
- بريد إلكتروني
- رسائل SMS
- إشعارات Push
- Firebase Integration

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

### Frontend Web
- **ReactJS 18** - مكتبة واجهة المستخدم
- **TailwindCSS** - إطار العمل للتصميم
- **React Router** - إدارة التنقل
- **React Query** - إدارة البيانات
- **React Hook Form** - إدارة النماذج
- **i18next** - الترجمة
- **Framer Motion** - الرسوم المتحركة

### Mobile App
- **React Native** - تطوير التطبيقات المحمولة
- **Expo** - منصة التطوير
- **React Navigation** - إدارة التنقل
- **React Native Paper** - مكونات Material Design
- **React Native Elements** - مكونات إضافية
- **React Native Vector Icons** - الأيقونات

### AI Module
- **Python 3.11** - لغة البرمجة
- **Flask** - إطار العمل
- **scikit-learn** - تعلم الآلة
- **pandas** - معالجة البيانات
- **numpy** - العمليات الرياضية
- **joblib** - حفظ النماذج

### DevOps
- **Docker** - الحاويات
- **Kubernetes** - إدارة الحاويات
- **Helm** - إدارة Charts
- **Docker Compose** - التطوير المحلي
- **Nginx** - خادم الويب

## هيكل المشروع

```
hisn-platform/
├── backend/                    # Backend Spring Boot
│   ├── src/main/java/com/hisn/
│   │   ├── users/             # إدارة المستخدمين
│   │   ├── bookings/          # إدارة الحجوزات
│   │   ├── payments/          # إدارة المدفوعات
│   │   ├── zoom/              # تكامل Zoom
│   │   ├── notifications/     # الإشعارات
│   │   ├── ai/                # الذكاء الاصطناعي
│   │   └── config/            # الإعدادات
│   └── ai/                    # Python AI Module
│       ├── ai_recommendation.py
│       ├── app.py
│       ├── requirements.txt
│       └── Dockerfile
├── frontend-web/              # ReactJS Web App
│   ├── src/
│   │   ├── components/        # المكونات
│   │   ├── pages/            # الصفحات
│   │   ├── contexts/         # Contexts
│   │   ├── hooks/            # Custom Hooks
│   │   ├── services/         # API Services
│   │   ├── utils/            # Utilities
│   │   └── i18n/             # الترجمة
│   ├── public/
│   └── package.json
├── mobile-app/                # React Native App
│   ├── src/
│   │   ├── screens/          # الشاشات
│   │   ├── components/       # المكونات
│   │   ├── navigation/       # التنقل
│   │   ├── services/         # API Services
│   │   ├── contexts/         # Contexts
│   │   └── i18n/             # الترجمة
│   └── App.js
├── database/                  # قاعدة البيانات
│   └── postgresql/
│       ├── schema.sql
│       └── init.sql
├── docker/                    # ملفات Docker
│   ├── backend/
│   ├── frontend/
│   └── database/
├── helm/                      # Helm Charts
│   ├── hisn-backend/
│   ├── hisn-database/
│   └── hisn-frontend/
├── k8s/                       # ملفات Kubernetes
│   ├── configmap.yaml
│   ├── secret.yaml
│   ├── namespace.yaml
│   └── *-deployment.yaml
├── scripts/                   # سكريبتات النشر
│   ├── deploy.sh
│   └── deploy.ps1
└── docs/                      # الوثائق
    ├── API.md
    ├── DEPLOYMENT.md
    └── USER_GUIDE.md
```

## التثبيت والتشغيل

### المتطلبات الأساسية
- Java 17+
- Maven 3.8+
- Node.js 18+
- Python 3.11+
- Docker & Docker Compose
- PostgreSQL 15+
- Redis 7+
- Kubernetes (اختياري)

### 1. استنساخ المشروع
```bash
git clone https://github.com/hisn-platform/hisn-platform.git
cd hisn-platform
```

### 2. إعداد متغيرات البيئة
```bash
# نسخ ملف البيئة
cp env.example .env

# تعديل القيم حسب احتياجاتك
nano .env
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
cd backend
mvn spring-boot:run

# باستخدام Docker
docker-compose up -d hisn-backend

# باستخدام Kubernetes
kubectl apply -f k8s/backend-deployment.yaml
```

### 5. تشغيل AI Module
```bash
# محلياً
cd backend/ai
pip install -r requirements.txt
python app.py

# باستخدام Docker
docker-compose up -d hisn-ai
```

### 6. تشغيل Frontend Web
```bash
# محلياً
cd frontend-web
npm install
npm start

# باستخدام Docker
docker-compose up -d hisn-frontend
```

### 7. تشغيل Mobile App
```bash
# محلياً
cd mobile-app
npm install
npm start

# أو باستخدام Expo
expo start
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

### الذكاء الاصطناعي
- `POST /api/ai/recommendations` - الحصول على توصيات
- `POST /api/ai/feedback` - تحديث التقييم
- `GET /api/ai/stats` - إحصائيات النظام

## النشر

### النشر المحلي
```bash
# باستخدام Docker Compose
make deploy-docker

# أو مباشرة
docker-compose up -d
```

### النشر على Kubernetes
```bash
# باستخدام kubectl
make deploy

# أو باستخدام Helm
make deploy-helm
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

# سجلات AI Module
make logs-ai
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
- **سارة أحمد** - AI/ML Engineer

## الإصدارات

### v1.0.0 (2024-01-01)
- إصدار أولي مع جميع الميزات الأساسية
- دعم المستخدمين والحجوزات
- تكامل الدفع والاجتماعات
- واجهة مستخدم متجاوبة
- تطبيق هاتف محمول
- تكامل الذكاء الاصطناعي

### v1.1.0 (مخطط)
- تحسينات الأداء
- ميزات إضافية للذكاء الاصطناعي
- تحسينات واجهة المستخدم
- دعم المزيد من طرق الدفع
- تحسينات الأمان

---

**منصة حصن - نحو صحة نفسية أفضل** 🧠💚

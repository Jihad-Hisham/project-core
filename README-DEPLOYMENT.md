# منصة حصن - دليل النشر
# Hisn Platform Deployment Guide

## نظرة عامة
هذا الدليل يوضح كيفية نشر منصة حصن باستخدام Docker و Kubernetes و Helm Charts.

## المتطلبات الأساسية

### 1. Docker
```bash
# تثبيت Docker
curl -fsSL https://get.docker.com -o get-docker.sh
sh get-docker.sh

# تشغيل Docker
sudo systemctl start docker
sudo systemctl enable docker
```

### 2. Kubernetes
```bash
# تثبيت kubectl
curl -LO "https://dl.k8s.io/release/$(curl -L -s https://dl.k8s.io/release/stable.txt)/bin/linux/amd64/kubectl"
sudo install -o root -g root -m 0755 kubectl /usr/local/bin/kubectl

# تثبيت minikube (للتطوير المحلي)
curl -LO https://storage.googleapis.com/minikube/releases/latest/minikube-linux-amd64
sudo install minikube-linux-amd64 /usr/local/bin/minikube
minikube start
```

### 3. Helm
```bash
# تثبيت Helm
curl https://raw.githubusercontent.com/helm/helm/main/scripts/get-helm-3 | bash
```

## النشر باستخدام Docker Compose

### 1. النشر المحلي
```bash
# تشغيل جميع الخدمات
docker-compose up -d

# عرض حالة الخدمات
docker-compose ps

# عرض السجلات
docker-compose logs -f

# إيقاف الخدمات
docker-compose down
```

### 2. النشر للإنتاج
```bash
# النشر للإنتاج
docker-compose -f docker-compose.prod.yml up -d

# إيقاف الخدمات
docker-compose -f docker-compose.prod.yml down
```

## النشر باستخدام Kubernetes

### 1. النشر باستخدام kubectl
```bash
# تشغيل سكريبت النشر
./scripts/deploy.sh deploy

# أو باستخدام PowerShell
.\scripts\deploy.ps1 deploy

# عرض حالة الخدمات
./scripts/deploy.sh status
```

### 2. النشر باستخدام Helm
```bash
# تشغيل سكريبت النشر
./scripts/deploy.sh deploy-helm

# أو باستخدام PowerShell
.\scripts\deploy.ps1 deploy-helm
```

## إعدادات البيئة

### 1. متغيرات البيئة المطلوبة
```bash
# قاعدة البيانات
export POSTGRES_DB=hisn_platform
export POSTGRES_USER=hisn_admin
export POSTGRES_PASSWORD=your_secure_password

# JWT
export JWT_SECRET=your_jwt_secret_key

# Zoom API
export ZOOM_API_KEY=your_zoom_api_key
export ZOOM_API_SECRET=your_zoom_api_secret

# PayPal
export PAYPAL_CLIENT_ID=your_paypal_client_id
export PAYPAL_CLIENT_SECRET=your_paypal_client_secret

# Stripe
export STRIPE_SECRET_KEY=your_stripe_secret_key
export STRIPE_PUBLISHABLE_KEY=your_stripe_publishable_key

# البريد الإلكتروني
export MAIL_USERNAME=your_email@gmail.com
export MAIL_PASSWORD=your_app_password
```

### 2. تحديث Secrets
```bash
# تحديث Secret
kubectl create secret generic hisn-platform-secret \
  --from-literal=database-password=your_password \
  --from-literal=jwt-secret=your_jwt_secret \
  --from-literal=zoom-api-key=your_zoom_key \
  --from-literal=zoom-api-secret=your_zoom_secret \
  --from-literal=paypal-client-id=your_paypal_id \
  --from-literal=paypal-client-secret=your_paypal_secret \
  --from-literal=stripe-secret-key=your_stripe_key \
  --from-literal=stripe-publishable-key=your_stripe_publishable_key \
  --from-literal=mail-username=your_email \
  --from-literal=mail-password=your_mail_password \
  --namespace=hisn-platform
```

## إدارة الخدمات

### 1. عرض حالة الخدمات
```bash
# عرض جميع الـ Pods
kubectl get pods -n hisn-platform

# عرض الخدمات
kubectl get services -n hisn-platform

# عرض Ingress
kubectl get ingress -n hisn-platform

# عرض السجلات
kubectl logs -f deployment/hisn-backend -n hisn-platform
```

### 2. تحديث الخدمات
```bash
# تحديث Backend
kubectl set image deployment/hisn-backend backend=hisn-platform/backend:1.1.0 -n hisn-platform

# تحديث Frontend
kubectl set image deployment/hisn-frontend frontend=hisn-platform/frontend:1.1.0 -n hisn-platform

# إعادة تشغيل الخدمة
kubectl rollout restart deployment/hisn-backend -n hisn-platform
```

### 3. توسيع الخدمات
```bash
# توسيع Backend
kubectl scale deployment hisn-backend --replicas=3 -n hisn-platform

# توسيع Frontend
kubectl scale deployment hisn-frontend --replicas=3 -n hisn-platform
```

## مراقبة الأداء

### 1. استخدام kubectl
```bash
# عرض استخدام الموارد
kubectl top pods -n hisn-platform

# عرض تفاصيل الـ Pod
kubectl describe pod <pod-name> -n hisn-platform

# عرض الأحداث
kubectl get events -n hisn-platform --sort-by='.lastTimestamp'
```

### 2. استخدام Helm
```bash
# عرض حالة Helm Charts
helm list -n hisn-platform

# عرض تفاصيل Chart
helm status hisn-backend -n hisn-platform

# عرض قيم Chart
helm get values hisn-backend -n hisn-platform
```

## استكشاف الأخطاء

### 1. مشاكل قاعدة البيانات
```bash
# التحقق من حالة قاعدة البيانات
kubectl logs deployment/hisn-database -n hisn-platform

# الاتصال بقاعدة البيانات
kubectl exec -it deployment/hisn-database -n hisn-platform -- psql -U hisn_admin -d hisn_platform
```

### 2. مشاكل Backend
```bash
# عرض سجلات Backend
kubectl logs deployment/hisn-backend -n hisn-platform

# التحقق من الاتصال بقاعدة البيانات
kubectl exec -it deployment/hisn-backend -n hisn-platform -- curl http://localhost:8080/api/health
```

### 3. مشاكل Frontend
```bash
# عرض سجلات Frontend
kubectl logs deployment/hisn-frontend -n hisn-platform

# التحقق من الاتصال بـ Backend
kubectl exec -it deployment/hisn-frontend -n hisn-platform -- curl http://hisn-backend:8080/api/health
```

## النسخ الاحتياطي

### 1. نسخ قاعدة البيانات
```bash
# إنشاء نسخة احتياطية
kubectl exec deployment/hisn-database -n hisn-platform -- pg_dump -U hisn_admin hisn_platform > backup.sql

# استعادة النسخة الاحتياطية
kubectl exec -i deployment/hisn-database -n hisn-platform -- psql -U hisn_admin hisn_platform < backup.sql
```

### 2. نسخ ConfigMaps و Secrets
```bash
# نسخ ConfigMap
kubectl get configmap hisn-platform-config -n hisn-platform -o yaml > configmap-backup.yaml

# نسخ Secret
kubectl get secret hisn-platform-secret -n hisn-platform -o yaml > secret-backup.yaml
```

## الأمان

### 1. تحديث Secrets
```bash
# تحديث كلمة مرور قاعدة البيانات
kubectl patch secret hisn-platform-secret -n hisn-platform -p='{"data":{"database-password":"'$(echo -n 'new_password' | base64)'"}}'

# تحديث JWT Secret
kubectl patch secret hisn-platform-secret -n hisn-platform -p='{"data":{"jwt-secret":"'$(echo -n 'new_jwt_secret' | base64)'"}}'
```

### 2. تحديث SSL Certificates
```bash
# تحديث شهادة SSL
kubectl create secret tls hisn-platform-tls \
  --cert=path/to/cert.pem \
  --key=path/to/key.pem \
  --namespace=hisn-platform
```

## الحذف

### 1. حذف النشر
```bash
# حذف النشر
./scripts/deploy.sh delete

# أو باستخدام PowerShell
.\scripts\deploy.ps1 delete
```

### 2. حذف Helm Charts
```bash
# حذف Helm Charts
./scripts/deploy.sh delete-helm

# أو باستخدام PowerShell
.\scripts\deploy.ps1 delete-helm
```

## الدعم

للحصول على الدعم أو الإبلاغ عن مشاكل، يرجى التواصل معنا عبر:
- البريد الإلكتروني: team@hisn-platform.com
- GitHub Issues: https://github.com/hisn-platform/issues

## الترخيص

هذا المشروع مرخص تحت رخصة MIT. راجع ملف LICENSE للتفاصيل.

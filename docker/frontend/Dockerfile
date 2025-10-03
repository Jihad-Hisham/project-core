# منصة حصن - Frontend Dockerfile (ReactJS)
# Hisn Platform Frontend Dockerfile

# مرحلة البناء
FROM node:18-alpine AS builder

# تعيين متغيرات البيئة
ENV NODE_ENV=production
ENV REACT_APP_API_URL=http://localhost:8080/api

# إنشاء مجلد العمل
WORKDIR /app

# نسخ ملفات package.json
COPY package*.json ./

# تثبيت التبعيات
RUN npm ci --only=production

# نسخ ملفات المصدر
COPY . .

# بناء التطبيق
RUN npm run build

# مرحلة الإنتاج
FROM nginx:alpine

# نسخ ملفات البناء
COPY --from=builder /app/build /usr/share/nginx/html

# نسخ إعدادات Nginx
COPY nginx.conf /etc/nginx/nginx.conf

# إنشاء مجلد للـ logs
RUN mkdir -p /var/log/nginx

# فتح المنفذ
EXPOSE 80

# إضافة health check
HEALTHCHECK --interval=30s --timeout=3s --start-period=10s --retries=3 \
    CMD curl -f http://localhost/ || exit 1

# تشغيل Nginx
CMD ["nginx", "-g", "daemon off;"]

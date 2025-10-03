# منصة حصن - Database Dockerfile (PostgreSQL)
# Hisn Platform Database Dockerfile

# استخدام PostgreSQL 15 كصورة أساسية
FROM postgres:15-alpine

# تعيين متغيرات البيئة
ENV POSTGRES_DB=hisn_platform
ENV POSTGRES_USER=hisn_admin
ENV POSTGRES_PASSWORD=hisn_admin_password
ENV POSTGRES_INITDB_ARGS="--encoding=UTF8 --locale=C"

# نسخ ملفات تهيئة قاعدة البيانات
COPY init.sql /docker-entrypoint-initdb.d/
COPY schema.sql /docker-entrypoint-initdb.d/

# إنشاء مجلد للـ logs
RUN mkdir -p /var/log/postgresql

# تعيين الصلاحيات
RUN chmod 644 /docker-entrypoint-initdb.d/*.sql

# فتح المنفذ
EXPOSE 5432

# إضافة health check
HEALTHCHECK --interval=30s --timeout=10s --start-period=30s --retries=3 \
    CMD pg_isready -U $POSTGRES_USER -d $POSTGRES_DB || exit 1

# استخدام الـ entrypoint الافتراضي لـ PostgreSQL

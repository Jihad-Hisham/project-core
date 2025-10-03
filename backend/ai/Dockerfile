# منصة حصن - AI Module Dockerfile
# Hisn Platform AI Module Dockerfile

FROM python:3.11-slim

# تعيين متغيرات البيئة
ENV PYTHONUNBUFFERED=1
ENV PYTHONDONTWRITEBYTECODE=1
ENV FLASK_APP=app.py
ENV FLASK_ENV=production
ENV TZ=Asia/Riyadh

# إنشاء مجلد العمل
WORKDIR /app

# تثبيت التبعيات النظام
RUN apt-get update && \
    apt-get install -y \
    gcc \
    g++ \
    libpq-dev \
    && rm -rf /var/lib/apt/lists/*

# نسخ ملفات المتطلبات
COPY requirements.txt .

# تثبيت تبعيات Python
RUN pip install --no-cache-dir -r requirements.txt

# نسخ ملفات التطبيق
COPY . .

# إنشاء مجلد البيانات
RUN mkdir -p data

# إنشاء مستخدم غير root
RUN groupadd -r ai && useradd -r -g ai ai

# تغيير ملكية الملفات
RUN chown -R ai:ai /app

# التبديل إلى المستخدم غير root
USER ai

# فتح المنفذ
EXPOSE 5000

# إضافة health check
HEALTHCHECK --interval=30s --timeout=10s --start-period=60s --retries=3 \
    CMD curl -f http://localhost:5000/health || exit 1

# تشغيل التطبيق
CMD ["gunicorn", "--bind", "0.0.0.0:5000", "--workers", "4", "--timeout", "120", "app:app"]

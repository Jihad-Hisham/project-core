# منصة حصن - Backend Dockerfile
# Hisn Platform Backend Dockerfile

# استخدام OpenJDK 17 كصورة أساسية
FROM openjdk:17-jdk-slim

# تعيين متغيرات البيئة
ENV JAVA_OPTS="-Xmx1024m -Xms512m -XX:+UseG1GC"
ENV SPRING_PROFILES_ACTIVE=docker
ENV TZ=Asia/Riyadh

# إنشاء مستخدم غير root للأمان
RUN groupadd -r hisn && useradd -r -g hisn hisn

# إنشاء مجلد العمل
WORKDIR /app

# نسخ ملف pom.xml أولاً للاستفادة من Docker cache
COPY pom.xml .

# نسخ ملفات المصدر
COPY src ./src

# تثبيت Maven وتجميع التطبيق
RUN apt-get update && \
    apt-get install -y maven && \
    mvn clean package -DskipTests && \
    apt-get clean && \
    rm -rf /var/lib/apt/lists/* /tmp/* /var/tmp/*

# نسخ ملف JAR المجمع
RUN cp target/*.jar app.jar && \
    chown hisn:hisn app.jar

# تغيير المالك للمجلد
RUN chown -R hisn:hisn /app

# التبديل إلى المستخدم غير root
USER hisn

# فتح المنفذ
EXPOSE 8080

# إضافة health check
HEALTHCHECK --interval=30s --timeout=3s --start-period=60s --retries=3 \
    CMD curl -f http://localhost:8080/api/health || exit 1

# تشغيل التطبيق
ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]

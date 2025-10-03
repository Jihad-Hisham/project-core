# Dockerfile لمنصة حصن
FROM openjdk:17-jdk-slim

# تعيين متغيرات البيئة
ENV JAVA_OPTS="-Xmx512m -Xms256m"
ENV SPRING_PROFILES_ACTIVE=docker

# إنشاء مجلد العمل
WORKDIR /app

# نسخ ملف pom.xml
COPY pom.xml .

# نسخ ملفات المصدر
COPY src ./src

# تثبيت Maven وتجميع التطبيق
RUN apt-get update && \
    apt-get install -y maven && \
    mvn clean package -DskipTests && \
    apt-get clean && \
    rm -rf /var/lib/apt/lists/*

# نسخ ملف JAR المجمع
RUN cp target/*.jar app.jar

# فتح المنفذ
EXPOSE 8080

# تشغيل التطبيق
ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]

-- منصة حصن - تهيئة قاعدة البيانات PostgreSQL
-- Hisn Platform PostgreSQL Database Initialization

-- إنشاء قاعدة البيانات إذا لم تكن موجودة
SELECT 'CREATE DATABASE hisn_platform'
WHERE NOT EXISTS (SELECT FROM pg_database WHERE datname = 'hisn_platform')\gexec

-- الاتصال بقاعدة البيانات
\c hisn_platform;

-- إنشاء امتداد UUID
CREATE EXTENSION IF NOT EXISTS "uuid-ossp";

-- إنشاء المستخدمين
DO $$
BEGIN
    IF NOT EXISTS (SELECT FROM pg_catalog.pg_roles WHERE rolname = 'hisn_app') THEN
        CREATE USER hisn_app WITH PASSWORD 'hisn_app_password';
    END IF;
END
$$;

-- منح الصلاحيات
GRANT CONNECT ON DATABASE hisn_platform TO hisn_app;
GRANT USAGE ON SCHEMA public TO hisn_app;
GRANT CREATE ON SCHEMA public TO hisn_app;

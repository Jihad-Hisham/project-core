# منصة حصن - Makefile
# Hisn Platform Makefile

.PHONY: help build push deploy clean test lint

# المتغيرات
DOCKER_REGISTRY ?= hisn-platform
VERSION ?= 1.0.0
NAMESPACE ?= hisn-platform

# الألوان
GREEN = \033[0;32m
YELLOW = \033[1;33m
RED = \033[0;31m
NC = \033[0m # No Color

help: ## عرض المساعدة
	@echo "منصة حصن - أوامر البناء والنشر"
	@echo "=================================="
	@echo ""
	@echo "الأوامر المتاحة:"
	@awk 'BEGIN {FS = ":.*?## "} /^[a-zA-Z_-]+:.*?## / {printf "  $(GREEN)%-15s$(NC) %s\n", $$1, $$2}' $(MAKEFILE_LIST)

build: ## بناء جميع الصور
	@echo "$(YELLOW)بناء صور Docker...$(NC)"
	docker build -f docker/backend/Dockerfile -t $(DOCKER_REGISTRY)/backend:$(VERSION) .
	docker build -f docker/frontend/Dockerfile -t $(DOCKER_REGISTRY)/frontend:$(VERSION) ./frontend
	docker build -f docker/database/Dockerfile -t $(DOCKER_REGISTRY)/database:$(VERSION) ./database
	@echo "$(GREEN)تم بناء الصور بنجاح$(NC)"

build-backend: ## بناء صورة Backend
	@echo "$(YELLOW)بناء صورة Backend...$(NC)"
	docker build -f docker/backend/Dockerfile -t $(DOCKER_REGISTRY)/backend:$(VERSION) .
	@echo "$(GREEN)تم بناء صورة Backend بنجاح$(NC)"

build-frontend: ## بناء صورة Frontend
	@echo "$(YELLOW)بناء صورة Frontend...$(NC)"
	docker build -f docker/frontend/Dockerfile -t $(DOCKER_REGISTRY)/frontend:$(VERSION) ./frontend
	@echo "$(GREEN)تم بناء صورة Frontend بنجاح$(NC)"

build-database: ## بناء صورة Database
	@echo "$(YELLOW)بناء صورة Database...$(NC)"
	docker build -f docker/database/Dockerfile -t $(DOCKER_REGISTRY)/database:$(VERSION) ./database
	@echo "$(GREEN)تم بناء صورة Database بنجاح$(NC)"

push: ## رفع الصور إلى Registry
	@echo "$(YELLOW)رفع الصور إلى Registry...$(NC)"
	docker push $(DOCKER_REGISTRY)/backend:$(VERSION)
	docker push $(DOCKER_REGISTRY)/frontend:$(VERSION)
	docker push $(DOCKER_REGISTRY)/database:$(VERSION)
	@echo "$(GREEN)تم رفع الصور بنجاح$(NC)"

deploy: ## نشر التطبيق باستخدام kubectl
	@echo "$(YELLOW)نشر التطبيق...$(NC)"
	./scripts/deploy.sh deploy
	@echo "$(GREEN)تم النشر بنجاح$(NC)"

deploy-helm: ## نشر التطبيق باستخدام Helm
	@echo "$(YELLOW)نشر التطبيق باستخدام Helm...$(NC)"
	./scripts/deploy.sh deploy-helm
	@echo "$(GREEN)تم النشر بنجاح$(NC)"

deploy-docker: ## نشر التطبيق باستخدام Docker Compose
	@echo "$(YELLOW)نشر التطبيق باستخدام Docker Compose...$(NC)"
	docker-compose up -d
	@echo "$(GREEN)تم النشر بنجاح$(NC)"

deploy-prod: ## نشر التطبيق للإنتاج
	@echo "$(YELLOW)نشر التطبيق للإنتاج...$(NC)"
	docker-compose -f docker-compose.prod.yml up -d
	@echo "$(GREEN)تم النشر للإنتاج بنجاح$(NC)"

status: ## عرض حالة الخدمات
	@echo "$(YELLOW)عرض حالة الخدمات...$(NC)"
	./scripts/deploy.sh status

logs: ## عرض سجلات الخدمات
	@echo "$(YELLOW)عرض سجلات الخدمات...$(NC)"
	kubectl logs -f deployment/hisn-backend -n $(NAMESPACE)

logs-frontend: ## عرض سجلات Frontend
	@echo "$(YELLOW)عرض سجلات Frontend...$(NC)"
	kubectl logs -f deployment/hisn-frontend -n $(NAMESPACE)

logs-database: ## عرض سجلات Database
	@echo "$(YELLOW)عرض سجلات Database...$(NC)"
	kubectl logs -f deployment/hisn-database -n $(NAMESPACE)

clean: ## تنظيف الموارد
	@echo "$(YELLOW)تنظيف الموارد...$(NC)"
	./scripts/deploy.sh delete
	docker-compose down
	docker-compose -f docker-compose.prod.yml down
	@echo "$(GREEN)تم التنظيف بنجاح$(NC)"

clean-helm: ## تنظيف Helm Charts
	@echo "$(YELLOW)تنظيف Helm Charts...$(NC)"
	./scripts/deploy.sh delete-helm
	@echo "$(GREEN)تم تنظيف Helm Charts بنجاح$(NC)"

test: ## تشغيل الاختبارات
	@echo "$(YELLOW)تشغيل الاختبارات...$(NC)"
	mvn test
	@echo "$(GREEN)تم تشغيل الاختبارات بنجاح$(NC)"

lint: ## فحص الكود
	@echo "$(YELLOW)فحص الكود...$(NC)"
	mvn checkstyle:check
	mvn spotbugs:check
	@echo "$(GREEN)تم فحص الكود بنجاح$(NC)"

format: ## تنسيق الكود
	@echo "$(YELLOW)تنسيق الكود...$(NC)"
	mvn spotless:apply
	@echo "$(GREEN)تم تنسيق الكود بنجاح$(NC)"

install: ## تثبيت التبعيات
	@echo "$(YELLOW)تثبيت التبعيات...$(NC)"
	mvn clean install
	@echo "$(GREEN)تم تثبيت التبعيات بنجاح$(NC)"

package: ## تجميع التطبيق
	@echo "$(YELLOW)تجميع التطبيق...$(NC)"
	mvn clean package -DskipTests
	@echo "$(GREEN)تم تجميع التطبيق بنجاح$(NC)"

run: ## تشغيل التطبيق محلياً
	@echo "$(YELLOW)تشغيل التطبيق محلياً...$(NC)"
	mvn spring-boot:run
	@echo "$(GREEN)تم تشغيل التطبيق بنجاح$(NC)"

dev: ## تشغيل التطبيق في وضع التطوير
	@echo "$(YELLOW)تشغيل التطبيق في وضع التطوير...$(NC)"
	docker-compose up -d hisn-database hisn-redis
	mvn spring-boot:run -Dspring-boot.run.profiles=dev
	@echo "$(GREEN)تم تشغيل التطبيق في وضع التطوير$(NC)"

backup: ## إنشاء نسخة احتياطية
	@echo "$(YELLOW)إنشاء نسخة احتياطية...$(NC)"
	kubectl exec deployment/hisn-database -n $(NAMESPACE) -- pg_dump -U hisn_admin hisn_platform > backup-$(shell date +%Y%m%d-%H%M%S).sql
	@echo "$(GREEN)تم إنشاء النسخة الاحتياطية بنجاح$(NC)"

restore: ## استعادة النسخة الاحتياطية
	@echo "$(YELLOW)استعادة النسخة الاحتياطية...$(NC)"
	@read -p "أدخل اسم ملف النسخة الاحتياطية: " file; \
	kubectl exec -i deployment/hisn-database -n $(NAMESPACE) -- psql -U hisn_admin hisn_platform < $$file
	@echo "$(GREEN)تم استعادة النسخة الاحتياطية بنجاح$(NC)"

scale-backend: ## توسيع Backend
	@echo "$(YELLOW)توسيع Backend...$(NC)"
	@read -p "أدخل عدد النسخ المطلوبة: " replicas; \
	kubectl scale deployment hisn-backend --replicas=$$replicas -n $(NAMESPACE)
	@echo "$(GREEN)تم توسيع Backend بنجاح$(NC)"

scale-frontend: ## توسيع Frontend
	@echo "$(YELLOW)توسيع Frontend...$(NC)"
	@read -p "أدخل عدد النسخ المطلوبة: " replicas; \
	kubectl scale deployment hisn-frontend --replicas=$$replicas -n $(NAMESPACE)
	@echo "$(GREEN)تم توسيع Frontend بنجاح$(NC)"

update-backend: ## تحديث Backend
	@echo "$(YELLOW)تحديث Backend...$(NC)"
	@read -p "أدخل إصدار الصورة الجديد: " version; \
	kubectl set image deployment/hisn-backend backend=$(DOCKER_REGISTRY)/backend:$$version -n $(NAMESPACE)
	@echo "$(GREEN)تم تحديث Backend بنجاح$(NC)"

update-frontend: ## تحديث Frontend
	@echo "$(YELLOW)تحديث Frontend...$(NC)"
	@read -p "أدخل إصدار الصورة الجديد: " version; \
	kubectl set image deployment/hisn-frontend frontend=$(DOCKER_REGISTRY)/frontend:$$version -n $(NAMESPACE)
	@echo "$(GREEN)تم تحديث Frontend بنجاح$(NC)"

restart-backend: ## إعادة تشغيل Backend
	@echo "$(YELLOW)إعادة تشغيل Backend...$(NC)"
	kubectl rollout restart deployment/hisn-backend -n $(NAMESPACE)
	@echo "$(GREEN)تم إعادة تشغيل Backend بنجاح$(NC)"

restart-frontend: ## إعادة تشغيل Frontend
	@echo "$(YELLOW)إعادة تشغيل Frontend...$(NC)"
	kubectl rollout restart deployment/hisn-frontend -n $(NAMESPACE)
	@echo "$(GREEN)تم إعادة تشغيل Frontend بنجاح$(NC)"

port-forward: ## توجيه المنافذ
	@echo "$(YELLOW)توجيه المنافذ...$(NC)"
	@echo "Backend: http://localhost:8080"
	@echo "Frontend: http://localhost:3000"
	@echo "Database: localhost:5432"
	kubectl port-forward service/hisn-backend 8080:8080 -n $(NAMESPACE) &
	kubectl port-forward service/hisn-frontend 3000:80 -n $(NAMESPACE) &
	kubectl port-forward service/hisn-database 5432:5432 -n $(NAMESPACE) &
	@echo "$(GREEN)تم توجيه المنافذ بنجاح$(NC)"

health: ## فحص صحة التطبيق
	@echo "$(YELLOW)فحص صحة التطبيق...$(NC)"
	@echo "Backend Health:"
	@curl -s http://localhost:8080/api/health || echo "Backend غير متاح"
	@echo ""
	@echo "Frontend Health:"
	@curl -s http://localhost:3000/health || echo "Frontend غير متاح"
	@echo ""
	@echo "Database Health:"
	@kubectl exec deployment/hisn-database -n $(NAMESPACE) -- pg_isready -U hisn_admin -d hisn_platform || echo "Database غير متاح"
	@echo "$(GREEN)تم فحص صحة التطبيق$(NC)"

monitor: ## مراقبة الموارد
	@echo "$(YELLOW)مراقبة الموارد...$(NC)"
	watch -n 5 'kubectl top pods -n $(NAMESPACE) && echo "" && kubectl get pods -n $(NAMESPACE)'

# الأوامر الافتراضية
.DEFAULT_GOAL := help

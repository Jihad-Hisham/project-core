#!/bin/bash

# منصة حصن - سكريبت النشر
# Hisn Platform Deployment Script

set -e

# الألوان للطباعة
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

# دالة الطباعة الملونة
print_status() {
    echo -e "${BLUE}[INFO]${NC} $1"
}

print_success() {
    echo -e "${GREEN}[SUCCESS]${NC} $1"
}

print_warning() {
    echo -e "${YELLOW}[WARNING]${NC} $1"
}

print_error() {
    echo -e "${RED}[ERROR]${NC} $1"
}

# دالة التحقق من وجود kubectl
check_kubectl() {
    if ! command -v kubectl &> /dev/null; then
        print_error "kubectl غير مثبت. يرجى تثبيت kubectl أولاً."
        exit 1
    fi
    print_success "kubectl متوفر"
}

# دالة التحقق من وجود helm
check_helm() {
    if ! command -v helm &> /dev/null; then
        print_error "Helm غير مثبت. يرجى تثبيت Helm أولاً."
        exit 1
    fi
    print_success "Helm متوفر"
}

# دالة إنشاء Namespace
create_namespace() {
    print_status "إنشاء Namespace..."
    kubectl apply -f k8s/namespace.yaml
    print_success "تم إنشاء Namespace بنجاح"
}

# دالة تطبيق ConfigMaps و Secrets
apply_configs() {
    print_status "تطبيق ConfigMaps و Secrets..."
    kubectl apply -f k8s/configmap.yaml
    kubectl apply -f k8s/secret.yaml
    print_success "تم تطبيق ConfigMaps و Secrets بنجاح"
}

# دالة نشر قاعدة البيانات
deploy_database() {
    print_status "نشر قاعدة البيانات..."
    kubectl apply -f k8s/database-deployment.yaml
    print_success "تم نشر قاعدة البيانات بنجاح"
}

# دالة نشر Redis
deploy_redis() {
    print_status "نشر Redis..."
    kubectl apply -f k8s/redis-deployment.yaml
    print_success "تم نشر Redis بنجاح"
}

# دالة نشر Backend
deploy_backend() {
    print_status "نشر Backend..."
    kubectl apply -f k8s/backend-deployment.yaml
    print_success "تم نشر Backend بنجاح"
}

# دالة نشر Frontend
deploy_frontend() {
    print_status "نشر Frontend..."
    kubectl apply -f k8s/frontend-deployment.yaml
    print_success "تم نشر Frontend بنجاح"
}

# دالة تطبيق Ingress
apply_ingress() {
    print_status "تطبيق Ingress..."
    kubectl apply -f k8s/ingress.yaml
    print_success "تم تطبيق Ingress بنجاح"
}

# دالة تطبيق ServiceAccount
apply_serviceaccount() {
    print_status "تطبيق ServiceAccount..."
    kubectl apply -f k8s/serviceaccount.yaml
    print_success "تم تطبيق ServiceAccount بنجاح"
}

# دالة التحقق من حالة النشر
check_deployment_status() {
    print_status "التحقق من حالة النشر..."
    
    # انتظار قاعدة البيانات
    print_status "انتظار قاعدة البيانات..."
    kubectl wait --for=condition=available --timeout=300s deployment/hisn-database -n hisn-platform
    
    # انتظار Redis
    print_status "انتظار Redis..."
    kubectl wait --for=condition=available --timeout=300s deployment/hisn-redis -n hisn-platform
    
    # انتظار Backend
    print_status "انتظار Backend..."
    kubectl wait --for=condition=available --timeout=300s deployment/hisn-backend -n hisn-platform
    
    # انتظار Frontend
    print_status "انتظار Frontend..."
    kubectl wait --for=condition=available --timeout=300s deployment/hisn-frontend -n hisn-platform
    
    print_success "تم نشر جميع الخدمات بنجاح"
}

# دالة عرض حالة الخدمات
show_status() {
    print_status "حالة الخدمات:"
    kubectl get pods -n hisn-platform
    echo ""
    print_status "الخدمات:"
    kubectl get services -n hisn-platform
    echo ""
    print_status "Ingress:"
    kubectl get ingress -n hisn-platform
}

# دالة النشر الكامل
deploy_all() {
    print_status "بدء النشر الكامل لمنصة حصن..."
    
    check_kubectl
    create_namespace
    apply_configs
    apply_serviceaccount
    deploy_database
    deploy_redis
    deploy_backend
    deploy_frontend
    apply_ingress
    check_deployment_status
    show_status
    
    print_success "تم النشر الكامل بنجاح!"
    print_status "يمكنك الوصول للتطبيق عبر:"
    print_status "- Frontend: http://app.hisn-platform.local"
    print_status "- API: http://api.hisn-platform.local"
    print_status "- Main: http://hisn-platform.local"
}

# دالة النشر باستخدام Helm
deploy_with_helm() {
    print_status "النشر باستخدام Helm..."
    
    check_helm
    
    # إضافة Helm repository
    helm repo add bitnami https://charts.bitnami.com/bitnami
    helm repo update
    
    # نشر قاعدة البيانات
    print_status "نشر قاعدة البيانات باستخدام Helm..."
    helm upgrade --install hisn-database bitnami/postgresql \
        --namespace hisn-platform \
        --create-namespace \
        --set auth.postgresPassword=hisn_admin_password \
        --set auth.username=hisn_app \
        --set auth.password=hisn_app_password \
        --set auth.database=hisn_platform \
        --set primary.persistence.size=20Gi
    
    # نشر Redis
    print_status "نشر Redis باستخدام Helm..."
    helm upgrade --install hisn-redis bitnami/redis \
        --namespace hisn-platform \
        --set auth.enabled=false \
        --set master.persistence.size=1Gi
    
    # نشر Backend
    print_status "نشر Backend باستخدام Helm..."
    helm upgrade --install hisn-backend ./helm/hisn-backend \
        --namespace hisn-platform \
        --set database.host=hisn-database-postgresql \
        --set database.password=hisn_app_password \
        --set redis.host=hisn-redis-master
    
    # نشر Frontend
    print_status "نشر Frontend باستخدام Helm..."
    helm upgrade --install hisn-frontend ./helm/hisn-frontend \
        --namespace hisn-platform \
        --set env.REACT_APP_API_URL=http://hisn-backend:8080/api
    
    print_success "تم النشر باستخدام Helm بنجاح!"
}

# دالة حذف النشر
delete_deployment() {
    print_warning "حذف النشر..."
    
    # حذف باستخدام kubectl
    kubectl delete -f k8s/ingress.yaml --ignore-not-found=true
    kubectl delete -f k8s/frontend-deployment.yaml --ignore-not-found=true
    kubectl delete -f k8s/backend-deployment.yaml --ignore-not-found=true
    kubectl delete -f k8s/redis-deployment.yaml --ignore-not-found=true
    kubectl delete -f k8s/database-deployment.yaml --ignore-not-found=true
    kubectl delete -f k8s/serviceaccount.yaml --ignore-not-found=true
    kubectl delete -f k8s/secret.yaml --ignore-not-found=true
    kubectl delete -f k8s/configmap.yaml --ignore-not-found=true
    kubectl delete -f k8s/namespace.yaml --ignore-not-found=true
    
    print_success "تم حذف النشر بنجاح"
}

# دالة حذف النشر باستخدام Helm
delete_helm_deployment() {
    print_warning "حذف النشر باستخدام Helm..."
    
    helm uninstall hisn-frontend -n hisn-platform --ignore-not-found
    helm uninstall hisn-backend -n hisn-platform --ignore-not-found
    helm uninstall hisn-redis -n hisn-platform --ignore-not-found
    helm uninstall hisn-database -n hisn-platform --ignore-not-found
    
    kubectl delete namespace hisn-platform --ignore-not-found=true
    
    print_success "تم حذف النشر باستخدام Helm بنجاح"
}

# دالة المساعدة
show_help() {
    echo "منصة حصن - سكريبت النشر"
    echo "استخدام: $0 [OPTION]"
    echo ""
    echo "الخيارات:"
    echo "  deploy          نشر التطبيق باستخدام kubectl"
    echo "  deploy-helm     نشر التطبيق باستخدام Helm"
    echo "  status          عرض حالة الخدمات"
    echo "  delete          حذف النشر"
    echo "  delete-helm     حذف النشر باستخدام Helm"
    echo "  help            عرض هذه المساعدة"
    echo ""
    echo "أمثلة:"
    echo "  $0 deploy"
    echo "  $0 deploy-helm"
    echo "  $0 status"
    echo "  $0 delete"
}

# المعالجة الرئيسية
case "${1:-help}" in
    deploy)
        deploy_all
        ;;
    deploy-helm)
        deploy_with_helm
        ;;
    status)
        show_status
        ;;
    delete)
        delete_deployment
        ;;
    delete-helm)
        delete_helm_deployment
        ;;
    help|--help|-h)
        show_help
        ;;
    *)
        print_error "خيار غير صحيح: $1"
        show_help
        exit 1
        ;;
esac

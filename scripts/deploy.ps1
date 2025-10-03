# منصة حصن - سكريبت النشر PowerShell
# Hisn Platform Deployment PowerShell Script

param(
    [Parameter(Position=0)]
    [ValidateSet("deploy", "deploy-helm", "status", "delete", "delete-helm", "help")]
    [string]$Action = "help"
)

# دالة الطباعة الملونة
function Write-Status {
    param([string]$Message)
    Write-Host "[INFO] $Message" -ForegroundColor Blue
}

function Write-Success {
    param([string]$Message)
    Write-Host "[SUCCESS] $Message" -ForegroundColor Green
}

function Write-Warning {
    param([string]$Message)
    Write-Host "[WARNING] $Message" -ForegroundColor Yellow
}

function Write-Error {
    param([string]$Message)
    Write-Host "[ERROR] $Message" -ForegroundColor Red
}

# دالة التحقق من وجود kubectl
function Test-Kubectl {
    try {
        kubectl version --client | Out-Null
        Write-Success "kubectl متوفر"
        return $true
    }
    catch {
        Write-Error "kubectl غير مثبت. يرجى تثبيت kubectl أولاً."
        return $false
    }
}

# دالة التحقق من وجود helm
function Test-Helm {
    try {
        helm version | Out-Null
        Write-Success "Helm متوفر"
        return $true
    }
    catch {
        Write-Error "Helm غير مثبت. يرجى تثبيت Helm أولاً."
        return $false
    }
}

# دالة إنشاء Namespace
function New-Namespace {
    Write-Status "إنشاء Namespace..."
    kubectl apply -f k8s/namespace.yaml
    Write-Success "تم إنشاء Namespace بنجاح"
}

# دالة تطبيق ConfigMaps و Secrets
function Apply-Configs {
    Write-Status "تطبيق ConfigMaps و Secrets..."
    kubectl apply -f k8s/configmap.yaml
    kubectl apply -f k8s/secret.yaml
    Write-Success "تم تطبيق ConfigMaps و Secrets بنجاح"
}

# دالة نشر قاعدة البيانات
function Deploy-Database {
    Write-Status "نشر قاعدة البيانات..."
    kubectl apply -f k8s/database-deployment.yaml
    Write-Success "تم نشر قاعدة البيانات بنجاح"
}

# دالة نشر Redis
function Deploy-Redis {
    Write-Status "نشر Redis..."
    kubectl apply -f k8s/redis-deployment.yaml
    Write-Success "تم نشر Redis بنجاح"
}

# دالة نشر Backend
function Deploy-Backend {
    Write-Status "نشر Backend..."
    kubectl apply -f k8s/backend-deployment.yaml
    Write-Success "تم نشر Backend بنجاح"
}

# دالة نشر Frontend
function Deploy-Frontend {
    Write-Status "نشر Frontend..."
    kubectl apply -f k8s/frontend-deployment.yaml
    Write-Success "تم نشر Frontend بنجاح"
}

# دالة تطبيق Ingress
function Apply-Ingress {
    Write-Status "تطبيق Ingress..."
    kubectl apply -f k8s/ingress.yaml
    Write-Success "تم تطبيق Ingress بنجاح"
}

# دالة تطبيق ServiceAccount
function Apply-ServiceAccount {
    Write-Status "تطبيق ServiceAccount..."
    kubectl apply -f k8s/serviceaccount.yaml
    Write-Success "تم تطبيق ServiceAccount بنجاح"
}

# دالة التحقق من حالة النشر
function Test-DeploymentStatus {
    Write-Status "التحقق من حالة النشر..."
    
    # انتظار قاعدة البيانات
    Write-Status "انتظار قاعدة البيانات..."
    kubectl wait --for=condition=available --timeout=300s deployment/hisn-database -n hisn-platform
    
    # انتظار Redis
    Write-Status "انتظار Redis..."
    kubectl wait --for=condition=available --timeout=300s deployment/hisn-redis -n hisn-platform
    
    # انتظار Backend
    Write-Status "انتظار Backend..."
    kubectl wait --for=condition=available --timeout=300s deployment/hisn-backend -n hisn-platform
    
    # انتظار Frontend
    Write-Status "انتظار Frontend..."
    kubectl wait --for=condition=available --timeout=300s deployment/hisn-frontend -n hisn-platform
    
    Write-Success "تم نشر جميع الخدمات بنجاح"
}

# دالة عرض حالة الخدمات
function Show-Status {
    Write-Status "حالة الخدمات:"
    kubectl get pods -n hisn-platform
    Write-Host ""
    Write-Status "الخدمات:"
    kubectl get services -n hisn-platform
    Write-Host ""
    Write-Status "Ingress:"
    kubectl get ingress -n hisn-platform
}

# دالة النشر الكامل
function Deploy-All {
    Write-Status "بدء النشر الكامل لمنصة حصن..."
    
    if (-not (Test-Kubectl)) { exit 1 }
    
    New-Namespace
    Apply-Configs
    Apply-ServiceAccount
    Deploy-Database
    Deploy-Redis
    Deploy-Backend
    Deploy-Frontend
    Apply-Ingress
    Test-DeploymentStatus
    Show-Status
    
    Write-Success "تم النشر الكامل بنجاح!"
    Write-Status "يمكنك الوصول للتطبيق عبر:"
    Write-Status "- Frontend: http://app.hisn-platform.local"
    Write-Status "- API: http://api.hisn-platform.local"
    Write-Status "- Main: http://hisn-platform.local"
}

# دالة النشر باستخدام Helm
function Deploy-WithHelm {
    Write-Status "النشر باستخدام Helm..."
    
    if (-not (Test-Helm)) { exit 1 }
    
    # إضافة Helm repository
    helm repo add bitnami https://charts.bitnami.com/bitnami
    helm repo update
    
    # نشر قاعدة البيانات
    Write-Status "نشر قاعدة البيانات باستخدام Helm..."
    helm upgrade --install hisn-database bitnami/postgresql `
        --namespace hisn-platform `
        --create-namespace `
        --set auth.postgresPassword=hisn_admin_password `
        --set auth.username=hisn_app `
        --set auth.password=hisn_app_password `
        --set auth.database=hisn_platform `
        --set primary.persistence.size=20Gi
    
    # نشر Redis
    Write-Status "نشر Redis باستخدام Helm..."
    helm upgrade --install hisn-redis bitnami/redis `
        --namespace hisn-platform `
        --set auth.enabled=false `
        --set master.persistence.size=1Gi
    
    # نشر Backend
    Write-Status "نشر Backend باستخدام Helm..."
    helm upgrade --install hisn-backend ./helm/hisn-backend `
        --namespace hisn-platform `
        --set database.host=hisn-database-postgresql `
        --set database.password=hisn_app_password `
        --set redis.host=hisn-redis-master
    
    # نشر Frontend
    Write-Status "نشر Frontend باستخدام Helm..."
    helm upgrade --install hisn-frontend ./helm/hisn-frontend `
        --namespace hisn-platform `
        --set env.REACT_APP_API_URL=http://hisn-backend:8080/api
    
    Write-Success "تم النشر باستخدام Helm بنجاح!"
}

# دالة حذف النشر
function Remove-Deployment {
    Write-Warning "حذف النشر..."
    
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
    
    Write-Success "تم حذف النشر بنجاح"
}

# دالة حذف النشر باستخدام Helm
function Remove-HelmDeployment {
    Write-Warning "حذف النشر باستخدام Helm..."
    
    helm uninstall hisn-frontend -n hisn-platform --ignore-not-found
    helm uninstall hisn-backend -n hisn-platform --ignore-not-found
    helm uninstall hisn-redis -n hisn-platform --ignore-not-found
    helm uninstall hisn-database -n hisn-platform --ignore-not-found
    
    kubectl delete namespace hisn-platform --ignore-not-found=true
    
    Write-Success "تم حذف النشر باستخدام Helm بنجاح"
}

# دالة المساعدة
function Show-Help {
    Write-Host "منصة حصن - سكريبت النشر PowerShell"
    Write-Host "استخدام: .\deploy.ps1 [Action]"
    Write-Host ""
    Write-Host "الخيارات:"
    Write-Host "  deploy          نشر التطبيق باستخدام kubectl"
    Write-Host "  deploy-helm     نشر التطبيق باستخدام Helm"
    Write-Host "  status          عرض حالة الخدمات"
    Write-Host "  delete          حذف النشر"
    Write-Host "  delete-helm     حذف النشر باستخدام Helm"
    Write-Host "  help            عرض هذه المساعدة"
    Write-Host ""
    Write-Host "أمثلة:"
    Write-Host "  .\deploy.ps1 deploy"
    Write-Host "  .\deploy.ps1 deploy-helm"
    Write-Host "  .\deploy.ps1 status"
    Write-Host "  .\deploy.ps1 delete"
}

# المعالجة الرئيسية
switch ($Action) {
    "deploy" {
        Deploy-All
    }
    "deploy-helm" {
        Deploy-WithHelm
    }
    "status" {
        Show-Status
    }
    "delete" {
        Remove-Deployment
    }
    "delete-helm" {
        Remove-HelmDeployment
    }
    "help" {
        Show-Help
    }
    default {
        Write-Error "خيار غير صحيح: $Action"
        Show-Help
        exit 1
    }
}

#!/usr/bin/env python3
"""
منصة حصن - نظام التوصية بالذكاء الاصطناعي
Hisn Platform - AI Recommendation System

هذا الملف يحتوي على نظام التوصية بالذكاء الاصطناعي لترشيح المختصين المناسبين
للمستخدمين بناءً على ملفهم الشخصي ونوع الخدمة المطلوبة.
"""

import pandas as pd
import numpy as np
from sklearn.feature_extraction.text import TfidfVectorizer
from sklearn.metrics.pairwise import cosine_similarity
from sklearn.preprocessing import StandardScaler
from sklearn.ensemble import RandomForestClassifier
from sklearn.model_selection import train_test_split
from sklearn.metrics import accuracy_score, classification_report
import joblib
import json
import os
from datetime import datetime, timedelta
from typing import List, Dict, Any, Optional
import logging

# إعداد السجلات
logging.basicConfig(level=logging.INFO)
logger = logging.getLogger(__name__)

class AIRecommendationEngine:
    """
    محرك التوصية بالذكاء الاصطناعي لمنصة حصن
    """
    
    def __init__(self, data_dir: str = "data"):
        """
        تهيئة محرك التوصية
        
        Args:
            data_dir: مجلد البيانات
        """
        self.data_dir = data_dir
        self.users_df = None
        self.experts_df = None
        self.bookings_df = None
        self.vectorizer = TfidfVectorizer(max_features=1000, stop_words='english')
        self.scaler = StandardScaler()
        self.model = RandomForestClassifier(n_estimators=100, random_state=42)
        self.is_trained = False
        
        # تحميل البيانات
        self.load_data()
    
    def load_data(self):
        """
        تحميل البيانات من ملفات CSV
        """
        try:
            # تحميل بيانات المستخدمين
            users_file = os.path.join(self.data_dir, "users.csv")
            if os.path.exists(users_file):
                self.users_df = pd.read_csv(users_file)
                logger.info(f"تم تحميل {len(self.users_df)} مستخدم")
            else:
                logger.warning("ملف المستخدمين غير موجود، سيتم إنشاء بيانات تجريبية")
                self.create_sample_users()
            
            # تحميل بيانات المختصين
            experts_file = os.path.join(self.data_dir, "experts.csv")
            if os.path.exists(experts_file):
                self.experts_df = pd.read_csv(experts_file)
                logger.info(f"تم تحميل {len(self.experts_df)} مختص")
            else:
                logger.warning("ملف المختصين غير موجود، سيتم إنشاء بيانات تجريبية")
                self.create_sample_experts()
            
            # تحميل بيانات الحجوزات
            bookings_file = os.path.join(self.data_dir, "bookings.csv")
            if os.path.exists(bookings_file):
                self.bookings_df = pd.read_csv(bookings_file)
                logger.info(f"تم تحميل {len(self.bookings_df)} حجز")
            else:
                logger.warning("ملف الحجوزات غير موجود، سيتم إنشاء بيانات تجريبية")
                self.create_sample_bookings()
                
        except Exception as e:
            logger.error(f"خطأ في تحميل البيانات: {e}")
            self.create_sample_data()
    
    def create_sample_users(self):
        """
        إنشاء بيانات تجريبية للمستخدمين
        """
        users_data = [
            {
                "id": 1,
                "name": "فاطمة أحمد",
                "age": 25,
                "gender": "female",
                "location": "الرياض",
                "interests": "الطب النفسي, العلاج المعرفي السلوكي",
                "previous_issues": "قلق, اكتئاب",
                "preferred_gender": "female",
                "preferred_language": "arabic",
                "budget_range": "medium"
            },
            {
                "id": 2,
                "name": "محمد علي",
                "age": 30,
                "gender": "male",
                "location": "جدة",
                "interests": "الاستشارة القانونية, الدعم النفسي",
                "previous_issues": "ضغط العمل, مشاكل عائلية",
                "preferred_gender": "any",
                "preferred_language": "arabic",
                "budget_range": "high"
            },
            {
                "id": 3,
                "name": "نورا السعيد",
                "age": 22,
                "gender": "female",
                "location": "الدمام",
                "interests": "الدفاع عن النفس, الصحة النفسية",
                "previous_issues": "صدمة, قلق",
                "preferred_gender": "female",
                "preferred_language": "arabic",
                "budget_range": "low"
            }
        ]
        
        self.users_df = pd.DataFrame(users_data)
        self.save_data(self.users_df, "users.csv")
    
    def create_sample_experts(self):
        """
        إنشاء بيانات تجريبية للمختصين
        """
        experts_data = [
            {
                "id": 1,
                "name": "د. سارة محمد",
                "specialization": "الطب النفسي",
                "subspecialization": "العلاج المعرفي السلوكي",
                "gender": "female",
                "experience_years": 8,
                "rating": 4.8,
                "location": "الرياض",
                "languages": "arabic,english",
                "price_per_hour": 300,
                "availability": "high",
                "description": "متخصصة في علاج القلق والاكتئاب باستخدام العلاج المعرفي السلوكي",
                "certifications": "دكتوراه في الطب النفسي, شهادة العلاج المعرفي السلوكي"
            },
            {
                "id": 2,
                "name": "د. أحمد حسن",
                "specialization": "الاستشارة القانونية",
                "subspecialization": "قانون الأسرة",
                "gender": "male",
                "experience_years": 12,
                "rating": 4.9,
                "location": "جدة",
                "languages": "arabic",
                "price_per_hour": 400,
                "availability": "medium",
                "description": "محامي متخصص في قضايا الأسرة والطلاق",
                "certifications": "ماجستير في القانون, شهادة المحاماة"
            },
            {
                "id": 3,
                "name": "أ. مريم العتيبي",
                "specialization": "الدفاع عن النفس",
                "subspecialization": "الدفاع الشخصي للنساء",
                "gender": "female",
                "experience_years": 5,
                "rating": 4.7,
                "location": "الدمام",
                "languages": "arabic",
                "price_per_hour": 200,
                "availability": "high",
                "description": "مدربة دفاع عن النفس متخصصة في تدريب النساء",
                "certifications": "شهادة تدريب الدفاع عن النفس, شهادة الإسعافات الأولية"
            },
            {
                "id": 4,
                "name": "د. نورا الخالدي",
                "specialization": "أطباء نساء",
                "subspecialization": "الصحة النفسية للمرأة",
                "gender": "female",
                "experience_years": 10,
                "rating": 4.9,
                "location": "الرياض",
                "languages": "arabic,english",
                "price_per_hour": 350,
                "availability": "medium",
                "description": "طبيبة نساء متخصصة في الصحة النفسية للمرأة",
                "certifications": "دكتوراه في الطب, تخصص أمراض النساء والولادة"
            }
        ]
        
        self.experts_df = pd.DataFrame(experts_data)
        self.save_data(self.experts_df, "experts.csv")
    
    def create_sample_bookings(self):
        """
        إنشاء بيانات تجريبية للحجوزات
        """
        bookings_data = [
            {
                "id": 1,
                "user_id": 1,
                "expert_id": 1,
                "service_type": "psychological",
                "rating": 5,
                "feedback": "جلسة ممتازة، ساعدتني كثيراً",
                "booking_date": "2024-01-15"
            },
            {
                "id": 2,
                "user_id": 2,
                "expert_id": 2,
                "service_type": "legal",
                "rating": 4,
                "feedback": "استشارة قانونية مفيدة",
                "booking_date": "2024-01-20"
            },
            {
                "id": 3,
                "user_id": 3,
                "expert_id": 3,
                "service_type": "defense",
                "rating": 5,
                "feedback": "تدريب ممتاز في الدفاع عن النفس",
                "booking_date": "2024-01-25"
            }
        ]
        
        self.bookings_df = pd.DataFrame(bookings_data)
        self.save_data(self.bookings_df, "bookings.csv")
    
    def create_sample_data(self):
        """
        إنشاء جميع البيانات التجريبية
        """
        self.create_sample_users()
        self.create_sample_experts()
        self.create_sample_bookings()
    
    def save_data(self, df: pd.DataFrame, filename: str):
        """
        حفظ البيانات في ملف CSV
        
        Args:
            df: DataFrame للحفظ
            filename: اسم الملف
        """
        try:
            os.makedirs(self.data_dir, exist_ok=True)
            filepath = os.path.join(self.data_dir, filename)
            df.to_csv(filepath, index=False, encoding='utf-8')
            logger.info(f"تم حفظ البيانات في {filepath}")
        except Exception as e:
            logger.error(f"خطأ في حفظ البيانات: {e}")
    
    def prepare_features(self):
        """
        إعداد الميزات للتدريب
        """
        try:
            # دمج بيانات المستخدمين والمختصين والحجوزات
            merged_data = []
            
            for _, booking in self.bookings_df.iterrows():
                user = self.users_df[self.users_df['id'] == booking['user_id']].iloc[0]
                expert = self.experts_df[self.experts_df['id'] == booking['expert_id']].iloc[0]
                
                # إنشاء ميزات
                features = {
                    'user_age': user['age'],
                    'user_gender': 1 if user['gender'] == 'female' else 0,
                    'expert_gender': 1 if expert['gender'] == 'female' else 0,
                    'expert_experience': expert['experience_years'],
                    'expert_rating': expert['rating'],
                    'expert_price': expert['price_per_hour'],
                    'gender_match': 1 if user['gender'] == expert['gender'] else 0,
                    'age_difference': abs(user['age'] - 30),  # فرق العمر عن المتوسط
                    'rating_match': 1 if expert['rating'] >= 4.5 else 0,
                    'price_affordable': 1 if expert['price_per_hour'] <= 300 else 0,
                    'service_type': booking['service_type'],
                    'rating': booking['rating']
                }
                
                merged_data.append(features)
            
            return pd.DataFrame(merged_data)
            
        except Exception as e:
            logger.error(f"خطأ في إعداد الميزات: {e}")
            return pd.DataFrame()
    
    def train_model(self):
        """
        تدريب نموذج التوصية
        """
        try:
            # إعداد الميزات
            features_df = self.prepare_features()
            
            if features_df.empty:
                logger.error("لا توجد بيانات للتدريب")
                return False
            
            # فصل الميزات والهدف
            X = features_df.drop(['rating'], axis=1)
            y = features_df['rating']
            
            # تقسيم البيانات
            X_train, X_test, y_train, y_test = train_test_split(
                X, y, test_size=0.2, random_state=42
            )
            
            # تدريب النموذج
            self.model.fit(X_train, y_train)
            
            # تقييم النموذج
            y_pred = self.model.predict(X_test)
            accuracy = accuracy_score(y_test, y_pred)
            
            logger.info(f"دقة النموذج: {accuracy:.2f}")
            
            # حفظ النموذج
            model_path = os.path.join(self.data_dir, "recommendation_model.pkl")
            joblib.dump(self.model, model_path)
            
            self.is_trained = True
            return True
            
        except Exception as e:
            logger.error(f"خطأ في تدريب النموذج: {e}")
            return False
    
    def get_recommendations(self, user_profile: Dict[str, Any], service_type: str, 
                          num_recommendations: int = 5) -> List[Dict[str, Any]]:
        """
        الحصول على توصيات للمستخدم
        
        Args:
            user_profile: ملف المستخدم الشخصي
            service_type: نوع الخدمة المطلوبة
            num_recommendations: عدد التوصيات المطلوبة
            
        Returns:
            قائمة بالتوصيات
        """
        try:
            if not self.is_trained:
                logger.warning("النموذج غير مدرب، سيتم تدريبه الآن")
                if not self.train_model():
                    return []
            
            recommendations = []
            
            # فلترة المختصين حسب نوع الخدمة
            service_experts = self.experts_df[
                self.experts_df['specialization'].str.contains(service_type, case=False, na=False)
            ]
            
            if service_experts.empty:
                logger.warning(f"لا توجد مختصين لنوع الخدمة: {service_type}")
                return []
            
            # حساب نقاط التوصية لكل مختص
            for _, expert in service_experts.iterrows():
                score = self.calculate_recommendation_score(user_profile, expert, service_type)
                
                recommendation = {
                    'expert_id': expert['id'],
                    'expert_name': expert['name'],
                    'specialization': expert['specialization'],
                    'subspecialization': expert['subspecialization'],
                    'rating': expert['rating'],
                    'experience_years': expert['experience_years'],
                    'price_per_hour': expert['price_per_hour'],
                    'location': expert['location'],
                    'description': expert['description'],
                    'score': score,
                    'match_reasons': self.get_match_reasons(user_profile, expert)
                }
                
                recommendations.append(recommendation)
            
            # ترتيب التوصيات حسب النقاط
            recommendations.sort(key=lambda x: x['score'], reverse=True)
            
            return recommendations[:num_recommendations]
            
        except Exception as e:
            logger.error(f"خطأ في الحصول على التوصيات: {e}")
            return []
    
    def calculate_recommendation_score(self, user_profile: Dict[str, Any], 
                                    expert: pd.Series, service_type: str) -> float:
        """
        حساب نقاط التوصية للمختص
        
        Args:
            user_profile: ملف المستخدم
            expert: بيانات المختص
            service_type: نوع الخدمة
            
        Returns:
            نقاط التوصية
        """
        try:
            score = 0.0
            
            # نقاط التقييم
            score += expert['rating'] * 20  # 0-100
            
            # نقاط الخبرة
            score += min(expert['experience_years'] * 2, 20)  # 0-20
            
            # نقاط التوافق الجنسي
            if user_profile.get('preferred_gender') == 'any' or \
               user_profile.get('preferred_gender') == expert['gender']:
                score += 15
            
            # نقاط التوافق اللغوي
            if user_profile.get('preferred_language') in expert['languages']:
                score += 10
            
            # نقاط التوافق المالي
            user_budget = user_profile.get('budget_range', 'medium')
            if user_budget == 'low' and expert['price_per_hour'] <= 200:
                score += 15
            elif user_budget == 'medium' and expert['price_per_hour'] <= 350:
                score += 15
            elif user_budget == 'high':
                score += 15
            
            # نقاط التوفر
            if expert['availability'] == 'high':
                score += 10
            elif expert['availability'] == 'medium':
                score += 5
            
            # نقاط التخصص
            if service_type in expert['specialization'].lower():
                score += 20
            
            # نقاط الموقع (إذا كان متاح)
            if user_profile.get('location') == expert['location']:
                score += 5
            
            return min(score, 100.0)  # الحد الأقصى 100
            
        except Exception as e:
            logger.error(f"خطأ في حساب نقاط التوصية: {e}")
            return 0.0
    
    def get_match_reasons(self, user_profile: Dict[str, Any], expert: pd.Series) -> List[str]:
        """
        الحصول على أسباب التطابق
        
        Args:
            user_profile: ملف المستخدم
            expert: بيانات المختص
            
        Returns:
            قائمة بأسباب التطابق
        """
        reasons = []
        
        try:
            # سبب التقييم العالي
            if expert['rating'] >= 4.5:
                reasons.append("تقييم عالي من المستخدمين")
            
            # سبب الخبرة
            if expert['experience_years'] >= 5:
                reasons.append(f"خبرة {expert['experience_years']} سنوات")
            
            # سبب التوافق الجنسي
            if user_profile.get('preferred_gender') == expert['gender']:
                reasons.append("يتطابق مع تفضيلك الجنسي")
            
            # سبب التوافق اللغوي
            if user_profile.get('preferred_language') in expert['languages']:
                reasons.append("يتحدث لغتك المفضلة")
            
            # سبب التخصص
            if expert['specialization']:
                reasons.append(f"متخصص في {expert['specialization']}")
            
            # سبب التوفر
            if expert['availability'] == 'high':
                reasons.append("متاح بسهولة")
            
            return reasons
            
        except Exception as e:
            logger.error(f"خطأ في الحصول على أسباب التطابق: {e}")
            return []
    
    def update_user_feedback(self, user_id: int, expert_id: int, rating: float, 
                           feedback: str = ""):
        """
        تحديث تقييم المستخدم للمختص
        
        Args:
            user_id: معرف المستخدم
            expert_id: معرف المختص
            rating: التقييم
            feedback: التعليق
        """
        try:
            # إضافة التقييم الجديد
            new_booking = {
                'id': len(self.bookings_df) + 1,
                'user_id': user_id,
                'expert_id': expert_id,
                'service_type': 'unknown',
                'rating': rating,
                'feedback': feedback,
                'booking_date': datetime.now().strftime('%Y-%m-%d')
            }
            
            self.bookings_df = pd.concat([
                self.bookings_df, 
                pd.DataFrame([new_booking])
            ], ignore_index=True)
            
            # حفظ البيانات المحدثة
            self.save_data(self.bookings_df, "bookings.csv")
            
            # إعادة تدريب النموذج
            self.train_model()
            
            logger.info(f"تم تحديث تقييم المستخدم {user_id} للمختص {expert_id}")
            
        except Exception as e:
            logger.error(f"خطأ في تحديث تقييم المستخدم: {e}")

def main():
    """
    دالة رئيسية لاختبار النظام
    """
    # إنشاء محرك التوصية
    engine = AIRecommendationEngine()
    
    # تدريب النموذج
    if engine.train_model():
        print("تم تدريب النموذج بنجاح")
    else:
        print("فشل في تدريب النموذج")
        return
    
    # مثال على طلب توصية
    user_profile = {
        'age': 25,
        'gender': 'female',
        'location': 'الرياض',
        'interests': 'الطب النفسي',
        'previous_issues': 'قلق',
        'preferred_gender': 'female',
        'preferred_language': 'arabic',
        'budget_range': 'medium'
    }
    
    service_type = 'psychological'
    
    # الحصول على التوصيات
    recommendations = engine.get_recommendations(user_profile, service_type, 3)
    
    print(f"\nالتوصيات لخدمة {service_type}:")
    for i, rec in enumerate(recommendations, 1):
        print(f"\n{i}. {rec['expert_name']}")
        print(f"   التخصص: {rec['specialization']}")
        print(f"   التقييم: {rec['rating']}")
        print(f"   الخبرة: {rec['experience_years']} سنوات")
        print(f"   السعر: {rec['price_per_hour']} ريال/ساعة")
        print(f"   النقاط: {rec['score']:.1f}")
        print(f"   أسباب التطابق: {', '.join(rec['match_reasons'])}")

if __name__ == "__main__":
    main()

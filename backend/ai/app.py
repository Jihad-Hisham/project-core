#!/usr/bin/env python3
"""
منصة حصن - API للذكاء الاصطناعي
Hisn Platform - AI API Server

هذا الملف يحتوي على API server للذكاء الاصطناعي باستخدام Flask
"""

from flask import Flask, request, jsonify
from flask_cors import CORS
import logging
import os
from datetime import datetime
from ai_recommendation import AIRecommendationEngine

# إعداد السجلات
logging.basicConfig(level=logging.INFO)
logger = logging.getLogger(__name__)

# إنشاء تطبيق Flask
app = Flask(__name__)
CORS(app)

# تهيئة محرك التوصية
recommendation_engine = AIRecommendationEngine()

@app.route('/health', methods=['GET'])
def health_check():
    """
    فحص صحة الخدمة
    """
    return jsonify({
        'status': 'healthy',
        'timestamp': datetime.now().isoformat(),
        'service': 'hisn-ai-recommendation'
    })

@app.route('/api/ai/recommendations', methods=['POST'])
def get_recommendations():
    """
    الحصول على توصيات المختصين
    
    Request Body:
    {
        "user_profile": {
            "age": 25,
            "gender": "female",
            "location": "الرياض",
            "interests": "الطب النفسي",
            "previous_issues": "قلق",
            "preferred_gender": "female",
            "preferred_language": "arabic",
            "budget_range": "medium"
        },
        "service_type": "psychological",
        "num_recommendations": 5
    }
    """
    try:
        data = request.get_json()
        
        if not data:
            return jsonify({
                'error': 'No data provided',
                'message': 'يرجى إرسال البيانات المطلوبة'
            }), 400
        
        # التحقق من البيانات المطلوبة
        user_profile = data.get('user_profile')
        service_type = data.get('service_type')
        num_recommendations = data.get('num_recommendations', 5)
        
        if not user_profile:
            return jsonify({
                'error': 'Missing user_profile',
                'message': 'يرجى إرسال ملف المستخدم الشخصي'
            }), 400
        
        if not service_type:
            return jsonify({
                'error': 'Missing service_type',
                'message': 'يرجى تحديد نوع الخدمة'
            }), 400
        
        # الحصول على التوصيات
        recommendations = recommendation_engine.get_recommendations(
            user_profile=user_profile,
            service_type=service_type,
            num_recommendations=num_recommendations
        )
        
        return jsonify({
            'success': True,
            'data': {
                'recommendations': recommendations,
                'total_count': len(recommendations),
                'service_type': service_type,
                'timestamp': datetime.now().isoformat()
            }
        })
        
    except Exception as e:
        logger.error(f"خطأ في الحصول على التوصيات: {e}")
        return jsonify({
            'error': 'Internal server error',
            'message': 'حدث خطأ في الخادم'
        }), 500

@app.route('/api/ai/feedback', methods=['POST'])
def update_feedback():
    """
    تحديث تقييم المستخدم للمختص
    
    Request Body:
    {
        "user_id": 1,
        "expert_id": 2,
        "rating": 4.5,
        "feedback": "جلسة ممتازة"
    }
    """
    try:
        data = request.get_json()
        
        if not data:
            return jsonify({
                'error': 'No data provided',
                'message': 'يرجى إرسال البيانات المطلوبة'
            }), 400
        
        # التحقق من البيانات المطلوبة
        user_id = data.get('user_id')
        expert_id = data.get('expert_id')
        rating = data.get('rating')
        feedback = data.get('feedback', '')
        
        if not all([user_id, expert_id, rating]):
            return jsonify({
                'error': 'Missing required fields',
                'message': 'يرجى إرسال معرف المستخدم والمختص والتقييم'
            }), 400
        
        # التحقق من صحة التقييم
        if not isinstance(rating, (int, float)) or rating < 1 or rating > 5:
            return jsonify({
                'error': 'Invalid rating',
                'message': 'التقييم يجب أن يكون بين 1 و 5'
            }), 400
        
        # تحديث التقييم
        recommendation_engine.update_user_feedback(
            user_id=user_id,
            expert_id=expert_id,
            rating=rating,
            feedback=feedback
        )
        
        return jsonify({
            'success': True,
            'message': 'تم تحديث التقييم بنجاح',
            'data': {
                'user_id': user_id,
                'expert_id': expert_id,
                'rating': rating,
                'feedback': feedback,
                'timestamp': datetime.now().isoformat()
            }
        })
        
    except Exception as e:
        logger.error(f"خطأ في تحديث التقييم: {e}")
        return jsonify({
            'error': 'Internal server error',
            'message': 'حدث خطأ في الخادم'
        }), 500

@app.route('/api/ai/experts', methods=['GET'])
def get_experts():
    """
    الحصول على قائمة المختصين
    
    Query Parameters:
    - service_type: نوع الخدمة (اختياري)
    - location: الموقع (اختياري)
    - gender: الجنس (اختياري)
    - min_rating: الحد الأدنى للتقييم (اختياري)
    """
    try:
        # الحصول على معاملات البحث
        service_type = request.args.get('service_type')
        location = request.args.get('location')
        gender = request.args.get('gender')
        min_rating = request.args.get('min_rating', type=float)
        
        # فلترة المختصين
        experts = recommendation_engine.experts_df.copy()
        
        if service_type:
            experts = experts[
                experts['specialization'].str.contains(service_type, case=False, na=False)
            ]
        
        if location:
            experts = experts[experts['location'] == location]
        
        if gender:
            experts = experts[experts['gender'] == gender]
        
        if min_rating:
            experts = experts[experts['rating'] >= min_rating]
        
        # تحويل إلى قائمة
        experts_list = experts.to_dict('records')
        
        return jsonify({
            'success': True,
            'data': {
                'experts': experts_list,
                'total_count': len(experts_list),
                'filters': {
                    'service_type': service_type,
                    'location': location,
                    'gender': gender,
                    'min_rating': min_rating
                },
                'timestamp': datetime.now().isoformat()
            }
        })
        
    except Exception as e:
        logger.error(f"خطأ في الحصول على المختصين: {e}")
        return jsonify({
            'error': 'Internal server error',
            'message': 'حدث خطأ في الخادم'
        }), 500

@app.route('/api/ai/stats', methods=['GET'])
def get_stats():
    """
    الحصول على إحصائيات النظام
    """
    try:
        stats = {
            'total_users': len(recommendation_engine.users_df),
            'total_experts': len(recommendation_engine.experts_df),
            'total_bookings': len(recommendation_engine.bookings_df),
            'model_trained': recommendation_engine.is_trained,
            'average_rating': recommendation_engine.experts_df['rating'].mean(),
            'service_types': recommendation_engine.experts_df['specialization'].unique().tolist(),
            'locations': recommendation_engine.experts_df['location'].unique().tolist(),
            'timestamp': datetime.now().isoformat()
        }
        
        return jsonify({
            'success': True,
            'data': stats
        })
        
    except Exception as e:
        logger.error(f"خطأ في الحصول على الإحصائيات: {e}")
        return jsonify({
            'error': 'Internal server error',
            'message': 'حدث خطأ في الخادم'
        }), 500

@app.route('/api/ai/retrain', methods=['POST'])
def retrain_model():
    """
    إعادة تدريب النموذج
    """
    try:
        success = recommendation_engine.train_model()
        
        if success:
            return jsonify({
                'success': True,
                'message': 'تم إعادة تدريب النموذج بنجاح',
                'timestamp': datetime.now().isoformat()
            })
        else:
            return jsonify({
                'error': 'Training failed',
                'message': 'فشل في إعادة تدريب النموذج'
            }), 500
        
    except Exception as e:
        logger.error(f"خطأ في إعادة تدريب النموذج: {e}")
        return jsonify({
            'error': 'Internal server error',
            'message': 'حدث خطأ في الخادم'
        }), 500

@app.errorhandler(404)
def not_found(error):
    """
    معالج خطأ 404
    """
    return jsonify({
        'error': 'Not found',
        'message': 'الصفحة غير موجودة'
    }), 404

@app.errorhandler(500)
def internal_error(error):
    """
    معالج خطأ 500
    """
    return jsonify({
        'error': 'Internal server error',
        'message': 'حدث خطأ في الخادم'
    }), 500

if __name__ == '__main__':
    # إعدادات الخادم
    port = int(os.environ.get('PORT', 5000))
    debug = os.environ.get('DEBUG', 'False').lower() == 'true'
    
    logger.info(f"بدء تشغيل خادم الذكاء الاصطناعي على المنفذ {port}")
    
    # تشغيل الخادم
    app.run(
        host='0.0.0.0',
        port=port,
        debug=debug,
        threaded=True
    )

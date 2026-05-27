"""百度AI车辆识别服务封装 —— 严格按照百度官方API文档实现"""
import requests
import base64
import time
from config import (
    BAIDU_OCR_API_KEY, BAIDU_OCR_SECRET_KEY,
    BAIDU_IMAGE_API_KEY, BAIDU_IMAGE_SECRET_KEY,
    BAIDU_TOKEN_URL,
    BAIDU_PLATE_URL, BAIDU_VEHICLE_URL, BAIDU_VIN_URL, BAIDU_DRIVING_LICENSE_URL
)

# 两组 token 分别缓存
_ocr_token = None
_ocr_token_expires = 0
_image_token = None
_image_token_expires = 0


def _get_token(api_key, secret_key):
    """通用获取 access_token"""
    params = {
        'grant_type': 'client_credentials',
        'client_id': api_key,
        'client_secret': secret_key
    }
    try:
        resp = requests.post(BAIDU_TOKEN_URL, params=params, timeout=10)
        result = resp.json()
        token = result.get('access_token')
        expires = time.time() + result.get('expires_in', 2592000) - 60
        return token, expires
    except Exception as e:
        print(f'[baidu] 获取token失败: {e}')
        return None, 0


def get_ocr_token():
    global _ocr_token, _ocr_token_expires
    if _ocr_token and time.time() < _ocr_token_expires:
        return _ocr_token
    _ocr_token, _ocr_token_expires = _get_token(BAIDU_OCR_API_KEY, BAIDU_OCR_SECRET_KEY)
    return _ocr_token


def get_image_token():
    global _image_token, _image_token_expires
    if _image_token and time.time() < _image_token_expires:
        return _image_token
    _image_token, _image_token_expires = _get_token(BAIDU_IMAGE_API_KEY, BAIDU_IMAGE_SECRET_KEY)
    return _image_token


def _image_to_base64(image_data):
    return base64.b64encode(image_data).decode('utf-8')


def recognize_plate(image_data):
    """
    车牌识别
    文档: https://cloud.baidu.com/doc/OCR/s/ck3h7y191
    返回格式: words_result 是 dict，包含 number, color, probability[]
    加 multi_detect=true 时 words_result 变成 array
    """
    token = get_ocr_token()
    if not token:
        return {'error': '百度AI服务不可用，请检查API Key配置'}

    url = f'{BAIDU_PLATE_URL}?access_token={token}'
    headers = {'Content-Type': 'application/x-www-form-urlencoded'}
    body = {
        'image': _image_to_base64(image_data),
        'multi_detect': 'true'
    }

    try:
        resp = requests.post(url, headers=headers, data=body, timeout=30)
        result = resp.json()
        print(f'[baidu] 车牌识别原始返回: {result}')

        if 'words_result' in result:
            wr = result['words_result']
            # multi_detect=true 时返回数组
            if isinstance(wr, list):
                if len(wr) == 0:
                    return {'error': '未检测到车牌，请确保图片中包含清晰可见的车牌'}
                plate = wr[0]
            else:
                plate = wr

            number = plate.get('number', '')
            color = plate.get('color', '')
            prob = plate.get('probability', [])
            confidence = round(prob[0], 2) if isinstance(prob, list) and prob else 0.95

            if not number:
                return {'error': '未检测到车牌号码，请使用包含车辆的照片'}

            return {
                'plate_number': number,
                'plate_color': color,
                'confidence': confidence
            }
        elif 'error_code' in result:
            code = result['error_code']
            msg = result.get('error_msg', '')
            if code == 282103:
                return {'error': '未检测到车牌，请确保照片中包含清晰可见的车牌（需要拍摄车辆，不能只拍车牌特写）'}
            return {'error': f'识别失败({code}): {msg}'}
        else:
            return {'error': '未识别到车牌信息'}
    except Exception as e:
        return {'error': f'识别请求失败: {str(e)}'}


def recognize_vehicle(image_data):
    """
    车型识别
    文档: https://ai.baidu.com/ai-doc/IMAGERECOGNITION/llw7a5n24
    URL: /rest/2.0/image-classify/v1/car
    返回: result[] 数组，每项有 name, score, year, baike_info{}
          color_result 颜色
    """
    token = get_image_token()
    if not token:
        return {'error': '百度AI服务不可用，请检查API Key配置'}

    url = f'{BAIDU_VEHICLE_URL}?access_token={token}'
    headers = {'Content-Type': 'application/x-www-form-urlencoded'}
    body = {
        'image': _image_to_base64(image_data),
        'top_num': 3,
        'baike_num': 1
    }

    try:
        resp = requests.post(url, headers=headers, data=body, timeout=30)
        result = resp.json()
        print(f'[baidu] 车型识别原始返回: {result}')

        if 'result' in result and result['result']:
            car = result['result'][0]
            name = car.get('name', '')
            score = car.get('score', 0)
            year = car.get('year', '')
            color = result.get('color_result', '')

            # name 格式通常是 "品牌 车型"
            brand = name.split(' ')[0] if name else ''

            # 从名称推断车辆类型
            vehicle_type = '轿车'
            type_keywords = {
                'SUV': 'SUV', 'suv': 'SUV',
                'MPV': 'MPV', 'mpv': 'MPV',
                '货车': '货车', '卡车': '货车',
                '客车': '客车', '巴士': '客车',
                '面包': '面包车', '微面': '面包车',
                '跑车': '跑车', '敞篷': '跑车',
                '皮卡': '皮卡',
                '新能源': '新能源汽车', '电动': '新能源汽车',
            }
            name_lower = name.lower()
            for keyword, vtype in type_keywords.items():
                if keyword in name_lower:
                    vehicle_type = vtype
                    break

            return {
                'brand': brand,
                'model': name,
                'vehicle_type': vehicle_type,
                'year': year,
                'color': color,
                'confidence': round(float(score), 2)
            }
        elif 'error_code' in result:
            code = result['error_code']
            msg = result.get('error_msg', '')
            if code == 222021:
                return {'error': '未检测到车辆，请确保照片中包含完整的车辆'}
            return {'error': f'识别失败({code}): {msg}'}
        else:
            return {'error': '未识别到车辆信息'}
    except Exception as e:
        return {'error': f'识别请求失败: {str(e)}'}


def recognize_vin(image_data):
    """
    VIN码识别
    文档: https://cloud.baidu.com/doc/OCR/s/zk3h7y51e
    返回: words_result[] 数组，每项有 words
    """
    token = get_ocr_token()
    if not token:
        return {'error': '百度AI服务不可用，请检查API Key配置'}

    url = f'{BAIDU_VIN_URL}?access_token={token}'
    headers = {'Content-Type': 'application/x-www-form-urlencoded'}
    body = {'image': _image_to_base64(image_data)}

    try:
        resp = requests.post(url, headers=headers, data=body, timeout=30)
        result = resp.json()
        print(f'[baidu] VIN码识别原始返回: {result}')

        if 'words_result' in result and result['words_result']:
            vin_list = result['words_result']
            if isinstance(vin_list, list) and len(vin_list) > 0:
                vin_code = vin_list[0].get('words', '')
            else:
                vin_code = ''

            if not vin_code:
                return {'error': '未检测到VIN码'}

            return {
                'vin_code': vin_code,
                'confidence': 0.95
            }
        elif 'error_code' in result:
            code = result['error_code']
            msg = result.get('error_msg', '')
            if code == 282103:
                return {'error': '未检测到VIN码，请确保照片中VIN码清晰可见'}
            return {'error': f'识别失败({code}): {msg}'}
        else:
            return {'error': '未识别到VIN码'}
    except Exception as e:
        return {'error': f'识别请求失败: {str(e)}'}


def recognize_driving_license(image_data):
    """
    行驶证识别（注意：URL是 vehicle_license，不是 driving_license）
    文档: https://cloud.baidu.com/doc/OCR/s/Ck3h7y4gu
    返回: words_result 是 dict，key 是中文字段名
    字段: 号牌号码, 车辆类型, 所有人, 住址, 品牌型号, 车辆识别代号, 发动机号码, 注册日期, 发证日期, 使用性质
    """
    token = get_ocr_token()
    if not token:
        return {'error': '百度AI服务不可用，请检查API Key配置'}

    url = f'{BAIDU_DRIVING_LICENSE_URL}?access_token={token}'
    headers = {'Content-Type': 'application/x-www-form-urlencoded'}
    body = {'image': _image_to_base64(image_data)}

    try:
        resp = requests.post(url, headers=headers, data=body, timeout=30)
        result = resp.json()
        print(f'[baidu] 行驶证识别原始返回: {result}')

        if 'words_result' in result:
            info = result['words_result']

            def get_field(name):
                """安全获取字段值"""
                field = info.get(name, {})
                if isinstance(field, dict):
                    return field.get('words', '')
                return ''

            plate = get_field('号牌号码')
            vehicle_type = get_field('车辆类型')
            owner = get_field('所有人')
            address = get_field('住址')
            model = get_field('品牌型号')
            vin = get_field('车辆识别代号')
            engine = get_field('发动机号码')
            register_date = get_field('注册日期')
            issue_date = get_field('发证日期')
            use_nature = get_field('使用性质')

            return {
                'plate_number': plate,
                'vehicle_type': vehicle_type,
                'owner': owner,
                'address': address,
                'model': model,
                'vin': vin,
                'engine_number': engine,
                'register_date': register_date,
                'issue_date': issue_date,
                'use_nature': use_nature,
                'confidence': 0.95
            }
        elif 'error_code' in result:
            code = result['error_code']
            msg = result.get('error_msg', '')
            if code == 282103:
                return {'error': '未检测到行驶证，请确保照片中行驶证清晰完整'}
            return {'error': f'识别失败({code}): {msg}'}
        else:
            return {'error': '未识别到行驶证信息'}
    except Exception as e:
        return {'error': f'识别请求失败: {str(e)}'}

import os
import json
import uuid
from flask import Blueprint, request, jsonify
from config import UPLOAD_FOLDER
from models import get_db
from services.baidu_ai import (
    recognize_plate, recognize_vehicle, recognize_vin, recognize_driving_license
)

recognize_bp = Blueprint('recognize', __name__)


def _save_upload_image(file):
    """保存上传的图片，返回 (文件路径, 图片二进制数据)"""
    image_data = file.read()
    ext = file.filename.rsplit('.', 1)[-1] if '.' in file.filename else 'jpg'
    filename = f'{uuid.uuid4().hex}.{ext}'
    filepath = os.path.join(UPLOAD_FOLDER, filename)
    with open(filepath, 'wb') as f:
        f.write(image_data)
    return filename, image_data


def _save_record(user_id, rec_type, image_url, result, plate_number='', brand='', vehicle_type='', vin_code='', owner_name='', register_date=''):
    """保存识别记录到数据库"""
    db = get_db()
    cursor = db.execute('''
        INSERT INTO records (user_id, type, image_url, result_json, plate_number, brand, vehicle_type, vin_code, owner_name, register_date)
        VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
    ''', (user_id, rec_type, image_url, json.dumps(result, ensure_ascii=False),
          plate_number, brand, vehicle_type, vin_code, owner_name, register_date))
    db.commit()
    record_id = cursor.lastrowid
    db.close()
    return record_id


@recognize_bp.route('/api/recognize/plate', methods=['POST'])
def api_recognize_plate():
    """车牌识别"""
    if 'image' not in request.files:
        return jsonify({'code': 400, 'msg': '请上传图片'}), 400

    user_id = request.form.get('user_id', type=int)
    if not user_id:
        return jsonify({'code': 400, 'msg': '缺少user_id'}), 400

    file = request.files['image']
    filename, image_data = _save_upload_image(file)
    image_url = f'/uploads/{filename}'

    result = recognize_plate(image_data)

    if 'error' in result:
        return jsonify({'code': 500, 'msg': result['error']}), 500

    record_id = _save_record(
        user_id=user_id, rec_type='plate', image_url=image_url,
        result=result, plate_number=result.get('plate_number', '')
    )

    return jsonify({
        'code': 200, 'msg': '识别成功',
        'data': {
            'record_id': record_id,
            'image_url': image_url,
            'result': result
        }
    })


@recognize_bp.route('/api/recognize/vehicle', methods=['POST'])
def api_recognize_vehicle():
    """车辆品牌/车型识别"""
    if 'image' not in request.files:
        return jsonify({'code': 400, 'msg': '请上传图片'}), 400

    user_id = request.form.get('user_id', type=int)
    if not user_id:
        return jsonify({'code': 400, 'msg': '缺少user_id'}), 400

    file = request.files['image']
    filename, image_data = _save_upload_image(file)
    image_url = f'/uploads/{filename}'

    result = recognize_vehicle(image_data)

    if 'error' in result:
        return jsonify({'code': 500, 'msg': result['error']}), 500

    record_id = _save_record(
        user_id=user_id, rec_type='vehicle', image_url=image_url,
        result=result, brand=result.get('brand', ''), vehicle_type=result.get('vehicle_type', '')
    )

    return jsonify({
        'code': 200, 'msg': '识别成功',
        'data': {
            'record_id': record_id,
            'image_url': image_url,
            'result': result
        }
    })


@recognize_bp.route('/api/recognize/vin', methods=['POST'])
def api_recognize_vin():
    """VIN码识别"""
    if 'image' not in request.files:
        return jsonify({'code': 400, 'msg': '请上传图片'}), 400

    user_id = request.form.get('user_id', type=int)
    if not user_id:
        return jsonify({'code': 400, 'msg': '缺少user_id'}), 400

    file = request.files['image']
    filename, image_data = _save_upload_image(file)
    image_url = f'/uploads/{filename}'

    result = recognize_vin(image_data)

    if 'error' in result:
        return jsonify({'code': 500, 'msg': result['error']}), 500

    record_id = _save_record(
        user_id=user_id, rec_type='vin', image_url=image_url,
        result=result, vin_code=result.get('vin_code', '')
    )

    return jsonify({
        'code': 200, 'msg': '识别成功',
        'data': {
            'record_id': record_id,
            'image_url': image_url,
            'result': result
        }
    })


@recognize_bp.route('/api/recognize/license', methods=['POST'])
def api_recognize_license():
    """行驶证识别"""
    if 'image' not in request.files:
        return jsonify({'code': 400, 'msg': '请上传图片'}), 400

    user_id = request.form.get('user_id', type=int)
    if not user_id:
        return jsonify({'code': 400, 'msg': '缺少user_id'}), 400

    file = request.files['image']
    filename, image_data = _save_upload_image(file)
    image_url = f'/uploads/{filename}'

    result = recognize_driving_license(image_data)

    if 'error' in result:
        return jsonify({'code': 500, 'msg': result['error']}), 500

    record_id = _save_record(
        user_id=user_id, rec_type='license', image_url=image_url,
        result=result,
        plate_number=result.get('plate_number', ''),
        brand=result.get('model', '').split(' ')[0] if result.get('model') else '',
        vehicle_type=result.get('vehicle_type', ''),
        vin_code=result.get('vin', ''),
        owner_name=result.get('owner', ''),
        register_date=result.get('register_date', '')
    )

    return jsonify({
        'code': 200, 'msg': '识别成功',
        'data': {
            'record_id': record_id,
            'image_url': image_url,
            'result': result
        }
    })

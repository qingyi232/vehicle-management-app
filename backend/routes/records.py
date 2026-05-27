from flask import Blueprint, request, jsonify
from models import get_db, dict_from_row
import json

records_bp = Blueprint('records', __name__)


@records_bp.route('/api/records', methods=['GET'])
def get_records():
    """获取识别记录列表（支持分页、搜索、按用户筛选）"""
    user_id = request.args.get('user_id', type=int)
    keyword = request.args.get('keyword', '').strip()
    record_type = request.args.get('type', '').strip()
    page = request.args.get('page', 1, type=int)
    page_size = request.args.get('page_size', 20, type=int)

    db = get_db()
    conditions = []
    params = []

    if user_id:
        conditions.append('user_id = ?')
        params.append(user_id)
    if record_type:
        conditions.append('type = ?')
        params.append(record_type)
    if keyword:
        conditions.append('(plate_number LIKE ? OR brand LIKE ? OR vehicle_type LIKE ? OR vin_code LIKE ? OR owner_name LIKE ?)')
        kw = f'%{keyword}%'
        params.extend([kw, kw, kw, kw, kw])

    where = f'WHERE {" AND ".join(conditions)}' if conditions else ''

    # 总数
    total = db.execute(f'SELECT COUNT(*) FROM records {where}', params).fetchone()[0]

    # 分页查询
    offset = (page - 1) * page_size
    rows = db.execute(
        f'SELECT * FROM records {where} ORDER BY created_at DESC LIMIT ? OFFSET ?',
        params + [page_size, offset]
    ).fetchall()
    db.close()

    records = []
    for row in rows:
        r = dict_from_row(row)
        r['result_json'] = json.loads(r['result_json']) if r['result_json'] else {}
        records.append(r)

    return jsonify({
        'code': 200, 'msg': 'ok',
        'data': {
            'total': total,
            'page': page,
            'page_size': page_size,
            'records': records
        }
    })


@records_bp.route('/api/records/<int:record_id>', methods=['GET'])
def get_record_detail(record_id):
    """获取单条识别记录详情"""
    db = get_db()
    row = db.execute('SELECT * FROM records WHERE id = ?', (record_id,)).fetchone()
    db.close()

    if not row:
        return jsonify({'code': 404, 'msg': '记录不存在'}), 404

    r = dict_from_row(row)
    r['result_json'] = json.loads(r['result_json']) if r['result_json'] else {}

    return jsonify({'code': 200, 'msg': 'ok', 'data': r})


@records_bp.route('/api/records/<int:record_id>', methods=['DELETE'])
def delete_record(record_id):
    """删除识别记录"""
    db = get_db()
    row = db.execute('SELECT id FROM records WHERE id = ?', (record_id,)).fetchone()
    if not row:
        db.close()
        return jsonify({'code': 404, 'msg': '记录不存在'}), 404

    db.execute('DELETE FROM records WHERE id = ?', (record_id,))
    db.commit()
    db.close()

    return jsonify({'code': 200, 'msg': '删除成功'})


@records_bp.route('/api/statistics', methods=['GET'])
def get_statistics():
    """获取识别统计数据"""
    user_id = request.args.get('user_id', type=int)

    db = get_db()
    where = 'WHERE user_id = ?' if user_id else ''
    params = [user_id] if user_id else []

    total = db.execute(f'SELECT COUNT(*) FROM records {where}', params).fetchone()[0]

    type_counts = {}
    for t in ['plate', 'vehicle', 'vin', 'license']:
        if user_id:
            c = db.execute('SELECT COUNT(*) FROM records WHERE user_id = ? AND type = ?', (user_id, t)).fetchone()[0]
        else:
            c = db.execute('SELECT COUNT(*) FROM records WHERE type = ?', (t,)).fetchone()[0]
        type_counts[t] = c

    db.close()

    return jsonify({
        'code': 200, 'msg': 'ok',
        'data': {
            'total': total,
            'plate_count': type_counts['plate'],
            'vehicle_count': type_counts['vehicle'],
            'vin_count': type_counts['vin'],
            'license_count': type_counts['license']
        }
    })

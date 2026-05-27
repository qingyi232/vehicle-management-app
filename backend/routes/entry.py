from flask import Blueprint, request, jsonify
from models import get_db, dict_from_row
from datetime import datetime

entry_bp = Blueprint('entry', __name__)


@entry_bp.route('/api/entry_records', methods=['GET'])
def get_entry_records():
    """获取车辆出入记录列表"""
    user_id = request.args.get('user_id', type=int)
    page = request.args.get('page', 1, type=int)
    page_size = request.args.get('page_size', 20, type=int)
    status = request.args.get('status', '')  # in/out/空=全部

    db = get_db()
    query = 'SELECT * FROM entry_records WHERE user_id = ?'
    params = [user_id]

    if status:
        query += ' AND status = ?'
        params.append(status)

    # 总数
    count_query = query.replace('SELECT *', 'SELECT COUNT(*)')
    total = db.execute(count_query, params).fetchone()[0]

    query += ' ORDER BY created_at DESC LIMIT ? OFFSET ?'
    params.extend([page_size, (page - 1) * page_size])
    rows = db.execute(query, params).fetchall()
    db.close()

    return jsonify({
        'code': 200,
        'msg': 'ok',
        'data': {
            'total': total,
            'records': [dict_from_row(r) for r in rows]
        }
    })


@entry_bp.route('/api/entry_records', methods=['POST'])
def create_entry_record():
    """创建出入记录（车辆入场）"""
    data = request.get_json()
    user_id = data.get('user_id')
    plate_number = data.get('plate_number', '')
    location = data.get('location', '主入口')
    image_url = data.get('image_url', '')

    if not plate_number:
        return jsonify({'code': 400, 'msg': '车牌号不能为空'}), 400

    db = get_db()
    cursor = db.execute(
        'INSERT INTO entry_records (user_id, plate_number, location, image_url, status, entry_time) VALUES (?,?,?,?,?,?)',
        (user_id, plate_number, location, image_url, 'in', datetime.now().strftime('%Y-%m-%d %H:%M:%S'))
    )
    record_id = cursor.lastrowid
    db.commit()
    db.close()

    return jsonify({'code': 200, 'msg': '入场记录已创建', 'data': {'id': record_id}})


@entry_bp.route('/api/entry_records/<int:record_id>/exit', methods=['PUT'])
def exit_record(record_id):
    """车辆出场"""
    db = get_db()
    db.execute(
        'UPDATE entry_records SET status = ?, exit_time = ? WHERE id = ?',
        ('out', datetime.now().strftime('%Y-%m-%d %H:%M:%S'), record_id)
    )
    db.commit()
    record = db.execute('SELECT * FROM entry_records WHERE id = ?', (record_id,)).fetchone()
    db.close()

    if not record:
        return jsonify({'code': 404, 'msg': '记录不存在'}), 404

    return jsonify({'code': 200, 'msg': '出场记录已更新', 'data': dict_from_row(record)})


@entry_bp.route('/api/entry_records/<int:record_id>', methods=['DELETE'])
def delete_entry_record(record_id):
    """删除出入记录"""
    db = get_db()
    db.execute('DELETE FROM entry_records WHERE id = ?', (record_id,))
    db.commit()
    db.close()
    return jsonify({'code': 200, 'msg': '删除成功'})

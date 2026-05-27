from flask import Blueprint, request, jsonify
from models import get_db, dict_from_row

user_bp = Blueprint('user', __name__)


@user_bp.route('/api/user/<int:user_id>', methods=['GET'])
def get_user(user_id):
    """获取用户信息"""
    db = get_db()
    user = db.execute('SELECT id, username, nickname, phone, avatar_url, created_at FROM users WHERE id = ?',
                      (user_id,)).fetchone()
    db.close()

    if not user:
        return jsonify({'code': 404, 'msg': '用户不存在'}), 404

    return jsonify({'code': 200, 'msg': 'ok', 'data': dict_from_row(user)})


@user_bp.route('/api/user/<int:user_id>', methods=['PUT'])
def update_user(user_id):
    """修改用户信息"""
    data = request.get_json()
    nickname = data.get('nickname')
    phone = data.get('phone')
    avatar_url = data.get('avatar_url')

    db = get_db()
    user = db.execute('SELECT id FROM users WHERE id = ?', (user_id,)).fetchone()
    if not user:
        db.close()
        return jsonify({'code': 404, 'msg': '用户不存在'}), 404

    updates = []
    params = []
    if nickname is not None:
        updates.append('nickname = ?')
        params.append(nickname)
    if phone is not None:
        updates.append('phone = ?')
        params.append(phone)
    if avatar_url is not None:
        updates.append('avatar_url = ?')
        params.append(avatar_url)

    if updates:
        params.append(user_id)
        db.execute(f'UPDATE users SET {", ".join(updates)} WHERE id = ?', params)
        db.commit()

    updated = db.execute('SELECT id, username, nickname, phone, avatar_url, created_at FROM users WHERE id = ?',
                         (user_id,)).fetchone()
    db.close()

    return jsonify({'code': 200, 'msg': '修改成功', 'data': dict_from_row(updated)})

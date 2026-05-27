from flask import Blueprint, request, jsonify
from werkzeug.security import generate_password_hash, check_password_hash
from models import get_db, dict_from_row

auth_bp = Blueprint('auth', __name__)


@auth_bp.route('/api/register', methods=['POST'])
def register():
    """用户注册"""
    data = request.get_json()
    username = data.get('username', '').strip()
    password = data.get('password', '').strip()
    nickname = data.get('nickname', username)

    if not username or not password:
        return jsonify({'code': 400, 'msg': '用户名和密码不能为空'}), 400

    if len(password) < 6:
        return jsonify({'code': 400, 'msg': '密码长度不能少于6位'}), 400

    db = get_db()
    existing = db.execute('SELECT id FROM users WHERE username = ?', (username,)).fetchone()
    if existing:
        db.close()
        return jsonify({'code': 409, 'msg': '用户名已存在'}), 409

    password_hash = generate_password_hash(password)
    cursor = db.execute(
        'INSERT INTO users (username, password_hash, nickname) VALUES (?, ?, ?)',
        (username, password_hash, nickname)
    )
    db.commit()
    user_id = cursor.lastrowid
    db.close()

    return jsonify({
        'code': 200,
        'msg': '注册成功',
        'data': {'id': user_id, 'username': username, 'nickname': nickname}
    })


@auth_bp.route('/api/login', methods=['POST'])
def login():
    """用户登录"""
    data = request.get_json()
    username = data.get('username', '').strip()
    password = data.get('password', '').strip()

    if not username or not password:
        return jsonify({'code': 400, 'msg': '用户名和密码不能为空'}), 400

    db = get_db()
    user = db.execute('SELECT * FROM users WHERE username = ?', (username,)).fetchone()
    db.close()

    if not user:
        return jsonify({'code': 401, 'msg': '用户不存在'}), 401

    user_dict = dict_from_row(user)
    if not check_password_hash(user_dict['password_hash'], password):
        return jsonify({'code': 401, 'msg': '密码错误'}), 401

    return jsonify({
        'code': 200,
        'msg': '登录成功',
        'data': {
            'id': user_dict['id'],
            'username': user_dict['username'],
            'nickname': user_dict['nickname'],
            'phone': user_dict['phone'],
            'avatar_url': user_dict['avatar_url'],
            'created_at': user_dict['created_at']
        }
    })

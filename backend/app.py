"""车辆识别管理系统 - Flask 后端"""
import os
from flask import Flask, send_from_directory
from flask_cors import CORS
from config import UPLOAD_FOLDER, PORT, HOST
from models import init_db
from init_data import init_sample_data
from routes.auth import auth_bp
from routes.recognize import recognize_bp
from routes.records import records_bp
from routes.user import user_bp
from routes.entry import entry_bp

app = Flask(__name__)
CORS(app)

# 确保上传目录存在
os.makedirs(UPLOAD_FOLDER, exist_ok=True)

# 注册蓝图
app.register_blueprint(auth_bp)
app.register_blueprint(recognize_bp)
app.register_blueprint(records_bp)
app.register_blueprint(user_bp)
app.register_blueprint(entry_bp)


@app.route('/uploads/<filename>')
def uploaded_file(filename):
    """提供上传文件的访问"""
    return send_from_directory(UPLOAD_FOLDER, filename)


@app.route('/')
def index():
    return {'code': 200, 'msg': '车辆识别管理系统API运行中'}


if __name__ == '__main__':
    init_db()
    init_sample_data()
    # 打印所有已注册路由，方便排查404问题
    print('[routes] 已注册的路由:')
    for rule in app.url_map.iter_rules():
        print(f'  {rule.methods} {rule.rule}')
    print(f'[server] 车辆识别管理系统后端启动: http://{HOST}:{PORT}')
    app.run(host=HOST, port=PORT, debug=True)

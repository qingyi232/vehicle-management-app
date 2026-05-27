"""初始化示例数据"""
import json
from werkzeug.security import generate_password_hash
from models import get_db


def init_sample_data():
    """插入示例用户和识别记录"""
    db = get_db()

    # 检查是否已有数据
    count = db.execute('SELECT COUNT(*) FROM users').fetchone()[0]
    if count > 0:
        db.close()
        return

    # ========== 示例用户 ==========
    users = [
        ('admin', generate_password_hash('123456'), '管理员', '13800138000',
         'https://images.unsplash.com/photo-1472099645785-5658abf4ff4e?w=100&h=100&fit=crop'),
        ('user1', generate_password_hash('123456'), '张三', '13900139000',
         'https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?w=100&h=100&fit=crop'),
    ]
    for u in users:
        db.execute(
            'INSERT INTO users (username, password_hash, nickname, phone, avatar_url) VALUES (?,?,?,?,?)', u
        )
    db.commit()

    # ========== 示例识别记录 ==========
    # admin 的记录 (user_id=1)
    admin_records = [
        {
            'user_id': 1, 'type': 'plate',
            'image_url': 'https://images.unsplash.com/photo-1502877338535-766e1452684a?w=400&fit=crop',
            'result_json': json.dumps({
                'plate_number': '京A88888',
                'plate_color': '蓝牌',
                'confidence': 0.98
            }, ensure_ascii=False),
            'plate_number': '京A88888', 'brand': '', 'vehicle_type': '',
            'vin_code': '', 'owner_name': '', 'register_date': ''
        },
        {
            'user_id': 1, 'type': 'plate',
            'image_url': 'https://images.unsplash.com/photo-1503376780353-7e6692767b70?w=400',
            'result_json': json.dumps({
                'plate_number': '沪B12345',
                'plate_color': '蓝牌',
                'confidence': 0.96
            }, ensure_ascii=False),
            'plate_number': '沪B12345', 'brand': '', 'vehicle_type': '',
            'vin_code': '', 'owner_name': '', 'register_date': ''
        },
        {
            'user_id': 1, 'type': 'vehicle',
            'image_url': 'https://images.unsplash.com/photo-1555215695-3004980ad54e?w=400',
            'result_json': json.dumps({
                'brand': '宝马',
                'model': '宝马5系 2023款',
                'vehicle_type': '轿车',
                'year': '2023',
                'confidence': 0.95
            }, ensure_ascii=False),
            'plate_number': '', 'brand': '宝马', 'vehicle_type': '轿车',
            'vin_code': '', 'owner_name': '', 'register_date': ''
        },
        {
            'user_id': 1, 'type': 'vehicle',
            'image_url': 'https://images.unsplash.com/photo-1617531653332-bd46c24f2068?w=400',
            'result_json': json.dumps({
                'brand': '比亚迪',
                'model': '比亚迪汉EV 2024款',
                'vehicle_type': '新能源轿车',
                'year': '2024',
                'confidence': 0.93
            }, ensure_ascii=False),
            'plate_number': '', 'brand': '比亚迪', 'vehicle_type': '新能源轿车',
            'vin_code': '', 'owner_name': '', 'register_date': ''
        },
        {
            'user_id': 1, 'type': 'vin',
            'image_url': 'https://images.unsplash.com/photo-1492144534655-ae79c964c9d7?w=400',
            'result_json': json.dumps({
                'vin_code': 'LSVAU2A37N2183456',
                'confidence': 0.97
            }, ensure_ascii=False),
            'plate_number': '', 'brand': '', 'vehicle_type': '',
            'vin_code': 'LSVAU2A37N2183456', 'owner_name': '', 'register_date': ''
        },
        {
            'user_id': 1, 'type': 'license',
            'image_url': 'https://images.unsplash.com/photo-1449824913935-59a10b8d2000?w=400&fit=crop',
            'result_json': json.dumps({
                'plate_number': '京A88888',
                'vehicle_type': '小型轿车',
                'owner': '李明',
                'register_date': '2022-06-15',
                'issue_date': '2022-06-15',
                'model': '宝马BMW5系',
                'vin': 'LSVAU2A37N2183456',
                'engine_number': 'BJ4820A',
                'confidence': 0.94
            }, ensure_ascii=False),
            'plate_number': '京A88888', 'brand': '宝马', 'vehicle_type': '小型轿车',
            'vin_code': 'LSVAU2A37N2183456', 'owner_name': '李明', 'register_date': '2022-06-15'
        },
    ]

    # user1 的记录 (user_id=2)
    user1_records = [
        {
            'user_id': 2, 'type': 'plate',
            'image_url': 'https://images.unsplash.com/photo-1542362567-b07e54358753?w=400',
            'result_json': json.dumps({
                'plate_number': '粤B66666',
                'plate_color': '绿牌',
                'confidence': 0.97
            }, ensure_ascii=False),
            'plate_number': '粤B66666', 'brand': '', 'vehicle_type': '',
            'vin_code': '', 'owner_name': '', 'register_date': ''
        },
        {
            'user_id': 2, 'type': 'plate',
            'image_url': 'https://images.unsplash.com/photo-1580273916550-e323be2ae537?w=400',
            'result_json': json.dumps({
                'plate_number': '浙C99887',
                'plate_color': '蓝牌',
                'confidence': 0.95
            }, ensure_ascii=False),
            'plate_number': '浙C99887', 'brand': '', 'vehicle_type': '',
            'vin_code': '', 'owner_name': '', 'register_date': ''
        },
        {
            'user_id': 2, 'type': 'vehicle',
            'image_url': 'https://images.unsplash.com/photo-1606664515524-ed2f786a0bd6?w=400',
            'result_json': json.dumps({
                'brand': '丰田',
                'model': '丰田凯美瑞 2023款',
                'vehicle_type': '轿车',
                'year': '2023',
                'confidence': 0.92
            }, ensure_ascii=False),
            'plate_number': '', 'brand': '丰田', 'vehicle_type': '轿车',
            'vin_code': '', 'owner_name': '', 'register_date': ''
        },
        {
            'user_id': 2, 'type': 'vehicle',
            'image_url': 'https://images.unsplash.com/photo-1619767886558-efdc259cde1a?w=400',
            'result_json': json.dumps({
                'brand': '特斯拉',
                'model': '特斯拉Model 3 2024款',
                'vehicle_type': '新能源轿车',
                'year': '2024',
                'confidence': 0.96
            }, ensure_ascii=False),
            'plate_number': '', 'brand': '特斯拉', 'vehicle_type': '新能源轿车',
            'vin_code': '', 'owner_name': '', 'register_date': ''
        },
        {
            'user_id': 2, 'type': 'vin',
            'image_url': 'https://images.unsplash.com/photo-1494976388531-d1058494cdd8?w=400',
            'result_json': json.dumps({
                'vin_code': 'LFV2A2157N3098765',
                'confidence': 0.96
            }, ensure_ascii=False),
            'plate_number': '', 'brand': '', 'vehicle_type': '',
            'vin_code': 'LFV2A2157N3098765', 'owner_name': '', 'register_date': ''
        },
        {
            'user_id': 2, 'type': 'license',
            'image_url': 'https://images.unsplash.com/photo-1533473359331-0135ef1b58bf?w=400',
            'result_json': json.dumps({
                'plate_number': '粤B66666',
                'vehicle_type': '小型新能源轿车',
                'owner': '张三',
                'register_date': '2023-03-20',
                'issue_date': '2023-03-20',
                'model': '比亚迪秦PLUS',
                'vin': 'LFV2A2157N3098765',
                'engine_number': '-',
                'confidence': 0.93
            }, ensure_ascii=False),
            'plate_number': '粤B66666', 'brand': '比亚迪', 'vehicle_type': '小型新能源轿车',
            'vin_code': 'LFV2A2157N3098765', 'owner_name': '张三', 'register_date': '2023-03-20'
        },
    ]

    all_records = admin_records + user1_records
    for r in all_records:
        db.execute('''
            INSERT INTO records (user_id, type, image_url, result_json, plate_number, brand, vehicle_type, vin_code, owner_name, register_date)
            VALUES (:user_id, :type, :image_url, :result_json, :plate_number, :brand, :vehicle_type, :vin_code, :owner_name, :register_date)
        ''', r)

    # ========== 车辆出入记录示例 ==========
    entry_records = [
        (1, '京A88888', '2026-04-05 08:15:00', '2026-04-05 17:30:00',
         'https://images.unsplash.com/photo-1494976388531-d1058494cdd8?w=300&fit=crop', '主入口', 'out'),
        (1, '沪B12345', '2026-04-05 09:20:00', None,
         'https://images.unsplash.com/photo-1533473359331-0135ef1b58bf?w=300&fit=crop', '东门', 'in'),
        (1, '粤C66666', '2026-04-04 07:45:00', '2026-04-04 18:10:00',
         'https://images.unsplash.com/photo-1580273916550-e323be2ae537?w=300&fit=crop', '主入口', 'out'),
        (1, '京D99999', '2026-04-04 10:00:00', '2026-04-04 15:20:00',
         'https://images.unsplash.com/photo-1542362567-b07e54358753?w=300&fit=crop', '西门', 'out'),
        (2, '浙E77777', '2026-04-05 08:30:00', None,
         'https://images.unsplash.com/photo-1606664515524-ed2f786a0bd6?w=300&fit=crop', '主入口', 'in'),
        (2, '苏F55555', '2026-04-05 07:00:00', '2026-04-05 12:00:00',
         'https://images.unsplash.com/photo-1619767886558-efdc259cde1a?w=300&fit=crop', '南门', 'out'),
    ]
    for e in entry_records:
        db.execute('''
            INSERT INTO entry_records (user_id, plate_number, entry_time, exit_time, image_url, location, status)
            VALUES (?,?,?,?,?,?,?)
        ''', e)

    db.commit()
    db.close()
    print('[init] 示例数据初始化完成: 2个用户, 12条识别记录, 6条出入记录')

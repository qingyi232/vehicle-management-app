import os

BASE_DIR = os.path.abspath(os.path.dirname(__file__))

# SQLite 数据库路径
DATABASE = os.path.join(BASE_DIR, 'vehicle.db')

# 上传文件目录
UPLOAD_FOLDER = os.path.join(BASE_DIR, 'uploads')

# 百度AI开放平台配置
# 文字识别（车牌识别、VIN码识别、行驶证识别）
BAIDU_OCR_API_KEY = 'Ls751K6fwCSCVgExobozeVJ5'
BAIDU_OCR_SECRET_KEY = 'zv3iH185RXGJVTAacnGIsYURChUK6tTl'

# 图像识别（车辆品牌/车型识别）
BAIDU_IMAGE_API_KEY = 'qK3xfbR1YzO6vDplfhvIy3pe'
BAIDU_IMAGE_SECRET_KEY = 'US32kCSfo1SV1xkNGlA8xhCE8hwqjHVa'

# 百度AI接口地址
BAIDU_TOKEN_URL = 'https://aip.baidubce.com/oauth/2.0/token'
BAIDU_PLATE_URL = 'https://aip.baidubce.com/rest/2.0/ocr/v1/license_plate'
BAIDU_VEHICLE_URL = 'https://aip.baidubce.com/rest/2.0/image-classify/v1/car'
BAIDU_VIN_URL = 'https://aip.baidubce.com/rest/2.0/ocr/v1/vin_code'
BAIDU_DRIVING_LICENSE_URL = 'https://aip.baidubce.com/rest/2.0/ocr/v1/vehicle_license'

# 服务端口
PORT = 5000
HOST = '0.0.0.0'

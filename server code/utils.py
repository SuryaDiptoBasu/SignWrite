# -*- coding: utf-8 -*-

import cv2 as cv
import numpy as np
import os
import math
import json
import matplotlib
import glob
from pathlib import Path
from PIL import Image

matplotlib.use('AGG')


def load_record(country):
    from django.conf import settings

    country_path = (Path(settings.MEDIA_ROOT) / country).as_posix()
    record_path = Path(country_path) / 'record.json'
    backup_path = Path(settings.BASE_DIR) / 'Backup of Old Media Data Files' / 'media' / country / 'record.json'

    record_path.parent.mkdir(parents=True, exist_ok=True)

    def read_json(path):
        if not path.exists() or path.stat().st_size == 0:
            return {}
        try:
            text = path.read_text(encoding='utf-8').strip()
            if not text:
                return {}
            data = json.loads(text)
            return data if isinstance(data, dict) else {}
        except (json.JSONDecodeError, TypeError, ValueError):
            return {}

    record = read_json(record_path)
    if record:
        return record

    backup_record = read_json(backup_path)
    if backup_record:
        record_path.write_text(json.dumps(backup_record, ensure_ascii=False), encoding='utf-8')
        return backup_record

    record_path.write_text(json.dumps({}, ensure_ascii=False), encoding='utf-8')
    return {}


def save_record(country, record):
    from django.conf import settings

    record_path = Path(settings.MEDIA_ROOT) / country / 'record.json'
    record_path.parent.mkdir(parents=True, exist_ok=True)
    record_path.write_text(json.dumps(record, ensure_ascii=False), encoding='utf-8')

def crop_img(file_path):
    img = Image.open(file_path)
    background = Image.new('RGB',img.size,(255,255,255))
    background.paste(img,mask=img.split()[3])
    background = background.convert('1')
    dynamic_path = file_path.replace('static','dynamic')
    dynamic_path = dynamic_path.replace('png','txt')
    with open(dynamic_path,'r',encoding='utf-8') as f:
        lines = f.readlines()[1:] # 第一行是x y pressure timestamp，不用要
        lines = list(map(lambda x:x.strip('\n'), lines))
        info_dict = {
            'x':[float(i.split()[0]) for i in lines],
            'y':[float(i.split()[1]) for i in lines]
        }
    xmin = int(min(info_dict['x'])) - 5
    ymin = int(min(info_dict['y'])) - 5
    xmax = int(max(info_dict['x'])) + 5
    ymax = int(max(info_dict['y'])) + 5
    box = (xmin,ymin,xmax,ymax)
    background = background.crop(box)
    return background

def generate_dynamic_trajectory(file_path):
    file_name = file_path.split('/')[-1].split('.')[0]
    # file_path = file_path.replace('mp4','txt')
    file_path = file_path.replace('static','dynamic')
    save_path = '/'.join(file_path.split('/')[:-1])
    save_path = save_path.replace('dynamic','video')
    os.makedirs(save_path,exist_ok=True)
    save_file_path = os.path.join(save_path,f'{file_name}.mp4')
    # if os.path.exists(save_file_path):
    #     return save_file_path
    with open(file_path,'r',encoding='utf-8') as f:
        lines = f.readlines()
        lines = lines[1:]
        lines = [l.strip() for l in lines]
    lines = [list(map(lambda x:float(x),l.split())) for l in lines]
    points = np.array(lines)
    xmin = np.min(points[:, 0]) - 5
    xmax = np.max(points[:, 0]) + 5
    ymin = np.min(points[:, 1])
    ymax = np.max(points[:, 1])
    time_interval = (points[-1,-1] - points[0,-1]) / 1000 # 这是时间
    W = xmax - xmin + 1
    H = ymax - ymin + 1
    height = 400
    width = min(int(height * W / H),1900) # 不限制在这个宽度就出错

    img = np.ones((height, width), np.uint8) * 255
    img_pressure = np.ones((height, width), np.uint8) * 255
    print(width,height)
    # fps = 60  # 视频帧率
    fps = max(int((len(points) - 1) / time_interval / 2),100)
    print('fps',fps)
    size = (width, height)  # 需要转为视频的图片的尺寸
    video = cv.VideoWriter(save_file_path, cv.VideoWriter_fourcc(*'mp4v'), fps, size, isColor=False)

    def to_real(x, y):
        x = int((x - xmin) / W * width) # (x - xmin) / W * height * W / H = (x - xmin) / H * height
        y = int((y - ymin) / H * height)
        return x, y

    stroke_num = int(max(points[:,-2]))
    points = [list(filter(lambda x:int(x[-2]) == i,points)) for i in range(stroke_num + 1)]
    for ps in points:
        ps = np.asarray(ps)
        for i in range(len(ps) - 1):
            x_i, y_i, p_i = ps[i,:3]
            x_i_1, y_i_1, p_i_1 = ps[i + 1,:3]
            cv.line(img, to_real(x_i, y_i), to_real(x_i_1, y_i_1), 0, 4, lineType=cv.LINE_AA)
            thickness = int(12 * math.pow(p_i_1, 1.2))
            cv.line(img_pressure, to_real(x_i, y_i), to_real(x_i_1, y_i_1), 0, thickness if thickness > 0 else 1, lineType=cv.LINE_AA)
            video_img = img_pressure.copy()
            # video_img2 = img_pressure.copy()
            # video_img3 = img_pressure.copy()
            cv.circle(video_img, to_real(x_i_1, y_i_1), 13, 192, -1)
            # cv.circle(video_img2, to_real(x_i_1, y_i_1), 13, 0, -1)
            # cv.circle(video_img3, to_real(x_i_1, y_i_1), 13, 255, -1) # RGB的操作
            # cv.putText(video_img, f'{i}', to_real(x_i_1, y_i_1), cv.FONT_HERSHEY_SIMPLEX, 2, 122, 4)
            # video.write(cv.merge([video_img,video_img2,video_img3]))
            video.write(video_img)
    video.release()
    return save_file_path

def check_imitation_finish1(path='media/China/2024-4-24/蔡旭东'):
    # cur_user_date = record[cur_user_name][-1][0]
    directories = glob.glob(f'{path}/*/*')
    directories = list(filter(lambda x:'forged' in x,directories))
    print('directories:',directories)
    flag = True
    names = ['phone_number_forged','random_number_forged','random_phone_number_forged','signature_forged']
    for n in names:
        if len(list(filter(lambda x:n in x,directories))) < 2:
            flag = False
            print('here')
    for i in directories:
        file_num = len(os.listdir(f'{i}/dynamic'))
        # print(i,file_num,'dynamic')
        if file_num != 11 and file_num != 6:
            flag = False
            print('dynamic files less')
        file_num = len(os.listdir(f'{i}/static'))
        # print(i,file_num,'static')
        if file_num != 10 and file_num != 5:
            flag = False
            print('static files less')
    print(flag)
    return flag

if __name__ == '__main__':
    check_imitation_finish1()

# ssh -NR 0.0.0.0:8642:localhost:5050 root@121.41.49.212
# watch -n 60 "wget http://121.41.49.212:8642/admin/login/?next=/admin/"
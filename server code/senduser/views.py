from django.shortcuts import render
from django.http import JsonResponse,HttpResponse,Http404,FileResponse
from django.conf import settings
from django.views.decorators.csrf import csrf_exempt,csrf_protect,ensure_csrf_cookie
from django.utils.decorators import method_decorator
from django.views.decorators.http import require_http_methods,require_GET,require_POST
from wsgiref.util import FileWrapper
from django.http import StreamingHttpResponse
import os,json,io,sys,shutil
from filelock import FileLock

from utils import load_record, save_record

@require_POST
@csrf_exempt
def send_user_name(request):
    if request.method == 'POST':
        cur_user_name = request.POST.get('cur_user_name','')
        cur_date = request.POST.get('cur_date','')
        country = request.POST.get('country','')
        # with FileLock(f'{settings.MEDIA_ROOT}/{country}/record.json.lock'):
        #     with open(f'{settings.MEDIA_ROOT}/{country}/record.json','r',encoding='utf-8') as f:
        #         record = json.load(f)
        lock = FileLock(f'{settings.MEDIA_ROOT}/{country}/record.json.lock')
        with lock:
            record = load_record(country)
            if record.get(cur_user_name) is None:
                record[cur_user_name] = [[cur_date,'False',0]] # 第一个是日期，第二个是是否已经被模仿了
                # record[user_name] = {'date':date,'forged':'False'}
                os.makedirs(f'{settings.MEDIA_ROOT}/{country}/{cur_date}/{cur_user_name}',exist_ok=True)
            else:
                idx = record[cur_user_name][-1][-1]
                record[cur_user_name].append([cur_date,'False',idx + 1])
                copy_folder(cur_user_name,cur_date,country,idx)
            save_record(country, record)
        return JsonResponse({'message':'send user successfully'})

def copy_folder(cur_user_name,cur_date,country,idx):
    src_path = f'{settings.MEDIA_ROOT}/{country}/{cur_date}/{cur_user_name}'
    tgt_path = f'{settings.MEDIA_ROOT}/{country}/{cur_date}/{cur_user_name}-{idx}'
    if os.path.exists(src_path):
        shutil.copytree(src_path,tgt_path,dirs_exist_ok=True)
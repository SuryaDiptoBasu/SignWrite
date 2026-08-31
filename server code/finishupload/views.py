from django.shortcuts import render
from django.http import JsonResponse,HttpResponse,Http404,FileResponse
from django.conf import settings
from django.views.decorators.csrf import csrf_exempt,csrf_protect,ensure_csrf_cookie
from django.utils.decorators import method_decorator
from django.views.decorators.http import require_http_methods,require_GET,require_POST
from wsgiref.util import FileWrapper
from django.http import StreamingHttpResponse
import os,json,io,sys,glob
from filelock import FileLock

from utils import load_record, save_record

@csrf_exempt
# @method_decorator(ensure_csrf_cookie)
def send_finish(request):
    if request.method == 'POST':
        cur_user_name = request.POST.get('cur_user_name','')
        cur_imitated_user_name = request.POST.get('cur_imitated_user_name','')
        country = request.POST.get('country','')

        lock = FileLock(f'{settings.MEDIA_ROOT}/{country}/record.json.lock')
        with lock:
            record = load_record(country)
            # flag = check_imitation_finish(record,country,cur_imitated_user_name)
            flag = check_imitation_finish1(record,country,cur_user_name)
            if flag:
                record[cur_imitated_user_name][-1][1] = f'Imitation Done by "{cur_user_name}"'
            else:
                record[cur_imitated_user_name][-1][1] = f'Imitation Wrong in "{cur_user_name}"'
            save_record(country, record)
    return JsonResponse({'message': 'Finishing message sent'})

def check_imitation_finish(record,country,cur_imitated_user_name):
    cur_imitated_user_date = record[cur_imitated_user_name][-1][0]
    directories = glob.glob(f'{settings.MEDIA_ROOT}/{country}/{cur_imitated_user_date}/{cur_imitated_user_name}/*/*')
    directories = list(filter(lambda x:'forged' in x,directories))
    print('directories:',directories)
    flag = True
    names = ['phone_number_forged','random_number_forged','random_phone_number_forged','signature_forged']
    for n in names:
        if len(list(filter(lambda x:n in x,directories))) < 2:
            flag = False
    if not flag:
        return flag
    for i in directories:
        file_num = len(os.listdir(f'{i}/dynamic'))
        if file_num != 11 and file_num != 10:
            flag = False
        file_num = len(os.listdir(f'{i}/static'))
        if file_num != 10 and file_num != 9:
            flag = False
    print(flag)
    return flag

def check_imitation_finish1(record,country,cur_user_name):
    cur_user_date = record[cur_user_name][-1][0]
    directories = glob.glob(f'{settings.MEDIA_ROOT}/{country}/{cur_user_date}/{cur_user_name}/*/*')
    directories = list(filter(lambda x:'forged' in x,directories))
    print('directories:',directories)
    flag = True
    names = ['phone_number_forged','random_number_forged','random_phone_number_forged','signature_forged']
    for n in names:
        if len(list(filter(lambda x:n in x,directories))) < 2:
            flag = False
    if not flag:
        return flag
    for i in directories:
        file_num = len(os.listdir(f'{i}/dynamic'))
        # print(i,file_num,'dynamic')
        if file_num != 11 and file_num != 6:
            flag = False
        file_num = len(os.listdir(f'{i}/static'))
        # print(i,file_num,'static')
        if file_num != 10 and file_num != 5:
            flag = False
    print(flag)
    return flag
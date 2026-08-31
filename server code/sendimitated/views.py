from django.shortcuts import render
from django.http import JsonResponse,HttpResponse,Http404,FileResponse
from django.conf import settings
from django.views.decorators.csrf import csrf_exempt,csrf_protect,ensure_csrf_cookie
from django.utils.decorators import method_decorator
from django.views.decorators.http import require_http_methods,require_GET,require_POST
from wsgiref.util import FileWrapper
from django.http import StreamingHttpResponse
import os,json,io,sys
from filelock import FileLock

from utils import load_record, save_record

@require_POST
@csrf_exempt
def send_imitated_name(request):
    if request.method == 'POST':
        cur_user_name = request.POST.get('cur_user_name','')
        cur_imitated_user_name = request.POST.get('cur_imitated_user_name','')
        cur_imitated_user_date = request.POST.get('cur_imitated_user_date','')
        country = request.POST.get('country','')
        with FileLock(f'{settings.MEDIA_ROOT}/{country}/record.json.lock'):
            record = load_record(country)
        print(record)
        # noforgery_list = dict(filter(lambda x:x[1][1] == 'False',record.items()))
        # noforgery_list = dict(filter(lambda x:x[0] != cur_user_name,noforgery_list.items()))
        if record.get(cur_imitated_user_name,None) is None:
            return JsonResponse({'message':'No this user'})
        if record[cur_imitated_user_name][-1][1] != 'False':
            return JsonResponse({'message':f'current status for writer {cur_imitated_user_name} is [{record[cur_imitated_user_name][-1][1]}]'})
        if record[cur_imitated_user_name][-1][0] != cur_imitated_user_date:
            return JsonResponse({'message':f'date not matched'})
        record[cur_imitated_user_name][-1][1] = f'Ongoing by "{cur_user_name}"'
        with FileLock(f'{settings.MEDIA_ROOT}/{country}/record.json.lock'):
            save_record(country, record)
        return JsonResponse({'message':'True'})
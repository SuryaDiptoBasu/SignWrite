from django.shortcuts import render
from django.http import JsonResponse,HttpResponse,Http404,FileResponse
from django.conf import settings
from django.views.decorators.csrf import csrf_exempt,csrf_protect,ensure_csrf_cookie
from django.utils.decorators import method_decorator
from django.views.decorators.http import require_http_methods,require_GET,require_POST
import os,json,io,sys,shutil
from filelock import FileLock

@require_POST
@csrf_exempt
def send_password(request):
    if request.method == 'POST':
        password = request.POST.get('password','')
        with FileLock(f'{settings.MEDIA_ROOT}/password.json.lock'):
            with open(f'{settings.MEDIA_ROOT}/password.json','r',encoding='utf-8') as f:
                pwd = json.load(f)
            print('pwd:',pwd)
        if password in pwd:
            return JsonResponse({'status':'successful'})
        else:
            return JsonResponse({'status':'failed'})
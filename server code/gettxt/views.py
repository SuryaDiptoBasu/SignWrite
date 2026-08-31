from django.shortcuts import render
from django.http import JsonResponse,HttpResponse,Http404,FileResponse
from django.conf import settings
from django.views.decorators.csrf import csrf_exempt,csrf_protect,ensure_csrf_cookie
from django.utils.decorators import method_decorator
from django.views.decorators.http import require_http_methods,require_GET,require_POST
import os,json,io,sys

# @require_http_methods(["GET"])
@require_GET
def get_txt(request):
    file_path = request.GET.get('file_path','')
    filepath = os.path.join(settings.MEDIA_ROOT,file_path)
    filepath = filepath.replace('static','dynamic')
    print('get_txt',filepath)
    # 检查文件是否存在
    if not os.path.exists(filepath):
        raise Http404

    f = open(filepath,'rb')
    res = FileResponse(f)
    return res
from django.shortcuts import render
from django.http import JsonResponse,HttpResponse,Http404,FileResponse
from django.conf import settings
from django.views.decorators.csrf import csrf_exempt,csrf_protect,ensure_csrf_cookie
from django.utils.decorators import method_decorator
from django.views.decorators.http import require_http_methods,require_GET,require_POST
from wsgiref.util import FileWrapper
from django.http import StreamingHttpResponse
import os,json,io,sys
import numpy as np
sys.path.append('..')
from utils import generate_dynamic_trajectory,crop_img

# @require_http_methods(["GET"])
@require_GET
def get_genuine_image(request):
    file_path = request.GET.get('file_path','')
    filepath = os.path.join(settings.MEDIA_ROOT,file_path)

    # 检查文件是否存在
    if not os.path.exists(filepath):
        raise Http404
    
    img = crop_img(filepath) # 读取和裁剪一起搞了
    print(filepath)
    img_buffer = io.BytesIO()
    img.save(img_buffer,format='PNG')

    # 返回文件响应
    return HttpResponse(img_buffer.getvalue(),content_type='image/png')
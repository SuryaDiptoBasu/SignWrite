from django.shortcuts import render
from django.http import JsonResponse,HttpResponse,Http404,FileResponse
from django.conf import settings
from django.views.decorators.csrf import csrf_exempt,csrf_protect,ensure_csrf_cookie
from django.utils.decorators import method_decorator
from django.views.decorators.http import require_http_methods,require_GET
from wsgiref.util import FileWrapper
from django.http import StreamingHttpResponse
import os,json,io,sys
sys.path.append('..')
from utils import generate_dynamic_trajectory

@require_GET
def get_video(request): # 和图片的file_path是一样的，只是后缀不同
    video_path = request.GET.get('video_path','')
    video_path = os.path.join(settings.MEDIA_ROOT,video_path)
    video_path = generate_dynamic_trajectory(video_path)
    try:
        video_file = open(video_path,'rb')
        response = StreamingHttpResponse(FileWrapper(video_file), content_type='video/mp4')
        response['Content-Length'] = os.path.getsize(video_path)
        return response
    except FileNotFoundError:
        return JsonResponse({'error': 'Video not found'}, status=404)
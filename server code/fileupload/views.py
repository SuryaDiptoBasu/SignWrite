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
from filelock import FileLock
sys.path.append('..')
from utils import generate_dynamic_trajectory,crop_img

@csrf_exempt
# @method_decorator(ensure_csrf_cookie)
def upload_file(request):
    if request.method == 'POST' and request.FILES['file']:
        file = request.FILES['file']
        file_path = request.POST.get('file_path','')
        file_dir = os.path.join(settings.MEDIA_ROOT,file_path)
        print(file_path,file_dir)
        os.makedirs(file_dir,exist_ok=True)
        # 保存文件到服务器
        # print(uploaded_file.name)
        with open(os.path.join(file_dir,file.name),'wb+') as destination:
            for chunk in file.chunks():
                destination.write(chunk)
        
        # country = file_path.split('/')[0]
        # lock = FileLock(f'{settings.MEDIA_ROOT}/{country}/record.json.lock')
        # with lock:
        #     if not os.path.exists(f'{settings.MEDIA_ROOT}/{country}/record.json'):
        #         with open(f'{settings.MEDIA_ROOT}/{country}/record.json','w',encoding='utf-8') as f:
        #             json.dump({},f)

        #     with open(f'{settings.MEDIA_ROOT}/{country}/record.json','r',encoding='utf-8') as f:
        #         record = json.load(f)
        #     date = file_path.split('/')[1]
        #     user_name = file_path.split('/')[2]
        #     if record.get(user_name) is None:
        #         record[user_name] = [[date,'False',0]] # 第一个是日期，第二个是是否已经被模仿了
        #         # record[user_name] = {'date':date,'forged':'False'}
        #     else:
        #         idx = record[user_name][-1][-1]
        #         record[user_name].append([date,'False',idx + 1])
        #     with open(f'{settings.MEDIA_ROOT}/{country}/record.json','w',encoding='utf-8') as f:
        #         f.write(json.dumps(record,ensure_ascii=False)) # 不用indent就好

        # 根据文件类型执行不同的操作
        if file.name.endswith('.txt'):
            # 处理文本文件
            return JsonResponse({'message': 'Text file uploaded successfully'})
        elif file.name.endswith('.json'):
            # 处理 JSON 文件
            return JsonResponse({'message': 'JSON file uploaded successfully'})
        else:
            # 其他类型的文件
            return JsonResponse({'message': 'File uploaded successfully'})
    return JsonResponse({'message': 'Upload file done'})

# # @require_http_methods(["GET"])
# @require_GET
# def get_imitated(request):
#     print("get_imitated:",request)
#     cur_user_name = request.GET.get('cur_user_name','')
#     with open(f'{settings.MEDIA_ROOT}/record.json','r',encoding='utf-8') as f:
#         record = json.load(f)
#     noforgery_list = dict(filter(lambda x:x[1][1] == False,record.items()))
#     noforgery_list = dict(filter(lambda x:x[0] != cur_user_name,noforgery_list.items()))
#     print(noforgery_list)
#     if len(noforgery_list) == 0:
#         return JsonResponse({'current imitated user':'None',
#                              'date of imitated user':'None'})
#     else:
#         writer = np.random.choice(list(noforgery_list.keys()),size=1)[0]
#         return JsonResponse({'current imitated user':writer,
#                              'date of imitated user':noforgery_list[writer][0]})

# # @require_http_methods(["GET"])
# @require_GET
# def get_genuine_image(request, file_path):
#     filepath = os.path.join(settings.MEDIA_ROOT,file_path)

#     # 检查文件是否存在
#     if not os.path.exists(filepath):
#         raise Http404
    
#     img = crop_img(file_path) # 读取和裁剪一起搞了
#     img_buffer = io.BytesIO()
#     img.save(img_buffer,format='PNG')

#     # 返回文件响应
#     return HttpResponse(img_buffer.getvalue(),content_type='image/png')

# @csrf_exempt
# @require_http_methods(["GET"])
# def get_video(request, online_series_path): # 和图片的file_path是一样的，只是后缀不同
#     # video_path = os.path.join(VIDEO_ROOT, video_model.video.name)
#     video_path = generate_dynamic_trajectory(online_series_path)
#     try:
#         video_file = open(video_path, 'rb')
#         response = StreamingHttpResponse(FileWrapper(video_file), content_type='video/mp4')
#         response['Content-Length'] = os.path.getsize(video_path)
#         return response
#     except FileNotFoundError:
#         return JsonResponse({'error': 'Video not found'}, status=404)
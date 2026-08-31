from django.shortcuts import render
from django.http import JsonResponse,HttpResponse,Http404,FileResponse
from django.conf import settings
from django.views.decorators.http import require_http_methods,require_GET,require_POST
import os,json,io,sys,glob
import numpy as np
from filelock import FileLock

from utils import load_record, save_record

# @csrf_exempt
# # @method_decorator(ensure_csrf_cookie)
# def upload_file(request):
#     if request.method == 'POST' and request.FILES['file']:
#         file = request.FILES['file']
#         file_path = request.POST.get('file_path','')
#         file_dir = os.path.join(settings.MEDIA_ROOT,file_path)
#         os.makedirs(file_dir,exist_ok=True)
#         # 保存文件到服务器
#         # print(uploaded_file.name)
#         with open(os.path.join(file_dir,file.name),'wb+') as destination:
#             for chunk in file.chunks():
#                 destination.write(chunk)
        
#         with open(f'{settings.MEDIA_ROOT}/record.json','r',encoding='utf-8') as f:
#             record = json.load(f)
#         date = file_path.split('/')[0]
#         user_name = file_path.split('/')[1]
#         if record.get(user_name) is None:
#             record[user_name] = [date,False] # 第一个是日期，第二个是是否已经被模仿了
#             # record[user_name] = {'date':date,'forged':'False'}
#         with open(f'{settings.MEDIA_ROOT}/record.json','w',encoding='utf-8') as f:
#             f.write(json.dumps(record,ensure_ascii=False)) # 不用indent就好

#         # 根据文件类型执行不同的操作
#         if file.name.endswith('.txt'):
#             # 处理文本文件
#             return JsonResponse({'message': 'Text file uploaded successfully'})
#         elif file.name.endswith('.json'):
#             # 处理 JSON 文件
#             return JsonResponse({'message': 'JSON file uploaded successfully'})
#         else:
#             # 其他类型的文件
#             return JsonResponse({'message': 'File uploaded successfully'})
#     return JsonResponse({'message': 'Upload file done'})

# @require_http_methods(["GET"])
@require_GET
def get_imitated(request):
    # print("get_imitated:",request)
    cur_user_name = request.GET.get('cur_user_name','')
    country = request.GET.get('country','')
    record = load_record(country)
    noforgery_list = dict(filter(lambda x:x[1][-1][1] == 'False',record.items()))
    noforgery_list = dict(filter(lambda x:x[0] != cur_user_name,noforgery_list.items()))
    print(noforgery_list)
    if len(noforgery_list) == 0:
        return JsonResponse({'current imitated user':'None',
                             'date of imitated user':'None'})
    else:
        writer = np.random.choice(list(noforgery_list.keys()),size=1)[0]
        record[writer][-1][1] = f'Ongoing by "{cur_user_name}"'
        with FileLock(f'{settings.MEDIA_ROOT}/{country}/record.json.lock'):
            save_record(country, record)
        return JsonResponse({'current imitated user':writer,
                             'date of imitated user':noforgery_list[writer][-1][0]})

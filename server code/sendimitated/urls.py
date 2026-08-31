from django.urls import path
from . import views
# from .views import upload_file,get_imitated,get_genuine_image
from django.conf.urls.static import static
from django.conf import settings

urlpatterns = [
    path('',views.send_imitated_name,name='send-imitated-name'),
    # path('', views.upload_file, name='upload-file'),
    # path('get-genuine-image',views.get_genuine_image,name='get-genuine-image'),
] #+ static(settings.MEDIA_URL,document_root=settings.MEDIA_ROOT)
# urlpatterns += path('resource', ResourceView.as_view())
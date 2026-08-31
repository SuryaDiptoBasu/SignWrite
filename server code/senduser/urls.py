from django.urls import path
from . import views
from django.conf.urls.static import static
from django.conf import settings

urlpatterns = [
    path('',views.send_user_name,name='send-user-name'),
    # path('', views.upload_file, name='upload-file'),
] #+ static(settings.MEDIA_URL,document_root=settings.MEDIA_ROOT)
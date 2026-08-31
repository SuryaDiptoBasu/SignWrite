from django.urls import path
from . import views
# from .views import upload_file,get_imitated,get_genuine_image
from django.conf.urls.static import static
from django.conf import settings

urlpatterns = [
    path('',views.get_video,name='get-video'),
]
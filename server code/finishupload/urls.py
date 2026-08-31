from django.urls import path
from . import views
from django.conf.urls.static import static
from django.conf import settings

urlpatterns = [
    # path('',views.get_imitated,name='get-imitated'),
    path('', views.send_finish, name='send-finish'),
    # path('get-genuine-image',views.get_genuine_image,name='get-image'),
] #+ static(settings.MEDIA_URL,document_root=settings.MEDIA_ROOT)
# urlpatterns += path('resource', ResourceView.as_view())
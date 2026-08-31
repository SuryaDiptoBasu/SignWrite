"""Acquisition URL Configuration

The `urlpatterns` list routes URLs to views. For more information please see:
    https://docs.djangoproject.com/en/3.2/topics/http/urls/
Examples:
Function views
    1. Add an import:  from my_app import views
    2. Add a URL to urlpatterns:  path('', views.home, name='home')
Class-based views
    1. Add an import:  from other_app.views import Home
    2. Add a URL to urlpatterns:  path('', Home.as_view(), name='home')
Including another URLconf
    1. Import the include() function: from django.urls import include, path
    2. Add a URL to urlpatterns:  path('blog/', include('blog.urls'))
"""
from django.contrib import admin
from django.urls import path,include

urlpatterns = [
    path('upload-file/',include('fileupload.urls')), # path路径要和Android那边的路径一样，比如大家都是upload-file，urls里面函数名字无所谓
    path('get-imitated/',include('imitation.urls')),
    path('send-imitated-name/',include('sendimitated.urls')),
    path('send-user-name/',include('senduser.urls')),
    path('send-password/',include('sendpassword.urls')),
    path('get-image/',include('getimage.urls')),
    path('get-txt/',include('gettxt.urls')),
    path('get-video/',include('getvideo.urls')),
    path('send-finish/',include('finishupload.urls')), # 这里是finishupload.urls的send-finish，和finishupload文件夹里面的urls是一样的，但是
    path('admin/', admin.site.urls), # finishupload的views的函数名可以不是send_finish，可以是receive_finish，但是send-finish一定是一样的
]

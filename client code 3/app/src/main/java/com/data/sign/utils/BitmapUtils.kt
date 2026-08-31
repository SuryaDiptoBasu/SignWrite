package com.data.sign.utils

import android.graphics.Bitmap
import java.io.File
import java.io.FileNotFoundException
import java.io.FileOutputStream
import java.io.IOException

object BitmapUtils {
    val FORMAT_JPG: String = "JPG"
    val FORMAT_PNG: String = "PNG"
    //缩放图片
    fun utils_createScaledBitmap(src:Bitmap,dstWidth: Int,dstHeight: Int):Bitmap?{
        if (dstHeight <= 0 || dstWidth <= 0) return null
        val dst:Bitmap = Bitmap.createScaledBitmap(src,dstWidth,dstHeight,false)
        if (src != dst){ //如果是不一样的，也就是缩放了，才回收，否则不回收
            src.recycle() //释放bitmap的原始像素数组
        }
        return dst
    }

    //保存图像到本地，bmp是原图，quality是压缩质量，format是格式，返回的是保存后图片的地址
    fun save_image(bmp: Bitmap?, quality: Int, save_path: String, file_name_prefix: String): String? {
        if (bmp == null) return null
        var fos: FileOutputStream? = null
        try {
            val save_dir = File(save_path)
            // if (!save_dir.exists()) save_dir.mkdirs() //mkdir()只能创建一层目录，mkdirs()可以有多层，这个可以不用，前面已经判断过
            val file_name = file_name_prefix + ".png"
            val compress_format = Bitmap.CompressFormat.PNG
            val file = File(save_dir,file_name)
            fos = FileOutputStream(file)
            bmp.compress(compress_format,quality,fos)
            fos.flush()
            fos.close()
            return file.absolutePath
        } catch (e:FileNotFoundException) {
            e.printStackTrace()
        } catch (e:Exception) {
            e.printStackTrace()
        } finally {
            if (fos != null) {
                try {
                    fos.close()
                } catch (e:IOException) {
                    e.printStackTrace()
                }
            }
        }
        return null
    }
}
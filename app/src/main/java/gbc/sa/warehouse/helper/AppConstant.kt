package gbc.sa.warehouse.helper

import android.app.ProgressDialog
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.drawable.ColorDrawable
import android.media.CamcorderProfile.QUALITY_LOW
import android.net.Uri
import android.os.Environment
import android.provider.MediaStore
import android.util.Base64
import android.util.Log
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentManager
import gbc.sa.warehouse.R
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.io.OutputStream
import java.util.Locale


object AppConstants
{

//    // urls
//    var BASE_URL = "https://modiestate.com/api/v1/Authenticate/"
//    var IMG_URL = "https://modiestate.com/images/"
//
//    // API
//    const val LOGIN_API = "login-user"
//    const val LOGIN_WITH_OTP_API = "login-user-with-otp"
//    const val PROPERTY_LIST_API = "property/list"
//    const val PROPERTY_CHANGE_STATUS_API = "property/change_status"
//    const val PROPERTY_CHANGE_LATLONG_API = "property/updatelatlang"
//
//
//
//    const val CUSTOMER_DETAILS_LIST_API = "customerDetailsSet"
//    const val MATERIALS_LIST_API = "materailsSet"
//    const val PRODUCT_AVAILABLE_API = "productAvailableSet"
//    const val MATERIAL_SET_API = "materailsSet"
//    const val IMAGE_SET_API = "zimagesSet"
//
//    // constants
//    const val USER_ID = "user_id"
//    const val USER_NAME = "user_name"
//    const val IS_LOGIN = "is_login"
//    const val USER_DETAILS = "user_details"
//    const val API_TOKEN = "token"
//    const val IS_SHOW = "is_show"
//    const val IS_SET_LANGUAGE = "is_set_language"
//
//    const val LATITUDE = "latitude"
//    const val LONGITUDE = "longitude"
//
//    var CAMERA_REQESTCODE = 2404
//    var dialog: ProgressDialog? = null
//
//    const val QUALITY_LOW = 20
//    const val QUALITY_MEDIUM = 40
//    const val QUALITY_HIGH = 80

    fun loadFragmentFull(manager: FragmentManager?, fragment1: Fragment?, tag: String?) {
        if (manager != null) {
            val ft = manager.beginTransaction()
            ft.add(R.id.frame_full, fragment1!!, tag).addToBackStack(null).commitAllowingStateLoss()
        }
    }
    private const val FILE_CAMERA_LOCATION = "/DCIM/Camera"

    fun getFileFromUri(context: Context, uri: Uri?): File? {
        var file: File? = null
        try {
            val bitmap = MediaStore.Images.Media.getBitmap(context.contentResolver, uri)
            val path = context.filesDir.absolutePath + File.separator + "default"
            var outFile: OutputStream? = null
            file = File(path, "tmp" + System.currentTimeMillis() + "kdahtest.jpg")
            if (!file.parentFile.exists()) {
                file.parentFile.mkdirs()
            }
            if (!file.exists()) {
                file.createNewFile()
            }
            outFile = FileOutputStream(file)
            bitmap.compress(Bitmap.CompressFormat.JPEG, 30, outFile)
            outFile.flush()
            outFile.close()
        } catch (e: Exception) {
            Log.d("DATA", e.message!!)
        }
        return file
    }


//    fun showProgressDialog(context: Context?) {
//        dialog = ProgressDialog(context)
//        dialog!!.getWindow()!!.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
//        dialog!!.setIndeterminate(true)
//        dialog!!.setCanceledOnTouchOutside(false)
//        dialog!!.setCancelable(false)
//        dialog!!.show()
//        dialog!!.setContentView(R.layout.custom_progress)
//    }
//
//    fun hideProgressDialog() {
//        if (dialog != null && dialog!!.isShowing()) dialog!!.dismiss()
//    }

    @Throws(IOException::class)
    fun imageToBase64(context: Context?, path: String?, quality: Int, recycle: Boolean): String? {
        val image: Bitmap
        image = if (quality == QUALITY_LOW)
        {
            getImageBitmap(context,path,quality)!!
        }
        else {
            getBitmap(context, path, quality)!!
        }
        return bitmapToBase64(image, false, recycle)
    }

    fun bitmapToBase64(image: Bitmap, isPNG: Boolean, recycle: Boolean): String? {
        val byteArrayOutputStream = ByteArrayOutputStream()
        if (isPNG) {
            image.compress(Bitmap.CompressFormat.PNG, 100, byteArrayOutputStream)
        } else {
            image.compress(Bitmap.CompressFormat.JPEG, 100, byteArrayOutputStream)
        }
        val byteArray = byteArrayOutputStream.toByteArray()
        if (recycle) {
            image.recycle()
        }
        return Base64.encodeToString(byteArray, Base64.DEFAULT)
    }

    @Throws(IOException::class)
    fun getBitmap(context: Context?, path: String?, quality: Int): Bitmap? {
        val file = File(path)
        val options = BitmapFactory.Options()

        options.inSampleSize = 2
        options.inScaled = false
        options.inJustDecodeBounds = false
        options.inPurgeable = false
        val image = BitmapFactory.decodeFile(file.absolutePath, options)
        if (!file.delete()) {

        }
        ////new stamp
        val workingBitmap = Bitmap.createBitmap(image)
        val stampedBitmap = workingBitmap.copy(Bitmap.Config.ARGB_8888, true)
        val canvas = Canvas(stampedBitmap)
        val paint = Paint()
        paint.color = Color.RED
        paint.textSize = 22f
        paint.textAlign = Paint.Align.RIGHT
        if (context != null) {
            removeFromGallery(context)
        }
        return stampedBitmap
    }

    private fun removeFromGallery(context: Context) {
        val bucketName = Environment.getExternalStorageDirectory()
            .toString() + FILE_CAMERA_LOCATION
        val bucketId = bucketName.lowercase(Locale.getDefault()).hashCode().toString()
        val projection = arrayOf(MediaStore.Images.Media.DATA)
        val selection = MediaStore.Images.Media.BUCKET_ID + " = ?"
        val selectionArgs = arrayOf(bucketId)
        val cursor = context.contentResolver.query(
            MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
            projection,
            selection,
            selectionArgs,
            null
        )
        if (cursor!!.moveToFirst()) {
            try {
                val dataColumn = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.DATA)
                do {
                    val path = cursor.getString(dataColumn)
                    val file = File(path)
                    if (!file.delete()) {

                    }
                } while (cursor.moveToNext())
            } catch (e: java.lang.Exception) {
                e.printStackTrace()
            }
        }
        cursor.close()
    }

    @Throws(IOException::class)
    fun getImageBitmap(context: Context?, path: String?, quality: Int): Bitmap? {
        val file = File(path)
        val options = BitmapFactory.Options()
        options.inJustDecodeBounds = true
        BitmapFactory.decodeFile(file.absolutePath, options)
        val ratio = options.outWidth.toFloat() / options.outHeight.toFloat()
        val isLandscape = options.outWidth > options.outHeight
        val width: Int
        val height: Int
        if (isLandscape) {
            width = quality * 15
            height = Math.round(width * ratio)
        } else {
            height = quality * 15
            width = Math.round(height * ratio)
        }
        var sampleSize = 1
        if (options.outWidth > options.outHeight) {
            sampleSize = Math.round(options.outHeight.toFloat() / height.toFloat())
        } else if (options.outHeight > options.outWidth) {
            sampleSize = Math.round(options.outWidth.toFloat() / width.toFloat())
        }
        options.inSampleSize = sampleSize
        options.inScaled = false
        options.inJustDecodeBounds = false
        options.inPurgeable = true
        val image = BitmapFactory.decodeFile(file.absolutePath, options)

        val workingBitmap = Bitmap.createBitmap(image)
        val stampedBitmap = workingBitmap.copy(Bitmap.Config.ARGB_8888, true)
        val canvas = Canvas(stampedBitmap)
        val paint = Paint()
        paint.color = Color.RED
        paint.textSize = 22f
        paint.textAlign = Paint.Align.RIGHT
        return stampedBitmap
    }

    fun getDistanceFromLatLonInKm(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val R = 6371
        val dLat = deg2rad(lat2 - lat1)  // deg2rad below
        val dLon = deg2rad(lon2 - lon1)
        val a = Math.sin(dLat / 2) * Math.sin(dLat / 2) +
                    Math.cos(deg2rad(lat1)) * Math.cos(deg2rad(lat2)) *
                    Math.sin(dLon / 2) * Math.sin(dLon / 2)
        val c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a))
        val d = R * c
        return d
    }

    fun deg2rad(deg: Double): Double {
        return deg * (Math.PI / 180)
    }



//    fun distance(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
//        val theta = lon1 - lon2
//        var dist = (Math.sin(deg2rad(lat1))
//                * Math.sin(deg2rad(lat2))
//                + (Math.cos(deg2rad(lat1))
//                * Math.cos(deg2rad(lat2))
//                * Math.cos(deg2rad(theta))))
//        dist = Math.acos(dist)
//        dist = rad2deg(dist)
//        dist = dist * 60 * 1.1515
//        return dist
//    }
//
//    private fun deg2rad(deg: Double): Double {
//        return deg * Math.PI / 180.0
//    }
//
//    private fun rad2deg(rad: Double): Double {
//        return rad * 180.0 / Math.PI
//    }
}
package gbc.sa.warehouse.utils


import android.app.Activity
import android.app.ProgressDialog
import android.content.Context
import android.os.Build
import gbc.sa.warehouse.R

class LoadingSpinner {
    private val context: Context

    private var progressDialog: ProgressDialog? = null

    constructor(context: Context) {
        this.context = context
        try {
            progressDialog = ProgressDialog(context)

            progressDialog!!.setProgressStyle(ProgressDialog.STYLE_SPINNER)
            progressDialog!!.setIndeterminate(true)
            progressDialog!!.setCancelable(false)
            progressDialog!!.setCanceledOnTouchOutside(false)

            progressDialog!!.setMessage(context.getString(R.string.loading))
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    constructor(context: Context, message: String?) {
        this.context = context
        try {
            progressDialog = ProgressDialog(context)

            progressDialog!!.setProgressStyle(ProgressDialog.STYLE_SPINNER)
            progressDialog!!.setIndeterminate(true)
            progressDialog!!.setCancelable(false)
            progressDialog!!.setCanceledOnTouchOutside(false)

            progressDialog!!.setMessage(message)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    val isShowing: Boolean
        get() = progressDialog!!.isShowing()

    fun show() {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN_MR1) {
                if ((context as Activity).isDestroyed()) return
            }
            (context as Activity).runOnUiThread(object : Runnable {
                override fun run() {
                    try {
                        if (progressDialog != null) progressDialog!!.show()
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }
            })
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun hide() {
        try {
            (context as Activity).runOnUiThread(object : Runnable {
                override fun run() {
                    if (progressDialog != null) progressDialog!!.dismiss()
                }
            })
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
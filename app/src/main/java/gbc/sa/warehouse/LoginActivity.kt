package gbc.sa.warehouse

import android.Manifest
import android.content.Intent
import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.view.WindowCompat
import com.google.gson.Gson
import com.google.gson.JsonObject
import com.google.gson.reflect.TypeToken
import gbc.sa.warehouse.databinding.ActivityLoginBinding
import gbc.sa.warehouse.models.RouteModel
import gbc.sa.warehouse.restAPI.App
import gbc.sa.warehouse.restAPI.ServiceGenerator
import gbc.sa.warehouse.restAPI.UrlBuilder
import gbc.sa.warehouse.utils.LoadingSpinner
import gbc.sa.warehouse.utils.Settings
import gbc.sa.warehouse.utils.UtilApp
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class LoginActivity : AppCompatActivity() {

    lateinit var binding: ActivityLoginBinding

    private var isPasswordVisible = false

    private var progressDialog: LoadingSpinner? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val primaryColor = ContextCompat.getColor(this, R.color.primaryColor)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(primaryColor)
        )
        WindowCompat.getInsetsController(window, window.decorView).isAppearanceLightStatusBars = false

        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        getPermission()
        progressDialog = LoadingSpinner(this@LoginActivity)

        setAppInfo()

        binding.btnBack.setOnClickListener {
            finish()
        }
        binding.layoutRoleBadge.setOnClickListener {
            finish()
        }
        binding.btnLogin.setOnClickListener {
            callLoginAPI()
        }
    }


    private fun setAppInfo() {
        val role = Settings.getUserRole()
        val isForklift = role == App.ROLE_FORKLIFT

        if (isForklift) {
            binding.tvRoleBadgeTitle.text = App.ROLE_FORKLIFT
            binding.ivRoleBadgeIcon.setImageResource(R.drawable.ic_forklift)
            binding.layoutRoleBadge.setBackgroundResource(R.drawable.bg_badge_teal)
            binding.tvRoleBadgeTitle.setTextColor(ContextCompat.getColor(this, R.color.primaryColorDark))
            binding.ivRoleBadgeIcon.setColorFilter(ContextCompat.getColor(this, R.color.primaryColorDark))
            binding.tvLoginSubtitle.text = getString(R.string.signin_forklift_subtitle)
            binding.layoutSalesOffice.visibility = View.GONE
        } else {
            binding.tvRoleBadgeTitle.text = App.ROLE_SHOPKEEPER
            binding.ivRoleBadgeIcon.setImageResource(R.drawable.ic_shopkeeper)
            binding.layoutRoleBadge.setBackgroundResource(R.drawable.bg_badge_purple)
            binding.tvRoleBadgeTitle.setTextColor(ContextCompat.getColor(this, R.color.primary))
            binding.ivRoleBadgeIcon.setColorFilter(ContextCompat.getColor(this, R.color.primary))
            binding.tvLoginSubtitle.text = getString(R.string.signin_shopkeeper_subtitle)
            binding.layoutSalesOffice.visibility = View.VISIBLE
//            binding.etSalesOffice.setText("1101")
        }

//        binding.edtUserId.setText("nagarjuna")
//        binding.edtPswd.setText("Nagarjuna@123456789")

        var pInfo: PackageInfo? = null
        try {
            pInfo = packageManager.getPackageInfo(packageName, 0)
        } catch (e: PackageManager.NameNotFoundException) {
            e.printStackTrace()
        }
        val sb = StringBuilder()
        sb.append("App Ver:")
        if (pInfo != null) {
            sb.append("${pInfo.versionName}.${pInfo.versionCode}")
        }
        sb.append("\t \t")
        sb.append("Build:")
        sb.append(App.ENVIRONMENT)
//        binding.tvAppInfo.text = sb.toString()
    }

    private fun callLoginAPI() {
        val isForklift = Settings.getUserRole() == App.ROLE_FORKLIFT

        val salesOffice = if (isForklift) "1101" else binding.etSalesOffice.text.toString().trim()
        val username = binding.edtUserId.text.toString().trim()
        val password = binding.edtPswd.text.toString().trim()

        if (salesOffice.isEmpty()) {
            binding.etSalesOffice.error = getString(R.string.error_enter_sales_office)
            return
        }
        if (username.isEmpty()) {
            binding.edtUserId.error = getString(R.string.error_enter_sap_user_id)
            return
        }
        if (password.isEmpty()) {
            binding.edtPswd.error = getString(R.string.error_enter_password)
            return
        }
        // Save for Basic Authentication
        Settings.setString(App.USERNAME, username)
        Settings.setString(App.PASSWORD, password)
        Settings.setString(App.SALES_OFFICE, salesOffice)

        progressDialog!!.show()

        val map = HashMap<String?, String?>()
        map.put(App.PARAMS_VKBUR, salesOffice)
        val url: String? = UrlBuilder.build(App.LOGIN, null, map)

        val service = ServiceGenerator.createService(username, password)
        service.getAPICall(url!!)
            .enqueue(object : Callback<JsonObject> {

                override fun onResponse(call: Call<JsonObject>, response: Response<JsonObject>) {

                    if (response.isSuccessful && response.body() != null) {

                        try {
                            val arrRoute = Gson().fromJson(
                                response.body()?.get("d")?.asJsonObject
                                    ?.getAsJsonArray("results").toString(),
                                object : TypeToken<List<RouteModel>>() {}.type
                            ) as? List<RouteModel> ?: emptyList()

                            if (arrRoute.isNotEmpty()) {
                                Settings.setBoolean(App.IS_LOGIN, true)
                                Settings.setString(App.SALES_OFFICE, arrRoute[0].salesOffice ?: salesOffice)
                                Settings.setString(App.OFFICE_NAME, arrRoute[0].salesOfficeName)
                                Settings.setString(App.PLANT, "${arrRoute[0].plant} ${arrRoute[0].plantName}")
                                Settings.setString(App.STORAGE_LOCATION, "${arrRoute[0].storageLocation} ${arrRoute[0].storageLocationD}")

                                val json = Gson().toJson(arrRoute)
                                Settings.setString(App.ALLROUTE, json)

                                val targetActivity = if (isForklift) ForkliftActivity::class.java else MainActivity::class.java

                                val intent = Intent(this@LoginActivity, targetActivity)
                                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                                startActivity(intent)
                                finish()
                            } else {
                                val msg = if (isForklift) getString(R.string.error_login_credentials) else getString(R.string.error_no_route)
                                UtilApp.displayAlert(this@LoginActivity, msg)
                            }
                        } catch (e: Exception) {
                            Log.e("Msg", e.message ?: "")
                        }

                        progressDialog!!.hide()
                    }
                    else {
                        progressDialog!!.hide()
                        Toast.makeText(this@LoginActivity, getString(R.string.login_failed), Toast.LENGTH_SHORT).show()
                    }
                }

                override fun onFailure(call: Call<JsonObject>, t: Throwable) {
                    progressDialog!!.hide()
                    Toast.makeText(this@LoginActivity, t.message ?: getString(R.string.something_went_wrong), Toast.LENGTH_LONG).show()
                    Log.e("LOGIN_ERROR", t.toString())
                }
            })
    }

    val PERMISSION_REQUEST_CODE: Int = 112

    fun getPermission() {
        try {
            if (Build.VERSION.SDK_INT > 32) {
                ActivityCompat.requestPermissions(this,
                    arrayOf<String>(
                        Manifest.permission.POST_NOTIFICATIONS,
                        Manifest.permission.BLUETOOTH_CONNECT
                    ),
                    PERMISSION_REQUEST_CODE
                )
            }
        } catch (e: java.lang.Exception) {
        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<String?>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)

        when (requestCode) {
            PERMISSION_REQUEST_CODE -> {
                // If request is canceled, the result arrays are empty.
                if (grantResults.size > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                    // allow
                } else {
                    //deny
                    finish()
                }
                return
            }
        }
    }
}

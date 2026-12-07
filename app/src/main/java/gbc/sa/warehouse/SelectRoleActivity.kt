package gbc.sa.warehouse

import android.content.Intent
import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.WindowCompat
import gbc.sa.warehouse.databinding.ActivitySelectRoleBinding
import gbc.sa.warehouse.restAPI.App
import gbc.sa.warehouse.utils.Settings

class SelectRoleActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySelectRoleBinding
    private var selectedRole: String = App.ROLE_SHOPKEEPER

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val primaryColor = ContextCompat.getColor(this, R.color.primaryColor)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(primaryColor)
        )
        WindowCompat.getInsetsController(window, window.decorView).isAppearanceLightStatusBars = false

        binding = ActivitySelectRoleBinding.inflate(layoutInflater)
        setContentView(binding.root)

        initViews()
        setAppInfo()
    }

    override fun onResume() {
        super.onResume()
        // Sync role if previously saved
        val savedRole = Settings.getUserRole()
        if (savedRole.isNotEmpty()) {
            selectedRole = savedRole
        }
        updateRoleUI(selectedRole)
    }

    private fun initViews() {
        // Pre-select saved role or default to Shopkeeper
        selectedRole = Settings.getUserRole()
        updateRoleUI(selectedRole)

        binding.cardShopkeeper.setOnClickListener {
            selectRole(App.ROLE_SHOPKEEPER)
        }

        binding.cardForklift.setOnClickListener {
            selectRole(App.ROLE_FORKLIFT)
        }

        binding.btnContinue.setOnClickListener {
            saveRoleAndProceed()
        }
    }

    private fun selectRole(role: String) {
        selectedRole = role
        updateRoleUI(role)
    }

    private fun updateRoleUI(role: String) {
        val isShopkeeper = role == App.ROLE_SHOPKEEPER

        if (isShopkeeper) {
            binding.cardShopkeeper.setBackgroundResource(R.drawable.bg_role_card_selected)
            binding.ivRadioShopkeeper.setImageResource(R.drawable.ic_radio_checked)

            binding.cardForklift.setBackgroundResource(R.drawable.bg_role_card_unselected)
            binding.ivRadioForklift.setImageResource(R.drawable.ic_radio_unchecked)

            binding.btnContinue.text = getString(R.string.continue_as_shopkeeper)
        } else {
            binding.cardShopkeeper.setBackgroundResource(R.drawable.bg_role_card_unselected)
            binding.ivRadioShopkeeper.setImageResource(R.drawable.ic_radio_unchecked)

            binding.cardForklift.setBackgroundResource(R.drawable.bg_role_card_selected)
            binding.ivRadioForklift.setImageResource(R.drawable.ic_radio_checked)

            binding.btnContinue.text = getString(R.string.continue_as_forklift)
        }
    }

    private fun saveRoleAndProceed() {
        // Store selected role in SharedPreferences via Settings
        Settings.setString(App.USER_ROLE, selectedRole)

        // Navigate to LoginActivity
        val intent = Intent(this@SelectRoleActivity, LoginActivity::class.java)
        startActivity(intent)
    }

    private fun setAppInfo() {
        var pInfo: PackageInfo? = null
        try {
            pInfo = packageManager.getPackageInfo(packageName, 0)
        } catch (e: PackageManager.NameNotFoundException) {
            e.printStackTrace()
        }
        val sb = StringBuilder()
        sb.append("App Ver: ")
        if (pInfo != null) {
            sb.append("${pInfo.versionName}.${pInfo.versionCode}")
        }
        sb.append("\t \t")
        sb.append("Build: ")
        sb.append(App.ENVIRONMENT)
//        binding.tvAppInfo.text = sb.toString()
    }
}

package gbc.sa.warehouse

import android.animation.ObjectAnimator
import android.content.Intent
import android.os.Bundle
import android.os.CountDownTimer
import android.view.animation.LinearInterpolator
import android.widget.ProgressBar
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import gbc.sa.warehouse.databinding.ActivitySplashBinding
import gbc.sa.warehouse.restAPI.App
import gbc.sa.warehouse.utils.Settings

class SplashActivity : AppCompatActivity() {
    lateinit var cnt: CountDownTimer
    lateinit var binding: ActivitySplashBinding
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySplashBinding.inflate(layoutInflater)
        setContentView(binding.root)

        enableEdgeToEdge()
        val progressBar = findViewById<ProgressBar>(R.id.progressCircular)
        val rotate = ObjectAnimator.ofFloat(progressBar, "rotation", 0f, 360f).apply {
            duration = 1000L
            repeatCount = ObjectAnimator.INFINITE
            interpolator = LinearInterpolator()
        }
        rotate.start()
//        binding.viewLoaderBar.post {
//            val trackWidth = (binding.viewLoaderBar.parent as View).width.toFloat()
//            val barWidth = binding.viewLoaderBar.width.toFloat()
//            val travel = trackWidth - barWidth  // exact distance to slide across
//
//            val anim = ObjectAnimator.ofFloat(binding.viewLoaderBar, "translationX", 0f, travel).apply {
//                duration = 1800
//                repeatCount = 4  // play once only
//                interpolator = AccelerateDecelerateInterpolator()
//            }
//            anim.start()
//        }

        cnt = object : CountDownTimer(2000, 3000) {
            override fun onTick(p0: Long) {}
            override fun onFinish() {

                if (Settings.getBoolean(App.IS_LOGIN)) {
                    val isForklift = Settings.getUserRole() == App.ROLE_FORKLIFT
                    val target = if (isForklift) ForkliftActivity::class.java else MainActivity::class.java
                    val i = Intent(this@SplashActivity, target)
                    startActivity(i)
                } else {
                    val i = Intent(this@SplashActivity, SelectRoleActivity::class.java)
                    startActivity(i)
                }

                finish()
            }
        }
        cnt.start()
    }
}

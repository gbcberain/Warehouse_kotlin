package gbc.sa.warehouse.helper

import android.annotation.SuppressLint
import android.content.Context
import android.os.Build
import android.util.AttributeSet
import android.widget.TextView
import androidx.annotation.RequiresApi
import gbc.sa.warehouse.R

@SuppressLint("AppCompatCustomView")
class CustomTextViewSemiBold : TextView {
    constructor(context: Context) : super(context) {
        applyCustomFont(context)
    }

    constructor(context: Context, attrs: AttributeSet?) : super(context, attrs) {
        applyCustomFont(context)
    }

    constructor(context: Context, attrs: AttributeSet?, defStyleAttr: Int) : super(
        context,
        attrs,
        defStyleAttr
    ) {
        applyCustomFont(context)
    }

    @RequiresApi(api = Build.VERSION_CODES.LOLLIPOP)
    constructor(
        context: Context,
        attrs: AttributeSet?,
        defStyleAttr: Int,
        defStyleRes: Int
    ) : super(context, attrs, defStyleAttr, defStyleRes) {
        applyCustomFont(context)
    }

    private fun applyCustomFont(context: Context) {
        typeface = androidx.core.content.res.ResourcesCompat.getFont(
            context,
            R.font.nunito_semi_bold
        )
    }
}
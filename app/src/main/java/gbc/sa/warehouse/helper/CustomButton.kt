package gbc.sa.warehouse.helper

import android.content.Context
import android.util.AttributeSet
import androidx.appcompat.widget.AppCompatButton
import androidx.core.content.res.ResourcesCompat
import gbc.sa.warehouse.R

class CustomButton : AppCompatButton {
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

    private fun applyCustomFont(context: Context) {
        typeface = ResourcesCompat.getFont(
            context,
            R.font.nunito_semi_bold
        )
    }
}
package gbc.sa.warehouse.printer

import androidx.core.internal.view.SupportMenu

class LinePrinterException : Exception {
    companion object {
        const val serialVersionUID: Long = 1
        val ERROR_NO_CONNECTION: Int = ILinePrinterProxy.ERROR_NO_CONNECTION
        val ERROR_ALREADY_CONNECTED: Int = ILinePrinterProxy.ERROR_ALREADY_CONNECTED
        const val ERROR_FILE_INVALID = -1996422162
        const val ERROR_FILE_NOT_FOUND = -1996423166
        const val ERROR_INVALID_NET_ADDRESS = -1996421954
        const val ERROR_INVALID_PRINTER_ID = -1996421367

        fun formatError(i: Int, i2: Int): Int {
            return if (i == 0 || (SupportMenu.CATEGORY_MASK.toInt() and i) != 0) {
                ERROR_NO_CONNECTION
            } else {
                (Int.MIN_VALUE or (i2 shl 16)) or i
            }
        }
    }

    private val m_iErrorCode: Int

    constructor(str: String, i: Int) : super(str) {
        this.m_iErrorCode = i
    }

    fun getErrorCode(): Int = m_iErrorCode
}

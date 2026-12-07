package gbc.sa.warehouse.printer

import java.util.EventObject

class RecoverableErrorEvent(linePrinter: LinePrinter, private val m_iErrorCode: Int) : EventObject(linePrinter) {
    companion object {
        const val serialVersionUID: Long = 1
    }

    fun getErrorCode(): Int = m_iErrorCode
}

package gbc.sa.warehouse.printer

import java.util.EventObject

class PrintProgressEvent(linePrinter: LinePrinter, private val m_iMsgType: Int) : EventObject(linePrinter) {
    companion object {
        const val serialVersionUID: Long = 1
    }

    class MessageTypes {
        companion object {
            const val NONE = 0
            const val STARTDOC = 1
            const val ENDDOC = 4
            const val CANCEL = 6
            const val FINISHED = 7
            const val COMPLETE = 8
        }
    }

    fun getMessageType(): Int = m_iMsgType
}

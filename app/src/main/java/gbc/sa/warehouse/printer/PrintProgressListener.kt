package gbc.sa.warehouse.printer

import java.util.EventListener

interface PrintProgressListener : EventListener {
    fun receivedStatus(printProgressEvent: PrintProgressEvent)
}

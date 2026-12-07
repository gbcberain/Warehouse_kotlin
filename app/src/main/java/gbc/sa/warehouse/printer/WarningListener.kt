package gbc.sa.warehouse.printer

import java.util.EventListener

interface WarningListener : EventListener {
    fun receivedWarning(warningEvent: WarningEvent)
}

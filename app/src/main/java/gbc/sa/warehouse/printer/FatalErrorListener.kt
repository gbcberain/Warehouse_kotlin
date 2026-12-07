package gbc.sa.warehouse.printer

import java.util.EventListener

interface FatalErrorListener : EventListener {
    fun receivedFatalError(fatalErrorEvent: FatalErrorEvent)
}

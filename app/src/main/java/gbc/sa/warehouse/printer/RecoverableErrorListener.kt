package gbc.sa.warehouse.printer

import java.util.EventListener

interface RecoverableErrorListener : EventListener {
    fun receivedRecoverableError(recoverableErrorEvent: RecoverableErrorEvent)
}

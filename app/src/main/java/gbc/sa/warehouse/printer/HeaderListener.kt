package gbc.sa.warehouse.printer

import java.util.EventListener

interface HeaderListener : EventListener {
    fun receivedHeaderEvent(headerEvent: HeaderEvent)
}

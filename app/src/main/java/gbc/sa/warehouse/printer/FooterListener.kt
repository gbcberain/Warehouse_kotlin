package gbc.sa.warehouse.printer

import java.util.EventListener

interface FooterListener : EventListener {
    fun receivedFooterEvent(footerEvent: FooterEvent)
}

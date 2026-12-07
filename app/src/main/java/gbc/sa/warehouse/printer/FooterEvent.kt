package gbc.sa.warehouse.printer

import java.util.EventObject

class FooterEvent(linePrinter: LinePrinter) : EventObject(linePrinter) {
    companion object {
        const val serialVersionUID: Long = 1
    }
}

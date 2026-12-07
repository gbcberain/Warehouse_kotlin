package gbc.sa.warehouse.printer

import java.util.EventObject

class HeaderEvent(linePrinter: LinePrinter) : EventObject(linePrinter) {
    companion object {
        const val serialVersionUID: Long = 1
    }
}

package gbc.sa.warehouse.printer

class LinePrinter {
    private var m_LPProxy: ILinePrinterProxy? = null
    private var m_iJavaPlatformType = 0

    class ExtraSettings {
        private var m_Context: Any? = null

        fun getContext(): Any? = m_Context

        fun setContext(obj: Any?) {
            m_Context = obj
        }
    }

    class GraphicRotationDegrees {
        companion object {
            const val DEGREE_0 = 0
            const val DEGREE_90 = 90
            const val DEGREE_180 = 180
            const val DEGREE_270 = 270
        }
    }

    @Throws(LinePrinterException::class)
    constructor(str: String?, str2: String?, str3: String?, extraSettings: ExtraSettings?) {
        getJavaPlatformType()
        if (m_iJavaPlatformType == JAVA_PLATFORM_ANDROID) {
            m_LPProxy = getLinePrinterProxy(m_iJavaPlatformType)
        }
    }

    private fun getJavaPlatformType(): Int {
        if (m_iJavaPlatformType == 0) {
            try {
                Class.forName("android.app.Application")
                m_iJavaPlatformType = JAVA_PLATFORM_ANDROID
            } catch (e: ClassNotFoundException) {
                m_iJavaPlatformType = JAVA_PLATFORM_ME
            }
        }
        return m_iJavaPlatformType
    }

    @Throws(LinePrinterException::class)
    private fun getLinePrinterProxy(i: Int): ILinePrinterProxy? {
        if (i != JAVA_PLATFORM_ANDROID) return null
        return try {
            val newInstance = Class.forName("com.intermec.print.lp.android.AndroidLinePrinter")
                .getDeclaredConstructor()
                .newInstance()
            if (newInstance is ILinePrinterProxy) newInstance else null
        } catch (e: Exception) {
            null
        }
    }

    fun addPrintProgressListener(printProgressListener: PrintProgressListener) {
        m_LPProxy?.addPrintProgressListener(printProgressListener)
    }

    @Throws(LinePrinterException::class)
    fun close() {
        m_LPProxy?.close()
    }

    @Throws(LinePrinterException::class)
    fun connect() {
        m_LPProxy?.connect()
    }

    @Throws(LinePrinterException::class)
    fun disconnect(): Boolean {
        return m_LPProxy?.disconnect() ?: false
    }

    @Throws(LinePrinterException::class)
    fun flush() {
        m_LPProxy?.flush()
    }

    @Throws(LinePrinterException::class)
    fun getBytesWritten(): Int {
        return m_LPProxy?.getBytesWritten() ?: 0
    }

    @Throws(LinePrinterException::class)
    fun newLine(i: Int) {
        m_LPProxy?.newLine(i)
    }

    fun removePrintProgressListener(printProgressListener: PrintProgressListener) {
        m_LPProxy?.removePrintProgressListener(printProgressListener)
    }

    @Throws(LinePrinterException::class)
    fun sendCustomCommand(str: String?) {
        m_LPProxy?.sendCustomCommand(str ?: return)
    }

    @Throws(LinePrinterException::class)
    fun setBold(z: Boolean) {
        m_LPProxy?.setBold(z)
    }

    @Throws(LinePrinterException::class)
    fun setCompress(z: Boolean) {
        m_LPProxy?.setCompress(z)
    }

    @Throws(LinePrinterException::class)
    fun setDoubleHigh(z: Boolean) {
        m_LPProxy?.setDoubleHigh(z)
    }

    @Throws(LinePrinterException::class)
    fun setDoubleWide(z: Boolean) {
        m_LPProxy?.setDoubleWide(z)
    }

    @Throws(LinePrinterException::class)
    fun setItalic(z: Boolean) {
        m_LPProxy?.setItalic(z)
    }

    @Throws(LinePrinterException::class)
    fun setSettingBool(str: String?, z: Boolean) {
        if (str.isNullOrEmpty()) return
        m_LPProxy?.setSettingBool(str, z)
    }

    @Throws(LinePrinterException::class)
    fun setSettingBytes(str: String?, bArr: ByteArray?) {
        if (str.isNullOrEmpty() || bArr == null || bArr.isEmpty()) return
        m_LPProxy?.setSettingBytes(str, bArr)
    }

    @Throws(LinePrinterException::class)
    fun setSettingNum(str: String?, i: Int) {
        if (str.isNullOrEmpty()) return
        m_LPProxy?.setSettingNum(str, i)
    }

    @Throws(LinePrinterException::class)
    fun setSettingString(str: String?, str2: String?) {
        if (str.isNullOrEmpty() || str2.isNullOrEmpty()) return
        m_LPProxy?.setSettingString(str, str2)
    }

    @Throws(LinePrinterException::class)
    fun setStrikeout(z: Boolean) {
        m_LPProxy?.setStrikeout(z)
    }

    @Throws(LinePrinterException::class)
    fun setUnderline(z: Boolean) {
        m_LPProxy?.setUnderline(z)
    }

    @Throws(LinePrinterException::class)
    fun write(str: String?) {
        if (str.isNullOrEmpty()) return
        m_LPProxy?.write(str)
    }

    @Throws(LinePrinterException::class)
    fun write(bArr: ByteArray?) {
        if (bArr == null || bArr.isEmpty()) return
        m_LPProxy?.write(bArr)
    }

    @Throws(LinePrinterException::class)
    fun writeGraphic(str: String?, i: Int, i2: Int, i3: Int, i4: Int) {
        if (str.isNullOrEmpty()) return
        m_LPProxy?.writeGraphic(str, i, i2, i3, i4)
    }

    @Throws(LinePrinterException::class)
    fun writeLine(str: String?) {
        if (str != null) {
            m_LPProxy?.writeLine(str)
        } else {
            m_LPProxy?.newLine(JAVA_PLATFORM_ANDROID)
        }
    }

    companion object {
        private const val JAVA_PLATFORM_ANDROID = 1
        private const val JAVA_PLATFORM_ME = 2
        private const val JAVA_PLATFORM_NOT_SET = 0
    }
}

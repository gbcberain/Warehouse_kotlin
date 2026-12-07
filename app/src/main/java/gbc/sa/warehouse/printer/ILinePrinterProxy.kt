package gbc.sa.warehouse.printer

interface ILinePrinterProxy {
    fun abort(): Boolean
    fun addFatalErrorListener(fatalErrorListener: FatalErrorListener)
    fun addFooterListener(footerListener: FooterListener)
    fun addHeaderListener(headerListener: HeaderListener)
    fun addPrintProgressListener(printProgressListener: PrintProgressListener)
    fun addRecoverableErrorListener(recoverableErrorListener: RecoverableErrorListener)
    fun addWarningListener(warningListener: WarningListener)
    @Throws(LinePrinterException::class)
    fun close()
    @Throws(LinePrinterException::class)
    fun connect()
    fun connect(str: String)
    @Throws(LinePrinterException::class)
    fun disconnect(): Boolean
    @Throws(LinePrinterException::class)
    fun ensureLinesFitBottom(i: Int)
    @Throws(LinePrinterException::class)
    fun ensureNoOrphanLines(i: Int)
    @Throws(LinePrinterException::class)
    fun flush()
    fun formFeed(): Boolean
    @Throws(LinePrinterException::class)
    fun getBytesWritten(): Int
    fun getDebugEchoFilePath(): String
    fun getNumLinesFooter(): Int
    fun getNumLinesHeader(): Int
    fun getPageLen(): Int
    fun getPageNumber(): Int
    @Throws(LinePrinterException::class)
    fun init(linePrinter: LinePrinter, str: String, str2: String, str3: String, extraSettings: LinePrinter.ExtraSettings)
    fun isBold(): Boolean
    fun isBoldDefined(): Boolean
    fun isCompress(): Boolean
    fun isCompressDefined(): Boolean
    fun isConnected(): Boolean
    fun isDoubleHigh(): Boolean
    fun isDoubleHighDefined(): Boolean
    fun isDoubleWide(): Boolean
    fun isDoubleWideDefined(): Boolean
    fun isItalic(): Boolean
    fun isItalicDefined(): Boolean
    fun isStrikeout(): Boolean
    fun isStrikeoutDefined(): Boolean
    fun isUnderline(): Boolean
    fun isUnderlineDefined(): Boolean
    @Throws(LinePrinterException::class)
    fun newLine(i: Int)
    fun pageBreak()
    fun removeFatalErrorListener(fatalErrorListener: FatalErrorListener)
    fun removeFooterListener(footerListener: FooterListener)
    fun removeHeaderListener(headerListener: HeaderListener)
    fun removePrintProgressListener(printProgressListener: PrintProgressListener)
    fun removeRecoverableErrorListener(recoverableErrorListener: RecoverableErrorListener)
    fun removeWarningListener(warningListener: WarningListener)
    @Throws(LinePrinterException::class)
    fun sendCustomCommand(str: String)
    @Throws(LinePrinterException::class)
    fun setBold(z: Boolean)
    @Throws(LinePrinterException::class)
    fun setCompress(z: Boolean)
    @Throws(LinePrinterException::class)
    fun setDoubleHigh(z: Boolean)
    @Throws(LinePrinterException::class)
    fun setDoubleWide(z: Boolean)
    @Throws(LinePrinterException::class)
    fun setItalic(z: Boolean)
    @Throws(LinePrinterException::class)
    fun setSettingBool(str: String, z: Boolean)
    @Throws(LinePrinterException::class)
    fun setSettingBytes(str: String, bArr: ByteArray)
    @Throws(LinePrinterException::class)
    fun setSettingNum(str: String, i: Int)
    @Throws(LinePrinterException::class)
    fun setSettingString(str: String, str2: String)
    @Throws(LinePrinterException::class)
    fun setStrikeout(z: Boolean)
    @Throws(LinePrinterException::class)
    fun setUnderline(z: Boolean)
    @Throws(LinePrinterException::class)
    fun write(str: String)
    @Throws(LinePrinterException::class)
    fun write(bArr: ByteArray)
    fun writeFile(str: String)
    @Throws(LinePrinterException::class)
    fun writeGraphic(str: String, i: Int, i2: Int, i3: Int, i4: Int)
    @Throws(LinePrinterException::class)
    fun writeLine(str: String)

    companion object {
        val ERROR_ALREADY_CLOSED = LinePrinterException.formatError(1312, 2309)
        val ERROR_ALREADY_CONNECTED = LinePrinterException.formatError(2402, 2309)
        val ERROR_INVALID_CONTEXT = LinePrinterException.formatError(14080, 2309)
        val ERROR_INVALID_PARAMETER = LinePrinterException.formatError(87, 2309)
        val ERROR_INVALID_THREAD = LinePrinterException.formatError(14081, 2309)
        val ERROR_NO_CONNECTION = LinePrinterException.formatError(1229, 2309)
        val ERROR_SERVICE_NOT_AVAILABLE = LinePrinterException.formatError(1060, 2309)
        val ERROR_UNEXPECTED_EXCEPTION = LinePrinterException.formatError(65535, 2309)

        object FacilityCodes {
            const val ANDROID_C_LIB = 2306
            const val CROSS_PLATFORM_C_LIB = 2305
            const val LINEPRINT_SERVICE_JAVA = 2307
            const val LINEPRINT_SERVICE_JNI = 2308
            const val LINE_PRINTER_JAVA = 2309
        }
    }
}

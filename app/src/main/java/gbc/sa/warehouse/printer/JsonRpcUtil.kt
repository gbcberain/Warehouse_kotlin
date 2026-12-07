package gbc.sa.warehouse.printer

import org.json.JSONException
import org.json.JSONObject
import org.json.JSONTokener

object JsonRpcUtil {
    const val ERROR_OBJ_CODE = "code"
    const val ERROR_OBJ_MESSAGE = "message"
    const val EVENT_NAME_PRINT_PROGRESS = "lp.printProgressEvent"
    const val EVENT_PARAM_PROGRESS_CANCEL = "cancel"
    const val EVENT_PARAM_PROGRESS_COMPLETE = "complete"
    const val EVENT_PARAM_PROGRESS_ENDDOC = "endDoc"
    const val EVENT_PARAM_PROGRESS_ENDPAGE = "endPage"
    const val EVENT_PARAM_PROGRESS_FINISHED = "finished"
    const val EVENT_PARAM_PROGRESS_NONE = "none"
    const val EVENT_PARAM_PROGRESS_STARTDOC = "startDoc"
    const val EVENT_PARAM_PROGRESS_STARTPAGE = "startPage"
    const val JSON_NULL_METHOD_ID = -1
    const val KEY_NAME_ERROR = "error"
    const val KEY_NAME_ID = "id"
    const val KEY_NAME_JSONRPC = "jsonrpc"
    const val KEY_NAME_METHOD = "method"
    const val KEY_NAME_PARAMS = "params"
    const val KEY_NAME_RESULT = "result"
    const val METHOD_CONNECT = "lp.connect"
    const val METHOD_DISCONNECT = "lp.disconnect"
    const val METHOD_FLUSH = "lp.flush"
    const val METHOD_GET_BYTES_WRITTEN = "lp.getBytesWritten"
    const val METHOD_NEW_LINE = "lp.newLine"
    const val METHOD_OBTAIN_PRINT_HANDLE = "lp.obtainPrintHandle"
    const val METHOD_RELEASE_PRINT_HANDLE = "lp.releasePrintHandle"
    const val METHOD_SEND_CUSTOM_CMD = "lp.sendCustomCommand"
    const val METHOD_SET_BOLD = "lp.setBold"
    const val METHOD_SET_COMPRESS = "lp.setCompress"
    const val METHOD_SET_DOUBLE_HIGH = "lp.setDoubleHigh"
    const val METHOD_SET_DOUBLE_WIDE = "lp.setDoubleWide"
    const val METHOD_SET_ITALIC = "lp.setItalic"
    const val METHOD_SET_SETTING_BOOL = "lp.setSettingBool"
    const val METHOD_SET_SETTING_BYTES = "lp.setSettingBytes"
    const val METHOD_SET_SETTING_NUM = "lp.setSettingNum"
    const val METHOD_SET_SETTING_STRING = "lp.setSettingString"
    const val METHOD_SET_STRIKEOUT = "lp.setStrikeout"
    const val METHOD_SET_UNDERLINE = "lp.setUnderline"
    const val METHOD_WRITE_BYTES = "lp.writeBytes"
    const val METHOD_WRITE_GRAPHIC = "lp.writeGraphic"
    const val METHOD_WRITE_STR = "lp.writeStr"
    const val PARAM_CMD_ID = "commandID"
    const val PARAM_CONFIG_FILE_PATH = "configFilePath"
    const val PARAM_DATA = "data"
    const val PARAM_ENABLED = "enabled"
    const val PARAM_GRAPHIC_FILE = "graphicFile"
    const val PARAM_HEIGHT = "height"
    const val PARAM_NAME = "name"
    const val PARAM_NUM_OF_LINES = "numLines"
    const val PARAM_PRINTER_ENTRY = "printerEntry"
    const val PARAM_PRINTER_URI = "printerURI"
    const val PARAM_PRINT_HANDLE = "prtHandle"
    const val PARAM_PROGRESS = "progress"
    const val PARAM_ROTATION = "rotation"
    const val PARAM_VALUE = "value"
    const val PARAM_WIDTH = "width"
    const val PARAM_XOFFSET = "xOffset"
    const val RESULT_BYTES_WRITTEN = "bytesWritten"
    const val RESULT_PRINT_HANDLE = "prtHandle"

    private var s_iMethodID = 0

    class JsonRpcError {
        var code = 0
        var message: String? = null
    }

    open class JsonRpcResponse {
        var jsonRpcVersion: String? = null
        var result: JSONObject? = null
        var error: JsonRpcError? = null
        var methodID = JSON_NULL_METHOD_ID
        protected var m_fHasResult = false

        @Throws(LinePrinterException::class)
        constructor(aResponse: String?) {
            if (aResponse != null) {
                try {
                    val jsObj = JSONTokener(aResponse).nextValue() as JSONObject
                    jsonRpcVersion = jsObj.getString(KEY_NAME_JSONRPC)
                    if (jsObj.has(KEY_NAME_RESULT)) {
                        m_fHasResult = true
                        if (!jsObj.isNull(KEY_NAME_RESULT)) {
                            result = jsObj.getJSONObject(KEY_NAME_RESULT)
                        }
                    }
                    if (!jsObj.isNull(KEY_NAME_ERROR)) {
                        val jsErrorObj = jsObj.getJSONObject(KEY_NAME_ERROR)
                        error = JsonRpcError()
                        error!!.code = jsErrorObj.getInt(ERROR_OBJ_CODE)
                        error!!.message = jsErrorObj.getString(ERROR_OBJ_MESSAGE)
                    }
                    if (!jsObj.isNull(KEY_NAME_ID)) {
                        methodID = jsObj.getInt(KEY_NAME_ID)
                    }
                    if (hasError()) {
                        throw LinePrinterException(error?.message ?: "", error!!.code)
                    } else if (!m_fHasResult) {
                        throw LinePrinterException("JSON-RPC response does not contain result", ILinePrinterProxy.ERROR_UNEXPECTED_EXCEPTION)
                    }
                } catch (ex: JSONException) {
                    throw LinePrinterException(ex.message ?: "", ILinePrinterProxy.ERROR_UNEXPECTED_EXCEPTION)
                }
            } else {
                throw LinePrinterException("Null JSON-RPC response", ILinePrinterProxy.ERROR_UNEXPECTED_EXCEPTION)
            }
        }

        fun hasError(): Boolean = error != null
        fun hasResult(): Boolean = m_fHasResult
        fun isMethodIDNull(): Boolean = methodID == JSON_NULL_METHOD_ID
    }

    open class PrintEvent {
        var eventName: String? = null
        var jsonRpcVersion: String? = null

        @Throws(LinePrinterException::class)
        constructor(aEventMsg: String?) {
            if (aEventMsg != null) {
                try {
                    val jsObj = JSONTokener(aEventMsg).nextValue() as JSONObject
                    jsonRpcVersion = jsObj.getString(KEY_NAME_JSONRPC)
                    if (jsObj.isNull(KEY_NAME_METHOD)) {
                        throw LinePrinterException("JSON-RPC event does not contain method object", ILinePrinterProxy.ERROR_UNEXPECTED_EXCEPTION)
                    }
                    eventName = jsObj.getString(KEY_NAME_METHOD)
                } catch (ex: JSONException) {
                    throw LinePrinterException(ex.message ?: "", ILinePrinterProxy.ERROR_UNEXPECTED_EXCEPTION)
                }
            } else {
                throw LinePrinterException("Null JSON-RPC event message", ILinePrinterProxy.ERROR_UNEXPECTED_EXCEPTION)
            }
        }

        fun isPrintProgressEvent(): Boolean = eventName == EVENT_NAME_PRINT_PROGRESS
    }

    class BytesWrittenResponse : JsonRpcResponse {
        var bytesWritten = 0

        @Throws(LinePrinterException::class)
        constructor(aResponse: String) : super(aResponse) {
            if (result != null) {
                try {
                    bytesWritten = result!!.getInt(RESULT_BYTES_WRITTEN)
                } catch (ex: JSONException) {
                    throw LinePrinterException(ex.message ?: "", ILinePrinterProxy.ERROR_UNEXPECTED_EXCEPTION)
                }
            } else {
                throw LinePrinterException("JSON-RPC lp.getBytesWritten response contains null result", ILinePrinterProxy.ERROR_UNEXPECTED_EXCEPTION)
            }
        }
    }

    class PrintHandleResponse : JsonRpcResponse {
        var prtHandle = 0

        @Throws(LinePrinterException::class)
        constructor(aResponse: String) : super(aResponse) {
            if (result != null) {
                try {
                    prtHandle = result!!.getInt(RESULT_PRINT_HANDLE)
                } catch (ex: JSONException) {
                    throw LinePrinterException(ex.message ?: "", ILinePrinterProxy.ERROR_UNEXPECTED_EXCEPTION)
                }
            } else {
                throw LinePrinterException("JSON-RPC lp.obtainPrintHandle response contains null result", ILinePrinterProxy.ERROR_UNEXPECTED_EXCEPTION)
            }
        }
    }

    class PrintProgressEvent : PrintEvent {
        var progress = 0
        var prtHandle = 0
        private var m_sProgress: String? = null

        @Throws(LinePrinterException::class)
        constructor(aEventMsg: String) : super(aEventMsg) {
            try {
                val jsObj = JSONTokener(aEventMsg).nextValue() as JSONObject
                if (jsObj.isNull(KEY_NAME_PARAMS)) {
                    throw LinePrinterException("JSON-RPC print progress event does not contain params object", ILinePrinterProxy.ERROR_UNEXPECTED_EXCEPTION)
                }
                val jsParams = jsObj.getJSONObject(KEY_NAME_PARAMS)
                prtHandle = jsParams.getInt(RESULT_PRINT_HANDLE)
                m_sProgress = jsParams.getString(PARAM_PROGRESS)
                progress = when (m_sProgress) {
                    EVENT_PARAM_PROGRESS_CANCEL -> 6
                    EVENT_PARAM_PROGRESS_COMPLETE -> 8
                    EVENT_PARAM_PROGRESS_ENDDOC -> 4
                    EVENT_PARAM_PROGRESS_FINISHED -> 7
                    EVENT_PARAM_PROGRESS_STARTDOC -> 1
                    EVENT_PARAM_PROGRESS_NONE -> 0
                    else -> 0
                }
            } catch (ex: JSONException) {
                throw LinePrinterException(ex.message ?: "", ILinePrinterProxy.ERROR_UNEXPECTED_EXCEPTION)
            }
        }
    }

    @Throws(LinePrinterException::class)
    fun getConnectJsonStr(aHandle: Int, aPrinterURI: String?): String {
        val jsonObj = JSONObject()
        val jsonParamsObj = JSONObject()
        try {
            jsonObj.put(KEY_NAME_JSONRPC, "2.0")
            jsonObj.put(KEY_NAME_METHOD, METHOD_CONNECT)
            jsonParamsObj.put(RESULT_PRINT_HANDLE, aHandle)
            jsonParamsObj.put(PARAM_PRINTER_URI, aPrinterURI ?: JSONObject.NULL)
            jsonObj.put(KEY_NAME_PARAMS, jsonParamsObj)
            jsonObj.put(KEY_NAME_ID, getMethodID())
            return jsonObj.toString()
        } catch (ex: JSONException) {
            throw LinePrinterException(ex.message ?: "", ILinePrinterProxy.ERROR_UNEXPECTED_EXCEPTION)
        }
    }

    @Throws(LinePrinterException::class)
    fun getDisconnectJsonStr(aHandle: Int): String {
        val jsonObj = JSONObject()
        val jsonParamsObj = JSONObject()
        try {
            jsonObj.put(KEY_NAME_JSONRPC, "2.0")
            jsonObj.put(KEY_NAME_METHOD, METHOD_DISCONNECT)
            jsonParamsObj.put(RESULT_PRINT_HANDLE, aHandle)
            jsonObj.put(KEY_NAME_PARAMS, jsonParamsObj)
            jsonObj.put(KEY_NAME_ID, getMethodID())
            return jsonObj.toString()
        } catch (ex: JSONException) {
            throw LinePrinterException(ex.message ?: "", ILinePrinterProxy.ERROR_UNEXPECTED_EXCEPTION)
        }
    }

    @Throws(LinePrinterException::class)
    fun getFlushJsonStr(aHandle: Int): String {
        val jsonObj = JSONObject()
        val jsonParamsObj = JSONObject()
        try {
            jsonObj.put(KEY_NAME_JSONRPC, "2.0")
            jsonObj.put(KEY_NAME_METHOD, METHOD_FLUSH)
            jsonParamsObj.put(RESULT_PRINT_HANDLE, aHandle)
            jsonObj.put(KEY_NAME_PARAMS, jsonParamsObj)
            jsonObj.put(KEY_NAME_ID, getMethodID())
            return jsonObj.toString()
        } catch (ex: JSONException) {
            throw LinePrinterException(ex.message ?: "", ILinePrinterProxy.ERROR_UNEXPECTED_EXCEPTION)
        }
    }

    @Throws(LinePrinterException::class)
    fun getBytesWrittenJsonStr(aHandle: Int): String {
        val jsonObj = JSONObject()
        val jsonParamsObj = JSONObject()
        try {
            jsonObj.put(KEY_NAME_JSONRPC, "2.0")
            jsonObj.put(KEY_NAME_METHOD, METHOD_GET_BYTES_WRITTEN)
            jsonParamsObj.put(RESULT_PRINT_HANDLE, aHandle)
            jsonObj.put(KEY_NAME_PARAMS, jsonParamsObj)
            jsonObj.put(KEY_NAME_ID, getMethodID())
            return jsonObj.toString()
        } catch (ex: JSONException) {
            throw LinePrinterException(ex.message ?: "", ILinePrinterProxy.ERROR_UNEXPECTED_EXCEPTION)
        }
    }

    @Throws(LinePrinterException::class)
    fun getNewLineJsonStr(aHandle: Int, aNumOfLines: Int): String {
        val jsonObj = JSONObject()
        val jsonParamsObj = JSONObject()
        try {
            jsonObj.put(KEY_NAME_JSONRPC, "2.0")
            jsonObj.put(KEY_NAME_METHOD, METHOD_NEW_LINE)
            jsonParamsObj.put(RESULT_PRINT_HANDLE, aHandle)
            jsonParamsObj.put(PARAM_NUM_OF_LINES, aNumOfLines)
            jsonObj.put(KEY_NAME_PARAMS, jsonParamsObj)
            jsonObj.put(KEY_NAME_ID, getMethodID())
            return jsonObj.toString()
        } catch (ex: JSONException) {
            throw LinePrinterException(ex.message ?: "", ILinePrinterProxy.ERROR_UNEXPECTED_EXCEPTION)
        }
    }

    @Throws(LinePrinterException::class)
    fun getObtainPrintHandleJsonStr(aConfigFilePath: String?, aPrinterID: String?): String {
        val jsonObj = JSONObject()
        val jsonParmsObj = JSONObject()
        try {
            jsonObj.put(KEY_NAME_JSONRPC, "2.0")
            jsonObj.put(KEY_NAME_METHOD, METHOD_OBTAIN_PRINT_HANDLE)
            jsonParmsObj.put(PARAM_CONFIG_FILE_PATH, aConfigFilePath ?: JSONObject.NULL)
            jsonParmsObj.put(PARAM_PRINTER_ENTRY, aPrinterID ?: JSONObject.NULL)
            jsonObj.put(KEY_NAME_PARAMS, jsonParmsObj)
            jsonObj.put(KEY_NAME_ID, getMethodID())
            return jsonObj.toString()
        } catch (ex: JSONException) {
            throw LinePrinterException(ex.message ?: "", ILinePrinterProxy.ERROR_UNEXPECTED_EXCEPTION)
        }
    }

    @Throws(LinePrinterException::class)
    fun getReleasePrintHandleJsonStr(aHandle: Int): String {
        val jsonObj = JSONObject()
        val jsonParmsObj = JSONObject()
        try {
            jsonObj.put(KEY_NAME_JSONRPC, "2.0")
            jsonObj.put(KEY_NAME_METHOD, METHOD_RELEASE_PRINT_HANDLE)
            jsonParmsObj.put(RESULT_PRINT_HANDLE, aHandle)
            jsonObj.put(KEY_NAME_PARAMS, jsonParmsObj)
            jsonObj.put(KEY_NAME_ID, getMethodID())
            return jsonObj.toString()
        } catch (ex: JSONException) {
            throw LinePrinterException(ex.message ?: "", ILinePrinterProxy.ERROR_UNEXPECTED_EXCEPTION)
        }
    }

    @Throws(LinePrinterException::class)
    fun getSendCustomCmdJsonStr(aHandle: Int, aCommandID: String?): String {
        val jsonObj = JSONObject()
        val jsonParamsObj = JSONObject()
        try {
            jsonObj.put(KEY_NAME_JSONRPC, "2.0")
            jsonObj.put(KEY_NAME_METHOD, METHOD_SEND_CUSTOM_CMD)
            jsonParamsObj.put(RESULT_PRINT_HANDLE, aHandle)
            jsonParamsObj.put(PARAM_CMD_ID, aCommandID ?: JSONObject.NULL)
            jsonObj.put(KEY_NAME_PARAMS, jsonParamsObj)
            jsonObj.put(KEY_NAME_ID, getMethodID())
            return jsonObj.toString()
        } catch (ex: JSONException) {
            throw LinePrinterException(ex.message ?: "", ILinePrinterProxy.ERROR_UNEXPECTED_EXCEPTION)
        }
    }

    @Throws(LinePrinterException::class)
    fun getSetFontJsonStr(aHandle: Int, aSetFontMethodName: String, enabled: Boolean): String {
        val jsonObj = JSONObject()
        val jsonParamsObj = JSONObject()
        try {
            jsonObj.put(KEY_NAME_JSONRPC, "2.0")
            jsonObj.put(KEY_NAME_METHOD, aSetFontMethodName)
            jsonParamsObj.put(RESULT_PRINT_HANDLE, aHandle)
            jsonParamsObj.put(PARAM_ENABLED, enabled)
            jsonObj.put(KEY_NAME_PARAMS, jsonParamsObj)
            jsonObj.put(KEY_NAME_ID, getMethodID())
            return jsonObj.toString()
        } catch (ex: JSONException) {
            throw LinePrinterException(ex.message ?: "", ILinePrinterProxy.ERROR_UNEXPECTED_EXCEPTION)
        }
    }

    @Throws(LinePrinterException::class)
    fun getSetSettingBoolJsonStr(aHandle: Int, aSettingName: String?, aBoolValue: Boolean): String {
        val jsonObj = JSONObject()
        val jsonParamsObj = JSONObject()
        try {
            jsonObj.put(KEY_NAME_JSONRPC, "2.0")
            jsonObj.put(KEY_NAME_METHOD, METHOD_SET_SETTING_BOOL)
            jsonParamsObj.put(RESULT_PRINT_HANDLE, aHandle)
            jsonParamsObj.put(PARAM_NAME, aSettingName ?: JSONObject.NULL)
            jsonParamsObj.put(PARAM_VALUE, aBoolValue)
            jsonObj.put(KEY_NAME_PARAMS, jsonParamsObj)
            jsonObj.put(KEY_NAME_ID, getMethodID())
            return jsonObj.toString()
        } catch (ex: JSONException) {
            throw LinePrinterException(ex.message ?: "", ILinePrinterProxy.ERROR_UNEXPECTED_EXCEPTION)
        }
    }

    @Throws(LinePrinterException::class)
    fun getSetSettingBytesJsonStr(aHandle: Int, aSettingName: String?, aBytesValue: ByteArray?): String {
        val jsonObj = JSONObject()
        val jsonParamsObj = JSONObject()
        try {
            jsonObj.put(KEY_NAME_JSONRPC, "2.0")
            jsonObj.put(KEY_NAME_METHOD, METHOD_SET_SETTING_BYTES)
            jsonParamsObj.put(RESULT_PRINT_HANDLE, aHandle)
            jsonParamsObj.put(PARAM_NAME, aSettingName ?: JSONObject.NULL)
            jsonParamsObj.put(PARAM_VALUE, if (aBytesValue != null) String(aBytesValue) else JSONObject.NULL)
            jsonObj.put(KEY_NAME_PARAMS, jsonParamsObj)
            jsonObj.put(KEY_NAME_ID, getMethodID())
            return jsonObj.toString()
        } catch (ex: JSONException) {
            throw LinePrinterException(ex.message ?: "", ILinePrinterProxy.ERROR_UNEXPECTED_EXCEPTION)
        }
    }

    @Throws(LinePrinterException::class)
    fun getSetSettingNumJsonStr(aHandle: Int, aSettingName: String?, aIntValue: Int): String {
        val jsonObj = JSONObject()
        val jsonParamsObj = JSONObject()
        try {
            jsonObj.put(KEY_NAME_JSONRPC, "2.0")
            jsonObj.put(KEY_NAME_METHOD, METHOD_SET_SETTING_NUM)
            jsonParamsObj.put(RESULT_PRINT_HANDLE, aHandle)
            jsonParamsObj.put(PARAM_NAME, aSettingName ?: JSONObject.NULL)
            jsonParamsObj.put(PARAM_VALUE, aIntValue)
            jsonObj.put(KEY_NAME_PARAMS, jsonParamsObj)
            jsonObj.put(KEY_NAME_ID, getMethodID())
            return jsonObj.toString()
        } catch (ex: JSONException) {
            throw LinePrinterException(ex.message ?: "", ILinePrinterProxy.ERROR_UNEXPECTED_EXCEPTION)
        }
    }

    @Throws(LinePrinterException::class)
    fun getSetSettingStringJsonStr(aHandle: Int, aSettingName: String?, aStrValue: String?): String {
        val jsonObj = JSONObject()
        val jsonParamsObj = JSONObject()
        try {
            jsonObj.put(KEY_NAME_JSONRPC, "2.0")
            jsonObj.put(KEY_NAME_METHOD, METHOD_SET_SETTING_STRING)
            jsonParamsObj.put(RESULT_PRINT_HANDLE, aHandle)
            jsonParamsObj.put(PARAM_NAME, aSettingName ?: JSONObject.NULL)
            jsonParamsObj.put(PARAM_VALUE, aStrValue ?: JSONObject.NULL)
            jsonObj.put(KEY_NAME_PARAMS, jsonParamsObj)
            jsonObj.put(KEY_NAME_ID, getMethodID())
            return jsonObj.toString()
        } catch (ex: JSONException) {
            throw LinePrinterException(ex.message ?: "", ILinePrinterProxy.ERROR_UNEXPECTED_EXCEPTION)
        }
    }

    @Throws(LinePrinterException::class)
    fun getWriteBytesJsonStr(aHandle: Int, aByteArray: ByteArray?): String {
        val jsonObj = JSONObject()
        val jsonParamsObj = JSONObject()
        try {
            jsonObj.put(KEY_NAME_JSONRPC, "2.0")
            jsonObj.put(KEY_NAME_METHOD, METHOD_WRITE_BYTES)
            jsonParamsObj.put(RESULT_PRINT_HANDLE, aHandle)
            jsonParamsObj.put(PARAM_DATA, if (aByteArray != null) String(aByteArray) else JSONObject.NULL)
            jsonObj.put(KEY_NAME_PARAMS, jsonParamsObj)
            jsonObj.put(KEY_NAME_ID, getMethodID())
            return jsonObj.toString()
        } catch (ex: JSONException) {
            throw LinePrinterException(ex.message ?: "", ILinePrinterProxy.ERROR_UNEXPECTED_EXCEPTION)
        }
    }

    @Throws(LinePrinterException::class)
    fun getWriteGraphicJsonStr(aHandle: Int, aGraphicFilePath: String?, aRotation: Int, aXOffset: Int, aWidth: Int, aHeight: Int): String {
        val jsonObj = JSONObject()
        val jsonParamsObj = JSONObject()
        try {
            jsonObj.put(KEY_NAME_JSONRPC, "2.0")
            jsonObj.put(KEY_NAME_METHOD, METHOD_WRITE_GRAPHIC)
            jsonParamsObj.put(RESULT_PRINT_HANDLE, aHandle)
            jsonParamsObj.put(PARAM_GRAPHIC_FILE, aGraphicFilePath ?: JSONObject.NULL)
            jsonParamsObj.put(PARAM_ROTATION, aRotation)
            jsonParamsObj.put(PARAM_XOFFSET, aXOffset)
            jsonParamsObj.put(PARAM_WIDTH, aWidth)
            jsonParamsObj.put(PARAM_HEIGHT, aHeight)
            jsonObj.put(KEY_NAME_PARAMS, jsonParamsObj)
            jsonObj.put(KEY_NAME_ID, getMethodID())
            return jsonObj.toString()
        } catch (ex: JSONException) {
            throw LinePrinterException(ex.message ?: "", ILinePrinterProxy.ERROR_UNEXPECTED_EXCEPTION)
        }
    }

    @Throws(LinePrinterException::class)
    fun getWriteStrJsonStr(aHandle: Int, aDataStr: String?): String {
        val jsonObj = JSONObject()
        val jsonParamsObj = JSONObject()
        try {
            jsonObj.put(KEY_NAME_JSONRPC, "2.0")
            jsonObj.put(KEY_NAME_METHOD, METHOD_WRITE_STR)
            jsonParamsObj.put(RESULT_PRINT_HANDLE, aHandle)
            jsonParamsObj.put(PARAM_DATA, aDataStr ?: JSONObject.NULL)
            jsonObj.put(KEY_NAME_PARAMS, jsonParamsObj)
            jsonObj.put(KEY_NAME_ID, getMethodID())
            return jsonObj.toString()
        } catch (ex: JSONException) {
            throw LinePrinterException(ex.message ?: "", ILinePrinterProxy.ERROR_UNEXPECTED_EXCEPTION)
        }
    }

    fun getMethodID(): Int {
        s_iMethodID = if (s_iMethodID < Int.MAX_VALUE) s_iMethodID + 1 else 1
        return s_iMethodID
    }
}

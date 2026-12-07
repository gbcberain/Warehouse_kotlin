package gbc.sa.warehouse.utils

import android.Manifest
import android.annotation.SuppressLint
import android.app.Activity
import android.app.ProgressDialog
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothSocket
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.AsyncTask
import android.os.Build
import android.util.Log
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.annotation.RequiresPermission
import androidx.appcompat.app.AlertDialog
import gbc.sa.warehouse.models.DevicesData
import gbc.sa.warehouse.printer.Arabic6822
import gbc.sa.warehouse.printer.JsonRpcUtil
import gbc.sa.warehouse.printer.LinePrinterException
import gbc.sa.warehouse.restAPI.App
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.io.IOException
import java.io.OutputStream
import java.lang.reflect.Method
import java.util.UUID
import android.content.pm.PackageManager
import androidx.core.content.ContextCompat

class PrinterHelper(private val context: Context, private val activity: Activity) {

    companion object {
        private val MY_UUID = UUID.fromString("00001101-0000-1000-8000-00805F9B34FB")
    }

    private var isTwice = false
    private var resolution = ""
    private var callbackId = ""
    private var arrayListBluetoothDevices: ArrayList<BluetoothDevice>? = null
    private var isExceptionThrown = false
    private var btSocket: BluetoothSocket? = null
    private var outStream: OutputStream? = null
    private var devicename = ""
    private var startln = 4
    private var endln = 12
    private var cnln = 16
    private var isEnglish = true
    private var sMacAddr = ""
    private var BoldOn = byteArrayOf(27, 71)
    private var BoldOff = byteArrayOf(27, 72)
    private var UnderlineOn = byteArrayOf(27, 45, 1)
    private var UnderlineOff = byteArrayOf(27, 45)
    private var CompressOn = byteArrayOf(27, 33, 4)
    private var CompressOff = byteArrayOf(27, 33)
    private var NewLine = byteArrayOf(13, 10)
    private var DoubleHighOn = byteArrayOf(27, 33, 16)
    private var DoubleHighOff = byteArrayOf(27, 33, 16)
    private var DoubleWideOn = byteArrayOf(27, 33, 32)
    private var DoubleWideOff = byteArrayOf(27, 33)
    private var resetprinter = byteArrayOf(27, 64)
    private var CarriageReturn = byteArrayOf(13, 10)
    private var wakeUp = byteArrayOf(
        Integer.parseInt("1B", 16).toByte(),
        Integer.parseInt("40", 16).toByte()
    )
    private var retryCount = 0
    private var count = 0

    private val myReceiver = object : BroadcastReceiver() {
        @RequiresPermission(Manifest.permission.BLUETOOTH_CONNECT)
        override fun onReceive(ctx: Context, intent: Intent) {
            try {
                if ("android.bluetooth.device.action.FOUND" == intent.action) {
                    val device = intent.getParcelableExtra<BluetoothDevice>("android.bluetooth.device.extra.DEVICE")
                    if (device != null) {
                        if (arrayListBluetoothDevices == null) {
                            arrayListBluetoothDevices = ArrayList()
                        }
                        if (arrayListBluetoothDevices!!.size < 1) {
                            detectedAdapter.add("${device.name}${StringUtilities.LF}${device.address}")
                            arrayListBluetoothDevices!!.add(device)
                            detectedAdapter.notifyDataSetChanged()
                            return
                        }
                        var flag = true
                        for (existingDevice in arrayListBluetoothDevices!!) {
                            if (device.address == existingDevice.address) {
                                flag = false
                            }
                        }
                        if (flag) {
                            detectedAdapter.add("${device.name}${StringUtilities.LF}${device.address}")
                            arrayListBluetoothDevices!!.add(device)
                            detectedAdapter.notifyDataSetChanged()
                        }
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    private val mReceiverRequiresPin = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            try {
                val newDevice = intent.getParcelableExtra<BluetoothDevice>("android.bluetooth.device.extra.DEVICE")
                if (newDevice != null) {
                    val btDeviceInstance = Class.forName(BluetoothDevice::class.java.canonicalName)
                    val pin = btDeviceInstance.getMethod("convertPinToBytes", String::class.java).invoke(newDevice, "1234") as ByteArray
                    Log.e("Success", "success${btDeviceInstance.getMethod("setPin", ByteArray::class.java).invoke(newDevice, pin)}")
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    private val mPairReceiver = object : BroadcastReceiver() {
        override fun onReceive(arg0: Context, arg1: Intent) {}
    }

    private var progressDialog: ProgressDialog? = null
    private var arrData = ArrayList<DevicesData>()
    private lateinit var mBtAdapter: BluetoothAdapter
    private var jArr: JSONArray? = null
    private var adapter: ArrayAdapter<String>? = null
    private var detectedAdapter: ArrayAdapter<String> = ArrayAdapter(context, android.R.layout.simple_list_item_1)
    private var notificationManager: android.app.NotificationManager? = null

    private var hashValues: HashMap<String, Int>? = null
    private var hashPositions: HashMap<String, Int>? = null
    private var hashArabVales: HashMap<String, String>? = null
    private var hashArbPositions: HashMap<String, Int>? = null

    private var strFormat = ""
    private var strFormatBold = ""
    private var strFormatHeader = ""
    private var strFormatTitle = ""
    private var strPrintLeftBold = ""
    private var strUnderLine = ""

    private var printStatus = org.json.JSONObject()

    fun execute(request: String, jsonArray: JSONArray) {
        try {
            jArr = jsonArray
            arrData = ArrayList()
            print()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    inner class asyncgetDevices : AsyncTask<Void, Set<BluetoothDevice>, Set<BluetoothDevice>>() {
        override fun doInBackground(vararg params: Void): Set<BluetoothDevice>? {

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                if (ContextCompat.checkSelfPermission(
                        context,
                        Manifest.permission.BLUETOOTH_CONNECT
                    ) != PackageManager.PERMISSION_GRANTED
                ) {
                    return null
                }
            }

            mBtAdapter = BluetoothAdapter.getDefaultAdapter()

            return if (mBtAdapter.isEnabled) {
                mBtAdapter.bondedDevices
            } else {
                mBtAdapter.enable()
                cancel(true)
                asyncgetDevices().execute()
                null
            }
        }

        override fun onPostExecute(pairedDevices: Set<BluetoothDevice>?) {
            super.onPostExecute(pairedDevices)

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.BLUETOOTH_CONNECT
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                return
            }

            if (pairedDevices == null) return

            if (pairedDevices.isNotEmpty()) {
                for (device in pairedDevices) {
                    Log.e("devices", "${device.name}${StringUtilities.LF}${device.address}")

                    val d1 = DevicesData()
                    d1.address = device.address
                    d1.name = device.name
                    arrData.add(d1)
                }
                showDialog(arrData)
            }
        }
    }

    fun print() {
        asyncgetDevices().execute()
    }

    fun showDialog(arrData: ArrayList<DevicesData>) {
        val arrDevices = Array(arrData.size) { i ->
            "${arrData[i].name}${StringUtilities.LF}${arrData[i].address}"
        }
        activity.runOnUiThread {
            AlertDialog.Builder(context)
                .setTitle("Choose Device To Pair")
                .setItems(arrDevices) { dialog, which ->
                    dialog.dismiss()
                    try {
                        retryCount = 0
                        sMacAddr = arrData[which].address
                        if (!sMacAddr.contains(":") && sMacAddr.length == 12) {
                            val cAddr = CharArray(17)
                            var j = 0
                            var i = 0
                            while (i < 12) {
                                sMacAddr.toCharArray(cAddr, j, 2)
                                j += 2
                                if (j < 17) {
                                    cAddr[j] = ':'
                                    j++
                                }
                                i += 2
                            }
                            sMacAddr = String(cAddr)
                        }
                        showProgressDialog()
                        doConnectionTest(sMacAddr)
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }
                .setPositiveButton("Cancel") { dialog, _ ->
                    dialog.dismiss()
                    sendUpdate(printStatus, true)
                }
                .setCancelable(false)
                .show()
        }
    }

    private fun sendUpdate(obj: JSONObject, keepCallback: Boolean) {
        if (callbackId.isNotEmpty()) {
            Log.e("End of plugin", "true")
        }
    }

    fun onDestroy() {
        try {
            btSocket?.close()
            outStream?.close()
        } catch (e: IOException) {
            e.printStackTrace()
        }
    }

    @Throws(JSONException::class)
    private fun doConnectionTest(address: String) {
        try {
            retryCount++
            if (retryCount < 3) {
                Thread.sleep(200)
                activity.runOnUiThread {
                    ConnectTo().execute(address)
                }
            } else {
                dismissProgress()
                try {
                    printStatus.put("status", false)
                    sendUpdate(printStatus, true)
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun showProgressDialog() {
        try {
            progressDialog = ProgressDialog.show(context, "Please Wait", "Connecting to printer..", false)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun dismissProgress() {
        try {
            if (progressDialog != null && progressDialog!!.isShowing) {
                progressDialog!!.dismiss()
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun printSepratorcomp(): String {
        val sb = StringBuilder()
        for (i in 0 until 137) {
            sb.append("-")
        }
        return sb.toString()
    }

    private fun printSeprator(): String {
        val sb = StringBuilder()
        for (i in 0 until 80) {
            sb.append("-")
        }
        return sb.toString()
    }

    private fun printSepratorCompress(): String {
        val sb = StringBuilder()
        for (i in 0 until 137) {
            sb.append("-")
        }
        return sb.toString()
    }

    private fun printArabic(data: String) {
        try {
            if (data.indexOf("@") == -1 || data.indexOf("!") == -1) {
                outStream?.write(data.toByteArray())
                return
            }
            val start = data.substring(0, data.indexOf("@")).replace("VATATVAT", "@")
            val middle = data.substring(data.indexOf("@") + 1, data.indexOf("!")).replace("VATATVAT", "@")
            val end = data.substring(data.indexOf("!") + 1)

            val arabic = Arabic6822()
            val printbyte = arabic.Convert(middle, true)
            outStream?.write(start.toByteArray())
            outStream?.write(printbyte)
            outStream?.write("  ".toByteArray())

            if (end.indexOf("@") == -1 || end.indexOf("!") == -1) {
                outStream?.write(end.toByteArray())
                return
            }
            val startbet = end.substring(0, end.indexOf("@"))
            val middlebet = end.substring(end.indexOf("@") + 1, end.indexOf("!"))
            val endbet = end.substring(end.indexOf("!") + 1)
            val printmidbyte = arabic.Convert(middlebet, true)
            outStream?.write(startbet.toByteArray())
            outStream?.write(printmidbyte)
            outStream?.write("  ".toByteArray())
            outStream?.write(endbet.toByteArray())
        } catch (e: IOException) {
            e.printStackTrace()
        }
    }

    private fun printheaders(line: String, isArabic: Boolean, pluscount: Int) {
        Log.e("PrintLine", line)
        if (isArabic) {
            printArabic(line)
        } else {
            try {
                outStream?.write(line.toByteArray())
            } catch (e: IOException) {
                e.printStackTrace()
            }
        }
        count += pluscount
    }

    private fun line(ln: Int) {
        for (i in 0 until ln) {
            try {
                outStream?.write(NewLine)
            } catch (e: IOException) {
                e.printStackTrace()
            }
        }
    }

    private fun getAccurateText(text: String, width: Int, position: Int): String {
        if (text.length == width) {
            return text
        } else if (text.length > width) {
            return text.substring(0, width)
        } else {
            var finalText = text
            when (position) {
                0 -> {
                    for (i in 0 until width - text.length) {
                        finalText += " "
                    }
                }
                1 -> {
                    for (i in 0 until width - text.length) {
                        if (i < (width - text.length) / 2) {
                            finalText = " $finalText"
                        } else {
                            finalText += " "
                        }
                    }
                }
                2 -> {
                    for (i in 0 until width - text.length) {
                        finalText = " $finalText"
                    }
                }
            }
            return finalText
        }
    }

    fun parseLoadSummaryResponse(`object`: JSONObject, args: String) {
        try {
            hashValues = HashMap()
            hashValues!!["ITEM#"] = 6
            hashValues!!["Material"] = 15
            hashValues!!["Description"] = 43
            hashValues!!["Van Stock "] = 16
            hashValues!!["New Qty "] = 16
            hashValues!!["UOM "] = 15
            hashValues!!["To Load "] = 16
            hashPositions = HashMap()
            hashPositions!!["ITEM#"] = 0
            hashPositions!!["Material"] = 0
            hashPositions!!["Description"] = 0
            hashPositions!!["Van Stock "] = 0
            hashPositions!!["New Qty "] = 0
            hashPositions!!["UOM "] = 0
            hashPositions!!["To Load "] = 0
            line(startln)
            headerinvprint(`object`, 1, args)
            val headers = `object`.getJSONArray("HEADERS")
            var strheader = ""
            var MAXLEngth = 137
            for (i in 0 until headers.length()) {
                MAXLEngth -= hashValues!![headers.getString(i)]!!
            }
            if (MAXLEngth > 0) {
                MAXLEngth /= headers.length()
            }
            for (i in 0 until headers.length()) {
                val str = headers.getString(i)
                strheader += getAccurateText(str, hashValues!![headers.getString(i)]!! + MAXLEngth, hashPositions!![headers.getString(i)]!!)
            }
            outStream?.write(CompressOn)
            printlines1(strheader, 1, `object`, 1, args, 1)
            printlines1(printSepratorcomp(), 1, `object`, 1, args, 1)
            outStream?.write(CompressOff)
            val jData = `object`.getJSONArray(JsonRpcUtil.PARAM_DATA)
            for (i in 0 until jData.length()) {
                val jArr = jData.getJSONArray(i)
                var strData = ""
                for (j in 0 until jArr.length()) {
                    var itemDescrion = jArr.getString(j)
                    if (j == 2) {
                        itemDescrion = jArr.getString(j)
                    }
                    strData += if (j == 2) {
                        getAccurateText(itemDescrion, hashValues!![headers.getString(j)]!! + MAXLEngth, hashPositions!!["Description"]!!)
                    } else {
                        getAccurateText(itemDescrion, hashValues!![headers.getString(j)]!! + MAXLEngth, hashPositions!![headers.getString(j)]!!)
                    }
                }
                outStream?.write(CompressOn)
                count++
                printlines1(strData, 1, `object`, 1, args, 1)
                outStream?.write(CompressOff)
            }
            outStream?.write(CompressOn)
            printlines1(printSepratorcomp(), 1, `object`, 1, args, 1)
            outStream?.write(CompressOff)
            printlines1(" ", 1, `object`, 1, args, 1)
            outStream?.write(NewLine)
            outStream?.write(NewLine)
            outStream?.write(NewLine)
            printlines1(getAccurateText("_____________", 26, 1) + getAccurateText("____________", 27, 1) + getAccurateText("____________", 27, 1), 2, `object`, 1, args, 1)
            outStream?.write(NewLine)
            printlines1(getAccurateText("STORE KEEPER", 26, 1) + getAccurateText("DUTY SUPERVISOR", 26, 1) + getAccurateText("SALESMAN", 26, 1), 2, `object`, 1, args, 1)
            outStream?.write(NewLine)
            if (context is gbc.sa.warehouse.fragments.LoadOrderFragment) {
                // callback handled by LoadOrderFragment
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    @SuppressLint("NewApi")
    @Throws(JSONException::class)
    fun printReports(address: String) {
        Log.e("Print Report", jArr.toString())
        Log.e("Array Length", "" + jArr?.length())

        for (j in 0 until if (jArr!!.length() > 1) 1 else jArr!!.length()) {
            val jInner = jArr!!.getJSONArray(j)
            for (i in 0 until jInner.length()) {
                val jDict = jInner.getJSONObject(i)
                val request = jDict.getString(App.REQUEST)
                val jsnData = jDict.getJSONObject("mainArr")
                if (request == App.LOAD_SUMMARY_REQUEST) {
                    parseLoadSummaryResponse(jsnData, address)
                }
            }
        }
        try {
            Thread.sleep(1000)
        } catch (e: InterruptedException) {
            e.printStackTrace()
        }
        if (outStream != null) {
            try {
                Log.e("FullPrint", outStream.toString())
                outStream!!.flush()
                outStream!!.close()
            } catch (e: IOException) {
                e.printStackTrace()
            }
        }
        if (btSocket != null && btSocket!!.isConnected) {
            try {
                btSocket!!.close()
            } catch (e: IOException) {
                e.printStackTrace()
            }
        }
    }

    inner class ConnectTo : AsyncTask<String, Void, Boolean>() {
        @SuppressLint("MissingPermission")
        override fun doInBackground(vararg address: String): Boolean {

            try {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    if (ContextCompat.checkSelfPermission(
                            context,
                            Manifest.permission.BLUETOOTH_CONNECT
                        ) != PackageManager.PERMISSION_GRANTED
                    ) {
                        return false
                    }
                }

                val device = mBtAdapter.getRemoteDevice(address[0])

                try {
                    btSocket?.close()
                } catch (ignored: Exception) {}
                btSocket = null

                mBtAdapter.cancelDiscovery()

                devicename = device.name ?: "Unknown"

                val uuid = device.uuids?.firstOrNull()?.uuid ?: MY_UUID

                try {
                    btSocket = if (Build.VERSION.SDK_INT < 19) {
                        val m = device.javaClass.getMethod("createRfcommSocket", Int::class.java)
                        m.invoke(device, 1) as BluetoothSocket
                    } else {
                        device.createInsecureRfcommSocketToServiceRecord(uuid)
                    }
                    Thread.sleep(200)
                    btSocket!!.connect()
                    outStream = btSocket!!.outputStream
                    return true
                } catch (e: Exception) {
                    e.printStackTrace()
                    try { btSocket?.close() } catch (_: Exception) {}
                }

                try {
                    btSocket = if (Build.VERSION.SDK_INT < 19) {
                        val m = device.javaClass.getMethod("createRfcommSocket", Int::class.java)
                        m.invoke(device, 1) as BluetoothSocket
                    } else {
                        device.createRfcommSocketToServiceRecord(uuid)
                    }
                    Thread.sleep(200)
                    btSocket!!.connect()
                    outStream = btSocket!!.outputStream
                    return true
                } catch (e: Exception) {
                    e.printStackTrace()
                    try { btSocket?.close() } catch (_: Exception) {}
                }

                try {
                    val m = device.javaClass.getMethod("createRfcommSocket", Int::class.java)
                    btSocket = m.invoke(device, 1) as BluetoothSocket
                    Thread.sleep(200)
                    btSocket!!.connect()
                    outStream = btSocket!!.outputStream
                    return true
                } catch (e: Exception) {
                    e.printStackTrace()
                    try { btSocket?.close() } catch (_: Exception) {}
                    return false
                }

            } catch (e: Exception) {
                e.printStackTrace()
                return false
            }
        }
        override fun onPostExecute(result: Boolean) {
            if (result) {
                dismissProgress()
                Log.e("Connected", "true")
                try {
                    printReports(sMacAddr)
                } catch (e: JSONException) {
                    e.printStackTrace()
                }
                return
            }
            try {
                doConnectionTest(sMacAddr)
            } catch (e: JSONException) {
                e.printStackTrace()
            }
        }

        override fun onPreExecute() {}
    }

    @Throws(JSONException::class, IOException::class, LinePrinterException::class)
    private fun printlines1(data: String, ln: Int, `object`: JSONObject, sts: Int, adr: String, tp: Int) {
        count += ln
        var isEnd = false
        if (sts == 2 && count != 0) {
            Log.e("Going for Arabic1", "Arabic$data")
            printArabic(data)
            isEnd = true
            val lnno = 48 - count + endln
            for (i in 0 until lnno) {
                try {
                    if (i % 10 == 0) {
                        try {
                            Thread.sleep(1000)
                        } catch (e: InterruptedException) {
                            e.printStackTrace()
                        }
                    }
                    outStream?.write(NewLine)
                } catch (e: IOException) {
                    e.printStackTrace()
                }
            }
            outStream?.write(CarriageReturn)
            count = 0
            try {
                Thread.sleep(5000)
            } catch (e: InterruptedException) {
                e.printStackTrace()
            }
            printStatus.put("status", true)
            printStatus.put("isconnected", 0)
            sendUpdate(printStatus, true)
        }
        if (!isEnd) {
            printArabic(data)
            Log.e("Going for Arabic", "Arabic$data")
            for (i in 0 until ln) {
                try {
                    outStream?.write(NewLine)
                } catch (e: IOException) {
                    e.printStackTrace()
                }
            }
            if (count % 10 == 0) {
                try {
                    Thread.sleep(5000)
                } catch (e: InterruptedException) {
                    e.printStackTrace()
                }
            }
        }
    }

    @Throws(JSONException::class)
    private fun headerinvprint(`object`: JSONObject, invtype: Int, args: String) {
        try {
            outStream?.write(NewLine)
            outStream?.write(NewLine)
            outStream?.write(BoldOn)
            outStream?.write(DoubleWideOn)
            printheaders(getAccurateText("LOADING SHEET ", 40, 1), false, 1)
            outStream?.write(DoubleWideOff)
            outStream?.write(BoldOff)
            outStream?.write(NewLine)
            if (`object`.getString("IsRePrint") == "yes") {
                printheaders(getAccurateText("(Reprint Copy)", 40, 1), false, 1)
                outStream?.write(NewLine)
                outStream?.write(NewLine)
            } else {
                outStream?.write(NewLine)
            }
            printheaders(getAccurateText("Loading Date : " + `object`.getString("Date"), 40, 1), false, 2)
            outStream?.write(NewLine)
            printheaders(getAccurateText("Loading Time : " + `object`.getString("Time"), 40, 1), false, 2)
            outStream?.write(NewLine)
            printheaders(getAccurateText("Loading Number : " + `object`.getString("Load Number"), 40, 1), false, 2)
            outStream?.write(NewLine)
            printheaders(getAccurateText("Printed By " + `object`.getString("User"), 40, 1), false, 2)
            outStream?.write(NewLine)
            outStream?.write(NewLine)
            printheaders(getAccurateText("Plant : " + `object`.getString("Plant"), 40, 1), false, 1)
            outStream?.write(NewLine)
            printheaders(getAccurateText("Storage Location : " + `object`.getString("Location"), 40, 1), false, 1)
            outStream?.write(NewLine)
            printheaders(getAccurateText("Sales Office : " + `object`.getString("SalesOffice"), 40, 1), false, 1)
            outStream?.write(NewLine)
            printheaders(getAccurateText("Sales Office Name : " + `object`.getString("officeName"), 40, 1), false, 1)
            outStream?.write(NewLine)
            outStream?.write(NewLine)
            printlines1(
                getAccurateText("Driver Name : " + `object`.getString("Driver Name"), 40, 1) + getAccurateText("Driver Code : " + `object`.getString("Driver Code"), 40, 1),
                2, `object`, 1, args, 3
            )
            outStream?.write(NewLine)
            printlines1(
                getAccurateText("Truck Number : " + `object`.getString("Truck"), 40, 1) + getAccurateText("Van Location : " + `object`.getString("Van"), 40, 1),
                2, `object`, 1, args, 3
            )
            outStream?.write(NewLine)
            outStream?.write(BoldOn)
            outStream?.write(DoubleWideOn)
            printheaders(getAccurateText("LOADING DETAILS ", 40, 1), false, 1)
            outStream?.write(DoubleWideOff)
            outStream?.write(BoldOff)
            outStream?.write(NewLine)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun closeConnection() {
        try {
            Thread.sleep(1000)
        } catch (e: InterruptedException) {
            e.printStackTrace()
        }
        if (outStream != null) {
            try {
                outStream!!.flush()
                outStream!!.close()
            } catch (e: IOException) {
                e.printStackTrace()
            }
        }
        if (btSocket != null && btSocket!!.isConnected) {
            try {
                btSocket!!.close()
            } catch (e: IOException) {
                e.printStackTrace()
            }
        }
    }
}

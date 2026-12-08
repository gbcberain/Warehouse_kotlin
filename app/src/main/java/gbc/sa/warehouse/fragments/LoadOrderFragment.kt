package gbc.sa.warehouse.fragments

import android.app.Activity
import android.app.Dialog
import android.bluetooth.BluetoothAdapter
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.Window
import android.view.WindowManager
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.activity.result.contract.ActivityResultContracts
import androidx.databinding.DataBindingUtil
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.gson.Gson
import com.google.gson.JsonObject
import com.google.gson.reflect.TypeToken
import gbc.sa.warehouse.helper.CustomButton
import gbc.sa.warehouse.R
import gbc.sa.warehouse.adpters.LoadOrderAdapter
import gbc.sa.warehouse.databinding.FragmentLoadOrderBinding
import gbc.sa.warehouse.models.Item
import gbc.sa.warehouse.models.RouteModel
import gbc.sa.warehouse.restAPI.ApiClient
import gbc.sa.warehouse.restAPI.App
import gbc.sa.warehouse.restAPI.ServiceGenerator
import gbc.sa.warehouse.restAPI.UrlBuilder
import gbc.sa.warehouse.utils.LoadingSpinner
import gbc.sa.warehouse.utils.LoadPrinterController
import gbc.sa.warehouse.utils.StockPrintTable
import gbc.sa.warehouse.utils.Settings
import gbc.sa.warehouse.utils.UtilApp
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class LoadOrderFragment : Fragment() {

    private var _binding: FragmentLoadOrderBinding? = null
    private val binding get() = _binding!!
    private lateinit var loadOrderAdapter: LoadOrderAdapter

    private var arrItem = ArrayList<Item>()
    private var selectPosition = 0

    private var strRoute = ""
    private var strSalesman = ""
    private var strName = ""
    private var strLoadNumber = ""
    private var strOdoMeter = ""
    private var strChaiss = ""
    private var strVanLocation = ""

    private var isEdit = false
    private var isPrint = false
    private var printerController: LoadPrinterController? = null
    private val printerPermissions = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) {
        printerController?.onPermissionsResult(LoadPrinterController.PERMISSIONS)
    }
    private val enablePrinterBluetooth = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) {
        printerController?.onBluetoothResult(LoadPrinterController.ENABLE)
    }

    private lateinit var progressDialog: LoadingSpinner

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = DataBindingUtil.inflate(inflater, R.layout.fragment_load_order, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        progressDialog = LoadingSpinner(requireContext())

        val route = arguments?.getSerializable("route_data") as? RouteModel
        route?.let {
            strRoute = it.route ?: ""
            strSalesman = it.zone ?: ""
            strName = it.name ?: ""
            strChaiss = it.chasis ?: ""
            strVanLocation = it.vanLocation ?: ""
        }

        binding.imgBack.setOnClickListener {
            parentFragmentManager.popBackStack()
        }

        setupRecyclerView()
        callLoadSummaryAPI()

        binding.btnPost.setOnClickListener {
            if (!UtilApp.isNetworkAvailable(requireContext())) {
                UtilApp.displayAlert(requireContext(), getString(R.string.network_not_available))
                return@setOnClickListener
            }

            if (isPrint) {
                showPostConfirmationDialog()
            } else {
                callOdometerAPI(strChaiss)
            }
        }

        binding.btnReprint.setOnClickListener {
            if (isPrint) {
                dialogPrint()
            } else {
                isEdit = !isEdit
                val msg = if (isEdit) getString(R.string.editing_enabled) else getString(R.string.editing_disabled)
                Toast.makeText(requireContext(), msg, Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun setupRecyclerView() {
        loadOrderAdapter = LoadOrderAdapter(arrItem) { position ->
            if (isEdit) {
                selectPosition = position
                // TODO: Launch InputDialogActivity when created
                // val intent = Intent(requireContext(), InputDialogActivity::class.java)
                // intent.putExtra("item", arrItem[position])
                // startActivity(intent)
                val code = arrItem[position].itemCode ?: ""
                Toast.makeText(requireContext(), getString(R.string.editing_item_format, code), Toast.LENGTH_SHORT).show()
            }
        }
        binding.rvItems.layoutManager = LinearLayoutManager(requireContext())
        binding.rvItems.adapter = loadOrderAdapter
    }

    private fun callLoadSummaryAPI() {
        progressDialog.show()

        val map = HashMap<String?, String?>()
        map[App.PARAMS_DRIVER] = strSalesman
        val url = UrlBuilder.build(App.LOAD_SET, null, map)

        ApiClient.getService().getAPICall(url!!)
            .enqueue(object : Callback<JsonObject?> {

                override fun onResponse(
                    call: Call<JsonObject?>,
                    response: Response<JsonObject?>
                ) {
                    progressDialog.hide()
                    Log.d("LoadResponse", response.body().toString())

                    if (!isAdded) return

                    try {
                        val results = response.body()
                            ?.getAsJsonObject("d")
                            ?.getAsJsonArray("results")

                        arrItem.clear()

                        val items: ArrayList<Item> =
                            Gson().fromJson(
                                results,
                                object : TypeToken<ArrayList<Item>>() {}.type
                            )

                        arrItem.addAll(items)

                        if (arrItem.isNotEmpty()) {
                            val firstItem = arrItem[0]
                            strLoadNumber = firstItem?.loadNumber ?: ""
                            binding.tvTitle.text = getString(R.string.order_number_format, strLoadNumber)
                            binding.tvNo.text = strLoadNumber
                            if (firstItem?.printed == "X") {
                                isPrint = true
                                binding.btnPost.text = getString(R.string.btn_post)
                                binding.btnReprint.text = getString(R.string.btn_reprint)
                            } else {
                                isPrint = false
                            }
                            loadOrderAdapter.notifyDataSetChanged()
                            displayTotal()

                            firstItem?.zmessage?.let {
                                if (it.isNotBlank()) {
                                    showAlertAndFinish(it)
                                }
                            }

                        } else {
                            showAlertAndFinish(getString(R.string.no_load_found_alert))
                        }

                    } catch (e: Exception) {
                        Log.e("LoadError", e.toString())
                    }
                }

                override fun onFailure(
                    call: Call<JsonObject?>,
                    t: Throwable
                ) {
                    progressDialog.hide()
                    Log.e("LoadError", t.message ?: "Unknown Error")
                }
            })
    }

    private fun displayTotal() {
        var total = 0.0
        var totalCartoon = 0.0
        var totalShrink = 0.0

        for (item in arrItem) {
            val vanStock = item.qtyLeft?.toDoubleOrNull() ?: 0.0
            val newOrder = item.qty?.toDoubleOrNull() ?: 0.0
            val itemTotal = vanStock + newOrder
            total += itemTotal

            if (item.UOM.equals("CAR", ignoreCase = true)) {
                totalCartoon += itemTotal
            } else {
                totalShrink += itemTotal
            }
        }

        binding.tvTotalCarton.text = totalCartoon.toInt().toString()
        binding.tvShrink.text = totalShrink.toInt().toString()
        binding.tvGrandTotal.text = total.toInt().toString()
    }

    private fun showAlertAndFinish(message: String) {
        val dialog = Dialog(requireContext())
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.setContentView(R.layout.no_load_found) // Your XML layout
        dialog.setCancelable(false)

        dialog.window?.apply {
            setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
            setLayout(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        }

        val txtTitle = dialog.findViewById<TextView>(R.id.txtTitle)
        val txtMessage = dialog.findViewById<TextView>(R.id.txtMessage)
        val btnOk = dialog.findViewById<CustomButton>(R.id.btnOk)
        val btnCancel = dialog.findViewById<CustomButton>(R.id.btnCancel)

        btnCancel.visibility = View.GONE
        txtTitle.text = getString(R.string.alert)
        txtMessage.text = message

        btnOk.setOnClickListener {
            dialog.dismiss()
            parentFragmentManager.popBackStack()
        }

        dialog.show()
    }

    private fun showPostConfirmationDialog() {
        val dialog = Dialog(requireContext())
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.setContentView(R.layout.no_load_found)
        dialog.setCancelable(false)

        dialog.window?.apply {
            setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
            setLayout(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        }

        val txtTitle = dialog.findViewById<TextView>(R.id.txtTitle)
        val txtMessage = dialog.findViewById<TextView>(R.id.txtMessage)
        val btnOk = dialog.findViewById<CustomButton>(R.id.btnOk)
        val btnCancel = dialog.findViewById<CustomButton>(R.id.btnCancel)

        txtTitle.text = getString(R.string.alert)
        txtMessage.text = getString(R.string.confirm_post_load)
        btnOk.text = getString(R.string.yes)
        btnCancel.text = getString(R.string.no)

        btnCancel.setOnClickListener {
            dialog.dismiss()
        }

        btnOk.setOnClickListener {
            dialog.dismiss()
            if (UtilApp.isNetworkAvailable(requireContext())) {
                callPostLoadAPI()
            } else {
                UtilApp.displayAlert(requireContext(), getString(R.string.network_not_available))
            }
        }

        dialog.show()

//        AlertDialog.Builder(requireContext())
//            .setTitle("Alert")
//            .setMessage("Are you sure you want to post load?")
//            .setCancelable(false)
//            .setPositiveButton("Yes") { dialog, _ ->
//                dialog.dismiss()
//                if (UtilApp.isNetworkAvailable(requireContext())) {
//                    callPostLoadAPI()
//                } else {
//                    UtilApp.displayAlert(requireContext(), "Network not available. Please check your connection!")
//                }
//            }
//            .setNegativeButton("No") { dialog, _ -> dialog.dismiss() }
//            .show()
    }

    private fun callPostLoadAPI() {
        progressDialog.show()

        val jObjD = JsonObject()

        try {
            val jsonArray = com.google.gson.JsonArray()
            for (item in arrItem) {
                val mItem = JsonObject()
                mItem.addProperty("Route", strRoute)
                mItem.addProperty("material", item.itemCode)
                mItem.addProperty("qty_lo", item.qtyLeft)
                mItem.addProperty("qty", item.qty)
                jsonArray.add(mItem)
            }

            val jObj = JsonObject()
            jObj.addProperty("Route", strRoute)
            jObj.addProperty("Salesman", strSalesman)
            jObj.addProperty("Zloadnumber", strLoadNumber)
            jObj.addProperty("Zodometer", strOdoMeter)
            jObj.add("migoPostItemSet", jsonArray)
            jObjD.add("d", jObj)
        } catch (e: Exception) {
            Log.e("PostError", e.message ?: "")
        }

        val loginService = ServiceGenerator.createService(
            Settings.getString(App.USERNAME) ?: "",
            Settings.getString(App.PASSWORD) ?: ""
        )

        loginService.postInvoice(App.POST_LOAD, jObjD)
            .enqueue(object : Callback<JsonObject> {
                override fun onResponse(call: Call<JsonObject>, response: Response<JsonObject>) {
                    progressDialog.hide()
                    Log.e("Post Response:", response.toString())

                    if (!isAdded) return

                    if (response.body() != null) {
                        val jObj = response.body()?.getAsJsonObject("d")
                        if (jObj != null) {
                            val message = jObj.get("Zmessage")?.asString ?: ""
                            if (message.isEmpty()) {
                                AlertDialog.Builder(requireContext())
                                    .setTitle(R.string.alert)
                                    .setMessage(R.string.load_post_success)
                                    .setCancelable(false)
                                    .setPositiveButton(R.string.ok) { dialog, _ ->
                                        dialog.dismiss()
                                        parentFragmentManager.popBackStack()
                                    }
                                    .show()
                            } else {
                                UtilApp.displayAlert(requireContext(), message)
                            }
                        } else {
                            UtilApp.displayAlert(requireContext(), getString(R.string.blank_response))
                        }
                    }
                }

                override fun onFailure(call: Call<JsonObject>, t: Throwable) {
                    progressDialog.hide()
                    Log.e("Post Fail", t.message ?: "Unknown Error")
                }
            })
    }

    private fun callOdometerAPI(vehicleNo: String) {
        progressDialog.show()

        val url = App.ODOMETER_SET + "('$vehicleNo')" + "?\$format=json"
        val loginService = ServiceGenerator.createService(
            Settings.getString(App.USERNAME) ?: "",
            Settings.getString(App.PASSWORD) ?: ""
        )

        loginService.getAPICall(url)
            .enqueue(object : Callback<JsonObject> {
                override fun onResponse(call: Call<JsonObject>, response: Response<JsonObject>) {
                    progressDialog.hide()
                    Log.e("ODOMeter Response", response.toString())

                    if (!isAdded) return

                    if (response.body() != null) {
                        try {
                            val respon = response.body()?.getAsJsonObject("d")
                            val status = respon?.get("Zstatus")?.asString ?: ""
                            val message = respon?.get("Zcomment")?.asString ?: ""
                            val value = respon?.get("Zvalue")?.asString ?: ""
                            val chassiNumber = respon?.get("ChassisNum")?.asString ?: ""

                            if (status == "Y") {
                                displayOdometerDialog(value, chassiNumber)
                            } else {
                                UtilApp.displayAlert(requireContext(), message)
                            }
                        } catch (e: Exception) {
                            Log.e("OdoError", e.message ?: "")
                        }
                    } else {
                        UtilApp.displayAlert(requireContext(), getString(R.string.api_fail))
                    }
                }

                override fun onFailure(call: Call<JsonObject>, t: Throwable) {
                    progressDialog.hide()
                    Log.e("API Fail", t.message ?: "Unknown Error")
                }
            })
    }

    private fun displayOdometerDialog(odometer: String, chassiNo: String) {
        val dialog = Dialog(requireContext())
        dialog.requestWindowFeature(android.view.Window.FEATURE_NO_TITLE)
        dialog.setContentView(R.layout.odometer_popup)

        val manager = requireActivity().getSystemService(Activity.WINDOW_SERVICE) as WindowManager
        val lp = android.view.WindowManager.LayoutParams()
        lp.copyFrom(dialog.window?.attributes)
        lp.width = manager.defaultDisplay.width
        dialog.window?.attributes = lp
        dialog.setCancelable(false)
        dialog.show()

        dialog.findViewById<TextView>(R.id.tvVehicle).text = getString(R.string.vehicle_format, chassiNo)
        dialog.findViewById<TextView>(R.id.tvLastOdo).text = odometer

        val edOdo = dialog.findViewById<android.widget.EditText>(R.id.edtNewOdometer)

        dialog.findViewById<android.widget.Button>(R.id.btn_confirm).setOnClickListener {
            val newOdo = edOdo.text.toString()
            if (newOdo.isEmpty()) {
                Toast.makeText(requireContext(), getString(R.string.error_enter_current_odometer), Toast.LENGTH_LONG).show()
                return@setOnClickListener
            }

            val oldValue = odometer.toDoubleOrNull() ?: 0.0
            val newValue = newOdo.toDoubleOrNull() ?: 0.0

            if (oldValue >= newValue) {
                Toast.makeText(requireContext(), getString(R.string.error_odometer_greater_prev), Toast.LENGTH_LONG).show()
                return@setOnClickListener
            }

            val diff = newValue - oldValue
            if (diff > 1000) {
                Toast.makeText(requireContext(), getString(R.string.error_odometer_max_limit), Toast.LENGTH_LONG).show()
                return@setOnClickListener
            }

            dialog.dismiss()
            strOdoMeter = newOdo
            callPostOdometerAPI(chassiNo, strSalesman, newOdo)
        }

        dialog.findViewById<android.widget.Button>(R.id.btn_cancel).setOnClickListener {
            dialog.dismiss()
        }
    }

    private fun callPostOdometerAPI(vehicleNo: String, salesman: String, odometer: String) {
        progressDialog.show()

        val jObjD = JsonObject()
        try {
            jObjD.addProperty("Zsalesman", salesman)
            jObjD.addProperty("ChassisNum", vehicleNo)
            jObjD.addProperty("Zcomment", "")
            jObjD.addProperty("Zvalue", odometer)
            jObjD.addProperty("Zstatus", "")
        } catch (e: Exception) {
            Log.e("OdoPostError", e.message ?: "")
        }

        val loginService = ServiceGenerator.createService(
            Settings.getString(App.USERNAME) ?: "",
            Settings.getString(App.PASSWORD) ?: ""
        )

        loginService.postOdometer(App.ODOMETER_SET, jObjD)
            .enqueue(object : Callback<JsonObject> {
                override fun onResponse(call: Call<JsonObject>, response: Response<JsonObject>) {
                    progressDialog.hide()
                    Log.e("ODOMeter Response", response.toString())


                    if (!isAdded) return

                    if (response.body() != null) {
                        try {
                            val respon = response.body()?.getAsJsonObject("d")
                            val status = respon?.get("Zstatus")?.asString ?: ""
                            val message = respon?.get("Zcomment")?.asString ?: ""

                            if (status == "Y") {
                                dialogPrint()
                            } else {
                                UtilApp.displayAlert(requireContext(), message)
                            }
                        } catch (e: Exception) {
                            Log.e("OdoPostError", e.message ?: "")
                        }
                    } else {
                        UtilApp.displayAlert(requireContext(), getString(R.string.api_fail))
                    }
                }

                override fun onFailure(call: Call<JsonObject>, t: Throwable) {
                    progressDialog.hide()
                    Log.e("API Fail", t.message ?: "Unknown Error")
                }
            })
    }

    private fun dialogPrint() {
        val dialog = Dialog(requireContext())
        dialog.requestWindowFeature(android.view.Window.FEATURE_NO_TITLE)
        dialog.setContentView(R.layout.dialog_doprint)
        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)
        dialog.setCancelable(false)
        dialog.show()

        val width = (resources.displayMetrics.widthPixels * 0.9).toInt()

        dialog.window?.setLayout(
            width,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )

        dialog.findViewById<View>(R.id.ll_print).setOnClickListener {
            val jsonArray = createPrintData()
            dialog.dismiss()
            if (printerController == null) {
                printerController = LoadPrinterController(
                    requireActivity(),
                    { if (_binding != null) callbackFunction() },
                    object : LoadPrinterController.PermissionRequests {
                        override fun requestPermissions(permissions: Array<String>) {
                            printerPermissions.launch(permissions)
                        }
                        override fun enableBluetooth() {
                            enablePrinterBluetooth.launch(Intent(BluetoothAdapter.ACTION_REQUEST_ENABLE))
                        }
                    }
                )
            }
            printerController?.start(jsonArray)
        }

        dialog.findViewById<View>(R.id.ll_notprint).setOnClickListener {
            isPrint = true
            isEdit = false
            binding.btnPost.text = getString(R.string.btn_post)
            binding.btnReprint.text = getString(R.string.btn_reprint)
            dialog.dismiss()
        }
    }

    private fun callbackFunction() {
        isPrint = true
        isEdit = false
        binding.btnPost.text = getString(R.string.btn_post)
        binding.btnReprint.text = getString(R.string.btn_reprint)
    }

    private fun createPrintData(): org.json.JSONArray {
        val jArr = org.json.JSONArray()
        try {
            val jInter = org.json.JSONArray()
            val jDict = org.json.JSONObject()
            jDict.put(App.REQUEST, App.LOAD_SUMMARY_REQUEST)
            val mainArr = org.json.JSONObject()
            val dateFormat = SimpleDateFormat("dd-MM-yyyy", Locale.ENGLISH)
            val timeFormat = SimpleDateFormat("HH:mm:ss", Locale.ENGLISH)
            mainArr.put("Date", dateFormat.format(Date()))
            mainArr.put("Time", timeFormat.format(Date()))
            mainArr.put("Driver Code", strSalesman)
            mainArr.put("Driver Name", strName)
            mainArr.put("Plant", Settings.getString(App.PLANT) ?: "")
            mainArr.put("Location", Settings.getString(App.STORAGE_LOCATION) ?: "")
            mainArr.put("Load Number", strLoadNumber)
            mainArr.put("SalesOffice", Settings.getString(App.SALES_OFFICE) ?: "")
            mainArr.put("Truck", strChaiss)
            mainArr.put("Van", strVanLocation)
            mainArr.put("officeName", Settings.getString(App.OFFICE_NAME) ?: "")
            mainArr.put("User", Settings.getString(App.USERNAME) ?: "")
            mainArr.put("IsRePrint", if (isPrint) "yes" else "No")

            val headers = StockPrintTable.headers()
            mainArr.put("HEADERS", headers)

            val jData = org.json.JSONArray()
            for (item in arrItem) {
                val data = StockPrintTable.row(
                    item.itemCode ?: "", item.name ?: "",
                    item.qtyLeft ?: "0", item.qty ?: "0",
                    item.qty ?: "0", item.UOM ?: ""
                )
                jData.put(data)
            }
            mainArr.put("data", jData)
            jDict.put("mainArr", mainArr)
            jInter.put(jDict)
            jArr.put(jInter)

        } catch (e: Exception) {
            Log.e("PrintDataError", e.message ?: "")
        }
        return jArr
    }

    override fun onDestroyView() {
        printerController?.close()
        printerController = null
        super.onDestroyView()
        _binding = null
    }
}

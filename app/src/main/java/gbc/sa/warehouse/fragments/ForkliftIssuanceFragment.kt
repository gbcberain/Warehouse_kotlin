package gbc.sa.warehouse.fragments

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.fragment.app.Fragment
import com.bumptech.glide.Glide
import com.google.gson.Gson
import com.google.gson.JsonObject
import gbc.sa.warehouse.ForkliftActivity
import gbc.sa.warehouse.R
import gbc.sa.warehouse.databinding.FragmentForkliftIssuanceBinding
import gbc.sa.warehouse.models.ForkliftModel
import gbc.sa.warehouse.models.IssuanceSummaryModel
import gbc.sa.warehouse.restAPI.App
import gbc.sa.warehouse.restAPI.ServiceGenerator
import gbc.sa.warehouse.utils.LoadingSpinner
import gbc.sa.warehouse.utils.Settings
import gbc.sa.warehouse.utils.UtilApp
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ForkliftIssuanceFragment : Fragment() {

    private var _binding: FragmentForkliftIssuanceBinding? = null
    private val binding get() = _binding!!

    private var forklift: ForkliftModel? = null
    private var selectedFuelType: String = FUEL_CYLINDER
    private var photoUri: Uri? = null
    private var currentPhotoFile: File? = null
    private var isPhotoCaptured: Boolean = false
    private var progressDialog: LoadingSpinner? = null

    // Camera permission launcher
    private val cameraPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted ->
            if (isGranted) {
                launchCamera()
            } else {
                Toast.makeText(requireContext(), getString(R.string.camera_permission_required), Toast.LENGTH_SHORT).show()
            }
        }

    // Take photo launcher
    private val takePictureLauncher =
        registerForActivityResult(ActivityResultContracts.TakePicture()) { success ->
            if (success && currentPhotoFile != null && currentPhotoFile!!.exists()) {
                isPhotoCaptured = true
                binding.layoutPhotoPlaceholder.visibility = View.GONE
                binding.layoutPhotoPreview.visibility = View.VISIBLE
                Glide.with(this)
                    .load(currentPhotoFile)
                    .into(binding.ivCapturedMeter)
            } else {
                isPhotoCaptured = false
            }
        }

    companion object {
        private const val ARG_FORKLIFT = "arg_forklift"
        const val FUEL_CYLINDER = "Cylinder"
        const val FUEL_DIESEL = "Diesel"

        fun newInstance(forklift: ForkliftModel): ForkliftIssuanceFragment {
            val fragment = ForkliftIssuanceFragment()
            val args = Bundle()
            args.putSerializable(ARG_FORKLIFT, forklift)
            fragment.arguments = args
            return fragment
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            @Suppress("DEPRECATION")
            forklift = it.getSerializable(ARG_FORKLIFT) as? ForkliftModel
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentForkliftIssuanceBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        progressDialog = LoadingSpinner(requireContext())

        initForkliftHeader()
        initFuelTypeSelection()
        initCameraActions()
        initSubmitAction()

        binding.btnBackToList.setOnClickListener {
            parentFragmentManager.popBackStack()
        }
    }

    private fun initForkliftHeader() {
        forklift?.let { fl ->
            binding.tvSelectedForkliftId.text = fl.equipmentNumber ?: fl.licensePlate ?: "-"
            binding.tvSelectedForkliftModel.text = if (!fl.licensePlate.isNullOrBlank() && fl.licensePlate != fl.equipmentNumber) {
                getString(R.string.plate_chassis_format, fl.licensePlate, fl.chasis ?: "-")
            } else {
                getString(R.string.chassis_format, fl.chasis ?: "-")
            }

            val baseHours = fl.zHours?.trim()?.toDoubleOrNull()?.toInt() ?: 0
            val maxHours = baseHours + 6

            binding.tvLastMeterChip.visibility = View.VISIBLE
            binding.tvLastMeterChip.text = getString(R.string.last_hours_badge, baseHours)
            binding.tvMeterHint.text = getString(R.string.meter_reading_range_hint, baseHours, maxHours)
            binding.etHourMeter.hint = "e.g. $baseHours"

            selectFuelType(FUEL_CYLINDER)
        }
    }

    private fun initFuelTypeSelection() {
        binding.cardFuelCylinder.setOnClickListener {
            selectFuelType(FUEL_CYLINDER)
        }

        binding.cardFuelDiesel.setOnClickListener {
            selectFuelType(FUEL_DIESEL)
        }
    }

    private fun selectFuelType(fuelType: String) {
        selectedFuelType = fuelType

        if (fuelType == FUEL_CYLINDER) {
            binding.cardFuelCylinder.setBackgroundResource(R.drawable.bg_fuel_card_selected)
            binding.ivRadioCylinder.setImageResource(R.drawable.ic_radio_checked)
            binding.tvTitleCylinder.setTextColor(ContextCompat.getColor(requireContext(), R.color.primary))
            binding.ivIconCylinder.setColorFilter(ContextCompat.getColor(requireContext(), R.color.primary))

            binding.cardFuelDiesel.setBackgroundResource(R.drawable.bg_fuel_card_unselected)
            binding.ivRadioDiesel.setImageResource(R.drawable.ic_radio_unchecked)
            binding.tvTitleDiesel.setTextColor(ContextCompat.getColor(requireContext(), R.color.text_primary))
            binding.ivIconDiesel.setColorFilter(ContextCompat.getColor(requireContext(), R.color.text_hint))

            binding.tvQuantityLabel.text = getString(R.string.enter_cylinders_issued)
            binding.tvQuantityUnitTag.text = getString(R.string.units)
            binding.etFuelQuantity.setText("1")
            binding.etFuelQuantity.isEnabled = false
            binding.etFuelQuantity.isFocusable = false
            binding.etFuelQuantity.isFocusableInTouchMode = false
            binding.etFuelQuantity.setTextColor(ContextCompat.getColor(requireContext(), R.color.text_primary))
            binding.etFuelQuantity.error = null
        } else {
            binding.cardFuelDiesel.setBackgroundResource(R.drawable.bg_fuel_card_selected)
            binding.ivRadioDiesel.setImageResource(R.drawable.ic_radio_checked)
            binding.tvTitleDiesel.setTextColor(ContextCompat.getColor(requireContext(), R.color.teal_700))
            binding.ivIconDiesel.setColorFilter(ContextCompat.getColor(requireContext(), R.color.teal_700))

            binding.cardFuelCylinder.setBackgroundResource(R.drawable.bg_fuel_card_unselected)
            binding.ivRadioCylinder.setImageResource(R.drawable.ic_radio_unchecked)
            binding.tvTitleCylinder.setTextColor(ContextCompat.getColor(requireContext(), R.color.text_primary))
            binding.ivIconCylinder.setColorFilter(ContextCompat.getColor(requireContext(), R.color.text_hint))

            binding.tvQuantityLabel.text = getString(R.string.enter_diesel_quantity)
            binding.tvQuantityUnitTag.text = getString(R.string.liters)
            binding.etFuelQuantity.isEnabled = true
            binding.etFuelQuantity.isFocusable = true
            binding.etFuelQuantity.isFocusableInTouchMode = true
            if (binding.etFuelQuantity.text.toString().trim() == "1") {
                binding.etFuelQuantity.setText("")
            }
            binding.etFuelQuantity.hint = getString(R.string.hint_quantity_diesel)
            binding.etFuelQuantity.error = null
        }
    }

    private fun initCameraActions() {
        binding.layoutPhotoPlaceholder.setOnClickListener {
            checkCameraPermissionAndLaunch()
        }

        binding.btnRetakePhoto.setOnClickListener {
            checkCameraPermissionAndLaunch()
        }
    }

    private fun checkCameraPermissionAndLaunch() {
        when {
            ContextCompat.checkSelfPermission(
                requireContext(),
                Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED -> {
                launchCamera()
            }
            shouldShowRequestPermissionRationale(Manifest.permission.CAMERA) -> {
                cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
            }
            else -> {
                cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
            }
        }
    }

    private fun launchCamera() {
        try {
            val photoFile = createImageFile()
            currentPhotoFile = photoFile
            photoUri = FileProvider.getUriForFile(
                requireContext(),
                "${requireContext().packageName}.fileprovider",
                photoFile
            )
            takePictureLauncher.launch(photoUri)
        } catch (e: Exception) {
            Toast.makeText(requireContext(), getString(R.string.error_opening_camera, e.message ?: ""), Toast.LENGTH_SHORT).show()
        }
    }

    private fun createImageFile(): File {
        val timeStamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.ENGLISH).format(Date())
        val storageDir = requireContext().cacheDir
        return File.createTempFile("METER_${timeStamp}_", ".jpg", storageDir)
    }

    private fun initSubmitAction() {
        binding.btnSubmitIssuance.setOnClickListener {
            validateAndSubmit()
        }
    }

    private fun validateAndSubmit() {
        val quantityStr = if (selectedFuelType == FUEL_CYLINDER) "1" else binding.etFuelQuantity.text.toString().trim()
        val hourMeterStr = binding.etHourMeter.text.toString().trim()

        if (quantityStr.isEmpty()) {
            binding.etFuelQuantity.error = getString(R.string.error_enter_quantity)
            binding.etFuelQuantity.requestFocus()
            Toast.makeText(requireContext(), getString(R.string.error_enter_quantity), Toast.LENGTH_SHORT).show()
            return
        }

        val quantity = quantityStr.toDoubleOrNull()
        if (quantity == null || quantity <= 0.0) {
            binding.etFuelQuantity.error = getString(R.string.error_quantity_greater_zero)
            binding.etFuelQuantity.requestFocus()
            Toast.makeText(requireContext(), getString(R.string.error_quantity_greater_zero), Toast.LENGTH_SHORT).show()
            return
        }

        if (hourMeterStr.isEmpty()) {
            binding.etHourMeter.error = getString(R.string.error_enter_hour_meter)
            binding.etHourMeter.requestFocus()
            Toast.makeText(requireContext(), getString(R.string.error_enter_hour_meter), Toast.LENGTH_SHORT).show()
            return
        }

        val currentHourMeter = hourMeterStr.toIntOrNull()
        if (currentHourMeter == null) {
            binding.etHourMeter.error = getString(R.string.error_number_only_no_decimal)
            binding.etHourMeter.requestFocus()
            Toast.makeText(requireContext(), getString(R.string.error_number_only_no_decimal), Toast.LENGTH_SHORT).show()
            return
        }

        val baseHours = forklift?.zHours?.trim()?.toDoubleOrNull()?.toInt() ?: 0
        val maxHours = baseHours + 6

        if (currentHourMeter < baseHours) {
            val msg = getString(R.string.error_reading_less_than_base, baseHours)
            binding.etHourMeter.error = msg
            binding.etHourMeter.requestFocus()
            Toast.makeText(requireContext(), msg, Toast.LENGTH_SHORT).show()
            return
        }

        if (currentHourMeter > maxHours) {
            val msg = getString(R.string.error_reading_exceed_max, maxHours)
            binding.etHourMeter.error = msg
            binding.etHourMeter.requestFocus()
            Toast.makeText(requireContext(), msg, Toast.LENGTH_SHORT).show()
            return
        }

        val formattedQty = if (quantity % 1.0 == 0.0) quantity.toInt().toString() else quantityStr

        callPostForkliftIssuance(formattedQty, currentHourMeter, baseHours)
    }

    private fun callPostForkliftIssuance(quantityStr: String, currentHourMeter: Int, baseHours: Int) {
        progressDialog?.show()

        val jObj = JsonObject().apply {
            addProperty("ForkliftId", forklift?.equipmentNumber ?: "")
            addProperty("ZissuanceType", if (selectedFuelType == FUEL_DIESEL) "D" else "C")
            addProperty("Zqty", quantityStr)
            addProperty("Zuser", Settings.getString(App.USERNAME) ?: "")
            addProperty("Zmessage", "")
            addProperty("Zhours", currentHourMeter.toString())
        }

        val service = ServiceGenerator.createService(
            Settings.getString(App.USERNAME) ?: "",
            Settings.getString(App.PASSWORD) ?: ""
        )

        service.postForkliftIssuance(App.FORKLIFT_POST_SET, jObj)
            .enqueue(object : Callback<JsonObject> {
                override fun onResponse(call: Call<JsonObject>, response: Response<JsonObject>) {
                    progressDialog?.hide()
                    if (!isAdded) return

                    if (response.isSuccessful && response.body() != null) {
                        val body = response.body()
                        val dObj = body?.getAsJsonObject("d") ?: body
                        val status = dObj?.get("Zstatus")?.asString ?: ""
                        val message = dObj?.get("Zmessage")?.asString
                            ?: dObj?.get("Message")?.asString
                            ?: ""

                        if (status.equals("S", ignoreCase = true)) {
                            val successMsg = if (message.isNotBlank()) message else getString(R.string.issuance_submitted_success)
                            AlertDialog.Builder(requireContext())
                                .setTitle(R.string.alert)
                                .setMessage(successMsg)
                                .setCancelable(false)
                                .setPositiveButton(R.string.ok) { dialog, _ ->
                                    dialog.dismiss()

                                    // Update in-memory forklift model with the submitted reading
                                    forklift?.zHours = currentHourMeter.toString()

                                    navigateToSummary(currentHourMeter, baseHours, quantityStr, isSuccess = true)
                                }
                                .show()
                        } else {
                            val errorMsg = if (message.isNotBlank()) message else getString(R.string.failed_to_submit_issuance)
                            AlertDialog.Builder(requireContext())
                                .setTitle(R.string.alert)
                                .setMessage(errorMsg)
                                .setCancelable(false)
                                .setPositiveButton(R.string.ok) { dialog, _ ->
                                    dialog.dismiss()
                                    navigateToSummary(currentHourMeter, baseHours, quantityStr, isSuccess = false, errorMessage = errorMsg)
                                }
                                .show()
                        }
                    } else {
                        val errorMsg = getString(R.string.failed_to_submit_issuance)
                        AlertDialog.Builder(requireContext())
                            .setTitle(R.string.alert)
                            .setMessage(errorMsg)
                            .setCancelable(false)
                            .setPositiveButton(R.string.ok) { dialog, _ ->
                                dialog.dismiss()
                                navigateToSummary(currentHourMeter, baseHours, quantityStr, isSuccess = false, errorMessage = errorMsg)
                            }
                            .show()
                    }
                }

                override fun onFailure(call: Call<JsonObject>, t: Throwable) {
                    progressDialog?.hide()
                    if (!isAdded) return
                    val errorMsg = t.message ?: getString(R.string.network_error_retry)
                    AlertDialog.Builder(requireContext())
                        .setTitle(R.string.alert)
                        .setMessage(errorMsg)
                        .setCancelable(false)
                        .setPositiveButton(R.string.ok) { dialog, _ ->
                            dialog.dismiss()
                            navigateToSummary(currentHourMeter, baseHours, quantityStr, isSuccess = false, errorMessage = errorMsg)
                        }
                        .show()
                    Log.e("POST_ISSUANCE_ERROR", t.toString())
                }
            })
    }

    private fun navigateToSummary(
        currentHourMeter: Int,
        baseHours: Int,
        quantityStr: String,
        isSuccess: Boolean,
        errorMessage: String? = null
    ) {
        val unit = if (selectedFuelType == FUEL_CYLINDER) getString(R.string.units) else getString(R.string.liters)
        val elapsed = (currentHourMeter - baseHours).toDouble()
        val timestamp = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.ENGLISH).format(Date())

        val summary = IssuanceSummaryModel(
            forklift = forklift!!,
            fuelType = selectedFuelType,
            quantity = quantityStr,
            unit = unit,
            previousMeter = baseHours.toDouble(),
            currentMeter = currentHourMeter.toDouble(),
            elapsedHours = elapsed,
            photoPath = currentPhotoFile?.absolutePath,
            timestamp = timestamp,
            storageLocation = forklift?.lgort ?: "1101",
            isSuccess = isSuccess,
            errorMessage = errorMessage
        )

        val summaryFragment = IssuanceSuccessFragment.newInstance(summary)
        (requireActivity() as? ForkliftActivity)?.loadFragment(summaryFragment, true)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

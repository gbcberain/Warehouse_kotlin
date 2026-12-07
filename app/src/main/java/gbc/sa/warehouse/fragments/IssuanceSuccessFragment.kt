package gbc.sa.warehouse.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentManager
import com.bumptech.glide.Glide
import gbc.sa.warehouse.R
import gbc.sa.warehouse.databinding.FragmentIssuanceSuccessBinding
import gbc.sa.warehouse.models.IssuanceSummaryModel
import java.io.File
import java.util.Locale

class IssuanceSuccessFragment : Fragment() {

    private var _binding: FragmentIssuanceSuccessBinding? = null
    private val binding get() = _binding!!

    private var summary: IssuanceSummaryModel? = null

    companion object {
        private const val ARG_SUMMARY = "arg_summary"

        fun newInstance(summary: IssuanceSummaryModel): IssuanceSuccessFragment {
            val fragment = IssuanceSuccessFragment()
            val args = Bundle()
            args.putSerializable(ARG_SUMMARY, summary)
            fragment.arguments = args
            return fragment
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            @Suppress("DEPRECATION")
            summary = it.getSerializable(ARG_SUMMARY) as? IssuanceSummaryModel
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentIssuanceSuccessBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        bindSummaryDetails()
    }

    private fun bindSummaryDetails() {
        summary?.let { s ->
            val isSuccess = s.isSuccess

            if (isSuccess) {
                // Success View State
                binding.tvHeaderTitle.text = getString(R.string.issuance_summary)
                binding.ivStatusIcon.setImageResource(R.drawable.ic_success_circle)
                binding.tvStatusTitle.text = getString(R.string.issuance_successful)
                binding.tvStatusTitle.setTextColor(ContextCompat.getColor(requireContext(), R.color.text_primary))
                binding.tvStatusDesc.text = getString(R.string.issuance_success_desc)
                binding.tvCardTitle.text = getString(R.string.transaction_summary)
                binding.layoutErrorBanner.visibility = View.GONE
                binding.tvSummaryCurrLabel.text = getString(R.string.current_recorded)
                binding.tvSummaryCurrLabel.setTextColor(ContextCompat.getColor(requireContext(), R.color.primary))
                binding.tvSummaryElapsed.visibility = View.VISIBLE

                binding.btnBackToFleet.text = getString(R.string.back_to_forklift_fleet)
                binding.btnBackToFleet.setOnClickListener {
                    // Pop back to root fragment (ForkliftListFragment)
                    parentFragmentManager.popBackStack(null, FragmentManager.POP_BACK_STACK_INCLUSIVE)
                }
                binding.btnSecondaryFleet.visibility = View.GONE
            } else {
                // Fail View State
                binding.tvHeaderTitle.text = getString(R.string.issuance_failed)
                binding.ivStatusIcon.setImageResource(R.drawable.ic_fail_circle)
                binding.tvStatusTitle.text = getString(R.string.issuance_failed)
                binding.tvStatusTitle.setTextColor(ContextCompat.getColor(requireContext(), R.color.errorColor))

                val desc = if (!s.errorMessage.isNullOrBlank()) s.errorMessage else getString(R.string.issuance_failed_desc)
                binding.tvStatusDesc.text = desc
                binding.tvCardTitle.text = getString(R.string.attempted_issuance_details)

                if (!s.errorMessage.isNullOrBlank()) {
                    binding.layoutErrorBanner.visibility = View.VISIBLE
                    binding.tvErrorDetails.text = s.errorMessage
                } else {
                    binding.layoutErrorBanner.visibility = View.GONE
                }

                binding.tvSummaryCurrLabel.text = getString(R.string.current_attempted)
                binding.tvSummaryCurrLabel.setTextColor(ContextCompat.getColor(requireContext(), R.color.text_secondary))
                binding.tvSummaryElapsed.visibility = View.GONE // Hide elapsed badge on fail

                // Primary button: Try Again (pops back to ForkliftIssuanceFragment so user can modify & retry)
                binding.btnBackToFleet.text = getString(R.string.try_again)
                binding.btnBackToFleet.setOnClickListener {
                    parentFragmentManager.popBackStack()
                }

                // Secondary button: Return to fleet directly
                binding.btnSecondaryFleet.visibility = View.VISIBLE
                binding.btnSecondaryFleet.text = getString(R.string.back_to_forklift_fleet)
                binding.btnSecondaryFleet.setOnClickListener {
                    parentFragmentManager.popBackStack(null, FragmentManager.POP_BACK_STACK_INCLUSIVE)
                }
            }

            binding.tvSummaryTimestamp.text = s.timestamp

            binding.tvSummaryForkliftId.text = s.forklift.equipmentNumber ?: s.forklift.licensePlate ?: "-"
            binding.tvSummaryForkliftModel.text = if (!s.forklift.licensePlate.isNullOrBlank() && s.forklift.licensePlate != s.forklift.equipmentNumber) {
                getString(R.string.plate_chassis_format, s.forklift.licensePlate, s.forklift.chasis ?: "-")
            } else {
                getString(R.string.chassis_format, s.forklift.chasis ?: "-")
            }

            binding.tvSummaryFuelType.text = s.fuelType
            if (s.fuelType.equals(ForkliftIssuanceFragment.FUEL_CYLINDER, ignoreCase = true)) {
                binding.ivSummaryFuelIcon.setImageResource(R.drawable.ic_gas_cylinder)
            } else {
                binding.ivSummaryFuelIcon.setImageResource(R.drawable.ic_fuel_pump)
            }

            binding.tvSummaryQuantity.text = getString(R.string.quantity_value_format, s.quantity, s.unit)

            val prevVal = if (s.previousMeter % 1.0 == 0.0) s.previousMeter.toInt().toString() else s.previousMeter.toString()
            val currVal = if (s.currentMeter % 1.0 == 0.0) s.currentMeter.toInt().toString() else s.currentMeter.toString()
            binding.tvSummaryPrevMeter.text = getString(R.string.hours_value_format, prevVal)
            binding.tvSummaryCurrMeter.text = getString(R.string.hours_value_format, currVal)

            val diff = s.elapsedHours
            val diffVal = if (diff % 1.0 == 0.0) diff.toInt().toString() else String.format(Locale.ENGLISH, "%.1f", diff)
            binding.tvSummaryElapsed.text = getString(R.string.elapsed_hours_format, diffVal)

            binding.tvSummaryLocation.text = s.storageLocation

            if (!s.photoPath.isNullOrEmpty()) {
                val file = File(s.photoPath)
                if (file.exists()) {
                    binding.layoutSummaryPhotoRow.visibility = View.VISIBLE
                    binding.dividerPhoto.visibility = View.VISIBLE
                    Glide.with(this)
                        .load(file)
                        .into(binding.ivSummaryPhoto)
                }
            } else {
                binding.layoutSummaryPhotoRow.visibility = View.GONE
                binding.dividerPhoto.visibility = View.GONE
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

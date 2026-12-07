package gbc.sa.warehouse.fragments

import android.app.Dialog
import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.gson.Gson
import com.google.gson.JsonObject
import com.google.gson.reflect.TypeToken
import gbc.sa.warehouse.ForkliftActivity
import gbc.sa.warehouse.R
import gbc.sa.warehouse.SelectRoleActivity
import gbc.sa.warehouse.adpters.ForkliftAdapter
import gbc.sa.warehouse.databinding.FragmentForkliftListBinding
import gbc.sa.warehouse.models.ForkliftModel
import gbc.sa.warehouse.restAPI.App
import gbc.sa.warehouse.restAPI.ServiceGenerator
import gbc.sa.warehouse.restAPI.UrlBuilder
import gbc.sa.warehouse.utils.LoadingSpinner
import gbc.sa.warehouse.utils.Settings
import gbc.sa.warehouse.utils.UtilApp
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class ForkliftListFragment : Fragment() {

    private var _binding: FragmentForkliftListBinding? = null
    private val binding get() = _binding!!

    private lateinit var adapter: ForkliftAdapter
    private var forkliftList = ArrayList<ForkliftModel>()

    private var progressDialog: LoadingSpinner? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentForkliftListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val storageLoc = Settings.getString(App.STORAGE_LOCATION) ?: "1101"
        binding.tvStorageLocation.text = getString(R.string.storage_location_prefix, storageLoc)

        progressDialog = LoadingSpinner(requireContext())
        loadForklifts(storageLoc)

        binding.btnTranslate.setOnClickListener {
            UtilApp.showLanguageDialog(requireActivity())
        }

        binding.btnSignOut.setOnClickListener {
            showSignOutDialog()
        }

        binding.etSearchForklift.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                if (::adapter.isInitialized) {
                    adapter.filter(s?.toString() ?: "")
                }
            }
        })
    }

    private fun loadForklifts(storageLoc: String) {
        progressDialog!!.show()

        val url = UrlBuilder.buildOData(
            App.FORKLIFT_USER_AUTH_SET,
            App.PARAMS_UNAME,
            Settings.getString(App.USERNAME)?.toUpperCase()
        )
        val service = ServiceGenerator.createService(
            Settings.getString(App.USERNAME) ?: "",
            Settings.getString(App.PASSWORD) ?: ""
        )

        service.getAPICall(url)
            .enqueue(object : Callback<JsonObject> {
                override fun onResponse(call: Call<JsonObject>, response: Response<JsonObject>) {
                    if (!isAdded) return

                    if (response.isSuccessful && response.body() != null) {
                        try {
                            val arrForklift = Gson().fromJson(
                                response.body()?.get("d")?.asJsonObject
                                    ?.getAsJsonArray("results").toString(),
                                object : TypeToken<List<ForkliftModel>>() {}.type
                            ) as? List<ForkliftModel> ?: emptyList()

                            if (arrForklift.isNotEmpty()) {
                                val firstItem = arrForklift[0]
                                if (!firstItem.message.isNullOrBlank()) {
                                    forkliftList.clear()
                                    binding.tvForkliftCount.text = getString(R.string.active_forklifts_count, 0)
                                    binding.rvForklifts.adapter = null
                                    UtilApp.displayAlert(requireContext(), firstItem.message!!)
                                } else {
                                    val validForklifts = arrForklift.filter { !it.equipmentNumber.isNullOrBlank() }
                                    if (validForklifts.isNotEmpty()) {
                                        forkliftList = ArrayList(validForklifts)

                                        if (!forkliftList[0].lgort.isNullOrEmpty()) {
                                            binding.tvStorageLocation.text = getString(R.string.storage_location_prefix, forkliftList[0].lgort)
                                            Settings.setString(App.STORAGE_LOCATION, forkliftList[0].lgort)
                                        }

                                        binding.tvForkliftCount.text = getString(R.string.active_forklifts_count, forkliftList.size)

                                        val json = Gson().toJson(forkliftList)
                                        Settings.setString(App.ALLFORKLIFT, json)

                                        adapter = ForkliftAdapter(forkliftList) { selectedForklift ->
                                            openIssuanceFragment(selectedForklift)
                                        }
                                        binding.rvForklifts.layoutManager = LinearLayoutManager(requireContext())
                                        binding.rvForklifts.adapter = adapter
                                    } else {
                                        binding.tvForkliftCount.text = getString(R.string.active_forklifts_count, 0)
                                        UtilApp.displayAlert(requireContext(), getString(R.string.no_forklifts_retrieved))
                                    }
                                }
                            } else {
                                binding.tvForkliftCount.text = getString(R.string.active_forklifts_count, 0)
                                UtilApp.displayAlert(requireContext(), getString(R.string.no_forklifts_retrieved))
                            }
                        } catch (e: Exception) {
                            Log.e("Msg", e.message ?: "")
                        }

                        progressDialog!!.hide()
                    } else {
                        progressDialog!!.hide()
                        UtilApp.displayAlert(requireContext(), getString(R.string.failed_to_load_forklifts))
                    }
                }

                override fun onFailure(call: Call<JsonObject>, t: Throwable) {
                    if (!isAdded) return
                    progressDialog!!.hide()
                    UtilApp.displayAlert(requireContext(), t.message ?: getString(R.string.something_went_wrong))
                    Log.e("FORKLIFT_ERROR", t.toString())
                }
            })
    }

    private fun openIssuanceFragment(forklift: ForkliftModel) {
        val issuanceFragment = ForkliftIssuanceFragment.newInstance(forklift)
        (requireActivity() as? ForkliftActivity)?.loadFragment(issuanceFragment, true)
    }

    private fun showSignOutDialog() {
        val dialog = Dialog(requireContext())
        dialog.setContentView(R.layout.sign_out)
        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)
        dialog.setCancelable(false)

        val btnCancel = dialog.findViewById<Button>(R.id.btnCancel)
        val btnSignOut = dialog.findViewById<Button>(R.id.btnSignOut)

        btnCancel.setOnClickListener {
            dialog.dismiss()
        }

        btnSignOut.setOnClickListener {
            dialog.dismiss()
            Settings.clearPreferenceStore()
            Settings.setBoolean(App.IS_LOGIN, false)
            val intent = Intent(requireContext(), SelectRoleActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
        }

        dialog.show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

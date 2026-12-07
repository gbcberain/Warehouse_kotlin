package gbc.sa.warehouse.fragments

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import androidx.databinding.DataBindingUtil
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import gbc.sa.warehouse.SelectRoleActivity
import gbc.sa.warehouse.R
import gbc.sa.warehouse.adpters.RoutesAdapter
import gbc.sa.warehouse.databinding.FragmentHomeBinding
import gbc.sa.warehouse.helper.AppConstants
import gbc.sa.warehouse.models.RouteModel
import gbc.sa.warehouse.restAPI.App
import gbc.sa.warehouse.utils.Settings
import gbc.sa.warehouse.utils.UtilApp

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!
    private lateinit var adapter: RoutesAdapter
    private var routeList = ArrayList<RouteModel>()
    private var isLogOutClick = false

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = DataBindingUtil.inflate(inflater, R.layout.fragment_home, container, false)
        return binding.root
    }


    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        loadRoutes()
        binding.imgTranslate.setOnClickListener {
            UtilApp.showLanguageDialog(requireActivity())
        }
        binding.imgBack.setOnClickListener {
            showSignOutDialog()
        }
        binding.etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                adapter.filter(s?.toString() ?: "")
            }
        })
    }

    private fun loadRoutes() {
        val gson = Gson()
        val type = object : TypeToken<ArrayList<RouteModel>>() {}.type
        routeList = gson.fromJson(Settings.getString(App.ALLROUTE), type) as? ArrayList<RouteModel> ?: ArrayList()
        setupRecyclerView()
    }

    private fun setupRecyclerView() {
        adapter = RoutesAdapter(routeList) { route ->
            val fragment = LoadOrderFragment()

            val bundle = Bundle()
            bundle.putSerializable("route_data", route)
            fragment.arguments = bundle
            AppConstants.loadFragmentFull(
                parentFragmentManager,
                fragment,
                "LoadOrderFragment"
            )
        }
        binding.rvRouteSummary.layoutManager = LinearLayoutManager(requireContext())
        binding.rvRouteSummary.adapter = adapter
    }
    private fun showSignOutDialog() {
        val dialog = android.app.Dialog(requireContext())
        dialog.setContentView(R.layout.sign_out)
        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)
        dialog.setCancelable(false)
        val btnCancel = dialog.findViewById<Button>(R.id.btnCancel)
        val btnSignOut = dialog.findViewById<Button>(R.id.btnSignOut)
        btnCancel.setOnClickListener {
            dialog.dismiss()
        }
        btnSignOut.setOnClickListener {
            isLogOutClick = false
            dialog.dismiss()

            //Clear all Preference
            Settings.clearPreferenceStore()
            Settings.setBoolean(App.IS_LOGIN, false)
            val intent = Intent(requireContext(), SelectRoleActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)

//            dialog.dismiss()
//            requireActivity()
//                .onBackPressedDispatcher
//                .onBackPressed()
        }
        dialog.show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
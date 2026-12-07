package gbc.sa.warehouse.adpters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import gbc.sa.warehouse.R
import gbc.sa.warehouse.databinding.RowRouteSummeryBinding
import gbc.sa.warehouse.models.RouteModel

class RoutesAdapter(
    private val routeList: List<RouteModel>,
    private val onArrowClick: (RouteModel) -> Unit
) : RecyclerView.Adapter<RoutesAdapter.RouteHolder>() {

    private var filteredList = routeList.toList()

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RouteHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.row_route_summery, parent, false)
        return RouteHolder(RowRouteSummeryBinding.bind(view))
    }

    override fun onBindViewHolder(holder: RouteHolder, position: Int) {
        val item = filteredList[position]
        val context = holder.itemView.context
        holder.binding.tvSalesmanId.text = if (item.zone.isNullOrBlank()) "-" else item.zone
        holder.binding.tvSalesmanName.text = if (item.name.isNullOrBlank()) "-" else item.name
        val balanceVal = if (item.balance.isNullOrBlank()) "0" else item.balance
        holder.binding.tvCredit.text = context.getString(R.string.credit_format, balanceVal)
        val chasisVal = if (item.chasis.isNullOrBlank()) "-" else item.chasis
        holder.binding.tvVehicle.text = context.getString(R.string.vehicle_format, chasisVal)
        holder.binding.imgArrow.setOnClickListener {
            onArrowClick(item)
        }
    }


    override fun getItemCount(): Int = filteredList.size

    fun filter(query: String) {
        filteredList = if (query.isBlank()) {
            routeList
        } else {
            routeList.filter { item ->
                item.name?.contains(query, ignoreCase = true) == true ||
                item.zone?.contains(query, ignoreCase = true) == true ||
                item.chasis?.contains(query, ignoreCase = true) == true
            }
        }
        notifyDataSetChanged()
    }

    class RouteHolder(
        val binding: RowRouteSummeryBinding
    ) : RecyclerView.ViewHolder(binding.root)



}
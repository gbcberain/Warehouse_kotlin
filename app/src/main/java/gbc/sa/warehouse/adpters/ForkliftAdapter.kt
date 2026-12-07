package gbc.sa.warehouse.adpters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import gbc.sa.warehouse.R
import gbc.sa.warehouse.databinding.RowForkliftItemBinding
import gbc.sa.warehouse.models.ForkliftModel

class ForkliftAdapter(
    private val forkliftList: List<ForkliftModel>,
    private val onItemClick: (ForkliftModel) -> Unit
) : RecyclerView.Adapter<ForkliftAdapter.ForkliftViewHolder>() {

    private var filteredList = forkliftList.toList()

    inner class ForkliftViewHolder(val binding: RowForkliftItemBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ForkliftViewHolder {
        val binding = RowForkliftItemBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ForkliftViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ForkliftViewHolder, position: Int) {
        val item = filteredList[position]
        val context = holder.itemView.context
        holder.binding.tvEquipmentNumber.text = if (item.equipmentNumber.isNullOrBlank()) "-" else item.equipmentNumber
        holder.binding.tvLgort.text = if (item.lgort.isNullOrBlank()) "-" else item.lgort
        val chasisVal = if (item.chasis.isNullOrBlank()) "-" else item.chasis
        holder.binding.tvChasis.text = context.getString(R.string.chassis_format, chasisVal)
        val plateVal = if (item.licensePlate.isNullOrBlank()) "-" else item.licensePlate
        holder.binding.tvLicensePlate.text = context.getString(R.string.plate_format, plateVal)

        holder.binding.cardForkliftItem.setOnClickListener {
            onItemClick(item)
        }
    }

    override fun getItemCount(): Int = filteredList.size

    fun filter(query: String) {
        filteredList = if (query.isBlank()) {
            forkliftList
        } else {
            forkliftList.filter { item ->
                (item.equipmentNumber?.contains(query, ignoreCase = true) == true) ||
                (item.licensePlate?.contains(query, ignoreCase = true) == true) ||
                (item.chasis?.contains(query, ignoreCase = true) == true) ||
                (item.lgort?.contains(query, ignoreCase = true) == true)
            }
        }
        notifyDataSetChanged()
    }
}

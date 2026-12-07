package gbc.sa.warehouse.adpters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import gbc.sa.warehouse.R
import gbc.sa.warehouse.databinding.RowLoadOrderBinding
import gbc.sa.warehouse.models.Item

class LoadOrderAdapter(
    private val list: List<Item>,
    private val onItemClick: ((Int) -> Unit)? = null
) : RecyclerView.Adapter<LoadOrderAdapter.ViewHolder>() {

    class ViewHolder(val binding: RowLoadOrderBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = RowLoadOrderBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = list[position]

        holder.binding.linMain.setBackgroundResource(if(position % 2 == 0) R.color.white else R.color.screenBgColor)

        holder.binding.tvItemCode.text = item.itemCode
        holder.binding.tvDescription.text = item.name
        holder.binding.tvVanStock.text = item.qtyLeft
        holder.binding.tvNewOrder.text = item.qty
        val vanStock = item.qtyLeft?.toDoubleOrNull() ?: 0.0
        val newOrder = item.qty?.toDoubleOrNull() ?: 0.0
        holder.binding.tvTotal.text = (vanStock + newOrder).toInt().toString()

        holder.binding.root.setOnClickListener {
            onItemClick?.invoke(position)
        }
    }

    override fun getItemCount() = list.size
}

package com.bhavesh.shopeasy

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import coil.load
import com.bhavesh.shopeasy.databinding.ItemRowBinding

data class Row(
    val id: Long, val title: String, val subtitle: String,
    val image: String? = null, val primary: String? = null, val secondary: String? = null
)

class RowAdapter(private val onClick: (Row, Boolean) -> Unit) :
    ListAdapter<Row, RowAdapter.Holder>(Diff) {

    class Holder(val binding: ItemRowBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        Holder(ItemRowBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(holder: Holder, position: Int) = with(holder.binding) {
        val row = getItem(position)
        title.text = row.title
        subtitle.text = row.subtitle
        image.isVisible = row.image != null
        image.load(row.image)
        primary.isVisible = row.primary != null
        primary.text = row.primary
        primary.setOnClickListener { onClick(row, true) }
        secondary.isVisible = row.secondary != null
        secondary.text = row.secondary
        secondary.setOnClickListener { onClick(row, false) }
    }

    private object Diff : DiffUtil.ItemCallback<Row>() {
        override fun areItemsTheSame(a: Row, b: Row) = a.id == b.id
        override fun areContentsTheSame(a: Row, b: Row) = a == b
    }
}

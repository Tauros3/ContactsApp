package com.example.contactsapp.ui.list

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.contactsapp.R
import com.example.contactsapp.data.ContactEntity

class ContactAdapter(
    private val onClick: (ContactEntity) -> Unit,
    private val onLongClick: (ContactEntity) -> Unit
) : ListAdapter<ContactEntity, ContactAdapter.VH>(DiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_contact, parent, false)
        return VH(view)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val item = getItem(position)
        holder.bind(item)
    }

    inner class VH(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tvName: TextView = itemView.findViewById(R.id.tvName)
        private val tvPhone: TextView = itemView.findViewById(R.id.tvPhone)

        fun bind(contact: ContactEntity) {
            tvName.text = "${contact.firstName} ${contact.lastName}"
            tvPhone.text = contact.phone
            itemView.setOnClickListener { onClick(contact) }
            itemView.setOnLongClickListener {
                onLongClick(contact)
                true
            }
        }
    }

    class DiffCallback : DiffUtil.ItemCallback<ContactEntity>() {
        override fun areItemsTheSame(oldItem: ContactEntity, newItem: ContactEntity) = oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: ContactEntity, newItem: ContactEntity) = oldItem == newItem
    }
}

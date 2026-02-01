package com.example.smartabsensi.ui.users

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.smartabsensi.data.local.FaceEmbeddingEntity
import com.example.smartabsensi.databinding.ItemUserBinding
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class UserAdapter(
    private val onEditClick: (FaceEmbeddingEntity) -> Unit,
    private val onDeleteClick: (FaceEmbeddingEntity) -> Unit,
    private val onItemClick: (FaceEmbeddingEntity) -> Unit
) : ListAdapter<FaceEmbeddingEntity, UserAdapter.UserViewHolder>(UserDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): UserViewHolder {
        val binding = ItemUserBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return UserViewHolder(binding)
    }

    override fun onBindViewHolder(holder: UserViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class UserViewHolder(
        private val binding: ItemUserBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        private val dateFormat = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())

        fun bind(user: FaceEmbeddingEntity) {
            binding.apply {
                // Set initial letter for avatar
                tvInitial.text = user.userName.firstOrNull()?.uppercase() ?: "?"
                
                // Set user name
                tvUserName.text = user.userName
                
                // Set created date
                tvCreatedAt.text = "Terdaftar: ${dateFormat.format(Date(user.createdAt))}"
                
                // Click listeners
                root.setOnClickListener { onItemClick(user) }
                btnEdit.setOnClickListener { onEditClick(user) }
                btnDelete.setOnClickListener { onDeleteClick(user) }
            }
        }
    }

    class UserDiffCallback : DiffUtil.ItemCallback<FaceEmbeddingEntity>() {
        override fun areItemsTheSame(oldItem: FaceEmbeddingEntity, newItem: FaceEmbeddingEntity): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: FaceEmbeddingEntity, newItem: FaceEmbeddingEntity): Boolean {
            return oldItem == newItem
        }
    }
}

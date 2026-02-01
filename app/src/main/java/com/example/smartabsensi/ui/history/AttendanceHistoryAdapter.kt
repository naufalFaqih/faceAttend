package com.example.smartabsensi.ui.history

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.smartabsensi.R
import com.example.smartabsensi.data.local.AttendanceRecordEntity
import com.example.smartabsensi.data.local.AttendanceRecordStatus
import com.example.smartabsensi.databinding.ItemAttendanceRecordBinding
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class AttendanceHistoryAdapter(
    private val onItemClick: (AttendanceRecordEntity) -> Unit
) : ListAdapter<AttendanceRecordEntity, AttendanceHistoryAdapter.AttendanceViewHolder>(AttendanceDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AttendanceViewHolder {
        val binding = ItemAttendanceRecordBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return AttendanceViewHolder(binding)
    }

    override fun onBindViewHolder(holder: AttendanceViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class AttendanceViewHolder(
        private val binding: ItemAttendanceRecordBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        private val dateTimeFormat = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault())

        fun bind(record: AttendanceRecordEntity) {
            binding.apply {
                // User initial
                tvUserInitial.text = record.userName.firstOrNull()?.uppercase() ?: "?"
                
                // User name
                tvUserName.text = record.userName
                
                // Event title
                tvEventTitle.text = record.eventTitle
                
                // Check-in time
                tvCheckInTime.text = dateTimeFormat.format(Date(record.checkInTime))
                
                // Status chip
                when (record.status) {
                    AttendanceRecordStatus.PRESENT.name -> {
                        chipStatus.text = "HADIR"
                        chipStatus.chipBackgroundColor = ContextCompat.getColorStateList(
                            root.context,
                            R.color.success_light
                        )
                        chipStatus.setTextColor(ContextCompat.getColor(root.context, R.color.status_present))
                    }
                    AttendanceRecordStatus.LATE.name -> {
                        chipStatus.text = "TELAT"
                        chipStatus.chipBackgroundColor = ContextCompat.getColorStateList(
                            root.context,
                            R.color.warning
                        )
                        chipStatus.setTextColor(ContextCompat.getColor(root.context, R.color.text_primary))
                    }
                    else -> {
                        chipStatus.text = "TIDAK HADIR"
                        chipStatus.chipBackgroundColor = ContextCompat.getColorStateList(
                            root.context,
                            R.color.error_light
                        )
                        chipStatus.setTextColor(ContextCompat.getColor(root.context, R.color.status_absent))
                    }
                }
                
                // Similarity score
                tvSimilarity.text = String.format("%.1f%%", record.similarityScore * 100)
                
                // Click listener
                root.setOnClickListener { onItemClick(record) }
            }
        }
    }

    class AttendanceDiffCallback : DiffUtil.ItemCallback<AttendanceRecordEntity>() {
        override fun areItemsTheSame(oldItem: AttendanceRecordEntity, newItem: AttendanceRecordEntity): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: AttendanceRecordEntity, newItem: AttendanceRecordEntity): Boolean {
            return oldItem == newItem
        }
    }
}

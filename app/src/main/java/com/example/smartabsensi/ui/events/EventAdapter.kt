package com.example.smartabsensi.ui.events

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.smartabsensi.R
import com.example.smartabsensi.data.local.EventEntity
import com.example.smartabsensi.data.local.EventType
import com.example.smartabsensi.databinding.ItemEventBinding
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class EventAdapter(
    private val onAttendanceClick: (EventEntity) -> Unit,
    private val onEditClick: (EventEntity) -> Unit,
    private val onDeleteClick: (EventEntity) -> Unit,
    private val onItemClick: (EventEntity) -> Unit
) : ListAdapter<EventEntity, EventAdapter.EventViewHolder>(EventDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): EventViewHolder {
        val binding = ItemEventBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return EventViewHolder(binding)
    }

    override fun onBindViewHolder(holder: EventViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class EventViewHolder(
        private val binding: ItemEventBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        private val dateFormat = SimpleDateFormat("EEEE, dd MMMM yyyy", Locale("id", "ID"))

        fun bind(event: EventEntity) {
            binding.apply {
                // Event Type Chip
                val eventTypeName = getEventTypeName(event.eventType)
                chipEventType.text = eventTypeName
                chipEventType.chipBackgroundColor = ContextCompat.getColorStateList(
                    root.context,
                    getEventTypeColor(event.eventType)
                )

                // Status
                if (event.isActive) {
                    tvStatus.text = "Aktif"
                    tvStatus.setTextColor(ContextCompat.getColor(root.context, R.color.status_present))
                } else {
                    tvStatus.text = "Nonaktif"
                    tvStatus.setTextColor(ContextCompat.getColor(root.context, R.color.status_late))
                }

                // Title
                tvEventTitle.text = event.title

                // Description
                if (!event.description.isNullOrEmpty()) {
                    tvDescription.text = event.description
                    tvDescription.visibility = View.VISIBLE
                } else {
                    tvDescription.visibility = View.GONE
                }

                // Date
                tvEventDate.text = dateFormat.format(Date(event.eventDate))

                // Time
                tvEventTime.text = "${event.startTime} - ${event.endTime}"
                tvLateThreshold.text = "(Telat > ${event.lateThresholdMinutes} menit)"

                // Location
                if (!event.location.isNullOrEmpty()) {
                    tvLocation.text = event.location
                    layoutLocation.visibility = View.VISIBLE
                } else {
                    layoutLocation.visibility = View.GONE
                }

                // Click listeners
                root.setOnClickListener { onItemClick(event) }
                btnAttendance.setOnClickListener { onAttendanceClick(event) }
                btnEdit.setOnClickListener { onEditClick(event) }
                btnDelete.setOnClickListener { onDeleteClick(event) }
            }
        }

        private fun getEventTypeName(type: String): String {
            return when (type) {
                EventType.CLASS.name -> "KELAS"
                EventType.MEETING.name -> "RAPAT"
                EventType.EXAM.name -> "UJIAN"
                EventType.TRAINING.name -> "PELATIHAN"
                else -> "LAINNYA"
            }
        }

        private fun getEventTypeColor(type: String): Int {
            return when (type) {
                EventType.CLASS.name -> R.color.chip_class
                EventType.MEETING.name -> R.color.chip_meeting
                EventType.EXAM.name -> R.color.chip_exam
                EventType.TRAINING.name -> R.color.chip_training
                else -> R.color.chip_other
            }
        }
    }

    class EventDiffCallback : DiffUtil.ItemCallback<EventEntity>() {
        override fun areItemsTheSame(oldItem: EventEntity, newItem: EventEntity): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: EventEntity, newItem: EventEntity): Boolean {
            return oldItem == newItem
        }
    }
}

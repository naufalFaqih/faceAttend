package com.example.smartabsensi.ui.events

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.AutoCompleteTextView
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.smartabsensi.FaceAttendApplication
import com.example.smartabsensi.R
import com.example.smartabsensi.data.local.EventEntity
import com.example.smartabsensi.data.local.EventType
import com.example.smartabsensi.data.repository.EventRepository
import com.example.smartabsensi.databinding.DialogEventFormBinding
import com.example.smartabsensi.databinding.FragmentEventListBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class EventListFragment : Fragment() {

    private var _binding: FragmentEventListBinding? = null
    private val binding get() = _binding!!

    private lateinit var eventAdapter: EventAdapter
    private lateinit var repository: EventRepository

    private enum class FilterMode { ALL, TODAY, ACTIVE }
    private var currentFilter = FilterMode.ALL

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentEventListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Initialize repository
        val database = FaceAttendApplication.instance.database
        repository = EventRepository(database.eventDao())

        setupToolbar()
        setupRecyclerView()
        setupFilterChips()
        setupFab()
        observeEvents()
    }

    private fun setupToolbar() {
        binding.toolbar.setNavigationOnClickListener {
            findNavController().navigateUp()
        }
    }

    private fun setupRecyclerView() {
        eventAdapter = EventAdapter(
            onAttendanceClick = { event -> navigateToAttendance(event) },
            onEditClick = { event -> showEventFormDialog(event) },
            onDeleteClick = { event -> showDeleteConfirmation(event) },
            onItemClick = { event -> showEventDetails(event) }
        )

        binding.rvEvents.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = eventAdapter
        }
    }

    private fun setupFilterChips() {
        binding.chipGroupFilter.setOnCheckedStateChangeListener { _, checkedIds ->
            when {
                checkedIds.contains(R.id.chipAll) -> {
                    currentFilter = FilterMode.ALL
                    observeEvents()
                }
                checkedIds.contains(R.id.chipToday) -> {
                    currentFilter = FilterMode.TODAY
                    observeTodayEvents()
                }
                checkedIds.contains(R.id.chipActive) -> {
                    currentFilter = FilterMode.ACTIVE
                    observeActiveEvents()
                }
            }
        }
    }

    private fun setupFab() {
        binding.fabAddEvent.setOnClickListener {
            showEventFormDialog(null)
        }
    }

    private fun observeEvents() {
        lifecycleScope.launch {
            repository.getAllEventsFlow().collectLatest { events ->
                updateUI(events)
            }
        }
    }

    private fun observeTodayEvents() {
        lifecycleScope.launch {
            repository.getTodayEventsFlow().collectLatest { events ->
                updateUI(events)
            }
        }
    }

    private fun observeActiveEvents() {
        lifecycleScope.launch {
            repository.getActiveEventsFlow().collectLatest { events ->
                updateUI(events)
            }
        }
    }

    private fun updateUI(events: List<EventEntity>) {
        eventAdapter.submitList(events)

        if (events.isEmpty()) {
            binding.rvEvents.visibility = View.GONE
            binding.layoutEmpty.visibility = View.VISIBLE
        } else {
            binding.rvEvents.visibility = View.VISIBLE
            binding.layoutEmpty.visibility = View.GONE
        }
    }

    private fun showEventDetails(event: EventEntity) {
        val dateFormat = SimpleDateFormat("EEEE, dd MMMM yyyy", Locale("id", "ID"))
        
        MaterialAlertDialogBuilder(requireContext())
            .setTitle(event.title)
            .setMessage(
                "Tipe: ${getEventTypeName(event.eventType)}\n" +
                "Tanggal: ${dateFormat.format(Date(event.eventDate))}\n" +
                "Waktu: ${event.startTime} - ${event.endTime}\n" +
                "Toleransi Telat: ${event.lateThresholdMinutes} menit\n" +
                (if (!event.location.isNullOrEmpty()) "Lokasi: ${event.location}\n" else "") +
                (if (!event.description.isNullOrEmpty()) "\nDeskripsi:\n${event.description}" else "") +
                "\n\nStatus: ${if (event.isActive) "Aktif" else "Nonaktif"}"
            )
            .setPositiveButton("Tutup", null)
            .setNeutralButton("Edit") { _, _ -> showEventFormDialog(event) }
            .setNegativeButton("Absensi") { _, _ -> navigateToAttendance(event) }
            .show()
    }

    private fun showEventFormDialog(existingEvent: EventEntity?) {
        val dialogBinding = DialogEventFormBinding.inflate(layoutInflater)
        val isEdit = existingEvent != null
        
        // Setup Event Type Dropdown
        val eventTypes = listOf("Kelas", "Rapat", "Ujian", "Pelatihan", "Lainnya")
        val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_dropdown_item_1line, eventTypes)
        (dialogBinding.actvEventType as? AutoCompleteTextView)?.setAdapter(adapter)
        
        // Date format helpers
        val dateFormat = SimpleDateFormat("dd MMMM yyyy", Locale("id", "ID"))
        var selectedDate = Calendar.getInstance()
        
        // Setup Date Picker
        dialogBinding.etDate.setOnClickListener {
            DatePickerDialog(
                requireContext(),
                { _, year, month, dayOfMonth ->
                    selectedDate.set(year, month, dayOfMonth, 0, 0, 0)
                    selectedDate.set(Calendar.MILLISECOND, 0)
                    dialogBinding.etDate.setText(dateFormat.format(selectedDate.time))
                },
                selectedDate.get(Calendar.YEAR),
                selectedDate.get(Calendar.MONTH),
                selectedDate.get(Calendar.DAY_OF_MONTH)
            ).show()
        }
        
        // Setup Time Pickers
        dialogBinding.etStartTime.setOnClickListener {
            showTimePicker { time -> dialogBinding.etStartTime.setText(time) }
        }
        
        dialogBinding.etEndTime.setOnClickListener {
            showTimePicker { time -> dialogBinding.etEndTime.setText(time) }
        }
        
        // Populate existing data if editing
        if (isEdit && existingEvent != null) {
            dialogBinding.apply {
                etTitle.setText(existingEvent.title)
                etDescription.setText(existingEvent.description ?: "")
                actvEventType.setText(getEventTypeName(existingEvent.eventType), false)
                selectedDate.timeInMillis = existingEvent.eventDate
                etDate.setText(dateFormat.format(Date(existingEvent.eventDate)))
                etStartTime.setText(existingEvent.startTime)
                etEndTime.setText(existingEvent.endTime)
                etLateThreshold.setText(existingEvent.lateThresholdMinutes.toString())
                etLocation.setText(existingEvent.location ?: "")
                switchActive.isChecked = existingEvent.isActive
            }
        } else {
            // Set default date to today
            dialogBinding.etDate.setText(dateFormat.format(selectedDate.time))
        }
        
        MaterialAlertDialogBuilder(requireContext())
            .setTitle(if (isEdit) "Edit Event" else "Tambah Event Baru")
            .setView(dialogBinding.root)
            .setPositiveButton("Simpan") { _, _ ->
                saveEvent(dialogBinding, existingEvent, selectedDate)
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun showTimePicker(onTimeSelected: (String) -> Unit) {
        val calendar = Calendar.getInstance()
        TimePickerDialog(
            requireContext(),
            { _, hourOfDay, minute ->
                val time = String.format("%02d:%02d", hourOfDay, minute)
                onTimeSelected(time)
            },
            calendar.get(Calendar.HOUR_OF_DAY),
            calendar.get(Calendar.MINUTE),
            true
        ).show()
    }

    private fun saveEvent(
        dialogBinding: DialogEventFormBinding,
        existingEvent: EventEntity?,
        selectedDate: Calendar
    ) {
        val title = dialogBinding.etTitle.text.toString().trim()
        val description = dialogBinding.etDescription.text.toString().trim().ifEmpty { null }
        val eventTypeName = dialogBinding.actvEventType.text.toString()
        val startTime = dialogBinding.etStartTime.text.toString().trim()
        val endTime = dialogBinding.etEndTime.text.toString().trim()
        val lateThreshold = dialogBinding.etLateThreshold.text.toString().toIntOrNull() ?: 15
        val location = dialogBinding.etLocation.text.toString().trim().ifEmpty { null }
        val isActive = dialogBinding.switchActive.isChecked
        
        // Validation
        if (title.isEmpty()) {
            Snackbar.make(binding.root, "Judul tidak boleh kosong", Snackbar.LENGTH_SHORT).show()
            return
        }
        if (startTime.isEmpty() || endTime.isEmpty()) {
            Snackbar.make(binding.root, "Waktu mulai dan selesai harus diisi", Snackbar.LENGTH_SHORT).show()
            return
        }
        
        val eventType = getEventTypeFromName(eventTypeName)
        
        lifecycleScope.launch {
            try {
                if (existingEvent != null) {
                    // Update existing event
                    val updatedEvent = existingEvent.copy(
                        title = title,
                        description = description,
                        eventDate = selectedDate.timeInMillis,
                        startTime = startTime,
                        endTime = endTime,
                        lateThresholdMinutes = lateThreshold,
                        location = location,
                        eventType = eventType.name,
                        isActive = isActive,
                        updatedAt = System.currentTimeMillis()
                    )
                    repository.updateEvent(updatedEvent)
                    Snackbar.make(binding.root, "Event berhasil diperbarui", Snackbar.LENGTH_SHORT).show()
                } else {
                    // Create new event
                    val newEvent = EventEntity(
                        title = title,
                        description = description,
                        eventDate = selectedDate.timeInMillis,
                        startTime = startTime,
                        endTime = endTime,
                        lateThresholdMinutes = lateThreshold,
                        location = location,
                        eventType = eventType.name,
                        isActive = isActive
                    )
                    repository.createEvent(newEvent)
                    Snackbar.make(binding.root, "Event berhasil ditambahkan", Snackbar.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Snackbar.make(binding.root, "Gagal menyimpan: ${e.message}", Snackbar.LENGTH_SHORT).show()
            }
        }
    }

    private fun showDeleteConfirmation(event: EventEntity) {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Hapus Event")
            .setMessage("Apakah Anda yakin ingin menghapus event '${event.title}'?\n\nData absensi terkait event ini tidak akan dihapus.")
            .setPositiveButton("Hapus") { _, _ -> deleteEvent(event) }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun deleteEvent(event: EventEntity) {
        lifecycleScope.launch {
            try {
                repository.deleteEvent(event)
                Snackbar.make(binding.root, "'${event.title}' berhasil dihapus", Snackbar.LENGTH_SHORT).show()
            } catch (e: Exception) {
                Snackbar.make(binding.root, "Gagal menghapus: ${e.message}", Snackbar.LENGTH_SHORT).show()
            }
        }
    }

    private fun navigateToAttendance(event: EventEntity) {
        // Navigate to attendance fragment with event ID using Bundle
        val bundle = Bundle().apply {
            putInt("eventId", event.id)
            putString("eventTitle", event.title)
        }
        findNavController().navigate(R.id.action_eventListFragment_to_attendanceFragment, bundle)
    }

    private fun getEventTypeName(type: String): String {
        return when (type) {
            EventType.CLASS.name -> "Kelas"
            EventType.MEETING.name -> "Rapat"
            EventType.EXAM.name -> "Ujian"
            EventType.TRAINING.name -> "Pelatihan"
            else -> "Lainnya"
        }
    }

    private fun getEventTypeFromName(name: String): EventType {
        return when (name) {
            "Kelas" -> EventType.CLASS
            "Rapat" -> EventType.MEETING
            "Ujian" -> EventType.EXAM
            "Pelatihan" -> EventType.TRAINING
            else -> EventType.OTHER
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

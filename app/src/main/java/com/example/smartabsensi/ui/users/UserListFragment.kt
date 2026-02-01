package com.example.smartabsensi.ui.users

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import androidx.appcompat.app.AlertDialog
import androidx.core.widget.addTextChangedListener
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.smartabsensi.FaceAttendApplication
import com.example.smartabsensi.R
import com.example.smartabsensi.data.local.FaceEmbeddingEntity
import com.example.smartabsensi.data.repository.FaceRepository
import com.example.smartabsensi.databinding.FragmentUserListBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class UserListFragment : Fragment() {

    private var _binding: FragmentUserListBinding? = null
    private val binding get() = _binding!!

    private lateinit var userAdapter: UserAdapter
    private lateinit var repository: FaceRepository
    
    private var searchJob: Job? = null
    private var currentSearchQuery: String = ""

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentUserListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        // Initialize repository
        val database = FaceAttendApplication.instance.database
        repository = FaceRepository(database.faceEmbeddingDao())
        
        setupToolbar()
        setupRecyclerView()
        setupSearch()
        setupFab()
        observeUsers()
    }

    private fun setupToolbar() {
        binding.toolbar.setNavigationOnClickListener {
            findNavController().navigateUp()
        }
    }

    private fun setupRecyclerView() {
        userAdapter = UserAdapter(
            onEditClick = { user -> showEditDialog(user) },
            onDeleteClick = { user -> showDeleteConfirmation(user) },
            onItemClick = { user -> showUserDetails(user) }
        )
        
        binding.rvUsers.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = userAdapter
        }
    }

    private fun setupSearch() {
        binding.etSearch.addTextChangedListener { editable ->
            searchJob?.cancel()
            searchJob = lifecycleScope.launch {
                delay(300) // Debounce
                currentSearchQuery = editable?.toString() ?: ""
                if (currentSearchQuery.isEmpty()) {
                    observeUsers()
                } else {
                    searchUsers(currentSearchQuery)
                }
            }
        }
    }

    private fun setupFab() {
        binding.fabAddUser.setOnClickListener {
            // Navigate to enrollment
            findNavController().navigate(R.id.action_userListFragment_to_enrollmentFragment)
        }
    }

    private fun observeUsers() {
        lifecycleScope.launch {
            repository.allEmbeddings.collectLatest { users ->
                updateUI(users)
            }
        }
    }

    private fun searchUsers(query: String) {
        lifecycleScope.launch {
            repository.searchUsersFlow(query).collectLatest { users ->
                updateUI(users)
            }
        }
    }

    private fun updateUI(users: List<FaceEmbeddingEntity>) {
        userAdapter.submitList(users)
        
        if (users.isEmpty()) {
            binding.rvUsers.visibility = View.GONE
            binding.emptyState.visibility = View.VISIBLE
        } else {
            binding.rvUsers.visibility = View.VISIBLE
            binding.emptyState.visibility = View.GONE
        }
    }

    private fun showUserDetails(user: FaceEmbeddingEntity) {
        val dateFormat = java.text.SimpleDateFormat("dd MMMM yyyy HH:mm", java.util.Locale.getDefault())
        val createdDate = dateFormat.format(java.util.Date(user.createdAt))
        
        MaterialAlertDialogBuilder(requireContext())
            .setTitle(user.userName)
            .setMessage(
                "ID: ${user.id}\n" +
                "Embedding Size: ${user.embeddingSize}\n" +
                "Sample Count: ${user.sampleCount}\n" +
                "Terdaftar: $createdDate"
            )
            .setPositiveButton("Tutup", null)
            .setNeutralButton("Edit") { _, _ -> showEditDialog(user) }
            .setNegativeButton("Hapus") { _, _ -> showDeleteConfirmation(user) }
            .show()
    }

    private fun showEditDialog(user: FaceEmbeddingEntity) {
        val editText = EditText(requireContext()).apply {
            setText(user.userName)
            hint = "Nama pengguna"
            setPadding(48, 32, 48, 32)
        }
        
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Edit Nama")
            .setView(editText)
            .setPositiveButton("Simpan") { _, _ ->
                val newName = editText.text.toString().trim()
                if (newName.isNotEmpty() && newName != user.userName) {
                    updateUserName(user, newName)
                }
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun updateUserName(user: FaceEmbeddingEntity, newName: String) {
        lifecycleScope.launch {
            try {
                // Check if name already exists
                if (repository.isUserExists(newName)) {
                    Snackbar.make(binding.root, "Nama '$newName' sudah digunakan", Snackbar.LENGTH_SHORT).show()
                    return@launch
                }
                
                repository.updateUserName(user.id, newName)
                Snackbar.make(binding.root, "Nama berhasil diubah", Snackbar.LENGTH_SHORT).show()
            } catch (e: Exception) {
                Snackbar.make(binding.root, "Gagal mengubah nama: ${e.message}", Snackbar.LENGTH_SHORT).show()
            }
        }
    }

    private fun showDeleteConfirmation(user: FaceEmbeddingEntity) {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Hapus Pengguna")
            .setMessage("Apakah Anda yakin ingin menghapus '${user.userName}'?\n\nData wajah yang sudah terdaftar akan dihapus permanen.")
            .setPositiveButton("Hapus") { _, _ -> deleteUser(user) }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun deleteUser(user: FaceEmbeddingEntity) {
        lifecycleScope.launch {
            try {
                repository.deleteUserById(user.id)
                Snackbar.make(binding.root, "'${user.userName}' berhasil dihapus", Snackbar.LENGTH_SHORT).show()
            } catch (e: Exception) {
                Snackbar.make(binding.root, "Gagal menghapus: ${e.message}", Snackbar.LENGTH_SHORT).show()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        searchJob?.cancel()
        _binding = null
    }
}

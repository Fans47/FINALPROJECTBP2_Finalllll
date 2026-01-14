package com.example.finalprojectbp.ui.home

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.finalprojectbp.R
import com.example.finalprojectbp.data.AppDatabase
import com.example.finalprojectbp.data.entity.User
import com.example.finalprojectbp.ui.auth.MainActivity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class ProfilFragment : Fragment() {

    private lateinit var rvRiwayatDonasi: RecyclerView
    private lateinit var riwayatDonasiAdapter: RiwayatDonasiAdapter
    private lateinit var btnLogout: Button
    private lateinit var tvUserName: TextView
    private lateinit var tvUserDetails: TextView
    private lateinit var tvDonaturTag: TextView
    private lateinit var ivProfilePicture: ImageView
    private lateinit var ivEditUsername: ImageView

    private val db by lazy { AppDatabase.getDatabase(requireContext()) }
    private var currentUser: User? = null
    private var imageUri: Uri? = null

    private val galleryLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) {
        if (it.resultCode == Activity.RESULT_OK) {
            imageUri = it.data?.data
            imageUri?.let { uri ->
                updateUserProfile(newImageUri = uri.toString())
            }
        }
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.fragment_profil, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Initialize views
        rvRiwayatDonasi = view.findViewById(R.id.rv_riwayat_donasi)
        btnLogout = view.findViewById(R.id.btn_logout)
        tvUserName = view.findViewById(R.id.tv_user_name)
        tvUserDetails = view.findViewById(R.id.tv_user_details)
        tvDonaturTag = view.findViewById(R.id.tv_donatur_tag)
        ivProfilePicture = view.findViewById(R.id.iv_profile_picture)
        ivEditUsername = view.findViewById(R.id.iv_edit_username)

        riwayatDonasiAdapter = RiwayatDonasiAdapter(emptyList())
        rvRiwayatDonasi.adapter = riwayatDonasiAdapter

        loadUserProfile()
        setupLogoutButton()
        setupEditListeners()
    }

    private fun setupEditListeners() {
        ivProfilePicture.setOnClickListener {
            openGallery()
        }
        ivEditUsername.setOnClickListener {
            showEditUsernameDialog()
        }
    }

    private fun showEditUsernameDialog() {
        val builder = AlertDialog.Builder(requireContext())
        val inflater = layoutInflater
        val dialogLayout = inflater.inflate(R.layout.dialog_edit_username, null)
        val editText = dialogLayout.findViewById<EditText>(R.id.et_new_username)

        builder.setTitle("Ubah Username")
        builder.setView(dialogLayout)
        builder.setPositiveButton("Simpan") { dialog, _ ->
            val newUsername = editText.text.toString().trim()
            if (newUsername.isNotEmpty()) {
                updateUserProfile(newUsername = newUsername)
            }
            dialog.dismiss()
        }
        builder.setNegativeButton("Batal") { dialog, _ ->
            dialog.cancel()
        }
        builder.show()
    }

    private fun openGallery() {
        val intent = Intent(Intent.ACTION_GET_CONTENT)
        intent.type = "image/*"
        galleryLauncher.launch(intent)
    }

    private fun updateUserProfile(newUsername: String? = null, newImageUri: String? = null) {
        currentUser?.let { user ->
            val updatedUser = user.copy(
                username = newUsername ?: user.username,
                imageUrl = newImageUri ?: user.imageUrl
            )
            lifecycleScope.launch(Dispatchers.IO) {
                db.userDao().update(updatedUser)
                withContext(Dispatchers.Main) {
                    Toast.makeText(requireContext(), "Profil diperbarui", Toast.LENGTH_SHORT).show()
                    loadUserProfile() // Reload profile to show changes
                }
            }
        }
    }

    private fun loadUserProfile() {
        val sharedPreferences = requireActivity().getSharedPreferences("user_prefs", Context.MODE_PRIVATE)
        val userId = sharedPreferences.getInt("user_id", -1)

        if (userId != -1) {
            lifecycleScope.launch(Dispatchers.IO) {
                currentUser = db.userDao().getUserById(userId)
                val history = db.donasiDao().getDonasiByUserId(userId)

                withContext(Dispatchers.Main) {
                    currentUser?.let {
                        tvUserName.text = it.username
                        tvUserDetails.text = it.email
                        if (it.imageUrl.isNotEmpty()) {
                            Glide.with(requireContext()).load(Uri.parse(it.imageUrl)).circleCrop().into(ivProfilePicture)
                        } else {
                            ivProfilePicture.setImageResource(R.drawable.ic_profil)
                        }
                    }

                    riwayatDonasiAdapter.updateData(history)

                    if (history.isNotEmpty()) {
                        tvDonaturTag.text = "Donatur Aktif"
                        tvDonaturTag.setBackgroundResource(R.drawable.donatur_tag_background)
                        tvDonaturTag.setTextColor(ContextCompat.getColor(requireContext(), R.color.login_green))
                        tvDonaturTag.setCompoundDrawablesWithIntrinsicBounds(R.drawable.ic_profil, 0, 0, 0)
                    } else {
                        tvDonaturTag.text = "Donatur Tidak Aktif"
                        tvDonaturTag.setBackgroundResource(R.drawable.donatur_tag_inactive_background)
                        tvDonaturTag.setTextColor(ContextCompat.getColor(requireContext(), R.color.gray_hint))
                        tvDonaturTag.setCompoundDrawablesWithIntrinsicBounds(R.drawable.ic_profil, 0, 0, 0)
                    }
                }
            }
        }
    }

    private fun setupLogoutButton() {
        btnLogout.setOnClickListener {
            val sharedPreferences = requireActivity().getSharedPreferences("user_prefs", Context.MODE_PRIVATE)
            with(sharedPreferences.edit()) {
                clear()
                apply()
            }
            val intent = Intent(requireActivity(), MainActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            requireActivity().finish()
        }
    }
}

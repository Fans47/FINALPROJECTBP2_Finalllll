package com.example.finalprojectbp.ui.home

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.bumptech.glide.Glide
import com.example.finalprojectbp.R
import com.example.finalprojectbp.data.AppDatabase
import com.example.finalprojectbp.data.entity.Berita
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class AddBeritaFragment : Fragment() {

    private val db by lazy { AppDatabase.getDatabase(requireContext()) }
    private var imageUri: Uri? = null
    private lateinit var ivImagePreview: ImageView
    private lateinit var etJudul: EditText
    private lateinit var etDeskripsi: EditText
    private var editingBerita: Berita? = null
    private val args: AddBeritaFragmentArgs by navArgs()

    private val requestPermissionLauncher = registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted: Boolean ->
        if (isGranted) {
            openGallery()
        } else {
            Toast.makeText(requireContext(), "Izin galeri ditolak", Toast.LENGTH_SHORT).show()
        }
    }

    private val galleryLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) {
        if (it.resultCode == Activity.RESULT_OK) {
            imageUri = it.data?.data
            ivImagePreview.setImageURI(imageUri)
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_add_berita, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        ivImagePreview = view.findViewById(R.id.iv_image_preview)
        etJudul = view.findViewById(R.id.et_judul)
        etDeskripsi = view.findViewById(R.id.et_deskripsi)
        val btnPilihGambar: Button = view.findViewById(R.id.btn_pilih_gambar)
        val btnSimpan: Button = view.findViewById(R.id.btn_simpan_berita)

        checkEditMode()

        btnPilihGambar.setOnClickListener {
            checkGalleryPermission()
        }

        btnSimpan.setOnClickListener {
            saveBerita()
        }
    }

    private fun checkEditMode() {
        if (args.beritaId != -1) {
            lifecycleScope.launch(Dispatchers.IO) {
                editingBerita = db.beritaDao().getBeritaById(args.beritaId)
                withContext(Dispatchers.Main) {
                    editingBerita?.let { 
                        etJudul.setText(it.judul)
                        etDeskripsi.setText(it.deskripsi)
                        imageUri = Uri.parse(it.imageUrl)
                        Glide.with(requireContext()).load(imageUri).into(ivImagePreview)
                        // Change label for edit mode
                        (activity as? HomeActivity)?.supportActionBar?.title = "Edit Berita"
                    }
                }
            }
        }
    }

    private fun saveBerita() {
        val judul = etJudul.text.toString().trim()
        val deskripsi = etDeskripsi.text.toString().trim()

        if (judul.isEmpty() || deskripsi.isEmpty() || imageUri == null) {
            Toast.makeText(requireContext(), "Semua field dan gambar harus diisi", Toast.LENGTH_SHORT).show()
            return
        }

        lifecycleScope.launch(Dispatchers.IO) {
            if (editingBerita != null) {
                // Update existing berita
                val updatedBerita = editingBerita!!.copy(
                    judul = judul,
                    deskripsi = deskripsi,
                    imageUrl = imageUri.toString()
                )
                db.beritaDao().update(updatedBerita)
            } else {
                // Insert new berita
                val sharedPreferences = requireActivity().getSharedPreferences("user_prefs", Context.MODE_PRIVATE)
                val creatorUsername = sharedPreferences.getString("user_name", null)
                if (creatorUsername != null) {
                    db.beritaDao().insert(Berita(judul = judul, deskripsi = deskripsi, imageUrl = imageUri.toString(), creatorUsername = creatorUsername))
                }
            }
            withContext(Dispatchers.Main) {
                findNavController().popBackStack()
            }
        }
    }

    private fun checkGalleryPermission() {
        when {
            ContextCompat.checkSelfPermission(
                requireContext(),
                Manifest.permission.READ_EXTERNAL_STORAGE
            ) == PackageManager.PERMISSION_GRANTED -> {
                openGallery()
            }
            else -> {
                requestPermissionLauncher.launch(Manifest.permission.READ_EXTERNAL_STORAGE)
            }
        }
    }

    private fun openGallery() {
        val intent = Intent(Intent.ACTION_GET_CONTENT)
        intent.type = "image/*"
        galleryLauncher.launch(intent)
    }
}
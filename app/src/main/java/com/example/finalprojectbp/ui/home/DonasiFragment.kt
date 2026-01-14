package com.example.finalprojectbp.ui.home

import android.content.Context
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.bumptech.glide.Glide
import com.example.finalprojectbp.R
import com.example.finalprojectbp.data.AppDatabase
import com.example.finalprojectbp.data.entity.Berita
import com.example.finalprojectbp.data.entity.Donasi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class DonasiFragment : Fragment() {

    private val db by lazy { AppDatabase.getDatabase(requireContext()) }
    private var beritaList = listOf<Berita>()

    private lateinit var ivDonasiImage: ImageView
    private lateinit var tvDonasiTitle: TextView
    private lateinit var tvDonasiDescription: TextView
    private lateinit var spinnerBerita: Spinner

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_donasi, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Initialize Views
        ivDonasiImage = view.findViewById(R.id.iv_donasi_image)
        tvDonasiTitle = view.findViewById(R.id.tv_donasi_title)
        tvDonasiDescription = view.findViewById(R.id.tv_donasi_description)
        spinnerBerita = view.findViewById(R.id.spinner_berita)
        val etNama: EditText = view.findViewById(R.id.et_nama)
        val etNominal: EditText = view.findViewById(R.id.et_nominal)
        val btnKonfirmasi: Button = view.findViewById(R.id.btn_konfirmasi)

        loadBeritaAndSetupSpinner()

        btnKonfirmasi.setOnClickListener {
            // Logic for confirming donation
            val nama = etNama.text.toString().trim()
            val nominalText = etNominal.text.toString().trim()

            if (isValid(nama, nominalText)) {
                val nominal = nominalText.toDouble()
                val selectedBerita = beritaList[spinnerBerita.selectedItemPosition]
                
                val sharedPreferences = requireActivity().getSharedPreferences("user_prefs", Context.MODE_PRIVATE)
                val userId = sharedPreferences.getInt("user_id", -1)

                if (userId != -1) {
                    lifecycleScope.launch(Dispatchers.IO) {
                        val donasi = Donasi(
                            userId = userId,
                            namaDonatur = nama,
                            jumlahDonasi = nominal,
                            pesan = "Donasi untuk ${selectedBerita.judul}",
                        )
                        db.donasiDao().insert(donasi)
                        
                        requireActivity().runOnUiThread {
                            findNavController().navigate(R.id.action_donasi_to_terimaKasih)
                        }
                    }
                } else {
                    Toast.makeText(requireContext(), "Error: User tidak ditemukan", Toast.LENGTH_SHORT).show()
                }
            } else {
                Toast.makeText(requireContext(), "Harap isi semua field dan pilih berita", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun loadBeritaAndSetupSpinner() {
        lifecycleScope.launch(Dispatchers.IO) {
            beritaList = db.beritaDao().getAllBerita()
            val judulBerita = beritaList.map { it.judul }

            withContext(Dispatchers.Main) {
                val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, judulBerita)
                adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        
                spinnerBerita.adapter = adapter
                spinnerBerita.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
                    override fun onItemSelected(parent: AdapterView<*>, view: View?, position: Int, id: Long) {
                        if (position >= 0) {
                            updateDonationCard(beritaList[position])
                        }
                    }
                    override fun onNothingSelected(parent: AdapterView<*>) {}
                }
                // Set initial card view with the first item
                if (beritaList.isNotEmpty()) {
                    updateDonationCard(beritaList[0])
                }
            }
        }
    }

    private fun updateDonationCard(berita: Berita) {
        tvDonasiTitle.text = berita.judul
        tvDonasiDescription.text = berita.deskripsi

        if (berita.imageUrl.isNotEmpty()) {
            Glide.with(this)
                .load(Uri.parse(berita.imageUrl))
                .into(ivDonasiImage)
        } else {
            ivDonasiImage.setImageResource(R.drawable.logo_login) // Default image
        }
    }

    private fun isValid(nama: String, nominal: String): Boolean {
        return nama.isNotEmpty() && nominal.isNotEmpty() && spinnerBerita.selectedItemPosition >= 0
    }
}
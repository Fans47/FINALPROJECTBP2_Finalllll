package com.example.finalprojectbp.ui.home

import android.content.Context
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.InputMethodManager
import android.widget.EditText
import android.widget.ImageButton
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.RecyclerView
import com.example.finalprojectbp.R
import com.example.finalprojectbp.data.AppDatabase
import com.example.finalprojectbp.data.entity.Berita
import com.google.android.material.floatingactionbutton.FloatingActionButton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class BeritaFragment : Fragment() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: BeritaAdapter
    private lateinit var searchEditText: EditText
    private lateinit var searchButton: ImageButton
    private lateinit var fabAddBerita: FloatingActionButton
    private lateinit var tvNotFound: TextView

    private val db by lazy { AppDatabase.getDatabase(requireContext()) }
    private var allBerita = listOf<Berita>()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_berita, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        recyclerView = view.findViewById(R.id.rv_berita)
        searchEditText = view.findViewById(R.id.et_search)
        searchButton = view.findViewById(R.id.btn_search)
        fabAddBerita = view.findViewById(R.id.fab_add_berita)
        tvNotFound = view.findViewById(R.id.tv_not_found)

        setupAdapter()
        loadBeritaFromDatabase()
        setupSearch()
        setupFab()
    }

    private fun setupAdapter() {
        val sharedPreferences = requireActivity().getSharedPreferences("user_prefs", Context.MODE_PRIVATE)
        val loggedInUsername = sharedPreferences.getString("user_name", "") ?: ""

        adapter = BeritaAdapter(emptyList(), loggedInUsername)
        
        adapter.onDeleteClick = {
            deleteBerita(it)
        }

        adapter.onEditClick = {
            val action = BeritaFragmentDirections.actionBeritaToEditBerita(beritaId = it.id)
            findNavController().navigate(action)
        }

        recyclerView.adapter = adapter
    }

    private fun deleteBerita(berita: Berita) {
        lifecycleScope.launch(Dispatchers.IO) {
            db.beritaDao().delete(berita)
            loadBeritaFromDatabase()
        }
    }

    override fun onResume() {
        super.onResume()
        loadBeritaFromDatabase()
    }

    private fun loadBeritaFromDatabase() {
        lifecycleScope.launch(Dispatchers.IO) {
            allBerita = db.beritaDao().getAllBerita()
            withContext(Dispatchers.Main) {
                adapter.updateData(allBerita)
                checkEmptyState(allBerita)
            }
        }
    }

    private fun setupFab() {
        fabAddBerita.setOnClickListener {
            val action = BeritaFragmentDirections.actionBeritaToAddBerita()
            findNavController().navigate(action)
        }
    }

    private fun setupSearch() {
        searchEditText.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                filter(s.toString())
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        searchButton.setOnClickListener { view ->
            filter(searchEditText.text.toString())
            val imm = requireContext().getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
            imm.hideSoftInputFromWindow(view.windowToken, 0)
            searchEditText.clearFocus()
        }
    }

    private fun filter(text: String) {
        val filteredList = if (text.isEmpty()) {
            allBerita
        } else {
            allBerita.filter { 
                it.judul.lowercase().contains(text.lowercase()) 
            }
        }
        adapter.updateData(filteredList)
        checkEmptyState(filteredList)
    }

    private fun checkEmptyState(list: List<Berita>) {
        if (list.isEmpty()) {
            tvNotFound.visibility = View.VISIBLE
            recyclerView.visibility = View.GONE
        } else {
            tvNotFound.visibility = View.GONE
            recyclerView.visibility = View.VISIBLE
        }
    }
}
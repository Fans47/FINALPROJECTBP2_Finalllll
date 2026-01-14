package com.example.finalprojectbp.ui.auth

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.finalprojectbp.R
import com.example.finalprojectbp.data.AppDatabase
import com.example.finalprojectbp.data.entity.User
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class CreateAccountActivity : AppCompatActivity() {

    private lateinit var etUsername: EditText
    private lateinit var etEmail: EditText
    private lateinit var etPassword: EditText
    private lateinit var btnDaftar: Button
    private lateinit var tvLoginLabel: TextView

    private val db by lazy { AppDatabase.getDatabase(this) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_create_account)

        etUsername = findViewById(R.id.etUsername)
        etEmail = findViewById(R.id.etEmail)
        etPassword = findViewById(R.id.etPassword)
        btnDaftar = findViewById(R.id.btnDaftar)
        tvLoginLabel = findViewById(R.id.tvLoginLabel)

        btnDaftar.setOnClickListener {
            registerUser()
        }

        tvLoginLabel.setOnClickListener {
            finish() // Simply close this activity to go back to Login
        }
    }

    private fun registerUser() {
        val username = etUsername.text.toString().trim()
        val email = etEmail.text.toString().trim()
        val password = etPassword.text.toString().trim()

        if (username.isEmpty() || email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Semua field harus diisi", Toast.LENGTH_SHORT).show()
            return
        }

        lifecycleScope.launch(Dispatchers.IO) {
            // Check if username already exists
            val existingUser = db.userDao().getUserByUsername(username)
            if (existingUser != null) {
                withContext(Dispatchers.Main) {
                    Toast.makeText(this@CreateAccountActivity, "Username sudah digunakan", Toast.LENGTH_SHORT).show()
                }
                return@launch
            }

            // If username is available, insert the new user
            // WARNING: Storing plain text passwords is a bad security practice.
            // This is for demonstration purposes only. In a real app, use hashed passwords.
            val newUser = User(username = username, email = email, passwordHash = password)
            db.userDao().insert(newUser)

            withContext(Dispatchers.Main) {
                Toast.makeText(this@CreateAccountActivity, "Pendaftaran berhasil! Silakan login.", Toast.LENGTH_LONG).show()
                finish() // Go back to the login screen
            }
        }
    }
}
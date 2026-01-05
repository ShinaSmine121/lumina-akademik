package com.yura.lumina

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.textfield.TextInputEditText

class LoginActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        // 1. Kenalkan komponen dari Layout
        val etUsername = findViewById<TextInputEditText>(R.id.etUsername)
        val etPassword = findViewById<TextInputEditText>(R.id.etPassword)
        val btnLogin = findViewById<Button>(R.id.btnLogin)

        // 2. Apa yang terjadi saat tombol MASUK diklik?
        btnLogin.setOnClickListener {
            val inputNIM = etUsername.text.toString()
            val inputPass = etPassword.text.toString()

            // 3. Cek Kebenaran (Simulasi)
            if (inputNIM.isEmpty() || inputPass.isEmpty()) {
                Toast.makeText(this, "Mohon isi NIM dan Password", Toast.LENGTH_SHORT).show()
            } else if (inputNIM == "E1E123055" && inputPass == "12345") { // <--- NIM SUDAH DIUPDATE
                // JIKA BENAR:
                Toast.makeText(this, "Selamat Datang!", Toast.LENGTH_SHORT).show()

                // Pindah ke Dashboard
                val intent = Intent(this, MainActivity::class.java)
                startActivity(intent)

                finish()
            } else {
                // JIKA SALAH:
                Toast.makeText(this, "NIM atau Password salah!", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
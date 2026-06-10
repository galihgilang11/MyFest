package com.example.myfest

import android.os.Bundle
import android.content.Intent
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.myfest.databinding.ActivityLoginBinding
import com.google.firebase.auth.FirebaseAuth

class LoginActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private lateinit var binding: ActivityLoginBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)
        auth = FirebaseAuth.getInstance()

        tampilkanFormMasuk()

        binding.tabMasuk.setOnClickListener        { tampilkanFormMasuk() }
        binding.tabDaftar.setOnClickListener       { tampilkanFormDaftar() }
        binding.btnKeFormDaftar.setOnClickListener { tampilkanFormDaftar() }

        binding.btnLogin.setOnClickListener {
            val email    = binding.etEmail.text.toString().trim()
            val password = binding.etPassword.text.toString()
            when {
                email.isEmpty()     -> toast("Email wajib diisi")
                password.isEmpty()  -> toast("Kata sandi wajib diisi")
                password.length < 6 -> toast("Kata sandi minimal 6 karakter")
                else -> {
                    auth.signInWithEmailAndPassword(email, password)
                        .addOnSuccessListener {
                            startActivity(Intent(this, HomeActivity::class.java))
                            finish()
                        }
                        .addOnFailureListener {
                            toast("Email atau kata sandi salah")
                        }
                }
            }
        }



        binding.btnRegister.setOnClickListener {
            val nama     = binding.etNama.text.toString().trim()
            val email    = binding.etRegEmail.text.toString().trim()
            val password = binding.etRegPassword.text.toString()
            when {
                nama.isEmpty()      -> toast("Nama wajib diisi")
                email.isEmpty()     -> toast("Email wajib diisi")
                password.length < 6 -> toast("Kata sandi minimal 6 karakter")
                else -> {
                    auth.createUserWithEmailAndPassword(email, password)
                        .addOnSuccessListener {
                            toast("Akun berhasil dibuat! Silakan masuk.")
                            tampilkanFormMasuk()
                        }
                        .addOnFailureListener {
                            toast("Gagal membuat akun: ${it.message}")
                        }
                }
            }
        }


    }

    private fun tampilkanFormMasuk() {
        binding.formMasuk.visibility       = View.VISIBLE
        binding.formDaftar.visibility      = View.GONE
        binding.tabMasuk.setTextColor(getColor(R.color.brass))
        binding.tabDaftar.setTextColor(getColor(R.color.muted))
        binding.indicatorMasuk.visibility  = View.VISIBLE
        binding.indicatorDaftar.visibility = View.INVISIBLE
    }

    private fun tampilkanFormDaftar() {
        binding.formMasuk.visibility       = View.GONE
        binding.formDaftar.visibility      = View.VISIBLE
        binding.tabDaftar.setTextColor(getColor(R.color.brass))
        binding.tabMasuk.setTextColor(getColor(R.color.muted))
        binding.indicatorDaftar.visibility = View.VISIBLE
        binding.indicatorMasuk.visibility  = View.INVISIBLE
    }

    private fun toast(pesan: String) =
        Toast.makeText(this, pesan, Toast.LENGTH_SHORT).show()
}

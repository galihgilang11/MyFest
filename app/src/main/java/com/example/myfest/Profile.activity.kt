package com.example.myfest

import android.content.Intent
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity

class ProfileActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_profile)

        val sharedPref = getSharedPreferences("user_data", MODE_PRIVATE)
        val nama  = sharedPref.getString("nama", "Pengguna") ?: "Pengguna"
        val email = sharedPref.getString("email", "-") ?: "-"

        // Avatar: inisial dari nama
        val inisial = nama.split(" ")
            .mapNotNull { it.firstOrNull()?.toString() }
            .take(2)
            .joinToString("")
            .uppercase()

        findViewById<TextView>(R.id.tvProfileAvatar).text = inisial
        findViewById<TextView>(R.id.tvProfileNama).text   = nama
        findViewById<TextView>(R.id.tvProfileEmail).text  = email

        // Bottom nav
        findViewById<LinearLayout>(R.id.navHomeProfile).setOnClickListener { finish() }
        findViewById<LinearLayout>(R.id.navExploreProfile).setOnClickListener {
            startActivity(Intent(this, ExploreActivity::class.java))
        }
        findViewById<LinearLayout>(R.id.navTicketsProfile).setOnClickListener {
            startActivity(Intent(this, MyTicketsActivity::class.java))
        }

        // Logout
        findViewById<TextView>(R.id.btnLogout).setOnClickListener {
            sharedPref.edit().clear().apply()
            startActivity(Intent(this, LoginActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK
            })
            finish()
        }
        findViewById<TextView>(R.id.tvProfileNama2).text  = nama
        findViewById<TextView>(R.id.tvProfileEmail2).text = email
    }
}
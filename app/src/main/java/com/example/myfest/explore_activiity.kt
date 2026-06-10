package com.example.myfest

import android.content.Intent
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.widget.*
import androidx.appcompat.app.AppCompatActivity

class ExploreActivity : AppCompatActivity() {

    private lateinit var containerOnSale: LinearLayout
    private lateinit var containerComingSoon: LinearLayout

    private var kataCari = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_explore)

        containerOnSale    = findViewById(R.id.containerOnSale)
        containerComingSoon = findViewById(R.id.containerComingSoon)

        setupSearch()
        tampilkanKonser()
        setupBottomNav()
    }

    private fun setupSearch() {
        findViewById<EditText>(R.id.etSearchExplore).addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                kataCari = s.toString()
                tampilkanKonser()
            }
            override fun afterTextChanged(s: Editable?) {}
        })
    }

    private fun tampilkanKonser() {
        containerOnSale.removeAllViews()
        containerComingSoon.removeAllViews()

        val onSale = ConcertData.onSale.filter {
            kataCari.isEmpty() || it.nama.contains(kataCari, true)
        }
        val comingSoon = ConcertData.comingSoon.filter {
            kataCari.isEmpty() || it.nama.contains(kataCari, true)
        }

        onSale.forEachIndexed { _, konser ->
            val originalIndex = ConcertData.list.indexOf(konser)
            val card = buatCard(konser, originalIndex)
            containerOnSale.addView(card)
        }

        comingSoon.forEachIndexed { _, konser ->
            val originalIndex = ConcertData.list.indexOf(konser)
            val card = buatCard(konser, originalIndex)
            containerComingSoon.addView(card)
        }
    }

    private fun buatCard(konser: Konser, originalIndex: Int): android.view.View {
        val card  = layoutInflater.inflate(R.layout.item_konser, null, false)
        val parts = konser.tanggal.split(" ")

        card.findViewById<TextView>(R.id.tvDateDay).text   = parts.getOrElse(0) { "—" }
        card.findViewById<TextView>(R.id.tvDateMonth).text = parts.getOrElse(1) { "" }
        card.findViewById<TextView>(R.id.tvEmoji).text       = konser.emoji
        card.findViewById<TextView>(R.id.tvNamaKonser).text  = konser.nama
        card.findViewById<TextView>(R.id.tvTourKonser).text  = konser.tour
        card.findViewById<TextView>(R.id.tvVenueKonser).text = "📍 ${konser.venue.split(",")[0]}"
        card.findViewById<TextView>(R.id.tvTimeKonser).text  = if (konser.status == "coming_soon") "🔜 Coming Soon" else "⏰ ${konser.jam}"
        card.findViewById<TextView>(R.id.tvHargaKonser).text = if (konser.harga == "TBA") "Harga menyusul" else "ab ${konser.harga}"
        card.findViewById<TextView>(R.id.tvGenreBadge).text  = konser.genre

        card.layoutParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        ).also { it.setMargins(0, 0, 0, dpToPx(12)) }

        card.setOnClickListener {
            startActivity(Intent(this, DetailActivity::class.java).apply {
                putExtra("CONCERT_INDEX", originalIndex)
            })
        }
        return card
    }

    private fun setupBottomNav() {
        findViewById<LinearLayout>(R.id.navHomeExplore).setOnClickListener { finish() }
        findViewById<LinearLayout>(R.id.navTicketsExplore).setOnClickListener {
            startActivity(Intent(this, MyTicketsActivity::class.java))
        }
    }

    private fun dpToPx(dp: Int): Int =
        (dp * resources.displayMetrics.density + 0.5f).toInt()
}
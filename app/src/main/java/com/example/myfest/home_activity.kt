package com.example.myfest

import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import android.content.Intent
import com.example.myfest.R
class HomeActivity : AppCompatActivity() {

    private lateinit var containerKonser: LinearLayout
    private lateinit var containerGenreChips: LinearLayout

    private var genreAktif = "Semua"
    private var kataCari = ""

    private val genreList = listOf("Semua", "Pop", "Rock", "Jazz", "Indie", "K-Pop", "Dangdut")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_home)

        containerKonser     = findViewById(R.id.containerKonser)
        containerGenreChips = findViewById(R.id.containerGenreChips)

        setupGenreChips()
        setupSearch()

        findViewById<LinearLayout>(R.id.navTickets).setOnClickListener {
            startActivity(Intent(this, MyTicketsActivity::class.java))
        }
        findViewById<LinearLayout>(R.id.navExplore).setOnClickListener {
            startActivity(Intent(this, ExploreActivity::class.java))
        }
        findViewById<LinearLayout>(R.id.navProfile).setOnClickListener {
            startActivity(Intent(this, ProfileActivity::class.java))
        }
    }

    override fun onResume() {
        super.onResume()
        setupFeaturedBanner()
        tampilkanKonser()
    }

    private fun setupFeaturedBanner() {
        val featured = ConcertData.list.first()
        val parts    = featured.tanggal.split(" ")
        val shortDate = "${parts.getOrElse(0){"—"}} ${parts.getOrElse(1){""}}"

        findViewById<TextView>(R.id.tvFeaturedName).text  = featured.nama
        findViewById<TextView>(R.id.tvFeaturedTour).text  = featured.tour
        findViewById<TextView>(R.id.tvFeaturedDate).text  = shortDate
        findViewById<TextView>(R.id.tvFeaturedVenue).text = featured.venue.split(",")[0]
        findViewById<TextView>(R.id.tvFeaturedPrice).text = "ab ${featured.harga}"

        val click = { _: android.view.View ->
            startActivity(Intent(this, DetailActivity::class.java).apply {
                putExtra("CONCERT_INDEX", 0)
            })
        }
        findViewById<CardView>(R.id.cardFeatured).setOnClickListener(click)
        findViewById<Button>(R.id.btnFeaturedCta).setOnClickListener(click)
    }

    private fun setupGenreChips() {
        genreList.forEach { genre ->
            val chip = TextView(this).apply {
                text     = genre
                textSize = 12f
                gravity  = android.view.Gravity.CENTER
                isClickable = true
                isFocusable = true
                setPadding(dpToPx(14), 0, dpToPx(14), 0)
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT, dpToPx(32)
                ).also { it.setMargins(0, 0, dpToPx(8), 0) }
                applyChipStyle(this, genre == genreAktif)
            }
            chip.setOnClickListener {
                genreAktif = genre
                updateChipStates()
                tampilkanKonser()
            }
            containerGenreChips.addView(chip)
        }
    }

    private fun updateChipStates() {
        for (i in 0 until containerGenreChips.childCount) {
            val chip = containerGenreChips.getChildAt(i) as? TextView ?: continue
            applyChipStyle(chip, chip.text.toString() == genreAktif)
        }
    }

    private fun applyChipStyle(chip: TextView, active: Boolean) {
        chip.background = GradientDrawable().apply {
            shape        = GradientDrawable.RECTANGLE
            cornerRadius = dpToPx(16).toFloat()
            if (active) setColor(0xFF9A7B4F.toInt())
            else { setColor(0x00000000); setStroke(1, 0x429A7B4F.toInt()) }
        }
        chip.setTextColor(if (active) 0xFFF2EDE4.toInt() else 0xFF7A6A58.toInt())
        if (active) chip.setTypeface(null, android.graphics.Typeface.BOLD)
        else        chip.setTypeface(null, android.graphics.Typeface.NORMAL)
    }

    private fun setupSearch() {
        findViewById<EditText>(R.id.etSearch).addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                kataCari = s.toString()
                tampilkanKonser()
            }
            override fun afterTextChanged(s: Editable?) {}
        })
    }

    private fun tampilkanKonser() {
        containerKonser.removeAllViews()

        ConcertData.list.forEachIndexed { originalIndex, konser ->
            val cocokGenre = genreAktif == "Semua" || konser.genre.equals(genreAktif, true)
            val cocokCari  = kataCari.isEmpty() || konser.nama.contains(kataCari, true)
            if (!cocokGenre || !cocokCari) return@forEachIndexed

            val card  = layoutInflater.inflate(R.layout.item_konser, containerKonser, false)
            val parts = konser.tanggal.split(" ")

            card.findViewById<TextView>(R.id.tvDateDay).text   = parts.getOrElse(0) { "—" }
            card.findViewById<TextView>(R.id.tvDateMonth).text = parts.getOrElse(1) { "" }
            card.findViewById<TextView>(R.id.tvEmoji).text       = konser.emoji
            card.findViewById<TextView>(R.id.tvNamaKonser).text  = konser.nama
            card.findViewById<TextView>(R.id.tvTourKonser).text  = konser.tour
            card.findViewById<TextView>(R.id.tvVenueKonser).text = "📍 ${konser.venue.split(",")[0]}"
            card.findViewById<TextView>(R.id.tvTimeKonser).text  = "⏰ ${konser.jam}"
            card.findViewById<TextView>(R.id.tvHargaKonser).text = "ab ${konser.harga}"
            card.findViewById<TextView>(R.id.tvGenreBadge).text  = konser.genre

            card.setOnClickListener {
                startActivity(Intent(this, DetailActivity::class.java).apply {
                    putExtra("CONCERT_INDEX", originalIndex)
                })
            }
            containerKonser.addView(card)
        }
    }

    private fun dpToPx(dp: Int): Int =
        (dp * resources.displayMetrics.density + 0.5f).toInt()
}
package com.example.myfest

import android.content.Intent
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import java.util.Locale
import android.view.View

class DetailActivity : AppCompatActivity() {

    private lateinit var konser: Konser
    private var selectedCatIndex = 0
    private var qty = 1

    private lateinit var containerCategories: LinearLayout
    private lateinit var tvQty: TextView
    private lateinit var tvTotal: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_detail)

        val index = intent.getIntExtra("CONCERT_INDEX", 0)
        konser = ConcertData.list[index]

        containerCategories = findViewById<LinearLayout>(R.id.containerTicketCategories)
        tvQty               = findViewById<TextView>(R.id.tvQty)
        tvTotal             = findViewById<TextView>(R.id.tvTotal)

        setupHero()
        setupInfoGrid()
        setupCategories()
        setupQtyControls()
        setupButtons()
    }

    private fun setupHero() {
        findViewById<TextView>(R.id.tvDetailArtist).text = konser.nama
        findViewById<TextView>(R.id.tvDetailTour).text   = konser.tour
        findViewById<TextView>(R.id.tvDetailGenre).text  = konser.genre
    }

    private fun setupInfoGrid() {
        val totalSeats = konser.categories.sumOf { it.availableSeats }
        findViewById<TextView>(R.id.tvDetailDate).text  = konser.tanggal
        findViewById<TextView>(R.id.tvDetailTime).text  = konser.jam
        findViewById<TextView>(R.id.tvDetailVenue).text = konser.venue
        findViewById<TextView>(R.id.tvDetailAvail).text = "$totalSeats kursi tersedia"
    }

    private fun setupCategories() {
        containerCategories.removeAllViews()
        konser.categories.forEachIndexed { index, cat ->
            val item = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                setPadding(dpToPx(16), dpToPx(16), dpToPx(16), dpToPx(16))
                background = GradientDrawable().apply {
                    shape = GradientDrawable.RECTANGLE
                    cornerRadius = dpToPx(12).toFloat()
                    setColor(if (index == selectedCatIndex) 0xFFFAF5EC.toInt() else 0xFFEAE3D8.toInt())
                    setStroke(if (index == selectedCatIndex) dpToPx(2) else 0, 0xFF9A7B4F.toInt())
                }
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).also { it.setMargins(0, 0, 0, dpToPx(10)) }
            }

            val leftLayout = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
            }

            val tvTier = TextView(this).apply {
                text = cat.tier
                textSize = 15f
                setTextColor(0xFF1E160E.toInt())
                setTypeface(null, android.graphics.Typeface.BOLD)
            }

            val tvAvail = TextView(this).apply {
                text = "${cat.availableSeats} kursi tersedia"
                textSize = 11f
                setTextColor(0xFFA89880.toInt())
            }

            val tvPrice = TextView(this).apply {
                text = formatRupiah(cat.price)
                textSize = 15f
                setTextColor(0xFF9A7B4F.toInt())
                setTypeface(null, android.graphics.Typeface.BOLD)
            }

            leftLayout.addView(tvTier)
            leftLayout.addView(tvAvail)
            item.addView(leftLayout)
            item.addView(tvPrice)

            item.setOnClickListener {
                selectedCatIndex = index
                refreshCategoryStyles()
                updateTotal()
            }

            containerCategories.addView(item)
        }
    }

    private fun refreshCategoryStyles() {
        for (i in 0 until containerCategories.childCount) {
            val item = containerCategories.getChildAt(i) as? LinearLayout ?: continue
            item.background = GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                cornerRadius = dpToPx(12).toFloat()
                setColor(if (i == selectedCatIndex) 0xFFFAF5EC.toInt() else 0xFFEAE3D8.toInt())
                setStroke(if (i == selectedCatIndex) dpToPx(2) else 0, 0xFF9A7B4F.toInt())
            }
        }
    }

    private fun applyCardStyle(card: CardView, selected: Boolean) {
        if (selected) {
            card.setCardBackgroundColor(0xFFFAF5EC.toInt())
            card.cardElevation = dpToPx(2).toFloat()
            card.foreground = GradientDrawable().apply {
                shape        = GradientDrawable.RECTANGLE
                cornerRadius = dpToPx(12).toFloat()
                setColor(0x00000000)
                setStroke(dpToPx(2), 0xFF9A7B4F.toInt())
            }
        } else {
            card.setCardBackgroundColor(0xFFEAE3D8.toInt())
            card.cardElevation = 0f
            card.foreground    = null
        }
    }

    private fun setupQtyControls() {
        updateTotal()
        findViewById<TextView>(R.id.btnMinus).setOnClickListener {
            if (qty > 1) { qty--; tvQty.text = qty.toString(); updateTotal() }
        }
        findViewById<TextView>(R.id.btnPlus).setOnClickListener {
            if (qty < 10) { qty++; tvQty.text = qty.toString(); updateTotal() }
        }
    }

    private fun updateTotal() {
        val price = konser.categories.getOrNull(selectedCatIndex)?.price ?: 0
        tvTotal.text = formatRupiah(price * qty)
    }

    private fun setupButtons() {
        findViewById<TextView>(R.id.btnBack).setOnClickListener { finish() }
        findViewById<TextView>(R.id.btnFavorite).setOnClickListener {
            Toast.makeText(this, "Ditambahkan ke favorit", Toast.LENGTH_SHORT).show()
        }
        findViewById<TextView>(R.id.btnShare).setOnClickListener {
            Toast.makeText(this, "Bagikan konser ini", Toast.LENGTH_SHORT).show()
        }
        val btnLanjut = findViewById<Button>(R.id.btnLanjutPembayaran)
        if (konser.status == "coming_soon") {
            btnLanjut.text = "Segera Hadir"
            btnLanjut.isEnabled = false
            btnLanjut.backgroundTintList = android.content.res.ColorStateList.valueOf(0xFFA89880.toInt())
        } else {
            btnLanjut.setOnClickListener {
                val selectedCat = konser.categories.getOrNull(selectedCatIndex) ?: return@setOnClickListener
                startActivity(Intent(this, CheckoutActivity::class.java).apply {
                    putExtra("CONCERT_NAME", konser.nama)
                    putExtra("CONCERT_TOUR", konser.tour)
                    putExtra("CONCERT_DATE", konser.tanggal)
                    putExtra("CONCERT_VENUE", konser.venue)
                    putExtra("TICKET_TIER", selectedCat.tier)
                    putExtra("TICKET_PRICE", selectedCat.price)
                    putExtra("TICKET_QTY", qty)
                })
            }
        }
    }

    private fun formatRupiah(amount: Int): String =
        "Rp " + String.format(Locale("id", "ID"), "%,d", amount).replace(',', '.')

    private fun dpToPx(dp: Int): Int =
        (dp * resources.displayMetrics.density + 0.5f).toInt()
}